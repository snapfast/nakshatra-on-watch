package com.nakshatra.watch.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nakshatra.watch.data.PanchangSnapshot
import com.nakshatra.watch.ui.theme.AlertAmber
import com.nakshatra.watch.ui.theme.AlertAmberBg
import com.nakshatra.watch.ui.theme.HairlineDivider
import com.nakshatra.watch.ui.theme.InkMuted
import com.nakshatra.watch.ui.theme.InkPrimary
import com.nakshatra.watch.ui.theme.InkSecondary
import com.nakshatra.watch.ui.theme.PureWhite
import com.nakshatra.watch.ui.theme.YellowBorder
import com.nakshatra.watch.ui.theme.YellowPrimary
import com.nakshatra.watch.ui.theme.YellowSoft
import com.nakshatra.watch.ui.theme.YellowText
import com.nakshatra.watch.ui.theme.YellowTrack
import java.util.Locale

@Composable
fun PanchangCard(panchang: PanchangSnapshot) {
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
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        MoonPhaseIcon(elongationDegrees = panchang.elongationDegrees, size = 12.dp)
                        Text(
                            text = String.format(
                                Locale.US,
                                "%s · %.0f%%",
                                panchang.moonPhaseName,
                                panchang.moonIlluminationPercent
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = YellowText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PanchangProgressRow(
                label = "Tithi #${panchang.tithiNumber} (${panchang.paksha})",
                value = panchang.tithiName,
                progressPercent = panchang.tithiProgressPercent
            )

            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 10.dp))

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
