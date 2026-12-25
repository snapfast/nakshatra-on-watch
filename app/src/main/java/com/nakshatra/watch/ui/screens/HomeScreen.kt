package com.nakshatra.watch.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nakshatra.watch.R
import com.nakshatra.watch.data.HoraLocation
import com.nakshatra.watch.data.HoraSlot
import com.nakshatra.watch.data.HoraSnapshot
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.data.PanchangSnapshot
import com.nakshatra.watch.data.UpcomingTransition
import com.nakshatra.watch.ui.theme.AlertAmber
import com.nakshatra.watch.ui.theme.AlertAmberBg
import com.nakshatra.watch.ui.theme.AlertAmberBorder
import com.nakshatra.watch.ui.theme.HairlineBorder
import com.nakshatra.watch.ui.theme.HairlineDivider
import com.nakshatra.watch.ui.theme.InkMuted
import com.nakshatra.watch.ui.theme.InkPrimary
import com.nakshatra.watch.ui.theme.InkSecondary
import com.nakshatra.watch.ui.theme.PadaActive
import com.nakshatra.watch.ui.theme.PadaInactive
import com.nakshatra.watch.ui.theme.PadaPassed
import com.nakshatra.watch.ui.theme.PureWhite
import com.nakshatra.watch.ui.theme.SurfaceSubtle
import com.nakshatra.watch.ui.theme.YellowBorder
import com.nakshatra.watch.ui.theme.YellowBright
import com.nakshatra.watch.ui.theme.YellowPrimary
import com.nakshatra.watch.ui.theme.YellowSoft
import com.nakshatra.watch.ui.theme.YellowText
import com.nakshatra.watch.ui.theme.YellowTrack
import com.nakshatra.watch.viewmodel.NakshatraViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: NakshatraViewModel
) {
    val nakshatraInfo by viewModel.nakshatraInfo.collectAsState()
    val isMonitoringEnabled by viewModel.isMonitoringEnabled.collectAsState()
    val isNakshatraAlertEnabled by viewModel.isNakshatraAlertEnabled.collectAsState()
    val isPadaAlertEnabled by viewModel.isPadaAlertEnabled.collectAsState()
    val isHoraAlertEnabled by viewModel.isHoraAlertEnabled.collectAsState()
    val isForegroundActive by viewModel.isForegroundServiceActive.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showAllNakshatras by remember { mutableStateOf(false) }
    var expandedNakshatraId by remember { mutableStateOf<Int?>(null) }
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
                                        text = "Updated ${info.lastUpdatedFormatted} · ${info.panchang.varaName}",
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
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PureWhite
                    )
                )
                HorizontalDivider(color = HairlineDivider, thickness = 1.dp)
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
                CircularProgressIndicator(color = YellowPrimary, strokeWidth = 2.5.dp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 32.dp)
            ) {
                // 1. Hero Nakshatra, Pada & Progress
                item {
                    HeroNakshatraCard(info = info)
                }

                // 2. Planetary Hora & 24h Schedule
                item {
                    HoraCard(
                        hora = info.hora,
                        onSelectLocationClick = { showHoraLocationDialog = true }
                    )
                }

                // 3. Vedic Panchang & Solar-Lunar Phase
                item {
                    PanchangCard(panchang = info.panchang)
                }

                // 3. Astronomical Coordinates & Lunar Kinematics
                item {
                    AstronomicalTelemetryCard(info = info)
                }

                // 4. Complete Nakshatra Astrological Profile
                item {
                    NakshatraProfileCard(nakshatra = info.currentNakshatra, info = info)
                }

                // 5. Upcoming 5 Transitions Schedule
                item {
                    UpcomingScheduleCard(
                        info = info,
                        transitions = info.upcomingTransitions
                    )
                }

                // 6. Phone & Watch Notification Controls + Distinct Sound Tests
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

                // 7. Interactive 27 Nakshatras Reference Accordion
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showAllNakshatras = !showAllNakshatras },
                        color = PureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "All 27 Nakshatras Reference",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Tap any Nakshatra to inspect full attributes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                            Icon(
                                imageVector = if (showAllNakshatras) {
                                    Icons.Outlined.ExpandLess
                                } else {
                                    Icons.Outlined.ExpandMore
                                },
                                contentDescription = null,
                                tint = InkSecondary
                            )
                        }
                    }
                }

                if (showAllNakshatras) {
                    items(Nakshatra.ALL_27, key = { it.id }) { itemNakshatra ->
                        NakshatraListItem(
                            nakshatra = itemNakshatra,
                            isCurrent = itemNakshatra.index == info.currentNakshatra.index,
                            isExpanded = expandedNakshatraId == itemNakshatra.id,
                            onToggleExpand = {
                                expandedNakshatraId =
                                    if (expandedNakshatraId == itemNakshatra.id) null else itemNakshatra.id
                            }
                        )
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
            onSelectCity = { loc ->
                viewModel.setHoraLocation(loc)
                showHoraLocationDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Hora location updated to ${loc.name}")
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

@Composable
fun HeroNakshatraCard(info: NakshatraInfo) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top badges: Rashi + Lord + #Index
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = YellowSoft,
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(
                            text = "${info.rashiNameSa} · ${info.degreeInRashiDms}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = YellowText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        color = SurfaceSubtle,
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text(
                            text = "Lord: ${info.rashiLord}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "#${info.currentNakshatra.id}/27",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Nakshatra Title + Pada Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = info.currentNakshatra.nameEn,
                        style = MaterialTheme.typography.displayMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "${info.currentNakshatra.nameSa} · ${info.currentNakshatra.rulingPlanet}",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkSecondary,
                        fontWeight = FontWeight.Normal
                    )
                }

                Surface(
                    color = YellowSoft,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, YellowBorder)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "PADA ${info.currentPada}",
                            style = MaterialTheme.typography.labelSmall,
                            color = YellowText,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = info.currentPadaSyllable,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4-Segment Pada visual + Syllable labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (padaIdx in 1..4) {
                    val isActive = padaIdx == info.currentPada
                    val isPassed = padaIdx < info.currentPada
                    val segmentColor = when {
                        isActive -> PadaActive
                        isPassed -> PadaPassed
                        else -> PadaInactive
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(segmentColor)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$padaIdx·${info.currentNakshatra.syllableForPada(padaIdx)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActive) YellowText else InkMuted,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pada Progress & Navamsa D9 line
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceSubtle,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HairlineDivider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format(
                            Locale.US,
                            "Pada %d: %.1f%% · Navamsa %s",
                            info.currentPada,
                            info.padaProgressPercent,
                            info.navamsaSignSa
                        ),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Next P${info.nextPadaNumber} in ${info.timeUntilNextPadaFormatted}",
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nakshatra Overall Progress
            val animatedProgress by animateFloatAsState(
                targetValue = (info.progressPercent / 100f).coerceIn(0f, 1f),
                animationSpec = tween(500),
                label = "nakshatraProgress"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "Elapsed %.1f%% (%s)", info.progressPercent, info.degreesIntoNakshatraDms),
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Left ${info.degreesRemainingDms}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = YellowPrimary,
                trackColor = YellowTrack,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3-column Entry / Next / Total Duration strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceSubtle)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatCell(
                    label = "ENTERED",
                    value = info.enteredAtFormatted,
                    modifier = Modifier.weight(1f)
                )
                MiniStatCell(
                    label = "ENDS IN ${info.timeUntilTransitionFormatted}",
                    value = info.nextTransitionDayTimeFormatted,
                    valueColor = YellowText,
                    modifier = Modifier.weight(1.25f)
                )
                MiniStatCell(
                    label = "DURATION",
                    value = info.totalDurationFormatted,
                    modifier = Modifier.weight(0.75f),
                    alignEnd = true
                )
            }
        }
    }
}

