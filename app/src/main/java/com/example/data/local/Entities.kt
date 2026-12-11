package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class UserRole {
    CUSTOMER,
    ADMIN,
    DRIVER
}

enum class AdminTier(val label: String) {
    SUPER_ADMIN("Super Admin"),
    STAFF_ADMIN("Staff Admin")
}

enum class AdminPermission(val key: String, val label: String) {
    BOOKINGS("BOOKINGS", "Bookings"),
    CUSTOMERS("CUSTOMERS", "Customers"),
    DRIVERS("DRIVERS", "Drivers & Staff"),
    VEHICLES("VEHICLES", "Vehicles"),
    PRICING("PRICING", "Services & Pricing"),
    PAYMENTS("PAYMENTS", "Payments & Finance"),
    OFFERS("OFFERS", "Offers & Coupons"),
    REVIEWS("REVIEWS", "Reviews"),
    NOTIFICATIONS("NOTIFICATIONS", "Notifications"),
    REPORTS("REPORTS", "Reports & Analytics"),
    APP_MANAGEMENT("APP_MANAGEMENT", "App Management")
}

enum class HouseSize(val labelEn: String, val labelHi: String, val defaultWorkers: Int, val recommendedVehicle: VehicleType) {
    BHK_1("1 BHK", "1 BHK घर", 2, VehicleType.MINI_TRUCK),
    BHK_2("2 BHK", "2 BHK घर", 3, VehicleType.PICKUP_8FT),
    BHK_3("3 BHK", "3 BHK घर", 4, VehicleType.TRUCK_14FT),
    BHK_4("4 BHK", "4 BHK घर", 5, VehicleType.CONTAINER_17FT),
    OFFICE("Office", "ऑफिस शिफ्टिंग", 4, VehicleType.TRUCK_14FT)
}

enum class VehicleType(val labelEn: String, val labelHi: String) {
    MINI_TRUCK("Tata Ace / Mini Truck", "टाटा एस / मिनी ट्रक"),
    PICKUP_8FT("Bolero Pickup (8 ft)", "बोलेरो पिकअप (8 फीट)"),
    TRUCK_14FT("Eicher Truck (14 ft)", "आयशर ट्रक (14 फीट)"),
    CONTAINER_17FT("Closed Container (17 ft)", "बंद कंटेनर (17 फीट)")
}

enum class ShiftingService(val labelEn: String, val labelHi: String) {
    HOUSEHOLD("Household Shifting", "घरेलू शिफ्टिंग"),
    OFFICE("Office Shifting", "ऑफिस शिफ्टिंग"),
    BIKE_TRANSPORT("Bike Transportation", "बाइक ट्रांसपोर्ट"),
    CAR_TRANSPORT("Car Transportation", "कार ट्रांसपोर्ट"),
    PACKING_UNPACKING("Packing & Unpacking", "पैकिंग और अनपैकिंग"),
    LOADING_UNLOADING("Loading & Unloading", "लोडिंग और अनलोडिंग")
}

enum class PaymentMethod(val labelEn: String, val labelHi: String) {
    UPI("UPI Payment", "UPI भुगतान"),
    RAZORPAY("Razorpay Online", "रेज़रपे ऑनलाइन"),
    COD("Cash on Delivery", "कैश ऑन डिलीवरी (COD)")
}

enum class PaymentStatus(val labelEn: String, val labelHi: String) {
    PENDING("Pending", "बाकी"),
    PARTIAL("Advance Paid", "एडवांस जमा"),
    PAID("Paid", "भुगतान पूर्ण"),
    FAILED("Failed", "असफल"),
    REFUNDED("Refunded", "रिफंड पूर्ण")
}

