package com.example.ui.auth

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
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserRole
import com.example.data.prefs.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.t
import com.example.ui.MoversViewModel
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.VibrantBlue
import com.example.ui.theme.WarmOrangeTint

@Composable
fun AuthScreen(
    viewModel: MoversViewModel,
    language: AppLanguage,
    allowCustomerRegistration: Boolean = true,
    onOpenAdminApp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedRole by remember { mutableStateOf(UserRole.CUSTOMER) }
    var phone by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var generatedOtpPreview by remember { mutableStateOf<String?>(null) }
    var existingAccount by remember { mutableStateOf<UserAccountEntity?>(null) }
    var otpSent by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Delhi NCR") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun resetRoleState(role: UserRole) {
        selectedRole = role
        otpSent = false
        generatedOtpPreview = null
        existingAccount = null
        otpInput = ""
        errorText = null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bold Blue & Orange Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(DeepNavy, RoyalBlue, VibrantBlue))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhite,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_apna_movers_logo_1797006249840),
                                    contentDescription = "App Logo",
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = AppStrings.appTitle(language),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                                Text(
                                    text = language.t("Pan-India Relocation Partner", "पूरे भारत में शिफ्टिंग पार्टनर"),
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

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_moving_1797006250448),
                            contentDescription = "Packers & Movers Banner",
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.CenterEnd,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(DeepNavy.copy(alpha = 0.88f), DeepNavy.copy(alpha = 0.25f), RoyalBlue.copy(alpha = 0.05f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(16.dp)
                                .fillMaxWidth(0.65f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SafetyOrange
                            ) {
                                Text(
                                    text = language.t("100% SAFE SHIFTING", "100% सुरक्षित शिफ्टिंग"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = language.t("Home, Office & Vehicle Relocation", "घर, ऑफिस और वाहन शिफ्टिंग"),
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite
                            )
                        }
                    }
                }
            }

            // Auth Card (Customer & Driver)
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = language.t("Select Account Type", "खाता प्रकार चुनें"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val roles = listOf(
                        Triple(UserRole.CUSTOMER, AppStrings.customerRole(language), Icons.Default.Person),
                        Triple(UserRole.DRIVER, AppStrings.driverRole(language), Icons.Default.LocalShipping)
                    )
                    roles.forEach { (role, label, icon) ->
                        val selected = selectedRole == role
                        FilterChip(
                            selected = selected,
                            onClick = { resetRoleState(role) },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = PureWhite,
                                selectedLeadingIconColor = PureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("role_chip_${role.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val headerTitle = when (selectedRole) {
                            UserRole.CUSTOMER -> language.t("Customer Mobile OTP Login", "ग्राहक मोबाइल OTP लॉगिन")
                            else -> language.t("Driver & Staff OTP Login", "ड्राइवर और स्टाफ OTP लॉगिन")
                        }

                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = RoyalBlue
                        )

                        if (selectedRole == UserRole.CUSTOMER && !allowCustomerRegistration) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = WarmOrangeTint,
                                border = BorderStroke(1.dp, SafetyOrange.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = language.t(
                                        "New customer sign-ups are temporarily paused by Admin. Existing customers can still sign in.",
                                        "नए ग्राहक पंजीकरण अस्थायी रूप से बंद हैं। मौजूदा ग्राहक लॉगिन कर सकते हैं।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DeepNavy,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        if (selectedRole == UserRole.DRIVER) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkyBlueTint
                            ) {
                                Text(
                                    text = language.t(
                                        "Drivers registered in the Apna Admin App can sign in using their mobile number and OTP.",
                                        "एडमिन ऐप में पंजीकृत ड्राइवर अपने मोबाइल नंबर और OTP से लॉगिन कर सकते हैं।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoyalBlue,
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
                            label = { Text(language.t("10-Digit Mobile Number", "10-अंकीय मोबाइल नंबर")) },
                            prefix = { Text("+91 ", fontWeight = FontWeight.SemiBold) },
                            leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_input")
                        )

                        if (!otpSent) {
                            if (errorText != null) {
                                ErrorBanner(errorText!!)
                            }

                            Button(
                                onClick = {
                                    viewModel.sendOtp(phone, selectedRole) { code, existing, err ->
                                        if (err != null) {
                                            errorText = err
                                        } else {
                                            generatedOtpPreview = code
                                            existingAccount = existing
                                            otpSent = true
                                            errorText = null
                                            if (existing != null) {
                                                fullName = existing.fullName
                                                email = existing.email
                                                city = existing.city
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("send_otp_button")
                            ) {
                                Icon(Icons.Default.Sms, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(AppStrings.sendOtp(language))
                            }
                        }

                        AnimatedVisibility(visible = otpSent) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (generatedOtpPreview != null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldContainer,
                                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = language.t(
                                                    "Verification OTP Generated: $generatedOtpPreview",
                                                    "सत्यापन OTP प्राप्त हुआ: $generatedOtpPreview"
                                                ),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = EmeraldSuccess
                                            )
                                            Text(
                                                text = language.t(
                                                    "Enter this 6-digit code below (valid for 5 mins).",
                                                    "नीचे यह 6-अंकीय कोड दर्ज करें (5 मिनट के लिए मान्य)।"
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = {
                                        otpInput = it.filter { ch -> ch.isDigit() }.take(6)
                                        errorText = null
                                    },
                                    label = { Text(language.t("Enter 6-Digit OTP", "6-अंकीय OTP दर्ज करें")) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("otp_input")
                                )

                                if (selectedRole == UserRole.CUSTOMER && existingAccount == null) {
                                    Text(
                                        text = language.t("New Customer Registration", "नया ग्राहक पंजीकरण"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = RoyalBlue
                                    )
                                    OutlinedTextField(
                                        value = fullName,
                                        onValueChange = { fullName = it },
                                        label = { Text(language.t("Full Name *", "पूरा नाम *")) },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("customer_name_input")
                                    )
                                    OutlinedTextField(
                                        value = city,
                                        onValueChange = { city = it },
                                        label = { Text(language.t("Your City", "आपका शहर")) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = email,
                                        onValueChange = { email = it },
                                        label = { Text(language.t("Email (Optional)", "ईमेल (वैकल्पिक)")) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (errorText != null) {
                                    ErrorBanner(errorText!!)
                                }

                                Button(
                                    onClick = {
                                        if (selectedRole == UserRole.CUSTOMER) {
                                            viewModel.verifyCustomerOtpAndLogin(
                                                phone = phone,
                                                otp = otpInput,
                                                fullName = fullName,
                                                email = email,
                                                city = city,
                                                existingUser = existingAccount,
                                                onError = { errorText = it }
                                            )
                                        } else {
                                            viewModel.verifyDriverOtpAndLogin(
                                                phone = phone,
                                                otp = otpInput,
                                                onError = { errorText = it }
                                            )
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("verify_otp_button")
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(AppStrings.verifyAndContinue(language))
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.sendOtp(phone, selectedRole) { code, _, err ->
                                            if (err != null) errorText = err
                                            else {
                                                generatedOtpPreview = code
                                                errorText = null
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(language.t("Resend OTP", "OTP पुनः भेजें"))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Separate Apna Admin App Launch Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DeepNavy.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, DeepNavy.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = DeepNavy,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = language.t("Owner Control Panel", "ओनर कंट्रोल पैनल"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = language.t("Open separate Admin & App Control Panel", "अलग एडमिन और ऐप कंट्रोल पैनल खोलें"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAdminApp,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("launch_standalone_admin_app_button")
                        ) {
                            Text(language.t("Control Panel", "कंट्रोल पैनल"), color = DeepNavy, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = DeepNavy,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = RoseContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            color = RoseDanger,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(10.dp)
        )
    }
}
