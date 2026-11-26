package com.example.reporting_sales

import com.example.reporting_sales.data.SmartSearchHelper
import com.example.reporting_sales.data.TransactionItem
import com.example.reporting_sales.data.TransactionStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class SmartSearchHelperTest {

    private fun sampleItem(
        id: String,
        clientName: String,
        projectName: String = "05. TP WEDI",
        unitNo: String = "A1",
        unitType: String = "GUDANG",
        salesName: String = "ANDHIKA",
        monthFull: String = "Agustus"
    ) = TransactionItem(
        id = id,
        rowNumber = 114,
        excelNo = 111,
        unitSummary = "$unitNo • $unitType",
        unitNo = unitNo,
        unitType = unitType,
        clientName = clientName,
        projectName = projectName,
        statusLabel = "Closing",
        monthNumber = 8,
        monthShort = "Agu",
        monthFull = monthFull,
        signDate = "2026-08-12",
        weekOfMonth = 2,
        rentStartDate = "2026-09-01",
        rentEndDate = "2027-09-01",
        rentDurationMonths = 12.0,
        qtyUnit = 2,
        dppAmount = 250000000L,
        ppnAmount = 27500000L,
        amount = 277500000L,
        paymentMethod = "CASH TRANSFER",
        salesType = "INHOUSE",
        salesName = salesName,
        status = TransactionStatus.SEWA
    )

    @Test
    fun partialAndFuzzySearchMatchesClientAndTokens() {
        val items = listOf(
            sampleItem("1", "PT AVIA AVIAN, TBK"),
            sampleItem("2", "PT MICO INTERNATIONAL TECHNOLOGY", projectName = "03. VOZA TOWER", unitNo = "16-I", unitType = "OFFICE"),
            sampleItem("3", "WAYAN WIRATNI", projectName = "02. KYO SOCIETY", unitNo = "O-312", unitType = "STUDIO")
        )

        assertEquals(listOf("1"), SmartSearchHelper.filterAndRank(items, "Avia").map { it.id })
        assertEquals(listOf("1"), SmartSearchHelper.filterAndRank(items, "pt avian").map { it.id })
        assertEquals(listOf("1"), SmartSearchHelper.filterAndRank(items, "avina").map { it.id })
        assertEquals(listOf("3"), SmartSearchHelper.filterAndRank(items, "kyo studio").map { it.id })
        assertEquals(listOf("2"), SmartSearchHelper.filterAndRank(items, "16-I").map { it.id })
        assertEquals(listOf("1"), SmartSearchHelper.filterAndRank(items, "agustus avian").map { it.id })
    }
}
