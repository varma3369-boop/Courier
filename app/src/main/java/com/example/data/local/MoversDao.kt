package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoversDao {
    // Users (Customers, Admins, Drivers)
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserAccountEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserAccountEntity?

    @Query("SELECT * FROM users WHERE phone = :phone AND role = :role LIMIT 1")
    suspend fun getUserByPhoneAndRole(phone: String, role: String): UserAccountEntity?

    @Query("SELECT * FROM users WHERE role = :role ORDER BY createdAt DESC")
    fun observeUsersByRole(role: String): Flow<List<UserAccountEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    suspend fun getAdminCount(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'")
    fun observeAdminCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserAccountEntity): Long

    @Update
    suspend fun updateUser(user: UserAccountEntity)

    @Delete
    suspend fun deleteUser(user: UserAccountEntity)

    // Bookings
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun observeBookingsForCustomer(customerId: Long): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE assignedDriverId = :driverId ORDER BY updatedAt DESC")
    fun observeBookingsForDriver(driverId: Long): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :bookingId LIMIT 1")
    suspend fun getBookingById(bookingId: Long): BookingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Update
    suspend fun updateBooking(booking: BookingEntity)

    // Pricing Configuration
    @Query("SELECT * FROM pricing_config WHERE id = 1 LIMIT 1")
    fun observePricingConfig(): Flow<PricingConfigEntity?>

    @Query("SELECT * FROM pricing_config WHERE id = 1 LIMIT 1")
    suspend fun getPricingConfig(): PricingConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPricingConfig(config: PricingConfigEntity)

    // Services Catalog
    @Query("SELECT * FROM services_catalog ORDER BY id ASC")
    fun observeAllServicesCatalog(): Flow<List<ServiceCatalogEntity>>

    @Query("SELECT COUNT(*) FROM services_catalog")
    suspend fun getServicesCatalogCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceCatalog(service: ServiceCatalogEntity): Long

    @Update
    suspend fun updateServiceCatalog(service: ServiceCatalogEntity)

    @Delete
    suspend fun deleteServiceCatalog(service: ServiceCatalogEntity)

    // Vehicles Fleet
    @Query("SELECT * FROM vehicles ORDER BY createdAt DESC")
    fun observeAllVehicles(): Flow<List<VehicleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleEntity): Long

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity)

    @Delete
    suspend fun deleteVehicle(vehicle: VehicleEntity)

    // Offers & Coupons
    @Query("SELECT * FROM offers ORDER BY createdAt DESC")
    fun observeAllOffers(): Flow<List<OfferEntity>>

    @Query("SELECT * FROM offers WHERE isActive = 1 ORDER BY createdAt DESC")
    fun observeActiveOffers(): Flow<List<OfferEntity>>

    @Query("SELECT * FROM offers WHERE UPPER(code) = UPPER(:code) AND isActive = 1 LIMIT 1")
    suspend fun findActiveOfferByCode(code: String): OfferEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: OfferEntity): Long

    @Update
    suspend fun updateOffer(offer: OfferEntity)

    @Delete
    suspend fun deleteOffer(offer: OfferEntity)

    // Payments
    @Query("SELECT * FROM payments ORDER BY recordedAt DESC")
    fun observeAllPayments(): Flow<List<PaymentRecordEntity>>

    @Query("SELECT * FROM payments WHERE bookingId = :bookingId ORDER BY recordedAt DESC")
    fun observePaymentsForBooking(bookingId: Long): Flow<List<PaymentRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentRecordEntity): Long

    @Update
    suspend fun updatePayment(payment: PaymentRecordEntity)

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun observeAllExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    // Reviews
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeAllReviews(): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE isHidden = 0 ORDER BY createdAt DESC")
    fun observeVisibleReviews(): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getReviewForBooking(bookingId: Long): ReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity): Long

    @Update
    suspend fun updateReview(review: ReviewEntity)

    @Delete
    suspend fun deleteReview(review: ReviewEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAllNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE recipientUserId IS NULL OR recipientUserId = :customerId ORDER BY createdAt DESC")
    fun observeNotificationsForCustomer(customerId: Long): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1 WHERE recipientUserId IS NULL OR recipientUserId = :customerId")
    suspend fun markAllNotificationsReadForCustomer(customerId: Long)

    @Delete
    suspend fun deleteNotification(notification: NotificationEntity)

    // Activity Logs
    @Query("SELECT * FROM activity_logs ORDER BY createdAt DESC LIMIT 200")
    fun observeActivityLogs(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity): Long

    // Service Areas
    @Query("SELECT * FROM service_areas ORDER BY cityName ASC")
    fun observeAllServiceAreas(): Flow<List<ServiceAreaEntity>>

    @Query("SELECT * FROM service_areas WHERE isActive = 1 ORDER BY cityName ASC")
    fun observeActiveServiceAreas(): Flow<List<ServiceAreaEntity>>

    @Query("SELECT COUNT(*) FROM service_areas")
    suspend fun getServiceAreaCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceArea(area: ServiceAreaEntity): Long

    @Update
    suspend fun updateServiceArea(area: ServiceAreaEntity)

    @Delete
    suspend fun deleteServiceArea(area: ServiceAreaEntity)

    // Business Settings
    @Query("SELECT * FROM business_settings WHERE id = 1 LIMIT 1")
    fun observeBusinessSettings(): Flow<BusinessSettingsEntity?>

    @Query("SELECT * FROM business_settings WHERE id = 1 LIMIT 1")
    suspend fun getBusinessSettings(): BusinessSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusinessSettings(settings: BusinessSettingsEntity)

    // App Management Controls
    @Query("SELECT * FROM app_control_config WHERE id = 1 LIMIT 1")
    fun observeAppControlConfig(): Flow<AppControlConfigEntity?>

    @Query("SELECT * FROM app_control_config WHERE id = 1 LIMIT 1")
    suspend fun getAppControlConfig(): AppControlConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppControlConfig(config: AppControlConfigEntity)
}
