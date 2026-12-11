package com.example.ui.driver

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.BusinessSettingsEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.PaymentStatus
import com.example.data.local.UserAccountEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.IntentHelpers
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.MoversViewModel
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.BrandHeaderBar
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveBookingStepper
import com.example.ui.components.MetricStatCard
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.WarmOrangeTint
import java.io.File

@Composable
fun DriverShell(
    viewModel: MoversViewModel,
    driver: UserAccountEntity,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val driverJobs by viewModel.driverBookings.collectAsStateWithLifecycle()
    val settings by viewModel.businessSettings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var photoTargetBooking by remember { mutableStateOf<BookingEntity?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val target = photoTargetBooking
        if (uri != null && target != null) {
            viewModel.attachDeliveryPhoto(context, target, uri)
        }
        photoTargetBooking = null
    }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val activeJobs = driverJobs.filter {
        it.bookingStatus != BookingStatus.DELIVERED.name &&
            it.bookingStatus != BookingStatus.CANCELLED.name &&
            it.bookingStatus != BookingStatus.REJECTED.name
    }
    val completedJobs = driverJobs.filter { it.bookingStatus == BookingStatus.DELIVERED.name }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BrandHeaderBar(
                title = "${language.t("Driver App", "ड्राइवर ऐप")} • ${driver.vehicleNumber}",
                subtitle = driver.fullName,
                language = language,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onLogout = { viewModel.logout() },
                modifier = Modifier.statusBarsPadding()
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
                val tabs = listOf(
                    Triple(0, AppStrings.assignedJobs(language), Icons.Default.LocalShipping),
                    Triple(1, AppStrings.jobHistory(language), Icons.Default.History),
                    Triple(2, AppStrings.profile(language), Icons.Default.Person)
                )
                tabs.forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RoyalBlue,
                            selectedTextColor = RoyalBlue,
                            indicatorColor = SkyBlueTint
                        ),
                        modifier = Modifier.testTag("driver_nav_$idx")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> DriverJobsListTab(
                    jobs = activeJobs,
                    isHistory = false,
                    language = language,
                    onUpdateStatus = { booking, next -> viewModel.updateJobStatusByDriver(booking, next) },
                    onUploadPhoto = { booking ->
                        photoTargetBooking = booking
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onCollectCod = { booking, amount ->
                        viewModel.recordPayment(
                            booking = booking,
                            amount = amount,
                            method = PaymentMethod.COD,
                            status = PaymentStatus.PAID,
                            reference = "COD-DRIVER-${driver.id}"
                        )
                    }
                )
                1 -> DriverJobsListTab(
                    jobs = completedJobs,
                    isHistory = true,
                    language = language,
                    onUpdateStatus = { _, _ -> },
                    onUploadPhoto = {},
                    onCollectCod = { _, _ -> }
                )
                2 -> DriverProfileTab(
                    driver = driver,
                    allJobs = driverJobs,
                    settings = settings,
                    language = language
                )
            }
        }
    }
}

