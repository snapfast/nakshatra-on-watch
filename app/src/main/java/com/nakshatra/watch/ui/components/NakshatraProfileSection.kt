package com.nakshatra.watch.ui.components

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
import com.nakshatra.watch.data.Nakshatra
import com.nakshatra.watch.data.NakshatraInfo
import com.nakshatra.watch.ui.theme.HairlineDivider
import com.nakshatra.watch.ui.theme.InkMuted
import com.nakshatra.watch.ui.theme.PureWhite
import com.nakshatra.watch.ui.theme.YellowSoft
import com.nakshatra.watch.ui.theme.YellowText

@Composable
fun NakshatraProfileCard(nakshatra: Nakshatra, info: NakshatraInfo) {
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

            AttributeRow("Navamsa (D9)", "${info.navamsaSignSa} · ${info.navamsaSignEn}")
            HorizontalDivider(color = HairlineDivider, modifier = Modifier.padding(vertical = 8.dp))

            AttributeRow(
                "4 Pada Syllables",
                nakshatra.padaSyllables.joinToString(" · ") { it.replace(" (", "\u00A0(") }
            )
        }
    }
}
