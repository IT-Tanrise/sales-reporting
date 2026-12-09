package com.example.reporting_sales.data

import androidx.compose.ui.graphics.Color
import com.example.reporting_sales.data.remote.EntityOptionDto
import com.example.reporting_sales.data.remote.ProjectOptionDto
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesReportSummary
import com.example.reporting_sales.data.remote.StatusOptionDto
import com.example.reporting_sales.ui.theme.TanriseColors

enum class PaymentStatusType(
    val apiValue: String,
    val label: String,
    val color: Color,
    val bgColor: Color
) {
    LUNAS("lunas", "Lunas", TanriseColors.Positive, TanriseColors.PositiveBg),
    SEBAGIAN("sebagian", "Sebagian", TanriseColors.Amber, TanriseColors.AmberBg),
    BELUM_BAYAR("belum_bayar", "Belum Bayar", TanriseColors.Danger, TanriseColors.DangerBg);

    companion object {
        fun fromRaw(raw: String?): PaymentStatusType = when (raw?.lowercase()) {
            "lunas" -> LUNAS
            "sebagian" -> SEBAGIAN
            else -> BELUM_BAYAR
        }
    }
}

data class IfcaFilterState(
    val year: Int? = 2026,
    val month: Int? = null,
    val entityCd: String? = null,
    val entityLabel: String? = null,
    val projectNo: String? = null,
    val projectLabel: String? = null,
    val status: String? = null,
    val category: String? = null
)

data class IfcaFilterOptions(
    val years: List<Int> = listOf(2026, 2025, 2024, 2023),
    val entities: List<EntityOptionDto> = emptyList(),
    val projects: List<ProjectOptionDto> = emptyList(),
    val categories: List<String> = listOf(
        "Booking Fee",
        "DP",
        "Installment",
        "KPR",
        "Pelunasan",
        "Lainnya"
    ),
    val statuses: List<StatusOptionDto> = listOf(
        StatusOptionDto("lunas", "Lunas"),
        StatusOptionDto("sebagian", "Sebagian"),
        StatusOptionDto("belum_bayar", "Belum Bayar")
    )
)

data class StatusSummaryMetric(
    val type: PaymentStatusType,
    val unitCount: Int,
    val totalScheduled: Double,
    val totalRealized: Double,
    val totalOutstanding: Double
)

data class ProjectAnalyticsItem(
    val projectNo: String,
    val projectName: String,
    val unitCount: Int,
    val termCount: Int,
    val scheduled: Double,
    val realized: Double,
    val outstanding: Double,
    val collectionRate: Double,
    val sharePercent: Float,
    val color: Color,
    val entityCd: String = "",
    val entityName: String = "",
    val cashRealized: Double = 0.0,
    val cashOutstanding: Double = 0.0,
    val cashCollectionRate: Double = 0.0,
    val stockCount: Int? = null
)

data class CategoryAnalyticsItem(
    val category: String,
    val termCount: Int,
    val scheduled: Double,
    val realized: Double,
    val cashRealized: Double,
    val outstanding: Double,
    val collectionRate: Double,
    val color: Color
)

data class MonthlyCollectionPoint(
    val monthNumber: Int,
    val label: String,
    val scheduledMillions: Double,
    val realizedMillions: Double,
    val termCount: Int,
    val cashRealizedMillions: Double = 0.0
)

data class IfcaDashboardUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingPages: Boolean = false,
    val loadedPages: Int = 0,
    val totalPages: Int = 1,
    val errorMessage: String? = null,
    val isOfflineData: Boolean = false,
    val isFirestoreFallback: Boolean = false,
    val lastSyncedLocalAtEpochMs: Long? = null,
    val lastSyncedLocalLabel: String? = null,
    val offlineNoticeMessage: String? = null,
    val filterState: IfcaFilterState = IfcaFilterState(),
    val filterOptions: IfcaFilterOptions = IfcaFilterOptions(),
    val allEntities: List<EntityOptionDto> = emptyList(),
    val allProjects: List<ProjectOptionDto> = emptyList(),
    val summary: SalesReportSummary = SalesReportSummary(),
    val statusMetrics: List<StatusSummaryMetric> = emptyList(),
    val projectAnalytics: List<ProjectAnalyticsItem> = emptyList(),
    val categoryAnalytics: List<CategoryAnalyticsItem> = emptyList(),
    val monthlyTrend: List<MonthlyCollectionPoint> = emptyList(),
    val debtors: List<SalesDebtorDto> = emptyList(),
    val totalMatchingServer: Int = 0
)
