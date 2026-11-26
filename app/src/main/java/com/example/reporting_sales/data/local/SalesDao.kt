package com.example.reporting_sales.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SalesDao {

    @Query("SELECT * FROM sales_closings_2026 ORDER BY monthNumber DESC, signDate DESC, excelNo DESC")
    fun observeAllClosings(): Flow<List<SalesClosingEntity>>

    @Query("SELECT * FROM sales_targets_2026 LIMIT 1")
    fun observeTarget(): Flow<SalesTargetEntity?>

    @Query("SELECT COUNT(*) FROM sales_closings_2026")
    suspend fun countClosings(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClosings(items: List<SalesClosingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarget(item: SalesTargetEntity)
}
