package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.MatchRegistration
import com.example.model.MatchStatus
import com.example.model.TournamentMatch
import com.example.ui.components.GlowCard
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBorder
import com.example.ui.theme.HotRed
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrizeGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResultsScreen(
    matches: List<TournamentMatch>,
    lang: AppLanguage
) {
    val finished = matches.filter { it.status == MatchStatus.FINISHED.key || it.winnersSummary.isNotEmpty() }

    if (finished.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            GlowCard {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_arena),
                    contentDescription = AppStrings.tabResults(lang),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = AppStrings.str(
                        lang,
                        "ম্যাচ শেষ হলে এখানে বিজয়ীদের তালিকা ও পুরস্কার দেখা যাবে।",
                        "Match winners and prize payouts will appear here once finished."
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(finished, key = { it.id }) { match ->
            GlowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(match.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text(match.scheduledLabel, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                    }
                    Surface(color = PrizeGold, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            "#${match.matchNumber}",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (match.winnersSummary.isEmpty()) {
                    Text(
                        AppStrings.str(lang, "ফলাফল প্রস্তুত হচ্ছে...", "Results pending..."),
                        color = MutedText
                    )
                } else {
                    match.winnersSummary.forEach { line ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = PrizeGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(text = line, style = MaterialTheme.typography.bodyLarge, color = PureWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyMatchesScreen(
    registrations: List<MatchRegistration>,
    matches: List<TournamentMatch>,
    lang: AppLanguage,
    onRoomClick: (TournamentMatch) -> Unit,
    onGroupClick: (TournamentMatch) -> Unit
) {
    if (registrations.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            GlowCard {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_arena),
                    contentDescription = AppStrings.tabMyMatches(lang),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = AppStrings.str(
                        lang,
                        "আপনি এখনো কোনো ম্যাচে যোগ দেননি। খেলুন ট্যাব থেকে ম্যাচে যোগ দিন!",
                        "You haven't joined any matches yet. Join a tournament from the Play tab!"
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    val matchById = matches.associateBy { it.id }
    val dateFmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(registrations, key = { "${it.matchId}_${it.userId}" }) { reg ->
            val match = matchById[reg.matchId]
            val joinTimeStr = reg.joinedAt?.toDate()?.let { dateFmt.format(it) } ?: dateFmt.format(Date())

            GlowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = match?.title ?: AppStrings.str(lang, "টুর্নামেন্ট ম্যাচ", "Tournament Match"),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(color = PrizeGold, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            "#${match?.matchNumber ?: "-"}",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                InfoLine(AppStrings.str(lang, "শুরুর সময়", "Start Time"), match?.scheduledLabel ?: "-")
                InfoLine(AppStrings.str(lang, "যোগদানের সময়", "Join Time"), joinTimeStr)
                InfoLine(AppStrings.str(lang, "স্লট", "Slot"), reg.slotLabel)
                InfoLine(AppStrings.ignLabel(lang), reg.inGameName)
                InfoLine(AppStrings.entryFee(lang), "৳${reg.entryFee}", PrizeGold)
                InfoLine(
                    AppStrings.str(lang, "জিতলে / প্রাপ্ত পুরস্কার", "Winnings"),
                    if (reg.prizeWon > 0) "৳${reg.prizeWon}" else AppStrings.str(lang, "৳০ (অপেক্ষমাণ)", "৳0 (Pending)"),
                    if (reg.prizeWon > 0) SuccessGreen else MutedText
                )

                Spacer(Modifier.height(6.dp))
                Surface(
                    color = if (reg.paid) SuccessGreen.copy(alpha = 0.2f) else HotRed.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (reg.paid) AppStrings.str(lang, "পেমেন্ট নিশ্চিত ✓", "Payment Confirmed ✓")
                        else AppStrings.str(lang, "পেমেন্ট যাচাই অপেক্ষমাণ", "Payment Verification Pending"),
                        color = if (reg.paid) SuccessGreen else HotRed,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (match != null) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { onRoomClick(match) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(AppStrings.roomBtn(lang))
                        }
                        if (reg.paid) {
                            OutlinedButton(
                                onClick = { onGroupClick(match) },
                                border = BorderStroke(1.dp, ElectricBlueBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Group, contentDescription = null, tint = PrizeGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(AppStrings.groupBtn(lang), color = PureWhite)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, valueColor: Color = PureWhite) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MutedText)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}
