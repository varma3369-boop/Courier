package com.example.domain

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder

object IntentHelpers {

    fun openWhatsAppSupport(context: Context, rawPhone: String, message: String) {
        val digits = rawPhone.filter { it.isDigit() }.let {
            if (it.length == 10) "91$it" else it
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = Uri.parse("https://wa.me/$digits?text=$encoded")
        launchViewIntent(context, uri, "Unable to open WhatsApp")
    }

    fun dialPhone(context: Context, phone: String) {
        val clean = phone.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Phone dialer unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    fun openGoogleMapsDirections(context: Context, origin: String, destination: String) {
        val encodedOrigin = URLEncoder.encode(origin, "UTF-8")
        val encodedDest = URLEncoder.encode(destination, "UTF-8")
        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&origin=$encodedOrigin&destination=$encodedDest&travelmode=driving")
        launchViewIntent(context, uri, "Unable to open Google Maps")
    }

    fun openGoogleMapsAddress(context: Context, address: String) {
        val encoded = URLEncoder.encode(address, "UTF-8")
        val uri = Uri.parse("geo:0,0?q=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            launchViewIntent(
                context,
                Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded"),
                "Unable to open Maps"
            )
        }
    }

    fun launchUpiPayment(
        context: Context,
        upiId: String,
        payeeName: String,
        amount: Double,
        transactionNote: String
    ): Boolean {
        val uri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", upiId.trim())
            .appendQueryParameter("pn", payeeName.trim())
            .appendQueryParameter("tn", transactionNote)
            .appendQueryParameter("am", "%.2f".format(amount))
            .appendQueryParameter("cu", "INR")
            .build()
        val intent = Intent(Intent.ACTION_VIEW, uri)
        return try {
            val chooser = Intent.createChooser(intent, "Pay via UPI")
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            Toast.makeText(context, "No UPI app installed on this device. Enter reference manually after payment.", Toast.LENGTH_LONG).show()
            false
        }
    }

    fun launchRazorpayPayment(
        context: Context,
        paymentLink: String,
        amount: Double,
        bookingCode: String
    ): Boolean {
        val base = paymentLink.trim().ifBlank { "https://razorpay.me" }
        val url = if (base.startsWith("http://") || base.startsWith("https://")) base else "https://$base"
        val sep = if (url.contains("?")) "&" else "?"
        val uri = Uri.parse("${url}${sep}amount=${amount.toInt()}&note=${URLEncoder.encode(bookingCode, "UTF-8")}")
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            true
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open Razorpay payment page", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun shareFileUri(context: Context, uri: Uri, mimeType: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, title))
        } catch (_: Exception) {
            Toast.makeText(context, "No app available to share this file", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyPhotoToAppStorage(context: Context, sourceUri: Uri, bookingCode: String): String? {
        return try {
            val dir = File(context.filesDir, "delivery_photos").apply { mkdirs() }
            val destFile = File(dir, "proof_${bookingCode}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    private fun launchViewIntent(context: Context, uri: Uri, errorMsg: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
        }
    }
}
