package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FiberNew
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.data.local.BookingStatus
import com.example.data.local.ExpenseEntity
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.PaymentStatus
import com.example.data.local.UserAccountEntity
import com.example.data.prefs.AppLanguage
import com.example.domain.PricingEngine
import com.example.domain.t
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.MetricStatCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.IndigoTransit
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseDanger
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SafetyOrange
import com.example.ui.theme.SkyBlueTint
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.WarmOrangeTint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ChartTimeframe(val labelEn: String, val labelHi: String) {
    DAILY("Daily", "दैनिक"),
    WEEKLY("Weekly", "साप्ताहिक"),
    MONTHLY("Monthly", "मासिक")
}

private data class ChartPoint(
    val label: String,
    val bookingsCount: Int,
    val revenueAmount: Double
)

private data class KpiSpec(
    val title: String,
    val value: String,
    val icon: ImageVector,
    val accent: Color,
    val container: Color
)

@Composable
fun AdminOverviewModule(
    bookings: List<BookingEntity>,
    payments: List<PaymentRecordEntity>,
    expenses: List<ExpenseEntity>,
    customers: List<UserAccountEntity>,
    drivers: List<UserAccountEntity>,
    language: AppLanguage,
    isWideScreen: Boolean,
    onJumpToBookings: () -> Unit,
    onJumpToReports: () -> Unit
) {
    var timeframe by remember { mutableStateOf(ChartTimeframe.DAILY) }
    var selectedBookingBarIdx by remember(timeframe) { mutableIntStateOf(-1) }
    var selectedRevenueBarIdx by remember(timeframe) { mutableIntStateOf(-1) }

    val nowCal = remember { Calendar.getInstance() }
    val monthStartMillis = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val last24hMillis = remember { System.currentTimeMillis() - 86_400_000L }

    // 11 Live KPIs from Real DB
    val totalBookings = bookings.size
    val newBookingRequests = bookings.count { it.bookingStatus == BookingStatus.PENDING.name && it.createdAt >= last24hMillis }
    val pendingBookings = bookings.count { it.bookingStatus == BookingStatus.PENDING.name }
    val confirmedBookings = bookings.count { it.bookingStatus == BookingStatus.CONFIRMED.name }
    val ongoingMoves = bookings.count {
        it.bookingStatus in listOf(
            BookingStatus.ASSIGNED.name,
            BookingStatus.DRIVER_ACCEPTED.name,
            BookingStatus.PICKUP_COMPLETED.name,
            BookingStatus.IN_TRANSIT.name
        )
    }
    val completedBookings = bookings.count { it.bookingStatus == BookingStatus.DELIVERED.name }
    val cancelledBookings = bookings.count {
        it.bookingStatus == BookingStatus.CANCELLED.name || it.bookingStatus == BookingStatus.REJECTED.name
    }

    val validPayments = payments.filter { it.status == PaymentStatus.PAID.name || it.status == PaymentStatus.PARTIAL.name }
    val totalRevenue = validPayments.sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
    val monthlyRevenue = validPayments
        .filter { it.recordedAt >= monthStartMillis }
        .sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
    val totalExpenses = expenses.sumOf { it.amount }
    val netProfit = totalRevenue - totalExpenses

    val chartData = remember(bookings, payments, timeframe) {
        buildTimeframeSeries(bookings, validPayments, timeframe, nowCal)
    }

    val kpis = listOf(
        KpiSpec(language.t("Total Bookings", "कुल बुकिंग"), "$totalBookings", Icons.Default.Receipt, RoyalBlue, SkyBlueTint),
        KpiSpec(language.t("New Requests (24h)", "नए अनुरोध"), "$newBookingRequests", Icons.Default.FiberNew, SafetyOrange, WarmOrangeTint),
        KpiSpec(language.t("Pending Bookings", "लंबित बुकिंग"), "$pendingBookings", Icons.Default.HourglassTop, AmberPending, AmberContainer),
        KpiSpec(language.t("Confirmed Bookings", "कन्फर्म बुकिंग"), "$confirmedBookings", Icons.Default.Verified, RoyalBlue, SkyBlueTint),
        KpiSpec(language.t("Ongoing Moves", "चल रही शिफ्टिंग"), "$ongoingMoves", Icons.Default.LocalShipping, IndigoTransit, IndigoContainer),
        KpiSpec(language.t("Completed Bookings", "पूर्ण बुकिंग"), "$completedBookings", Icons.Default.CheckCircle, EmeraldSuccess, EmeraldContainer),
        KpiSpec(language.t("Cancelled Bookings", "रद्द बुकिंग"), "$cancelledBookings", Icons.Default.Cancel, RoseDanger, RoseContainer),
        KpiSpec(language.t("Total Revenue", "कुल राजस्व"), PricingEngine.formatInr(totalRevenue), Icons.Default.AccountBalanceWallet, EmeraldSuccess, EmeraldContainer),
        KpiSpec(language.t("Monthly Revenue", "मासिक राजस्व"), PricingEngine.formatInr(monthlyRevenue), Icons.Default.CalendarMonth, RoyalBlue, SkyBlueTint),
        KpiSpec(language.t("Total Customers", "कुल ग्राहक"), "${customers.size}", Icons.Default.Groups, IndigoTransit, IndigoContainer),
        KpiSpec(language.t("Drivers & Staff", "ड्राइवर व स्टाफ"), "${drivers.size}", Icons.Default.Badge, SafetyOrange, WarmOrangeTint)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Executive Navy Hero Strip
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DeepNavy),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = language.t("Executive Operations Command", "व्यापार संचालन केंद्र"),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = language.t("Live metrics synced directly with Customer & Driver apps", "ग्राहक और ड्राइवर ऐप से लाइव सिंक"),
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.78f)
                        )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = EmeraldSuccess.copy(alpha = 0.2f)) {
                        Text(
                            text = "${language.t("Net Profit", "शुद्ध लाभ")}: ${PricingEngine.formatInr(netProfit)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onJumpToBookings,
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("overview_manage_bookings_btn")
                    ) {
                        Text("${language.t("Manage Bookings", "बुकिंग संभालें")} ($pendingBookings)")
                    }
                    OutlinedButton(
                        onClick = onJumpToReports,
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(language.t("Full Analytics", "पूरी रिपोर्ट"), color = PureWhite)
                    }
                }
            }
        }

        // Responsive KPI Grid (4 cols on Tablet/Desktop, 2 cols on Mobile)
        val columns = if (isWideScreen) 4 else 2
        kpis.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { kpi ->
                    MetricStatCard(
                        title = kpi.title,
                        value = kpi.value,
                        icon = kpi.icon,
                        accentColor = kpi.accent,
                        containerColor = kpi.container,
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Interactive Charts Header + Daily/Weekly/Monthly Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = language.t("Bookings & Revenue Trends", "बुकिंग और राजस्व ग्राफ"),
                style = MaterialTheme.typography.titleMedium,
                color = DeepNavy,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChartTimeframe.entries.forEach { tf ->
                    FilterChip(
                        selected = timeframe == tf,
                        onClick = { timeframe = tf },
                        label = { Text(if (language == AppLanguage.HI) tf.labelHi else tf.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepNavy,
                            selectedLabelColor = PureWhite
                        ),
                        modifier = Modifier.testTag("chart_tf_${tf.name.lowercase()}")
                    )
                }
            }
        }

        // Two Interactive Charts Side-by-Side on Wide Screens, Stacked on Mobile
        if (isWideScreen) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                InteractiveBookingsChartCard(
                    points = chartData,
                    selectedIdx = selectedBookingBarIdx,
                    onSelect = { selectedBookingBarIdx = it },
                    language = language,
                    modifier = Modifier.weight(1f)
                )
                InteractiveRevenueChartCard(
                    points = chartData,
                    selectedIdx = selectedRevenueBarIdx,
                    onSelect = { selectedRevenueBarIdx = it },
                    language = language,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            InteractiveBookingsChartCard(
                points = chartData,
                selectedIdx = selectedBookingBarIdx,
                onSelect = { selectedBookingBarIdx = it },
                language = language,
                modifier = Modifier.fillMaxWidth()
            )
            InteractiveRevenueChartCard(
                points = chartData,
                selectedIdx = selectedRevenueBarIdx,
                onSelect = { selectedRevenueBarIdx = it },
                language = language,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Recent Bookings Quick Table
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = language.t("Recent Booking Requests", "हाल की बुकिंग"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = language.t("View All →", "सभी देखें →"),
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalBlue,
                        modifier = Modifier.clickable(onClick = onJumpToBookings)
                    )
                }

                if (bookings.isEmpty()) {
                    Text(
                        text = language.t(
                            "No bookings yet. All bookings placed in the Customer App will appear here live with zero dummy data.",
                            "अभी कोई बुकिंग नहीं है। ग्राहक ऐप में की गई सभी बुकिंग यहाँ लाइव दिखाई देंगी।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    bookings.take(5).forEachIndexed { idx, b ->
                        if (idx > 0) HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                        val price = if (b.finalPrice > 0) b.finalPrice else b.estimatedPrice
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onJumpToBookings)
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${b.bookingCode} • ${b.customerName}", style = MaterialTheme.typography.titleSmall, color = DeepNavy)
                                Text("${b.shiftingDate} • ${b.pickupCity} → ${b.dropCity}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(PricingEngine.formatInr(price), style = MaterialTheme.typography.titleSmall, color = SafetyOrange, fontWeight = FontWeight.Bold)
                                BookingStatusBadge(b.bookingStatus, language)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveBookingsChartCard(
    points: List<ChartPoint>,
    selectedIdx: Int,
    onSelect: (Int) -> Unit,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val maxCount = (points.maxOfOrNull { it.bookingsCount } ?: 0).coerceAtLeast(1)
    val selected = points.getOrNull(selectedIdx)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = language.t("Bookings Volume", "बुकिंग संख्या"),
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (selected != null) "${selected.label}: ${selected.bookingsCount}" else "${points.sumOf { it.bookingsCount }} total",
                    style = MaterialTheme.typography.labelMedium,
                    color = RoyalBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = points.size.coerceAtLeast(1)
                    val slotW = size.width / count
                    val barW = (slotW * 0.56f).coerceAtMost(42.dp.toPx())
                    val topPad = 14.dp.toPx()
                    val chartH = size.height - topPad - 8.dp.toPx()

                    // Subtle horizontal grid lines
                    for (i in 0..3) {
                        val y = topPad + (chartH / 3f) * i
                        drawLine(
                            color = Color(0xFFE2E8F0),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    points.forEachIndexed { idx, pt ->
                        val ratio = pt.bookingsCount.toFloat() / maxCount.toFloat()
                        val h = (chartH * ratio).coerceAtLeast(if (pt.bookingsCount > 0) 6.dp.toPx() else 2.dp.toPx())
                        val left = idx * slotW + (slotW - barW) / 2f
                        val top = topPad + (chartH - h)
                        val isSel = idx == selectedIdx
                        drawRoundRect(
                            color = if (isSel) SafetyOrange else RoyalBlue,
                            topLeft = Offset(left, top),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                points.forEachIndexed { idx, pt ->
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (idx == selectedIdx) SafetyOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelect(if (selectedIdx == idx) -1 else idx) }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractiveRevenueChartCard(
    points: List<ChartPoint>,
    selectedIdx: Int,
    onSelect: (Int) -> Unit,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val maxRev = (points.maxOfOrNull { it.revenueAmount } ?: 0.0).coerceAtLeast(100.0)
    val selected = points.getOrNull(selectedIdx)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = language.t("Revenue Trend (₹)", "राजस्व ग्राफ (₹)"),
                    style = MaterialTheme.typography.titleSmall,
                    color = DeepNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (selected != null) "${selected.label}: ${PricingEngine.formatInr(selected.revenueAmount)}"
                    else PricingEngine.formatInr(points.sumOf { it.revenueAmount }),
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val count = points.size.coerceAtLeast(1)
                    val slotW = size.width / count
                    val topPad = 16.dp.toPx()
                    val chartH = size.height - topPad - 10.dp.toPx()

                    for (i in 0..3) {
                        val y = topPad + (chartH / 3f) * i
                        drawLine(
                            color = Color(0xFFE2E8F0),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val coords = points.mapIndexed { idx, pt ->
                        val ratio = (pt.revenueAmount / maxRev).toFloat().coerceIn(0f, 1f)
                        val x = idx * slotW + slotW / 2f
                        val y = topPad + chartH * (1f - ratio)
                        Offset(x, y)
                    }

                    if (coords.size >= 2) {
                        val areaPath = Path().apply {
                            moveTo(coords.first().x, topPad + chartH)
                            coords.forEach { lineTo(it.x, it.y) }
                            lineTo(coords.last().x, topPad + chartH)
                            close()
                        }
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                listOf(EmeraldSuccess.copy(alpha = 0.28f), EmeraldSuccess.copy(alpha = 0.02f))
                            )
                        )
                        val linePath = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            coords.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = linePath,
                            color = EmeraldSuccess,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    coords.forEachIndexed { idx, pt ->
                        val isSel = idx == selectedIdx
                        drawCircle(
                            color = if (isSel) SafetyOrange else DeepNavy,
                            radius = if (isSel) 6.dp.toPx() else 4.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = PureWhite,
                            radius = 2.dp.toPx(),
                            center = pt
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                points.forEachIndexed { idx, pt ->
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (idx == selectedIdx) SafetyOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (idx == selectedIdx) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelect(if (selectedIdx == idx) -1 else idx) }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private fun buildTimeframeSeries(
    bookings: List<BookingEntity>,
    payments: List<PaymentRecordEntity>,
    timeframe: ChartTimeframe,
    nowCal: Calendar
): List<ChartPoint> {
    val result = mutableListOf<ChartPoint>()
    when (timeframe) {
        ChartTimeframe.DAILY -> {
            // Last 7 days
            val fmt = SimpleDateFormat("EEE", Locale.getDefault())
            for (offset in 6 downTo 0) {
                val start = (nowCal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -offset)
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                val end = start.timeInMillis + 86_400_000L
                val count = bookings.count { it.createdAt in start.timeInMillis until end }
                val rev = payments.filter { it.recordedAt in start.timeInMillis until end }.sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
                result.add(ChartPoint(fmt.format(Date(start.timeInMillis)), count, rev))
            }
        }
        ChartTimeframe.WEEKLY -> {
            // Last 6 weeks
            for (offset in 5 downTo 0) {
                val endCal = (nowCal.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -offset) }
                val endMillis = endCal.timeInMillis
                val startMillis = endMillis - 7 * 86_400_000L
                val count = bookings.count { it.createdAt in startMillis..endMillis }
                val rev = payments.filter { it.recordedAt in startMillis..endMillis }.sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
                result.add(ChartPoint("W-${6 - offset}", count, rev))
            }
        }
        ChartTimeframe.MONTHLY -> {
            // Last 6 months
            val fmt = SimpleDateFormat("MMM", Locale.getDefault())
            for (offset in 5 downTo 0) {
                val start = (nowCal.clone() as Calendar).apply {
                    add(Calendar.MONTH, -offset)
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                val next = (start.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
                val count = bookings.count { it.createdAt in start.timeInMillis until next.timeInMillis }
                val rev = payments.filter { it.recordedAt in start.timeInMillis until next.timeInMillis }.sumOf { (it.amount - it.refundAmount).coerceAtLeast(0.0) }
                result.add(ChartPoint(fmt.format(Date(start.timeInMillis)), count, rev))
            }
        }
    }
    return result
}
