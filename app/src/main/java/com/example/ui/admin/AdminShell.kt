package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.AdminPermission
import com.example.data.local.AdminTier
import com.example.data.local.BookingStatus
import com.example.data.local.UserAccountEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.t
import com.example.ui.MoversViewModel
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.CoolCanvas
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.VibrantBlue
import kotlinx.coroutines.launch

enum class AdminSection(
    val titleEn: String,
    val titleHi: String,
    val icon: ImageVector,
    val requiredPermission: AdminPermission?
) {
    OVERVIEW("Dashboard", "डैशबोर्ड", Icons.Default.Dashboard, null),
    CONTROL_PANEL("Control Panel", "कंट्रोल पैनल", Icons.Default.Tune, AdminPermission.APP_MANAGEMENT),
    BOOKINGS("Bookings", "बुकिंग प्रबंधन", Icons.Default.Assignment, AdminPermission.BOOKINGS),
    CUSTOMERS("Customers", "ग्राहक प्रबंधन", Icons.Default.Groups, AdminPermission.CUSTOMERS),
    DRIVERS("Drivers & Staff", "ड्राइवर व स्टाफ", Icons.Default.Badge, AdminPermission.DRIVERS),
    VEHICLES("Vehicles Fleet", "वाहन प्रबंधन", Icons.Default.DirectionsCar, AdminPermission.VEHICLES),
    SERVICES_PRICING("Services & Pricing", "सेवाएं व मूल्य", Icons.Default.PriceChange, AdminPermission.PRICING),
    PAYMENTS("Payments & Finance", "भुगतान व वित्त", Icons.Default.AccountBalanceWallet, AdminPermission.PAYMENTS),
    OFFERS("Offers & Coupons", "ऑफर्स व कूपन", Icons.Default.LocalOffer, AdminPermission.OFFERS),
    REVIEWS("Reviews & Ratings", "समीक्षाएं", Icons.Default.RateReview, AdminPermission.REVIEWS),
    NOTIFICATIONS("Notifications", "सूचनाएं", Icons.Default.NotificationsActive, AdminPermission.NOTIFICATIONS),
    REPORTS("Reports & Analytics", "रिपोर्ट व विश्लेषण", Icons.Default.Analytics, AdminPermission.REPORTS),
    SETTINGS_SECURITY("Admin & Security", "सेटिंग्स व सुरक्षा", Icons.Default.Security, null)
}

fun UserAccountEntity.hasAdminPermission(section: AdminSection): Boolean {
    if (adminTier == AdminTier.SUPER_ADMIN.name || adminPermissionsCsv == "ALL") return true
    val perm = section.requiredPermission ?: return true
    val granted = adminPermissionsCsv.split(",").map { it.trim() }.toSet()
    return perm.key in granted
}

