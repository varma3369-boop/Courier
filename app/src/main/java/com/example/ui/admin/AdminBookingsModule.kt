package com.example.ui.admin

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.PaymentMethod
import com.example.data.local.PaymentStatus
import com.example.data.local.UserAccountEntity
import com.example.data.local.VehicleEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.IntentHelpers
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.SlateBorder

@Composable
fun AdminBookingsModule(
    bookings: List<BookingEntity>,
    drivers: List<UserAccountEntity>,
    vehicles: List<VehicleEntity>,
    language: AppLanguage,
    onConfirmOrReject: (BookingEntity, Double, Boolean) -> Unit,
    onUpdateStatus: (BookingEntity, BookingStatus) -> Unit,
    onAssignDriver: (BookingEntity, UserAccountEntity, String, String) -> Unit,
    onRecordPayment: (BookingEntity, Double, PaymentMethod, PaymentStatus, String) -> Unit,
    onShareInvoice: (BookingEntity) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var dateFilter by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") }
    var page by remember { mutableIntStateOf(0) }
    val pageSize = 8

    var approveTarget by remember { mutableStateOf<BookingEntity?>(null) }
    var statusTarget by remember { mutableStateOf<BookingEntity?>(null) }
    var assignTarget by remember { mutableStateOf<BookingEntity?>(null) }
    var paymentTarget by remember { mutableStateOf<BookingEntity?>(null) }

    val filtered = remember(bookings, searchQuery, dateFilter, statusFilter) {
        bookings.filter { b ->
            val matchesQuery = searchQuery.isBlank() ||
                b.customerName.contains(searchQuery, ignoreCase = true) ||
                b.customerPhone.contains(searchQuery, ignoreCase = true) ||
                b.bookingCode.contains(searchQuery, ignoreCase = true) ||
                b.pickupLocation.contains(searchQuery, ignoreCase = true) ||
                b.dropLocation.contains(searchQuery, ignoreCase = true)

            val matchesDate = dateFilter.isBlank() || b.shiftingDate.contains(dateFilter, ignoreCase = true)

            val matchesStatus = when (statusFilter) {
                "PENDING" -> b.bookingStatus == BookingStatus.PENDING.name
                "CONFIRMED" -> b.bookingStatus == BookingStatus.CONFIRMED.name
                "ONGOING" -> b.bookingStatus in listOf(
                    BookingStatus.ASSIGNED.name,
                    BookingStatus.DRIVER_ACCEPTED.name,
                    BookingStatus.PICKUP_COMPLETED.name,
                    BookingStatus.IN_TRANSIT.name
                )
                "DELIVERED" -> b.bookingStatus == BookingStatus.DELIVERED.name
                "CANCELLED" -> b.bookingStatus == BookingStatus.CANCELLED.name || b.bookingStatus == BookingStatus.REJECTED.name
                else -> true
            }
            matchesQuery && matchesDate && matchesStatus
        }
    }

    val totalPages = ((filtered.size - 1) / pageSize + 1).coerceAtLeast(1)
    val safePage = page.coerceIn(0, totalPages - 1)
    val pagedBookings = filtered.drop(safePage * pageSize).take(pageSize)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search & Date Filter Bar
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it; page = 0 },
                        label = { Text(language.t("Search customer, phone, code...", "ग्राहक, फोन या कोड खोजें")) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("bookings_search_input")
                    )
                    OutlinedTextField(
                        value = dateFilter,
                        onValueChange = { dateFilter = it; page = 0 },
                        label = { Text(language.t("Date (e.g. Dec)", "तारीख फ़िल्टर")) },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val chips = listOf(
                        "ALL" to "${language.t("All", "सभी")} (${bookings.size})",
                        "PENDING" to language.t("Pending", "लंबित"),
                        "CONFIRMED" to language.t("Confirmed", "कन्फर्म"),
                        "ONGOING" to language.t("Ongoing", "सक्रिय"),
                        "DELIVERED" to language.t("Completed", "पूर्ण"),
                        "CANCELLED" to language.t("Cancelled", "रद्द")
                    )
                    chips.forEach { (key, label) ->
                        FilterChip(
                            selected = statusFilter == key,
                            onClick = { statusFilter = key; page = 0 },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepNavy,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        }

        if (pagedBookings.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    title = language.t("No Matching Bookings", "कोई बुकिंग नहीं मिली"),
                    description = language.t(
                        "Real customer bookings appear here as soon as orders are submitted.",
                        "ग्राहक द्वारा की गई सभी बुकिंग तुरंत यहाँ दिखाई देंगी।"
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(pagedBookings, key = { it.id }) { booking ->
                    val effectivePrice = if (booking.finalPrice > 0) booking.finalPrice else booking.estimatedPrice
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${booking.bookingCode} • ${booking.customerName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "+91 ${booking.customerPhone} • ${booking.shiftingDate} (${booking.shiftingTime})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                BookingStatusBadge(booking.bookingStatus, language)
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkyBlueTint,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Pickup: ${booking.pickupLocation}", style = MaterialTheme.typography.bodySmall, color = DeepNavy)
                                    Text("Drop: ${booking.dropLocation}", style = MaterialTheme.typography.bodySmall, color = DeepNavy)
                                    Text(
                                        text = "${booking.houseSize} • ${booking.vehicleType} • ${booking.distanceKm} km • ${booking.servicesCsv}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalBlue
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Est: ${PricingEngine.formatInr(booking.estimatedPrice)}  |  Final: ${PricingEngine.formatInr(effectivePrice)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SafetyOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (booking.assignedDriverName.isNotBlank()) {
                                        Text(
                                            text = "Driver: ${booking.assignedDriverName} (${booking.assignedVehicleNumber})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(booking.paymentMethod, style = MaterialTheme.typography.labelSmall)
                                    PaymentStatusBadge(booking.paymentStatus, language)
                                }
                            }

                            HorizontalDivider(color = SlateBorder)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (booking.bookingStatus == BookingStatus.PENDING.name) {
                                    Button(
                                        onClick = { approveTarget = booking },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("accept_booking_${booking.id}")
                                    ) { Text(language.t("Accept & Price", "स्वीकार करें")) }

                                    OutlinedButton(
                                        onClick = { onConfirmOrReject(booking, 0.0, false) },
                                        shape = RoundedCornerShape(10.dp)
                                    ) { Text(language.t("Reject", "अस्वीकार"), color = RoseDanger) }
                                }

                                Button(
                                    onClick = { assignTarget = booking },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("Assign Driver", "ड्राइवर सौंपें"))
                                }

                                OutlinedButton(
                                    onClick = { statusTarget = booking },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("Status", "स्थिति"))
                                }

                                OutlinedButton(
                                    onClick = { paymentTarget = booking },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("Payment", "भुगतान"))
                                }

                                OutlinedButton(
                                    onClick = { onShareInvoice(booking) },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDF")
                                }

                                IconButton(onClick = { IntentHelpers.dialPhone(context, booking.customerPhone) }) {
                                    Icon(Icons.Default.Call, contentDescription = "Call Customer", tint = RoyalBlue)
                                }
                                IconButton(
                                    onClick = {
                                        IntentHelpers.openWhatsAppSupport(
                                            context,
                                            booking.customerPhone,
                                            "Hello ${booking.customerName}, regarding your booking ${booking.bookingCode} with Apna Packers & Movers."
                                        )
                                    }
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = "WhatsApp Customer", tint = EmeraldSuccess)
                                }
                                IconButton(
                                    onClick = {
                                        IntentHelpers.openGoogleMapsDirections(context, booking.pickupLocation, booking.dropLocation)
                                    }
                                ) {
                                    Icon(Icons.Default.Map, contentDescription = "Open Route", tint = DeepNavy)
                                }
                            }
                        }
                    }
                }
            }

            // Pagination Bar
            PaginationFooter(
                currentPage = safePage,
                totalPages = totalPages,
                totalItems = filtered.size,
                onPrev = { if (safePage > 0) page = safePage - 1 },
                onNext = { if (safePage < totalPages - 1) page = safePage + 1 }
            )
        }
    }

    // Accept & Set Final Price Dialog
    approveTarget?.let { booking ->
        var priceStr by remember { mutableStateOf(booking.estimatedPrice.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { approveTarget = null },
            title = { Text("Confirm Booking & Final Price") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${booking.bookingCode} • ${booking.customerName}", fontWeight = FontWeight.Bold)
                    Text("Estimated Quote: ${PricingEngine.formatInr(booking.estimatedPrice)}")
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Final Confirmed Price (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onConfirmOrReject(booking, priceStr.toDoubleOrNull() ?: booking.estimatedPrice, true)
                        approveTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                ) { Text("Confirm & Notify Customer") }
            },
            dismissButton = { TextButton(onClick = { approveTarget = null }) { Text("Cancel") } }
        )
    }

    // Update Status Dialog
    statusTarget?.let { booking ->
        var chosen by remember { mutableStateOf(runCatching { BookingStatus.valueOf(booking.bookingStatus) }.getOrDefault(BookingStatus.PENDING)) }
        AlertDialog(
            onDismissRequest = { statusTarget = null },
            title = { Text("Update Status • ${booking.bookingCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BookingStatus.entries.forEach { st ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            RadioButton(selected = chosen == st, onClick = { chosen = st })
                            Text(st.labelEn, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateStatus(booking, chosen)
                        statusTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) { Text("Save & Notify") }
            },
            dismissButton = { TextButton(onClick = { statusTarget = null }) { Text("Cancel") } }
        )
    }

    // Assign Driver & Vehicle Dialog
    assignTarget?.let { booking ->
        val activeDrivers = drivers.filter { it.isActive }
        var selectedDriver by remember { mutableStateOf(activeDrivers.firstOrNull { it.driverAvailable } ?: activeDrivers.firstOrNull()) }
        var vehicleReg by remember { mutableStateOf(selectedDriver?.vehicleNumber ?: vehicles.firstOrNull { it.isAvailable }?.registrationNumber ?: "") }
        var teamNotes by remember { mutableStateOf(selectedDriver?.teamMembers ?: "") }

        AlertDialog(
            onDismissRequest = { assignTarget = null },
            title = { Text("Assign Driver & Vehicle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeDrivers.isEmpty()) {
                        Text("No active drivers found. Add drivers in the Drivers & Staff module first.", color = RoseDanger)
                    } else {
                        activeDrivers.forEach { drv ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                RadioButton(
                                    selected = selectedDriver?.id == drv.id,
                                    onClick = {
                                        selectedDriver = drv
                                        vehicleReg = drv.vehicleNumber
                                        teamNotes = drv.teamMembers
                                    }
                                )
                                Column {
                                    Text("${drv.fullName} ${if (drv.driverAvailable) "• Available" else "• Busy"}", style = MaterialTheme.typography.titleSmall)
                                    Text("${drv.vehicleNumber} • ${drv.city}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = vehicleReg,
                            onValueChange = { vehicleReg = it.uppercase() },
                            label = { Text("Assigned Vehicle Registration") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = teamNotes,
                            onValueChange = { teamNotes = it },
                            label = { Text("Moving Helpers / Team Members") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                if (selectedDriver != null) {
                    Button(
                        onClick = {
                            onAssignDriver(booking, selectedDriver!!, vehicleReg, teamNotes)
                            assignTarget = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                    ) { Text("Assign & Notify") }
                }
            },
            dismissButton = { TextButton(onClick = { assignTarget = null }) { Text("Close") } }
        )
    }

    // Record Payment Dialog
    paymentTarget?.let { booking ->
        val defaultAmt = if (booking.finalPrice > 0) booking.finalPrice else booking.estimatedPrice
        var amountStr by remember { mutableStateOf(defaultAmt.toInt().toString()) }
        var method by remember { mutableStateOf(runCatching { PaymentMethod.valueOf(booking.paymentMethod) }.getOrDefault(PaymentMethod.COD)) }
        var status by remember { mutableStateOf(PaymentStatus.PAID) }
        var ref by remember { mutableStateOf(booking.paymentReference) }

        AlertDialog(
            onDismissRequest = { paymentTarget = null },
            title = { Text("Record Payment • ${booking.bookingCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMethod.entries.forEach { m ->
                            FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m.name) })
                        }
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(PaymentStatus.PAID, PaymentStatus.PARTIAL, PaymentStatus.PENDING, PaymentStatus.FAILED).forEach { s ->
                            FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s.name) })
                        }
                    }
                    OutlinedTextField(
                        value = ref,
                        onValueChange = { ref = it },
                        label = { Text("Transaction Ref / UTR") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRecordPayment(booking, amountStr.toDoubleOrNull() ?: defaultAmt, method, status, ref)
                        paymentTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) { Text("Save Payment") }
            },
            dismissButton = { TextButton(onClick = { paymentTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun PaginationFooter(
    currentPage: Int,
    totalPages: Int,
    totalItems: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Page ${currentPage + 1} of $totalPages ($totalItems records)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onPrev, enabled = currentPage > 0, shape = RoundedCornerShape(10.dp)) {
                Text("Prev")
            }
            OutlinedButton(onClick = onNext, enabled = currentPage < totalPages - 1, shape = RoundedCornerShape(10.dp)) {
                Text("Next")
            }
        }
    }
}
