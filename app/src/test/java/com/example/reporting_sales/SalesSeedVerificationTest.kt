package com.example.reporting_sales

import com.example.reporting_sales.data.local.SeedPayload
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SalesSeedVerificationTest {

    @Test
    fun seed2026TotalsMatchExcelSubtotal() {
        val candidates = listOf(
            File("src/main/assets/sales_2026.json"),
            File("app/src/main/assets/sales_2026.json")
        )
        val file = candidates.firstOrNull { it.exists() }
        assertTrue("sales_2026.json should exist", file != null)

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val payload = moshi.adapter(SeedPayload::class.java).fromJson(file!!.readText())!!

        assertEquals(2026, payload.year)
        assertEquals(146, payload.records.size)
        assertEquals(83_942_743_898L, payload.records.sumOf { it.totalAmount })
    }
}