enum class BookingStatus(val labelEn: String, val labelHi: String, val stepIndex: Int) {
    PENDING("Pending Approval", "पुष्टि बाकी", 0),
    CONFIRMED("Confirmed", "कन्फर्म", 1),
    ASSIGNED("Driver Assigned", "ड्राइवर नियुक्त", 2),
    DRIVER_ACCEPTED("Team En Route", "टीम रवाना", 3),
    PICKUP_COMPLETED("Pickup Completed", "पिकअप पूर्ण", 4),
    IN_TRANSIT("In Transit", "रास्ते में", 5),
    DELIVERED("Delivered", "डिलीवरी पूर्ण", 6),
    CANCELLED("Cancelled", "रद्द किया गया", -1),
    REJECTED("Rejected", "अस्वीकृत", -1)
}

enum class DiscountType(val label: String) {
    PERCENT("Percentage (%)"),
    FIXED("Fixed Amount (₹)")
}

enum class NotificationCategory(val label: String) {
    BOOKING_CONFIRM("Booking Confirmation"),
    STATUS_UPDATE("Status Update"),
    PROMO("Promotional Offer"),
    GENERAL("General Update")
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["phone", "role"], unique = true)]
)
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fullName: String,
    val phone: String,
    val email: String = "",
    val city: String = "",
    val role: String = UserRole.CUSTOMER.name,
    val pinHash: String = "",
    val vehicleNumber: String = "",
    val vehicleType: String = VehicleType.MINI_TRUCK.name,
    val teamMembers: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val photoPath: String = "",
    val adminTier: String = AdminTier.SUPER_ADMIN.name,
    val adminPermissionsCsv: String = "ALL",
    val isBlocked: Boolean = false,
    val driverAvailable: Boolean = true
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bookingCode: String,
    val customerId: Long,
    val customerName: String,
    val customerPhone: String,
    val pickupLocation: String,
    val dropLocation: String,
    val pickupCity: String = "",
    val dropCity: String = "",
    val shiftingDate: String,
    val shiftingTime: String,
    val houseSize: String = HouseSize.BHK_2.name,
    val servicesCsv: String = ShiftingService.HOUSEHOLD.name,
    val vehicleType: String = VehicleType.PICKUP_8FT.name,
    val distanceKm: Int = 15,
    val workerCount: Int = 3,
    val includePacking: Boolean = true,
    val includeLoading: Boolean = true,
    val estimatedPrice: Double = 0.0,
    val finalPrice: Double = 0.0,
    val priceConfirmedByAdmin: Boolean = false,
    val discountAmount: Double = 0.0,
    val promoCode: String = "",
    val paymentMethod: String = PaymentMethod.COD.name,
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val paymentReference: String = "",
    val bookingStatus: String = BookingStatus.PENDING.name,
    val assignedDriverId: Long? = null,
    val assignedDriverName: String = "",
    val assignedDriverPhone: String = "",
    val assignedVehicleNumber: String = "",
    val movingTeamNotes: String = "",
    val deliveryPhotoPath: String = "",
    val customerNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pricing_config")
data class PricingConfigEntity(
    @PrimaryKey val id: Int = 1,
    val base1Bhk: Double = 2500.0,
    val base2Bhk: Double = 4200.0,
    val base3Bhk: Double = 6500.0,
    val base4Bhk: Double = 9000.0,
    val baseOffice: Double = 7500.0,
    val perKmRate: Double = 28.0,
    val miniTruckCharge: Double = 800.0,
    val pickupTruckCharge: Double = 1400.0,
    val truck14FtCharge: Double = 2600.0,
    val container17FtCharge: Double = 4000.0,
    val packingMaterialCharge: Double = 1200.0,
    val labourPerWorker: Double = 600.0,
    val loadingUnloadingCharge: Double = 1000.0,
    val bikeTransportCharge: Double = 1800.0,
    val carTransportCharge: Double = 4500.0,
    val gstPercent: Double = 5.0
)

@Entity(tableName = "offers")
data class OfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val code: String,
    val title: String,
    val discountPercent: Int,
    val maxDiscount: Double,
    val minOrderAmount: Double = 0.0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val discountType: String = DiscountType.PERCENT.name,
    val fixedAmount: Double = 0.0,
    val expiryDate: String = ""
)

