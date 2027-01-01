package com.nakshatra.watch.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nakshatra.watch.data.HoraLocation
import com.nakshatra.watch.data.HoraSlot
import com.nakshatra.watch.data.HoraSnapshot
import com.nakshatra.watch.ui.format.TimeFormatters
import com.nakshatra.watch.ui.theme.HairlineBorder
import com.nakshatra.watch.ui.theme.HairlineDivider
import com.nakshatra.watch.ui.theme.InkMuted
import com.nakshatra.watch.ui.theme.InkPrimary
import com.nakshatra.watch.ui.theme.InkSecondary
import com.nakshatra.watch.ui.theme.PureWhite
import com.nakshatra.watch.ui.theme.SurfaceSubtle
import com.nakshatra.watch.ui.theme.YellowBorder
import com.nakshatra.watch.ui.theme.YellowBright
import com.nakshatra.watch.ui.theme.YellowPrimary
import com.nakshatra.watch.ui.theme.YellowSoft
import com.nakshatra.watch.ui.theme.YellowText
import com.nakshatra.watch.ui.theme.YellowTrack
import java.util.Locale

@Composable
fun HoraCard(
    hora: HoraSnapshot,
    onSelectLocationClick: () -> Unit
) {
    val context = LocalContext.current
    var showFullSchedule by remember { mutableStateOf(false) }
    val current = hora.currentHora
    val next = hora.nextHora
    val periodLabel = if (current.isDayHora) "Day ${current.periodNumber}/12" else "Night ${current.periodNumber}/12"
    val animatedProgress by animateFloatAsState(
        targetValue = (hora.progressPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "horaProgress"
    )

    val sunriseStr = TimeFormatters.formatClock(context, hora.sunriseEpochMillis)
    val sunsetStr = TimeFormatters.formatClock(context, hora.sunsetEpochMillis)
    val nextSunriseStr = TimeFormatters.formatClock(context, hora.nextSunriseEpochMillis)
    val currentEndStr = TimeFormatters.formatClock(context, current.endEpochMillis)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite
    ) {
        Column(modifier = Modifier.padding(horizontal = 2.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "HORA",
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
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = hora.location.name.substringBefore(","),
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
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${current.planet.englishName} (${current.planet.sanskritName})",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Next ${next.planet.englishName} · ${current.durationMinutes}m hora",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                        text = "until $currentEndStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = YellowPrimary,
                trackColor = YellowTrack,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { showFullSchedule = !showFullSchedule }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sunrise $sunriseStr · Sunset $sunsetStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "24h",
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (showFullSchedule) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (showFullSchedule) "Hide schedule" else "Show 24-hour schedule",
                        tint = YellowText,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            AnimatedVisibility(visible = showFullSchedule) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        text = "DAY HORAS · $sunriseStr – $sunsetStr",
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
                        text = "NIGHT HORAS · $sunsetStr – $nextSunriseStr",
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
    val context = LocalContext.current
    val startStr = TimeFormatters.formatClock(context, slot.startEpochMillis)
    val endStr = TimeFormatters.formatClock(context, slot.endEpochMillis)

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
                text = "$startStr – $endStr",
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
                    Text("Default: New Delhi, IN", color = InkPrimary, maxLines = 1)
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
