package com.example.reporting_sales

import com.example.reporting_sales.data.remote.IfcaFirestoreSnapshotDataSource
import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class IfcaFirestoreSnapshotDataSourceTest {

    private val dataSource = IfcaFirestoreSnapshotDataSource()

    @Test
    fun candidateDocIdsPrioritizeYearThenAllThenLatest() {
        assertEquals(
            listOf("report_year_2026", "report_all", "report_latest"),
            IfcaFirestoreSnapshotDataSource.candidateDocIds(2026)
        )
        assertEquals(
            listOf("report_all", "report_latest"),
            IfcaFirestoreSnapshotDataSource.candidateDocIds(null)
        )
    }

    @Test
    fun extractSnapshotYearResolvesFromFieldOrDocId() {
        assertEquals(
            2025,
            IfcaFirestoreSnapshotDataSource.extractSnapshotYear(
                docId = "report_latest",
                rawFields = mapOf("year" to 2025L)
            )
        )
        assertEquals(
            2026,
            IfcaFirestoreSnapshotDataSource.extractSnapshotYear(
                docId = "report_year_2026",
                rawFields = emptyMap()
            )
        )
        assertNull(
            IfcaFirestoreSnapshotDataSource.extractSnapshotYear(
                docId = "report_all",
                rawFields = emptyMap()
            )
        )
    }

    @Test
    fun extractEpochMsSupportsEpochTimestampAndIsoStrings() {
        assertEquals(
            1_796_027_220_000L,
            IfcaFirestoreSnapshotDataSource.extractEpochMs(
                rawFields = mapOf("synced_at_epoch_ms" to 1_796_027_220_000L),
                fallbackIso = null
            )
        )

        val date = Date(1_796_000_000_000L)
        assertEquals(
            1_796_000_000_000L,
            IfcaFirestoreSnapshotDataSource.extractEpochMs(
                rawFields = mapOf("synced_at" to Timestamp(date)),
                fallbackIso = null
            )
        )

        val parsedIso = IfcaFirestoreSnapshotDataSource.extractEpochMs(
            rawFields = emptyMap(),
            fallbackIso = "2026-11-30T15:27:00+07:00"
        )
        assertTrue(parsedIso > 0L)
    }

    @Test
    fun parseFiltersSnapshotFiltersJoinCostAndParsesOptions() {
        val payloadJson = """
            {
              "status": "success",
              "data": {
                "years": [2025, 2026],
                "entities": [
                  {"entity_cd": "0033", "entity_name": "PT TAMAN DAYU"},
                  {"entity_cd": "", "entity_name": "KOSONG"}
                ],
                "projects": [
                  {"project_no": "0033010", "project_name": "ELEVARE BOULEVARD", "entity_cd": "0033"},
                  {"project_no": "9999", "project_name": "JOIN COST VILLA", "entity_cd": "0033"}
                ],
                "categories": ["Booking Fee", "DP", "KPR"],
                "statuses": [{"value": "lunas", "label": "Lunas"}]
              }
            }
        """.trimIndent()

        val parsed = dataSource.parseFiltersSnapshot(
            payloadJson = payloadJson,
            rawFields = mapOf("synced_at_epoch_ms" to 1_796_027_220_000L)
        )

        assertNotNull(parsed)
        assertEquals(1_796_027_220_000L, parsed!!.syncedAtEpochMs)
        assertEquals(listOf(2026, 2025), parsed.options.years)
        assertEquals(1, parsed.options.entities.size)
        assertEquals(1, parsed.options.projects.size)
        assertEquals("ELEVARE BOULEVARD", parsed.options.projects.single().projectName)
    }

    @Test
    fun parseReportHeaderAndDebtorsChunkIgnoreJoinCostAndPreserveRealizations() {
        val headerJson = """
            {
              "status": "ok",
              "summary": {
                "total_scheduled": 947052000.0,
                "total_realized": 853200000.0,
                "total_outstanding": 93852000.0,
                "collection_rate": 90.1,
                "total_cash_realized": 853200000.0,
                "total_cash_outstanding": 93852000.0,
                "cash_collection_rate": 90.1,
                "total_customers": 1,
                "total_units": 1,
                "total_schedules": 1
              },
              "project_breakdown": [
                {
                  "project_no": "0033010",
                  "project_name": "ELEVARE BOULEVARD",
                  "unit_count": 1,
                  "total_scheduled": 947052000.0,
                  "total_realized": 853200000.0,
                  "total_outstanding": 93852000.0,
                  "collection_rate": 90.1
                }
              ],
              "status_breakdown": {
                "sebagian": {
                  "count": 1,
                  "total_scheduled": 947052000.0,
                  "total_realized": 853200000.0,
                  "total_outstanding": 93852000.0
                }
              }
            }
        """.trimIndent()

        val debtorsJson = """
            [
              {
                "entity_cd": "0033",
                "entity_name": "PT TAMAN DAYU",
                "project_no": "0033010",
                "project_name": "ELEVARE BOULEVARD",
                "lot_no": "LWS. B - 05",
                "debtor_acct": "E001/LWS. B - 05/1",
                "customer_name": "AAN AINUR ROFIQ",
                "total_terms": 1,
                "total_scheduled": 947052000.0,
                "total_realized": 853200000.0,
                "total_outstanding": 93852000.0,
                "overall_status": "sebagian",
                "schedules": [
                  {
                    "seq_no": 1,
                    "descs": "UANG TANDA JADI",
                    "category": "Installment",
                    "due_date": "2026-11-01",
                    "total_amt": 10000000.0,
                    "allocation_amt": 10000000.0,
                    "bal_amt": 0.0,
                    "status": "lunas",
                    "realizations": {
                      "allocations": [
                        {
                          "type": "BM",
                          "doc_no": "BM26060022",
                          "or_no": "KW26060002",
                          "alloc_amt": 5000000.0
                        }
                      ],
                      "kpr_tranches": []
                    }
                  }
                ]
              },
              {
                "entity_cd": "0099",
                "project_no": "9999",
                "project_name": "Joint Cost Test",
                "lot_no": "JC-1",
                "debtor_acct": "JC/1",
                "customer_name": "INTERNAL",
                "total_scheduled": 1000.0
              }
            ]
        """.trimIndent()

        val header = dataSource.parseReportHeader(headerJson)
        val debtors = dataSource.parseDebtorsChunk(debtorsJson)

        assertNotNull(header)
        assertEquals(947_052_000.0, header!!.summary.totalScheduled, 0.01)
        assertEquals(1, header.projectBreakdown.size)
        assertEquals(1, debtors.size)
        assertEquals("AAN AINUR ROFIQ", debtors.single().customerName)
        assertEquals(
            "KW26060002",
            debtors.single().schedules.single().realizations?.allocations?.single()?.orNo
        )
    }
}
