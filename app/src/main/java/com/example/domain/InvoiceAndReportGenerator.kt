package com.example.domain

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.BusinessSettingsEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.UserAccountEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InvoiceAndReportGenerator {

    fun generateInvoicePdf(
        context: Context,
        booking: BookingEntity,
        settings: BusinessSettingsEntity
    ): Uri {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val headerBg = Paint().apply { color = Color.parseColor("#0A2463") }
        val accentPaint = Paint().apply { color = Color.parseColor("#F97316") }
        val whiteTitle = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val whiteSub = Paint().apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 11f
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 11f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        canvas.drawRect(0f, 0f, 595f, 110f, headerBg)
        canvas.drawRect(0f, 110f, 595f, 116f, accentPaint)
        canvas.drawText(settings.businessName.uppercase(Locale.getDefault()), 36f, 44f, whiteTitle)
        canvas.drawText(settings.tagline, 36f, 65f, whiteSub)
        canvas.drawText("GSTIN: ${settings.gstin}  |  Phone: ${settings.supportPhone}", 36f, 84f, whiteSub)
        canvas.drawText("TAX INVOICE", 435f, 44f, whiteTitle)
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        canvas.drawText("Date: $dateStr", 435f, 66f, whiteSub)
        canvas.drawText("Order: ${booking.bookingCode}", 435f, 84f, whiteSub)

        var y = 148f
        canvas.drawText("BILL TO (CUSTOMER DETAILS)", 36f, y, headingPaint)
        y += 20f
        canvas.drawText("Name: ${booking.customerName}", 36f, y, bodyPaint)
        canvas.drawText("Phone: +91 ${booking.customerPhone}", 320f, y, bodyPaint)
        y += 18f
        canvas.drawText("Pickup: ${booking.pickupLocation}", 36f, y, bodyPaint)
        y += 18f
        canvas.drawText("Drop: ${booking.dropLocation}", 36f, y, bodyPaint)
        y += 18f
        canvas.drawText("Shifting Schedule: ${booking.shiftingDate} at ${booking.shiftingTime}", 36f, y, bodyPaint)

        y += 22f
        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 26f

        canvas.drawText("SERVICE SUMMARY", 36f, y, headingPaint)
        y += 22f
        canvas.drawText("Property Size: ${booking.houseSize}", 36f, y, bodyPaint)
        canvas.drawText("Vehicle: ${booking.vehicleType}", 320f, y, bodyPaint)
        y += 18f
        canvas.drawText("Distance: ${booking.distanceKm} km", 36f, y, bodyPaint)
        canvas.drawText("Workers Assigned: ${booking.workerCount}", 320f, y, bodyPaint)
        y += 18f
        canvas.drawText("Services: ${booking.servicesCsv.replace(",", ", ")}", 36f, y, bodyPaint)
        if (booking.assignedDriverName.isNotBlank()) {
            y += 18f
            canvas.drawText(
                "Driver / Team: ${booking.assignedDriverName} (${booking.assignedDriverPhone}) - ${booking.assignedVehicleNumber}",
                36f,
                y,
                bodyPaint
            )
        }

        y += 26f
        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 26f

        canvas.drawText("BILLING & PAYMENT BREAKDOWN", 36f, y, headingPaint)
        y += 24f
        val effectiveTotal = if (booking.finalPrice > 0.0) booking.finalPrice else booking.estimatedPrice

        fun drawRow(label: String, value: String, bold: Boolean = false) {
            val p = if (bold) headingPaint else bodyPaint
            canvas.drawText(label, 36f, y, p)
            canvas.drawText(value, 430f, y, p)
            y += 20f
        }

        drawRow("Estimated Moving Charges", PricingEngine.formatInr(booking.estimatedPrice))
        if (booking.discountAmount > 0.0) {
            drawRow("Promo Discount (${booking.promoCode})", "-${PricingEngine.formatInr(booking.discountAmount)}")
        }
        drawRow(
            if (booking.priceConfirmedByAdmin) "Confirmed Final Price (incl. GST)" else "Estimated Total (Subject to Confirmation)",
            PricingEngine.formatInr(effectiveTotal),
            bold = true
        )
        y += 8f
        drawRow("Payment Method", booking.paymentMethod)
        drawRow("Payment Status", booking.paymentStatus)
        if (booking.paymentReference.isNotBlank()) {
            drawRow("Transaction Ref", booking.paymentReference)
        }
        drawRow("Booking Status", booking.bookingStatus)

        y += 30f
        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 24f
        canvas.drawText("Company Office: ${settings.officeAddress}, ${settings.headquartersCity}", 36f, y, bodyPaint)
        y += 18f
        canvas.drawText("UPI ID: ${settings.upiId}  |  WhatsApp Support: +${settings.whatsappNumber}", 36f, y, bodyPaint)
        y += 24f
        canvas.drawText("Thank you for choosing ${settings.businessName}!", 36f, y, headingPaint)

        pdfDocument.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "Invoice_${booking.bookingCode}.pdf")
        FileOutputStream(file).use { out -> pdfDocument.writeTo(out) }
        pdfDocument.close()

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun generateExecutiveAnalyticsPdf(
        context: Context,
        periodLabel: String,
        bookings: List<BookingEntity>,
        payments: List<PaymentRecordEntity>,
        expenses: List<ExpenseEntity>,
        customers: List<UserAccountEntity>,
        drivers: List<UserAccountEntity>,
        settings: BusinessSettingsEntity
    ): Uri {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val headerBg = Paint().apply { color = Color.parseColor("#0A2463") }
        val whiteTitle = Paint().apply {
            color = Color.WHITE; textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true
        }
        val whiteSub = Paint().apply { color = Color.parseColor("#BFDBFE"); textSize = 11f; isAntiAlias = true }
        val hPaint = Paint().apply {
            color = Color.parseColor("#0A2463"); textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true
        }
        val bPaint = Paint().apply { color = Color.parseColor("#1E293B"); textSize = 10.5f; isAntiAlias = true }
        val linePaint = Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 1f }

        canvas.drawRect(0f, 0f, 595f, 92f, headerBg)
        canvas.drawText("${settings.businessName} — EXECUTIVE REPORT", 32f, 40f, whiteTitle)
        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("Period: $periodLabel   |   Generated: $nowStr", 32f, 64f, whiteSub)

        val revenue = payments
            .filter { it.status == PaymentStatus.PAID.name || it.status == PaymentStatus.PARTIAL.name }
            .sumOf { it.amount - it.refundAmount }
        val expTotal = expenses.sumOf { it.amount }
        val netProfit = revenue - expTotal
        val completed = bookings.count { it.bookingStatus == BookingStatus.DELIVERED.name }
        val cancelled = bookings.count {
            it.bookingStatus == BookingStatus.CANCELLED.name || it.bookingStatus == BookingStatus.REJECTED.name
        }

        var y = 124f
        canvas.drawText("1. KEY PERFORMANCE SUMMARY", 32f, y, hPaint)
        y += 22f
        canvas.drawText("Total Bookings: ${bookings.size}    |    Completed: $completed    |    Cancelled/Rejected: $cancelled", 32f, y, bPaint)
        y += 18f
        canvas.drawText("Registered Customers: ${customers.size}    |    Drivers & Moving Staff: ${drivers.size}", 32f, y, bPaint)
        y += 18f
        canvas.drawText("Net Collected Revenue: ${PricingEngine.formatInr(revenue)}    |    Total Expenses: ${PricingEngine.formatInr(expTotal)}", 32f, y, bPaint)
        y += 18f
        canvas.drawText("Net Business Profit: ${PricingEngine.formatInr(netProfit)}", 32f, y, hPaint)

        y += 22f
        canvas.drawLine(32f, y, 563f, y, linePaint)
        y += 24f

        canvas.drawText("2. MOST POPULAR SERVICES", 32f, y, hPaint)
        y += 20f
        val serviceCounts = bookings
            .flatMap { it.servicesCsv.split(",").map(String::trim).filter(String::isNotBlank) }
            .groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }.take(6)

        if (serviceCounts.isEmpty()) {
            canvas.drawText("No service bookings recorded in this period.", 32f, y, bPaint)
            y += 18f
        } else {
            serviceCounts.forEach { (svc, count) ->
                canvas.drawText("• $svc", 36f, y, bPaint)
                canvas.drawText("$count orders", 360f, y, bPaint)
                y += 17f
            }
        }

        y += 14f
        canvas.drawLine(32f, y, 563f, y, linePaint)
        y += 24f

        canvas.drawText("3. DRIVER PERFORMANCE", 32f, y, hPaint)
        y += 20f
        if (drivers.isEmpty()) {
            canvas.drawText("No drivers registered.", 32f, y, bPaint)
            y += 18f
        } else {
            drivers.take(8).forEach { drv ->
                val drvJobs = bookings.filter { it.assignedDriverId == drv.id }
                val drvDone = drvJobs.count { it.bookingStatus == BookingStatus.DELIVERED.name }
                val drvVal = drvJobs.filter { it.bookingStatus == BookingStatus.DELIVERED.name }
                    .sumOf { if (it.finalPrice > 0) it.finalPrice else it.estimatedPrice }
                canvas.drawText("${drv.fullName} (${drv.vehicleNumber})", 36f, y, bPaint)
                canvas.drawText("${drvJobs.size} assigned / $drvDone done / ${PricingEngine.formatInr(drvVal)}", 280f, y, bPaint)
                y += 17f
            }
        }

        y += 14f
        canvas.drawLine(32f, y, 563f, y, linePaint)
        y += 24f

        canvas.drawText("4. RECENT BOOKINGS (TOP 12)", 32f, y, hPaint)
        y += 20f
        bookings.take(12).forEach { b ->
            if (y < 805f) {
                val amt = if (b.finalPrice > 0) b.finalPrice else b.estimatedPrice
                canvas.drawText("${b.bookingCode} | ${b.customerName} | ${b.shiftingDate}", 36f, y, bPaint)
                canvas.drawText("${b.bookingStatus} | ${PricingEngine.formatInr(amt)}", 360f, y, bPaint)
                y += 16f
            }
        }

        pdfDocument.finishPage(page)
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
        val file = File(exportDir, "ApnaMovers_Analytics_${periodLabel}_$stamp.pdf")
        FileOutputStream(file).use { pdfDocument.writeTo(it) }
        pdfDocument.close()

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /**
     * Generates a genuine multi-worksheet Excel XML (.xls SpreadsheetML) workbook containing
     * Summary, Bookings, Payments, and Driver Performance sheets.
     */
    fun generateExcelWorkbookReport(
        context: Context,
        periodLabel: String,
        bookings: List<BookingEntity>,
        payments: List<PaymentRecordEntity>,
        expenses: List<ExpenseEntity>,
        drivers: List<UserAccountEntity>
    ): Uri {
        fun xmlEsc(v: String): String = v
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

        fun rowXml(cells: List<String>): String = buildString {
            append("<Row>")
            cells.forEach { c ->
                append("<Cell><Data ss:Type=\"String\">${xmlEsc(c)}</Data></Cell>")
            }
            append("</Row>\n")
        }

        val revenue = payments
            .filter { it.status == PaymentStatus.PAID.name || it.status == PaymentStatus.PARTIAL.name }
            .sumOf { it.amount - it.refundAmount }
        val totalExp = expenses.sumOf { it.amount }

        val workbook = buildString {
            append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
            append("<?mso-application progid=\"Excel.Sheet\"?>\n")
            append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n")

            // Sheet 1: Summary
            append("<Worksheet ss:Name=\"Summary\"><Table>\n")
            append(rowXml(listOf("Apna Packers & Movers Report", periodLabel)))
            append(rowXml(listOf("Metric", "Value")))
            append(rowXml(listOf("Total Bookings", bookings.size.toString())))
            append(rowXml(listOf("Completed Bookings", bookings.count { it.bookingStatus == BookingStatus.DELIVERED.name }.toString())))
            append(rowXml(listOf("Net Revenue (INR)", revenue.toInt().toString())))
            append(rowXml(listOf("Total Expenses (INR)", totalExp.toInt().toString())))
            append(rowXml(listOf("Net Profit (INR)", (revenue - totalExp).toInt().toString())))
            append("</Table></Worksheet>\n")

            // Sheet 2: Bookings
            append("<Worksheet ss:Name=\"Bookings\"><Table>\n")
            append(rowXml(listOf("Code", "Customer", "Phone", "Pickup", "Drop", "Date", "Size", "Vehicle", "Estimated", "Final", "Status", "Payment", "Driver")))
            bookings.forEach { b ->
                val finalAmt = if (b.finalPrice > 0) b.finalPrice else b.estimatedPrice
                append(
                    rowXml(
                        listOf(
                            b.bookingCode, b.customerName, b.customerPhone, b.pickupLocation, b.dropLocation,
                            b.shiftingDate, b.houseSize, b.vehicleType, b.estimatedPrice.toInt().toString(),
                            finalAmt.toInt().toString(), b.bookingStatus, "${b.paymentMethod} (${b.paymentStatus})",
                            b.assignedDriverName
                        )
                    )
                )
            }
            append("</Table></Worksheet>\n")

            // Sheet 3: Payments
            append("<Worksheet ss:Name=\"Payments\"><Table>\n")
            append(rowXml(listOf("Booking Code", "Customer", "Amount (INR)", "Method", "Status", "Reference", "Refund Status", "Refund Amount")))
            payments.forEach { p ->
                append(
                    rowXml(
                        listOf(
                            p.bookingCode, p.customerName, p.amount.toInt().toString(), p.method,
                            p.status, p.transactionRef, p.refundStatus, p.refundAmount.toInt().toString()
                        )
                    )
                )
            }
            append("</Table></Worksheet>\n")

            // Sheet 4: Driver Performance
            append("<Worksheet ss:Name=\"Drivers\"><Table>\n")
            append(rowXml(listOf("Driver Name", "Phone", "Vehicle", "City", "Assigned Jobs", "Completed Jobs", "Completed Value (INR)")))
            drivers.forEach { d ->
                val assigned = bookings.filter { it.assignedDriverId == d.id }
                val done = assigned.filter { it.bookingStatus == BookingStatus.DELIVERED.name }
                val totalVal = done.sumOf { if (it.finalPrice > 0) it.finalPrice else it.estimatedPrice }
                append(
                    rowXml(
                        listOf(
                            d.fullName, d.phone, d.vehicleNumber, d.city,
                            assigned.size.toString(), done.size.toString(), totalVal.toInt().toString()
                        )
                    )
                )
            }
            append("</Table></Worksheet>\n")
            append("</Workbook>")
        }

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
        val file = File(exportDir, "ApnaMovers_${periodLabel}_$stamp.xls")
        file.writeText(workbook, Charsets.UTF_8)

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun generateBookingReportCsv(
        context: Context,
        bookings: List<BookingEntity>,
        payments: List<PaymentRecordEntity>,
        expenses: List<ExpenseEntity>
    ): Uri {
        val sb = StringBuilder()
        sb.appendLine("BOOKING & PAYMENT REPORT - APNA PACKERS & MOVERS")
        sb.appendLine("Generated At,${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())}")
        sb.appendLine()
        sb.appendLine("Booking Code,Customer,Phone,Pickup,Drop,Date,House Size,Distance(km),Estimated(INR),Final(INR),Status,Payment Method,Payment Status,Driver")
        bookings.forEach { b ->
            fun esc(s: String) = "\"${s.replace("\"", "\"\"")}\""
            val finalVal = if (b.finalPrice > 0) b.finalPrice else b.estimatedPrice
            sb.appendLine(
                listOf(
                    esc(b.bookingCode), esc(b.customerName), esc(b.customerPhone),
                    esc(b.pickupLocation), esc(b.dropLocation), esc(b.shiftingDate),
                    esc(b.houseSize), b.distanceKm.toString(), b.estimatedPrice.toInt().toString(),
                    finalVal.toInt().toString(), esc(b.bookingStatus), esc(b.paymentMethod),
                    esc(b.paymentStatus), esc(b.assignedDriverName)
                ).joinToString(",")
            )
        }

        val totalRevenue = payments
            .filter { it.status == PaymentStatus.PAID.name || it.status == PaymentStatus.PARTIAL.name }
            .sumOf { it.amount - it.refundAmount }
        val totalExpenses = expenses.sumOf { it.amount }
        sb.appendLine()
        sb.appendLine("Total Bookings,${bookings.size}")
        sb.appendLine("Net Collected Revenue (INR),${totalRevenue.toInt()}")
        sb.appendLine("Total Expenses (INR),${totalExpenses.toInt()}")
        sb.appendLine("Net Profit (INR),${(totalRevenue - totalExpenses).toInt()}")

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
        val file = File(exportDir, "ApnaMovers_Report_$stamp.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
