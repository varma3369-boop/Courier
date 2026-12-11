package com.example.ui.customer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ShiftingService
import com.example.data.local.UserAccountEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.MoversViewModel
import com.example.ui.components.BrandHeaderBar
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint

@Composable
fun CustomerShell(
    viewModel: MoversViewModel,
    user: UserAccountEntity,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var preselectedService by remember { mutableStateOf<ShiftingService?>(null) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val bookings by viewModel.customerBookings.collectAsStateWithLifecycle()
    val pricingConfig by viewModel.pricingConfig.collectAsStateWithLifecycle()
    val activeOffers by viewModel.activeOffers.collectAsStateWithLifecycle()
    val serviceAreas by viewModel.activeServiceAreas.collectAsStateWithLifecycle()
    val settings by viewModel.businessSettings.collectAsStateWithLifecycle()
    val appControlConfig by viewModel.appControlConfig.collectAsStateWithLifecycle()
    val reviews by viewModel.visibleReviews.collectAsStateWithLifecycle()
    val notifications by viewModel.customerNotifications.collectAsStateWithLifecycle()
    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    val confirmedBooking by viewModel.lastConfirmedBooking.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BrandHeaderBar(
                title = settings.businessName,
                subtitle = "${language.t("Hi", "नमस्ते")}, ${user.fullName}",
                language = language,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onLogout = { viewModel.logout() },
                extraAction = {
                    IconButton(
                        onClick = { showNotificationsDialog = true },
                        modifier = Modifier.testTag("customer_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(containerColor = SafetyOrange, contentColor = PureWhite) {
                                        Text(if (unreadCount > 9) "9+" else "$unreadCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = language.t("Notifications", "सूचनाएं"),
                                tint = PureWhite
                            )
                        }
                    }
                },
                modifier = Modifier.statusBarsPadding()
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                val tabs = listOf(
                    Triple(0, AppStrings.home(language), Icons.Default.Home),
                    Triple(1, AppStrings.bookMove(language), Icons.Default.AddBox),
                    Triple(2, AppStrings.myBookings(language), Icons.Default.ReceiptLong),
                    Triple(3, AppStrings.support(language), Icons.Default.SupportAgent)
                )
                tabs.forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RoyalBlue,
                            selectedTextColor = RoyalBlue,
                            indicatorColor = SkyBlueTint
                        ),
                        modifier = Modifier.testTag("customer_nav_$idx")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> CustomerHomeTab(
                    user = user,
                    bookings = bookings,
                    activeOffers = activeOffers,
                    serviceAreas = serviceAreas,
                    settings = settings,
                    appControlConfig = appControlConfig,
                    reviews = reviews,
                    language = language,
                    onQuickBookService = { service ->
                        preselectedService = service
                        selectedTab = 1
                    },
                    onViewAllBookings = { selectedTab = 2 }
                )
                1 -> CustomerBookingTab(
                    user = user,
                    pricingConfig = pricingConfig,
                    activeOffers = activeOffers,
                    serviceAreas = serviceAreas,
                    settings = settings,
                    appControlConfig = appControlConfig,
                    language = language,
                    initialService = preselectedService,
                    onValidatePromo = { code, cb -> viewModel.validateOfferCode(code, cb) },
                    onBookingSubmitted = { booking ->
                        viewModel.submitBooking(booking) {
                            preselectedService = null
                            selectedTab = 2
                        }
                    }
                )
                2 -> CustomerBookingsTab(
                    bookings = bookings,
                    settings = settings,
                    appControlConfig = appControlConfig,
                    language = language,
                    onBookNew = { selectedTab = 1 },
                    onCancelBooking = { viewModel.cancelBooking(it) },
                    onRecordPayment = { booking, amount, method, status, ref ->
                        viewModel.recordPayment(booking, amount, method, status, ref)
                    },
                    onSubmitReview = { booking, rating, comment ->
                        viewModel.submitReview(booking, rating, comment)
                    },
                    onShareInvoice = { viewModel.exportAndShareInvoice(context, it) }
                )
                3 -> CustomerSupportTab(
                    settings = settings,
                    appControlConfig = appControlConfig,
                    serviceAreas = serviceAreas,
                    reviews = reviews,
                    language = language
                )
            }
        }
    }

    // Booking Confirmation Dialog
    confirmedBooking?.let { booking ->
        AlertDialog(
            onDismissRequest = { viewModel.clearLastConfirmedBooking() },
            shape = RoundedCornerShape(22.dp),
            icon = {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Booking Confirmed",
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            },
            title = {
                Text(
                    text = language.t("Booking Submitted!", "बुकिंग सबमिट हो गई!"),
                    style = MaterialTheme.typography.titleLarge,
                    color = RoyalBlue
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${language.t("Booking ID", "बुकिंग आईडी")}: ${booking.bookingCode}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${booking.pickupLocation} → ${booking.dropLocation}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${language.t("Date", "तारीख")}: ${booking.shiftingDate} (${booking.shiftingTime})",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "${language.t("Estimated Price", "अनुमानित मूल्य")}: ${PricingEngine.formatInr(booking.estimatedPrice)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SafetyOrange,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = language.t(
                            "Our team will review your booking and confirm the final price shortly.",
                            "हमारी टीम आपकी बुकिंग की समीक्षा करके अंतिम मूल्य की पुष्टि करेगी।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.clearLastConfirmedBooking() },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(language.t("Track Booking", "बुकिंग ट्रैक करें"))
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        viewModel.exportAndShareInvoice(context, booking)
                        viewModel.clearLastConfirmedBooking()
                    }
                ) {
                    Text(language.t("Invoice PDF", "इनवॉइस PDF"))
                }
            }
        )
    }

    if (showNotificationsDialog) {
        val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
        AlertDialog(
            onDismissRequest = {
                showNotificationsDialog = false
                if (unreadCount > 0) viewModel.markAllNotificationsRead(user.id)
            },
            shape = RoundedCornerShape(22.dp),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = language.t("Notifications", "सूचनाएं"),
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalBlue
                    )
                    if (unreadCount > 0) {
                        TextButton(onClick = { viewModel.markAllNotificationsRead(user.id) }) {
                            Text(language.t("Mark all read", "सभी पढ़ें"))
                        }
                    }
                }
            },
            text = {
                if (notifications.isEmpty()) {
                    Text(
                        text = language.t(
                            "No notifications yet. Booking confirmations, status updates, and special offers from ${settings.businessName} will appear here.",
                            "अभी कोई सूचना नहीं है। बुकिंग कन्फर्मेशन, स्टेटस अपडेट और ऑफ़र यहाँ दिखेंगे।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        notifications.forEach { notif ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (notif.isRead) MaterialTheme.colorScheme.surface else SkyBlueTint,
                                border = BorderStroke(
                                    1.dp,
                                    if (notif.isRead) MaterialTheme.colorScheme.outline.copy(alpha = 0.4f) else RoyalBlue.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = RoyalBlue,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = fmt.format(Date(notif.createdAt)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = notif.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNotificationsDialog = false
                        if (unreadCount > 0) viewModel.markAllNotificationsRead(user.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(language.t("Close", "बंद करें"))
                }
            }
        )
    }
}
