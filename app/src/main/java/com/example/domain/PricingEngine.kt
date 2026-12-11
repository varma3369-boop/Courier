package com.example.domain

import com.example.data.local.DiscountType
import com.example.data.local.HouseSize
import com.example.data.local.OfferEntity
import com.example.data.local.PricingConfigEntity
import com.example.data.local.ShiftingService
import com.example.data.local.VehicleType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

data class PriceEstimateInput(
    val houseSize: HouseSize,
    val distanceKm: Int,
    val vehicleType: VehicleType,
    val workerCount: Int,
    val selectedServices: Set<ShiftingService>,
    val includePacking: Boolean,
    val includeLoading: Boolean,
    val appliedOffer: OfferEntity? = null
)

data class PriceBreakdown(
    val baseRoomCharge: Double,
    val distanceCharge: Double,
    val vehicleCharge: Double,
    val packingCharge: Double,
    val labourCharge: Double,
    val loadingUnloadingCharge: Double,
    val extraServicesCharge: Double,
    val subtotal: Double,
    val discountAmount: Double,
    val gstAmount: Double,
    val totalEstimatedPrice: Double
)

object PricingEngine {
    fun isOfferExpired(expiryDate: String): Boolean {
        val trimmed = expiryDate.trim()
        if (trimmed.isBlank()) return false
        val patterns = listOf("dd MMM yyyy", "yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy")
        for (pattern in patterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.ENGLISH).apply { isLenient = false }
                val exp = sdf.parse(trimmed) ?: continue
                // Expired if end of expiry day has passed
                return exp.time + 86_400_000L < System.currentTimeMillis()
            } catch (_: Exception) {
                // Try next supported format
            }
        }
        return false
    }

    fun calculate(config: PricingConfigEntity, input: PriceEstimateInput): PriceBreakdown {
        val safeKm = input.distanceKm.coerceAtLeast(1)
        val safeWorkers = input.workerCount.coerceIn(1, 15)

        val baseRoomCharge = when (input.houseSize) {
            HouseSize.BHK_1 -> config.base1Bhk
            HouseSize.BHK_2 -> config.base2Bhk
            HouseSize.BHK_3 -> config.base3Bhk
            HouseSize.BHK_4 -> config.base4Bhk
            HouseSize.OFFICE -> config.baseOffice
        }

        val distanceCharge = safeKm * config.perKmRate

        val vehicleCharge = when (input.vehicleType) {
            VehicleType.MINI_TRUCK -> config.miniTruckCharge
            VehicleType.PICKUP_8FT -> config.pickupTruckCharge
            VehicleType.TRUCK_14FT -> config.truck14FtCharge
            VehicleType.CONTAINER_17FT -> config.container17FtCharge
        }

        val packingSelected = input.includePacking || ShiftingService.PACKING_UNPACKING in input.selectedServices
        val loadingSelected = input.includeLoading || ShiftingService.LOADING_UNLOADING in input.selectedServices

        val roomMultiplier = when (input.houseSize) {
            HouseSize.BHK_1 -> 1.0
            HouseSize.BHK_2 -> 1.4
            HouseSize.BHK_3 -> 1.9
            HouseSize.BHK_4 -> 2.4
            HouseSize.OFFICE -> 2.0
        }

        val packingCharge = if (packingSelected) (config.packingMaterialCharge * roomMultiplier).roundToInt().toDouble() else 0.0
        val labourCharge = safeWorkers * config.labourPerWorker
        val loadingUnloadingCharge = if (loadingSelected) config.loadingUnloadingCharge else 0.0

        var extraServicesCharge = 0.0
        if (ShiftingService.BIKE_TRANSPORT in input.selectedServices) {
            extraServicesCharge += config.bikeTransportCharge
        }
        if (ShiftingService.CAR_TRANSPORT in input.selectedServices) {
            extraServicesCharge += config.carTransportCharge
        }

        val subtotal = baseRoomCharge + distanceCharge + vehicleCharge +
            packingCharge + labourCharge + loadingUnloadingCharge + extraServicesCharge

        val discountAmount = input.appliedOffer?.let { offer ->
            if (offer.isActive && !isOfferExpired(offer.expiryDate) && subtotal >= offer.minOrderAmount) {
                val rawDiscount = if (offer.discountType == DiscountType.FIXED.name) {
                    offer.fixedAmount
                } else {
                    subtotal * (offer.discountPercent / 100.0)
                }
                val cap = if (offer.maxDiscount > 0.0) offer.maxDiscount else rawDiscount
                min(min(rawDiscount, cap), subtotal).roundToInt().toDouble()
            } else 0.0
        } ?: 0.0

        val taxableAmount = (subtotal - discountAmount).coerceAtLeast(0.0)
        val gstAmount = (taxableAmount * (config.gstPercent / 100.0)).roundToInt().toDouble()
        val totalEstimatedPrice = (taxableAmount + gstAmount).roundToInt().toDouble()

        return PriceBreakdown(
            baseRoomCharge = baseRoomCharge,
            distanceCharge = distanceCharge,
            vehicleCharge = vehicleCharge,
            packingCharge = packingCharge,
            labourCharge = labourCharge,
            loadingUnloadingCharge = loadingUnloadingCharge,
            extraServicesCharge = extraServicesCharge,
            subtotal = subtotal,
            discountAmount = discountAmount,
            gstAmount = gstAmount,
            totalEstimatedPrice = totalEstimatedPrice
        )
    }

    fun formatInr(amount: Double): String {
        val rounded = amount.roundToInt()
        val isNegative = rounded < 0
        val digits = kotlin.math.abs(rounded).toString()
        val formatted = if (digits.length <= 3) {
            digits
        } else {
            val lastThree = digits.takeLast(3)
            val rest = digits.dropLast(3)
            val groupedRest = rest.reversed().chunked(2).joinToString(",").reversed()
            "$groupedRest,$lastThree"
        }
        return if (isNegative) "-₹$formatted" else "₹$formatted"
    }
}
