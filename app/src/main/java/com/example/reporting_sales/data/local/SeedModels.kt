package com.example.reporting_sales.data.local

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SeedPayload(
    val year: Int,
    val targetExclPpn: Long,
    val targetInclPpn: Long,
    val records: List<SeedRecord>
)

@JsonClass(generateAdapter = true)
data class SeedRecord(
    val id: String,
    val rowNumber: Int,
    val excelNo: Int,
    val jenis: String,
    val statusLabel: String,
    val monthNumber: Int,
    val monthShort: String,
    val monthFull: String,
    val signDate: String = "",
    val weekOfMonth: Int = 0,
    val clientName: String = "",
    val unitNo: String = "",
    val unitType: String = "",
    val projectName: String = "",
    val rentStartDate: String = "",
    val rentEndDate: String = "",
    val rentDurationMonths: Double = 0.0,
    val qtyUnit: Int = 1,
    val dppAmount: Long = 0L,
    val ppnAmount: Long = 0L,
    val totalAmount: Long = 0L,
    val paymentMethod: String = "",
    val salesType: String = "",
    val salesName: String = ""
) {
    fun toEntity(): SalesClosingEntity = SalesClosingEntity(
        id = id,
        rowNumber = rowNumber,
        excelNo = excelNo,
        jenis = jenis,
        statusLabel = statusLabel,
        monthNumber = monthNumber,
        monthShort = monthShort,
        monthFull = monthFull,
        signDate = signDate,
        weekOfMonth = weekOfMonth,
        clientName = clientName,
        unitNo = unitNo,
        unitType = unitType,
        projectName = projectName,
        rentStartDate = rentStartDate,
        rentEndDate = rentEndDate,
        rentDurationMonths = rentDurationMonths,
        qtyUnit = qtyUnit,
        dppAmount = dppAmount,
        ppnAmount = ppnAmount,
        totalAmount = totalAmount,
        paymentMethod = paymentMethod,
        salesType = salesType,
        salesName = salesName
    )
}
