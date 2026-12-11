package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BuildCircle
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AppControlConfigEntity
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.OfferEntity
import com.example.data.local.ServiceAreaEntity
import com.example.data.local.ServiceCatalogEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.VehicleEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.t
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.SlateBorder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminControlPanelModule(
    config: AppControlConfigEntity,
    bookings: List<BookingEntity>,
    drivers: List<UserAccountEntity>,
    vehicles: List<VehicleEntity>,
    servicesCatalog: List<ServiceCatalogEntity>,
    offers: List<OfferEntity>,
    serviceAreas: List<ServiceAreaEntity>,
    language: AppLanguage,
    onSaveConfig: (AppControlConfigEntity) -> Unit,
    onToggleServiceArea: (ServiceAreaEntity) -> Unit,
    onNavigateSection: (AdminSection) -> Unit,
    onOpenCustomerApp: () -> Unit
) {
    var maintenanceMessage by remember { mutableStateOf(config.maintenanceMessage) }
    var bookingPausedMessage by remember { mutableStateOf(config.bookingPausedMessage) }
    var announcementText by remember { mutableStateOf(config.announcementText) }
    var heroHeadlineEn by remember { mutableStateOf(config.heroHeadlineEn) }
    var heroHeadlineHi by remember { mutableStateOf(config.heroHeadlineHi) }
    var heroSubtitleEn by remember { mutableStateOf(config.heroSubtitleEn) }
    var heroSubtitleHi by remember { mutableStateOf(config.heroSubtitleHi) }
    var minVersion by remember { mutableStateOf(config.minSupportedAppVersion) }
    var updateNoticeMsg by remember { mutableStateOf(config.updateNoticeMessage) }

    LaunchedEffect(config) {
        maintenanceMessage = config.maintenanceMessage
        bookingPausedMessage = config.bookingPausedMessage
        announcementText = config.announcementText
        heroHeadlineEn = config.heroHeadlineEn
        heroHeadlineHi = config.heroHeadlineHi
        heroSubtitleEn = config.heroSubtitleEn
        heroSubtitleHi = config.heroSubtitleHi
        minVersion = config.minSupportedAppVersion
        updateNoticeMsg = config.updateNoticeMessage
    }

    val pendingBookings = bookings.count { it.bookingStatus == BookingStatus.PENDING.name }
    val availableDrivers = drivers.count { it.isActive && it.driverAvailable }
    val availableVehicles = vehicles.count { it.isAvailable }
    val activeOffers = offers.count { it.isActive }
    val activeCities = serviceAreas.count { it.isActive }

    val statusColor = when {
        config.maintenanceModeEnabled -> RoseDanger
        !config.acceptNewBookings -> AmberPending
        else -> EmeraldSuccess
    }
    val statusBg = when {
        config.maintenanceModeEnabled -> RoseContainer
        !config.acceptNewBookings -> AmberContainer
        else -> EmeraldContainer
    }
    val statusIcon = when {
        config.maintenanceModeEnabled -> Icons.Default.WarningAmber
        !config.acceptNewBookings -> Icons.Default.PauseCircle
        else -> Icons.Default.CheckCircle
    }
    val statusHeadline = when {
        config.maintenanceModeEnabled -> language.t("SYSTEM IN MAINTENANCE MODE", "सिस्टम मेंटेनेंस मोड में है")
        !config.acceptNewBookings -> language.t("LIVE • NEW BOOKINGS PAUSED", "लाइव • नई बुकिंग अस्थायी बंद")
        else -> language.t("ALL SYSTEMS LIVE & ACCEPTING BOOKINGS", "सभी सेवाएं लाइव और सक्रिय हैं")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live System Status & App Launch Command Banner
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = statusBg),
            border = BorderStroke(1.2.dp, statusColor.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(30.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = statusHeadline,
                            style = MaterialTheme.typography.titleSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = language.t(
                                "Instant Master Control Panel • Every switch syncs live to the Customer & Driver app.",
                                "मास्टर कंट्रोल पैनल • हर स्विच तुरंत ग्राहक और ड्राइवर ऐप पर लागू होता है।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepNavy
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenCustomerApp,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("control_panel_launch_customer_app")
                ) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = language.t("Preview Customer & Driver App", "ग्राहक और ड्राइवर ऐप खोलकर देखें"),
                        color = DeepNavy,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = DeepNavy, modifier = Modifier.size(16.dp))
                }
            }
        }

        // 2. Instant One-Tap Master Switches (apply live immediately!)
        ControlSectionCard(
            title = language.t("Master Live Switches", "मास्टर लाइव स्विच (तुरंत लागू)"),
            subtitle = language.t("Tap any switch to apply immediately", "किसी भी स्विच को टैप करते ही तुरंत लागू होगा"),
            icon = Icons.Default.Tune
        ) {
            InstantSwitchRow(
                title = language.t("Accept New Bookings", "नई बुकिंग स्वीकार करें"),
                subtitle = language.t("Turn OFF during peak load or holidays to pause new booking orders", "व्यस्त समय में नई बुकिंग रोकने के लिए बंद करें"),
                checked = config.acceptNewBookings,
                onCheckedChange = { onSaveConfig(config.copy(acceptNewBookings = it)) },
                testTag = "cp_switch_accept_bookings"
            )
            HorizontalDivider()
            InstantSwitchRow(
                title = language.t("Auto-Confirm New Bookings", "नई बुकिंग ऑटो-कन्फर्म करें"),
                subtitle = language.t("Skip Pending Approval and confirm instantly at estimated price", "अनुमानित मूल्य पर बुकिंग अपने-आप कन्फर्म हो जाएगी"),
                checked = config.autoConfirmBookings,
                onCheckedChange = { onSaveConfig(config.copy(autoConfirmBookings = it)) },
                testTag = "cp_switch_auto_confirm"
            )
            HorizontalDivider()
            InstantSwitchRow(
                title = language.t("Maintenance Mode (Emergency Lock)", "मेंटेनेंस मोड (आपातकालीन लॉक)"),
                subtitle = language.t("Shows maintenance screen in Customer & Driver app while Control Panel stays active", "ग्राहक व ड्राइवर ऐप पर मेंटेनेंस स्क्रीन दिखाता है"),
                checked = config.maintenanceModeEnabled,
                onCheckedChange = { onSaveConfig(config.copy(maintenanceModeEnabled = it)) },
                accentDanger = true,
                testTag = "cp_switch_maintenance"
            )
            HorizontalDivider()
            InstantSwitchRow(
                title = language.t("Customer Self-Registration", "नए ग्राहक रजिस्ट्रेशन"),
                subtitle = language.t("Allow new customers to register via mobile OTP", "नए ग्राहकों को OTP से साइन अप करने की अनुमति"),
                checked = config.allowCustomerRegistration,
                onCheckedChange = { onSaveConfig(config.copy(allowCustomerRegistration = it)) },
                testTag = "cp_switch_registration"
            )
            HorizontalDivider()
            InstantSwitchRow(
                title = language.t("Online Payments (UPI & Razorpay)", "ऑनलाइन भुगतान (UPI व Razorpay)"),
                subtitle = language.t("Enable digital checkout inside Customer App", "ऐप में UPI और Razorpay भुगतान विकल्प चालू रखें"),
                checked = config.enableOnlinePayments,
                onCheckedChange = { enabled ->
                    val nextCod = if (!enabled && !config.enableCodPayments) true else config.enableCodPayments
                    onSaveConfig(config.copy(enableOnlinePayments = enabled, enableCodPayments = nextCod))
                },
                testTag = "cp_switch_online_pay"
            )
            HorizontalDivider()
            InstantSwitchRow(
                title = language.t("Cash on Delivery (COD)", "कैश ऑन डिलीवरी (COD)"),
                subtitle = language.t("Allow customers to pay upon shifting completion", "डिलीवरी के समय भुगतान की सुविधा"),
                checked = config.enableCodPayments,
                onCheckedChange = { enabled ->
                    val nextOnline = if (!enabled && !config.enableOnlinePayments) true else config.enableOnlinePayments
                    onSaveConfig(config.copy(enableCodPayments = enabled, enableOnlinePayments = nextOnline))
                },
                testTag = "cp_switch_cod_pay"
            )
            HorizontalDivider()
            InstantSwitchRow(
                title = language.t("Offers & Promo Coupons", "ऑफर्स और प्रोमो कूपन"),
                subtitle = language.t("Show active coupons on Home & Checkout screens", "होम और बुकिंग स्क्रीन पर कूपन दिखाएं"),
                checked = config.enablePromoCoupons,
                onCheckedChange = { onSaveConfig(config.copy(enablePromoCoupons = it)) },
                testTag = "cp_switch_coupons"
            )
            HorizontalDivider()
            InstantSwitchRow(
                title = language.t("Customer Reviews & Ratings", "ग्राहक समीक्षा व रेटिंग"),
                subtitle = language.t("Display verified ratings and allow feedback on completed moves", "डिलीवरी के बाद रेटिंग और समीक्षा की अनुमति"),
                checked = config.enableCustomerReviews,
                onCheckedChange = { onSaveConfig(config.copy(enableCustomerReviews = it)) },
                testTag = "cp_switch_reviews"
            )
        }

        // 3. Quick Business Operations Command Deck
        ControlSectionCard(
            title = language.t("Quick Operations Command Deck", "त्वरित व्यवसाय नियंत्रण"),
            subtitle = language.t("Jump straight to live modules", "सीधे किसी भी मॉड्यूल को मैनेज करें"),
            icon = Icons.Default.Security
        ) {
            val tiles = listOf(
                QuickTileSpec(
                    title = language.t("Bookings", "बुकिंग"),
                    metric = "$pendingBookings ${language.t("Pending", "बाकी")}",
                    icon = Icons.Default.Assignment,
                    accent = SafetyOrange,
                    target = AdminSection.BOOKINGS
                ),
                QuickTileSpec(
                    title = language.t("Drivers", "ड्राइवर"),
                    metric = "$availableDrivers/${drivers.size} ${language.t("Ready", "उपलब्ध")}",
                    icon = Icons.Default.Badge,
                    accent = EmeraldSuccess,
                    target = AdminSection.DRIVERS
                ),
                QuickTileSpec(
                    title = language.t("Vehicles", "वाहन"),
                    metric = "$availableVehicles/${vehicles.size} ${language.t("Free", "खाली")}",
                    icon = Icons.Default.DirectionsCar,
                    accent = RoyalBlue,
                    target = AdminSection.VEHICLES
                ),
                QuickTileSpec(
                    title = language.t("Pricing", "मूल्य सूची"),
                    metric = "${servicesCatalog.size} ${language.t("Services", "सेवाएं")}",
                    icon = Icons.Default.PriceChange,
                    accent = DeepNavy,
                    target = AdminSection.SERVICES_PRICING
                ),
                QuickTileSpec(
                    title = language.t("Payments", "भुगतान"),
                    metric = language.t("Finance & Refunds", "वित्त व रिफंड"),
                    icon = Icons.Default.AccountBalanceWallet,
                    accent = EmeraldSuccess,
                    target = AdminSection.PAYMENTS
                ),
                QuickTileSpec(
                    title = language.t("Coupons", "कूपन"),
                    metric = "$activeOffers ${language.t("Active", "सक्रिय")}",
                    icon = Icons.Default.LocalOffer,
                    accent = SafetyOrange,
                    target = AdminSection.OFFERS
                ),
                QuickTileSpec(
                    title = language.t("Broadcast", "सूचना भेजें"),
                    metric = language.t("Send Alerts", "अलर्ट भेजें"),
                    icon = Icons.Default.NotificationsActive,
                    accent = RoyalBlue,
                    target = AdminSection.NOTIFICATIONS
                ),
                QuickTileSpec(
                    title = language.t("Reports", "रिपोर्ट्स"),
                    metric = language.t("PDF & Excel", "PDF व Excel"),
                    icon = Icons.Default.Analytics,
                    accent = DeepNavy,
                    target = AdminSection.REPORTS
                )
            )
            tiles.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { tile ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SkyBlueTint.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateSection(tile.target) }
                                .testTag("cp_quick_${tile.target.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = tile.accent.copy(alpha = 0.14f),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(tile.icon, contentDescription = tile.title, tint = tile.accent, modifier = Modifier.size(19.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tile.metric,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Live Operating Cities Switchboard
        ControlSectionCard(
            title = language.t("Operating Cities Switchboard ($activeCities Active)", "सक्रिय शहर स्विचबोर्ड ($activeCities सक्रिय)"),
            subtitle = language.t("Tap any city to enable or pause shifting services immediately", "किसी शहर को चालू या बंद करने के लिए टैप करें"),
            icon = Icons.Default.LocationCity
        ) {
            if (serviceAreas.isEmpty()) {
                Text(
                    text = language.t("No service cities configured yet. Add cities in Admin & Security.", "कोई सेवा क्षेत्र नहीं मिला।"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    serviceAreas.forEach { area ->
                        FilterChip(
                            selected = area.isActive,
                            onClick = { onToggleServiceArea(area) },
                            label = { Text("${area.cityName}${if (area.isActive) " ✓" else " (Off)"}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepNavy,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        }

        // 5. Live Announcement, Home Banner & System Messages
        ControlSectionCard(
            title = language.t("Live Banners, Notices & App Copy", "लाइव बैनर, घोषणाएं और संदेश"),
            subtitle = language.t("Customize live Customer App banners and notices", "ग्राहक ऐप के बैनर और संदेश बदलें"),
            icon = Icons.Default.Campaign
        ) {
            InstantSwitchRow(
                title = language.t("Show Live Announcement Strip", "लाइव घोषणा पट्टी दिखाएं"),
                subtitle = language.t("Displayed at the very top of Customer Home screen", "ग्राहक होम स्क्रीन के सबसे ऊपर दिखाई देगी"),
                checked = config.announcementEnabled,
                onCheckedChange = { onSaveConfig(config.copy(announcementEnabled = it, announcementText = announcementText.trim())) },
                testTag = "cp_switch_announcement"
            )
            OutlinedTextField(
                value = announcementText,
                onValueChange = { announcementText = it },
                label = { Text(language.t("Announcement Banner Text", "घोषणा संदेश")) },
                placeholder = { Text("e.g., Festive Offer: Free Bubble-Wrap Packing on 2BHK+ Moves!") },
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider()
            OutlinedTextField(
                value = heroHeadlineEn,
                onValueChange = { heroHeadlineEn = it },
                label = { Text(language.t("Home Hero Headline (English)", "होम बैनर शीर्षक (अंग्रेज़ी)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = heroSubtitleEn,
                onValueChange = { heroSubtitleEn = it },
                label = { Text(language.t("Home Hero Subtitle (English)", "होम बैनर उप-शीर्षक (अंग्रेज़ी)")) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = heroHeadlineHi,
                onValueChange = { heroHeadlineHi = it },
                label = { Text(language.t("Home Hero Headline (Hindi)", "होम बैनर शीर्षक (हिन्दी)")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = heroSubtitleHi,
                onValueChange = { heroSubtitleHi = it },
                label = { Text(language.t("Home Hero Subtitle (Hindi)", "होम बैनर उप-शीर्षक (हिन्दी)")) },
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider()
            OutlinedTextField(
                value = bookingPausedMessage,
                onValueChange = { bookingPausedMessage = it },
                label = { Text(language.t("Message when Bookings are Paused", "बुकिंग बंद होने पर संदेश")) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = maintenanceMessage,
                onValueChange = { maintenanceMessage = it },
                label = { Text(language.t("Message during Maintenance Mode", "मेंटेनेंस मोड का संदेश")) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 6. App Release & Version Control
        ControlSectionCard(
            title = language.t("App Version & Update Prompt", "ऐप वर्ज़न और अपडेट कंट्रोल"),
            subtitle = language.t("Control minimum app version and in-app update notice", "ऐप अपडेट बैनर और वर्ज़न नियंत्रित करें"),
            icon = Icons.Default.SystemUpdate
        ) {
            InstantSwitchRow(
                title = language.t("Display Update Available Banner", "अपडेट उपलब्ध बैनर दिखाएं"),
                subtitle = language.t("Shows an update notice strip on Customer Home screen", "ग्राहक होम स्क्रीन पर अपडेट सूचना दिखाएं"),
                checked = config.forceUpdateNoticeEnabled,
                onCheckedChange = {
                    onSaveConfig(
                        config.copy(
                            forceUpdateNoticeEnabled = it,
                            minSupportedAppVersion = minVersion.trim().ifBlank { "1.0" },
                            updateNoticeMessage = updateNoticeMsg.trim().ifBlank { config.updateNoticeMessage }
                        )
                    )
                },
                testTag = "cp_switch_update_notice"
            )
            OutlinedTextField(
                value = minVersion,
                onValueChange = { minVersion = it },
                label = { Text(language.t("Minimum Supported App Version", "न्यूनतम ऐप वर्ज़न")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = updateNoticeMsg,
                onValueChange = { updateNoticeMsg = it },
                label = { Text(language.t("Update Prompt Message", "अपडेट संदेश")) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Button(
            onClick = {
                onSaveConfig(
                    config.copy(
                        maintenanceMessage = maintenanceMessage.trim().ifBlank { config.maintenanceMessage },
                        bookingPausedMessage = bookingPausedMessage.trim().ifBlank { config.bookingPausedMessage },
                        announcementText = announcementText.trim(),
                        heroHeadlineEn = heroHeadlineEn.trim().ifBlank { "Stress-Free Shifting" },
                        heroHeadlineHi = heroHeadlineHi.trim().ifBlank { "तनाव-मुक्त शिफ्टिंग" },
                        heroSubtitleEn = heroSubtitleEn.trim().ifBlank { "Instant price estimate, verified movers & live tracking." },
                        heroSubtitleHi = heroSubtitleHi.trim().ifBlank { "तुरंत मूल्य अनुमान, सत्यापित टीम और लाइव ट्रैकिंग।" },
                        minSupportedAppVersion = minVersion.trim().ifBlank { "1.0" },
                        updateNoticeMessage = updateNoticeMsg.trim().ifBlank { config.updateNoticeMessage }
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("save_control_panel_texts_button")
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = language.t("Save Banners, Copy & Messages", "बैनर और संदेश सेव व लाइव करें"),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private data class QuickTileSpec(
    val title: String,
    val metric: String,
    val icon: ImageVector,
    val accent: Color,
    val target: AdminSection
)

@Composable
private fun ControlSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = SkyBlueTint, modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
                    }
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            content()
        }
    }
}

@Composable
private fun InstantSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentDanger: Boolean = false,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = DeepNavy, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = if (accentDanger) RoseDanger else RoyalBlue
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
