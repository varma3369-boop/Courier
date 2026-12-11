package com.example.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserRole
import com.example.data.prefs.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.t
import com.example.ui.MoversViewModel
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.CoolCanvas
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.VibrantBlue
import com.example.ui.theme.WarmOrangeTint

@Composable
fun AdminAuthScreen(
    viewModel: MoversViewModel,
    businessName: String,
    language: AppLanguage,
    adminExists: Boolean,
    onOpenCustomerApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    var phone by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var bizName by remember { mutableStateOf(businessName.ifBlank { "Apna Packers & Movers" }) }
    var otpInput by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf<String?>(null) }
    var otpSent by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CoolCanvas)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Dedicated Deep Navy SaaS Admin Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(DeepNavy, RoyalBlue)))
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PureWhite,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_apna_admin_logo_1797007950630),
                                contentDescription = "Apna Admin Logo",
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = language.t("Apna Control Panel", "अपना कंट्रोल पैनल"),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = language.t(
                                    "Admin & App Management Console",
                                    "एडमिन और ऐप मैनेजमेंट कंसोल"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                    LanguageTogglePill(
                        language = language,
                        onClick = { viewModel.toggleLanguage() }
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = SafetyOrange,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = businessName,
                                style = MaterialTheme.typography.titleSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = language.t(
                                    "Live-synced with Customer & Driver App • Super Admin & Staff RBAC",
                                    "ग्राहक और ड्राइवर ऐप के साथ लाइव सिंक • सुरक्षित एडमिन एक्सेस"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.86f)
                            )
                        }
                    }
                }
            }
        }

        // Auth Card
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SlateBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DeepNavy.copy(alpha = 0.08f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = DeepNavy
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (adminExists) {
                                    language.t("Admin Portal Sign In", "एडमिन पोर्टल लॉगिन")
                                } else {
                                    language.t("Initialize Super Admin", "सुपर एडमिन सेटअप करें")
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (adminExists) {
                                    language.t(
                                        "Super Admin & Staff Admins sign in with mobile & security PIN",
                                        "सुपर एडमिन और स्टाफ एडमिन मोबाइल व PIN से लॉगिन करें"
                                    )
                                } else {
                                    language.t(
                                        "First-time setup for the exclusive business owner account",
                                        "व्यवसाय के मालिक के लिए पहली बार एडमिन खाता सेटअप"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!adminExists) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmOrangeTint,
                            border = BorderStroke(1.dp, SafetyOrange.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = language.t(
                                    "Create your Super Admin credentials to control bookings, drivers, pricing, and live Customer App settings.",
                                    "बुकिंग, ड्राइवर, प्राइसिंग और लाइव ऐप सेटिंग्स को नियंत्रित करने के लिए सुपर एडमिन खाता बनाएं।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepNavy,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it.filter { ch -> ch.isDigit() }.take(10)
                            errorText = null
                        },
                        label = { Text(language.t("Admin 10-Digit Mobile *", "एडमिन 10-अंकीय मोबाइल *")) },
                        prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold) },
                        leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("standalone_admin_phone_input")
                    )

                    if (adminExists) {
                        OutlinedTextField(
                            value = pin,
                            onValueChange = {
                                pin = it.filter { ch -> ch.isDigit() }.take(6)
                                errorText = null
                            },
                            label = { Text(language.t("Admin Security PIN (4-6 digits) *", "एडमिन सुरक्षा PIN *")) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("standalone_admin_pin_input")
                        )

                        errorText?.let { err ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RoseContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = err,
                                    color = RoseDanger,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.loginOwnerAdmin(phone, pin) { errorText = it } },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("standalone_admin_login_button")
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(language.t("Sign In to Admin Console", "एडमिन कंसोल में लॉगिन करें"))
                        }
                    } else {
                        if (!otpSent) {
                            errorText?.let { err ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RoseContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = err,
                                        color = RoseDanger,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    viewModel.sendOtp(phone, UserRole.ADMIN) { code, _, err ->
                                        if (err != null) {
                                            errorText = err
                                        } else {
                                            generatedOtp = code
                                            otpSent = true
                                            errorText = null
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("standalone_admin_send_otp")
                            ) {
                                Icon(Icons.Default.Sms, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(AppStrings.sendOtp(language))
                            }
                        }

                        AnimatedVisibility(visible = otpSent) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (generatedOtp != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldContainer,
                                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = language.t(
                                                    "Verification OTP Generated: $generatedOtp",
                                                    "सत्यापन OTP प्राप्त हुआ: $generatedOtp"
                                                ),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = EmeraldSuccess
                                            )
                                            Text(
                                                text = language.t(
                                                    "Enter this 6-digit code below to verify ownership.",
                                                    "सत्यापन के लिए यह 6-अंकीय कोड नीचे दर्ज करें।"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6); errorText = null },
                                    label = { Text(language.t("Enter 6-Digit OTP *", "6-अंकीय OTP दर्ज करें *")) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("standalone_admin_otp_input")
                                )
                                OutlinedTextField(
                                    value = bizName,
                                    onValueChange = { bizName = it },
                                    label = { Text(language.t("Business Name", "व्यवसाय का नाम")) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = ownerName,
                                    onValueChange = { ownerName = it; errorText = null },
                                    label = { Text(language.t("Super Admin Full Name *", "मालिक का पूरा नाम *")) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("standalone_admin_name_input")
                                )
                                OutlinedTextField(
                                    value = pin,
                                    onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6); errorText = null },
                                    label = { Text(language.t("Set Security PIN (4-6 digits) *", "सुरक्षा PIN सेट करें (4-6 अंक) *")) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("standalone_admin_setup_pin")
                                )

                                errorText?.let { err ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = RoseContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = err,
                                            color = RoseDanger,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.setupOwnerAdmin(
                                            ownerName = ownerName,
                                            phone = phone,
                                            otp = otpInput,
                                            pin = pin,
                                            businessName = bizName,
                                            onError = { errorText = it }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("standalone_admin_create_button")
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(language.t("Create Super Admin & Enter Console", "सुपर एडमिन बनाएं और प्रवेश करें"))
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.sendOtp(phone, UserRole.ADMIN) { code, _, err ->
                                            if (err != null) errorText = err else generatedOtp = code
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(language.t("Resend OTP", "OTP पुनः भेजें"))
                                }
                            }
                        }
                    }
                }
            }

            // Clean cross-launcher button for convenience
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = onOpenCustomerApp,
                    modifier = Modifier.testTag("switch_to_customer_app_button")
                ) {
                    Text(
                        text = language.t(
                            "Open Apna Packers & Movers (Customer / Driver App)",
                            "ग्राहक / ड्राइवर ऐप खोलें"
                        ),
                        color = VibrantBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = VibrantBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
