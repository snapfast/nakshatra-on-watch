package com.nakshatra.watch.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nakshatra.watch.R
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.ui.components.AstronomicalTelemetryCard
import com.nakshatra.watch.ui.components.HoraCard
import com.nakshatra.watch.ui.components.HoraLocationDialog
import com.nakshatra.watch.ui.components.NakshatraListItem
import com.nakshatra.watch.ui.components.NakshatraProfileCard
import com.nakshatra.watch.ui.components.NakshatraSection
import com.nakshatra.watch.ui.components.PadaKnowledgeCard
import com.nakshatra.watch.ui.components.PadaSection
import com.nakshatra.watch.ui.components.PanchangCard
import com.nakshatra.watch.ui.components.SectionDivider
import com.nakshatra.watch.ui.components.UpcomingScheduleCard
import com.nakshatra.watch.ui.components.WatchControlCard
import com.nakshatra.watch.ui.format.TimeFormatters
import com.nakshatra.watch.ui.theme.HairlineDivider
import com.nakshatra.watch.ui.theme.InkMuted
import com.nakshatra.watch.ui.theme.InkPrimary
import com.nakshatra.watch.ui.theme.InkSecondary
import com.nakshatra.watch.ui.theme.PureWhite
import com.nakshatra.watch.ui.theme.YellowBorder
import com.nakshatra.watch.ui.theme.YellowPrimary
import com.nakshatra.watch.ui.theme.YellowSoft
import com.nakshatra.watch.ui.theme.YellowText
import com.nakshatra.watch.viewmodel.NakshatraViewModel
import kotlinx.coroutines.launch

