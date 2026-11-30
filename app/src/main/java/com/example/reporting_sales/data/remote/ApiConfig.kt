package com.example.reporting_sales.data.remote

enum class ApiEnvironment {
    DEVELOPMENT,
    PRODUCTION
}

/**
 * Konfigurasi terpusat Base URL API Laravel.
 *
 * Cara mengganti environment:
 * 1. DEVELOPMENT (server lokal / laptop):
 *    Pastikan [CURRENT_ENV] = [ApiEnvironment.DEVELOPMENT] dan sesuaikan [DEV_BASE_URL]
 *    (misal "http://127.0.0.1:8000/" via `adb reverse tcp:8000 tcp:8000`,
 *    "http://10.0.2.2:8000/" untuk emulator, atau IP LAN laptop untuk HP fisik).
 * 2. PRODUCTION:
 *    Ubah [CURRENT_ENV] = [ApiEnvironment.PRODUCTION] dan isi [PROD_BASE_URL]
 *    dengan IP atau domain server Laravel production Anda.
 */
object ApiConfig {

    val CURRENT_ENV: ApiEnvironment = ApiEnvironment.DEVELOPMENT

    // Base URL untuk development lokal
    const val DEV_BASE_URL: String = "http://127.0.0.1:8000/"

    // Fallback otomatis untuk Android Emulator jika 127.0.0.1:8000 belum di-adb-reverse
    const val EMULATOR_FALLBACK_URL: String = "http://10.0.2.2:8000/"

    // Base URL untuk production (ganti dengan IP atau domain server production)
    const val PROD_BASE_URL: String = "http://192.168.1.100:8000/"

    val BASE_URL: String
        get() = normalizeBaseUrl(
            when (CURRENT_ENV) {
                ApiEnvironment.DEVELOPMENT -> DEV_BASE_URL
                ApiEnvironment.PRODUCTION -> PROD_BASE_URL
            }
        )

    fun normalizeBaseUrl(raw: String): String {
        var cleaned = raw.trim()
        if (cleaned.isEmpty()) return DEV_BASE_URL
        if (!cleaned.startsWith("http://") && !cleaned.startsWith("https://")) {
            cleaned = "http://$cleaned"
        }
        if (!cleaned.endsWith("/")) {
            cleaned = "$cleaned/"
        }
        return cleaned
    }
}
