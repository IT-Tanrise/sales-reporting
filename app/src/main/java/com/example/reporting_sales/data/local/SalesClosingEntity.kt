package com.example.reporting_sales.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales_closings_2026")
data class SalesClosingEntity(
    @PrimaryKey val id: String,
    val rowNumber: Int,
    val excelNo: Int,
    val jenis: String,       // JUAL, SEWA, CANCEL
    val statusLabel: String, // Closing, Batal
    val monthNumber: Int,
    val monthShort: String,
    val monthFull: String,
    val signDate: String,
    val weekOfMonth: Int,
    val clientName: String,
    val unitNo: String,
    val unitType: String,
    val projectName: String,
    val rentStartDate: String,
    val rentEndDate: String,
    val rentDurationMonths: Double,
    val qtyUnit: Int,
    val dppAmount: Long,
    val ppnAmount: Long,
    val totalAmount: Long,
    val paymentMethod: String,
    val salesType: String,
    val salesName: String
)

@Entity(tableName = "sales_targets_2026")
data class SalesTargetEntity(
    @PrimaryKey val year: Int,
    val targetExclPpn: Long,
    val targetInclPpn: Long
)