@Composable
fun AdminShell(
    viewModel: MoversViewModel,
    admin: UserAccountEntity,
    language: AppLanguage,
    onOpenCustomerApp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableStateOf(AdminSection.OVERVIEW) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val bookings by viewModel.allBookings.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val drivers by viewModel.drivers.collectAsStateWithLifecycle()
    val admins by viewModel.admins.collectAsStateWithLifecycle()
    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
    val servicesCatalog by viewModel.servicesCatalog.collectAsStateWithLifecycle()
    val pricing by viewModel.pricingConfig.collectAsStateWithLifecycle()
    val payments by viewModel.allPayments.collectAsStateWithLifecycle()
    val expenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val offers by viewModel.allOffers.collectAsStateWithLifecycle()
    val reviews by viewModel.allReviews.collectAsStateWithLifecycle()
    val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()
    val activityLogs by viewModel.activityLogs.collectAsStateWithLifecycle()
    val serviceAreas by viewModel.allServiceAreas.collectAsStateWithLifecycle()
    val settings by viewModel.businessSettings.collectAsStateWithLifecycle()
    val appControlConfig by viewModel.appControlConfig.collectAsStateWithLifecycle()

    val pendingCount = bookings.count { it.bookingStatus == BookingStatus.PENDING.name }
    val accessibleSections = remember(admin.adminTier, admin.adminPermissionsCsv) {
        AdminSection.entries.filter { admin.hasAdminPermission(it) }
    }

    BackHandler(enabled = activeSection != AdminSection.OVERVIEW) {
        activeSection = AdminSection.OVERVIEW
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 840.dp

        val sidebarContent: @Composable () -> Unit = {
            AdminSidebarContent(
                businessName = settings.businessName,
                admin = admin,
                sections = accessibleSections,
                activeSection = activeSection,
                pendingBookingsCount = pendingCount,
                language = language,
                onSelectSection = { section ->
                    activeSection = section
                    if (!isWideScreen) {
                        scope.launch { drawerState.close() }
                    }
                },
                onLogout = { viewModel.logoutAdmin() }
            )
        }

        val workspaceContent: @Composable () -> Unit = {
            Scaffold(
                containerColor = CoolCanvas,
                topBar = {
                    AdminSaaSTopBar(
                        section = activeSection,
                        businessName = settings.businessName,
                        admin = admin,
                        pendingCount = pendingCount,
                        language = language,
                        showMenuButton = !isWideScreen,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onPendingClick = {
                            if (admin.hasAdminPermission(AdminSection.BOOKINGS)) {
                                activeSection = AdminSection.BOOKINGS
                            }
                        },
                        onControlPanelClick = {
                            if (admin.hasAdminPermission(AdminSection.CONTROL_PANEL)) {
                                activeSection = AdminSection.CONTROL_PANEL
                            }
                        },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onLogout = { viewModel.logoutAdmin() }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeSection) {
                        AdminSection.OVERVIEW -> AdminOverviewModule(
                            bookings = bookings,
                            payments = payments,
                            expenses = expenses,
                            customers = customers,
                            drivers = drivers,
                            language = language,
                            isWideScreen = isWideScreen,
                            onJumpToBookings = {
                                if (admin.hasAdminPermission(AdminSection.BOOKINGS)) {
                                    activeSection = AdminSection.BOOKINGS
                                }
                            },
                            onJumpToReports = {
                                if (admin.hasAdminPermission(AdminSection.REPORTS)) {
                                    activeSection = AdminSection.REPORTS
                                }
                            }
                        )
                        AdminSection.BOOKINGS -> AdminBookingsModule(
                            bookings = bookings,
                            drivers = drivers,
                            vehicles = vehicles,
                            language = language,
                            onConfirmOrReject = { b, p, ok -> viewModel.confirmOrRejectBooking(b, p, ok) },
                            onUpdateStatus = { b, s -> viewModel.updateBookingStatusByAdmin(b, s) },
                            onAssignDriver = { b, drv, vehNo, notes -> viewModel.assignDriver(b, drv, vehNo, notes) },
                            onRecordPayment = { b, amt, m, s, ref -> viewModel.recordPayment(b, amt, m, s, ref) },
                            onShareInvoice = { viewModel.exportAndShareInvoice(context, it) }
                        )
                        AdminSection.CUSTOMERS -> AdminCustomersModule(
                            customers = customers,
                            bookings = bookings,
                            payments = payments,
                            language = language,
                            onToggleBlock = { cust, blocked -> viewModel.setCustomerBlocked(cust, blocked) }
                        )
                        AdminSection.DRIVERS -> AdminDriversModule(
                            drivers = drivers,
                            vehicles = vehicles,
                            bookings = bookings,
                            language = language,
                            onAddDriver = { name, phone, city, vehNo, vehType, team, photo, cb ->
                                viewModel.addDriver(name, phone, city, vehNo, vehType, team, photo, cb)
                            },
                            onUpdateDriver = { viewModel.updateDriver(it) },
                            onToggleActive = { viewModel.toggleDriverActive(it) },
                            onToggleAvailable = { viewModel.toggleDriverAvailability(it) },
                            onDeleteDriver = { viewModel.deleteDriver(it) },
                            onPickPhotoSave = { uri, tag, cb -> viewModel.savePickedPhoto(context, uri, tag, cb) }
                        )
                        AdminSection.VEHICLES -> AdminVehiclesModule(
                            vehicles = vehicles,
                            drivers = drivers,
                            language = language,
                            onSaveVehicle = { viewModel.saveVehicle(it) },
                            onDeleteVehicle = { viewModel.deleteVehicle(it) },
                            onPickPhotoSave = { uri, tag, cb -> viewModel.savePickedPhoto(context, uri, tag, cb) }
                        )
                        AdminSection.SERVICES_PRICING -> AdminServicesPricingModule(
                            services = servicesCatalog,
                            pricingConfig = pricing,
                            language = language,
                            onSaveService = { viewModel.saveServiceCatalog(it) },
                            onDeleteService = { viewModel.deleteServiceCatalog(it) },
                            onSavePricing = { viewModel.savePricingConfig(it) }
                        )
                        AdminSection.PAYMENTS -> AdminPaymentsModule(
                            payments = payments,
                            expenses = expenses,
                            bookings = bookings,
                            language = language,
                            onProcessRefund = { pay, amt, reason -> viewModel.processRefund(pay, amt, reason) },
                            onRecordPayment = { b, amt, m, s, ref -> viewModel.recordPayment(b, amt, m, s, ref) },
                            onAddExpense = { cat, desc, amt, code, date -> viewModel.addExpense(cat, desc, amt, code, date) },
                            onDeleteExpense = { viewModel.deleteExpense(it) },
                            onExportCsv = { viewModel.exportAndShareBookingReport(context) },
                            onExportExcel = {
                                viewModel.exportAnalyticsExcel(context, "Payments", bookings, payments, expenses)
                            }
                        )
                        AdminSection.OFFERS -> AdminOffersModule(
                            offers = offers,
                            language = language,
                            onSaveOffer = { id, code, title, type, pct, fixed, maxD, minO, exp ->
                                viewModel.saveOffer(id, code, title, type, pct, fixed, maxD, minO, exp)
                            },
                            onToggleOffer = { viewModel.toggleOffer(it) },
                            onDeleteOffer = { viewModel.deleteOffer(it) }
                        )
                        AdminSection.REVIEWS -> AdminReviewsModule(
                            reviews = reviews,
                            language = language,
                            onReplyReview = { rev, reply -> viewModel.replyToReview(rev, reply) },
                            onToggleHide = { viewModel.toggleHideReview(it) },
                            onDeleteReview = { viewModel.deleteReview(it) }
                        )
                        AdminSection.NOTIFICATIONS -> AdminNotificationsModule(
                            notifications = notifications,
                            customers = customers,
                            bookings = bookings,
                            language = language,
                            onSendNotification = { uid, name, code, cat, title, msg ->
                                viewModel.sendNotification(uid, name, code, cat, title, msg)
                            },
                            onDeleteNotification = { viewModel.deleteNotification(it) }
                        )
                        AdminSection.REPORTS -> AdminReportsModule(
                            bookings = bookings,
                            payments = payments,
                            expenses = expenses,
                            customers = customers,
                            drivers = drivers,
                            language = language,
                            onExportPdf = { period, b, p, e -> viewModel.exportAnalyticsPdf(context, period, b, p, e) },
                            onExportExcel = { period, b, p, e -> viewModel.exportAnalyticsExcel(context, period, b, p, e) }
                        )
                        AdminSection.CONTROL_PANEL -> AdminControlPanelModule(
                            config = appControlConfig,
                            bookings = bookings,
                            drivers = drivers,
                            vehicles = vehicles,
                            servicesCatalog = servicesCatalog,
                            offers = offers,
                            serviceAreas = serviceAreas,
                            language = language,
                            onSaveConfig = { viewModel.saveAppControlConfig(it) },
                            onToggleServiceArea = { viewModel.toggleServiceArea(it) },
                            onNavigateSection = { target ->
                                if (admin.hasAdminPermission(target)) {
                                    activeSection = target
                                }
                            },
                            onOpenCustomerApp = onOpenCustomerApp
                        )
                        AdminSection.SETTINGS_SECURITY -> AdminSettingsSecurityModule(
                            currentAdmin = admin,
                            allAdmins = admins,
                            activityLogs = activityLogs,
                            settings = settings,
                            serviceAreas = serviceAreas,
                            language = language,
                            onUpdateProfile = { name, email, city -> viewModel.updateAdminProfile(name, email, city) },
                            onChangePin = { cur, next, cb -> viewModel.changeAdminPin(cur, next, cb) },
                            onCreateStaffAdmin = { n, ph, em, pin, tier, perms, cb ->
                                viewModel.createStaffAdmin(n, ph, em, pin, tier, perms, cb)
                            },
                            onUpdateAdminAccess = { target, active, perms -> viewModel.updateAdminAccess(target, active, perms) },
                            onDeleteAdmin = { viewModel.deleteStaffAdmin(it) },
                            onSaveBusinessSettings = { viewModel.saveBusinessSettings(it) },
                            onAddArea = { c, s, p -> viewModel.addServiceArea(c, s, p) },
                            onToggleArea = { viewModel.toggleServiceArea(it) },
                            onDeleteArea = { viewModel.deleteServiceArea(it) },
                            onLogout = { viewModel.logoutAdmin() }
                        )
                    }
                }
            }
        }

        if (isWideScreen) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        drawerContainerColor = DeepNavy,
                        modifier = Modifier.width(260.dp)
                    ) {
                        sidebarContent()
                    }
                },
                content = workspaceContent
            )
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = DeepNavy,
                        modifier = Modifier.width(280.dp)
                    ) {
                        sidebarContent()
                    }
                },
                content = workspaceContent
            )
        }
    }
}

