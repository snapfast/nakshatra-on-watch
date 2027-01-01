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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.ui.theme.HairlineBorder
import com.nakshatra.watch.ui.theme.HairlineDivider
import com.nakshatra.watch.ui.theme.InkMuted
import com.nakshatra.watch.ui.theme.InkPrimary
import com.nakshatra.watch.ui.theme.PureWhite
import com.nakshatra.watch.ui.theme.SurfaceSubtle
import java.util.Locale

@Composable
fun AstronomicalTelemetryCard(info: NakshatraInfo) {
    val phaseDirection = if (info.panchang.elongationDegrees in 0.0..180.0) "Waxing" else "Waning"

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
                    subValue = "Span ${info.currentNakshatra.formattedSpan}",
                    modifier = Modifier.weight(1f)
                )
                TelemetryCell(
                    label = "TROPICAL MOON",
                    value = info.tropicalLongitudeDms,
                    subValue = String.format(Locale.US, "%.4f° (Sayana)", info.tropicalLongitude),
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
                    subValue = "$phaseDirection · ${info.panchang.moonPhaseName}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
