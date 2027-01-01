package com.nakshatra.watch.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.data.PadaKnowledge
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

@Composable
fun NakshatraListItem(
    nakshatra: Nakshatra,
    isCurrent: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val padas = remember(nakshatra.id) { PadaKnowledge.allPadasFor(nakshatra) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggleExpand),
        color = if (isCurrent) YellowSoft else SurfaceSubtle,
        shape = RoundedCornerShape(12.dp),
        border = if (isCurrent) BorderStroke(1.dp, YellowBorder) else null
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
                        .background(if (isCurrent) YellowPrimary else PureWhite)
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

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = HairlineBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "ALL 4 PADAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    padas.forEachIndexed { idx, detail ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = PureWhite,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HairlineDivider)
                        ) {
                            Box(modifier = Modifier.padding(10.dp)) {
                                PadaDetailContent(detail = detail, showCompactHeader = true)
                            }
                        }
                        if (idx < padas.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}
