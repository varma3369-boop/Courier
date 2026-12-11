package com.example.ui.admin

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.UserAccountEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.IntentHelpers
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SlateBorder

@Composable
fun AdminCustomersModule(
    customers: List<UserAccountEntity>,
    bookings: List<BookingEntity>,
    payments: List<PaymentRecordEntity>,
    language: AppLanguage,
    onToggleBlock: (UserAccountEntity, Boolean) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }
    val pageSize = 8
    var historyCustomer by remember { mutableStateOf<UserAccountEntity?>(null) }

    val filtered = remember(customers, query) {
        customers.filter { c ->
            query.isBlank() ||
                c.fullName.contains(query, ignoreCase = true) ||
                c.phone.contains(query, ignoreCase = true) ||
                c.email.contains(query, ignoreCase = true) ||
                c.city.contains(query, ignoreCase = true)
        }
    }
    val totalPages = ((filtered.size - 1) / pageSize + 1).coerceAtLeast(1)
    val safePage = page.coerceIn(0, totalPages - 1)
    val paged = filtered.drop(safePage * pageSize).take(pageSize)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it; page = 0 },
            label = { Text(language.t("Search customers by name, mobile, email...", "ग्राहक खोजें...")) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("customers_search_input")
        )

        if (paged.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    title = language.t("No Registered Customers Found", "कोई ग्राहक नहीं मिला"),
                    description = language.t(
                        "Registered customers, their total spend, booking history, and block controls appear here.",
                        "पंजीकृत ग्राहक, कुल खर्च और बुकिंग इतिहास यहाँ दिखाई देंगे।"
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(paged, key = { it.id }) { customer ->
                    val custBookings = bookings.filter { it.customerId == customer.id }
                    val custBookingIds = custBookings.map { it.id }.toSet()
                    val totalSpent = payments
                        .filter { it.bookingId in custBookingIds && (it.status == PaymentStatus.PAID.name || it.status == PaymentStatus.PARTIAL.name) }
                        .sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(customer.fullName, style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                                    Text("+91 ${customer.phone} • ${customer.city.ifBlank { "India" }}", style = MaterialTheme.typography.bodySmall)
                                    if (customer.email.isNotBlank()) {
                                        Text(customer.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (customer.isBlocked) RoseContainer else EmeraldContainer
                                ) {
                                    Text(
                                        text = if (customer.isBlocked) "Blocked" else "Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (customer.isBlocked) RoseDanger else EmeraldSuccess,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${language.t("Bookings", "बुकिंग")}: ${custBookings.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RoyalBlue
                                )
                                Text(
                                    text = "${language.t("Total Spent", "कुल खर्च")}: ${PricingEngine.formatInr(totalSpent)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SafetyOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            HorizontalDivider(color = SlateBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { historyCustomer = customer },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(language.t("History", "इतिहास"))
                                }
                                Button(
                                    onClick = { onToggleBlock(customer, !customer.isBlocked) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (customer.isBlocked) EmeraldSuccess else RoseDanger
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("block_customer_${customer.id}")
                                ) {
                                    Icon(
                                        imageVector = if (customer.isBlocked) Icons.Default.CheckCircle else Icons.Default.Block,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (customer.isBlocked) language.t("Unblock", "अनलॉक") else language.t("Block", "ब्लॉक"))
                                }
                                IconButton(onClick = { IntentHelpers.dialPhone(context, customer.phone) }) {
                                    Icon(Icons.Default.Call, contentDescription = "Call Customer", tint = RoyalBlue)
                                }
                            }
                        }
                    }
                }
            }

            PaginationFooter(
                currentPage = safePage,
                totalPages = totalPages,
                totalItems = filtered.size,
                onPrev = { if (safePage > 0) page = safePage - 1 },
                onNext = { if (safePage < totalPages - 1) page = safePage + 1 }
            )
        }
    }

    // Complete Customer Booking History Modal
    historyCustomer?.let { cust ->
        val hist = bookings.filter { it.customerId == cust.id }
        AlertDialog(
            onDismissRequest = { historyCustomer = null },
            title = { Text("${cust.fullName} — Booking History (${hist.size})") },
            text = {
                if (hist.isEmpty()) {
                    Text("This customer has not placed any bookings yet.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        hist.take(10).forEach { b ->
                            val amt = if (b.finalPrice > 0) b.finalPrice else b.estimatedPrice
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(b.bookingCode, fontWeight = FontWeight.Bold, color = DeepNavy)
                                        BookingStatusBadge(b.bookingStatus, language)
                                    }
                                    Text("${b.pickupCity} → ${b.dropCity} • ${b.shiftingDate}", style = MaterialTheme.typography.bodySmall)
                                    Text("${PricingEngine.formatInr(amt)} (${b.paymentMethod} - ${b.paymentStatus})", style = MaterialTheme.typography.labelSmall, color = SafetyOrange)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { historyCustomer = null }) { Text("Close") } }
        )
    }
}
