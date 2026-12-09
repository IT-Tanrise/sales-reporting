package com.example.reporting_sales.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class AuthUiState(
    val isAuthenticated: Boolean = false,
    val userEmail: String = "",
    val userDisplayName: String = "",
    val avatarUri: String? = null,
    val isSubmitting: Boolean = false,
    val isUpdatingProfile: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val profileMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val prefs = application.getSharedPreferences("tanrise_owner_profile", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(buildStateFromUser(auth.currentUser))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _uiState.update { current ->
            val rebuilt = buildStateFromUser(user)
            current.copy(
                isAuthenticated = rebuilt.isAuthenticated,
                userEmail = rebuilt.userEmail,
                userDisplayName = rebuilt.userDisplayName,
                avatarUri = rebuilt.avatarUri,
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
                _uiState.update { buildStateFromUser(user) }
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

    fun updateDisplayName(newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(profileMessage = "Nama tidak boleh kosong.") }
            return
        }
        val user = auth.currentUser
        val userKey = userStorageKey(user)

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingProfile = true, profileMessage = null) }
            prefs.edit().putString("name_$userKey", trimmed).apply()

            if (user != null) {
                runCatching {
                    val req = UserProfileChangeRequest.Builder()
                        .setDisplayName(trimmed)
                        .build()
                    user.updateProfile(req).awaitResult()
                }
            }

            _uiState.update {
                it.copy(
                    userDisplayName = trimmed,
                    isUpdatingProfile = false,
                    profileMessage = "Nama profil berhasil diperbarui."
                )
            }
        }
    }

    fun updateAvatar(sourceUri: Uri) {
        val user = auth.currentUser
        val userKey = userStorageKey(user)
        val appContext = getApplication<Application>()

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingProfile = true, profileMessage = null) }
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val dir = File(appContext.filesDir, "avatars").apply { mkdirs() }
                    dir.listFiles()?.forEach { old ->
                        if (old.name.startsWith("avatar_${userKey}_")) {
                            old.delete()
                        }
                    }
                    val destFile = File(dir, "avatar_${userKey}_${System.currentTimeMillis()}.jpg")
                    appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@withContext null
                    Uri.fromFile(destFile).toString()
                }.getOrNull()
            }

            if (savedPath != null) {
                prefs.edit().putString("avatar_$userKey", savedPath).apply()
                _uiState.update {
                    it.copy(
                        avatarUri = savedPath,
                        isUpdatingProfile = false,
                        profileMessage = "Foto profil berhasil diperbarui."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isUpdatingProfile = false,
                        profileMessage = "Gagal membaca gambar yang dipilih."
                    )
                }
            }
        }
    }

    fun removeAvatar() {
        val user = auth.currentUser
        val userKey = userStorageKey(user)
        prefs.edit().remove("avatar_$userKey").apply()
        _uiState.update {
            it.copy(
                avatarUri = null,
                profileMessage = "Foto profil dikembalikan ke inisial."
            )
        }
    }

    fun clearProfileMessage() {
        _uiState.update { it.copy(profileMessage = null) }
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

    private fun userStorageKey(user: FirebaseUser?): String {
        val raw = user?.uid ?: user?.email ?: "owner"
        return raw.replace(Regex("[^A-Za-z0-9_]"), "_")
    }

    private fun buildStateFromUser(user: FirebaseUser?): AuthUiState {
        if (user == null) return AuthUiState(isAuthenticated = false)
        val userKey = userStorageKey(user)
        val savedName = prefs.getString("name_$userKey", null)?.takeIf { it.isNotBlank() }
        val resolvedName = savedName ?: user.displayName.orEmpty()
        val savedAvatar = prefs.getString("avatar_$userKey", null)?.takeIf { uriStr ->
            val path = Uri.parse(uriStr).path
            path != null && File(path).exists()
        }
        return AuthUiState(
            isAuthenticated = true,
            userEmail = user.email.orEmpty(),
            userDisplayName = resolvedName,
            avatarUri = savedAvatar
        )
    }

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