private enum class AppTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Outlined.AutoAwesome),
    DETAILS("Details", Icons.Outlined.Info),
    ALERTS("Alerts", Icons.Outlined.Notifications)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: NakshatraViewModel = viewModel()
) {
    val context = LocalContext.current
    val nakshatraInfo by viewModel.nakshatraInfo.collectAsState()
    val isMonitoringEnabled by viewModel.isMonitoringEnabled.collectAsState()
    val isNakshatraAlertEnabled by viewModel.isNakshatraAlertEnabled.collectAsState()
    val isPadaAlertEnabled by viewModel.isPadaAlertEnabled.collectAsState()
    val isHoraAlertEnabled by viewModel.isHoraAlertEnabled.collectAsState()
    val isForegroundActive by viewModel.isForegroundServiceActive.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(AppTab.TODAY) }
    var expandedNakshatraId by remember { mutableStateOf<Int?>(null) }
    var referenceQuery by remember { mutableStateOf("") }
    var showHoraLocationDialog by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = InkPrimary,
                    contentColor = PureWhite,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        topBar = {
            Column(modifier = Modifier.background(PureWhite)) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = PureWhite,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, YellowBorder),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_brand_logo),
                                    contentDescription = stringResource(R.string.app_name),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                nakshatraInfo?.let { info ->
                                    Text(
                                        text = "Updated ${TimeFormatters.formatClock(context, info.calculationTimestamp)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            viewModel.refresh()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Ephemeris & Panchang refreshed")
                            }
                        }) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = YellowPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh",
                                    tint = InkPrimary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
                )
                HorizontalDivider(color = HairlineDivider, thickness = 1.dp)
            }
        },
        bottomBar = {
            Column(modifier = Modifier.background(PureWhite)) {
                HorizontalDivider(color = HairlineDivider, thickness = 1.dp)
                NavigationBar(
                    containerColor = PureWhite,
                    tonalElevation = 0.dp
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(21.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = YellowText,
                                selectedTextColor = YellowText,
                                indicatorColor = YellowSoft,
                                unselectedIconColor = InkMuted,
                                unselectedTextColor = InkMuted
                            )
                        )
                    }
                }
            }
        },
        containerColor = PureWhite
    ) { paddingValues ->
        val info = nakshatraInfo
        if (info == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = YellowPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
            ) {
                when (activeTab) {
                    AppTab.TODAY -> {
                        item { NakshatraSection(info = info) }
                        item { SectionDivider() }
                        item { PadaSection(info = info) }
                        item { SectionDivider() }
                        item {
                            HoraCard(
                                hora = info.hora,
                                onSelectLocationClick = { showHoraLocationDialog = true }
                            )
                        }
                        item { SectionDivider() }
                        item { PanchangCard(panchang = info.panchang) }
                        item { SectionDivider() }
                        item {
                            UpcomingScheduleCard(
                                info = info,
                                transitions = info.upcomingTransitions
                            )
                        }
                    }

                    AppTab.DETAILS -> {
                        val trimmed = referenceQuery.trim()
                        val filteredNakshatras = if (trimmed.isEmpty()) {
                            Nakshatra.ALL_27
                        } else {
                            Nakshatra.ALL_27.filter { nak ->
                                nak.nameEn.contains(trimmed, ignoreCase = true) ||
                                    nak.nameSa.contains(trimmed, ignoreCase = true) ||
                                    nak.rulingPlanet.contains(trimmed, ignoreCase = true) ||
                                    nak.rulingDeity.contains(trimmed, ignoreCase = true) ||
                                    nak.primaryRashi.contains(trimmed, ignoreCase = true) ||
                                    nak.padaSyllables.any { it.contains(trimmed, ignoreCase = true) }
                            }
                        }

                        item { PadaKnowledgeCard(info = info) }
                        item { SectionDivider() }
                        item { NakshatraProfileCard(nakshatra = info.currentNakshatra, info = info) }
                        item { SectionDivider() }
                        item { AstronomicalTelemetryCard(info = info) }
                        item { SectionDivider() }
                        item {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ALL 27 NAKSHATRAS · 108 PADAS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = "${filteredNakshatras.size} shown",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted
                                    )
                                }
                                OutlinedTextField(
                                    value = referenceQuery,
                                    onValueChange = { referenceQuery = it },
                                    placeholder = { Text("Search name, deity, planet, or syllable...") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Search,
                                            contentDescription = null,
                                            tint = InkMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                        items(filteredNakshatras, key = { it.id }) { nak ->
                            val isCurrent = nak.id == info.currentNakshatra.id
                            NakshatraListItem(
                                nakshatra = nak,
                                isCurrent = isCurrent,
                                isExpanded = expandedNakshatraId == nak.id,
                                onToggleExpand = {
                                    expandedNakshatraId = if (expandedNakshatraId == nak.id) null else nak.id
                                }
                            )
                        }
                    }

                    AppTab.ALERTS -> {
                        item {
                            WatchControlCard(
                                info = info,
                                isMonitoringEnabled = isMonitoringEnabled,
                                isNakshatraAlertEnabled = isNakshatraAlertEnabled,
                                isPadaAlertEnabled = isPadaAlertEnabled,
                                isHoraAlertEnabled = isHoraAlertEnabled,
                                isForegroundActive = isForegroundActive,
                                onToggleMonitoring = { viewModel.setMonitoringEnabled(it) },
                                onToggleNakshatraAlert = { viewModel.setNakshatraAlertEnabled(it) },
                                onTogglePadaAlert = { viewModel.setPadaAlertEnabled(it) },
                                onToggleHoraAlert = { viewModel.setHoraAlertEnabled(it) },
                                onToggleForeground = { viewModel.toggleForegroundService(it) },
                                onTestNakshatraNotification = {
                                    viewModel.sendTestNakshatraNotification()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Sent Nakshatra test alert (Temple Bell)")
                                    }
                                },
                                onTestPadaNotification = {
                                    viewModel.sendTestPadaNotification()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Sent Pada test alert (Crystal Chime)")
                                    }
                                },
                                onTestHoraNotification = {
                                    viewModel.sendTestHoraNotification()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Sent Hora test notification")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val activeInfo = nakshatraInfo
    if (showHoraLocationDialog && activeInfo != null) {
        HoraLocationDialog(
            currentLocation = activeInfo.hora.location,
            onDismiss = { showHoraLocationDialog = false },
            onSelectCity = { city ->
                viewModel.setHoraLocation(city)
                showHoraLocationDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Hora city set to ${city.name}")
                }
            },
            onUseTimezoneDefault = {
                viewModel.resetHoraLocationToDefault()
                showHoraLocationDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Reset to default city (New Delhi, IN)")
                }
            }
        )
    }
}
