package com.example

import com.example.data.local.DiscountType
import com.example.data.local.HouseSize
import com.example.data.local.OfferEntity
import com.example.data.local.PricingConfigEntity
import com.example.data.local.ShiftingService
import com.example.data.local.VehicleType
import com.example.domain.OtpService
import com.example.domain.PriceEstimateInput
import com.example.domain.PricingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun pricingEngineCalculatesItemizedQuoteAndPromoDiscount() {
        val config = PricingConfigEntity()
        val offer = OfferEntity(
            code = "MOVE10",
            title = "10% off",
            discountPercent = 10,
            maxDiscount = 1000.0,
            minOrderAmount = 2000.0,
            isActive = true
        )
        val result = PricingEngine.calculate(
            config = config,
            input = PriceEstimateInput(
                houseSize = HouseSize.BHK_2,
                distanceKm = 20,
                vehicleType = VehicleType.PICKUP_8FT,
                workerCount = 3,
                selectedServices = setOf(ShiftingService.HOUSEHOLD, ShiftingService.BIKE_TRANSPORT),
                includePacking = true,
                includeLoading = true,
                appliedOffer = offer
            )
        )
        assertEquals(config.base2Bhk, result.baseRoomCharge, 0.01)
        assertEquals(20 * config.perKmRate, result.distanceCharge, 0.01)
        assertEquals(config.bikeTransportCharge, result.extraServicesCharge, 0.01)
        assertTrue(result.discountAmount > 0.0 && result.discountAmount <= 1000.0)
        assertTrue(result.totalEstimatedPrice > 0.0)
        assertEquals("₹12,500", PricingEngine.formatInr(12500.0))
        assertEquals("₹1,25,000", PricingEngine.formatInr(125000.0))
    }

    @Test
    fun pricingEngineSupportsFixedDiscountAndExpiryChecks() {
        val config = PricingConfigEntity()
        val fixedOffer = OfferEntity(
            code = "FLAT750",
            title = "Flat 750 off",
            discountPercent = 0,
            maxDiscount = 0.0,
            discountType = DiscountType.FIXED.name,
            fixedAmount = 750.0,
            minOrderAmount = 2000.0,
            expiryDate = "2099-12-31",
            isActive = true
        )
        val expiredOffer = fixedOffer.copy(expiryDate = "2020-01-01")
        val input = PriceEstimateInput(
            houseSize = HouseSize.BHK_2,
            distanceKm = 15,
            vehicleType = VehicleType.PICKUP_8FT,
            workerCount = 3,
            selectedServices = setOf(ShiftingService.HOUSEHOLD),
            includePacking = true,
            includeLoading = true,
            appliedOffer = fixedOffer
        )
        val activeQuote = PricingEngine.calculate(config, input)
        val expiredQuote = PricingEngine.calculate(config, input.copy(appliedOffer = expiredOffer))

        assertEquals(750.0, activeQuote.discountAmount, 0.01)
        assertEquals(0.0, expiredQuote.discountAmount, 0.01)
        assertFalse(PricingEngine.isOfferExpired("2099-12-31"))
        assertTrue(PricingEngine.isOfferExpired("2020-01-01"))
    }

    @Test
    fun otpServiceGeneratesAndVerifiesSixDigitCode() {
        assertTrue(OtpService.isValidIndianMobile("9876543210"))
        assertFalse(OtpService.isValidIndianMobile("12345"))
        val challenge = OtpService.generateOtp("9876543210")
        assertEquals(6, challenge.code.length)
        assertFalse(OtpService.verifyOtp("9876543210", "000000"))
        assertTrue(OtpService.verifyOtp("9876543210", challenge.code))
        assertFalse(OtpService.verifyOtp("9876543210", challenge.code))
    }
}
