package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.MatchMode
import com.example.model.MatchRegistration
import com.example.model.MatchStatus
import com.example.model.TournamentMatch
import com.example.ui.components.BrushModeCard
import com.example.ui.components.GlowCard
import com.example.ui.components.formatCountdown
import com.example.ui.theme.BrushDisplayFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBorder
import com.example.ui.theme.HotRed
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrizeGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

private data class BannerSlide(
    val imageRes: Int,
    val title: String,
    val subtitle: String
)

@Composable
fun PlayScreen(
    matches: List<TournamentMatch>,
    lang: AppLanguage,
    onSelectMode: (MatchMode) -> Unit,
    onNoMatches: (String) -> Unit
) {
    val slides = listOf(
        BannerSlide(R.drawable.img_hero_banner, AppStrings.banner1Title(lang), AppStrings.banner1Sub(lang)),
        BannerSlide(R.drawable.img_banner_prize, AppStrings.banner2Title(lang), AppStrings.banner2Sub(lang)),
        BannerSlide(R.drawable.img_banner_squad, AppStrings.banner3Title(lang), AppStrings.banner3Sub(lang))
    )
    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(Unit) {
        while (true) {
            delay(4000L)
            val next = (pagerState.currentPage + 1) % slides.size
            pagerState.animateScrollToPage(next)
        }
    }

    fun openModeCount(mode: MatchMode): Int =
        matches.count { it.mode == mode.key && it.status != MatchStatus.FINISHED.key }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) { page ->
                    val slide = slides[page]
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = slide.imageRes),
                            contentDescription = slide.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color(0xD905060F))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = slide.title,
                                fontFamily = BrushDisplayFont,
                                fontSize = 20.sp,
                                color = PureWhite
                            )
                            Text(
                                text = slide.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PrizeGold,
                                maxLines = 2
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(slides.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (active) 9.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) ElectricBlue else MutedText.copy(alpha = 0.4f))
                        )
                    }
                }
            }
        }

        item {
            SectionTitle(AppStrings.sectionBrMatch(lang))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                val soloCount = openModeCount(MatchMode.BR_SOLO)
                val duoCount = openModeCount(MatchMode.BR_DUO)
                BrushModeCard(
                    mode = MatchMode.BR_SOLO,
                    matchCount = soloCount,
                    lang = lang,
                    onClick = {
                        if (soloCount > 0) onSelectMode(MatchMode.BR_SOLO)
                        else onNoMatches(AppStrings.noMatches(lang))
                    },
                    modifier = Modifier.weight(1f)
                )
                BrushModeCard(
                    mode = MatchMode.BR_DUO,
                    matchCount = duoCount,
                    lang = lang,
                    onClick = {
                        if (duoCount > 0) onSelectMode(MatchMode.BR_DUO)
                        else onNoMatches(AppStrings.noMatches(lang))
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionTitle(AppStrings.sectionSquadMatch(lang))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                val proCount = openModeCount(MatchMode.BR_PRO_LEAGUE)
                val csCount = openModeCount(MatchMode.CLASH_SQUAD)
                BrushModeCard(
                    mode = MatchMode.BR_PRO_LEAGUE,
                    matchCount = proCount,
                    lang = lang,
                    onClick = {
                        if (proCount > 0) onSelectMode(MatchMode.BR_PRO_LEAGUE)
                        else onNoMatches(AppStrings.noMatches(lang))
                    },
                    modifier = Modifier.weight(1f)
                )
                BrushModeCard(
                    mode = MatchMode.CLASH_SQUAD,
                    matchCount = csCount,
                    lang = lang,
                    onClick = {
                        if (csCount > 0) onSelectMode(MatchMode.CLASH_SQUAD)
                        else onNoMatches(AppStrings.noMatches(lang))
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionTitle(AppStrings.sectionLoneWolf(lang))
            val lwCount = openModeCount(MatchMode.LONE_WOLF)
            BrushModeCard(
                mode = MatchMode.LONE_WOLF,
                matchCount = lwCount,
                lang = lang,
                onClick = {
                    if (lwCount > 0) onSelectMode(MatchMode.LONE_WOLF)
                    else onNoMatches(AppStrings.noMatches(lang))
                }
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = PrizeGold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun MatchListScreen(
    mode: MatchMode,
    matches: List<TournamentMatch>,
    myRegistrations: List<MatchRegistration>,
    currentTimeMillis: Long,
    lang: AppLanguage,
    onJoinClick: (TournamentMatch) -> Unit,
    onSlotsClick: (TournamentMatch) -> Unit,
    onRoomClick: (TournamentMatch) -> Unit,
    onPrizeClick: (TournamentMatch) -> Unit,
    onGroupClick: (TournamentMatch) -> Unit
) {
    val modeMatches = matches.filter { it.mode == mode.key && it.status != MatchStatus.FINISHED.key }

    if (modeMatches.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            GlowCard {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_arena),
                    contentDescription = AppStrings.noMatches(lang),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = AppStrings.noMatches(lang),
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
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
        items(modeMatches, key = { it.id }) { match ->
            val myReg = myRegistrations.firstOrNull { it.matchId == match.id }
            MatchTournamentCard(
                match = match,
                myRegistration = myReg,
                currentTimeMillis = currentTimeMillis,
                lang = lang,
                onJoinClick = { onJoinClick(match) },
                onSlotsClick = { onSlotsClick(match) },
                onRoomClick = { onRoomClick(match) },
                onPrizeClick = { onPrizeClick(match) },
                onGroupClick = { onGroupClick(match) }
            )
        }
    }
}

@Composable
fun MatchTournamentCard(
    match: TournamentMatch,
    myRegistration: MatchRegistration?,
    currentTimeMillis: Long,
    lang: AppLanguage,
    onJoinClick: () -> Unit,
    onSlotsClick: () -> Unit,
    onRoomClick: () -> Unit,
    onPrizeClick: () -> Unit,
    onGroupClick: () -> Unit
) {
    val isJoined = myRegistration != null
    val isPaid = myRegistration?.paid == true
    val isFull = match.filledSlots >= match.maxSlots
    val progress = (match.filledSlots.toFloat() / match.maxSlots.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    GlowCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = match.title,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Surface(
                color = PrizeGold,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "#${match.matchNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(text = match.scheduledLabel, style = MaterialTheme.typography.bodyMedium, color = SuccessGreen)
            if (match.status == MatchStatus.LIVE.key) {
                Spacer(Modifier.width(8.dp))
                Surface(color = HotRed, shape = RoundedCornerShape(6.dp)) {
                    Text("LIVE", style = MaterialTheme.typography.labelSmall, color = PureWhite, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCell(AppStrings.entryFee(lang), "৳${match.entryFee}", PrizeGold, Modifier.weight(1f))
            StatCell(AppStrings.prize(lang), "৳${match.prizePool}", PrizeGold, Modifier.weight(1f))
            StatCell(AppStrings.perKill(lang), "৳${match.perKill}", PrizeGold, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCell(AppStrings.type(lang), match.matchType, PureWhite, Modifier.weight(1f))
            StatCell(AppStrings.map(lang), match.mapName, PureWhite, Modifier.weight(1f))
            StatCell(AppStrings.version(lang), match.version, PureWhite, Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(AppStrings.registration(lang), style = MaterialTheme.typography.labelLarge, color = SuccessGreen)
            Text("${match.filledSlots}/${match.maxSlots}", style = MaterialTheme.typography.labelLarge, color = PureWhite)
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = SuccessGreen,
            trackColor = CardSurfaceElevated,
            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp))
        )

        Spacer(Modifier.height(10.dp))
        Surface(
            color = SuccessGreen.copy(alpha = 0.2f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Timer, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = formatCountdown(match.scheduledAtMillis, currentTimeMillis, lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onJoinClick,
            enabled = !isJoined && !isFull && match.status == MatchStatus.UPCOMING.key,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isJoined) SuccessGreen else HotRed,
                contentColor = PureWhite
            ),
            modifier = Modifier.fillMaxWidth().testTag("join_match_${match.matchNumber}")
        ) {
            Icon(Icons.Filled.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = when {
                    isJoined -> AppStrings.alreadyJoined(lang)
                    isFull -> AppStrings.str(lang, "স্লট পূর্ণ", "Full")
                    else -> AppStrings.joinNow(lang)
                },
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SmallActionBtn(AppStrings.slotsBtn(lang), Icons.Filled.GridView, onSlotsClick, Modifier.weight(1f))
            SmallActionBtn(AppStrings.roomBtn(lang), Icons.Filled.VpnKey, onRoomClick, Modifier.weight(1f))
            SmallActionBtn(AppStrings.prizeBtn(lang), Icons.Filled.EmojiEvents, onPrizeClick, Modifier.weight(1f))
            if (isPaid) {
                SmallActionBtn(AppStrings.groupBtn(lang), Icons.Filled.Group, onGroupClick, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF090C18)),
        border = BorderStroke(1.dp, ElectricBlueBorder.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedText, maxLines = 1)
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = valueColor, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun SmallActionBtn(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, ElectricBlueBorder),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        modifier = modifier
    ) {
        Icon(icon, contentDescription = label, tint = ElectricBlue, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = PureWhite, maxLines = 1)
    }
}
