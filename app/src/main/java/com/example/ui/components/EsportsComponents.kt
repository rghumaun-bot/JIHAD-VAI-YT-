package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.AppSettings
import com.example.model.MatchMode
import com.example.model.MatchRegistration
import com.example.model.RoomCredentials
import com.example.model.TournamentMatch
import com.example.ui.theme.BrushDisplayFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBorder
import com.example.ui.theme.ElectricBlueSoft
import com.example.ui.theme.HotRed
import com.example.ui.theme.HotRedSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.NightBgBottom
import com.example.ui.theme.NightBgTop
import com.example.ui.theme.PrizeGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.UiState
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun NightArenaBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NightBgTop, Color(0xFF070B1E), NightBgBottom)
                )
            )
    ) {
        content()
    }
}

@Composable
fun JihadTopBar(
    lang: AppLanguage,
    onToggleLang: () -> Unit,
    onBack: (() -> Unit)? = null,
    titleOverride: String? = null
) {
    Surface(
        color = Color(0xCC05060F),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("top_bar_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }
                Spacer(Modifier.width(4.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleOverride ?: AppStrings.BRAND_NAME,
                    fontFamily = if (titleOverride == null) BrushDisplayFont else null,
                    fontSize = if (titleOverride == null) 21.sp else 18.sp,
                    fontWeight = if (titleOverride == null) FontWeight.Normal else FontWeight.Bold,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (titleOverride == null) {
                    Text(
                        text = AppStrings.TAGLINE,
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardSurfaceElevated,
                border = BorderStroke(1.dp, ElectricBlueBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onToggleLang)
                    .testTag("language_toggle_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = "Toggle Language",
                        tint = ElectricBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = lang.toggleLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ElectricBlueBorder,
    containerColor: Color = CardSurface,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
fun PrimaryRedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HotRed,
            contentColor = PureWhite,
            disabledContainerColor = Color(0xFF2B1A22),
            disabledContentColor = MutedText
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BrushModeCard(
    mode: MatchMode,
    matchCount: Int,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = when (mode) {
        MatchMode.BR_SOLO -> listOf(Color(0xFF0A2463), Color(0xFF1E6BFF))
        MatchMode.BR_DUO -> listOf(Color(0xFF102A63), Color(0xFF9E1122))
        MatchMode.BR_PRO_LEAGUE -> listOf(Color(0xFF6B0F1A), Color(0xFF0D1B4C))
        MatchMode.CLASH_SQUAD -> listOf(Color(0xFF8A111D), Color(0xFF163C8C))
        MatchMode.LONE_WOLF -> listOf(Color(0xFF1A103D), Color(0xFFE11D2E))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, ElectricBlueBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("mode_card_${mode.key}")
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .background(Brush.linearGradient(gradient)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mode.enTitle,
                    fontFamily = BrushDisplayFont,
                    fontSize = 21.sp,
                    color = PureWhite,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (lang == AppLanguage.BN) mode.bnTitle else mode.enTitle,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (matchCount > 0) AppStrings.matchesAvailable(lang, matchCount) else AppStrings.noMatches(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = if (matchCount > 0) SuccessGreen else MutedText,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    }
}

fun formatCountdown(targetMillis: Long, nowMillis: Long, lang: AppLanguage): String {
    val diffSec = ((targetMillis - nowMillis) / 1000L).coerceAtLeast(0L)
    if (diffSec == 0L) return if (lang == AppLanguage.BN) "ম্যাচ শুরু হচ্ছে..." else "Starting now..."
    val hours = diffSec / 3600L
    val mins = (diffSec % 3600L) / 60L
    val secs = diffSec % 60L
    return if (lang == AppLanguage.BN) {
        if (hours > 0) "শুরু হবে: ${hours} ঘণ্টা ${mins} মিনিট ${secs} সেকেন্ড"
        else "শুরু হবে: ${mins} মিনিট ${secs} সেকেন্ড"
    } else {
        if (hours > 0) "Starts in: ${hours}h ${mins}m ${secs}s"
        else "Starts in: ${mins}m ${secs}s"
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun openExternalUrl(context: Context, url: String) {
    if (url.isBlank()) return
    val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, normalized.toUri()))
    }
}

@Composable
fun ConfettiBurstOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_progress"
    )
    val particles = remember {
        val colors = listOf(PrizeGold, ElectricBlue, HotRed, SuccessGreen, PureWhite)
        List(45) { idx ->
            Triple(
                Random(idx * 17).nextFloat(),
                Random(idx * 31).nextFloat(),
                colors[idx % colors.size]
            )
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEachIndexed { idx, (xFrac, speedOffset, color) ->
            val y = ((progress + speedOffset) % 1f) * size.height
            val x = xFrac * size.width + sin((progress * 6.28f + idx).toDouble()).toFloat() * 18f
            val r = 5.dp.toPx() + (idx % 3) * 2.dp.toPx()
            drawCircle(color = color.copy(alpha = 0.85f), radius = r, center = Offset(x, y))
        }
    }
}

@Composable
fun RoomDetailsDialog(
    match: TournamentMatch,
    registration: MatchRegistration?,
    roomState: UiState<RoomCredentials?>,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onCopied: (String) -> Unit
) {
    val context = LocalContext.current
    val isPaid = registration?.paid == true
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = PureWhite,
        textContentColor = PureWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isPaid) Icons.Filled.VpnKey else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (isPaid) PrizeGold else HotRed
                )
                Spacer(Modifier.width(8.dp))
                Text("${AppStrings.roomBtn(lang)} · #${match.matchNumber}")
            }
        },
        text = {
            if (!isPaid) {
                Text(
                    text = AppStrings.roomLockedMsg(lang),
                    color = HotRed,
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                when (roomState) {
                    is UiState.Loading -> {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ElectricBlue)
                        }
                    }
                    is UiState.Error -> {
                        Text(text = AppStrings.roomLockedMsg(lang), color = HotRed)
                    }
                    is UiState.Success -> {
                        val creds = roomState.data
                        if (creds == null || creds.roomId.isBlank()) {
                            Text(
                                text = AppStrings.roomNotEnteredYet(lang),
                                color = MutedText,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CopyableInfoRow(
                                    label = "Room ID",
                                    value = creds.roomId,
                                    onCopy = {
                                        copyToClipboard(context, "Room ID", creds.roomId)
                                        onCopied(AppStrings.copiedMsg(lang))
                                    }
                                )
                                CopyableInfoRow(
                                    label = "Password",
                                    value = creds.roomPassword,
                                    onCopy = {
                                        copyToClipboard(context, "Room Password", creds.roomPassword)
                                        onCopied(AppStrings.copiedMsg(lang))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.str(lang, "বন্ধ করুন", "Close"), color = ElectricBlue)
            }
        }
    )
}

@Composable
fun GroupDetailsDialog(
    match: TournamentMatch,
    registration: MatchRegistration?,
    roomState: UiState<RoomCredentials?>,
    defaultGroupLink: String,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isPaid = registration?.paid == true
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = PureWhite,
        textContentColor = PureWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Group, contentDescription = null, tint = ElectricBlue)
                Spacer(Modifier.width(8.dp))
                Text("${AppStrings.groupBtn(lang)} · #${match.matchNumber}")
            }
        },
        text = {
            if (!isPaid) {
                Text(AppStrings.roomLockedMsg(lang), color = HotRed)
            } else {
                when (roomState) {
                    is UiState.Loading -> CircularProgressIndicator(color = ElectricBlue)
                    is UiState.Error -> Text(AppStrings.roomLockedMsg(lang), color = HotRed)
                    is UiState.Success -> {
                        val creds = roomState.data
                        val link = creds?.groupLink?.ifBlank { defaultGroupLink } ?: defaultGroupLink
                        val roster = creds?.paidRoster ?: emptyList()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { openExternalUrl(context, link) },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(AppStrings.joinGroupBtn(lang), color = PureWhite)
                            }
                            Text(
                                text = AppStrings.str(lang, "যোগদানকৃত প্লেয়ার (${roster.size}):", "Joined Players (${roster.size}):"),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrizeGold
                            )
                            if (roster.isEmpty()) {
                                Text(AppStrings.str(lang, "এখনো কেউ পেইড হয়নি", "No confirmed players yet"), color = MutedText)
                            } else {
                                roster.take(12).forEach { line ->
                                    Text("• $line", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.str(lang, "বন্ধ করুন", "Close"), color = ElectricBlue)
            }
        }
    )
}

@Composable
fun PrizeInfoDialog(
    match: TournamentMatch,
    settings: AppSettings,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = PrizeGold,
        textContentColor = PureWhite,
        title = { Text("${AppStrings.prizeBtn(lang)} · #${match.matchNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = AppStrings.str(lang, "মোট প্রাইজ পুল: ৳${match.prizePool}", "Total Prize Pool: ৳${match.prizePool}"),
                    color = PrizeGold,
                    fontWeight = FontWeight.Bold
                )
                Text("1st: ৳${settings.firstPrize}", color = PureWhite)
                Text("2nd: ৳${settings.secondPrize}", color = PureWhite)
                Text("3rd: ৳${settings.thirdPrize}", color = PureWhite)
                Text("4th: ৳${settings.fourthPrize}", color = PureWhite)
                Text("5th: ৳${settings.fifthPrize}", color = PureWhite)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = AppStrings.str(
                        lang,
                        "প্রতি কিল: ৳${settings.killRate} (সর্বোচ্চ ${settings.killCap} কিল পর্যন্ত)",
                        "Per Kill: ৳${settings.killRate} (max ${settings.killCap} kills)"
                    ),
                    color = SuccessGreen
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.str(lang, "ঠিক আছে", "OK"), color = ElectricBlue)
            }
        }
    )
}

@Composable
fun SlotPeekDialog(
    match: TournamentMatch,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val total = match.maxSlots.toInt().coerceAtMost(48)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = PureWhite,
        textContentColor = PureWhite,
        title = { Text("${AppStrings.slotsBtn(lang)} (${match.filledSlots}/${match.maxSlots})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = AppStrings.str(
                        lang,
                        "লাল চিহ্নিত স্লটগুলো বুক হয়ে গেছে।",
                        "Red slots are already booked."
                    ),
                    color = MutedText,
                    style = MaterialTheme.typography.bodyMedium
                )
                val rows = (1..total).chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.take(8).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { slot ->
                                val taken = match.takenSlots.contains(slot.toLong())
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (taken) HotRedSoft else ElectricBlueSoft)
                                        .border(1.dp, if (taken) HotRed else ElectricBlueBorder, RoundedCornerShape(8.dp))
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#$slot",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (taken) HotRed else PureWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.str(lang, "বন্ধ করুন", "Close"), color = ElectricBlue)
            }
        }
    )
}

@Composable
fun CopyableInfoRow(
    label: String,
    value: String,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurfaceElevated)
            .border(1.dp, ElectricBlueBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedText)
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = PrizeGold, fontWeight = FontWeight.Bold)
        }
        IconButton(onClick = onCopy, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label", tint = ElectricBlue)
        }
    }
}
