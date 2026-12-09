package com.example.reporting_sales.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object SalesDummyData {

    fun formatRupiah(amount: Long, concise: Boolean = false): String {
        val sign = if (amount < 0) "-" else ""
        val absVal = abs(amount)

        if (concise) {
            return when {
                absVal >= 1_000_000_000_000L -> {
                    val t = absVal.toDouble() / 1_000_000_000_000.0
                    String.format(Locale.US, "%sRp %.2f T", sign, t)
                }
                absVal >= 1_000_000_000L -> {
                    val b = absVal.toDouble() / 1_000_000_000.0
                    String.format(Locale.US, "%sRp %.2f B", sign, b)
                }
                absVal >= 1_000_000L -> {
                    val m = absVal.toDouble() / 1_000_000.0
                    String.format(Locale.US, "%sRp %.1f M", sign, m)
                }
                else -> {
                    val formatter = NumberFormat.getNumberInstance(Locale.US)
                    "${sign}Rp " + formatter.format(absVal)
                }
            }
        }
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "${sign}Rp " + formatter.format(absVal)
    }
}
