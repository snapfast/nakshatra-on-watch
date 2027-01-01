package com.nakshatra.watch.ui.components

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.ui.theme.AlertAmber
import com.nakshatra.watch.ui.theme.AlertAmberBg
import com.nakshatra.watch.ui.theme.AlertAmberBorder
import com.nakshatra.watch.ui.theme.HairlineBorder
import com.nakshatra.watch.ui.theme.HairlineDivider
import com.nakshatra.watch.ui.theme.InkMuted
import com.nakshatra.watch.ui.theme.InkPrimary
import com.nakshatra.watch.ui.theme.InkSecondary
import com.nakshatra.watch.ui.theme.PureWhite
import com.nakshatra.watch.ui.theme.SurfaceSubtle
import com.nakshatra.watch.ui.theme.YellowBorder
import com.nakshatra.watch.ui.theme.YellowPrimary
import com.nakshatra.watch.ui.theme.YellowSoft
import com.nakshatra.watch.ui.theme.YellowText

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
    val context = LocalContext.current
    val isBatteryUnrestricted = remember(context) { isIgnoringBatteryOptimizations(context) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite
    ) {
        Column(modifier = Modifier.padding(horizontal = 2.dp, vertical = 12.dp)) {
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

            Spacer(modifier = Modifier.height(16.dp))

            // Background reliability hint for OEM battery killers
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = !isBatteryUnrestricted) {
                        openBatteryOptimizationSettings(context)
                    },
                color = if (isBatteryUnrestricted) SurfaceSubtle else AlertAmberBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (isBatteryUnrestricted) HairlineBorder else AlertAmberBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isBatteryUnrestricted) Icons.Outlined.CheckCircle else Icons.Outlined.BatteryAlert,
                        contentDescription = null,
                        tint = if (isBatteryUnrestricted) YellowText else AlertAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBatteryUnrestricted) {
                                "Battery optimization unrestricted"
                            } else {
                                "Battery optimization active"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isBatteryUnrestricted) {
                                "Alarms can fire reliably in the background."
                            } else {
                                "Tap to open battery settings if OEM delays alerts."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Watch Notification Mirror Preview (uses crisp Canvas MoonPhaseIcon)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = YellowSoft.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, YellowBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "LIVE STATUS PREVIEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = YellowText,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MoonPhaseIcon(elongationDegrees = info.panchang.elongationDegrees, size = 14.dp)
                        Text(
                            text = info.currentNakshatra.nameEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = info.watchNotificationBody,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Compact Sound Test Strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = null,
                    tint = InkMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "TEST SOUNDS",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactTestButton(
                    label = "Nakshatra",
                    onClick = onTestNakshatraNotification,
                    modifier = Modifier.weight(1f)
                )
                CompactTestButton(
                    label = "Pada",
                    onClick = onTestPadaNotification,
                    modifier = Modifier.weight(1f)
                )
                CompactTestButton(
                    label = "Hora",
                    onClick = onTestHoraNotification,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CompactTestButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HairlineBorder),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = InkPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
                uncheckedBorderColor = InkMuted.copy(alpha = 0.35f)
            )
        )
    }
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: true
    } else {
        true
    }
}

private fun openBatteryOptimizationSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            // Device OEM does not expose battery optimization settings screen
        }
    }
}
