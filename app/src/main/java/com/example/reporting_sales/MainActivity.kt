package com.example.reporting_sales

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reporting_sales.ui.AuthViewModel
import com.example.reporting_sales.ui.LoginScreen
import com.example.reporting_sales.ui.SalesDashboardScreen
import com.example.reporting_sales.ui.theme.Reporting_salesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            Reporting_salesTheme {
                val authViewModel: AuthViewModel = viewModel()
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()

                Crossfade(
                    targetState = authState.isAuthenticated,
                    label = "auth_gate"
                ) { isAuthenticated ->
                    if (isAuthenticated) {
                        SalesDashboardScreen(
                            userEmail = authState.userEmail,
                            userDisplayName = authState.userDisplayName,
                            avatarUri = authState.avatarUri,
                            isUpdatingProfile = authState.isUpdatingProfile,
                            profileMessage = authState.profileMessage,
                            onUpdateDisplayName = authViewModel::updateDisplayName,
                            onUpdateAvatar = authViewModel::updateAvatar,
                            onRemoveAvatar = authViewModel::removeAvatar,
                            onClearProfileMessage = authViewModel::clearProfileMessage,
                            onSignOut = authViewModel::signOut
                        )
                    } else {
                        LoginScreen(
                            uiState = authState,
                            onSignIn = authViewModel::signIn,
                            onForgotPassword = authViewModel::sendPasswordReset,
                            onClearMessages = authViewModel::clearMessages
                        )
                    }
                }
            }
        }
    }
}
