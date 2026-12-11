package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.AlertSeverity
import com.example.model.CommunicationLink
import com.example.model.InterruptionZone
import com.example.model.MapLayerConfig
import com.example.model.MonitoringStation
import com.example.model.StationStatus
import com.example.ui.theme.SocBlue
import com.example.ui.theme.SocBorderBright
import com.example.ui.theme.SocBorderSubtle
import com.example.ui.theme.SocCyan
import com.example.ui.theme.SocDeepNavy
import com.example.ui.theme.SocGreen
import com.example.ui.theme.SocNavyCard
import com.example.ui.theme.SocNavyElevated
import com.example.ui.theme.SocOrange
import com.example.ui.theme.SocRed
import com.example.ui.theme.SocTextMuted
import com.example.ui.theme.SocTextPrimary
import com.example.ui.theme.SocTextSecondary
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import java.io.File
import kotlin.math.roundToInt

private fun createDarkTacticalColorFilter(): ColorMatrixColorFilter {
    // Invert OSM light tiles, rotate hue 180 deg to preserve ocean-blue/land-slate polarity,
    // and boost contrast so street/city labels render crisp bright white on dark navy.
    val invert = ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    val hue180 = ColorMatrix(
        floatArrayOf(
            -0.574f, 1.430f, 0.144f, 0f, 0f,
            0.426f, 0.430f, 0.144f, 0f, 0f,
            0.426f, 1.430f, -0.856f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    val contrastLift = ColorMatrix(
        floatArrayOf(
            1.12f, 0f, 0f, 0f, 4f,
            0f, 1.12f, 0f, 0f, 8f,
            0f, 0f, 1.18f, 0f, 16f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    invert.postConcat(hue180)
    invert.postConcat(contrastLift)
    return ColorMatrixColorFilter(invert)
}

private fun createStationMarkerDrawable(
    context: Context,
    stationId: String,
    status: StationStatus,
    isSelected: Boolean
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val widthPx = (96f * density).roundToInt()
    val heightPx = (52f * density).roundToInt()
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = widthPx / 2f
    val cy = 18f * density

    val coreColor = when (status) {
        StationStatus.OPERATIONAL -> SocGreen.toArgb()
        StationStatus.DEGRADED -> SocOrange.toArgb()
        StationStatus.INTERRUPTED -> SocRed.toArgb()
    }

    val haloRadius = (if (isSelected) 16f else 13f) * density
    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) SocCyan.copy(alpha = 0.4f).toArgb() else Color(coreColor).copy(alpha = 0.3f).toArgb()
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, haloRadius, haloPaint)

    if (isSelected) {
        val selectRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = SocCyan.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 2.4f * density
        }
        canvas.drawCircle(cx, cy, 14f * density, selectRing)
    }

    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = coreColor
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 8f * density, corePaint)

    val centerDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = SocDeepNavy.toArgb()
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 3f * density, centerDot)

    // Crisp pill badge with station ID below dot
    val shortCode = stationId.removePrefix("STN-")
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) SocCyan.toArgb() else Color.White.toArgb()
        textSize = 10.5f * density
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }
    val textWidth = textPaint.measureText(shortCode)
    val pillW = textWidth + 10f * density
    val pillTop = 31f * density
    val pillBottom = 47f * density
    val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = SocDeepNavy.copy(alpha = 0.92f).toArgb()
        style = Paint.Style.FILL
    }
    val pillBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) SocCyan.toArgb() else coreColor
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * density
    }
    canvas.drawRoundRect(
        cx - pillW / 2f,
        pillTop,
        cx + pillW / 2f,
        pillBottom,
        5f * density,
        5f * density,
        pillBg
    )
    canvas.drawRoundRect(
        cx - pillW / 2f,
        pillTop,
        cx + pillW / 2f,
        pillBottom,
        5f * density,
        5f * density,
        pillBorder
    )
    canvas.drawText(shortCode, cx, pillBottom - 4f * density, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

@SuppressLint("ClickableViewAccessibility")
@Composable
fun OsmMonitoringMap(
    stations: List<MonitoringStation>,
    links: List<CommunicationLink>,
    interruptionZones: List<InterruptionZone>,
    selectedStationId: String?,
    mapLayers: MapLayerConfig,
    focusTrigger: Int,
    onStationClick: (String) -> Unit,
    onToggleLayer: ((MapLayerConfig) -> MapLayerConfig) -> Unit,
    onInspectStationDetails: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
    showLayerBar: Boolean = true,
    showStationPopupOverlay: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showLayersPanel by remember { mutableStateOf(false) }

    val mapView = remember {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = File(context.cacheDir, "osmdroid").apply { mkdirs() }
            osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles").apply { mkdirs() }
        }
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            isTilesScaledToDpi = true
            tilesScaleFactor = 1.15f
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
            isHorizontalMapRepetitionEnabled = true
            isVerticalMapRepetitionEnabled = false
            minZoomLevel = 2.0
            maxZoomLevel = 18.0
            controller.setZoom(2.8)
            controller.setCenter(GeoPoint(24.0, 12.0))
            setOnTouchListener { v, event ->
                if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                }
                false
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(focusTrigger) {
        if (focusTrigger > 0) {
            val st = stations.find { it.id == selectedStationId }
            if (st != null) {
                mapView.controller.animateTo(GeoPoint(st.latitude, st.longitude), 5.2, 700L)
            }
        }
    }

    LaunchedEffect(stations, links, interruptionZones, selectedStationId, mapLayers) {
        mapView.overlayManager.tilesOverlay?.setColorFilter(
            if (mapLayers.darkTacticalTiles) createDarkTacticalColorFilter() else null
        )

        mapView.overlays.clear()

        if (mapLayers.showInterruptionAreas) {
            interruptionZones.forEach { zone ->
                val isCritical = zone.severity == AlertSeverity.CRITICAL
                val zoneColor = if (isCritical) SocRed else SocOrange
                val poly = Polygon(mapView).apply {
                    points = Polygon.pointsAsCircle(
                        GeoPoint(zone.centerLat, zone.centerLon),
                        zone.radiusKm * 1000.0
                    )
                    fillPaint.color = zoneColor.copy(alpha = 0.20f).toArgb()
                    outlinePaint.color = zoneColor.copy(alpha = 0.75f).toArgb()
                    outlinePaint.strokeWidth = 2.5f
                    title = zone.label
                    snippet = zone.causeSummary
                }
                mapView.overlays.add(poly)
            }
        }

        if (mapLayers.showNetworkHealth) {
            stations.forEach { st ->
                val statusColor = when (st.status) {
                    StationStatus.OPERATIONAL -> SocGreen
                    StationStatus.DEGRADED -> SocOrange
                    StationStatus.INTERRUPTED -> SocRed
                }
                val ring = Polygon(mapView).apply {
                    points = Polygon.pointsAsCircle(
                        GeoPoint(st.latitude, st.longitude),
                        190_000.0
                    )
                    fillPaint.color = statusColor.copy(alpha = 0.14f).toArgb()
                    outlinePaint.color = statusColor.copy(alpha = 0.55f).toArgb()
                    outlinePaint.strokeWidth = 1.8f
                }
                mapView.overlays.add(ring)
            }
        }

        if (mapLayers.showCommunicationLinks) {
            val byId = stations.associateBy { it.id }
            links.forEach { link ->
                val src = byId[link.sourceId]
                val dst = byId[link.targetId]
                if (src != null && dst != null) {
                    val line = Polyline(mapView).apply {
                        setPoints(
                            listOf(
                                GeoPoint(src.latitude, src.longitude),
                                GeoPoint(dst.latitude, dst.longitude)
                            )
                        )
                        isGeodesic = true
                        outlinePaint.color = if (link.healthy) {
                            SocCyan.copy(alpha = 0.65f).toArgb()
                        } else {
                            SocOrange.copy(alpha = 0.8f).toArgb()
                        }
                        outlinePaint.strokeWidth = if (link.healthy) 3.2f else 4.2f
                    }
                    mapView.overlays.add(line)
                }
            }
        }

        if (mapLayers.showMonitoringStations) {
            stations.forEach { st ->
                val isSelected = st.id == selectedStationId
                val marker = Marker(mapView).apply {
                    position = GeoPoint(st.latitude, st.longitude)
                    title = "${st.id} • ${st.name}"
                    snippet = "DEMO DATA | Avail: ${"%.1f".format(st.availabilityPercent)}% | Latency: ${st.latencyMs.roundToInt()}ms"
                    icon = createStationMarkerDrawable(context, st.id, st.status, isSelected)
                    setAnchor(Marker.ANCHOR_CENTER, 0.35f)
                    setOnMarkerClickListener { _, _ ->
                        onStationClick(st.id)
                        true
                    }
                }
                mapView.overlays.add(marker)
            }
        }

        mapView.invalidate()
    }

    val selectedStation = stations.find { it.id == selectedStationId }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(SocDeepNavy)
            .border(1.dp, SocBorderSubtle, RoundedCornerShape(14.dp))
    ) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier
                .fillMaxSize()
                .testTag("osm_monitoring_map")
        )

        // Top-left live OpenStreetMap attribution & Demo Data badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            shape = RoundedCornerShape(8.dp),
            color = SocDeepNavy.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, SocBorderBright)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(SocCyan)
                )
                Text(
                    text = "OpenStreetMap • DEMO TELEMETRY",
                    style = MaterialTheme.typography.labelSmall,
                    color = SocTextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Top-right Layer Toggle & Map Controls
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.End
        ) {
            if (showLayerBar) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SocDeepNavy.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, SocBorderBright)
                ) {
                    IconButton(
                        onClick = { showLayersPanel = !showLayersPanel },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_layers_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = "Toggle map layers",
                            tint = if (showLayersPanel) SocCyan else SocTextPrimary
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SocDeepNavy.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, SocBorderBright)
            ) {
                Column {
                    IconButton(
                        onClick = { mapView.controller.zoomIn() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = SocTextPrimary)
                    }
                    IconButton(
                        onClick = { mapView.controller.zoomOut() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = SocTextPrimary)
                    }
                    IconButton(
                        onClick = {
                            mapView.controller.animateTo(GeoPoint(22.0, 12.0), 2.4, 600L)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = "Reset global view", tint = SocCyan)
                    }
                }
            }
        }

        // Expandable Selectable Map Layers Strip
        if (showLayerBar && showLayersPanel) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 54.dp, start = 10.dp, end = 68.dp),
                shape = RoundedCornerShape(12.dp),
                color = SocNavyCard.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, SocBorderBright)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "SELECTABLE MAP LAYERS",
                        style = MaterialTheme.typography.labelSmall,
                        color = SocCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LayerChip("Stations", mapLayers.showMonitoringStations) {
                            onToggleLayer { it.copy(showMonitoringStations = !it.showMonitoringStations) }
                        }
                        LayerChip("Comm Links", mapLayers.showCommunicationLinks) {
                            onToggleLayer { it.copy(showCommunicationLinks = !it.showCommunicationLinks) }
                        }
                        LayerChip("Network Health", mapLayers.showNetworkHealth) {
                            onToggleLayer { it.copy(showNetworkHealth = !it.showNetworkHealth) }
                        }
                        LayerChip("Interruption Zones", mapLayers.showInterruptionAreas) {
                            onToggleLayer { it.copy(showInterruptionAreas = !it.showInterruptionAreas) }
                        }
                        LayerChip("Dark Tiles", mapLayers.darkTacticalTiles) {
                            onToggleLayer { it.copy(darkTacticalTiles = !it.darkTacticalTiles) }
                        }
                    }
                }
            }
        }

        // Bottom Legend & Selected Station Quick Popup
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showStationPopupOverlay && selectedStation != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SocNavyCard.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, stationStatusColor(selectedStation.status).copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = selectedStation.id,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SocCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusPill(
                                        label = selectedStation.status.label,
                                        color = stationStatusColor(selectedStation.status),
                                        pulsing = selectedStation.status != StationStatus.OPERATIONAL
                                    )
                                }
                                Text(
                                    text = "${selectedStation.name} • ${selectedStation.region}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SocTextPrimary
                                )
                            }
                            IconButton(
                                onClick = { onStationClick("") },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss station popup",
                                    tint = SocTextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetricBadge(
                                label = "AVAILABILITY",
                                value = "${"%.1f".format(selectedStation.availabilityPercent)}%",
                                valueColor = stationStatusColor(selectedStation.status),
                                modifier = Modifier.weight(1f)
                            )
                            MetricBadge(
                                label = "LATENCY",
                                value = "${selectedStation.latencyMs.roundToInt()} ms",
                                modifier = Modifier.weight(1f)
                            )
                            MetricBadge(
                                label = "PKT LOSS",
                                value = "${"%.2f".format(selectedStation.packetLossPercent)}%",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (onInspectStationDetails != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "DEMO DATA • Synthetic station readings",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SocTextMuted
                                )
                                Button(
                                    onClick = { onInspectStationDetails(selectedStation.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SocBlue,
                                        contentColor = SocTextPrimary
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("inspect_station_ai_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Inspect & AI", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Compact Status Legend
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SocDeepNavy.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, SocBorderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot("Operational", SocGreen)
                    LegendDot("Degraded", SocOrange)
                    LegendDot("Interrupted", SocRed)
                    LegendDot("Link Mesh", SocCyan)
                }
            }
        }
    }
}

@Composable
private fun LayerChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = SocCyan.copy(alpha = 0.18f),
            selectedLabelColor = SocCyan,
            containerColor = SocNavyElevated,
            labelColor = SocTextSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            selectedBorderColor = SocCyan,
            borderColor = SocBorderSubtle
        )
    )
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SocTextSecondary
        )
    }
}
