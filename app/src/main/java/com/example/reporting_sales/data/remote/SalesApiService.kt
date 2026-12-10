package com.example.reporting_sales.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface SalesApiService {

    @GET("api/mobile/sales-report")
    suspend fun getSalesReport(
        @Query("year") year: Int? = null,
        @Query("month") month: Int? = null,
        @Query("entity_cd") entityCd: String? = null,
        @Query("project_no") projectNo: String? = null,
        @Query("status") status: String? = null,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("include_schedules") includeSchedules: Int? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 100
    ): SalesReportResponse

    @GET("api/mobile/sales-report/filters")
    suspend fun getFilters(
        @Query("year") year: Int? = null,
        @Query("entity_cd") entityCd: String? = null
    ): SalesFiltersResponse

    companion object {
        private val moshi: Moshi by lazy {
            Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
        }

        private val okHttpClient: OkHttpClient by lazy {
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            OkHttpClient.Builder()
                .addInterceptor(FirebaseAuthInterceptor())
                .addInterceptor(logger)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(25, TimeUnit.SECONDS)
                .build()
        }

        fun create(baseUrl: String = ApiConfig.BASE_URL): SalesApiService {
            val normalized = ApiConfig.normalizeBaseUrl(baseUrl)
            return Retrofit.Builder()
                .baseUrl(normalized)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(SalesApiService::class.java)
        }
    }
}