@Composable
private fun MiniStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = InkPrimary,
    alignEnd: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PanchangCard(panchang: PanchangSnapshot) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "VEDIC PANCHANG",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )

                Surface(
                    color = YellowSoft,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(1.dp, YellowBorder)
                ) {
                    Text(
                        text = String.format(
                            Locale.US,
                            "%s %s · %.0f%%",
                            panchang.moonPhaseEmoji,
                            panchang.moonPhaseName,
                            panchang.moonIlluminationPercent
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tithi with progress bar
            PanchangProgressRow(
                label = "Tithi #${panchang.tithiNumber} (${panchang.paksha})",
                value = panchang.tithiName,
                progressPercent = panchang.tithiProgressPercent
            )

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 10.dp))

            // Nitya Yoga with quality pill + progress bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nitya Yoga #${panchang.yogaNumber}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = if (panchang.yogaQuality == "Auspicious") YellowSoft else AlertAmberBg,
                            shape = RoundedCornerShape(100.dp)
                        ) {
                            Text(
                                text = panchang.yogaQuality,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (panchang.yogaQuality == "Auspicious") YellowText else AlertAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%s · %.0f%%", panchang.yogaName, panchang.yogaProgressPercent),
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { (panchang.yogaProgressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = YellowPrimary,
                    trackColor = YellowTrack,
                    strokeCap = StrokeCap.Round
                )
            }

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 10.dp))

            AttributeRow("Karana", "${panchang.karanaName} (${panchang.karanaType})")
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow("Vara (Day Lord)", "${panchang.varaName} · ${panchang.varaLord}")
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow(
                "Sun Position",
                "${panchang.sunRashiNameSa} · ${panchang.sunNakshatra.nameEn} P${panchang.sunPada}"
            )
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow(
                "Lunar Age",
                String.format(Locale.US, "%.1f / 29.5 days", panchang.lunarAgeDays)
            )
        }
    }
}

