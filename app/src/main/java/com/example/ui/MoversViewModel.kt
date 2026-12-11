package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ActivityLogEntity
import com.example.data.local.AdminTier
import com.example.data.local.AppControlConfigEntity
import com.example.data.local.AppDatabase
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.BusinessSettingsEntity
import com.example.data.local.DiscountType
import com.example.data.local.ExpenseEntity
import com.example.data.local.NotificationCategory
import com.example.data.local.NotificationEntity
import com.example.data.local.OfferEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.PricingConfigEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.ServiceAreaEntity
import com.example.data.local.ServiceCatalogEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.UserRole
import com.example.data.local.VehicleEntity
import com.example.data.prefs.AppLanguage
import com.example.data.prefs.SessionPreferences
import com.example.data.repository.MoversRepository
import com.example.domain.IntentHelpers
import com.example.domain.InvoiceAndReportGenerator
import com.example.domain.OtpService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class MoversViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val sessionPrefs = SessionPreferences(application)
    val repository = MoversRepository(database.moversDao(), sessionPrefs)

    val appLanguage: StateFlow<AppLanguage> = repository.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.EN)

    val currentUser: StateFlow<UserAccountEntity?> = repository.loggedInUserId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeUserById(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentAdmin: StateFlow<UserAccountEntity?> = repository.loggedInAdminId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeUserById(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val adminCount: StateFlow<Int> = repository.adminCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allBookings: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerBookings: StateFlow<List<BookingEntity>> = currentUser
        .flatMapLatest { user ->
            if (user != null && user.role == UserRole.CUSTOMER.name) repository.observeBookingsForCustomer(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerNotifications: StateFlow<List<NotificationEntity>> = currentUser
        .flatMapLatest { user ->
            if (user != null && user.role == UserRole.CUSTOMER.name) repository.observeNotificationsForCustomer(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val driverBookings: StateFlow<List<BookingEntity>> = currentUser
        .flatMapLatest { user ->
            if (user != null && user.role == UserRole.DRIVER.name) repository.observeBookingsForDriver(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<UserAccountEntity>> = repository.customers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val drivers: StateFlow<List<UserAccountEntity>> = repository.drivers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val admins: StateFlow<List<UserAccountEntity>> = repository.admins
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vehicles: StateFlow<List<VehicleEntity>> = repository.vehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val servicesCatalog: StateFlow<List<ServiceCatalogEntity>> = repository.servicesCatalog
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pricingConfig: StateFlow<PricingConfigEntity> = repository.pricingConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PricingConfigEntity())

    val allOffers: StateFlow<List<OfferEntity>> = repository.allOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeOffers: StateFlow<List<OfferEntity>> = repository.activeOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayments: StateFlow<List<PaymentRecordEntity>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReviews: StateFlow<List<ReviewEntity>> = repository.allReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visibleReviews: StateFlow<List<ReviewEntity>> = repository.visibleReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activityLogs: StateFlow<List<ActivityLogEntity>> = repository.activityLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allServiceAreas: StateFlow<List<ServiceAreaEntity>> = repository.allServiceAreas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeServiceAreas: StateFlow<List<ServiceAreaEntity>> = repository.activeServiceAreas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val businessSettings: StateFlow<BusinessSettingsEntity> = repository.businessSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BusinessSettingsEntity())

    val appControlConfig: StateFlow<AppControlConfigEntity> = repository.appControlConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppControlConfigEntity())

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _lastConfirmedBooking = MutableStateFlow<BookingEntity?>(null)
    val lastConfirmedBooking: StateFlow<BookingEntity?> = _lastConfirmedBooking.asStateFlow()

    init {
        viewModelScope.launch { repository.ensureDefaultConfiguration() }
    }

    fun showMessage(message: String) { _snackbarMessage.value = message }
    fun clearMessage() { _snackbarMessage.value = null }
    fun clearLastConfirmedBooking() { _lastConfirmedBooking.value = null }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (appLanguage.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
            repository.setLanguage(next)
        }
    }

    private fun activeAdminActor(): UserAccountEntity? =
        currentAdmin.value ?: currentUser.value?.takeIf { it.role == UserRole.ADMIN.name }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            showMessage(if (appLanguage.value == AppLanguage.HI) "लॉगआउट सफल" else "Logged out successfully")
        }
    }

    fun logoutAdmin() {
        viewModelScope.launch {
            val actor = activeAdminActor()
            if (actor != null) {
                repository.logActivity(actor.fullName, actor.adminTier, "ADMIN_LOGOUT", "Signed out of Apna Admin App")
            }
            repository.logoutAdmin()
            showMessage(if (appLanguage.value == AppLanguage.HI) "एडमिन लॉगआउट सफल" else "Admin signed out")
        }
    }

    // OTP & Auth
    fun sendOtp(phone: String, role: UserRole, onResult: (String?, UserAccountEntity?, String?) -> Unit) {
        if (!OtpService.isValidIndianMobile(phone)) {
            onResult(null, null, "Enter a valid 10-digit Indian mobile number (starts with 6-9)")
            return
        }
        viewModelScope.launch {
            val existing = repository.findUserByPhoneAndRole(phone, role)
            if (existing != null && existing.isBlocked) {
                onResult(null, null, "This account has been blocked by Admin. Please contact support.")
                return@launch
            }
            if (role == UserRole.CUSTOMER && existing == null && !appControlConfig.value.allowCustomerRegistration) {
                onResult(null, null, "New customer registrations are temporarily paused by Admin. Please contact support.")
                return@launch
            }
            if (role == UserRole.DRIVER && existing == null) {
                onResult(null, null, "This mobile number is not registered as a driver. Ask Admin to add you first.")
                return@launch
            }
            if (role == UserRole.DRIVER && existing != null && !existing.isActive) {
                onResult(null, null, "This driver account is currently inactive. Contact Admin.")
                return@launch
            }
            val challenge = OtpService.generateOtp(phone)
            onResult(challenge.code, existing, null)
        }
    }

    fun verifyCustomerOtpAndLogin(
        phone: String,
        otp: String,
        fullName: String,
        email: String,
        city: String,
        existingUser: UserAccountEntity?,
        onError: (String) -> Unit
    ) {
        if (!OtpService.verifyOtp(phone, otp)) {
            onError("Invalid or expired 6-digit OTP. Please try again.")
            return
        }
        viewModelScope.launch {
            if (existingUser != null && fullName.isBlank()) {
                repository.loginExistingUser(existingUser)
                    .onSuccess { showMessage("Welcome back, ${it.fullName}!") }
                    .onFailure { onError(it.message ?: "Login failed") }
            } else {
                repository.registerAndLoginCustomer(fullName, phone, email, city)
                    .onSuccess { showMessage("Welcome to Apna Packers & Movers, ${it.fullName}!") }
                    .onFailure { onError(it.message ?: "Registration failed") }
            }
        }
    }

    fun verifyDriverOtpAndLogin(phone: String, otp: String, onError: (String) -> Unit) {
        if (!OtpService.verifyOtp(phone, otp)) {
            onError("Invalid or expired 6-digit OTP.")
            return
        }
        viewModelScope.launch {
            val driver = repository.findUserByPhoneAndRole(phone, UserRole.DRIVER)
            if (driver == null) onError("Driver profile not found.")
            else repository.loginExistingUser(driver)
                .onSuccess { showMessage("Driver signed in: ${it.fullName}") }
                .onFailure { onError(it.message ?: "Login failed") }
        }
    }

    fun setupOwnerAdmin(ownerName: String, phone: String, otp: String, pin: String, businessName: String, onError: (String) -> Unit) {
        if (!OtpService.verifyOtp(phone, otp)) {
            onError("Invalid or expired 6-digit OTP.")
            return
        }
        viewModelScope.launch {
            repository.setupOwnerAdmin(ownerName, phone, pin, businessName)
                .onSuccess { showMessage("Super Admin account created securely!") }
                .onFailure { onError(it.message ?: "Failed to create Admin") }
        }
    }

    fun loginOwnerAdmin(phone: String, pin: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.loginOwnerAdmin(phone, pin)
                .onSuccess { showMessage("Welcome back, ${it.fullName} (${it.adminTier})") }
                .onFailure { onError(it.message ?: "Admin login failed") }
        }
    }

    // Customer Booking & Notifications
    fun submitBooking(booking: BookingEntity, onSuccess: (BookingEntity) -> Unit) {
        viewModelScope.launch {
            repository.createBooking(booking)
                .onSuccess { saved ->
                    _lastConfirmedBooking.value = saved
                    showMessage("Booking ${saved.bookingCode} submitted!")
                    onSuccess(saved)
                }
                .onFailure { showMessage(it.message ?: "Failed to create booking") }
        }
    }

    fun cancelBooking(booking: BookingEntity) {
        viewModelScope.launch {
            repository.cancelBookingByCustomer(booking)
                .onSuccess { showMessage("Booking ${booking.bookingCode} cancelled") }
                .onFailure { showMessage(it.message ?: "Unable to cancel booking") }
        }
    }

    fun submitReview(booking: BookingEntity, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.submitReview(booking, rating, comment)
                .onSuccess { showMessage("Thank you for your $rating-star feedback!") }
                .onFailure { showMessage(it.message ?: "Could not save review") }
        }
    }

    fun markAllNotificationsRead(customerId: Long) {
        viewModelScope.launch { repository.markAllCustomerNotificationsRead(customerId) }
    }

    fun validateOfferCode(code: String, onResult: (OfferEntity?) -> Unit) {
        viewModelScope.launch { onResult(repository.findActiveOffer(code)) }
    }

    // Admin Booking Actions
    fun confirmOrRejectBooking(booking: BookingEntity, finalPrice: Double, accept: Boolean) {
        viewModelScope.launch {
            repository.confirmBookingAndSetFinalPrice(activeAdminActor(), booking, finalPrice, accept)
            showMessage(if (accept) "Booking ${booking.bookingCode} confirmed at ₹${finalPrice.toInt()}" else "Booking ${booking.bookingCode} rejected")
        }
    }

    fun updateBookingStatusByAdmin(booking: BookingEntity, newStatus: BookingStatus) {
        viewModelScope.launch {
            repository.updateBookingStatusByAdmin(activeAdminActor(), booking, newStatus)
            showMessage("${booking.bookingCode} updated to ${newStatus.labelEn}")
        }
    }

    fun assignDriver(booking: BookingEntity, driver: UserAccountEntity, vehicleNumberOverride: String = "", teamNotes: String = "") {
        viewModelScope.launch {
            repository.assignDriverToBooking(activeAdminActor(), booking, driver, vehicleNumberOverride, teamNotes)
            showMessage("Assigned ${driver.fullName} to ${booking.bookingCode}")
        }
    }

    // Admin Customer Management
    fun setCustomerBlocked(customer: UserAccountEntity, blocked: Boolean) {
        viewModelScope.launch {
            repository.setCustomerBlocked(activeAdminActor() ?: return@launch, customer, blocked)
            showMessage(if (blocked) "${customer.fullName} blocked" else "${customer.fullName} unblocked")
        }
    }

    // Admin Drivers & Staff
    fun addDriver(
        fullName: String,
        phone: String,
        city: String,
        vehicleNumber: String,
        vehicleType: String,
        teamMembers: String,
        photoPath: String = "",
        onDone: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            repository.addDriver(activeAdminActor(), fullName, phone, city, vehicleNumber, vehicleType, teamMembers, photoPath)
                .onSuccess {
                    showMessage("Driver ${it.fullName} added")
                    onDone(true, "Added")
                }
                .onFailure { onDone(false, it.message ?: "Could not add driver") }
        }
    }

    fun updateDriver(driver: UserAccountEntity) {
        viewModelScope.launch {
            repository.updateDriver(activeAdminActor(), driver)
            showMessage("Updated ${driver.fullName}")
        }
    }

    fun toggleDriverActive(driver: UserAccountEntity) {
        viewModelScope.launch {
            repository.updateDriver(activeAdminActor(), driver.copy(isActive = !driver.isActive))
            showMessage(if (driver.isActive) "${driver.fullName} deactivated" else "${driver.fullName} activated")
        }
    }

    fun toggleDriverAvailability(driver: UserAccountEntity) {
        viewModelScope.launch {
            repository.updateDriver(activeAdminActor(), driver.copy(driverAvailable = !driver.driverAvailable))
            showMessage("${driver.fullName} marked ${if (!driver.driverAvailable) "Available" else "Busy"}")
        }
    }

    fun deleteDriver(driver: UserAccountEntity) {
        viewModelScope.launch {
            repository.deleteDriver(activeAdminActor(), driver)
            showMessage("Removed driver ${driver.fullName}")
        }
    }

    // Admin Vehicles
    fun saveVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            repository.saveVehicle(activeAdminActor(), vehicle)
            showMessage("Vehicle ${vehicle.name} saved")
        }
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            repository.deleteVehicle(activeAdminActor(), vehicle)
            showMessage("Vehicle ${vehicle.name} deleted")
        }
    }

    // Photo helper for Drivers & Vehicles
    fun savePickedPhoto(context: Context, uri: Uri, tag: String, onSaved: (String?) -> Unit) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                IntentHelpers.copyPhotoToAppStorage(context, uri, tag)
            }
            onSaved(path)
        }
    }

    // Admin Services & Pricing
    fun saveServiceCatalog(service: ServiceCatalogEntity) {
        viewModelScope.launch {
            repository.saveServiceCatalog(activeAdminActor(), service)
            showMessage("Service ${service.name} saved")
        }
    }

    fun deleteServiceCatalog(service: ServiceCatalogEntity) {
        viewModelScope.launch {
            repository.deleteServiceCatalog(activeAdminActor(), service)
            showMessage("Service ${service.name} deleted")
        }
    }

    fun savePricingConfig(config: PricingConfigEntity) {
        viewModelScope.launch {
            repository.updatePricingConfig(activeAdminActor(), config)
            showMessage("Global pricing matrix updated!")
        }
    }

    // Payments, Refunds & Expenses
    fun recordPayment(booking: BookingEntity, amount: Double, method: PaymentMethod, status: PaymentStatus, reference: String) {
        viewModelScope.launch {
            repository.recordPaymentForBooking(activeAdminActor() ?: currentUser.value, booking, amount, method, status, reference)
            showMessage("Payment recorded for ${booking.bookingCode}")
        }
    }

    fun processRefund(payment: PaymentRecordEntity, refundAmount: Double, reason: String) {
        viewModelScope.launch {
            repository.processRefund(activeAdminActor(), payment, refundAmount, reason)
            showMessage("Refund processed for ${payment.bookingCode}")
        }
    }

    fun addExpense(category: String, description: String, amount: Double, bookingCode: String, date: String) {
        viewModelScope.launch {
            repository.addExpense(activeAdminActor(), category, description, amount, bookingCode, date)
            showMessage("Expense recorded")
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(activeAdminActor(), expense)
            showMessage("Expense deleted")
        }
    }

    // Offers & Coupons
    fun saveOffer(
        id: Long = 0L,
        code: String,
        title: String,
        discountType: DiscountType,
        percent: Int,
        fixedAmount: Double,
        maxDiscount: Double,
        minOrder: Double,
        expiryDate: String
    ) {
        viewModelScope.launch {
            repository.saveOffer(
                activeAdminActor(),
                OfferEntity(
                    id = id,
                    code = code,
                    title = title,
                    discountPercent = percent.coerceIn(0, 85),
                    maxDiscount = maxDiscount.coerceAtLeast(0.0),
                    minOrderAmount = minOrder.coerceAtLeast(0.0),
                    isActive = true,
                    discountType = discountType.name,
                    fixedAmount = fixedAmount.coerceAtLeast(0.0),
                    expiryDate = expiryDate.trim()
                )
            )
            showMessage("Coupon $code saved")
        }
    }

    fun toggleOffer(offer: OfferEntity) {
        viewModelScope.launch { repository.toggleOffer(activeAdminActor(), offer) }
    }

    fun deleteOffer(offer: OfferEntity) {
        viewModelScope.launch {
            repository.deleteOffer(activeAdminActor(), offer)
            showMessage("Coupon ${offer.code} deleted")
        }
    }

    // Reviews Moderation
    fun replyToReview(review: ReviewEntity, reply: String) {
        viewModelScope.launch {
            repository.replyToReview(activeAdminActor(), review, reply)
            showMessage("Reply posted to ${review.bookingCode}")
        }
    }

    fun toggleHideReview(review: ReviewEntity) {
        viewModelScope.launch {
            repository.toggleHideReview(activeAdminActor(), review)
            showMessage(if (review.isHidden) "Review restored" else "Review hidden from public view")
        }
    }

    fun deleteReview(review: ReviewEntity) {
        viewModelScope.launch {
            repository.deleteReview(activeAdminActor(), review)
            showMessage("Review removed")
        }
    }

    // Notifications Center
    fun sendNotification(
        recipientUserId: Long?,
        recipientName: String,
        bookingCode: String,
        category: NotificationCategory,
        title: String,
        message: String
    ) {
        viewModelScope.launch {
            repository.sendNotification(activeAdminActor(), recipientUserId, recipientName, bookingCode, category, title, message)
            showMessage("Notification sent to $recipientName")
        }
    }

    fun deleteNotification(notification: NotificationEntity) {
        viewModelScope.launch { repository.deleteNotification(notification) }
    }

    // Admin RBAC, Profile & Security
    fun updateAdminProfile(fullName: String, email: String, city: String) {
        val actor = activeAdminActor() ?: return
        viewModelScope.launch {
            repository.updateAdminProfile(actor, fullName, email, city)
            showMessage("Admin profile updated")
        }
    }

    fun changeAdminPin(currentPin: String, newPin: String, onDone: (Boolean, String) -> Unit) {
        val actor = activeAdminActor() ?: return
        viewModelScope.launch {
            repository.changeAdminPin(actor, currentPin, newPin)
                .onSuccess {
                    showMessage("Security PIN updated")
                    onDone(true, "Updated")
                }
                .onFailure { onDone(false, it.message ?: "Failed to change PIN") }
        }
    }

    fun createStaffAdmin(
        fullName: String,
        phone: String,
        email: String,
        pin: String,
        tier: AdminTier,
        permissionsCsv: String,
        onDone: (Boolean, String) -> Unit
    ) {
        val actor = activeAdminActor() ?: return
        viewModelScope.launch {
            repository.createStaffAdmin(actor, fullName, phone, email, pin, tier, permissionsCsv)
                .onSuccess {
                    showMessage("${tier.label} ${it.fullName} added")
                    onDone(true, "Added")
                }
                .onFailure { onDone(false, it.message ?: "Could not add admin") }
        }
    }

    fun updateAdminAccess(target: UserAccountEntity, active: Boolean, permissionsCsv: String) {
        val actor = activeAdminActor() ?: return
        viewModelScope.launch {
            repository.updateAdminPermissions(actor, target, active, permissionsCsv)
            showMessage("Updated permissions for ${target.fullName}")
        }
    }

    fun deleteStaffAdmin(target: UserAccountEntity) {
        val actor = activeAdminActor() ?: return
        viewModelScope.launch {
            repository.deleteStaffAdmin(actor, target)
                .onSuccess { showMessage("Removed admin ${target.fullName}") }
                .onFailure { showMessage(it.message ?: "Cannot delete admin") }
        }
    }

    // Service Areas, Business Settings & App Management Controls
    fun addServiceArea(city: String, state: String, pincodePrefix: String) {
        viewModelScope.launch {
            repository.addServiceArea(activeAdminActor(), city, state, pincodePrefix)
            showMessage("Service area $city added")
        }
    }

    fun toggleServiceArea(area: ServiceAreaEntity) {
        viewModelScope.launch { repository.toggleServiceArea(area) }
    }

    fun deleteServiceArea(area: ServiceAreaEntity) {
        viewModelScope.launch {
            repository.deleteServiceArea(area)
            showMessage("Removed ${area.cityName}")
        }
    }

    fun saveBusinessSettings(settings: BusinessSettingsEntity) {
        viewModelScope.launch {
            repository.updateBusinessSettings(activeAdminActor(), settings)
            showMessage("Business settings saved")
        }
    }

    fun saveAppControlConfig(config: AppControlConfigEntity) {
        viewModelScope.launch {
            repository.updateAppControlConfig(activeAdminActor(), config)
            showMessage("App Management settings applied live!")
        }
    }

    // Driver Actions
    fun updateJobStatusByDriver(booking: BookingEntity, newStatus: BookingStatus) {
        viewModelScope.launch {
            repository.updateBookingStatusByDriver(booking, newStatus)
            showMessage("Job ${booking.bookingCode} marked as ${newStatus.labelEn}")
        }
    }

    fun attachDeliveryPhoto(context: Context, booking: BookingEntity, sourceUri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                IntentHelpers.copyPhotoToAppStorage(context, sourceUri, booking.bookingCode)
            }
            if (savedPath != null) {
                repository.updateBookingStatusByDriver(
                    booking = booking,
                    newStatus = runCatching { BookingStatus.valueOf(booking.bookingStatus) }.getOrDefault(BookingStatus.IN_TRANSIT),
                    deliveryPhotoPath = savedPath
                )
                showMessage("Delivery proof photo attached!")
            } else {
                showMessage("Could not save selected photo")
            }
        }
    }

    // Exports (Invoice PDF, Executive Analytics PDF, Excel .xls, CSV)
    fun exportAndShareInvoice(context: Context, booking: BookingEntity) {
        viewModelScope.launch {
            try {
                val uri = withContext(Dispatchers.IO) {
                    InvoiceAndReportGenerator.generateInvoicePdf(context, booking, businessSettings.value)
                }
                IntentHelpers.shareFileUri(context, uri, "application/pdf", "Share Invoice ${booking.bookingCode}")
            } catch (e: Exception) {
                showMessage("Could not generate invoice: ${e.message}")
            }
        }
    }

    fun exportAndShareBookingReport(context: Context) {
        viewModelScope.launch {
            try {
                val uri = withContext(Dispatchers.IO) {
                    InvoiceAndReportGenerator.generateBookingReportCsv(context, allBookings.value, allPayments.value, allExpenses.value)
                }
                IntentHelpers.shareFileUri(context, uri, "text/csv", "Share Payment & Booking CSV")
            } catch (e: Exception) {
                showMessage("Could not export CSV: ${e.message}")
            }
        }
    }

    fun exportAnalyticsPdf(context: Context, periodLabel: String, filteredBookings: List<BookingEntity>, filteredPayments: List<PaymentRecordEntity>, filteredExpenses: List<ExpenseEntity>) {
        viewModelScope.launch {
            try {
                val uri = withContext(Dispatchers.IO) {
                    InvoiceAndReportGenerator.generateExecutiveAnalyticsPdf(
                        context = context,
                        periodLabel = periodLabel,
                        bookings = filteredBookings,
                        payments = filteredPayments,
                        expenses = filteredExpenses,
                        customers = customers.value,
                        drivers = drivers.value,
                        settings = businessSettings.value
                    )
                }
                IntentHelpers.shareFileUri(context, uri, "application/pdf", "Share $periodLabel Analytics PDF")
            } catch (e: Exception) {
                showMessage("Could not generate PDF report: ${e.message}")
            }
        }
    }

    fun exportAnalyticsExcel(context: Context, periodLabel: String, filteredBookings: List<BookingEntity>, filteredPayments: List<PaymentRecordEntity>, filteredExpenses: List<ExpenseEntity>) {
        viewModelScope.launch {
            try {
                val uri = withContext(Dispatchers.IO) {
                    InvoiceAndReportGenerator.generateExcelWorkbookReport(
                        context = context,
                        periodLabel = periodLabel,
                        bookings = filteredBookings,
                        payments = filteredPayments,
                        expenses = filteredExpenses,
                        drivers = drivers.value
                    )
                }
                IntentHelpers.shareFileUri(context, uri, "application/vnd.ms-excel", "Share $periodLabel Excel Report")
            } catch (e: Exception) {
                showMessage("Could not generate Excel report: ${e.message}")
            }
        }
    }
}
