package com.example.reporting_sales.data.remote

import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaFilterOptions
import com.example.reporting_sales.data.IfcaFilterState
import com.google.android.gms.tasks.Task
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.suspendCancellableCoroutine
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class FirestoreFiltersSnapshot(
    val options: IfcaFilterOptions,
    val syncedAtEpochMs: Long
)

data class FirestoreReportSnapshot(
    val snapshotKey: String,
    val snapshotYear: Int?,
    val syncedAtEpochMs: Long,
    val lastSyncedAt: String?,
    val lastSyncedLabel: String?,
    val header: SalesReportResponse,
    val debtors: List<SalesDebtorDto>
)

class IfcaFirestoreSnapshotDataSource(
    private val firestoreProvider: () -> FirebaseFirestore = { FirebaseFirestore.getInstance() },
    private val authProvider: () -> FirebaseAuth = { FirebaseAuth.getInstance() },
    private val moshi: Moshi = defaultMoshi()
) {

    private val filtersResponseAdapter = moshi.adapter(SalesFiltersResponse::class.java)
    private val reportResponseAdapter = moshi.adapter(SalesReportResponse::class.java)
    private val debtorListAdapter = moshi.adapter<List<SalesDebtorDto>>(
        Types.newParameterizedType(List::class.java, SalesDebtorDto::class.java)
    )

    suspend fun fetchFiltersSnapshot(): FirestoreFiltersSnapshot? {
        ensureAuthenticated()
        val snap = firestoreProvider()
            .collection(COLLECTION_SNAPSHOTS)
            .document(DOC_FILTERS)
            .get(Source.SERVER)
            .awaitResult()

        if (!snap.exists()) return null
        val data = snap.data.orEmpty()
        val payloadJson = snap.getString("payload_json")
        return parseFiltersSnapshot(payloadJson = payloadJson, rawFields = data)
    }

    suspend fun fetchReportSnapshot(filter: IfcaFilterState): FirestoreReportSnapshot {
        ensureAuthenticated()
        val db = firestoreProvider()
        val candidates = candidateDocIds(filter.year)

        for (docId in candidates) {
            val docRef = db.collection(COLLECTION_SNAPSHOTS).document(docId)
            val parentSnap = docRef.get(Source.SERVER).awaitResult()
            if (!parentSnap.exists()) continue

            val rawFields = parentSnap.data.orEmpty()
            val headerJson = parentSnap.getString("header_json")
            val header = parseReportHeader(headerJson) ?: SalesReportResponse(status = "ok")

            val chunksSnap = docRef.collection(SUBCOLLECTION_CHUNKS)
                .get(Source.SERVER)
                .awaitResult()

            val orderedChunkDocs = chunksSnap.documents.sortedBy { chunkDoc ->
                (chunkDoc.get("chunk_index") as? Number)?.toLong()
                    ?: chunkDoc.id.toLongOrNull()
                    ?: 0L
            }

            val allDebtors = mutableListOf<SalesDebtorDto>()
            for (chunkDoc in orderedChunkDocs) {
                val debtorsJson = chunkDoc.getString("debtors_json")
                allDebtors.addAll(parseDebtorsChunk(debtorsJson))
            }

            val snapshotYear = extractSnapshotYear(docId, rawFields)
            val lastSyncedAt = parentSnap.getString("last_synced_at")
                ?: header.summary.lastSyncedAt
                ?: header.meta.lastSyncedAt
            val lastSyncedLabel = parentSnap.getString("last_synced_label")
                ?: header.summary.lastSyncedLabel
                ?: header.meta.lastSyncedLabel
            val syncedAtEpochMs = extractEpochMs(
                rawFields = rawFields,
                fallbackIso = lastSyncedAt
            )

            return FirestoreReportSnapshot(
                snapshotKey = docId,
                snapshotYear = snapshotYear,
                syncedAtEpochMs = syncedAtEpochMs,
                lastSyncedAt = lastSyncedAt,
                lastSyncedLabel = lastSyncedLabel,
                header = header,
                debtors = allDebtors
            )
        }

        throw IllegalStateException("Firestore backup snapshot is not available for the selected filter.")
    }

    internal fun parseFiltersSnapshot(
        payloadJson: String?,
        rawFields: Map<String, Any?>
    ): FirestoreFiltersSnapshot? {
        val parsedResponse = payloadJson
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { filtersResponseAdapter.fromJson(it) }.getOrNull() }
            ?: return null

        val raw = parsedResponse.data
        val cleanedEntities = raw.entities
            .map { it.copy(entityName = it.entityName?.trim()) }
            .filter { it.entityCd.isNotBlank() }
        val cleanedProjects = raw.projects
            .map { it.copy(projectName = it.projectName.trim()) }
            .filter {
                it.projectNo.isNotBlank() &&
                    IfcaDashboardAggregator.isDisplayableProject(it.projectName)
            }

        val options = IfcaFilterOptions(
            years = raw.years.sortedDescending().ifEmpty { IfcaFilterOptions().years },
            entities = cleanedEntities,
            projects = cleanedProjects,
            categories = raw.categories.ifEmpty { IfcaFilterOptions().categories },
            statuses = raw.statuses.ifEmpty { IfcaFilterOptions().statuses }
        )

        val epochMs = extractEpochMs(
            rawFields = rawFields,
            fallbackIso = rawFields["last_synced_at"] as? String
        )

        return FirestoreFiltersSnapshot(
            options = options,
            syncedAtEpochMs = epochMs
        )
    }

    internal fun parseReportHeader(headerJson: String?): SalesReportResponse? {
        if (headerJson.isNullOrBlank()) return null
        return runCatching { reportResponseAdapter.fromJson(headerJson) }.getOrNull()
    }

    internal fun parseDebtorsChunk(debtorsJson: String?): List<SalesDebtorDto> {
        if (debtorsJson.isNullOrBlank()) return emptyList()
        val parsed = runCatching { debtorListAdapter.fromJson(debtorsJson) }.getOrNull().orEmpty()
        return parsed.filter { IfcaDashboardAggregator.isDisplayableProject(it.projectName) }
    }

    private fun ensureAuthenticated() {
        if (authProvider().currentUser == null) {
            throw IllegalStateException("Firebase Auth session is not active to read Firestore backup.")
        }
    }

    companion object {
        const val COLLECTION_SNAPSHOTS = "ifca_snapshots"
        const val DOC_FILTERS = "filters"
        const val DOC_REPORT_LATEST = "report_latest"
        const val DOC_REPORT_ALL = "report_all"
        const val SUBCOLLECTION_CHUNKS = "chunks"

        fun defaultMoshi(): Moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        internal fun candidateDocIds(year: Int?): List<String> = if (year != null) {
            listOf("report_year_$year", DOC_REPORT_ALL, DOC_REPORT_LATEST)
        } else {
            listOf(DOC_REPORT_ALL, DOC_REPORT_LATEST)
        }

        internal fun extractSnapshotYear(docId: String, rawFields: Map<String, Any?>): Int? {
            val fromField = (rawFields["year"] as? Number)?.toInt()
            if (fromField != null) return fromField
            if (docId.startsWith("report_year_")) {
                return docId.removePrefix("report_year_").toIntOrNull()
            }
            return null
        }

        internal fun extractEpochMs(
            rawFields: Map<String, Any?>,
            fallbackIso: String?
        ): Long {
            val directEpoch = (rawFields["synced_at_epoch_ms"] as? Number)?.toLong()
            if (directEpoch != null && directEpoch > 0L) return directEpoch

            val ts = rawFields["synced_at"] as? Timestamp
            if (ts != null) return ts.toDate().time

            val iso = (rawFields["last_synced_at"] as? String) ?: fallbackIso
            if (!iso.isNullOrBlank()) {
                parseIso8601ToEpochMs(iso)?.let { return it }
            }
            return System.currentTimeMillis()
        }

        private fun parseIso8601ToEpochMs(raw: String): Long? {
            val patterns = listOf(
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd HH:mm:ss"
            )
            for (pattern in patterns) {
                val parsed = runCatching {
                    SimpleDateFormat(pattern, Locale.US).parse(raw.trim())?.time
                }.getOrNull()
                if (parsed != null) return parsed
            }
            return null
        }
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { error ->
        if (cont.isActive) cont.resumeWithException(error)
    }
}
