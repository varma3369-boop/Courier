package com.example.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppControlConfigEntity
import com.example.data.local.BookingEntity
import com.example.data.local.BusinessSettingsEntity
import com.example.data.local.DiscountType
import com.example.data.local.HouseSize
import com.example.data.local.OfferEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.PaymentStatus
import com.example.data.local.PricingConfigEntity
import com.example.data.local.ServiceAreaEntity
import com.example.data.local.ShiftingService
import com.example.data.local.UserAccountEntity
import com.example.data.local.VehicleType
import com.example.data.prefs.AppLanguage
import com.example.domain.IntentHelpers
import com.example.domain.PriceEstimateInput
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.WarmOrangeTint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomerBookingTab(
    user: UserAccountEntity,
    pricingConfig: PricingConfigEntity,
    activeOffers: List<OfferEntity>,
    serviceAreas: List<ServiceAreaEntity>,
    settings: BusinessSettingsEntity,
    appControlConfig: AppControlConfigEntity = AppControlConfigEntity(),
    language: AppLanguage,
    initialService: ShiftingService?,
    onValidatePromo: (String, (OfferEntity?) -> Unit) -> Unit,
    onBookingSubmitted: (BookingEntity) -> Unit
) {
    val context = LocalContext.current
    val tomorrowDate = remember {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)
    }

    var pickupLocation by remember { mutableStateOf("") }
    var dropLocation by remember { mutableStateOf("") }
    var pickupCity by remember { mutableStateOf(serviceAreas.firstOrNull()?.cityName ?: user.city.ifBlank { "Delhi NCR" }) }
    var dropCity by remember { mutableStateOf(serviceAreas.firstOrNull()?.cityName ?: user.city.ifBlank { "Delhi NCR" }) }
    var shiftingDate by remember { mutableStateOf(tomorrowDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var shiftingTime by remember { mutableStateOf("09:00 AM - 12:00 PM") }

    var houseSize by remember { mutableStateOf(HouseSize.BHK_2) }
    var vehicleType by remember { mutableStateOf(HouseSize.BHK_2.recommendedVehicle) }
    var distanceKm by remember { mutableIntStateOf(18) }
    var workerCount by remember { mutableIntStateOf(HouseSize.BHK_2.defaultWorkers) }
    var selectedServices by remember {
        mutableStateOf(
            setOf(
                initialService ?: ShiftingService.HOUSEHOLD,
                ShiftingService.PACKING_UNPACKING,
                ShiftingService.LOADING_UNLOADING
            )
        )
    }
    var includePacking by remember { mutableStateOf(true) }
    var includeLoading by remember { mutableStateOf(true) }
    var customerNotes by remember { mutableStateOf("") }

    var promoInput by remember { mutableStateOf("") }
    var appliedOffer by remember { mutableStateOf<OfferEntity?>(null) }
    var promoMessage by remember { mutableStateOf<String?>(null) }

    val availablePaymentMethods = remember(appControlConfig.enableOnlinePayments, appControlConfig.enableCodPayments) {
        buildList {
            if (appControlConfig.enableOnlinePayments) {
                add(PaymentMethod.UPI)
                add(PaymentMethod.RAZORPAY)
            }
            if (appControlConfig.enableCodPayments) {
                add(PaymentMethod.COD)
            }
            if (isEmpty()) add(PaymentMethod.COD)
        }
    }

    var paymentMethod by remember { mutableStateOf(availablePaymentMethods.first()) }
    var paymentRef by remember { mutableStateOf("") }
    var markedOnlinePaid by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(availablePaymentMethods) {
        if (paymentMethod !in availablePaymentMethods) {
            paymentMethod = availablePaymentMethods.first()
            markedOnlinePaid = false
        }
    }

    LaunchedEffect(appControlConfig.enablePromoCoupons) {
        if (!appControlConfig.enablePromoCoupons) {
            appliedOffer = null
            promoMessage = null
        }
    }

    LaunchedEffect(initialService) {
        if (initialService != null) {
            selectedServices = selectedServices + initialService
            if (initialService == ShiftingService.OFFICE) {
                houseSize = HouseSize.OFFICE
                vehicleType = HouseSize.OFFICE.recommendedVehicle
                workerCount = HouseSize.OFFICE.defaultWorkers
            }
        }
    }

    val breakdown by remember(
        pricingConfig, houseSize, distanceKm, vehicleType, workerCount,
        selectedServices, includePacking, includeLoading, appliedOffer
    ) {
        derivedStateOf {
            PricingEngine.calculate(
                config = pricingConfig,
                input = PriceEstimateInput(
                    houseSize = houseSize,
                    distanceKm = distanceKm,
                    vehicleType = vehicleType,
                    workerCount = workerCount,
                    selectedServices = selectedServices,
                    includePacking = includePacking,
                    includeLoading = includeLoading,
                    appliedOffer = appliedOffer
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = language.t("Book Your Move & Instant Quote", "शिफ्टिंग बुक करें और तुरंत अनुमान पाएं"),
            style = MaterialTheme.typography.headlineSmall,
            color = RoyalBlue
        )

        if (!appControlConfig.acceptNewBookings) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RoseContainer,
                border = BorderStroke(1.dp, RoseDanger.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().testTag("bookings_paused_banner")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = language.t("New Bookings Temporarily Paused", "नई बुकिंग अस्थायी रूप से बंद हैं"),
                        style = MaterialTheme.typography.titleSmall,
                        color = RoseDanger,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = appControlConfig.bookingPausedMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 1. Locations Card
        SectionCard(title = language.t("1. Pickup & Drop Details", "1. पिकअप और ड्रॉप पता")) {
            OutlinedTextField(
                value = pickupLocation,
                onValueChange = { pickupLocation = it; validationError = null },
                label = { Text(language.t("Pickup Full Address *", "पिकअप पूरा पता *")) },
                leadingIcon = { Icon(Icons.Default.MyLocation, contentDescription = null, tint = RoyalBlue) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pickup_location_input")
            )
            OutlinedTextField(
                value = dropLocation,
                onValueChange = { dropLocation = it; validationError = null },
                label = { Text(language.t("Drop Full Address *", "ड्रॉप पूरा पता *")) },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = SafetyOrange) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drop_location_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = pickupCity,
                    onValueChange = { pickupCity = it },
                    label = { Text(language.t("Pickup City", "पिकअप शहर")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = dropCity,
                    onValueChange = { dropCity = it },
                    label = { Text(language.t("Drop City", "ड्रॉप शहर")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (pickupLocation.isNotBlank() && dropLocation.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        IntentHelpers.openGoogleMapsDirections(
                            context,
                            "$pickupLocation, $pickupCity",
                            "$dropLocation, $dropCity"
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = RoyalBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(language.t("Preview Route in Google Maps", "गूगल मैप्स में रूट देखें"))
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${language.t("Estimated Distance", "अनुमानित दूरी")}: $distanceKm km",
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalBlue
                )
                Text(
                    text = "${PricingEngine.formatInr(pricingConfig.perKmRate)}/km",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Slider(
                value = distanceKm.toFloat(),
                onValueChange = { distanceKm = it.toInt().coerceAtLeast(1) },
                valueRange = 2f..500f,
                colors = SliderDefaults.colors(
                    thumbColor = SafetyOrange,
                    activeTrackColor = RoyalBlue
                )
            )
            OutlinedTextField(
                value = distanceKm.toString(),
                onValueChange = { txt ->
                    val parsed = txt.filter { it.isDigit() }.toIntOrNull()
                    if (parsed != null && parsed in 1..3500) distanceKm = parsed
                },
                label = { Text(language.t("Exact Distance (km)", "सटीक दूरी (किमी)")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 2. Date & Time
        SectionCard(title = language.t("2. Shifting Date & Time", "2. शिफ्टिंग की तारीख और समय")) {
            OutlinedButton(
                onClick = { showDatePicker = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("select_date_button")
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = RoyalBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("${language.t("Shifting Date", "तारीख")}: $shiftingDate")
            }

            val slots = listOf("08:00 AM - 11:00 AM", "12:00 PM - 03:00 PM", "04:00 PM - 07:00 PM")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                slots.forEach { slot ->
                    FilterChip(
                        selected = shiftingTime == slot,
                        onClick = { shiftingTime = slot },
                        label = { Text(slot) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }
        }

        // 3. Property Size, Services, Vehicle & Crew
        SectionCard(title = language.t("3. Property Size & Services", "3. घर का आकार और सेवाएं")) {
            Text(
                text = language.t("Select House / Office Size", "घर या ऑफिस का आकार चुनें"),
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HouseSize.entries.forEach { size ->
                    FilterChip(
                        selected = houseSize == size,
                        onClick = {
                            houseSize = size
                            vehicleType = size.recommendedVehicle
                            workerCount = size.defaultWorkers
                        },
                        label = { Text(if (language == AppLanguage.HI) size.labelHi else size.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = PureWhite
                        ),
                        modifier = Modifier.testTag("house_size_${size.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = language.t("Select Shifting Services", "शिफ्टिंग सेवाएं चुनें"),
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShiftingService.entries.forEach { service ->
                    val selected = service in selectedServices
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedServices = if (selected && selectedServices.size > 1) {
                                selectedServices - service
                            } else {
                                selectedServices + service
                            }
                            if (service == ShiftingService.PACKING_UNPACKING) {
                                includePacking = service in selectedServices
                            }
                            if (service == ShiftingService.LOADING_UNLOADING) {
                                includeLoading = service in selectedServices
                            }
                        },
                        label = { Text(if (language == AppLanguage.HI) service.labelHi else service.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SafetyOrange,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = language.t("Vehicle Required", "आवश्यक वाहन"),
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VehicleType.entries.forEach { v ->
                    FilterChip(
                        selected = vehicleType == v,
                        onClick = { vehicleType = v },
                        label = { Text(if (language == AppLanguage.HI) v.labelHi else v.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalBlue,
                            selectedLabelColor = PureWhite
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(language.t("Packing Material & Wrapping", "पैकिंग सामग्री और रैपिंग"), style = MaterialTheme.typography.bodyMedium)
                Switch(checked = includePacking, onCheckedChange = { includePacking = it })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(language.t("Loading & Unloading", "लोडिंग और अनलोडिंग"), style = MaterialTheme.typography.bodyMedium)
                Switch(checked = includeLoading, onCheckedChange = { includeLoading = it })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(language.t("Moving Workers / Labour", "मजदूर / शिफ्टिंग स्टाफ"), style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (workerCount > 1) workerCount-- }) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease workers")
                    }
                    Text(
                        text = "$workerCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { if (workerCount < 12) workerCount++ }) {
                        Icon(Icons.Default.Add, contentDescription = "Increase workers")
                    }
                }
            }

            OutlinedTextField(
                value = customerNotes,
                onValueChange = { customerNotes = it },
                label = { Text(language.t("Special Instructions (Floor, Lift, Fragile items)", "विशेष निर्देश (फ्लोर, लिफ्ट, नाजुक सामान)")) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 4. Promo Code & Live Automatic Price Estimate
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SkyBlueTint),
            border = BorderStroke(1.5.dp, RoyalBlue.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = language.t("Estimated Moving Price Breakdown", "अनुमानित शिफ्टिंग मूल्य विवरण"),
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalBlue,
                    fontWeight = FontWeight.Bold
                )

                // Promo Code Row (controlled live via Apna Admin -> App Management)
                if (appControlConfig.enablePromoCoupons) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = promoInput,
                            onValueChange = { promoInput = it.uppercase(Locale.getDefault()) },
                            label = { Text(language.t("Promo / Offer Code", "प्रोमो कोड")) },
                            leadingIcon = { Icon(Icons.Default.LocalOffer, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (promoInput.isBlank()) {
                                    appliedOffer = null
                                    promoMessage = null
                                } else {
                                    onValidatePromo(promoInput) { found ->
                                        appliedOffer = found
                                        promoMessage = if (found != null) {
                                            val label = if (found.discountType == DiscountType.FIXED.name && found.fixedAmount > 0.0) {
                                                "Flat ${PricingEngine.formatInr(found.fixedAmount)} OFF"
                                            } else {
                                                "${found.discountPercent}% OFF"
                                            }
                                            "Offer ${found.code} applied ($label)!"
                                        } else {
                                            "Invalid, expired, or inactive promo code"
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                        ) {
                            Text(language.t("Apply", "लागू करें"))
                        }
                    }

                    val validOffers = remember(activeOffers) {
                        activeOffers.filter { !PricingEngine.isOfferExpired(it.expiryDate) }
                    }
                    if (validOffers.isNotEmpty() && appliedOffer == null) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            validOffers.forEach { offer ->
                                val badge = if (offer.discountType == DiscountType.FIXED.name && offer.fixedAmount > 0.0) {
                                    "Flat ${PricingEngine.formatInr(offer.fixedAmount)} OFF"
                                } else {
                                    "${offer.discountPercent}% OFF"
                                }
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        promoInput = offer.code
                                        appliedOffer = offer
                                        promoMessage = "Offer ${offer.code} applied ($badge)!"
                                    },
                                    label = { Text("${offer.code} ($badge)") }
                                )
                            }
                        }
                    }

                    promoMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (appliedOffer != null) EmeraldSuccess else RoseDanger
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                PriceLine(language.t("Base Shifting (${houseSize.labelEn})", "बेस चार्ज (${houseSize.labelHi})"), breakdown.baseRoomCharge)
                PriceLine(language.t("Distance ($distanceKm km)", "दूरी ($distanceKm किमी)"), breakdown.distanceCharge)
                PriceLine(language.t("Vehicle (${vehicleType.labelEn})", "वाहन शुल्क"), breakdown.vehicleCharge)
                if (breakdown.packingCharge > 0) {
                    PriceLine(language.t("Packing Material", "पैकिंग सामग्री"), breakdown.packingCharge)
                }
                PriceLine(language.t("Labour ($workerCount workers)", "मजदूरी ($workerCount स्टाफ)"), breakdown.labourCharge)
                if (breakdown.loadingUnloadingCharge > 0) {
                    PriceLine(language.t("Loading & Unloading", "लोडिंग और अनलोडिंग"), breakdown.loadingUnloadingCharge)
                }
                if (breakdown.extraServicesCharge > 0) {
                    PriceLine(language.t("Bike / Car Transport", "बाइक / कार ट्रांसपोर्ट"), breakdown.extraServicesCharge)
                }
                if (breakdown.discountAmount > 0) {
                    PriceLine(language.t("Offer Discount", "ऑफर छूट"), -breakdown.discountAmount, isDiscount = true)
                }
                PriceLine(language.t("GST (${pricingConfig.gstPercent}%)", "GST (${pricingConfig.gstPercent}%)"), breakdown.gstAmount)

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = language.t("Estimated Total", "कुल अनुमानित मूल्य"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = PricingEngine.formatInr(breakdown.totalEstimatedPrice),
                        style = MaterialTheme.typography.headlineSmall,
                        color = SafetyOrange,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("estimated_price_text")
                    )
                }

                Text(
                    text = language.t(
                        "* Estimated price shown. Final price will be confirmed by ${settings.businessName} after reviewing inventory.",
                        "* यह अनुमानित मूल्य है। अंतिम मूल्य की पुष्टि ${settings.businessName} द्वारा की जाएगी।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 5. Payment Option (UPI / Razorpay / COD — controlled by Admin App Management)
        SectionCard(title = language.t("4. Select Payment Method", "4. भुगतान का तरीका चुनें")) {
            availablePaymentMethods.forEach { method ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = paymentMethod == method,
                        onClick = {
                            paymentMethod = method
                            markedOnlinePaid = false
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (language == AppLanguage.HI) method.labelHi else method.labelEn,
                            style = MaterialTheme.typography.titleSmall
                        )
                        val desc = when (method) {
                            PaymentMethod.UPI -> "${language.t("Pay via GPay, PhonePe, Paytm to", "UPI आईडी पर भुगतान करें")}: ${settings.upiId}"
                            PaymentMethod.RAZORPAY -> language.t("Cards, NetBanking, UPI via Razorpay Checkout", "रेज़रपे के माध्यम से कार्ड, नेटबैंकिंग, UPI")
                            PaymentMethod.COD -> language.t("Pay cash or UPI directly to the team on delivery", "डिलीवरी के समय टीम को नकद या UPI दें")
                        }
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (paymentMethod == PaymentMethod.UPI || paymentMethod == PaymentMethod.RAZORPAY) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmOrangeTint,
                    border = BorderStroke(1.dp, SafetyOrange.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (paymentMethod == PaymentMethod.UPI) {
                                    IntentHelpers.launchUpiPayment(
                                        context = context,
                                        upiId = settings.upiId,
                                        payeeName = settings.businessName,
                                        amount = breakdown.totalEstimatedPrice,
                                        transactionNote = "Booking by ${user.fullName}"
                                    )
                                } else {
                                    IntentHelpers.launchRazorpayPayment(
                                        context = context,
                                        paymentLink = settings.razorpayPaymentLink,
                                        amount = breakdown.totalEstimatedPrice,
                                        bookingCode = "ADVANCE-${user.phone.takeLast(4)}"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Payment, contentDescription = null, tint = SafetyOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (paymentMethod == PaymentMethod.UPI) {
                                    language.t("Open UPI App to Pay ${PricingEngine.formatInr(breakdown.totalEstimatedPrice)}", "UPI ऐप खोलें")
                                } else {
                                    language.t("Pay via Razorpay (${PricingEngine.formatInr(breakdown.totalEstimatedPrice)})", "रेज़रपे से भुगतान करें")
                                }
                            )
                        }

                        OutlinedTextField(
                            value = paymentRef,
                            onValueChange = {
                                paymentRef = it
                                markedOnlinePaid = it.trim().length >= 6
                            },
                            label = { Text(language.t("UTR / Razorpay Payment ID (Optional if paying later)", "UTR / पेमेंट रेफरेंस नंबर")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (markedOnlinePaid) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = language.t("Payment reference attached — will be verified on booking.", "भुगतान रेफरेंस संलग्न है।"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess
                                )
                            }
                        }
                    }
                }
            }
        }

        validationError?.let { err ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoseContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = err,
                    color = RoseDanger,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            enabled = appControlConfig.acceptNewBookings,
            onClick = {
                if (pickupLocation.isBlank() || dropLocation.isBlank()) {
                    validationError = language.t(
                        "Please enter both pickup and drop locations.",
                        "कृपया पिकअप और ड्रॉप दोनों पते दर्ज करें।"
                    )
                    return@Button
                }
                val payStatus = if (paymentMethod != PaymentMethod.COD && paymentRef.trim().length >= 6) {
                    PaymentStatus.PAID.name
                } else {
                    PaymentStatus.PENDING.name
                }
                val booking = BookingEntity(
                    bookingCode = "",
                    customerId = user.id,
                    customerName = user.fullName,
                    customerPhone = user.phone,
                    pickupLocation = pickupLocation.trim(),
                    dropLocation = dropLocation.trim(),
                    pickupCity = pickupCity.trim(),
                    dropCity = dropCity.trim(),
                    shiftingDate = shiftingDate,
                    shiftingTime = shiftingTime,
                    houseSize = houseSize.name,
                    servicesCsv = selectedServices.joinToString(",") { it.labelEn },
                    vehicleType = vehicleType.name,
                    distanceKm = distanceKm,
                    workerCount = workerCount,
                    includePacking = includePacking,
                    includeLoading = includeLoading,
                    estimatedPrice = breakdown.totalEstimatedPrice,
                    finalPrice = 0.0,
                    discountAmount = breakdown.discountAmount,
                    promoCode = appliedOffer?.code ?: "",
                    paymentMethod = paymentMethod.name,
                    paymentStatus = payStatus,
                    paymentReference = paymentRef.trim(),
                    customerNotes = customerNotes.trim()
                )
                onBookingSubmitted(booking)
            },
            colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("confirm_booking_button")
        ) {
            Text(
                text = "${language.t("Confirm Booking", "बुकिंग कन्फर्म करें")} • ${PricingEngine.formatInr(breakdown.totalEstimatedPrice)}",
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis() + 86_400_000L
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            shiftingDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(language.t("OK", "ठीक है"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(language.t("Cancel", "रद्द करें"))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = RoyalBlue,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun PriceLine(label: String, amount: Double, isDiscount: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = PricingEngine.formatInr(amount),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isDiscount) EmeraldSuccess else MaterialTheme.colorScheme.onSurface
        )
    }
}
