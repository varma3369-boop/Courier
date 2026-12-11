package com.example.ui.admin

import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.UserAccountEntity
import com.example.data.local.VehicleEntity
import com.example.data.local.VehicleType
import com.example.data.prefs.AppLanguage
import com.example.domain.IntentHelpers
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.SlateBorder
import java.io.File

@Composable
fun AdminDriversModule(
    drivers: List<UserAccountEntity>,
    vehicles: List<VehicleEntity>,
    bookings: List<BookingEntity>,
    language: AppLanguage,
    onAddDriver: (String, String, String, String, String, String, String, (Boolean, String) -> Unit) -> Unit,
    onUpdateDriver: (UserAccountEntity) -> Unit,
    onToggleActive: (UserAccountEntity) -> Unit,
    onToggleAvailable: (UserAccountEntity) -> Unit,
    onDeleteDriver: (UserAccountEntity) -> Unit,
    onPickPhotoSave: (Uri, String, (String?) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingDriver by remember { mutableStateOf<UserAccountEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${language.t("Drivers & Moving Staff", "ड्राइवर व शिफ्टिंग स्टाफ")} (${drivers.size})",
                style = MaterialTheme.typography.titleMedium,
                color = DeepNavy,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("admin_add_driver_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(language.t("Add Driver", "ड्राइवर जोड़ें"))
            }
        }

        if (drivers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    title = language.t("No Drivers or Staff Registered", "कोई ड्राइवर पंजीकृत नहीं"),
                    description = language.t(
                        "Add drivers with profile photo, assigned vehicle, and moving staff members. They can log into the Driver App via mobile OTP.",
                        "ड्राइवर, वाहन और टीम स्टाफ जोड़ें ताकि उन्हें कार्य सौंपा जा सके।"
                    ),
                    action = {
                        Button(onClick = { showAddDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)) {
                            Text(language.t("Add First Driver", "पहला ड्राइवर जोड़ें"))
                        }
                    }
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(drivers, key = { it.id }) { driver ->
                    val driverJobs = bookings.filter { it.assignedDriverId == driver.id }
                    val activeJob = driverJobs.firstOrNull {
                        it.bookingStatus !in listOf(BookingStatus.DELIVERED.name, BookingStatus.CANCELLED.name, BookingStatus.REJECTED.name)
                    }
                    val completedCount = driverJobs.count { it.bookingStatus == BookingStatus.DELIVERED.name }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = SkyBlueTint,
                                        modifier = Modifier.size(52.dp)
                                    ) {
                                        if (driver.photoPath.isNotBlank() && File(driver.photoPath).exists()) {
                                            AsyncImage(
                                                model = File(driver.photoPath),
                                                contentDescription = driver.fullName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                                            )
                                        } else {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.Person, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(28.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(driver.fullName, style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                                        Text("+91 ${driver.phone} • ${driver.city}", style = MaterialTheme.typography.bodySmall)
                                        Text("${driver.vehicleNumber} (${driver.vehicleType})", style = MaterialTheme.typography.labelSmall, color = SafetyOrange)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (driver.driverAvailable) EmeraldContainer else AmberContainer
                                ) {
                                    Text(
                                        text = if (driver.driverAvailable) "Available" else "Busy",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (driver.driverAvailable) EmeraldSuccess else AmberPending,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (driver.teamMembers.isNotBlank()) {
                                Text(
                                    text = "${language.t("Moving Staff / Helpers", "शिफ्टिंग टीम")}: ${driver.teamMembers}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Jobs: ${driverJobs.size} total • $completedCount completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalBlue
                                )
                                if (activeJob != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(activeJob.bookingCode, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        BookingStatusBadge(activeJob.bookingStatus, language)
                                    }
                                }
                            }

                            HorizontalDivider(color = SlateBorder)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Available", style = MaterialTheme.typography.labelSmall)
                                    Switch(checked = driver.driverAvailable, onCheckedChange = { onToggleAvailable(driver) })
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Active", style = MaterialTheme.typography.labelSmall)
                                    Switch(checked = driver.isActive, onCheckedChange = { onToggleActive(driver) })
                                }
                                Row {
                                    IconButton(onClick = { editingDriver = driver }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Driver", tint = DeepNavy)
                                    }
                                    IconButton(onClick = { IntentHelpers.dialPhone(context, driver.phone) }) {
                                        Icon(Icons.Default.Call, contentDescription = "Call Driver", tint = RoyalBlue)
                                    }
                                    IconButton(onClick = { onDeleteDriver(driver) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Driver", tint = RoseDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        DriverEditorDialog(
            initial = null,
            vehicles = vehicles,
            onPickPhotoSave = onPickPhotoSave,
            onDismiss = { showAddDialog = false },
            onSaveNew = { name, phone, city, vehNo, vehType, team, photo, cb ->
                onAddDriver(name, phone, city, vehNo, vehType, team, photo) { ok, msg ->
                    if (ok) showAddDialog = false else cb(msg)
                }
            },
            onSaveEdit = {}
        )
    }

    editingDriver?.let { drv ->
        DriverEditorDialog(
            initial = drv,
            vehicles = vehicles,
            onPickPhotoSave = onPickPhotoSave,
            onDismiss = { editingDriver = null },
            onSaveNew = { _, _, _, _, _, _, _, _ -> },
            onSaveEdit = { updated ->
                onUpdateDriver(updated)
                editingDriver = null
            }
        )
    }
}

@Composable
private fun DriverEditorDialog(
    initial: UserAccountEntity?,
    vehicles: List<VehicleEntity>,
    onPickPhotoSave: (Uri, String, (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSaveNew: (String, String, String, String, String, String, String, (String) -> Unit) -> Unit,
    onSaveEdit: (UserAccountEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.fullName ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var city by remember { mutableStateOf(initial?.city ?: "Delhi NCR") }
    var vehicleNo by remember { mutableStateOf(initial?.vehicleNumber ?: vehicles.firstOrNull()?.registrationNumber ?: "") }
    var vehicleType by remember {
        mutableStateOf(runCatching { VehicleType.valueOf(initial?.vehicleType ?: VehicleType.PICKUP_8FT.name) }.getOrDefault(VehicleType.PICKUP_8FT))
    }
    var teamMembers by remember { mutableStateOf(initial?.teamMembers ?: "") }
    var photoPath by remember { mutableStateOf(initial?.photoPath ?: "") }
    var errMsg by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onPickPhotoSave(uri, "driver_${phone.ifBlank { "profile" }}") { path ->
                if (path != null) photoPath = path
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Driver & Moving Team" else "Edit Driver Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = SkyBlueTint, modifier = Modifier.size(48.dp)) {
                        if (photoPath.isNotBlank() && File(photoPath).exists()) {
                            AsyncImage(model = File(photoPath), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                        } else {
                            Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, contentDescription = null, tint = RoyalBlue) }
                        }
                    }
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Profile Photo")
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Driver Full Name *") }, singleLine = true)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("10-Digit Mobile *") },
                    enabled = initial == null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true)
                OutlinedTextField(value = vehicleNo, onValueChange = { vehicleNo = it.uppercase() }, label = { Text("Vehicle Registration No. *") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleType.entries.forEach { v ->
                        FilterChip(selected = vehicleType == v, onClick = { vehicleType = v }, label = { Text(v.labelEn) })
                    }
                }
                OutlinedTextField(value = teamMembers, onValueChange = { teamMembers = it }, label = { Text("Moving Staff / Team Members") }, singleLine = true)
                errMsg?.let { Text(it, color = RoseDanger, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (initial == null) {
                        onSaveNew(name, phone, city, vehicleNo, vehicleType.name, teamMembers, photoPath) { errMsg = it }
                    } else {
                        onSaveEdit(
                            initial.copy(
                                fullName = name.trim(),
                                city = city.trim(),
                                vehicleNumber = vehicleNo.trim().uppercase(),
                                vehicleType = vehicleType.name,
                                teamMembers = teamMembers.trim(),
                                photoPath = photoPath
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminVehiclesModule(
    vehicles: List<VehicleEntity>,
    drivers: List<UserAccountEntity>,
    language: AppLanguage,
    onSaveVehicle: (VehicleEntity) -> Unit,
    onDeleteVehicle: (VehicleEntity) -> Unit,
    onPickPhotoSave: (Uri, String, (String?) -> Unit) -> Unit
) {
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${language.t("Fleet Vehicle Management", "वाहन प्रबंधन")} (${vehicles.size})",
                style = MaterialTheme.typography.titleMedium,
                color = DeepNavy,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { showCreate = true },
                colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("admin_add_vehicle_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(language.t("Add Vehicle", "वाहन जोड़ें"))
            }
        }

        if (vehicles.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    title = language.t("No Fleet Vehicles Added", "कोई वाहन नहीं जोड़ा गया"),
                    description = language.t(
                        "Add your trucks, containers, and tempo pickups with capacity, registration details, photo, availability, and pricing.",
                        "अपने ट्रक और पिकअप वाहन, क्षमता, रजिस्ट्रेशन और मूल्य के साथ यहाँ जोड़ें।"
                    ),
                    action = {
                        Button(onClick = { showCreate = true }, colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)) {
                            Text("Add First Vehicle")
                        }
                    }
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(vehicles, key = { it.id }) { vehicle ->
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
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(shape = RoundedCornerShape(12.dp), color = SkyBlueTint, modifier = Modifier.size(56.dp)) {
                                        if (vehicle.imagePath.isNotBlank() && File(vehicle.imagePath).exists()) {
                                            AsyncImage(
                                                model = File(vehicle.imagePath),
                                                contentDescription = vehicle.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp))
                                            )
                                        } else {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(28.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(vehicle.name, style = MaterialTheme.typography.titleMedium, color = DeepNavy, fontWeight = FontWeight.Bold)
                                        Text("${vehicle.registrationNumber} • ${vehicle.capacityLabel}", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Base: ${PricingEngine.formatInr(vehicle.basePrice)} • ${PricingEngine.formatInr(vehicle.perKmRate)}/km",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SafetyOrange,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (vehicle.isAvailable) EmeraldContainer else AmberContainer
                                ) {
                                    Text(
                                        text = if (vehicle.isAvailable) "Available" else "In Use",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (vehicle.isAvailable) EmeraldSuccess else AmberPending,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (vehicle.assignedDriverName.isNotBlank()) {
                                Text("Assigned Driver: ${vehicle.assignedDriverName}", style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
                            }
                            HorizontalDivider(color = SlateBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Available", style = MaterialTheme.typography.labelSmall)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Switch(checked = vehicle.isAvailable, onCheckedChange = { onSaveVehicle(vehicle.copy(isAvailable = it)) })
                                }
                                Row {
                                    IconButton(onClick = { editingVehicle = vehicle }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Vehicle", tint = DeepNavy)
                                    }
                                    IconButton(onClick = { onDeleteVehicle(vehicle) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Vehicle", tint = RoseDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate || editingVehicle != null) {
        VehicleEditorDialog(
            initial = editingVehicle,
            drivers = drivers,
            onPickPhotoSave = onPickPhotoSave,
            onDismiss = { showCreate = false; editingVehicle = null },
            onSave = { v ->
                onSaveVehicle(v)
                showCreate = false
                editingVehicle = null
            }
        )
    }
}

@Composable
private fun VehicleEditorDialog(
    initial: VehicleEntity?,
    drivers: List<UserAccountEntity>,
    onPickPhotoSave: (Uri, String, (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (VehicleEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var regNo by remember { mutableStateOf(initial?.registrationNumber ?: "") }
    var capacity by remember { mutableStateOf(initial?.capacityLabel ?: "1.5 Ton / 2 BHK") }
    var type by remember { mutableStateOf(runCatching { VehicleType.valueOf(initial?.vehicleType ?: VehicleType.PICKUP_8FT.name) }.getOrDefault(VehicleType.PICKUP_8FT)) }
    var basePrice by remember { mutableStateOf((initial?.basePrice ?: 1400.0).toInt().toString()) }
    var perKm by remember { mutableStateOf((initial?.perKmRate ?: 28.0).toInt().toString()) }
    var driverName by remember { mutableStateOf(initial?.assignedDriverName ?: drivers.firstOrNull()?.fullName ?: "") }
    var imagePath by remember { mutableStateOf(initial?.imagePath ?: "") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onPickPhotoSave(uri, "vehicle_${regNo.ifBlank { "img" }}") { p -> if (p != null) imagePath = p }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add New Vehicle" else "Edit Vehicle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (imagePath.isBlank()) "Upload Vehicle Image" else "Change Vehicle Image")
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Vehicle Name (e.g. Tata 407) *") }, singleLine = true)
                OutlinedTextField(value = regNo, onValueChange = { regNo = it.uppercase() }, label = { Text("Registration No. (e.g. MH12AB9999) *") }, singleLine = true)
                OutlinedTextField(value = capacity, onValueChange = { capacity = it }, label = { Text("Capacity (e.g. 2 Ton / 2 BHK)") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleType.entries.forEach { vt ->
                        FilterChip(selected = type == vt, onClick = { type = vt }, label = { Text(vt.labelEn) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = basePrice, onValueChange = { basePrice = it.filter { c -> c.isDigit() } },
                        label = { Text("Base Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = perKm, onValueChange = { perKm = it.filter { c -> c.isDigit() } },
                        label = { Text("Per KM (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true, modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = driverName, onValueChange = { driverName = it }, label = { Text("Assigned Driver (Optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && regNo.isNotBlank()) {
                        onSave(
                            VehicleEntity(
                                id = initial?.id ?: 0L,
                                name = name.trim(),
                                vehicleType = type.name,
                                capacityLabel = capacity.trim(),
                                registrationNumber = regNo.trim().uppercase(),
                                basePrice = basePrice.toDoubleOrNull() ?: 1400.0,
                                perKmRate = perKm.toDoubleOrNull() ?: 28.0,
                                imagePath = imagePath,
                                isAvailable = initial?.isAvailable ?: true,
                                assignedDriverName = driverName.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
            ) { Text("Save Vehicle") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
