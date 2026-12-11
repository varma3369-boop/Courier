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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.data.local.DiscountType
import com.example.data.local.NotificationCategory
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.UserAccountEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.components.EmptyStateCard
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOffersModule(
    offers: List<OfferEntity>,
    language: AppLanguage,
    onSaveOffer: (Long, String, String, DiscountType, Int, Double, Double, Double, String) -> Unit,
    onToggleOffer: (OfferEntity) -> Unit,
    onDeleteOffer: (OfferEntity) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var discountType by remember { mutableStateOf(DiscountType.PERCENT) }
    var percent by remember { mutableStateOf("10") }
    var fixedAmt by remember { mutableStateOf("500") }
    var maxCap by remember { mutableStateOf("1000") }
    var minOrder by remember { mutableStateOf("3000") }
    var expiryDate by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = language.t("Create Discount Coupon", "नया डिस्काउंट कूपन बनाएं"),
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DiscountType.entries.forEach { dt ->
                        FilterChip(
                            selected = discountType == dt,
                            onClick = { discountType = dt },
                            label = { Text(dt.label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = PureWhite)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase(Locale.getDefault()) },
                        label = { Text("Coupon Code *") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f).testTag("coupon_code_input")
                    )
                    if (discountType == DiscountType.PERCENT) {
                        OutlinedTextField(
                            value = percent,
                            onValueChange = { percent = it.filter { c -> c.isDigit() } },
                            label = { Text("% OFF") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    } else {
                        OutlinedTextField(
                            value = fixedAmt,
                            onValueChange = { fixedAmt = it.filter { c -> c.isDigit() } },
                            label = { Text("Flat ₹ OFF") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Campaign Title / Description *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxCap, onValueChange = { maxCap = it.filter { c -> c.isDigit() } },
                        label = { Text("Max Discount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minOrder, onValueChange = { minOrder = it.filter { c -> c.isDigit() } },
                        label = { Text("Min Booking (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = DeepNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (expiryDate.isBlank()) "Select Expiry Date (Optional)" else "Expires On: $expiryDate")
                }
                Button(
                    onClick = {
                        if (code.isNotBlank() && title.isNotBlank()) {
                            onSaveOffer(
                                0L, code, title, discountType,
                                percent.toIntOrNull() ?: 10,
                                fixedAmt.toDoubleOrNull() ?: 500.0,
                                maxCap.toDoubleOrNull() ?: 1000.0,
                                minOrder.toDoubleOrNull() ?: 0.0,
                                expiryDate
                            )
                            code = ""; title = ""; expiryDate = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_coupon_btn")
                ) { Text("Create & Activate Coupon", fontWeight = FontWeight.Bold) }
            }
        }

        Text("Active & Past Coupons (${offers.size})", style = MaterialTheme.typography.titleMedium, color = DeepNavy)

        if (offers.isEmpty()) {
            EmptyStateCard(
                title = "No Coupons Created Yet",
                description = "Create percentage or flat-rupee coupons above. Active coupons are instantly usable in the Customer App."
            )
        } else {
            offers.forEach { offer ->
                val isFixed = offer.discountType == DiscountType.FIXED.name
                val expired = PricingEngine.isOfferExpired(offer.expiryDate)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(offer.code, style = MaterialTheme.typography.titleSmall, color = DeepNavy, fontWeight = FontWeight.Bold)
                                Surface(shape = RoundedCornerShape(8.dp), color = if (expired) RoseContainer else EmeraldContainer) {
                                    Text(
                                        text = if (expired) "Expired" else if (isFixed) "Flat ${PricingEngine.formatInr(offer.fixedAmount)}" else "${offer.discountPercent}% OFF",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (expired) RoseDanger else EmeraldSuccess,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(offer.title, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "Min: ${PricingEngine.formatInr(offer.minOrderAmount)} • Max: ${PricingEngine.formatInr(offer.maxDiscount)}${if (offer.expiryDate.isNotBlank()) " • Exp: ${offer.expiryDate}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = offer.isActive, onCheckedChange = { onToggleOffer(offer) })
                        IconButton(onClick = { onDeleteOffer(offer) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Coupon", tint = RoseDanger)
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis() + 30L * 86_400_000L)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        expiryDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
    }
}

@Composable
fun AdminReviewsModule(
    reviews: List<ReviewEntity>,
    language: AppLanguage,
    onReplyReview: (ReviewEntity, String) -> Unit,
    onToggleHide: (ReviewEntity) -> Unit,
    onDeleteReview: (ReviewEntity) -> Unit
) {
    var replyTarget by remember { mutableStateOf<ReviewEntity?>(null) }
    val avgRating = if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = DeepNavy)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Customer Ratings & Moderation", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                    Text("${reviews.size} total reviews • ${reviews.count { it.isHidden }} hidden", style = MaterialTheme.typography.bodySmall, color = PureWhite.copy(alpha = 0.8f))
                }
                Text(
                    text = if (reviews.isEmpty()) "— ★" else "${"%.1f".format(avgRating)} ★",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SafetyOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (reviews.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    title = "No Customer Reviews Yet",
                    description = "Verified reviews submitted after completed moves will appear here for replies and moderation."
                )
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(reviews, key = { it.id }) { rev ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = if (rev.isHidden) RoseContainer.copy(alpha = 0.35f) else PureWhite),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${rev.customerName} (${rev.bookingCode})", style = MaterialTheme.typography.titleSmall, color = DeepNavy, fontWeight = FontWeight.Bold)
                                Text("★".repeat(rev.rating), color = AmberPending, fontWeight = FontWeight.Bold)
                            }
                            Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                            if (rev.adminReply.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = SkyBlueTint, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Admin Reply: ${rev.adminReply}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoyalBlue,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = SlateBorder)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { replyTarget = rev }, shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (rev.adminReply.isBlank()) "Reply" else "Edit Reply")
                                }
                                OutlinedButton(onClick = { onToggleHide(rev) }, shape = RoundedCornerShape(10.dp)) {
                                    Icon(if (rev.isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (rev.isHidden) "Restore" else "Hide")
                                }
                                IconButton(onClick = { onDeleteReview(rev) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Review", tint = RoseDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    replyTarget?.let { rev ->
        var replyText by remember { mutableStateOf(rev.adminReply) }
        AlertDialog(
            onDismissRequest = { replyTarget = null },
            title = { Text("Reply to ${rev.customerName}") },
            text = {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = { Text("Your public response") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            onReplyReview(rev, replyText)
                            replyTarget = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) { Text("Post Reply") }
            },
            dismissButton = { TextButton(onClick = { replyTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminNotificationsModule(
    notifications: List<NotificationEntity>,
    customers: List<UserAccountEntity>,
    bookings: List<BookingEntity>,
    language: AppLanguage,
    onSendNotification: (Long?, String, String, NotificationCategory, String, String) -> Unit,
    onDeleteNotification: (NotificationEntity) -> Unit
) {
    var category by remember { mutableStateOf(NotificationCategory.PROMO) }
    var targetCustomer by remember { mutableStateOf<UserAccountEntity?>(null) } // null = All Customers
    var bookingCode by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Send Customer Notification", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)

                // Category selector
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NotificationCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                if (title.isBlank()) {
                                    title = when (cat) {
                                        NotificationCategory.BOOKING_CONFIRM -> "Booking Confirmed!"
                                        NotificationCategory.STATUS_UPDATE -> "Shifting Status Update"
                                        NotificationCategory.PROMO -> "Special Moving Discount!"
                                        NotificationCategory.GENERAL -> "Important Update from Apna Movers"
                                    }
                                }
                            },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = PureWhite)
                        )
                    }
                }

                // Target Audience Selector
                Text("Recipient", style = MaterialTheme.typography.labelMedium, color = DeepNavy)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = targetCustomer == null,
                        onClick = { targetCustomer = null },
                        label = { Text("All Customers (${customers.size})") }
                    )
                    customers.forEach { cust ->
                        FilterChip(
                            selected = targetCustomer?.id == cust.id,
                            onClick = { targetCustomer = cust },
                            label = { Text(cust.fullName) }
                        )
                    }
                }

                OutlinedTextField(
                    value = bookingCode,
                    onValueChange = { bookingCode = it.uppercase() },
                    label = { Text("Related Booking Code (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notification Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("notif_title_input")
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message *") },
                    modifier = Modifier.fillMaxWidth().testTag("notif_message_input")
                )

                Button(
                    onClick = {
                        if (title.isNotBlank() && message.isNotBlank()) {
                            onSendNotification(
                                targetCustomer?.id,
                                targetCustomer?.fullName ?: "All Customers",
                                bookingCode,
                                category,
                                title,
                                message
                            )
                            title = ""; message = ""; bookingCode = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("send_notif_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Notification Live")
                }
            }
        }

        Text("Notification History (${notifications.size})", style = MaterialTheme.typography.titleMedium, color = DeepNavy)

        if (notifications.isEmpty()) {
            EmptyStateCard(
                title = "No Notifications Sent Yet",
                description = "Automatic booking status updates and manual promotional broadcasts appear here."
            )
        } else {
            val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
            notifications.take(40).forEach { n ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(n.title, style = MaterialTheme.typography.titleSmall, color = DeepNavy, fontWeight = FontWeight.Bold)
                            Text(n.message, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "To: ${n.recipientName} • ${n.category} • ${fmt.format(Date(n.createdAt))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteNotification(n) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseDanger)
                        }
                    }
                }
            }
        }
    }
}
