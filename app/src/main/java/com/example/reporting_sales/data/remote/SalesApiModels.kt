package com.example.reporting_sales.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SalesReportResponse(
    val status: String = "",
    val summary: SalesReportSummary = SalesReportSummary(),
    val data: List<SalesDebtorDto> = emptyList(),
    val meta: SalesReportMeta = SalesReportMeta(),
    @Json(name = "project_breakdown") val projectBreakdown: List<ProjectBreakdownDto> = emptyList(),
    @Json(name = "status_breakdown") val statusBreakdown: Map<String, StatusBreakdownDto> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class SalesReportSummary(
    @Json(name = "total_scheduled") val totalScheduled: Double = 0.0,
    @Json(name = "total_realized") val totalRealized: Double = 0.0,
    @Json(name = "total_outstanding") val totalOutstanding: Double = 0.0,
    @Json(name = "collection_rate") val collectionRate: Double = 0.0,
    @Json(name = "total_cash_realized") val totalCashRealized: Double = 0.0,
    @Json(name = "total_cash_outstanding") val totalCashOutstanding: Double = 0.0,
    @Json(name = "cash_collection_rate") val cashCollectionRate: Double = 0.0,
    @Json(name = "total_customers") val totalCustomers: Int = 0,
    @Json(name = "total_units") val totalUnits: Int = 0,
    @Json(name = "total_stock") val totalStock: Int? = null,
    @Json(name = "total_available_stock") val totalAvailableStock: Int? = null,
    @Json(name = "total_schedules") val totalSchedules: Int = 0,
    @Json(name = "last_synced_at") val lastSyncedAt: String? = null,
    @Json(name = "last_synced_label") val lastSyncedLabel: String? = null
) {
    val effectiveTotalStock: Int?
        get() = totalAvailableStock ?: totalStock
}

@JsonClass(generateAdapter = true)
data class SalesReportMeta(
    @Json(name = "current_page") val currentPage: Int = 1,
    @Json(name = "last_page") val lastPage: Int = 1,
    @Json(name = "per_page") val perPage: Int = 25,
    val total: Int = 0,
    @Json(name = "last_synced_at") val lastSyncedAt: String? = null,
    @Json(name = "last_synced_label") val lastSyncedLabel: String? = null
)

@JsonClass(generateAdapter = true)
data class ProjectBreakdownDto(
    @Json(name = "project_no") val projectNo: String = "",
    @Json(name = "project_name") val projectName: String = "",
    @Json(name = "entity_cd") val entityCd: String = "",
    @Json(name = "entity_name") val entityName: String? = null,
    @Json(name = "unit_count") val unitCount: Int = 0,
    @Json(name = "total_stock") val totalStock: Int? = null,
    @Json(name = "available_stock") val availableStock: Int? = null,
    @Json(name = "total_scheduled") val totalScheduled: Double = 0.0,
    @Json(name = "total_realized") val totalRealized: Double = 0.0,
    @Json(name = "total_outstanding") val totalOutstanding: Double = 0.0,
    @Json(name = "total_cash_realized") val totalCashRealized: Double = 0.0,
    @Json(name = "total_cash_outstanding") val totalCashOutstanding: Double = 0.0,
    @Json(name = "collection_rate") val collectionRate: Double = 0.0,
    @Json(name = "cash_collection_rate") val cashCollectionRate: Double = 0.0
) {
    val effectiveStock: Int?
        get() = availableStock ?: totalStock
}

@JsonClass(generateAdapter = true)
data class StatusBreakdownDto(
    val count: Int = 0,
    @Json(name = "total_scheduled") val totalScheduled: Double = 0.0,
    @Json(name = "total_realized") val totalRealized: Double = 0.0,
    @Json(name = "total_outstanding") val totalOutstanding: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class SalesDebtorDto(
    @Json(name = "entity_cd") val entityCd: String = "",
    @Json(name = "entity_name") val entityName: String? = null,
    @Json(name = "project_no") val projectNo: String = "",
    @Json(name = "project_name") val projectName: String = "",
    @Json(name = "cluster_cd") val clusterCd: String? = null,
    @Json(name = "cluster_name") val clusterName: String? = null,
    @Json(name = "lot_no") val lotNo: String = "",
    @Json(name = "debtor_acct") val debtorAcct: String = "",
    @Json(name = "customer_name") val customerName: String = "",
    @Json(name = "start_date") val startDate: String? = null,
    @Json(name = "end_date") val endDate: String? = null,
    @Json(name = "total_terms") val totalTerms: Int = 0,
    @Json(name = "total_scheduled") val totalScheduled: Double = 0.0,
    @Json(name = "total_realized") val totalRealized: Double = 0.0,
    @Json(name = "total_outstanding") val totalOutstanding: Double = 0.0,
    @Json(name = "total_cash_realized") val totalCashRealized: Double = 0.0,
    @Json(name = "total_cash_outstanding") val totalCashOutstanding: Double = 0.0,
    val schedules: List<SalesScheduleDto> = emptyList(),
    @Json(name = "collection_rate") val collectionRate: Double = 0.0,
    @Json(name = "cash_collection_rate") val cashCollectionRate: Double = 0.0,
    @Json(name = "overall_status") val overallStatus: String = "belum_bayar",
    @Json(name = "overall_status_label") val overallStatusLabel: String = "Unpaid"
)

@JsonClass(generateAdapter = true)
data class SalesScheduleDto(
    @Json(name = "seq_no") val seqNo: Int = 0,
    @Json(name = "term_no") val termNo: Int? = null,
    val descs: String? = null,
    val category: String? = null,
    @Json(name = "due_date") val dueDate: String? = null,
    @Json(name = "total_amt") val totalAmt: Double = 0.0,
    @Json(name = "allocation_amt") val allocationAmt: Double = 0.0,
    @Json(name = "bal_amt") val balAmt: Double = 0.0,
    @Json(name = "cash_realized_amt") val cashRealizedAmt: Double = 0.0,
    @Json(name = "cash_bal_amt") val cashBalAmt: Double = 0.0,
    @Json(name = "bank_loan_flag") val bankLoanFlag: String? = null,
    @Json(name = "financier_cd") val financierCd: String? = null,
    @Json(name = "bank_cd") val bankCd: String? = null,
    @Json(name = "financier_cd_raw") val financierCdRaw: String? = null,
    val status: String? = null,
    @Json(name = "realization_date") val realizationDate: String? = null,
    @Json(name = "credit_doc") val creditDoc: String? = null,
    @Json(name = "or_no") val orNo: String? = null,
    val realizations: ScheduleRealizationsDto? = null
)

@JsonClass(generateAdapter = true)
data class ScheduleRealizationsDto(
    val allocations: List<AllocationItemDto> = emptyList(),
    @Json(name = "kpr_tranches") val kprTranches: List<KprTrancheDto> = emptyList(),
    @Json(name = "loan_bal_amt") val loanBalAmt: Double? = null
)

@JsonClass(generateAdapter = true)
data class AllocationItemDto(
    val type: String? = null,
    @Json(name = "credit_trx") val creditTrx: String? = null,
    @Json(name = "alloc_no") val allocNo: String? = null,
    @Json(name = "alloc_date") val allocDate: String? = null,
    @Json(name = "credit_date") val creditDate: String? = null,
    @Json(name = "credit_doc") val creditDoc: String? = null,
    @Json(name = "or_no") val orNo: String? = null,
    @Json(name = "alloc_amt") val allocAmt: Double = 0.0,
    val descs: String? = null
)

@JsonClass(generateAdapter = true)
data class KprTrancheDto(
    val seq: Int = 0,
    val percen: Double? = null,
    @Json(name = "due_date") val dueDate: String? = null,
    @Json(name = "bill_no") val billNo: String? = null,
    @Json(name = "bill_date") val billDate: String? = null,
    @Json(name = "scheduled_amt") val scheduledAmt: Double? = null,
    val type: String? = null,
    @Json(name = "alloc_no") val allocNo: String? = null,
    @Json(name = "alloc_date") val allocDate: String? = null,
    @Json(name = "credit_date") val creditDate: String? = null,
    @Json(name = "alloc_amt") val allocAmt: Double = 0.0,
    @Json(name = "bal_amt") val balAmt: Double? = null,
    @Json(name = "is_disbursed") val isDisbursed: Boolean? = null,
    @Json(name = "bank_cd") val bankCd: String? = null,
    @Json(name = "financier_cd") val financierCd: String? = null,
    @Json(name = "bank_cd_raw") val bankCdRaw: String? = null,
    @Json(name = "financier_cd_raw") val financierCdRaw: String? = null,
    val descs: String? = null,
    @Json(name = "loan_bal_amt") val loanBalAmt: Double? = null
) {
    val effectiveScheduledAmt: Double
        get() = scheduledAmt ?: allocAmt

    val effectiveBalAmt: Double
        get() = balAmt ?: (effectiveScheduledAmt - allocAmt).coerceAtLeast(0.0)

    val effectiveIsDisbursed: Boolean
        get() = isDisbursed ?: (allocAmt > 0.0)

    val effectiveBankLabel: String?
        get() = bankCd?.trim()?.takeIf { it.isNotBlank() }
            ?: financierCd?.trim()?.takeIf { it.isNotBlank() }
}

@JsonClass(generateAdapter = true)
data class SalesFiltersResponse(
    val status: String = "",
    val data: SalesFiltersData = SalesFiltersData()
)

@JsonClass(generateAdapter = true)
data class SalesFiltersData(
    val years: List<Int> = emptyList(),
    val entities: List<EntityOptionDto> = emptyList(),
    val projects: List<ProjectOptionDto> = emptyList(),
    val categories: List<String> = emptyList(),
    val statuses: List<StatusOptionDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class EntityOptionDto(
    @Json(name = "entity_cd") val entityCd: String = "",
    @Json(name = "entity_name") val entityName: String? = null
)

@JsonClass(generateAdapter = true)
data class ProjectOptionDto(
    @Json(name = "project_no") val projectNo: String = "",
    @Json(name = "project_name") val projectName: String = "",
    @Json(name = "entity_cd") val entityCd: String = ""
)

@JsonClass(generateAdapter = true)
data class StatusOptionDto(
    val value: String = "",
    val label: String = ""
)
