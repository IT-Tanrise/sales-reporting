package com.example.reporting_sales.data

import androidx.compose.ui.graphics.Color

enum class MonthFilter(val monthNumber: Int?, val shortLabel: String, val fullLabel: String) {
    ALL(null, "Semua", "Semua Bulan"),
    JAN(1, "Jan", "Januari"),
    FEB(2, "Feb", "Februari"),
    MAR(3, "Mar", "Maret"),
    APR(4, "Apr", "April"),
    MEI(5, "Mei", "Mei"),
    JUN(6, "Jun", "Juni"),
    JUL(7, "Jul", "Juli"),
    AGU(8, "Agu", "Agustus"),
    SEP(9, "Sep", "September"),
    OKT(10, "Okt", "Oktober"),
    NOV(11, "Nov", "November"),
    DES(12, "Des", "Desember")
}

enum class StatusFilter(val rawJenis: String?, val label: String) {
    ALL(null, "Semua"),
    JUAL("JUAL", "Jual"),
    SEWA("SEWA", "Sewa"),
    CANCEL("CANCEL", "Batal")
}

enum class TransactionStatus(val label: String, val color: Color, val bgColor: Color) {
    JUAL("JUAL", Color(0xFF0B7066), Color(0xFFD1FAE5)),
    SEWA("SEWA", Color(0xFF0284C7), Color(0xFFE0F2FE)),
    CANCEL("BATAL", Color(0xFFE11D48), Color(0xFFFFE4E6));

    companion object {
        fun fromRaw(raw: String): TransactionStatus {
            return when (raw.uppercase()) {
                "SEWA" -> SEWA
                "CANCEL" -> CANCEL
                else -> JUAL
            }
        }
    }
}

data class ChartDataPoint(
    val label: String,
    val monthNumber: Int,
    val dppMillions: Double,
    val ppnMillions: Double,
    val revenue: Double, // Total inc. TAX in Millions
    val target: Double,  // Target in Millions
    val orders: Int      // Net unit count
)

data class CategoryShare(
    val rawProjectName: String,
    val name: String,
    val percentage: Float,
    val dppAmount: Long,
    val ppnAmount: Long,
    val totalAmount: Long,
    val jualUnits: Int,
    val sewaUnits: Int,
    val cancelUnits: Int,
    val dealsCount: Int, // Net unit count
    val color: Color
)

data class SalesRepresentative(
    val id: String,
    val name: String,
    val region: String, // Tipe Sales (INHOUSE / AGENT)
    val totalDpp: Long,
    val totalPpn: Long,
    val totalSales: Long, // Total inc. TAX
    val dealsClosed: Int,
    val targetPercentage: Int,
    val rank: Int
)

data class TransactionItem(
    val id: String,
    val rowNumber: Int,
    val excelNo: Int,
    val unitSummary: String,
    val unitNo: String,
    val unitType: String,
    val clientName: String,
    val projectName: String,
    val statusLabel: String, // Closing / Batal
    val monthNumber: Int,
    val monthShort: String,
    val monthFull: String,
    val signDate: String,
    val weekOfMonth: Int,
    val rentStartDate: String,
    val rentEndDate: String,
    val rentDurationMonths: Double,
    val qtyUnit: Int,
    val dppAmount: Long,
    val ppnAmount: Long,
    val amount: Long, // Total inc. TAX
    val paymentMethod: String,
    val salesType: String,
    val salesName: String,
    val status: TransactionStatus
)

data class SalesDashboardState(
    val isLoading: Boolean = true,
    val selectedMonth: MonthFilter = MonthFilter.ALL,
    val selectedStatus: StatusFilter = StatusFilter.ALL,
    val selectedProject: String? = null, // null = Semua Proyek
    val availableProjects: List<String> = emptyList(),
    val totalRecordsInDb: Int = 0,
    val netDpp: Long = 0L,
    val netPpn: Long = 0L,
    val totalRevenue: Long = 0L, // Net Total inc. TAX (DPP + PPN)
    val grossDpp: Long = 0L,
    val grossPpn: Long = 0L,
    val grossTotalIncTax: Long = 0L,
    val cancelDpp: Long = 0L,
    val cancelPpn: Long = 0L,
    val cancelTotalIncTax: Long = 0L,
    val targetExclPpn: Long = 0L,
    val targetRevenue: Long = 0L, // Target inc. PPN
    val targetAchievedPercent: Int = 0,
    val totalOrders: Int = 0,     // Total baris transaksi terfilter
    val netUnits: Int = 0,        // Total Qty Unit (termasuk pengurangan batal)
    val jualUnits: Int = 0,
    val sewaUnits: Int = 0,
    val cancelUnits: Int = 0,
    val jualDpp: Long = 0L,
    val jualTotalIncTax: Long = 0L,
    val sewaDpp: Long = 0L,
    val sewaTotalIncTax: Long = 0L,
    val averageOrderValue: Long = 0L,
    val chartData: List<ChartDataPoint> = emptyList(),
    val categoryShares: List<CategoryShare> = emptyList(),
    val topSalesReps: List<SalesRepresentative> = emptyList(),
    val recentTransactions: List<TransactionItem> = emptyList()
)
