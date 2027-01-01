package com.nakshatra.watch.ui.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.data.UpcomingTransition
import com.nakshatra.watch.ui.format.TimeFormatters
import com.nakshatra.watch.ui.theme.AlertAmber
import com.nakshatra.watch.ui.theme.AlertAmberBg
import com.nakshatra.watch.ui.theme.AlertAmberBorder
import com.nakshatra.watch.ui.theme.HairlineBorder
import com.nakshatra.watch.ui.theme.HairlineDivider
import com.nakshatra.watch.ui.theme.InkMuted
import com.nakshatra.watch.ui.theme.InkPrimary
import com.nakshatra.watch.ui.theme.InkSecondary
import com.nakshatra.watch.ui.theme.PureWhite
import com.nakshatra.watch.ui.theme.YellowPrimary
import com.nakshatra.watch.ui.theme.YellowText

@Composable
fun UpcomingScheduleCard(
    info: NakshatraInfo,
    transitions: List<UpcomingTransition>
) {
    val context = LocalContext.current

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
                            text = "#${item.nakshatra.id} ${item.nakshatra.nameEn}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkPrimary,
                            fontWeight = if (isImmediateNext) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.nakshatra.nameSa} · ${item.nakshatra.rulingPlanet} · ${item.nakshatra.muhurtaCategory}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = TimeFormatters.formatDayAndClock(context, item.startEpochMillis),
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
