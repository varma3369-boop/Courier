package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppControlConfigEntity
import com.example.data.local.BusinessSettingsEntity
import com.example.data.local.UserRole
import com.example.data.prefs.AppLanguage
import com.example.domain.IntentHelpers
import com.example.domain.t
import com.example.ui.MoversViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.customer.CustomerShell
import com.example.ui.driver.DriverShell
import com.example.ui.theme.ApnaMoversTheme
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateBorder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApnaMoversTheme {
                ApnaMoversRoot()
            }
        }
    }
}

@Composable
fun ApnaMoversRoot(viewModel: MoversViewModel = viewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val settings by viewModel.businessSettings.collectAsStateWithLifecycle()
    val appControlConfig by viewModel.appControlConfig.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val openAdminApp = {
        val intent = Intent(context, AdminMainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(intent)
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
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
            if (appControlConfig.maintenanceModeEnabled) {
                MaintenanceModeScreen(
                    config = appControlConfig,
                    settings = settings,
                    language = language,
                    onOpenAdminApp = openAdminApp
                )
            } else {
                val user = currentUser
                val role = user?.let { runCatching { UserRole.valueOf(it.role) }.getOrDefault(UserRole.CUSTOMER) }
                if (user == null || role == UserRole.ADMIN) {
                    AuthScreen(
                        viewModel = viewModel,
                        language = language,
                        allowCustomerRegistration = appControlConfig.allowCustomerRegistration,
                        onOpenAdminApp = openAdminApp
                    )
                } else {
                    when (role) {
                        UserRole.CUSTOMER -> CustomerShell(
                            viewModel = viewModel,
                            user = user,
                            language = language
                        )
                        UserRole.DRIVER -> DriverShell(
                            viewModel = viewModel,
                            driver = user,
                            language = language
                        )
                        else -> AuthScreen(
                            viewModel = viewModel,
                            language = language,
                            allowCustomerRegistration = appControlConfig.allowCustomerRegistration,
                            onOpenAdminApp = openAdminApp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MaintenanceModeScreen(
    config: AppControlConfigEntity,
    settings: BusinessSettingsEntity,
    language: AppLanguage,
    onOpenAdminApp: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = RoseContainer,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.BuildCircle,
                            contentDescription = "Maintenance Mode",
                            tint = RoseDanger,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Text(
                    text = language.t("Scheduled Maintenance", "ऐप मेंटेनेंस में है"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = config.maintenanceMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            IntentHelpers.openWhatsAppSupport(
                                context,
                                settings.whatsappNumber,
                                "Hello ${settings.businessName}, I need help with a booking."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                    OutlinedButton(
                        onClick = { IntentHelpers.dialPhone(context, settings.supportPhone) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(language.t("Call", "कॉल"))
                    }
                }
                TextButton(
                    onClick = onOpenAdminApp,
                    modifier = Modifier.testTag("maintenance_open_admin_app")
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(language.t("Business Owner? Open Apna Admin App", "एडमिन ऐप खोलें"), color = DeepNavy)
                }
            }
        }
    }
}
