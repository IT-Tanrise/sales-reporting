package com.example.reporting_sales.ui

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class AuthUiState(
    val isAuthenticated: Boolean = false,
    val userEmail: String = "",
    val userDisplayName: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(buildStateFromUser(auth.currentUser))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _uiState.update { current ->
            current.copy(
                isAuthenticated = user != null,
                userEmail = user?.email.orEmpty(),
                userDisplayName = user?.displayName.orEmpty(),
                isSubmitting = false
            )
        }
    }

    init {
        auth.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authStateListener)
    }

    fun signIn(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Email wajib diisi.", infoMessage = null) }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update { it.copy(errorMessage = "Format email tidak valid.", infoMessage = null) }
            return
        }
        if (password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Password wajib diisi.", infoMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }
            runCatching {
                auth.signInWithEmailAndPassword(trimmedEmail, password).awaitResult()
            }.onSuccess { result ->
                val user = result.user ?: auth.currentUser
                _uiState.update {
                    it.copy(
                        isAuthenticated = user != null,
                        userEmail = user?.email.orEmpty(),
                        userDisplayName = user?.displayName.orEmpty(),
                        isSubmitting = false,
                        errorMessage = null,
                        infoMessage = null
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = mapAuthError(throwable),
                        infoMessage = null
                    )
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Masukkan email akun Anda terlebih dahulu untuk reset password.",
                    infoMessage = null
                )
            }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            _uiState.update {
                it.copy(
                    errorMessage = "Format email tidak valid.",
                    infoMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }
            runCatching {
                auth.sendPasswordResetEmail(trimmedEmail).awaitResult()
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = null,
                        infoMessage = "Link reset password telah dikirim ke $trimmedEmail."
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = mapAuthError(throwable),
                        infoMessage = null
                    )
                }
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _uiState.update {
            AuthUiState(isAuthenticated = false)
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    private fun buildStateFromUser(user: FirebaseUser?): AuthUiState = AuthUiState(
        isAuthenticated = user != null,
        userEmail = user?.email.orEmpty(),
        userDisplayName = user?.displayName.orEmpty()
    )

    private fun mapAuthError(throwable: Throwable): String {
        return when (throwable) {
            is FirebaseNetworkException -> "Tidak ada koneksi internet. Periksa jaringan Anda."
            is FirebaseTooManyRequestsException -> "Terlalu banyak percobaan login. Silakan tunggu beberapa saat."
            is FirebaseAuthException -> when (throwable.errorCode) {
                "ERROR_INVALID_EMAIL" -> "Format email tidak valid."
                "ERROR_WRONG_PASSWORD",
                "ERROR_INVALID_CREDENTIAL",
                "ERROR_USER_NOT_FOUND" -> "Email atau password salah."
                "ERROR_USER_DISABLED" -> "Akun ini telah dinonaktifkan. Hubungi administrator."
                "ERROR_OPERATION_NOT_ALLOWED" -> "Login Email/Password belum diaktifkan di Firebase Console."
                "ERROR_TOO_MANY_REQUESTS" -> "Terlalu banyak percobaan login. Silakan tunggu beberapa saat."
                else -> "Autentikasi gagal (${throwable.errorCode})."
            }
            else -> throwable.localizedMessage ?: "Terjadi kesalahan saat proses autentikasi."
        }
    }

    private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { result ->
            if (continuation.isActive) {
                continuation.resume(result)
            }
        }
        addOnFailureListener { exception ->
            if (continuation.isActive) {
                continuation.resumeWithException(exception)
            }
        }
    }
}
