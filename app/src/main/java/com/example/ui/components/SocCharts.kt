package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AlertSeverity
import com.example.model.CommunicationAlert
import com.example.model.StationMetricPoint
import com.example.ui.theme.SocBlue
import com.example.ui.theme.SocBorderSubtle
import com.example.ui.theme.SocCyan
import com.example.ui.theme.SocGreen
import com.example.ui.theme.SocOrange
import com.example.ui.theme.SocRed
import com.example.ui.theme.SocTextMuted
import com.example.ui.theme.SocTextPrimary
import com.example.ui.theme.SocTextSecondary
import kotlin.math.roundToInt

@Composable
fun SignalStrengthLineChart(
    values: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = SocCyan,
    titleLabel: String = "Avg Signal Floor (dBm)",
    timestamps: List<String> = emptyList()
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = titleLabel,
                style = MaterialTheme.typography.bodySmall,
                color = SocTextSecondary
            )
            val current = values.lastOrNull() ?: -70f
            Text(
                text = "${current.roundToInt()} dBm",
                style = MaterialTheme.typography.labelMedium,
                color = lineColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            if (values.size < 2) return@Canvas
            val minVal = -100f
            val maxVal = -50f
            val span = maxVal - minVal

            val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            for (step in 0..4) {
                val y = (step / 4f) * size.height
                drawLine(
                    color = SocBorderSubtle,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = gridDash
                )
            }

            val linePath = Path()
            val fillPath = Path()
            values.forEachIndexed { idx, v ->
                val x = (idx.toFloat() / (values.size - 1)) * size.width
                val clamped = ((v - minVal) / span).coerceIn(0f, 1f)
                val y = size.height - (clamped * size.height * 0.85f + size.height * 0.08f)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, size.height)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
                if (idx == values.lastIndex) {
                    fillPath.lineTo(x, size.height)
                    fillPath.close()
                }
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.25f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            values.forEachIndexed { idx, v ->
                if (idx == values.lastIndex || idx % 3 == 0) {
                    val x = (idx.toFloat() / (values.size - 1)) * size.width
                    val clamped = ((v - minVal) / span).coerceIn(0f, 1f)
                    val y = size.height - (clamped * size.height * 0.85f + size.height * 0.08f)
                    drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = Offset(x, y))
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (timestamps.size >= 2) {
                Text(timestamps.first(), style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                Text(timestamps[timestamps.size / 2], style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                Text("${timestamps.last()} UTC", style = MaterialTheme.typography.labelSmall, color = SocCyan)
            } else {
                Text("-100 dBm (Weak)", style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                Text("-50 dBm (Optimal)", style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
            }
        }
    }
}

@Composable
fun CommunicationAvailabilityBarChart(
    values: List<Float>,
    threshold: Float,
    modifier: Modifier = Modifier,
    timestamps: List<String> = emptyList()
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mesh Availability Window (%)",
                style = MaterialTheme.typography.bodySmall,
                color = SocTextSecondary
            )
            Text(
                text = "Alert < ${threshold.roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = SocOrange
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(125.dp)
        ) {
            if (values.isEmpty()) return@Canvas
            val minVal = 55f
            val maxVal = 100f
            val span = maxVal - minVal

            val threshNorm = ((threshold - minVal) / span).coerceIn(0f, 1f)
            val threshY = size.height - (threshNorm * size.height)
            drawLine(
                color = SocOrange.copy(alpha = 0.7f),
                start = Offset(0f, threshY),
                end = Offset(size.width, threshY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
            )

            val barSpacing = 4.dp.toPx()
            val barWidth = ((size.width - barSpacing * (values.size - 1)) / values.size).coerceAtLeast(4f)
            values.forEachIndexed { idx, v ->
                val norm = ((v - minVal) / span).coerceIn(0.05f, 1f)
                val barHeight = norm * size.height
                val x = idx * (barWidth + barSpacing)
                val y = size.height - barHeight
                val barColor = when {
                    v < 78f -> SocRed
                    v < threshold -> SocOrange
                    else -> SocGreen
                }
                drawRoundRect(
                    color = barColor.copy(alpha = 0.85f),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
            }
        }
        if (timestamps.size >= 2) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(timestamps.first(), style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                Text(timestamps[timestamps.size / 2], style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                Text("${timestamps.last()} UTC", style = MaterialTheme.typography.labelSmall, color = SocGreen)
            }
        }
    }
}

@Composable
fun AlertDistributionDonutChart(
    alerts: List<CommunicationAlert>,
    modifier: Modifier = Modifier
) {
    val counts = AlertSeverity.entries.map { sev ->
        sev to alerts.count { it.severity == sev }
    }
    val total = counts.sumOf { it.second }.coerceAtLeast(1)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(116.dp)) {
                val strokeWidth = 14.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                var startAngle = -90f
                counts.forEach { (sev, count) ->
                    if (count > 0) {
                        val sweep = (count.toFloat() / total) * 360f
                        drawArc(
                            color = severityColor(sev),
                            startAngle = startAngle,
                            sweepAngle = (sweep - 3f).coerceAtLeast(2f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${alerts.size}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SocTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ALERTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = SocTextMuted
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            counts.forEach { (sev, count) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(severityColor(sev))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = sev.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = SocTextSecondary
                        )
                    }
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelMedium,
                        color = SocTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StationHistoryDualChart(
    history: List<StationMetricPoint>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SocGreen))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Availability %", style = MaterialTheme.typography.labelSmall, color = SocTextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SocBlue))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Latency (ms)", style = MaterialTheme.typography.labelSmall, color = SocTextSecondary)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            if (history.size < 2) return@Canvas
            val availPath = Path()
            val latPath = Path()

            history.forEachIndexed { idx, pt ->
                val x = (idx.toFloat() / (history.size - 1)) * size.width
                val availNorm = ((pt.availabilityPercent - 50f) / 50f).coerceIn(0f, 1f)
                val availY = size.height - (availNorm * size.height * 0.85f + size.height * 0.08f)

                val latNorm = (pt.latencyMs / 200f).coerceIn(0f, 1f)
                val latY = size.height - (latNorm * size.height * 0.85f + size.height * 0.08f)

                if (idx == 0) {
                    availPath.moveTo(x, availY)
                    latPath.moveTo(x, latY)
                } else {
                    availPath.lineTo(x, availY)
                    latPath.lineTo(x, latY)
                }
            }

            drawLine(
                color = SocBorderSubtle,
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 1.dp.toPx()
            )
            drawPath(
                path = availPath,
                color = SocGreen,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = latPath,
                color = SocBlue,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        if (history.size >= 2) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(history.first().timestampLabel, style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                Text(history[history.size / 2].timestampLabel, style = MaterialTheme.typography.labelSmall, color = SocTextMuted)
                Text("${history.last().timestampLabel} UTC", style = MaterialTheme.typography.labelSmall, color = SocCyan)
            }
        }
    }
}
