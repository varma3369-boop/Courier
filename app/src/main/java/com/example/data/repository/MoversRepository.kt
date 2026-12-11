package com.example.data.repository

import com.example.data.local.ActivityLogEntity
import com.example.data.local.AdminTier
import com.example.data.local.AppControlConfigEntity
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.BusinessSettingsEntity
import com.example.data.local.DiscountType
import com.example.data.local.ExpenseEntity
import com.example.data.local.MoversDao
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
import com.example.domain.OtpService
import com.example.domain.PricingEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoversRepository(
    private val dao: MoversDao,
    private val sessionPrefs: SessionPreferences
) {
    val loggedInUserId: Flow<Long?> = sessionPrefs.loggedInUserId
    val loggedInAdminId: Flow<Long?> = sessionPrefs.loggedInAdminId
    val appLanguage: Flow<AppLanguage> = sessionPrefs.appLanguage

    val adminCount: Flow<Int> = dao.observeAdminCount()
    val allBookings: Flow<List<BookingEntity>> = dao.observeAllBookings()
    val customers: Flow<List<UserAccountEntity>> = dao.observeUsersByRole(UserRole.CUSTOMER.name)
    val drivers: Flow<List<UserAccountEntity>> = dao.observeUsersByRole(UserRole.DRIVER.name)
    val admins: Flow<List<UserAccountEntity>> = dao.observeUsersByRole(UserRole.ADMIN.name)
    val vehicles: Flow<List<VehicleEntity>> = dao.observeAllVehicles()
    val servicesCatalog: Flow<List<ServiceCatalogEntity>> = dao.observeAllServicesCatalog()
    val pricingConfig: Flow<PricingConfigEntity> = dao.observePricingConfig().map { it ?: PricingConfigEntity() }
    val allOffers: Flow<List<OfferEntity>> = dao.observeAllOffers()
    val activeOffers: Flow<List<OfferEntity>> = dao.observeActiveOffers()
    val allPayments: Flow<List<PaymentRecordEntity>> = dao.observeAllPayments()
    val allExpenses: Flow<List<ExpenseEntity>> = dao.observeAllExpenses()
    val allReviews: Flow<List<ReviewEntity>> = dao.observeAllReviews()
    val visibleReviews: Flow<List<ReviewEntity>> = dao.observeVisibleReviews()
    val allNotifications: Flow<List<NotificationEntity>> = dao.observeAllNotifications()
    val activityLogs: Flow<List<ActivityLogEntity>> = dao.observeActivityLogs()
    val allServiceAreas: Flow<List<ServiceAreaEntity>> = dao.observeAllServiceAreas()
    val activeServiceAreas: Flow<List<ServiceAreaEntity>> = dao.observeActiveServiceAreas()
    val businessSettings: Flow<BusinessSettingsEntity> = dao.observeBusinessSettings().map { it ?: BusinessSettingsEntity() }
    val appControlConfig: Flow<AppControlConfigEntity> = dao.observeAppControlConfig().map { it ?: AppControlConfigEntity() }

    fun observeUserById(id: Long): Flow<UserAccountEntity?> = dao.observeUserById(id)
    fun observeBookingsForCustomer(customerId: Long): Flow<List<BookingEntity>> = dao.observeBookingsForCustomer(customerId)
    fun observeBookingsForDriver(driverId: Long): Flow<List<BookingEntity>> = dao.observeBookingsForDriver(driverId)
    fun observeNotificationsForCustomer(customerId: Long): Flow<List<NotificationEntity>> = dao.observeNotificationsForCustomer(customerId)

    suspend fun ensureDefaultConfiguration() {
        if (dao.getPricingConfig() == null) {
            dao.upsertPricingConfig(PricingConfigEntity())
        }
        if (dao.getBusinessSettings() == null) {
            dao.upsertBusinessSettings(BusinessSettingsEntity())
        }
        if (dao.getAppControlConfig() == null) {
            dao.upsertAppControlConfig(AppControlConfigEntity())
        }
        if (dao.getServiceAreaCount() == 0) {
            listOf(
                ServiceAreaEntity(cityName = "Delhi NCR", stateName = "Delhi", pincodePrefix = "110", isActive = true),
                ServiceAreaEntity(cityName = "Mumbai", stateName = "Maharashtra", pincodePrefix = "400", isActive = true),
                ServiceAreaEntity(cityName = "Bengaluru", stateName = "Karnataka", pincodePrefix = "560", isActive = true),
                ServiceAreaEntity(cityName = "Pune", stateName = "Maharashtra", pincodePrefix = "411", isActive = true),
                ServiceAreaEntity(cityName = "Hyderabad", stateName = "Telangana", pincodePrefix = "500", isActive = true),
                ServiceAreaEntity(cityName = "Jaipur", stateName = "Rajasthan", pincodePrefix = "302", isActive = true)
            ).forEach { dao.insertServiceArea(it) }
        }
        if (dao.getServicesCatalogCount() == 0) {
            listOf(
                ServiceCatalogEntity(name = "Home Shifting", category = "Home Shifting", description = "Complete multi-layer packed household relocation", basePrice = 3500.0, distanceChargePerKm = 28.0, extraServiceCharge = 800.0),
                ServiceCatalogEntity(name = "Office Shifting", category = "Office Shifting", description = "IT equipment, workstations & commercial relocation", basePrice = 7500.0, distanceChargePerKm = 35.0, extraServiceCharge = 1500.0),
                ServiceCatalogEntity(name = "Local Shifting", category = "Local Shifting", description = "Same-city fast door-to-door shifting", basePrice = 2200.0, distanceChargePerKm = 22.0, extraServiceCharge = 500.0),
                ServiceCatalogEntity(name = "Domestic Shifting", category = "Domestic Shifting", description = "Intercity & interstate GPS-tracked moving", basePrice = 6500.0, distanceChargePerKm = 30.0, extraServiceCharge = 1200.0),
                ServiceCatalogEntity(name = "Loading & Unloading", category = "Loading & Unloading", description = "Trained crew for safe heavy-item handling", basePrice = 1000.0, distanceChargePerKm = 0.0, extraServiceCharge = 600.0),
                ServiceCatalogEntity(name = "Packing & Unpacking", category = "Packing & Unpacking", description = "Bubble wrap, corrugated sheets & cartons", basePrice = 1200.0, distanceChargePerKm = 0.0, extraServiceCharge = 500.0)
            ).forEach { dao.insertServiceCatalog(it) }
        }
    }

    suspend fun logActivity(actorName: String, actorRole: String, actionType: String, details: String) {
        dao.insertActivityLog(
            ActivityLogEntity(
                actorName = actorName,
                actorRole = actorRole,
                actionType = actionType,
                details = details
            )
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        sessionPrefs.setLanguage(language)
    }

    suspend fun logout() {
        sessionPrefs.setLoggedInUser(null)
    }

    suspend fun logoutAdmin() {
        sessionPrefs.setLoggedInAdmin(null)
    }

    // Auth
    suspend fun findUserByPhoneAndRole(phone: String, role: UserRole): UserAccountEntity? {
        return dao.getUserByPhoneAndRole(OtpService.normalizePhone(phone), role.name)
    }

    suspend fun registerAndLoginCustomer(
        fullName: String,
        phone: String,
        email: String,
        city: String
    ): Result<UserAccountEntity> {
        val normalized = OtpService.normalizePhone(phone)
        if (!OtpService.isValidIndianMobile(normalized)) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit Indian mobile number"))
        }
        if (fullName.isBlank()) {
            return Result.failure(IllegalArgumentException("Full name is required"))
        }
        val existing = dao.getUserByPhoneAndRole(normalized, UserRole.CUSTOMER.name)
        if (existing != null && existing.isBlocked) {
            return Result.failure(IllegalStateException("Your account has been suspended by Admin. Contact support."))
        }
        val user = if (existing != null) {
            val updated = existing.copy(fullName = fullName.trim(), email = email.trim(), city = city.trim())
            dao.updateUser(updated)
            updated
        } else {
            val appConfig = dao.getAppControlConfig() ?: AppControlConfigEntity()
            if (!appConfig.allowCustomerRegistration) {
                return Result.failure(IllegalStateException("New customer registrations are temporarily paused by Admin."))
            }
            val entity = UserAccountEntity(
                fullName = fullName.trim(),
                phone = normalized,
                email = email.trim(),
                city = city.trim(),
                role = UserRole.CUSTOMER.name
            )
            val newId = dao.insertUser(entity)
            entity.copy(id = newId)
        }
        sessionPrefs.setLoggedInUser(user.id)
        return Result.success(user)
    }

    suspend fun loginExistingUser(user: UserAccountEntity): Result<UserAccountEntity> {
        if (user.isBlocked) {
            return Result.failure(IllegalStateException("This account is blocked by Admin. Please contact support."))
        }
        if (!user.isActive) {
            return Result.failure(IllegalStateException("This account is currently inactive."))
        }
        sessionPrefs.setLoggedInUser(user.id)
        return Result.success(user)
    }

    suspend fun setupOwnerAdmin(
        ownerName: String,
        phone: String,
        pin: String,
        businessName: String
    ): Result<UserAccountEntity> {
        val normalized = OtpService.normalizePhone(phone)
        if (!OtpService.isValidIndianMobile(normalized)) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number"))
        }
        if (ownerName.isBlank()) return Result.failure(IllegalArgumentException("Owner name is required"))
        if (pin.length < 4) return Result.failure(IllegalArgumentException("Admin PIN must be at least 4 digits"))
        if (dao.getAdminCount() > 0) {
            return Result.failure(IllegalStateException("Owner Admin account already exists. Please sign in."))
        }
        val admin = UserAccountEntity(
            fullName = ownerName.trim(),
            phone = normalized,
            role = UserRole.ADMIN.name,
            pinHash = OtpService.hashPin(normalized, pin),
            adminTier = AdminTier.SUPER_ADMIN.name,
            adminPermissionsCsv = "ALL"
        )
        val newId = dao.insertUser(admin)
        val currentSettings = dao.getBusinessSettings() ?: BusinessSettingsEntity()
        dao.upsertBusinessSettings(
            currentSettings.copy(
                ownerName = ownerName.trim(),
                supportPhone = "+91$normalized",
                whatsappNumber = "91$normalized",
                businessName = businessName.trim().ifBlank { currentSettings.businessName }
            )
        )
        sessionPrefs.setLoggedInAdmin(newId)
        logActivity(ownerName.trim(), AdminTier.SUPER_ADMIN.label, "OWNER_SETUP", "Super Admin account initialized")
        return Result.success(admin.copy(id = newId))
    }

    suspend fun loginOwnerAdmin(phone: String, pin: String): Result<UserAccountEntity> {
        val normalized = OtpService.normalizePhone(phone)
        val admin = dao.getUserByPhoneAndRole(normalized, UserRole.ADMIN.name)
            ?: return Result.failure(IllegalArgumentException("Admin account not found for this mobile number"))
        if (!admin.isActive || admin.isBlocked) {
            return Result.failure(IllegalStateException("This admin account is disabled."))
        }
        val expectedHash = OtpService.hashPin(normalized, pin)
        if (admin.pinHash != expectedHash) {
            return Result.failure(IllegalArgumentException("Incorrect Admin PIN / Password"))
        }
        sessionPrefs.setLoggedInAdmin(admin.id)
        logActivity(admin.fullName, admin.adminTier, "ADMIN_LOGIN", "Logged into Apna Admin App")
        return Result.success(admin)
    }

    suspend fun createStaffAdmin(
        actor: UserAccountEntity,
        fullName: String,
        phone: String,
        email: String,
        pin: String,
        tier: AdminTier,
        permissionsCsv: String
    ): Result<UserAccountEntity> {
        val normalized = OtpService.normalizePhone(phone)
        if (!OtpService.isValidIndianMobile(normalized)) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number"))
        }
        if (fullName.isBlank() || pin.length < 4) {
            return Result.failure(IllegalArgumentException("Name and at least 4-digit PIN are required"))
        }
        if (dao.getUserByPhoneAndRole(normalized, UserRole.ADMIN.name) != null) {
            return Result.failure(IllegalArgumentException("An Admin with this mobile number already exists"))
        }
        val newAdmin = UserAccountEntity(
            fullName = fullName.trim(),
            phone = normalized,
            email = email.trim(),
            role = UserRole.ADMIN.name,
            pinHash = OtpService.hashPin(normalized, pin),
            adminTier = tier.name,
            adminPermissionsCsv = if (tier == AdminTier.SUPER_ADMIN) "ALL" else permissionsCsv
        )
        val id = dao.insertUser(newAdmin)
        logActivity(actor.fullName, actor.adminTier, "CREATE_ADMIN", "Created ${tier.label}: ${newAdmin.fullName}")
        return Result.success(newAdmin.copy(id = id))
    }

    suspend fun updateAdminProfile(actor: UserAccountEntity, fullName: String, email: String, city: String) {
        val updated = actor.copy(fullName = fullName.trim(), email = email.trim(), city = city.trim())
        dao.updateUser(updated)
        logActivity(updated.fullName, updated.adminTier, "UPDATE_PROFILE", "Updated admin profile")
    }

    suspend fun changeAdminPin(actor: UserAccountEntity, currentPin: String, newPin: String): Result<Unit> {
        if (OtpService.hashPin(actor.phone, currentPin) != actor.pinHash) {
            return Result.failure(IllegalArgumentException("Current PIN is incorrect"))
        }
        if (newPin.length < 4) {
            return Result.failure(IllegalArgumentException("New PIN must be at least 4 digits"))
        }
        dao.updateUser(actor.copy(pinHash = OtpService.hashPin(actor.phone, newPin)))
        logActivity(actor.fullName, actor.adminTier, "CHANGE_PIN", "Changed Admin security PIN")
        return Result.success(Unit)
    }

    suspend fun updateAdminPermissions(actor: UserAccountEntity, target: UserAccountEntity, active: Boolean, permissionsCsv: String) {
        dao.updateUser(target.copy(isActive = active, adminPermissionsCsv = permissionsCsv))
        logActivity(actor.fullName, actor.adminTier, "UPDATE_ADMIN_ACCESS", "Updated access for ${target.fullName}")
    }

    suspend fun deleteStaffAdmin(actor: UserAccountEntity, target: UserAccountEntity): Result<Unit> {
        if (target.id == actor.id) return Result.failure(IllegalStateException("Cannot delete your own active admin account"))
        dao.deleteUser(target)
        logActivity(actor.fullName, actor.adminTier, "DELETE_ADMIN", "Removed admin ${target.fullName}")
        return Result.success(Unit)
    }

    // Customer Management
    suspend fun setCustomerBlocked(actor: UserAccountEntity, customer: UserAccountEntity, blocked: Boolean) {
        dao.updateUser(customer.copy(isBlocked = blocked))
        logActivity(
            actor.fullName, actor.adminTier,
            if (blocked) "BLOCK_CUSTOMER" else "UNBLOCK_CUSTOMER",
            "${if (blocked) "Blocked" else "Unblocked"} customer ${customer.fullName} (+91 ${customer.phone})"
        )
    }

    // Drivers & Staff
    suspend fun addDriver(
        actor: UserAccountEntity?,
        fullName: String,
        phone: String,
        city: String,
        vehicleNumber: String,
        vehicleType: String,
        teamMembers: String,
        photoPath: String = ""
    ): Result<UserAccountEntity> {
        val normalized = OtpService.normalizePhone(phone)
        if (!OtpService.isValidIndianMobile(normalized)) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit driver mobile number"))
        }
        if (fullName.isBlank() || vehicleNumber.isBlank()) {
            return Result.failure(IllegalArgumentException("Driver name and vehicle number are required"))
        }
        if (dao.getUserByPhoneAndRole(normalized, UserRole.DRIVER.name) != null) {
            return Result.failure(IllegalArgumentException("Driver with this phone already exists"))
        }
        val driver = UserAccountEntity(
            fullName = fullName.trim(),
            phone = normalized,
            city = city.trim(),
            role = UserRole.DRIVER.name,
            vehicleNumber = vehicleNumber.trim().uppercase(Locale.getDefault()),
            vehicleType = vehicleType,
            teamMembers = teamMembers.trim(),
            photoPath = photoPath,
            driverAvailable = true
        )
        val id = dao.insertUser(driver)
        actor?.let { logActivity(it.fullName, it.adminTier, "ADD_DRIVER", "Added driver ${driver.fullName} (${driver.vehicleNumber})") }
        return Result.success(driver.copy(id = id))
    }

    suspend fun updateDriver(actor: UserAccountEntity?, driver: UserAccountEntity) {
        dao.updateUser(driver)
        actor?.let { logActivity(it.fullName, it.adminTier, "UPDATE_DRIVER", "Updated driver ${driver.fullName}") }
    }

    suspend fun deleteDriver(actor: UserAccountEntity?, driver: UserAccountEntity) {
        dao.deleteUser(driver)
        actor?.let { logActivity(it.fullName, it.adminTier, "DELETE_DRIVER", "Deleted driver ${driver.fullName}") }
    }

    // Vehicles Fleet
    suspend fun saveVehicle(actor: UserAccountEntity?, vehicle: VehicleEntity) {
        if (vehicle.id == 0L) {
            dao.insertVehicle(vehicle)
            actor?.let { logActivity(it.fullName, it.adminTier, "ADD_VEHICLE", "Added vehicle ${vehicle.name} (${vehicle.registrationNumber})") }
        } else {
            dao.updateVehicle(vehicle)
            actor?.let { logActivity(it.fullName, it.adminTier, "UPDATE_VEHICLE", "Updated vehicle ${vehicle.name}") }
        }
    }

    suspend fun deleteVehicle(actor: UserAccountEntity?, vehicle: VehicleEntity) {
        dao.deleteVehicle(vehicle)
        actor?.let { logActivity(it.fullName, it.adminTier, "DELETE_VEHICLE", "Removed vehicle ${vehicle.name}") }
    }

    // Services Catalog
    suspend fun saveServiceCatalog(actor: UserAccountEntity?, service: ServiceCatalogEntity) {
        if (service.id == 0L) {
            dao.insertServiceCatalog(service)
            actor?.let { logActivity(it.fullName, it.adminTier, "ADD_SERVICE", "Added service ${service.name}") }
        } else {
            dao.updateServiceCatalog(service)
            actor?.let { logActivity(it.fullName, it.adminTier, "UPDATE_SERVICE", "Updated service ${service.name}") }
        }
    }

    suspend fun deleteServiceCatalog(actor: UserAccountEntity?, service: ServiceCatalogEntity) {
        dao.deleteServiceCatalog(service)
        actor?.let { logActivity(it.fullName, it.adminTier, "DELETE_SERVICE", "Deleted service ${service.name}") }
    }

    // Bookings Lifecycle (with Automatic Customer Notifications & Live Control Panel Switches!)
    suspend fun createBooking(booking: BookingEntity): Result<BookingEntity> {
        val appConfig = dao.getAppControlConfig() ?: AppControlConfigEntity()
        if (!appConfig.acceptNewBookings) {
            return Result.failure(IllegalStateException(appConfig.bookingPausedMessage.ifBlank { "Bookings are temporarily paused by Admin." }))
        }
        val code = "APM-${SimpleDateFormat("yyMMdd", Locale.getDefault()).format(Date())}-${(1000..9999).random()}"
        val autoConfirm = appConfig.autoConfirmBookings
        val entity = booking.copy(
            bookingCode = code,
            bookingStatus = if (autoConfirm) BookingStatus.CONFIRMED.name else BookingStatus.PENDING.name,
            finalPrice = if (autoConfirm) booking.estimatedPrice else booking.finalPrice,
            priceConfirmedByAdmin = autoConfirm,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val id = dao.insertBooking(entity)
        val saved = entity.copy(id = id)

        if (saved.paymentStatus == PaymentStatus.PAID.name || saved.paymentStatus == PaymentStatus.PARTIAL.name) {
            dao.insertPayment(
                PaymentRecordEntity(
                    bookingId = saved.id,
                    bookingCode = saved.bookingCode,
                    customerName = saved.customerName,
                    amount = if (saved.finalPrice > 0) saved.finalPrice else saved.estimatedPrice,
                    method = saved.paymentMethod,
                    status = saved.paymentStatus,
                    transactionRef = saved.paymentReference
                )
            )
        }
        dao.insertNotification(
            NotificationEntity(
                recipientUserId = saved.customerId,
                recipientName = saved.customerName,
                bookingCode = saved.bookingCode,
                category = NotificationCategory.BOOKING_CONFIRM.name,
                title = if (autoConfirm) "Booking Auto-Confirmed (${saved.bookingCode})" else "Booking Received (${saved.bookingCode})",
                message = if (autoConfirm) {
                    "Your shifting on ${saved.shiftingDate} is confirmed at ${PricingEngine.formatInr(saved.finalPrice)}."
                } else {
                    "We received your shifting request for ${saved.shiftingDate}. Our team will confirm your final quote shortly."
                }
            )
        )
        return Result.success(saved)
    }

    suspend fun cancelBookingByCustomer(booking: BookingEntity): Result<Unit> {
        val status = runCatching { BookingStatus.valueOf(booking.bookingStatus) }.getOrNull()
        if (status == BookingStatus.DELIVERED || status == BookingStatus.IN_TRANSIT || status == BookingStatus.PICKUP_COMPLETED) {
            return Result.failure(IllegalStateException("Cannot cancel after pickup is completed"))
        }
        dao.updateBooking(booking.copy(bookingStatus = BookingStatus.CANCELLED.name, updatedAt = System.currentTimeMillis()))
        return Result.success(Unit)
    }

    suspend fun confirmBookingAndSetFinalPrice(
        actor: UserAccountEntity?,
        booking: BookingEntity,
        finalPrice: Double,
        accept: Boolean
    ) {
        val nextStatus = if (accept) BookingStatus.CONFIRMED.name else BookingStatus.REJECTED.name
        dao.updateBooking(
            booking.copy(
                bookingStatus = nextStatus,
                finalPrice = if (accept && finalPrice > 0) finalPrice else booking.finalPrice,
                priceConfirmedByAdmin = accept,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientUserId = booking.customerId,
                recipientName = booking.customerName,
                bookingCode = booking.bookingCode,
                category = if (accept) NotificationCategory.BOOKING_CONFIRM.name else NotificationCategory.STATUS_UPDATE.name,
                title = if (accept) "Booking Confirmed! (${booking.bookingCode})" else "Booking Update (${booking.bookingCode})",
                message = if (accept) {
                    "Your move on ${booking.shiftingDate} is confirmed at final price ${PricingEngine.formatInr(finalPrice)}."
                } else {
                    "Unfortunately your booking request ${booking.bookingCode} could not be accepted. Please contact support."
                }
            )
        )
        actor?.let {
            logActivity(
                it.fullName, it.adminTier,
                if (accept) "CONFIRM_BOOKING" else "REJECT_BOOKING",
                "${booking.bookingCode} ${if (accept) "confirmed at ₹${finalPrice.toInt()}" else "rejected"}"
            )
        }
    }

    suspend fun updateBookingStatusByAdmin(actor: UserAccountEntity?, booking: BookingEntity, newStatus: BookingStatus) {
        dao.updateBooking(booking.copy(bookingStatus = newStatus.name, updatedAt = System.currentTimeMillis()))
        dao.insertNotification(
            NotificationEntity(
                recipientUserId = booking.customerId,
                recipientName = booking.customerName,
                bookingCode = booking.bookingCode,
                category = NotificationCategory.STATUS_UPDATE.name,
                title = "Status Update: ${newStatus.labelEn}",
                message = "Your booking ${booking.bookingCode} status is now: ${newStatus.labelEn}."
            )
        )
        actor?.let {
            logActivity(it.fullName, it.adminTier, "UPDATE_BOOKING_STATUS", "${booking.bookingCode} -> ${newStatus.labelEn}")
        }
    }

    suspend fun assignDriverToBooking(
        actor: UserAccountEntity?,
        booking: BookingEntity,
        driver: UserAccountEntity,
        vehicleNumberOverride: String,
        teamNotes: String
    ) {
        val vehNo = vehicleNumberOverride.trim().ifBlank { driver.vehicleNumber }
        dao.updateBooking(
            booking.copy(
                assignedDriverId = driver.id,
                assignedDriverName = driver.fullName,
                assignedDriverPhone = driver.phone,
                assignedVehicleNumber = vehNo,
                movingTeamNotes = teamNotes.trim().ifBlank { driver.teamMembers },
                bookingStatus = BookingStatus.ASSIGNED.name,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientUserId = booking.customerId,
                recipientName = booking.customerName,
                bookingCode = booking.bookingCode,
                category = NotificationCategory.STATUS_UPDATE.name,
                title = "Driver & Moving Team Assigned",
                message = "${driver.fullName} (+91 ${driver.phone}, Vehicle $vehNo) has been assigned to your booking ${booking.bookingCode}."
            )
        )
        actor?.let {
            logActivity(it.fullName, it.adminTier, "ASSIGN_DRIVER", "Assigned ${driver.fullName} ($vehNo) to ${booking.bookingCode}")
        }
    }

    suspend fun updateBookingStatusByDriver(
        booking: BookingEntity,
        newStatus: BookingStatus,
        deliveryPhotoPath: String? = null
    ) {
        dao.updateBooking(
            booking.copy(
                bookingStatus = newStatus.name,
                deliveryPhotoPath = deliveryPhotoPath ?: booking.deliveryPhotoPath,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            NotificationEntity(
                recipientUserId = booking.customerId,
                recipientName = booking.customerName,
                bookingCode = booking.bookingCode,
                category = NotificationCategory.STATUS_UPDATE.name,
                title = "Move Progress: ${newStatus.labelEn}",
                message = "Driver ${booking.assignedDriverName} updated ${booking.bookingCode} to ${newStatus.labelEn}."
            )
        )
    }

    // Payments & Refunds
    suspend fun recordPaymentForBooking(
        actor: UserAccountEntity?,
        booking: BookingEntity,
        amount: Double,
        method: PaymentMethod,
        status: PaymentStatus,
        reference: String
    ) {
        dao.updateBooking(
            booking.copy(
                paymentMethod = method.name,
                paymentStatus = status.name,
                paymentReference = reference.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertPayment(
            PaymentRecordEntity(
                bookingId = booking.id,
                bookingCode = booking.bookingCode,
                customerName = booking.customerName,
                amount = amount,
                method = method.name,
                status = status.name,
                transactionRef = reference.trim()
            )
        )
        actor?.let {
            logActivity(it.fullName, it.adminTier, "RECORD_PAYMENT", "${booking.bookingCode}: ${PricingEngine.formatInr(amount)} (${method.name}, ${status.name})")
        }
    }

    suspend fun processRefund(
        actor: UserAccountEntity?,
        payment: PaymentRecordEntity,
        refundAmount: Double,
        reason: String
    ) {
        val safeRefund = refundAmount.coerceIn(0.0, payment.amount)
        val status = if (safeRefund >= payment.amount) "REFUNDED" else "PARTIAL_REFUND"
        dao.updatePayment(
            payment.copy(
                status = if (safeRefund >= payment.amount) PaymentStatus.REFUNDED.name else payment.status,
                refundStatus = status,
                refundAmount = safeRefund,
                refundReason = reason.trim()
            )
        )
        dao.getBookingById(payment.bookingId)?.let { booking ->
            if (safeRefund >= payment.amount) {
                dao.updateBooking(booking.copy(paymentStatus = PaymentStatus.REFUNDED.name, updatedAt = System.currentTimeMillis()))
            }
            dao.insertNotification(
                NotificationEntity(
                    recipientUserId = booking.customerId,
                    recipientName = booking.customerName,
                    bookingCode = booking.bookingCode,
                    category = NotificationCategory.STATUS_UPDATE.name,
                    title = "Refund Processed (${booking.bookingCode})",
                    message = "A refund of ${PricingEngine.formatInr(safeRefund)} has been initiated. Reason: ${reason.trim()}."
                )
            )
        }
        actor?.let {
            logActivity(it.fullName, it.adminTier, "REFUND", "Refunded ${PricingEngine.formatInr(safeRefund)} for ${payment.bookingCode}")
        }
    }

    // Pricing, Offers, Expenses, Reviews, Notifications, Service Areas, Settings
    suspend fun updatePricingConfig(actor: UserAccountEntity?, config: PricingConfigEntity) {
        dao.upsertPricingConfig(config.copy(id = 1))
        actor?.let { logActivity(it.fullName, it.adminTier, "UPDATE_PRICING", "Updated global pricing rates (₹${config.perKmRate.toInt()}/km)") }
    }

    suspend fun findActiveOffer(code: String): OfferEntity? {
        val found = dao.findActiveOfferByCode(code.trim()) ?: return null
        return if (PricingEngine.isOfferExpired(found.expiryDate)) null else found
    }

    suspend fun saveOffer(actor: UserAccountEntity?, offer: OfferEntity) {
        val clean = offer.copy(code = offer.code.trim().uppercase(Locale.getDefault()))
        if (clean.id == 0L) dao.insertOffer(clean) else dao.updateOffer(clean)
        actor?.let { logActivity(it.fullName, it.adminTier, "SAVE_OFFER", "Saved coupon ${clean.code}") }
    }

    suspend fun toggleOffer(actor: UserAccountEntity?, offer: OfferEntity) {
        dao.updateOffer(offer.copy(isActive = !offer.isActive))
        actor?.let { logActivity(it.fullName, it.adminTier, "TOGGLE_OFFER", "${offer.code} -> ${if (!offer.isActive) "Enabled" else "Disabled"}") }
    }

    suspend fun deleteOffer(actor: UserAccountEntity?, offer: OfferEntity) {
        dao.deleteOffer(offer)
        actor?.let { logActivity(it.fullName, it.adminTier, "DELETE_OFFER", "Deleted coupon ${offer.code}") }
    }

    suspend fun addExpense(actor: UserAccountEntity?, category: String, description: String, amount: Double, bookingCode: String, date: String) {
        dao.insertExpense(
            ExpenseEntity(category = category.trim(), description = description.trim(), amount = amount, bookingCode = bookingCode.trim(), expenseDate = date.trim())
        )
        actor?.let { logActivity(it.fullName, it.adminTier, "ADD_EXPENSE", "$category: ${PricingEngine.formatInr(amount)}") }
    }

    suspend fun deleteExpense(actor: UserAccountEntity?, expense: ExpenseEntity) {
        dao.deleteExpense(expense)
        actor?.let { logActivity(it.fullName, it.adminTier, "DELETE_EXPENSE", "Deleted expense ${expense.description}") }
    }

    suspend fun submitReview(booking: BookingEntity, rating: Int, comment: String): Result<Unit> {
        if (dao.getReviewForBooking(booking.id) != null) {
            return Result.failure(IllegalStateException("You have already reviewed this booking"))
        }
        dao.insertReview(
            ReviewEntity(
                bookingId = booking.id,
                bookingCode = booking.bookingCode,
                customerId = booking.customerId,
                customerName = booking.customerName,
                rating = rating.coerceIn(1, 5),
                comment = comment.trim()
            )
        )
        return Result.success(Unit)
    }

    suspend fun replyToReview(actor: UserAccountEntity?, review: ReviewEntity, reply: String) {
        dao.updateReview(review.copy(adminReply = reply.trim(), repliedAt = System.currentTimeMillis()))
        actor?.let { logActivity(it.fullName, it.adminTier, "REPLY_REVIEW", "Replied to review on ${review.bookingCode}") }
    }

    suspend fun toggleHideReview(actor: UserAccountEntity?, review: ReviewEntity) {
        dao.updateReview(review.copy(isHidden = !review.isHidden))
        actor?.let {
            logActivity(it.fullName, it.adminTier, "MODERATE_REVIEW", "${if (!review.isHidden) "Hidden" else "Restored"} review on ${review.bookingCode}")
        }
    }

    suspend fun deleteReview(actor: UserAccountEntity?, review: ReviewEntity) {
        dao.deleteReview(review)
        actor?.let { logActivity(it.fullName, it.adminTier, "DELETE_REVIEW", "Deleted review on ${review.bookingCode}") }
    }

    // Notifications
    suspend fun sendNotification(
        actor: UserAccountEntity?,
        recipientUserId: Long?,
        recipientName: String,
        bookingCode: String,
        category: NotificationCategory,
        title: String,
        message: String
    ) {
        dao.insertNotification(
            NotificationEntity(
                recipientUserId = recipientUserId,
                recipientName = recipientName,
                bookingCode = bookingCode.trim(),
                category = category.name,
                title = title.trim(),
                message = message.trim()
            )
        )
        actor?.let {
            logActivity(it.fullName, it.adminTier, "SEND_NOTIFICATION", "Sent ${category.label} to $recipientName: ${title.trim()}")
        }
    }

    suspend fun markAllCustomerNotificationsRead(customerId: Long) {
        dao.markAllNotificationsReadForCustomer(customerId)
    }

    suspend fun deleteNotification(notification: NotificationEntity) {
        dao.deleteNotification(notification)
    }

    suspend fun addServiceArea(actor: UserAccountEntity?, city: String, state: String, pincodePrefix: String) {
        dao.insertServiceArea(ServiceAreaEntity(cityName = city.trim(), stateName = state.trim(), pincodePrefix = pincodePrefix.trim(), isActive = true))
        actor?.let { logActivity(it.fullName, it.adminTier, "ADD_CITY", "Added service area $city, $state") }
    }

    suspend fun toggleServiceArea(area: ServiceAreaEntity) {
        dao.updateServiceArea(area.copy(isActive = !area.isActive))
    }

    suspend fun deleteServiceArea(area: ServiceAreaEntity) {
        dao.deleteServiceArea(area)
    }

    suspend fun updateBusinessSettings(actor: UserAccountEntity?, settings: BusinessSettingsEntity) {
        dao.upsertBusinessSettings(settings.copy(id = 1))
        actor?.let { logActivity(it.fullName, it.adminTier, "UPDATE_SETTINGS", "Updated business settings for ${settings.businessName}") }
    }

    suspend fun updateAppControlConfig(actor: UserAccountEntity?, config: AppControlConfigEntity) {
        val saved = config.copy(id = 1, updatedAt = System.currentTimeMillis())
        dao.upsertAppControlConfig(saved)
        actor?.let {
            logActivity(
                it.fullName,
                it.adminTier,
                "APP_MANAGEMENT",
                "Updated App Controls (Maintenance=${saved.maintenanceModeEnabled}, Reg=${saved.allowCustomerRegistration}, OnlinePay=${saved.enableOnlinePayments}, COD=${saved.enableCodPayments})"
            )
        }
    }
}
