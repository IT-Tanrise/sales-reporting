package com.example.reporting_sales.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Interceptor
import okhttp3.Response
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.time.Duration.Companion.seconds

/**
 * Provides Firebase ID Tokens (JWT) for authenticating future GET requests
 * to the company's SQL Server REST API via `Authorization: Bearer <token>`.
 */
class FirebaseTokenProvider(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    val currentUserUid: String?
        get() = auth.currentUser?.uid

    val currentUserEmail: String?
        get() = auth.currentUser?.email

    suspend fun getIdToken(forceRefresh: Boolean = false): String? {
        val user = auth.currentUser ?: return null
        return suspendCancellableCoroutine { continuation ->
            user.getIdToken(forceRefresh)
                .addOnSuccessListener { result ->
                    if (continuation.isActive) {
                        continuation.resume(result.token)
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }
        }
    }
}

/**
 * OkHttp interceptor ready to be plugged into Retrofit when connecting to SQL Server API.
 */
class FirebaseAuthInterceptor(
    private val tokenProvider: FirebaseTokenProvider = FirebaseTokenProvider()
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = runCatching {
            runBlocking {
                withTimeoutOrNull(5.seconds) {
                    tokenProvider.getIdToken(forceRefresh = false)
                }
            }
        }.getOrNull()

        val authenticatedRequest = if (!token.isNullOrBlank()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }
        return chain.proceed(authenticatedRequest)
    }
}