@Composable
private fun AdminSidebarContent(
    businessName: String,
    admin: UserAccountEntity,
    sections: List<AdminSection>,
    activeSection: AdminSection,
    pendingBookingsCount: Int,
    language: AppLanguage,
    onSelectSection: (AdminSection) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .background(DeepNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        // Brand Identity Block
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PureWhite,
                modifier = Modifier.size(42.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_apna_admin_logo_1797007950630),
                    contentDescription = "Apna Admin Logo",
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = businessName,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (admin.adminTier == AdminTier.SUPER_ADMIN.name) SafetyOrange else VibrantBlue
                ) {
                    Text(
                        text = if (admin.adminTier == AdminTier.SUPER_ADMIN.name) "SUPER ADMIN" else "STAFF ADMIN",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))
        Spacer(modifier = Modifier.height(10.dp))

        // Scrollable 12-module SaaS Menu
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            sections.forEach { section ->
                val selected = activeSection == section
                val bg = if (selected) RoyalBlue else Color.Transparent
                val contentColor = if (selected) PureWhite else PureWhite.copy(alpha = 0.78f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .clickable { onSelectSection(section) }
                        .padding(horizontal = 12.dp, vertical = 11.dp)
                        .testTag("admin_sidebar_${section.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = section.icon,
                            contentDescription = section.titleEn,
                            tint = if (selected) SafetyOrange else contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (language == AppLanguage.HI) section.titleHi else section.titleEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (section == AdminSection.BOOKINGS && pendingBookingsCount > 0) {
                        Surface(shape = RoundedCornerShape(10.dp), color = SafetyOrange) {
                            Text(
                                text = "$pendingBookingsCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))
        Spacer(modifier = Modifier.height(10.dp))

        // Admin Footer + Logout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PureWhite.copy(alpha = 0.08f))
                .clickable(onClick = onLogout)
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("sidebar_logout_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = admin.fullName,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "+91 ${admin.phone}",
                    style = MaterialTheme.typography.labelSmall,
                    color = PureWhite.copy(alpha = 0.7f)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = "Logout",
                tint = SafetyOrange,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AdminSaaSTopBar(
    section: AdminSection,
    businessName: String,
    admin: UserAccountEntity,
    pendingCount: Int,
    language: AppLanguage,
    showMenuButton: Boolean,
    onOpenMenu: () -> Unit,
    onPendingClick: () -> Unit,
    onControlPanelClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    onLogout: () -> Unit
) {
    Surface(
        color = PureWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(0.5.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (showMenuButton) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("admin_drawer_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open Admin Navigation",
                            tint = DeepNavy
                        )
                    }
                }
                Column(modifier = Modifier.padding(start = if (showMenuButton) 4.dp else 8.dp)) {
                    Text(
                        text = if (language == AppLanguage.HI) section.titleHi else section.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$businessName • ${admin.fullName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (section != AdminSection.CONTROL_PANEL) {
                    IconButton(
                        onClick = onControlPanelClick,
                        modifier = Modifier.testTag("topbar_control_panel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Open Control Panel",
                            tint = RoyalBlue
                        )
                    }
                }
                if (pendingCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SafetyOrange.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SafetyOrange.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onPendingClick)
                    ) {
                        Text(
                            text = "$pendingCount ${language.t("New", "नए")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SafetyOrange,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
                LanguageTogglePill(language = language, onClick = onToggleLanguage)
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Logout",
                        tint = DeepNavy
                    )
                }
            }
        }
    }
}
