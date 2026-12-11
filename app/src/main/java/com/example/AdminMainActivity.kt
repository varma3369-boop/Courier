package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MoversViewModel
import com.example.ui.admin.AdminAuthScreen
import com.example.ui.admin.AdminShell
import com.example.ui.theme.ApnaMoversTheme

class AdminMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApnaMoversTheme {
                ApnaAdminAppRoot()
            }
        }
    }
}

@Composable
fun ApnaAdminAppRoot(viewModel: MoversViewModel = viewModel()) {
    val currentAdmin by viewModel.currentAdmin.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val adminCount by viewModel.adminCount.collectAsStateWithLifecycle()
    val settings by viewModel.businessSettings.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val openCustomerDriverApp = {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(intent)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { outerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = outerPadding.calculateBottomPadding())
        ) {
            val admin = currentAdmin
            if (admin == null) {
                AdminAuthScreen(
                    viewModel = viewModel,
                    businessName = settings.businessName,
                    language = language,
                    adminExists = adminCount > 0,
                    onOpenCustomerApp = openCustomerDriverApp
                )
            } else {
                AdminShell(
                    viewModel = viewModel,
                    admin = admin,
                    language = language,
                    onOpenCustomerApp = openCustomerDriverApp
                )
            }
        }
    }
}
