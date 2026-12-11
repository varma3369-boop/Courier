package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        BookingEntity::class,
        PricingConfigEntity::class,
        OfferEntity::class,
        PaymentRecordEntity::class,
        ExpenseEntity::class,
        ReviewEntity::class,
        ServiceAreaEntity::class,
        BusinessSettingsEntity::class,
        VehicleEntity::class,
        ServiceCatalogEntity::class,
        NotificationEntity::class,
        ActivityLogEntity::class,
        AppControlConfigEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun moversDao(): MoversDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN photoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN adminTier TEXT NOT NULL DEFAULT 'SUPER_ADMIN'")
                db.execSQL("ALTER TABLE users ADD COLUMN adminPermissionsCsv TEXT NOT NULL DEFAULT 'ALL'")
                db.execSQL("ALTER TABLE users ADD COLUMN isBlocked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE users ADD COLUMN driverAvailable INTEGER NOT NULL DEFAULT 1")

                db.execSQL("ALTER TABLE offers ADD COLUMN discountType TEXT NOT NULL DEFAULT 'PERCENT'")
                db.execSQL("ALTER TABLE offers ADD COLUMN fixedAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE offers ADD COLUMN expiryDate TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE payments ADD COLUMN refundStatus TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE payments ADD COLUMN refundAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE payments ADD COLUMN refundReason TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE reviews ADD COLUMN adminReply TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE reviews ADD COLUMN repliedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE reviews ADD COLUMN isHidden INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS vehicles (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        vehicleType TEXT NOT NULL,
                        capacityLabel TEXT NOT NULL,
                        registrationNumber TEXT NOT NULL,
                        basePrice REAL NOT NULL,
                        perKmRate REAL NOT NULL,
                        imagePath TEXT NOT NULL,
                        isAvailable INTEGER NOT NULL,
                        assignedDriverName TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS services_catalog (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        description TEXT NOT NULL,
                        basePrice REAL NOT NULL,
                        distanceChargePerKm REAL NOT NULL,
                        extraServiceCharge REAL NOT NULL,
                        isActive INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notifications (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        recipientUserId INTEGER,
                        recipientName TEXT NOT NULL,
                        bookingCode TEXT NOT NULL,
                        category TEXT NOT NULL,
                        title TEXT NOT NULL,
                        message TEXT NOT NULL,
                        isRead INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS activity_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        actorName TEXT NOT NULL,
                        actorRole TEXT NOT NULL,
                        actionType TEXT NOT NULL,
                        details TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS app_control_config (
                        id INTEGER PRIMARY KEY NOT NULL,
                        maintenanceModeEnabled INTEGER NOT NULL DEFAULT 0,
                        maintenanceMessage TEXT NOT NULL DEFAULT 'We are upgrading our services. Please check back shortly or contact our 24/7 helpline.',
                        allowCustomerRegistration INTEGER NOT NULL DEFAULT 1,
                        enableOnlinePayments INTEGER NOT NULL DEFAULT 1,
                        enableCodPayments INTEGER NOT NULL DEFAULT 1,
                        enablePromoCoupons INTEGER NOT NULL DEFAULT 1,
                        enableCustomerReviews INTEGER NOT NULL DEFAULT 1,
                        announcementEnabled INTEGER NOT NULL DEFAULT 0,
                        announcementText TEXT NOT NULL DEFAULT '',
                        heroHeadlineEn TEXT NOT NULL DEFAULT 'Stress-Free Shifting',
                        heroHeadlineHi TEXT NOT NULL DEFAULT 'तनाव-मुक्त शिफ्टिंग',
                        heroSubtitleEn TEXT NOT NULL DEFAULT 'Instant price estimate, verified movers & live tracking.',
                        heroSubtitleHi TEXT NOT NULL DEFAULT 'तुरंत मूल्य अनुमान, सत्यापित टीम और लाइव ट्रैकिंग।',
                        minSupportedAppVersion TEXT NOT NULL DEFAULT '1.0',
                        forceUpdateNoticeEnabled INTEGER NOT NULL DEFAULT 0,
                        updateNoticeMessage TEXT NOT NULL DEFAULT 'A newer version of Apna Packers & Movers is available with improved tracking.',
                        updatedAt INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_control_config ADD COLUMN acceptNewBookings INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE app_control_config ADD COLUMN bookingPausedMessage TEXT NOT NULL DEFAULT 'We are temporarily at full shifting capacity. Please call our helpline or try again shortly.'")
                db.execSQL("ALTER TABLE app_control_config ADD COLUMN autoConfirmBookings INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "apna_packers_movers.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
