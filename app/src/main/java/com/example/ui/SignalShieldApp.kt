package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.NavSection
import com.example.model.SocDashboardState
import com.example.ui.components.StatusPill
import com.example.ui.screens.AiIntelligenceScreen
import com.example.ui.screens.CommunicationAlertsScreen
import com.example.ui.screens.DataAnalysisScreen
import com.example.ui.screens.GeographicMonitoringScreen
import com.example.ui.screens.IncidentsScreen
import com.example.ui.screens.LiveMonitoringScreen
import com.example.ui.screens.NetworkHealthScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SignalAnalyticsScreen
import com.example.ui.theme.SocBorderBright
import com.example.ui.theme.SocBorderSubtle
import com.example.ui.theme.SocCyan
import com.example.ui.theme.SocDeepNavy
import com.example.ui.theme.SocGreen
import com.example.ui.theme.SocNavyBase
import com.example.ui.theme.SocNavyCard
import com.example.ui.theme.SocNavyElevated
import com.example.ui.theme.SocOrange
import com.example.ui.theme.SocRed
import com.example.ui.theme.SocTextMuted
import com.example.ui.theme.SocTextPrimary
import com.example.ui.theme.SocTextSecondary
import com.example.viewmodel.SignalShieldViewModel
import kotlinx.coroutines.launch

fun navIcon(section: NavSection): ImageVector = when (section) {
    NavSection.OVERVIEW -> Icons.Default.Dashboard
    NavSection.GEOGRAPHIC_MONITORING -> Icons.Default.Public
    NavSection.LIVE_MONITORING -> Icons.Default.Sensors
    NavSection.SIGNAL_ANALYTICS -> Icons.Default.Analytics
    NavSection.NETWORK_HEALTH -> Icons.Default.HealthAndSafety
    NavSection.AI_INTELLIGENCE -> Icons.Default.AutoAwesome
    NavSection.COMMUNICATION_ALERTS -> Icons.Default.NotificationsActive
    NavSection.INCIDENTS -> Icons.Default.ReportProblem
    NavSection.DATA_ANALYSIS -> Icons.Default.Dataset
    NavSection.REPORTS -> Icons.Default.Summarize
    NavSection.SETTINGS -> Icons.Default.Settings
}

