package com.example.reporting_sales.data

import android.content.Context
import com.example.reporting_sales.data.local.AppDatabase
import com.example.reporting_sales.data.local.SalesClosingEntity
import com.example.reporting_sales.data.local.SalesTargetEntity
import com.example.reporting_sales.data.local.SeedPayload
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SalesRepository(private val context: Context) {

    private val database = AppDatabase.getInstance(context)
    private val salesDao = database.salesDao()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun observeClosings(): Flow<List<SalesClosingEntity>> = salesDao.observeAllClosings()

    fun observeTarget(): Flow<SalesTargetEntity?> = salesDao.observeTarget()

    /**
     * Mengisi database Room lokal dari file sales_2026.json (sheet 2026 Sold & Rent All Project)
     * jika database masih kosong.
     *
     * Nanti saat deployment ke SQL Server internal:
     * Tambahkan fungsi syncFromSqlServerApi() menggunakan Retrofit untuk memperbarui Room.
     */
    suspend fun ensureLocalSeeded() = withContext(Dispatchers.IO) {
        if (salesDao.countClosings() > 0) return@withContext

        val jsonText = context.assets.open("sales_2026.json")
            .bufferedReader()
            .use { it.readText() }

        val adapter = moshi.adapter(SeedPayload::class.java)
        val payload = adapter.fromJson(jsonText) ?: return@withContext

        val entities = payload.records.map { it.toEntity() }
        salesDao.insertClosings(entities)
        salesDao.insertTarget(
            SalesTargetEntity(
                year = payload.year,
                targetExclPpn = payload.targetExclPpn,
                targetInclPpn = payload.targetInclPpn
            )
        )
    }
}
