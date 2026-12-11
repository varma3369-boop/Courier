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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Replay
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.PricingConfigEntity
import com.example.data.local.ServiceCatalogEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PaymentStatusBadge
import com.example.ui.theme.AmberPending
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoTransit
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SlateBorder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminServicesPricingModule(
    services: List<ServiceCatalogEntity>,
    pricingConfig: PricingConfigEntity,
    language: AppLanguage,
    onSaveService: (ServiceCatalogEntity) -> Unit,
    onDeleteService: (ServiceCatalogEntity) -> Unit,
    onSavePricing: (PricingConfigEntity) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var editingService by remember { mutableStateOf<ServiceCatalogEntity?>(null) }
    var showAddService by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text(language.t("Services Catalog", "सेवा सूची")) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = PureWhite)
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text(language.t("Calculator Rates", "कैलकुलेटर दरें")) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = PureWhite)
                )
            }
            if (tab == 0) {
                Button(
                    onClick = { showAddService = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("add_service_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Service")
                }
            }
        }

        if (tab == 0) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(services, key = { it.id }) { svc ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(svc.name, style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                                    Text(svc.category, style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                                }
                                Switch(checked = svc.isActive, onCheckedChange = { onSaveService(svc.copy(isActive = it)) })
                            }
                            Text(svc.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Base: ${PricingEngine.formatInr(svc.basePrice)} • ${PricingEngine.formatInr(svc.distanceChargePerKm)}/km • Extra: ${PricingEngine.formatInr(svc.extraServiceCharge)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SafetyOrange,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row {
                                    IconButton(onClick = { editingService = svc }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Service", tint = DeepNavy)
                                    }
                                    IconButton(onClick = { onDeleteService(svc) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Service", tint = RoseDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            GlobalPricingMatrixEditor(pricingConfig, language, onSavePricing)
        }
    }

    if (showAddService || editingService != null) {
        val init = editingService
        var name by remember { mutableStateOf(init?.name ?: "") }
        var category by remember { mutableStateOf(init?.category ?: "Home Shifting") }
        var desc by remember { mutableStateOf(init?.description ?: "") }
        var baseP by remember { mutableStateOf((init?.basePrice ?: 2500.0).toInt().toString()) }
        var kmP by remember { mutableStateOf((init?.distanceChargePerKm ?: 28.0).toInt().toString()) }
        var extraP by remember { mutableStateOf((init?.extraServiceCharge ?: 500.0).toInt().toString()) }
        val cats = listOf("Home Shifting", "Office Shifting", "Local Shifting", "Domestic Shifting", "Loading & Unloading", "Packing & Unpacking", "Vehicle Transport")

        AlertDialog(
            onDismissRequest = { showAddService = false; editingService = null },
            title = { Text(if (init == null) "Add Shifting Service" else "Edit Service Pricing") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service Name *") }, singleLine = true)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        cats.forEach { c -> FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) }) }
                    }
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = baseP, onValueChange = { baseP = it.filter { c -> c.isDigit() } },
                            label = { Text("Base (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true, modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = kmP, onValueChange = { kmP = it.filter { c -> c.isDigit() } },
                            label = { Text("Per KM (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true, modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = extraP, onValueChange = { extraP = it.filter { c -> c.isDigit() } },
                            label = { Text("Extra (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true, modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveService(
                                ServiceCatalogEntity(
                                    id = init?.id ?: 0L,
                                    name = name.trim(),
                                    category = category,
                                    description = desc.trim(),
                                    basePrice = baseP.toDoubleOrNull() ?: 0.0,
                                    distanceChargePerKm = kmP.toDoubleOrNull() ?: 0.0,
                                    extraServiceCharge = extraP.toDoubleOrNull() ?: 0.0,
                                    isActive = init?.isActive ?: true
                                )
                            )
                            showAddService = false
                            editingService = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) { Text("Save Service") }
            },
            dismissButton = { TextButton(onClick = { showAddService = false; editingService = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun GlobalPricingMatrixEditor(
    config: PricingConfigEntity,
    language: AppLanguage,
    onSave: (PricingConfigEntity) -> Unit
) {
    var b1 by remember(config) { mutableStateOf(config.base1Bhk.toInt().toString()) }
    var b2 by remember(config) { mutableStateOf(config.base2Bhk.toInt().toString()) }
    var b3 by remember(config) { mutableStateOf(config.base3Bhk.toInt().toString()) }
    var b4 by remember(config) { mutableStateOf(config.base4Bhk.toInt().toString()) }
    var bOff by remember(config) { mutableStateOf(config.baseOffice.toInt().toString()) }
    var perKm by remember(config) { mutableStateOf(config.perKmRate.toInt().toString()) }
    var mini by remember(config) { mutableStateOf(config.miniTruckCharge.toInt().toString()) }
    var pickup by remember(config) { mutableStateOf(config.pickupTruckCharge.toInt().toString()) }
    var t14 by remember(config) { mutableStateOf(config.truck14FtCharge.toInt().toString()) }
    var c17 by remember(config) { mutableStateOf(config.container17FtCharge.toInt().toString()) }
    var pack by remember(config) { mutableStateOf(config.packingMaterialCharge.toInt().toString()) }
    var labour by remember(config) { mutableStateOf(config.labourPerWorker.toInt().toString()) }
    var load by remember(config) { mutableStateOf(config.loadingUnloadingCharge.toInt().toString()) }
    var bike by remember(config) { mutableStateOf(config.bikeTransportCharge.toInt().toString()) }
    var car by remember(config) { mutableStateOf(config.carTransportCharge.toInt().toString()) }
    var gst by remember(config) { mutableStateOf(config.gstPercent.toString()) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = language.t("Live Customer Quote Calculator Rates (Synced Immediately)", "लाइव ग्राहक कोटेशन दरें"),
            style = MaterialTheme.typography.titleSmall,
            color = DeepNavy
        )
        RatePair("1 BHK Base (₹)", b1, { b1 = it }, "2 BHK Base (₹)", b2, { b2 = it })
        RatePair("3 BHK Base (₹)", b3, { b3 = it }, "4 BHK Base (₹)", b4, { b4 = it })
        RatePair("Office Base (₹)", bOff, { bOff = it }, "Distance Rate / KM (₹)", perKm, { perKm = it })
        RatePair("Mini Truck (₹)", mini, { mini = it }, "Pickup 8ft (₹)", pickup, { pickup = it })
        RatePair("14ft Truck (₹)", t14, { t14 = it }, "17ft Container (₹)", c17, { c17 = it })
        RatePair("Packing Base (₹)", pack, { pack = it }, "Labour / Worker (₹)", labour, { labour = it })
        RatePair("Loading/Unloading (₹)", load, { load = it }, "GST (%)", gst, { gst = it })
        RatePair("Bike Transport (₹)", bike, { bike = it }, "Car Transport (₹)", car, { car = it })

        Button(
            onClick = {
                onSave(
                    config.copy(
                        base1Bhk = b1.toDoubleOrNull() ?: config.base1Bhk,
                        base2Bhk = b2.toDoubleOrNull() ?: config.base2Bhk,
                        base3Bhk = b3.toDoubleOrNull() ?: config.base3Bhk,
                        base4Bhk = b4.toDoubleOrNull() ?: config.base4Bhk,
                        baseOffice = bOff.toDoubleOrNull() ?: config.baseOffice,
                        perKmRate = perKm.toDoubleOrNull() ?: config.perKmRate,
                        miniTruckCharge = mini.toDoubleOrNull() ?: config.miniTruckCharge,
                        pickupTruckCharge = pickup.toDoubleOrNull() ?: config.pickupTruckCharge,
                        truck14FtCharge = t14.toDoubleOrNull() ?: config.truck14FtCharge,
                        container17FtCharge = c17.toDoubleOrNull() ?: config.container17FtCharge,
                        packingMaterialCharge = pack.toDoubleOrNull() ?: config.packingMaterialCharge,
                        labourPerWorker = labour.toDoubleOrNull() ?: config.labourPerWorker,
                        loadingUnloadingCharge = load.toDoubleOrNull() ?: config.loadingUnloadingCharge,
                        bikeTransportCharge = bike.toDoubleOrNull() ?: config.bikeTransportCharge,
                        carTransportCharge = car.toDoubleOrNull() ?: config.carTransportCharge,
                        gstPercent = gst.toDoubleOrNull() ?: config.gstPercent
                    )
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Calculator Rates")
        }
    }
}

@Composable
private fun RatePair(l1: String, v1: String, on1: (String) -> Unit, l2: String, v2: String, on2: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = v1, onValueChange = { on1(it.filter { c -> c.isDigit() || c == '.' }) },
            label = { Text(l1) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true, modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = v2, onValueChange = { on2(it.filter { c -> c.isDigit() || c == '.' }) },
            label = { Text(l2) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true, modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun AdminPaymentsModule(
    payments: List<PaymentRecordEntity>,
    expenses: List<ExpenseEntity>,
    bookings: List<BookingEntity>,
    language: AppLanguage,
    onProcessRefund: (PaymentRecordEntity, Double, String) -> Unit,
    onRecordPayment: (BookingEntity, Double, PaymentMethod, PaymentStatus, String) -> Unit,
    onAddExpense: (String, String, Double, String, String) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onExportCsv: () -> Unit,
    onExportExcel: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    var statusFilter by remember { mutableStateOf("ALL") }
    var refundTarget by remember { mutableStateOf<PaymentRecordEntity?>(null) }
    var showAddExpense by remember { mutableStateOf(false) }

    val paidList = payments.filter { it.status == PaymentStatus.PAID.name || it.status == PaymentStatus.PARTIAL.name }
    val totalRevenue = paidList.sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
    val onlineRevenue = paidList.filter { it.method != PaymentMethod.COD.name }.sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
    val cashRevenue = paidList.filter { it.method == PaymentMethod.COD.name }.sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
    val pendingDue = bookings
        .filter { it.paymentStatus == PaymentStatus.PENDING.name && it.bookingStatus != "CANCELLED" && it.bookingStatus != "REJECTED" }
        .sumOf { if (it.finalPrice > 0) it.finalPrice else it.estimatedPrice }
    val totalRefunded = payments.sumOf { it.refundAmount }
    val failedCount = payments.count { it.status == PaymentStatus.FAILED.name }
    val totalExpenses = expenses.sumOf { it.amount }

    val filteredPayments = remember(payments, statusFilter) {
        when (statusFilter) {
            "PAID" -> payments.filter { it.status == PaymentStatus.PAID.name || it.status == PaymentStatus.PARTIAL.name }
            "PENDING" -> payments.filter { it.status == PaymentStatus.PENDING.name }
            "FAILED" -> payments.filter { it.status == PaymentStatus.FAILED.name }
            "REFUNDED" -> payments.filter { it.refundAmount > 0.0 || it.status == PaymentStatus.REFUNDED.name }
            else -> payments
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Payment Summary Banner
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = DeepNavy)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Net Revenue", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.75f))
                        Text(PricingEngine.formatInr(totalRevenue), style = MaterialTheme.typography.headlineSmall, color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Pending Collections", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.75f))
                        Text(PricingEngine.formatInr(pendingDue), style = MaterialTheme.typography.titleMedium, color = SafetyOrange, fontWeight = FontWeight.Bold)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Online: ${PricingEngine.formatInr(onlineRevenue)}", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                    Text("Cash/COD: ${PricingEngine.formatInr(cashRevenue)}", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                    Text("Refunds: ${PricingEngine.formatInr(totalRefunded)}", style = MaterialTheme.typography.labelSmall, color = PureWhite)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Success: ${paidList.size}  |  Failed: $failedCount", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.85f))
                    Text("Expenses: ${PricingEngine.formatInr(totalExpenses)}", style = MaterialTheme.typography.labelSmall, color = PureWhite.copy(alpha = 0.85f))
                }
            }
        }

        // Sub-Tabs & Export Actions
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = subTab == 0, onClick = { subTab = 0 },
                label = { Text("Transactions (${payments.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = PureWhite)
            )
            FilterChip(
                selected = subTab == 1, onClick = { subTab = 1 },
                label = { Text("Expenses (${expenses.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepNavy, selectedLabelColor = PureWhite)
            )
            OutlinedButton(onClick = onExportCsv, shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("CSV")
            }
            OutlinedButton(onClick = onExportExcel, shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Excel")
            }
            if (subTab == 1) {
                Button(onClick = { showAddExpense = true }, colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Expense")
                }
            }
        }

        if (subTab == 0) {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL", "PAID", "PENDING", "FAILED", "REFUNDED").forEach { st ->
                    FilterChip(selected = statusFilter == st, onClick = { statusFilter = st }, label = { Text(st) })
                }
            }

            if (filteredPayments.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyStateCard(
                        title = "No Payment Transactions",
                        description = "Customer UPI, Razorpay, and COD payment records will appear here with refund controls."
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredPayments, key = { it.id }) { pay ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, SlateBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${pay.bookingCode} • ${pay.customerName}", style = MaterialTheme.typography.titleSmall, color = DeepNavy, fontWeight = FontWeight.Bold)
                                        Text("${pay.method}${if (pay.transactionRef.isNotBlank()) " • Ref: ${pay.transactionRef}" else ""}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(PricingEngine.formatInr(pay.amount), style = MaterialTheme.typography.titleMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                        PaymentStatusBadge(pay.status, language)
                                    }
                                }
                                if (pay.refundAmount > 0.0) {
                                    Text(
                                        text = "Refunded: ${PricingEngine.formatInr(pay.refundAmount)} (${pay.refundReason})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IndigoTransit
                                    )
                                }
                                if ((pay.status == PaymentStatus.PAID.name || pay.status == PaymentStatus.PARTIAL.name) && pay.refundAmount < pay.amount) {
                                    HorizontalDivider(color = SlateBorder)
                                    OutlinedButton(
                                        onClick = { refundTarget = pay },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp), tint = RoseDanger)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Issue Refund", color = RoseDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (expenses.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyStateCard(
                        title = "No Expenses Recorded",
                        description = "Track diesel, labour wages, tolls, and packing material costs for real profit reporting.",
                        action = {
                            Button(onClick = { showAddExpense = true }, colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange)) {
                                Text("Add Expense")
                            }
                        }
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(expenses, key = { it.id }) { exp ->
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${exp.category} • ${exp.expenseDate}", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                                    Text(exp.description, style = MaterialTheme.typography.bodySmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(PricingEngine.formatInr(exp.amount), style = MaterialTheme.typography.titleMedium, color = RoseDanger, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { onDeleteExpense(exp) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Expense", tint = RoseDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Refund Dialog
    refundTarget?.let { pay ->
        val maxRefundable = (pay.amount - pay.refundAmount).coerceAtLeast(0.0)
        var amtStr by remember { mutableStateOf(maxRefundable.toInt().toString()) }
        var reason by remember { mutableStateOf("Booking cancelled / customer request") }

        AlertDialog(
            onDismissRequest = { refundTarget = null },
            title = { Text("Process Refund • ${pay.bookingCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paid: ${PricingEngine.formatInr(pay.amount)} | Max Refundable: ${PricingEngine.formatInr(maxRefundable)}")
                    OutlinedTextField(
                        value = amtStr, onValueChange = { amtStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Refund Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Refund Reason") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amtStr.toDoubleOrNull() ?: 0.0
                        if (amt > 0.0) {
                            onProcessRefund(pay, amt, reason)
                            refundTarget = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseDanger)
                ) { Text("Confirm Refund") }
            },
            dismissButton = { TextButton(onClick = { refundTarget = null }) { Text("Cancel") } }
        )
    }

    if (showAddExpense) {
        val cats = listOf("Fuel / Diesel", "Labour Wages", "Packing Material", "Toll & Permit", "Vehicle Maintenance", "Office / Misc")
        var cat by remember { mutableStateOf(cats.first()) }
        var desc by remember { mutableStateOf("") }
        var amtStr by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        val today = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) }

        AlertDialog(
            onDismissRequest = { showAddExpense = false },
            title = { Text("Add Business Expense") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        cats.forEach { c -> FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) }) }
                    }
                    OutlinedTextField(value = amtStr, onValueChange = { amtStr = it.filter { c -> c.isDigit() } }, label = { Text("Amount (₹) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description *") }, singleLine = true)
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Booking Code (Optional)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val a = amtStr.toDoubleOrNull() ?: 0.0
                        if (a > 0 && desc.isNotBlank()) {
                            onAddExpense(cat, desc, a, code, today)
                            showAddExpense = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                ) { Text("Save Expense") }
            },
            dismissButton = { TextButton(onClick = { showAddExpense = false }) { Text("Cancel") } }
        )
    }
}