@Entity(tableName = "payments")
data class PaymentRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bookingId: Long,
    val bookingCode: String,
    val customerName: String,
    val amount: Double,
    val method: String,
    val status: String,
    val transactionRef: String = "",
    val recordedAt: Long = System.currentTimeMillis(),
    val refundStatus: String = "NONE",
    val refundAmount: Double = 0.0,
    val refundReason: String = ""
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val description: String,
    val amount: Double,
    val bookingCode: String = "",
    val expenseDate: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bookingId: Long,
    val bookingCode: String,
    val customerId: Long,
    val customerName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis(),
    val adminReply: String = "",
    val repliedAt: Long = 0L,
    val isHidden: Boolean = false
)

@Entity(tableName = "service_areas")
data class ServiceAreaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val cityName: String,
    val stateName: String,
    val pincodePrefix: String = "",
    val isActive: Boolean = true
)

@Entity(tableName = "business_settings")
data class BusinessSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "Apna Packers & Movers",
    val tagline: String = "Safe, Fast & Reliable Relocation Across India",
    val ownerName: String = "Business Owner",
    val supportPhone: String = "+919876543210",
    val whatsappNumber: String = "919876543210",
    val upiId: String = "apnamovers@upi",
    val razorpayPaymentLink: String = "https://razorpay.me/@apnamovers",
    val gstin: String = "07AABCA1234F1Z5",
    val officeAddress: String = "Transport Nagar, Main Highway Road",
    val headquartersCity: String = "Delhi NCR"
)

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val vehicleType: String = VehicleType.PICKUP_8FT.name,
    val capacityLabel: String,
    val registrationNumber: String,
    val basePrice: Double = 1400.0,
    val perKmRate: Double = 28.0,
    val imagePath: String = "",
    val isAvailable: Boolean = true,
    val assignedDriverName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "services_catalog")
data class ServiceCatalogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val description: String,
    val basePrice: Double,
    val distanceChargePerKm: Double = 25.0,
    val extraServiceCharge: Double = 0.0,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val recipientUserId: Long? = null,
    val recipientName: String = "All Customers",
    val bookingCode: String = "",
    val category: String = NotificationCategory.GENERAL.name,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val actorName: String,
    val actorRole: String,
    val actionType: String,
    val details: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_control_config")
data class AppControlConfigEntity(
    @PrimaryKey val id: Int = 1,
    val maintenanceModeEnabled: Boolean = false,
    val maintenanceMessage: String = "We are upgrading our services. Please check back shortly or contact our 24/7 helpline.",
    val acceptNewBookings: Boolean = true,
    val bookingPausedMessage: String = "We are temporarily at full shifting capacity. Please call our helpline or try again shortly.",
    val autoConfirmBookings: Boolean = false,
    val allowCustomerRegistration: Boolean = true,
    val enableOnlinePayments: Boolean = true,
    val enableCodPayments: Boolean = true,
    val enablePromoCoupons: Boolean = true,
    val enableCustomerReviews: Boolean = true,
    val announcementEnabled: Boolean = false,
    val announcementText: String = "",
    val heroHeadlineEn: String = "Stress-Free Shifting",
    val heroHeadlineHi: String = "तनाव-मुक्त शिफ्टिंग",
    val heroSubtitleEn: String = "Instant price estimate, verified movers & live tracking.",
    val heroSubtitleHi: String = "तुरंत मूल्य अनुमान, सत्यापित टीम और लाइव ट्रैकिंग।",
    val minSupportedAppVersion: String = "1.0",
    val forceUpdateNoticeEnabled: Boolean = false,
    val updateNoticeMessage: String = "A newer version of Apna Packers & Movers is available with improved tracking.",
    val updatedAt: Long = System.currentTimeMillis()
)