@Composable
private fun PanchangProgressRow(
    label: String,
    value: String,
    progressPercent: Float
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = String.format(Locale.US, "%s · %.0f%%", value, progressPercent),
                style = MaterialTheme.typography.bodyMedium,
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = YellowPrimary,
            trackColor = YellowTrack,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
fun AstronomicalTelemetryCard(info: NakshatraInfo) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ASTRONOMICAL TELEMETRY",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )

                Surface(
                    color = SurfaceSubtle,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.2f°/day · %s",
                            info.moonSpeedDegPerDay,
                            info.moonSpeedCategory
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TelemetryCell(
                    label = "SIDEREAL MOON",
                    value = info.siderealLongitudeDms,
                    subValue = String.format(Locale.US, "%.4f°", info.siderealLongitude),
                    modifier = Modifier.weight(1f)
                )
                TelemetryCell(
                    label = "TROPICAL MOON",
                    value = info.tropicalLongitudeDms,
                    subValue = String.format(Locale.US, "%.4f°", info.tropicalLongitude),
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TelemetryCell(
                    label = "LAHIRI AYANAMSA",
                    value = info.ayanamsaDms,
                    subValue = String.format(Locale.US, "%.4f° (Chitra)", info.ayanamsa),
                    modifier = Modifier.weight(1f)
                )
                TelemetryCell(
                    label = "MOON ANGULAR SPEED",
                    value = String.format(Locale.US, "%.2f°/day", info.moonSpeedDegPerDay),
                    subValue = String.format(Locale.US, "%.3f°/hr", info.moonSpeedPerHour),
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TelemetryCell(
                    label = "SUN SIDEREAL LON",
                    value = info.panchang.sunSiderealLongitudeDms,
                    subValue = info.panchang.sunRashiName,
                    modifier = Modifier.weight(1f)
                )
                TelemetryCell(
                    label = "MOON–SUN ELONGATION",
                    value = info.panchang.elongationDms,
                    subValue = "Span ${info.currentNakshatra.formattedSpan}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TelemetryCell(
    label: String,
    value: String,
    subValue: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = subValue,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
    }
}

@Composable
fun NakshatraProfileCard(nakshatra: Nakshatra, info: NakshatraInfo) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "NAKSHATRA PROFILE",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )
                Surface(
                    color = YellowSoft,
                    shape = RoundedCornerShape(100.dp)
                ) {
                    Text(
                        text = nakshatra.muhurtaCategory,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            AttributeRow("Ruling Planet (Graha)", "${nakshatra.rulingPlanet} · ${nakshatra.rulingPlanetSa}")
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow("Presiding Deity", nakshatra.rulingDeity)
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow("Symbol", nakshatra.symbol)
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow("Gana (Temperament)", "${nakshatra.nature.englishName} · ${nakshatra.nature.devanagari}")
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow("Yoni (Animal)", nakshatra.yoni)
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow("Nadi · Guna", "${nakshatra.nadi} · ${nakshatra.guna}")
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow("Primary Rashi · Span", "${nakshatra.primaryRashi}\n${nakshatra.formattedSpan}")
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow("Navamsa (Current Pada)", "${info.navamsaSignSa} (${info.navamsaSignEn})")
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow(
                "4 Pada Syllables",
                nakshatra.padaSyllables.joinToString(" · ") { it.replace(" (", "\u00A0(") }
            )
        }
    }
}

@Composable
fun UpcomingScheduleCard(
    info: NakshatraInfo,
    transitions: List<UpcomingTransition>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "UPCOMING TRANSITIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                }

                if (info.isUpcomingTransition) {
                    Surface(
                        color = AlertAmberBg,
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(1.dp, AlertAmberBorder)
                    ) {
                        Text(
                            text = "Changing < 1h",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = AlertAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            transitions.forEachIndexed { idx, item ->
                val isImmediateNext = idx == 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isImmediateNext) YellowPrimary else HairlineBorder)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${item.nakshatra.id} ${item.nakshatra.nameEn} (${item.nakshatra.nameSa})",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkPrimary,
                            fontWeight = if (isImmediateNext) FontWeight.SemiBold else FontWeight.Medium
                        )
                        Text(
                            text = "${item.nakshatra.rulingPlanet} · ${item.nakshatra.muhurtaCategory}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = item.startDateTimeFormatted,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isImmediateNext) YellowText else InkPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "Span ~${item.durationFormatted}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                if (idx < transitions.lastIndex) {
                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
fun AttributeRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            modifier = Modifier.weight(0.95f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = InkPrimary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.35f)
        )
    }
}

@Composable
fun HoraCard(
    hora: HoraSnapshot,
    onSelectLocationClick: () -> Unit
) {
    var showFullSchedule by remember { mutableStateOf(false) }
    val current = hora.currentHora
    val next = hora.nextHora
    val periodLabel = if (current.isDayHora) "Day Hora ${current.periodNumber}/12" else "Night Hora ${current.periodNumber}/12"
    val animatedProgress by animateFloatAsState(
        targetValue = (hora.progressPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "horaProgress"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row: Title + Location chip + Period pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "PLANETARY HORA",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable(onClick = onSelectLocationClick),
                        color = SurfaceSubtle,
                        shape = RoundedCornerShape(100.dp),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = "Change Location",
                                tint = YellowText,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = hora.location.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    color = YellowSoft,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(1.dp, YellowBorder)
                ) {
                    Text(
                        text = periodLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Active Hora Ruler + Countdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${current.planet.englishName} (${current.planet.sanskritName})",
                            style = MaterialTheme.typography.headlineMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = if (current.planet.quality == "Cautious") AlertAmberBg else YellowSoft,
                            shape = RoundedCornerShape(100.dp)
                        ) {
                            Text(
                                text = current.planet.quality,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (current.planet.quality == "Cautious") AlertAmber else YellowText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = current.planet.guidance,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "in ${hora.remainingFormatted}",
                        style = MaterialTheme.typography.titleLarge,
                        color = YellowText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "until ${current.endTimeFormatted}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Hora Progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${current.startTimeFormatted} – ${current.endTimeFormatted} · ${current.durationMinutes}m span",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
                Text(
                    text = String.format(Locale.US, "%.0f%%", hora.progressPercent),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = YellowPrimary,
                trackColor = YellowTrack,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Next Hora & Solar Sunrise/Sunset strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceSubtle)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatCell(
                    label = "NEXT HORA",
                    value = "${next.planet.englishName} (${next.planet.sanskritName})",
                    valueColor = YellowText,
                    modifier = Modifier.weight(1.1f)
                )
                MiniStatCell(
                    label = "SUNRISE",
                    value = hora.sunriseFormatted,
                    modifier = Modifier.weight(0.75f)
                )
                MiniStatCell(
                    label = "SUNSET",
                    value = hora.sunsetFormatted,
                    modifier = Modifier.weight(0.75f),
                    alignEnd = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Toggleable Full 24-Hour Hora Schedule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showFullSchedule = !showFullSchedule }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = YellowText,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "24-Hora Schedule · ${hora.vedicVaraName.substringBefore(" (")}",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (showFullSchedule) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = null,
                    tint = InkSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = showFullSchedule) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        text = "DAY HORAS · ${hora.sunriseFormatted} – ${hora.sunsetFormatted}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    hora.daySchedule.filter { it.isDayHora }.forEach { slot ->
                        HoraSlotRow(slot = slot, isCurrent = slot.indexInDay == current.indexInDay)
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "NIGHT HORAS · ${hora.sunsetFormatted} – ${hora.nextSunriseFormatted}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    hora.daySchedule.filter { !it.isDayHora }.forEach { slot ->
                        HoraSlotRow(slot = slot, isCurrent = slot.indexInDay == current.indexInDay)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HoraSlotRow(
    slot: HoraSlot,
    isCurrent: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = if (isCurrent) YellowSoft else PureWhite,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (isCurrent) 1.2.dp else 1.dp,
            color = if (isCurrent) YellowPrimary else HairlineDivider
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${if (slot.isDayHora) "D" else "N"}${slot.periodNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCurrent) YellowText else InkMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(26.dp)
                )
                Text(
                    text = "${slot.planet.englishName} (${slot.planet.sanskritName})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                )
                if (isCurrent) {
                    Surface(
                        color = YellowBright,
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(
                            text = "NOW",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = "${slot.startTimeFormatted} – ${slot.endTimeFormatted}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isCurrent) YellowText else InkSecondary,
                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun HoraLocationDialog(
    currentLocation: HoraLocation,
    onDismiss: () -> Unit,
    onSelectCity: (HoraLocation) -> Unit,
    onUseTimezoneDefault: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredCities = remember(query) {
        if (query.isBlank()) HoraLocation.PRESET_CITIES
        else HoraLocation.PRESET_CITIES.filter { it.name.contains(query.trim(), ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Column {
                Text(
                    text = "Hora City",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select city for Sunrise, Sunset & 24 Hora spans",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onUseTimezoneDefault,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, YellowBorder)
                ) {
                    Text("Reset to Default (New Delhi, IN)", color = InkPrimary, maxLines = 1)
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search city...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredCities, key = { it.name }) { city ->
                        val isSelected = city.name == currentLocation.name
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectCity(city) },
                            color = if (isSelected) YellowSoft else SurfaceSubtle,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) YellowPrimary else HairlineDivider
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = city.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = String.format(Locale.US, "%.2f°, %.2f°", city.latitude, city.longitude),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = InkPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun WatchControlCard(
    info: NakshatraInfo,
    isMonitoringEnabled: Boolean,
    isNakshatraAlertEnabled: Boolean,
    isPadaAlertEnabled: Boolean,
    isHoraAlertEnabled: Boolean,
    isForegroundActive: Boolean,
    onToggleMonitoring: (Boolean) -> Unit,
    onToggleNakshatraAlert: (Boolean) -> Unit,
    onTogglePadaAlert: (Boolean) -> Unit,
    onToggleHoraAlert: (Boolean) -> Unit,
    onToggleForeground: (Boolean) -> Unit,
    onTestNakshatraNotification: () -> Unit,
    onTestPadaNotification: () -> Unit,
    onTestHoraNotification: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Watch,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PHONE & WATCH ALERTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AlertToggleRow(
                title = "Nakshatra Change Alert",
                subtitle = "Sound: Deep Temple Bell · double vibration",
                checked = isNakshatraAlertEnabled,
                onCheckedChange = onToggleNakshatraAlert
            )

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AlertToggleRow(
                title = "Pada Change Alert",
                subtitle = "Sound: Crisp Crystal Chime · light pulse",
                checked = isPadaAlertEnabled,
                onCheckedChange = onTogglePadaAlert
            )

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AlertToggleRow(
                title = "Planetary Hora Alert",
                subtitle = "Notify when Hora planet shifts (~every hour)",
                checked = isHoraAlertEnabled,
                onCheckedChange = onToggleHoraAlert
            )

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AlertToggleRow(
                title = "Background Exact Alarms",
                subtitle = "30m checks + exact transition alarms",
                checked = isMonitoringEnabled,
                onCheckedChange = onToggleMonitoring
            )

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AlertToggleRow(
                title = "Live Status Notification",
                subtitle = "Pin current Nakshatra & Hora for watch mirroring",
                checked = isForegroundActive,
                onCheckedChange = onToggleForeground
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Watch Notification Mirror Preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = YellowSoft.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, YellowBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "LIVE STATUS PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = info.watchNotificationTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = info.watchNotificationBody,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTestNakshatraNotification,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = YellowBright,
                        contentColor = InkPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Test Nakshatra",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onTestPadaNotification,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = YellowSoft,
                        contentColor = InkPrimary
                    ),
                    border = BorderStroke(1.dp, YellowBorder),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = YellowText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Test Pada",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onTestHoraNotification,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = YellowText
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Test Hora Notification",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AlertToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = InkPrimary,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = YellowPrimary,
                uncheckedThumbColor = PureWhite,
                uncheckedTrackColor = HairlineBorder,
                uncheckedBorderColor = HairlineBorder
            )
        )
    }
}

@Composable
fun NakshatraListItem(
    nakshatra: Nakshatra,
    isCurrent: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggleExpand),
        color = if (isCurrent) YellowSoft else PureWhite,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isCurrent) 1.5.dp else 1.dp,
            color = if (isCurrent) YellowPrimary else HairlineBorder
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (isCurrent) YellowPrimary else SurfaceSubtle)
                        .border(
                            width = if (isCurrent) 0.dp else 1.dp,
                            color = HairlineBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${nakshatra.id}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCurrent) InkPrimary else InkSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${nakshatra.nameEn} (${nakshatra.nameSa})",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isCurrent) YellowText else InkPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${nakshatra.rulingPlanet} · ${nakshatra.formattedSpan} · ${nakshatra.muhurtaCategory}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }

                if (isCurrent) {
                    Surface(
                        color = YellowBright,
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(bottom = 8.dp))
                    AttributeRow("Deity", nakshatra.rulingDeity)
                    Spacer(modifier = Modifier.height(4.dp))
                    AttributeRow("Symbol", nakshatra.symbol)
                    Spacer(modifier = Modifier.height(4.dp))
                    AttributeRow("Gana · Yoni", "${nakshatra.nature.englishName} · ${nakshatra.yoni}")
                    Spacer(modifier = Modifier.height(4.dp))
                    AttributeRow("Nadi · Guna", "${nakshatra.nadi} · ${nakshatra.guna}")
                    Spacer(modifier = Modifier.height(4.dp))
                    AttributeRow("Rashi", nakshatra.primaryRashi)
                    Spacer(modifier = Modifier.height(4.dp))
                    AttributeRow("Pada Syllables", nakshatra.padaSyllables.joinToString(" · "))
                }
            }
        }
    }
}
