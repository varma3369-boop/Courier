package com.example.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.ConcurrentHashMap

data class OtpChallenge(
    val phone: String,
    val code: String,
    val expiresAtMillis: Long
)

object OtpService {
    private val random = SecureRandom()
    private val activeChallenges = ConcurrentHashMap<String, OtpChallenge>()
    private const val OTP_TTL_MILLIS = 5 * 60 * 1000L

    fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length > 10 && digits.startsWith("91")) {
            digits.takeLast(10)
        } else {
            digits
        }
    }

    fun isValidIndianMobile(raw: String): Boolean {
        val normalized = normalizePhone(raw)
        return normalized.length == 10 && normalized.first() in '6'..'9'
    }

    fun generateOtp(rawPhone: String): OtpChallenge {
        val phone = normalizePhone(rawPhone)
        val code = (100000 + random.nextInt(900000)).toString()
        val challenge = OtpChallenge(
            phone = phone,
            code = code,
            expiresAtMillis = System.currentTimeMillis() + OTP_TTL_MILLIS
        )
        activeChallenges[phone] = challenge
        return challenge
    }

    fun verifyOtp(rawPhone: String, enteredCode: String): Boolean {
        val phone = normalizePhone(rawPhone)
        val challenge = activeChallenges[phone] ?: return false
        if (System.currentTimeMillis() > challenge.expiresAtMillis) {
            activeChallenges.remove(phone)
            return false
        }
        val matches = challenge.code == enteredCode.trim()
        if (matches) {
            activeChallenges.remove(phone)
        }
        return matches
    }

    fun hashPin(phone: String, pin: String): String {
        val payload = "${normalizePhone(phone)}::apna_movers_v1::${pin.trim()}"
        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