@Composable
private fun DriverJobsListTab(
    jobs: List<BookingEntity>,
    isHistory: Boolean,
    language: AppLanguage,
    onUpdateStatus: (BookingEntity, BookingStatus) -> Unit,
    onUploadPhoto: (BookingEntity) -> Unit,
    onCollectCod: (BookingEntity, Double) -> Unit
) {
    val context = LocalContext.current

    if (jobs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = if (isHistory) {
                    language.t("No Completed Jobs Yet", "अभी कोई पूर्ण कार्य नहीं")
                } else {
                    language.t("No Assigned Jobs Right Now", "अभी कोई सक्रिय कार्य नहीं है")
                },
                description = if (isHistory) {
                    language.t("Completed shifting trips and payment records will appear here.", "पूर्ण किए गए शिफ्टिंग कार्य और भुगतान इतिहास यहाँ दिखेंगे।")
                } else {
                    language.t("Jobs assigned to you by the Owner Admin will show up here immediately.", "मालिक द्वारा सौंपे गए कार्य यहाँ तुरंत दिखाई देंगे।")
                }
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(jobs, key = { it.id }) { job ->
                val status = runCatching { BookingStatus.valueOf(job.bookingStatus) }.getOrDefault(BookingStatus.ASSIGNED)
                val effectivePrice = if (job.finalPrice > 0) job.finalPrice else job.estimatedPrice

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(job.bookingCode, style = MaterialTheme.typography.titleMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
                                Text("${job.shiftingDate} • ${job.shiftingTime}", style = MaterialTheme.typography.bodySmall)
                            }
                            BookingStatusBadge(job.bookingStatus, language)
                        }

                        LiveBookingStepper(job.bookingStatus, language)

                        Surface(shape = RoundedCornerShape(12.dp), color = SkyBlueTint, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${language.t("Customer", "ग्राहक")}: ${job.customerName}", style = MaterialTheme.typography.titleSmall, color = RoyalBlue)
                                Text("+91 ${job.customerPhone}", style = MaterialTheme.typography.bodySmall)
                                Text("${language.t("Pickup", "पिकअप")}: ${job.pickupLocation}", style = MaterialTheme.typography.bodySmall)
                                Text("${language.t("Drop", "ड्रॉप")}: ${job.dropLocation}", style = MaterialTheme.typography.bodySmall)
                                Text("${job.houseSize} • ${job.distanceKm} km • ${job.servicesCsv}", style = MaterialTheme.typography.labelSmall)
                                if (job.customerNotes.isNotBlank()) {
                                    Text("${language.t("Notes", "नोट्स")}: ${job.customerNotes}", style = MaterialTheme.typography.bodySmall, color = SafetyOrange)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${language.t("Order Amount", "राशि")}: ${PricingEngine.formatInr(effectivePrice)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = SafetyOrange,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(job.paymentMethod, style = MaterialTheme.typography.labelSmall)
                                PaymentStatusBadge(job.paymentStatus, language)
                            }
                        }

                        if (job.deliveryPhotoPath.isNotBlank() && File(job.deliveryPhotoPath).exists()) {
                            Text(
                                text = language.t("Attached Delivery Photo", "संलग्न डिलीवरी फोटो"),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess
                            )
                            AsyncImage(
                                model = File(job.deliveryPhotoPath),
                                contentDescription = "Delivery Proof Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        if (!isHistory) {
                            HorizontalDivider()
                            // Navigation & Customer Call Row
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { IntentHelpers.dialPhone(context, job.customerPhone) },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("Call Customer", "ग्राहक को कॉल"))
                                }

                                OutlinedButton(
                                    onClick = {
                                        IntentHelpers.openGoogleMapsDirections(context, job.pickupLocation, job.dropLocation)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("driver_maps_nav_${job.id}")
                                ) {
                                    Icon(Icons.Default.Navigation, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("Google Maps", "गूगल मैप्स"))
                                }

                                OutlinedButton(
                                    onClick = { onUploadPhoto(job) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("upload_delivery_photo_${job.id}")
                                ) {
                                    Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = SafetyOrange, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("Delivery Photo", "फोटो अपलोड"))
                                }
                            }

                            // Collect COD if pending
                            if (job.paymentStatus != PaymentStatus.PAID.name) {
                                OutlinedButton(
                                    onClick = { onCollectCod(job, effectivePrice) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Payment, contentDescription = null, tint = EmeraldSuccess)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        language.t(
                                            "Mark COD Payment Collected (${PricingEngine.formatInr(effectivePrice)})",
                                            "COD भुगतान प्राप्त चिह्नित करें"
                                        ),
                                        color = EmeraldSuccess
                                    )
                                }
                            }

                            // Primary Status Progression CTA
                            val nextAction: Pair<BookingStatus, String>? = when (status) {
                                BookingStatus.ASSIGNED -> BookingStatus.DRIVER_ACCEPTED to language.t("Accept Assigned Job", "कार्य स्वीकार करें")
                                BookingStatus.DRIVER_ACCEPTED -> BookingStatus.PICKUP_COMPLETED to language.t("Mark Pickup Completed", "पिकअप पूर्ण करें")
                                BookingStatus.PICKUP_COMPLETED -> BookingStatus.IN_TRANSIT to language.t("Start Transit to Drop", "ट्रांजिट शुरू करें")
                                BookingStatus.IN_TRANSIT -> BookingStatus.DELIVERED to language.t("Mark Delivery Completed", "डिलीवरी पूर्ण करें")
                                else -> null
                            }

                            nextAction?.let { (nextStatus, label) ->
                                Button(
                                    onClick = { onUpdateStatus(job, nextStatus) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (nextStatus == BookingStatus.DELIVERED) EmeraldSuccess else SafetyOrange
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("driver_next_status_${job.id}")
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(label, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverProfileTab(
    driver: UserAccountEntity,
    allJobs: List<BookingEntity>,
    settings: BusinessSettingsEntity,
    language: AppLanguage
) {
    val context = LocalContext.current
    val completed = allJobs.filter { it.bookingStatus == BookingStatus.DELIVERED.name }
    val totalValueHandled = completed.sumOf { if (it.finalPrice > 0) it.finalPrice else it.estimatedPrice }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricStatCard(
                title = language.t("Completed Jobs", "पूर्ण कार्य"),
                value = "${completed.size}",
                icon = Icons.Default.CheckCircle,
                accentColor = EmeraldSuccess,
                containerColor = EmeraldContainer,
                modifier = Modifier.weight(1f)
            )
            MetricStatCard(
                title = language.t("Order Value Handled", "कुल ऑर्डर मूल्य"),
                value = PricingEngine.formatInr(totalValueHandled),
                icon = Icons.Default.Payment,
                accentColor = SafetyOrange,
                containerColor = WarmOrangeTint,
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(driver.fullName, style = MaterialTheme.typography.titleLarge, color = RoyalBlue)
                Text("${language.t("Mobile", "मोबाइल")}: +91 ${driver.phone}", style = MaterialTheme.typography.bodyMedium)
                Text("${language.t("Vehicle Number", "वाहन संख्या")}: ${driver.vehicleNumber}", style = MaterialTheme.typography.bodyMedium)
                Text("${language.t("Vehicle Type", "वाहन प्रकार")}: ${driver.vehicleType}", style = MaterialTheme.typography.bodyMedium)
                Text("${language.t("Operating City", "शहर")}: ${driver.city}", style = MaterialTheme.typography.bodyMedium)
                if (driver.teamMembers.isNotBlank()) {
                    Text("${language.t("Moving Helpers", "टीम हेल्पर")}: ${driver.teamMembers}", style = MaterialTheme.typography.bodyMedium)
                }
                HorizontalDivider()
                Button(
                    onClick = { IntentHelpers.dialPhone(context, settings.supportPhone) },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(language.t("Call Dispatch / Owner", "मालिक / डिस्पैच को कॉल करें"))
                }
            }
        }
    }
}
