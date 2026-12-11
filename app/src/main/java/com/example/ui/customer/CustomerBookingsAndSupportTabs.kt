package com.example.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppControlConfigEntity
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.BusinessSettingsEntity
import com.example.data.local.DiscountType
import com.example.data.local.OfferEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.PaymentStatus
import com.example.data.local.ReviewEntity
import com.example.data.local.ServiceAreaEntity
import com.example.data.local.ShiftingService
import com.example.data.local.UserAccountEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.IntentHelpers
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LiveBookingStepper
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.AmberPending
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.WarmOrangeTint
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerHomeTab(
    user: UserAccountEntity,
    bookings: List<BookingEntity>,
    activeOffers: List<OfferEntity>,
    serviceAreas: List<ServiceAreaEntity>,
    settings: BusinessSettingsEntity,
    appControlConfig: AppControlConfigEntity = AppControlConfigEntity(),
    reviews: List<ReviewEntity>,
    language: AppLanguage,
    onQuickBookService: (ShiftingService) -> Unit,
    onViewAllBookings: () -> Unit
) {
    val context = LocalContext.current
    val activeBooking = bookings.firstOrNull {
        it.bookingStatus != BookingStatus.DELIVERED.name &&
            it.bookingStatus != BookingStatus.CANCELLED.name &&
            it.bookingStatus != BookingStatus.REJECTED.name
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Live Admin Announcement Banner
        if (appControlConfig.announcementEnabled && appControlConfig.announcementText.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = WarmOrangeTint,
                border = BorderStroke(1.dp, SafetyOrange.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("live_announcement_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = null, tint = SafetyOrange, modifier = Modifier.size(20.dp))
                    Text(
                        text = appControlConfig.announcementText,
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepNavy,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Live App Update Notice Banner
        if (appControlConfig.forceUpdateNoticeEnabled && appControlConfig.updateNoticeMessage.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SkyBlueTint,
                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth().testTag("live_update_notice_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
                    Text(
                        text = "${appControlConfig.updateNoticeMessage} (v${appControlConfig.minSupportedAppVersion}+)",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoyalBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Hero CTA Card (live-editable from Apna Admin -> App Management)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(22.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_moving_1797006250448),
                contentDescription = "Moving Services Banner",
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeepNavy.copy(alpha = 0.92f), RoyalBlue.copy(alpha = 0.65f), RoyalBlue.copy(alpha = 0.08f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(18.dp)
                    .fillMaxWidth(0.72f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (language == AppLanguage.HI) appControlConfig.heroHeadlineHi else appControlConfig.heroHeadlineEn,
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite
                )
                Text(
                    text = if (language == AppLanguage.HI) appControlConfig.heroSubtitleHi else appControlConfig.heroSubtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.9f)
                )
                Button(
                    onClick = { onQuickBookService(ShiftingService.HOUSEHOLD) },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("hero_book_now_button")
                ) {
                    Text(language.t("Get Instant Quote", "तुरंत कोटेशन पाएं"), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Live Booking Highlight if active
        if (activeBooking != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onViewAllBookings),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SkyBlueTint),
                border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.35f))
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
                        Text(
                            text = "${language.t("Live Move", "लाइव शिफ्टिंग")}: ${activeBooking.bookingCode}",
                            style = MaterialTheme.typography.titleSmall,
                            color = RoyalBlue,
                            fontWeight = FontWeight.Bold
                        )
                        BookingStatusBadge(activeBooking.bookingStatus, language)
                    }
                    Text(
                        text = "${activeBooking.pickupLocation} → ${activeBooking.dropLocation}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    LiveBookingStepper(activeBooking.bookingStatus, language)
                }
            }
        }

        // Services Grid
        Text(
            text = language.t("Our Relocation Services", "हमारी शिफ्टिंग सेवाएं"),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        val services = listOf(
            Triple(ShiftingService.HOUSEHOLD, Icons.Default.HomeWork, RoyalBlue),
            Triple(ShiftingService.OFFICE, Icons.Default.Apartment, SafetyOrange),
            Triple(ShiftingService.BIKE_TRANSPORT, Icons.Default.TwoWheeler, RoyalBlue),
            Triple(ShiftingService.CAR_TRANSPORT, Icons.Default.DirectionsCar, SafetyOrange),
            Triple(ShiftingService.PACKING_UNPACKING, Icons.Default.Inventory2, RoyalBlue),
            Triple(ShiftingService.LOADING_UNLOADING, Icons.Default.LocalShipping, SafetyOrange)
        )

        services.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { (service, icon, color) ->
                    ServiceQuickCard(
                        title = if (language == AppLanguage.HI) service.labelHi else service.labelEn,
                        icon = icon,
                        accent = color,
                        onClick = { onQuickBookService(service) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Active Offers Banner (skipping expired coupons & honoring Admin App Controls)
        val validOffers = remember(activeOffers) {
            activeOffers.filter { !PricingEngine.isOfferExpired(it.expiryDate) }
        }
        if (appControlConfig.enablePromoCoupons && validOffers.isNotEmpty()) {
            Text(
                text = language.t("Active Offers & Discounts", "सक्रिय ऑफर्स और छूट"),
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                validOffers.forEach { offer ->
                    val headline = if (offer.discountType == DiscountType.FIXED.name && offer.fixedAmount > 0.0) {
                        "Flat ${PricingEngine.formatInr(offer.fixedAmount)} OFF"
                    } else {
                        "${offer.discountPercent}% OFF (Up to ${PricingEngine.formatInr(offer.maxDiscount)})"
                    }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = WarmOrangeTint),
                        border = BorderStroke(1.dp, SafetyOrange.copy(alpha = 0.45f)),
                        modifier = Modifier.width(236.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SafetyOrange
                                ) {
                                    Text(
                                        text = offer.code,
                                        color = PureWhite,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (offer.expiryDate.isNotBlank()) {
                                    Text(
                                        text = "Exp: ${offer.expiryDate}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = offer.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Service Cities
        if (serviceAreas.isNotEmpty()) {
            Text(
                text = language.t("Operating Cities", "हमारी सेवा वाले शहर"),
                style = MaterialTheme.typography.titleMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                serviceAreas.forEach { area ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SkyBlueTint,
                        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationCity, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(area.cityName, style = MaterialTheme.typography.labelMedium, color = RoyalBlue)
                        }
                    }
                }
            }
        }

        // Quick Support Bar
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        IntentHelpers.openWhatsAppSupport(
                            context,
                            settings.whatsappNumber,
                            "Hello ${settings.businessName}, I am ${user.fullName} and need assistance with shifting."
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp")
                }
                OutlinedButton(
                    onClick = { IntentHelpers.dialPhone(context, settings.supportPhone) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(language.t("Call Us", "कॉल करें"))
                }
            }
        }

        if (appControlConfig.enableCustomerReviews && reviews.isNotEmpty()) {
            val avg = reviews.map { it.rating }.average()
            Text(
                text = "${language.t("Verified Customer Rating", "ग्राहक रेटिंग")}: ${"%.1f".format(avg)} ★ (${reviews.size})",
                style = MaterialTheme.typography.labelLarge,
                color = RoyalBlue
            )
        }
    }
}

@Composable
private fun ServiceQuickCard(
    title: String,
    icon: ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.12f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun CustomerBookingsTab(
    bookings: List<BookingEntity>,
    settings: BusinessSettingsEntity,
    appControlConfig: AppControlConfigEntity = AppControlConfigEntity(),
    language: AppLanguage,
    onBookNew: () -> Unit,
    onCancelBooking: (BookingEntity) -> Unit,
    onRecordPayment: (BookingEntity, Double, PaymentMethod, PaymentStatus, String) -> Unit,
    onSubmitReview: (BookingEntity, Int, String) -> Unit,
    onShareInvoice: (BookingEntity) -> Unit
) {
    val context = LocalContext.current
    var reviewTarget by remember { mutableStateOf<BookingEntity?>(null) }
    var payTarget by remember { mutableStateOf<BookingEntity?>(null) }

    if (bookings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(
                title = language.t("No Bookings Yet", "अभी कोई बुकिंग नहीं है"),
                description = language.t(
                    "Book your first household, office, or vehicle relocation and track every step live here.",
                    "अपनी पहली घर, ऑफिस या वाहन शिफ्टिंग बुक करें और यहाँ लाइव ट्रैक करें।"
                ),
                action = {
                    Button(
                        onClick = onBookNew,
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(language.t("Book a Move Now", "अभी बुकिंग करें"))
                    }
                }
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(bookings, key = { it.id }) { booking ->
                val effectivePrice = if (booking.finalPrice > 0) booking.finalPrice else booking.estimatedPrice
                val status = runCatching { BookingStatus.valueOf(booking.bookingStatus) }.getOrDefault(BookingStatus.PENDING)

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
                                Text(
                                    text = booking.bookingCode,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalBlue,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${booking.shiftingDate} • ${booking.shiftingTime}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BookingStatusBadge(booking.bookingStatus, language)
                        }

                        LiveBookingStepper(booking.bookingStatus, language)

                        Text(
                            text = "${language.t("Pickup", "पिकअप")}: ${booking.pickupLocation}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${language.t("Drop", "ड्रॉप")}: ${booking.dropLocation}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "${booking.houseSize} • ${booking.distanceKm} km • ${booking.servicesCsv}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Price & Payment Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (booking.priceConfirmedByAdmin) {
                                        language.t("Confirmed Price", "पक्का मूल्य")
                                    } else {
                                        language.t("Estimated Price", "अनुमानित मूल्य")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = PricingEngine.formatInr(effectivePrice),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SafetyOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = booking.paymentMethod,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                PaymentStatusBadge(booking.paymentStatus, language)
                            }
                        }

                        // Driver & Team Details
                        if (booking.assignedDriverName.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkyBlueTint,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${language.t("Driver", "ड्राइवर")}: ${booking.assignedDriverName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = RoyalBlue
                                        )
                                        Text(
                                            text = "${booking.assignedVehicleNumber} • +91 ${booking.assignedDriverPhone}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        if (booking.movingTeamNotes.isNotBlank()) {
                                            Text(
                                                text = "${language.t("Team", "टीम")}: ${booking.movingTeamNotes}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                    IconButton(onClick = { IntentHelpers.dialPhone(context, booking.assignedDriverPhone) }) {
                                        Icon(Icons.Default.Call, contentDescription = "Call Driver", tint = RoyalBlue)
                                    }
                                }
                            }
                        }

                        // Delivery Photo Proof if uploaded by driver
                        if (booking.deliveryPhotoPath.isNotBlank() && File(booking.deliveryPhotoPath).exists()) {
                            Text(
                                text = language.t("Delivery Proof Photo", "डिलीवरी प्रमाण फोटो"),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess
                            )
                            AsyncImage(
                                model = File(booking.deliveryPhotoPath),
                                contentDescription = "Delivery Proof",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        HorizontalDivider()

                        // Actions Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    IntentHelpers.openGoogleMapsDirections(context, booking.pickupLocation, booking.dropLocation)
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(language.t("Route", "मैप"))
                            }

                            OutlinedButton(
                                onClick = { onShareInvoice(booking) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(language.t("Invoice", "इनवॉइस"))
                            }

                            if (booking.paymentStatus != PaymentStatus.PAID.name &&
                                status != BookingStatus.CANCELLED &&
                                status != BookingStatus.REJECTED
                            ) {
                                Button(
                                    onClick = { payTarget = booking },
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("Pay Now", "भुगतान करें"))
                                }
                            }

                            if (status == BookingStatus.DELIVERED && appControlConfig.enableCustomerReviews) {
                                Button(
                                    onClick = { reviewTarget = booking },
                                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("Rate Move", "रेटिंग दें"))
                                }
                            }

                            if (status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED || status == BookingStatus.ASSIGNED) {
                                TextButton(onClick = { onCancelBooking(booking) }) {
                                    Text(language.t("Cancel", "रद्द करें"), color = RoseDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Pay Online Dialog
    payTarget?.let { booking ->
        val amount = if (booking.finalPrice > 0) booking.finalPrice else booking.estimatedPrice
        var selectedMethod by remember { mutableStateOf(PaymentMethod.UPI) }
        var refCode by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { payTarget = null },
            title = { Text(language.t("Pay for ${booking.bookingCode}", "${booking.bookingCode} का भुगतान")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${language.t("Amount Due", "देय राशि")}: ${PricingEngine.formatInr(amount)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SafetyOrange,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                selectedMethod = PaymentMethod.UPI
                                IntentHelpers.launchUpiPayment(
                                    context,
                                    settings.upiId,
                                    settings.businessName,
                                    amount,
                                    "Booking ${booking.bookingCode}"
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("UPI App") }
                        OutlinedButton(
                            onClick = {
                                selectedMethod = PaymentMethod.RAZORPAY
                                IntentHelpers.launchRazorpayPayment(
                                    context,
                                    settings.razorpayPaymentLink,
                                    amount,
                                    booking.bookingCode
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Razorpay") }
                    }
                    OutlinedTextField(
                        value = refCode,
                        onValueChange = { refCode = it },
                        label = { Text(language.t("Enter UTR / Payment Reference *", "UTR / पेमेंट रेफरेंस दर्ज करें *")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (refCode.trim().length >= 4) {
                            onRecordPayment(booking, amount, selectedMethod, PaymentStatus.PAID, refCode.trim())
                            payTarget = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text(language.t("Confirm Payment", "भुगतान दर्ज करें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { payTarget = null }) { Text(language.t("Close", "बंद करें")) }
            }
        )
    }

    // Customer Review & Rating Dialog
    reviewTarget?.let { booking ->
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text(language.t("Rate Your Shifting Experience", "अपने अनुभव को रेट करें")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(booking.bookingCode, style = MaterialTheme.typography.labelLarge, color = RoyalBlue)
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= rating) AmberPending else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text(language.t("Write your feedback", "अपनी प्रतिक्रिया लिखें")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitReview(booking, rating, comment.ifBlank { "Great shifting service!" })
                        reviewTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange)
                ) {
                    Text(language.t("Submit Review", "समीक्षा सबमिट करें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewTarget = null }) { Text(language.t("Cancel", "रद्द करें")) }
            }
        )
    }
}

@Composable
fun CustomerSupportTab(
    settings: BusinessSettingsEntity,
    appControlConfig: AppControlConfigEntity = AppControlConfigEntity(),
    serviceAreas: List<ServiceAreaEntity>,
    reviews: List<ReviewEntity>,
    language: AppLanguage
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = language.t("24/7 Customer Support", "24/7 ग्राहक सहायता"),
            style = MaterialTheme.typography.headlineSmall,
            color = RoyalBlue
        )

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(settings.businessName, style = MaterialTheme.typography.titleLarge, color = RoyalBlue)
                Text(settings.tagline, style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Text("${language.t("Helpline", "हेल्पलाइन")}: ${settings.supportPhone}", style = MaterialTheme.typography.bodyMedium)
                Text("${language.t("Head Office", "मुख्य कार्यालय")}: ${settings.officeAddress}, ${settings.headquartersCity}", style = MaterialTheme.typography.bodyMedium)
                Text("GSTIN: ${settings.gstin}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("UPI ID: ${settings.upiId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            IntentHelpers.openWhatsAppSupport(
                                context,
                                settings.whatsappNumber,
                                "Hello ${settings.businessName}, I would like to inquire about shifting services."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("whatsapp_support_button")
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                    Button(
                        onClick = { IntentHelpers.dialPhone(context, settings.supportPhone) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("phone_support_button")
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(language.t("Call Support", "कॉल करें"))
                    }
                }
            }
        }

        if (appControlConfig.enableCustomerReviews) {
            Text(
                text = language.t("Customer Reviews (${reviews.size})", "ग्राहक समीक्षाएं (${reviews.size})"),
                style = MaterialTheme.typography.titleMedium
            )

            if (reviews.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SkyBlueTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = language.t(
                            "No customer reviews yet. Reviews appear here after delivered moves are rated.",
                            "अभी तक कोई समीक्षा नहीं है। डिलीवरी के बाद ग्राहक रेटिंग यहाँ दिखाई देगी।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoyalBlue,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                reviews.forEach { review ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(review.customerName, style = MaterialTheme.typography.titleSmall)
                                Text("★".repeat(review.rating), color = AmberPending, fontWeight = FontWeight.Bold)
                            }
                            Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                            Text(review.bookingCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (review.adminReply.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SkyBlueTint,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${settings.businessName} ${language.t("Reply", "उत्तर")}:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = review.adminReply,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DeepNavy
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "${language.t("Active Service Areas", "सक्रिय सेवा क्षेत्र")}: ${serviceAreas.joinToString(", ") { it.cityName }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
