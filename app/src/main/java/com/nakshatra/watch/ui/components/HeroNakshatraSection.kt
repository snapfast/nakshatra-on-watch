package com.nakshatra.watch.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.ui.format.TimeFormatters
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
import com.nakshatra.watch.ui.theme.YellowPrimary
import com.nakshatra.watch.ui.theme.YellowSoft
import com.nakshatra.watch.ui.theme.YellowText
import com.nakshatra.watch.ui.theme.YellowTrack
import java.util.Locale

@Composable
fun HeroNakshatraCard(info: NakshatraInfo) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 12.dp)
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

            // Pada Progress & Navamsa D9 line (avoids duplicate countdown on Pada 4)
            val padaRightLabel = if (info.currentPada < 4) {
                "Next P${info.nextPadaNumber} in ${info.timeUntilNextPadaFormatted}"
            } else {
                "Next: ${info.nextNakshatra.nameEn}"
            }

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
                        text = padaRightLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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

            // 3-column Entry / Next / Total Duration strip (respects 12h/24h system setting)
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
                    value = TimeFormatters.formatDayAndClock(context, info.enteredAtEpochMillis),
                    modifier = Modifier.weight(1f)
                )
                MiniStatCell(
                    label = "ENDS IN ${info.timeUntilTransitionFormatted}",
                    value = TimeFormatters.formatDayAndClock(context, info.nextTransitionEpochMillis),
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
