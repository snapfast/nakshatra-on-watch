package com.nakshatra.watch.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.data.PadaDetail
import com.nakshatra.watch.data.PadaKnowledge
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
import com.nakshatra.watch.ui.theme.YellowSoft
import com.nakshatra.watch.ui.theme.YellowText

/**
 * Interactive active-Nakshatra Pada study guide displayed at the top of the Details tab.
 * Defaults to the currently active Pada and lets users browse P1–P4 of the current Nakshatra.
 */
@Composable
fun PadaKnowledgeCard(info: NakshatraInfo) {
    var selectedPada by remember(info.currentNakshatra.id) { mutableIntStateOf(info.currentPada) }
    LaunchedEffect(info.currentNakshatra.id, info.currentPada) {
        selectedPada = info.currentPada
    }

    val detail = remember(info.currentNakshatra.id, selectedPada) {
        PadaKnowledge.getPadaDetail(info.currentNakshatra, selectedPada)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite
    ) {
        Column(modifier = Modifier.padding(horizontal = 2.dp, vertical = 12.dp)) {
            // Header: PADA KNOWLEDGE + gray arc chip | yellow #global/108 pill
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
                        text = "PADA KNOWLEDGE",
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
                            text = info.currentNakshatra.nameEn,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    color = YellowSoft,
                    shape = RoundedCornerShape(100.dp),
                    border = BorderStroke(1.dp, YellowBorder)
                ) {
                    Text(
                        text = "#${detail.globalPadaNumber}/108",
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

            // 4-Pada quick switcher (P1..P4)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (p in 1..4) {
                    val isSelected = p == selectedPada
                    val isLive = p == info.currentPada
                    val syl = info.currentNakshatra.syllableForPada(p).substringBefore(" ")
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedPada = p },
                        color = if (isSelected) YellowSoft else SurfaceSubtle,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.dp else 1.dp,
                            color = if (isSelected) YellowBorder else HairlineDivider
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isLive) "P$p · LIVE" else "P$p",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) YellowText else InkMuted,
                                fontWeight = if (isSelected || isLive) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                            Text(
                                text = syl,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) InkPrimary else InkSecondary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PadaDetailContent(detail = detail, showCompactHeader = false)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PadaDetailContent(
    detail: PadaDetail,
    showCompactHeader: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (showCompactHeader) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PADA ${detail.pada} · ${detail.syllable}",
                    style = MaterialTheme.typography.labelSmall,
                    color = YellowText,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Text(
                    text = "#${detail.globalPadaNumber}/108 · ${detail.rashiSpanFormatted}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Archetype title + Classical flags (Pushkara, Vargottama, Gandanta)
        Text(
            text = detail.archetype,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = SurfaceSubtle,
                shape = RoundedCornerShape(100.dp),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Text(
                    text = "${detail.purushartha.title} (${detail.purushartha.devanagari})",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (detail.isPushkaraNavamsa) {
                PadaSpecialBadge("Pushkara Navamsa", YellowSoft, YellowBorder, YellowText)
            }
            if (detail.isVargottama) {
                PadaSpecialBadge("Vargottama (D1=D9)", YellowSoft, YellowBorder, YellowText)
            }
            if (detail.isGandanta) {
                PadaSpecialBadge("Gandanta Knot", AlertAmberBg, AlertAmberBorder, AlertAmber)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Enriching classical knowledge paragraph
        Text(
            text = detail.summary,
            style = MaterialTheme.typography.bodyLarge,
            color = InkPrimary,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Focus: ${detail.focus}",
            style = MaterialTheme.typography.bodyMedium,
            color = YellowText,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Compact 2x2 Navamsa / Rashi / Element / Purushartha metadata strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceSubtle)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatCell(
                    label = "NAVAMSA (D9)",
                    value = "${detail.navamsaSign.nameSa} · ${detail.navamsaSign.lord}",
                    modifier = Modifier.weight(1f)
                )
                MiniStatCell(
                    label = "RASHI ARC",
                    value = detail.rashiSpanFormatted,
                    modifier = Modifier.weight(1f),
                    alignEnd = true
                )
            }
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatCell(
                    label = "ELEMENT & MODALITY",
                    value = "${detail.navamsaSign.element.english} · ${detail.navamsaSign.modality}",
                    modifier = Modifier.weight(1f)
                )
                MiniStatCell(
                    label = "SYLLABLE & ARC",
                    value = "${detail.syllable} · ${detail.siderealSpanFormatted}",
                    modifier = Modifier.weight(1f),
                    alignEnd = true
                )
            }
        }

        // Concise classical legend notes for special badges if present
        if (detail.isPushkaraNavamsa || detail.isVargottama || detail.isGandanta) {
            Spacer(modifier = Modifier.height(8.dp))
            val notes = buildList {
                if (detail.isPushkaraNavamsa) add("Pushkara Navamsa: 1 of 24 classically nourishing, auspicious padas.")
                if (detail.isVargottama) add("Vargottama: Planet shares the same sign in D1 Rashi and D9 Navamsa.")
                if (detail.isGandanta) add("Gandanta: Karmic junction between water and fire signs requiring calm discernment.")
            }
            Text(
                text = notes.joinToString("\n"),
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun PadaSpecialBadge(
    label: String,
    bgColor: androidx.compose.ui.graphics.Color,
    borderColor: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(100.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}