@Composable
fun SignalShieldApp(
    viewModel: SignalShieldViewModel = viewModel()
) {
    val context = LocalContext.current
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    val stationAiState by viewModel.stationAiState.collectAsStateWithLifecycle()
    val aiIntelState by viewModel.aiIntelState.collectAsStateWithLifecycle()
    val reportAiState by viewModel.reportAiState.collectAsStateWithLifecycle()
    val uploadedLabel by viewModel.uploadedDataLabel.collectAsStateWithLifecycle()
    val uploadedContent by viewModel.uploadedDataContent.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()
    val mapFocusTrigger by viewModel.mapFocusTrigger.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    var isFullScreenMode by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    BackHandler(enabled = isFullScreenMode || currentSection != NavSection.OVERVIEW) {
        if (isFullScreenMode) {
            isFullScreenMode = false
        } else {
            viewModel.navigateTo(NavSection.OVERVIEW)
        }
    }

    val unackAlerts = dashboardState.alerts.count { !it.acknowledged }
    val openIncidents = dashboardState.incidents.count { it.status.label != "Resolved" }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SocDeepNavy)
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isFullScreenMode) {
            Scaffold(
                containerColor = SocDeepNavy,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    SignalShieldContentHost(
                        currentSection = currentSection,
                        dashboardState = dashboardState,
                        stationAiState = stationAiState,
                        aiIntelState = aiIntelState,
                        reportAiState = reportAiState,
                        uploadedLabel = uploadedLabel,
                        uploadedContent = uploadedContent,
                        mapFocusTrigger = mapFocusTrigger,
                        viewModel = viewModel,
                        context = context,
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = SocDeepNavy.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, SocCyan.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(start = 10.dp, end = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (dashboardState.settings.liveSimulationEnabled) SocGreen else SocOrange
                                    )
                            )
                            Text(
                                text = dashboardState.liveClockLocal,
                                style = MaterialTheme.typography.labelSmall,
                                color = SocCyan,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { isFullScreenMode = false },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("exit_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FullscreenExit,
                                    contentDescription = "Exit full screen",
                                    tint = SocTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        } else if (isExpanded) {
            // Persistent Left Vertical SOC Sidebar + Main Workspace
            Row(modifier = Modifier.fillMaxSize()) {
                SocSidebarContent(
                    currentSection = currentSection,
                    unackAlerts = unackAlerts,
                    openIncidents = openIncidents,
                    onSelectSection = { viewModel.navigateTo(it) },
                    modifier = Modifier
                        .width(248.dp)
                        .fillMaxHeight()
                        .background(SocNavyBase)
                        .border(1.dp, SocBorderSubtle)
                )

                Scaffold(
                    containerColor = SocDeepNavy,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        SocTopBar(
                            currentSection = currentSection,
                            state = dashboardState,
                            showMenuButton = false,
                            isFullScreenMode = false,
                            onMenuClick = {},
                            onToggleFullScreen = { isFullScreenMode = true },
                            onOpenAlerts = { viewModel.navigateTo(NavSection.COMMUNICATION_ALERTS) }
                        )
                    },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    SignalShieldContentHost(
                        currentSection = currentSection,
                        dashboardState = dashboardState,
                        stationAiState = stationAiState,
                        aiIntelState = aiIntelState,
                        reportAiState = reportAiState,
                        uploadedLabel = uploadedLabel,
                        uploadedContent = uploadedContent,
                        mapFocusTrigger = mapFocusTrigger,
                        viewModel = viewModel,
                        context = context,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        } else {
            // Compact / Medium: Dedicated SOC Left Vertical Icon Rail + Expandable Left Sidebar Drawer (no Android bottom tab bar)
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = SocNavyBase,
                        drawerContentColor = SocTextPrimary,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.width(272.dp)
                    ) {
                        SocSidebarContent(
                            currentSection = currentSection,
                            unackAlerts = unackAlerts,
                            openIncidents = openIncidents,
                            onSelectSection = { section ->
                                viewModel.navigateTo(section)
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                }
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    SocCompactLeftRail(
                        currentSection = currentSection,
                        unackAlerts = unackAlerts,
                        openIncidents = openIncidents,
                        onSelectSection = { viewModel.navigateTo(it) },
                        onExpandSidebar = { coroutineScope.launch { drawerState.open() } },
                        modifier = Modifier
                            .width(54.dp)
                            .fillMaxHeight()
                    )

                    Scaffold(
                        containerColor = SocDeepNavy,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            SocTopBar(
                                currentSection = currentSection,
                                state = dashboardState,
                                showMenuButton = true,
                                isFullScreenMode = false,
                                onMenuClick = { coroutineScope.launch { drawerState.open() } },
                                onToggleFullScreen = { isFullScreenMode = true },
                                onOpenAlerts = { viewModel.navigateTo(NavSection.COMMUNICATION_ALERTS) }
                            )
                        },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        SignalShieldContentHost(
                            currentSection = currentSection,
                            dashboardState = dashboardState,
                            stationAiState = stationAiState,
                            aiIntelState = aiIntelState,
                            reportAiState = reportAiState,
                            uploadedLabel = uploadedLabel,
                            uploadedContent = uploadedContent,
                            mapFocusTrigger = mapFocusTrigger,
                            viewModel = viewModel,
                            context = context,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalShieldContentHost(
    currentSection: NavSection,
    dashboardState: SocDashboardState,
    stationAiState: com.example.model.AiResponseState,
    aiIntelState: com.example.model.AiResponseState,
    reportAiState: com.example.model.AiResponseState,
    uploadedLabel: String?,
    uploadedContent: String?,
    mapFocusTrigger: Int,
    viewModel: SignalShieldViewModel,
    context: android.content.Context,
    modifier: Modifier = Modifier
) {
    when (currentSection) {
        NavSection.OVERVIEW -> OverviewScreen(
            state = dashboardState,
            mapFocusTrigger = mapFocusTrigger,
            onStationSelected = { id ->
                viewModel.selectStation(id.ifBlank { null }, requestMapFocus = false)
            },
            onInspectStation = { id ->
                viewModel.selectStation(id, requestMapFocus = true)
                viewModel.navigateTo(NavSection.GEOGRAPHIC_MONITORING)
            },
            onToggleMapLayer = viewModel::updateMapLayers,
            onAcknowledgeAlert = viewModel::acknowledgeAlert,
            onNavigate = viewModel::navigateTo,
            modifier = modifier
        )

        NavSection.GEOGRAPHIC_MONITORING -> GeographicMonitoringScreen(
            state = dashboardState,
            stationAiState = stationAiState,
            mapFocusTrigger = mapFocusTrigger,
            onSelectStation = viewModel::selectStation,
            onToggleLayer = viewModel::updateMapLayers,
            onRequestStationAi = viewModel::requestStationAiRecommendations,
            onInjectOutage = viewModel::triggerSimulatedOutage,
            modifier = modifier
        )

        NavSection.LIVE_MONITORING -> LiveMonitoringScreen(
            state = dashboardState,
            onToggleSimulation = viewModel::toggleLiveSimulation,
            onStepOnce = viewModel::stepSimulationOnce,
            onInjectOutage = viewModel::triggerSimulatedOutage,
            onInspectOnMap = { id ->
                viewModel.selectStation(id, requestMapFocus = true)
                viewModel.navigateTo(NavSection.GEOGRAPHIC_MONITORING)
            },
            modifier = modifier
        )

        NavSection.SIGNAL_ANALYTICS -> SignalAnalyticsScreen(
            state = dashboardState,
            modifier = modifier
        )

        NavSection.NETWORK_HEALTH -> NetworkHealthScreen(
            state = dashboardState,
            modifier = modifier
        )

        NavSection.AI_INTELLIGENCE -> AiIntelligenceScreen(
            state = dashboardState,
            aiState = aiIntelState,
            uploadedLabel = uploadedLabel,
            uploadedContent = uploadedContent,
            onRunQuery = viewModel::runAiIntelligenceQuery,
            onUploadFile = { uri -> viewModel.loadUploadedTelemetryFile(context, uri) },
            onClearUploadedData = viewModel::clearUploadedData,
            modifier = modifier
        )

        NavSection.COMMUNICATION_ALERTS -> CommunicationAlertsScreen(
            state = dashboardState,
            onSelectSeverity = viewModel::setAlertSeverityFilter,
            onAcknowledge = viewModel::acknowledgeAlert,
            onEscalateToIncident = viewModel::createIncidentFromAlert,
            onExportAlertsCsv = {
                viewModel.exportCsvReport(context, com.example.data.ReportType.ALERTS_LOG)
            },
            modifier = modifier
        )

        NavSection.INCIDENTS -> IncidentsScreen(
            state = dashboardState,
            onAdvanceStatus = viewModel::advanceIncidentStatus,
            onAddNote = viewModel::addIncidentNote,
            modifier = modifier
        )

        NavSection.DATA_ANALYSIS -> DataAnalysisScreen(
            state = dashboardState,
            uploadedLabel = uploadedLabel,
            uploadedContent = uploadedContent,
            onUploadFile = { uri -> viewModel.loadUploadedTelemetryFile(context, uri) },
            onPasteSampleData = viewModel::setPastedTelemetryData,
            onSendToAi = {
                viewModel.navigateTo(NavSection.AI_INTELLIGENCE)
                viewModel.runAiIntelligenceQuery("Analyze the current telemetry dataset and summarize anomalies and trends.")
            },
            onExportCsv = { type -> viewModel.exportCsvReport(context, type) },
            modifier = modifier
        )

        NavSection.REPORTS -> ReportsScreen(
            state = dashboardState,
            reportAiState = reportAiState,
            onExportReport = { type -> viewModel.exportCsvReport(context, type) },
            onGenerateExecutiveBriefing = viewModel::generateExecutiveReportBriefing,
            modifier = modifier
        )

        NavSection.SETTINGS -> SettingsScreen(
            state = dashboardState,
            onToggleLiveSimulation = viewModel::toggleLiveSimulation,
            onUpdateInterval = viewModel::updateIntervalSeconds,
            onUpdateAvailabilityThreshold = viewModel::updateAvailabilityThreshold,
            onUpdateLatencyThreshold = viewModel::updateLatencyThreshold,
            onUpdateDarkTilesDefault = viewModel::updateDarkMapDefault,
            onResetSyntheticData = viewModel::resetSyntheticData,
            modifier = modifier
        )
    }
}

@Composable
private fun SocTopBar(
    currentSection: NavSection,
    state: SocDashboardState,
    showMenuButton: Boolean,
    isFullScreenMode: Boolean,
    onMenuClick: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onOpenAlerts: () -> Unit
) {
    Surface(
        color = SocNavyBase,
        border = BorderStroke(1.dp, SocBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (showMenuButton) {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("open_sidebar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open navigation sidebar",
                            tint = SocCyan
                        )
                    }
                }
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currentSection.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = SocTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        StatusPill(
                            label = if (state.settings.liveSimulationEnabled) {
                                "LIVE • ${state.nextTickInSeconds}s"
                            } else {
                                "PAUSED"
                            },
                            color = if (state.settings.liveSimulationEnabled) SocGreen else SocOrange,
                            pulsing = state.settings.liveSimulationEnabled
                        )
                    }
                    Text(
                        text = "${state.liveDateLabel} ${state.liveClockLocal} • ${state.liveClockUtc} • #${state.tickCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SocCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleFullScreen,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("toggle_fullscreen_button")
                ) {
                    Icon(
                        imageVector = if (isFullScreenMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = "Toggle full screen view",
                        tint = SocCyan
                    )
                }

                val unack = state.alerts.count { !it.acknowledged }
                IconButton(
                    onClick = onOpenAlerts,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("topbar_alerts_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unack > 0) {
                                Badge(containerColor = SocRed, contentColor = SocTextPrimary) {
                                    Text("$unack")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "View communication alerts",
                            tint = if (unack > 0) SocOrange else SocTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SocSidebarContent(
    currentSection: NavSection,
    unackAlerts: Int,
    openIncidents: Int,
    onSelectSection: (NavSection) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Brand Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.signal_shield_icon_1797006721934),
                contentDescription = "Signal Shield emblem",
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, SocCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            )
            Column {
                Text(
                    text = "SIGNAL SHIELD",
                    style = MaterialTheme.typography.titleMedium,
                    color = SocCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SOC SENTINEL CONSOLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = SocTextMuted
                )
            }
        }

        HorizontalDivider(color = SocBorderSubtle, modifier = Modifier.padding(vertical = 6.dp))

        NavSection.entries.forEach { section ->
            val selected = section == currentSection
            val badgeCount = when (section) {
                NavSection.COMMUNICATION_ALERTS -> unackAlerts
                NavSection.INCIDENTS -> openIncidents
                else -> 0
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) SocCyan.copy(alpha = 0.14f) else SocNavyBase)
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) SocCyan.copy(alpha = 0.5f) else SocNavyBase,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectSection(section) }
                    .padding(horizontal = 12.dp)
                    .testTag("sidebar_nav_${section.route}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = navIcon(section),
                        contentDescription = section.label,
                        tint = if (selected) SocCyan else SocTextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) SocCyan else SocTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SocRed)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "$badgeCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = SocTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = SocNavyElevated,
            border = BorderStroke(1.dp, SocBorderBright)
        ) {
            Text(
                text = "SYNTHETIC DEMO DATA\nPublic OSM geography • Non-military simulation",
                style = MaterialTheme.typography.labelSmall,
                color = SocTextMuted,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
private fun SocCompactLeftRail(
    currentSection: NavSection,
    unackAlerts: Int,
    openIncidents: Int,
    onSelectSection: (NavSection) -> Unit,
    onExpandSidebar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(SocNavyBase)
            .border(1.dp, SocBorderSubtle)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        IconButton(
            onClick = onExpandSidebar,
            modifier = Modifier
                .size(48.dp)
                .testTag("rail_expand_sidebar_button")
        ) {
            Image(
                painter = painterResource(id = R.drawable.signal_shield_icon_1797006721934),
                contentDescription = "Expand Signal Shield sidebar",
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, SocCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            )
        }

        HorizontalDivider(
            color = SocBorderSubtle,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
        )

        NavSection.entries.forEach { section ->
            val selected = section == currentSection
            val badgeCount = when (section) {
                NavSection.COMMUNICATION_ALERTS -> unackAlerts
                NavSection.INCIDENTS -> openIncidents
                else -> 0
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) SocCyan.copy(alpha = 0.16f) else SocNavyBase)
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) SocCyan.copy(alpha = 0.65f) else SocNavyBase,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectSection(section) }
                    .testTag("rail_nav_${section.route}"),
                contentAlignment = Alignment.Center
            ) {
                BadgedBox(
                    badge = {
                        if (badgeCount > 0) {
                            Badge(containerColor = SocRed, contentColor = SocTextPrimary) {
                                Text("$badgeCount")
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = navIcon(section),
                        contentDescription = section.label,
                        tint = if (selected) SocCyan else SocTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
