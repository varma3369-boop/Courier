package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AdminPermission
import com.example.data.local.AdminTier
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.BusinessSettingsEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.ServiceAreaEntity
import com.example.data.local.UserAccountEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.SlateBorder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminReportsModule(
    bookings: List<BookingEntity>,
    payments: List<PaymentRecordEntity>,
    expenses: List<ExpenseEntity>,
    customers: List<UserAccountEntity>,
    drivers: List<UserAccountEntity>,
    language: AppLanguage,
    onExportPdf: (String, List<BookingEntity>, List<PaymentRecordEntity>, List<ExpenseEntity>) -> Unit,
    onExportExcel: (String, List<BookingEntity>, List<PaymentRecordEntity>, List<ExpenseEntity>) -> Unit
) {
    var period by remember { mutableStateOf("Monthly") }
    val cutoffMillis = remember(period) {
        val now = System.currentTimeMillis()
        when (period) {
            "Daily" -> now - 86_400_000L
            "Weekly" -> now - 7L * 86_400_000L
            "Monthly" -> now - 30L * 86_400_000L
            else -> 0L
        }
    }

    val pBookings = remember(bookings, cutoffMillis) { bookings.filter { it.createdAt >= cutoffMillis } }
    val pPayments = remember(payments, cutoffMillis) { payments.filter { it.recordedAt >= cutoffMillis } }
    val pExpenses = remember(expenses, cutoffMillis) { expenses.filter { it.createdAt >= cutoffMillis } }
    val pCustomers = remember(customers, cutoffMillis) { customers.filter { it.createdAt >= cutoffMillis } }

    val revenue = pPayments
        .filter { it.status == PaymentStatus.PAID.name || it.status == PaymentStatus.PARTIAL.name }
        .sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
    val expTotal = pExpenses.sumOf { it.amount }
    val completed = pBookings.count { it.bookingStatus == BookingStatus.DELIVERED.name }

    val popularServices = remember(pBookings) {
        pBookings.flatMap { it.servicesCsv.split(",").map(String::trim).filter(String::isNotBlank) }
            .groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Period Selector & Export Controls
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("Daily", "Weekly", "Monthly", "All-Time").forEach { p ->
                FilterChip(
                    selected = period == p,
                    onClick = { period = p },
                    label = { Text(p) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = PureWhite)
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { onExportPdf(period, pBookings, pPayments, pExpenses) },
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("export_analytics_pdf_btn")
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export PDF")
            }
            Button(
                onClick = { onExportExcel(period, pBookings, pPayments, pExpenses) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("export_analytics_excel_btn")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export Excel")
            }
        }

        // Booking, Revenue & Customer Growth Summary
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("$period Executive Summary", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                SummaryLine("Bookings Received", "${pBookings.size} ($completed completed)")
                SummaryLine("Collected Revenue", PricingEngine.formatInr(revenue))
                SummaryLine("Operating Expenses", PricingEngine.formatInr(expTotal))
                SummaryLine("Net Business Profit", PricingEngine.formatInr(revenue - expTotal), highlight = true)
                SummaryLine("New Customers Growth", "+${pCustomers.size} new (Total: ${customers.size})")
            }
        }

        // Most Popular Services Breakdown
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Most Popular Services", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                if (popularServices.isEmpty()) {
                    Text("No service bookings recorded in this period.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    val maxCount = popularServices.first().value.coerceAtLeast(1)
                    popularServices.take(6).forEach { (svc, cnt) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(svc, style = MaterialTheme.typography.bodyMedium, color = DeepNavy)
                                Text("$cnt orders", style = MaterialTheme.typography.labelMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { cnt.toFloat() / maxCount.toFloat() },
                                color = SafetyOrange,
                                trackColor = SkyBlueTint,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
            }
        }

        // Driver Performance Report
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Driver Performance Report", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                if (drivers.isEmpty()) {
                    Text("No drivers registered yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    drivers.forEachIndexed { idx, drv ->
                        if (idx > 0) HorizontalDivider(color = SlateBorder)
                        val assigned = pBookings.filter { it.assignedDriverId == drv.id }
                        val done = assigned.count { it.bookingStatus == BookingStatus.DELIVERED.name }
                        val orderVal = assigned.filter { it.bookingStatus == BookingStatus.DELIVERED.name }
                            .sumOf { if (it.finalPrice > 0) it.finalPrice else it.estimatedPrice }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(drv.fullName, style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                                Text("${drv.vehicleNumber} • ${drv.city}", style = MaterialTheme.typography.bodySmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("$done / ${assigned.size} completed", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                Text(PricingEngine.formatInr(orderVal), style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (highlight) SafetyOrange else DeepNavy,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSettingsSecurityModule(
    currentAdmin: UserAccountEntity,
    allAdmins: List<UserAccountEntity>,
    activityLogs: List<ActivityLogEntity>,
    settings: BusinessSettingsEntity,
    serviceAreas: List<ServiceAreaEntity>,
    language: AppLanguage,
    onUpdateProfile: (String, String, String) -> Unit,
    onChangePin: (String, String, (Boolean, String) -> Unit) -> Unit,
    onCreateStaffAdmin: (String, String, String, String, AdminTier, String, (Boolean, String) -> Unit) -> Unit,
    onUpdateAdminAccess: (UserAccountEntity, Boolean, String) -> Unit,
    onDeleteAdmin: (UserAccountEntity) -> Unit,
    onSaveBusinessSettings: (BusinessSettingsEntity) -> Unit,
    onAddArea: (String, String, String) -> Unit,
    onToggleArea: (ServiceAreaEntity) -> Unit,
    onDeleteArea: (ServiceAreaEntity) -> Unit,
    onLogout: () -> Unit
) {
    val isSuperAdmin = currentAdmin.adminTier == AdminTier.SUPER_ADMIN.name
    var tab by remember { mutableIntStateOf(0) }
    var showAddAdminDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = buildList {
                add(0 to "Profile & Password")
                if (isSuperAdmin) add(1 to "Admin Roles (${allAdmins.size})")
                add(2 to "Activity Logs")
                if (isSuperAdmin) add(3 to "Business & Cities")
            }
            tabs.forEach { (id, label) ->
                FilterChip(
                    selected = tab == id,
                    onClick = { tab = id },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = PureWhite)
                )
            }
        }

        when (tab) {
            0 -> {
                var fullName by remember(currentAdmin) { mutableStateOf(currentAdmin.fullName) }
                var email by remember(currentAdmin) { mutableStateOf(currentAdmin.email) }
                var city by remember(currentAdmin) { mutableStateOf(currentAdmin.city) }
                var currentPin by remember { mutableStateOf("") }
                var newPin by remember { mutableStateOf("") }
                var pinMsg by remember { mutableStateOf<String?>(null) }

                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Admin Profile (${currentAdmin.adminTier})", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City / Branch") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = { onUpdateProfile(fullName, email, city) },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Profile")
                            }
                        }
                    }

                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Change Security Password / PIN", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = currentPin, onValueChange = { currentPin = it.filter { c -> c.isDigit() }.take(6) },
                                label = { Text("Current PIN") }, visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true, modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newPin, onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(6) },
                                label = { Text("New PIN (4-6 digits)") }, visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true, modifier = Modifier.fillMaxWidth()
                            )
                            pinMsg?.let { Text(it, color = RoyalBlue, style = MaterialTheme.typography.bodySmall) }
                            Button(
                                onClick = {
                                    onChangePin(currentPin, newPin) { ok, msg ->
                                        pinMsg = msg
                                        if (ok) { currentPin = ""; newPin = "" }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.LockReset, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Update Security PIN")
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = RoseDanger)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out of Admin Panel", color = RoseDanger)
                    }
                }
            }
            1 -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Super Admin & Staff Admins", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { showAddAdminDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("add_staff_admin_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Staff Admin")
                        }
                    }

                    allAdmins.forEach { adm ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(adm.fullName, style = MaterialTheme.typography.titleSmall, color = DeepNavy, fontWeight = FontWeight.Bold)
                                        Text("+91 ${adm.phone} • ${adm.adminTier}", style = MaterialTheme.typography.bodySmall)
                                        Text("Access: ${adm.adminPermissionsCsv}", style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                                    }
                                    if (adm.id != currentAdmin.id) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Switch(checked = adm.isActive, onCheckedChange = { onUpdateAdminAccess(adm, it, adm.adminPermissionsCsv) })
                                            IconButton(onClick = { onDeleteAdmin(adm) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove Admin", tint = RoseDanger)
                                            }
                                        }
                                    } else {
                                        Surface(shape = RoundedCornerShape(10.dp), color = EmeraldContainer) {
                                            Text("You", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Security & Operations Audit Trail (${activityLogs.size})", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                    if (activityLogs.isEmpty()) {
                        Text("No activity logs recorded yet.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        activityLogs.forEach { log ->
                            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder)) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(log.actionType, style = MaterialTheme.typography.labelMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
                                        Text(fmt.format(Date(log.createdAt)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(log.details, style = MaterialTheme.typography.bodySmall, color = DeepNavy)
                                    Text("By: ${log.actorName} (${log.actorRole})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                var bizName by remember(settings) { mutableStateOf(settings.businessName) }
                var tagline by remember(settings) { mutableStateOf(settings.tagline) }
                var supportPhone by remember(settings) { mutableStateOf(settings.supportPhone) }
                var whatsapp by remember(settings) { mutableStateOf(settings.whatsappNumber) }
                var upi by remember(settings) { mutableStateOf(settings.upiId) }
                var razorpay by remember(settings) { mutableStateOf(settings.razorpayPaymentLink) }
                var gstin by remember(settings) { mutableStateOf(settings.gstin) }
                var address by remember(settings) { mutableStateOf(settings.officeAddress) }
                var hq by remember(settings) { mutableStateOf(settings.headquartersCity) }

                var newCity by remember { mutableStateOf("") }
                var newState by remember { mutableStateOf("") }
                var newPin by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Business & Payment Configuration", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = bizName, onValueChange = { bizName = it }, label = { Text("Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Tagline") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = supportPhone, onValueChange = { supportPhone = it }, label = { Text("Support Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, label = { Text("WhatsApp (91...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = upi, onValueChange = { upi = it }, label = { Text("Business UPI ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = razorpay, onValueChange = { razorpay = it }, label = { Text("Razorpay Payment Link") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = gstin, onValueChange = { gstin = it }, label = { Text("GSTIN") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Office Address") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = hq, onValueChange = { hq = it }, label = { Text("Headquarters City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    onSaveBusinessSettings(
                                        settings.copy(
                                            businessName = bizName.trim(),
                                            tagline = tagline.trim(),
                                            supportPhone = supportPhone.trim(),
                                            whatsappNumber = whatsapp.trim(),
                                            upiId = upi.trim(),
                                            razorpayPaymentLink = razorpay.trim(),
                                            gstin = gstin.trim(),
                                            officeAddress = address.trim(),
                                            headquartersCity = hq.trim()
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Save Business Settings") }
                        }
                    }

                    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = PureWhite), border = BorderStroke(1.dp, SlateBorder)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Operating Service Cities (${serviceAreas.size})", style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = newCity, onValueChange = { newCity = it }, label = { Text("City *") }, singleLine = true, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = newState, onValueChange = { newState = it }, label = { Text("State *") }, singleLine = true, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(value = newPin, onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(6) }, label = { Text("PIN Prefix") }, singleLine = true, modifier = Modifier.weight(1f))
                                Button(
                                    onClick = {
                                        if (newCity.isNotBlank() && newState.isNotBlank()) {
                                            onAddArea(newCity, newState, newPin)
                                            newCity = ""; newState = ""; newPin = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange)
                                ) { Text("Add City") }
                            }
                            serviceAreas.forEach { area ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("${area.cityName}, ${area.stateName}", style = MaterialTheme.typography.bodyMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(checked = area.isActive, onCheckedChange = { onToggleArea(area) })
                                        IconButton(onClick = { onDeleteArea(area) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete City", tint = RoseDanger)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddAdminDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("") }
        var tier by remember { mutableStateOf(AdminTier.STAFF_ADMIN) }
        var selectedPerms by remember { mutableStateOf(setOf(AdminPermission.BOOKINGS, AdminPermission.CUSTOMERS, AdminPermission.DRIVERS)) }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showAddAdminDialog = false },
            title = { Text("Create Staff / Super Admin") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true)
                    OutlinedTextField(
                        value = phone, onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("10-Digit Mobile *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true
                    )
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(
                        value = pin, onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("Security PIN (4-6 digits) *") }, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AdminTier.entries.forEach { t ->
                            FilterChip(selected = tier == t, onClick = { tier = t }, label = { Text(t.label) })
                        }
                    }
                    if (tier == AdminTier.STAFF_ADMIN) {
                        Text("Module Permissions", style = MaterialTheme.typography.labelMedium, color = DeepNavy)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            AdminPermission.entries.forEach { p ->
                                val active = p in selectedPerms
                                FilterChip(
                                    selected = active,
                                    onClick = { selectedPerms = if (active) selectedPerms - p else selectedPerms + p },
                                    label = { Text(p.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                    err?.let { Text(it, color = RoseDanger, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val csv = if (tier == AdminTier.SUPER_ADMIN) "ALL" else selectedPerms.joinToString(",") { it.key }
                        onCreateStaffAdmin(name, phone, email, pin, tier, csv) { ok, msg ->
                            if (ok) showAddAdminDialog = false else err = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) { Text("Create Admin") }
            },
            dismissButton = { TextButton(onClick = { showAddAdminDialog = false }) { Text("Cancel") } }
        )
    }
}
