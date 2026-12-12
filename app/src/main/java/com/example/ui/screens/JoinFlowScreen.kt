package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.MatchMode
import com.example.model.TournamentMatch
import com.example.model.UserProfile
import com.example.model.formatSlotLabel
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.GlowCard
import com.example.ui.components.PrimaryRedButton
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBorder
import com.example.ui.theme.HotRed
import com.example.ui.theme.HotRedSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrizeGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen

@Composable
fun JoinMatchFlowScreen(
    match: TournamentMatch,
    user: UserProfile,
    groupLink: String,
    isBusy: Boolean,
    lang: AppLanguage,
    onAddMoneyClick: () -> Unit,
    onConfirmJoin: (slotNumber: Int, inGameName: String, onSuccess: () -> Unit) -> Unit,
    onFinishToMyMatches: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) } // 1=Slot, 2=IGN & Wallet, 3=Review, 4=ThankYou
    var selectedSlot by remember { mutableStateOf<Int?>(null) }
    var playerIgn by remember { mutableStateOf(user.inGameName.ifBlank { user.username }) }
    var step2Error by remember { mutableStateOf<String?>(null) }
    val mode = MatchMode.fromKey(match.mode)
    val context = LocalContext.current

    if (step == 4) {
        Box(modifier = Modifier.fillMaxSize()) {
            ConfettiBurstOverlay()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = PureWhite, modifier = Modifier.size(48.dp))
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = AppStrings.thankYouReg(lang),
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${match.matchType} #${match.matchNumber}",
                    style = MaterialTheme.typography.titleMedium,
                    color = PrizeGold
                )

                Spacer(Modifier.height(18.dp))
                GlowCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(AppStrings.prize(lang), style = MaterialTheme.typography.labelSmall, color = MutedText)
                            Text("৳${match.prizePool}", style = MaterialTheme.typography.titleMedium, color = PrizeGold, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("SLOT", style = MaterialTheme.typography.labelSmall, color = MutedText)
                            Text(
                                selectedSlot?.let { formatSlotLabel(it, mode) } ?: "-",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(AppStrings.entryFee(lang), style = MaterialTheme.typography.labelSmall, color = MutedText)
                            Text("৳${match.entryFee}", style = MaterialTheme.typography.titleMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${AppStrings.ignLabel(lang)}: $playerIgn",
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureWhite,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { openExternalUrl(context, groupLink) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().testTag("thank_you_group_button")
                ) {
                    Icon(Icons.Filled.Group, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(AppStrings.joinGroupBtn(lang), fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(12.dp))
                GlowCard(borderColor = HotRed, containerColor = HotRedSoft) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = HotRed)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = AppStrings.rulesWarningRed(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = HotRed
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                PrimaryRedButton(
                    text = AppStrings.str(lang, "আমার ম্যাচে যান", "Go to My Matches"),
                    onClick = onFinishToMyMatches,
                    testTag = "finish_to_my_matches"
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Progress indicator
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            (1..3).forEach { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (idx <= step) PrizeGold else CardSurfaceElevated)
                )
            }
        }

        when (step) {
            1 -> {
                Text(
                    text = AppStrings.selectSlotTitle(lang),
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite
                )
                Text(
                    text = "#${match.matchNumber} · ${match.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElectricBlue
                )

                val maxSlots = match.maxSlots.toInt().coerceAtLeast(2)
                val rows = (1..maxSlots).chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { slot ->
                                val isTaken = match.takenSlots.contains(slot.toLong())
                                val isSelected = selectedSlot == slot
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isTaken -> HotRedSoft
                                                isSelected -> PrizeGold
                                                else -> CardSurfaceElevated
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            when {
                                                isTaken -> HotRed
                                                isSelected -> PrizeGold
                                                else -> ElectricBlueBorder
                                            },
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable(enabled = !isTaken) { selectedSlot = slot }
                                        .padding(vertical = 10.dp, horizontal = 4.dp)
                                        .testTag("slot_btn_$slot"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = formatSlotLabel(slot, mode).replace(" · ", "\n"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            isTaken -> MutedText
                                            isSelected -> Color.Black
                                            else -> PureWhite
                                        },
                                        textDecoration = if (isTaken) TextDecoration.LineThrough else TextDecoration.None,
                                        textAlign = TextAlign.Center,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                            repeat(4 - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                PrimaryRedButton(
                    text = AppStrings.nextStep(lang),
                    enabled = selectedSlot != null,
                    testTag = "join_step1_next",
                    onClick = { step = 2 }
                )
            }

            2 -> {
                Text(
                    text = AppStrings.enterIgnTitle(lang),
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite
                )

                GlowCard {
                    OutlinedTextField(
                        value = playerIgn,
                        onValueChange = { playerIgn = it; step2Error = null },
                        label = { Text(AppStrings.ignLabel(lang)) },
                        leadingIcon = { Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = PrizeGold) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = ElectricBlueBorder,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedLabelColor = ElectricBlue,
                            unfocusedLabelColor = MutedText
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("join_ign_input")
                    )
                }

                GlowCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = PrizeGold)
                            Spacer(Modifier.width(8.dp))
                            Text(AppStrings.availableBalance(lang), color = MutedText)
                        }
                        Text(
                            text = "৳${user.walletBalance}",
                            style = MaterialTheme.typography.titleLarge,
                            color = PrizeGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (step2Error != null) {
                    GlowCard(borderColor = HotRed, containerColor = HotRedSoft) {
                        Text(text = step2Error!!, color = HotRed, style = MaterialTheme.typography.bodyLarge)
                        if (user.walletBalance < match.entryFee) {
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = onAddMoneyClick,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                modifier = Modifier.fillMaxWidth().testTag("insufficient_add_money_btn")
                            ) {
                                Text(AppStrings.addMoney(lang), color = PureWhite)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { step = 1 },
                        border = BorderStroke(1.dp, ElectricBlueBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(AppStrings.str(lang, "পেছনে", "Back"), color = PureWhite)
                    }
                    Button(
                        onClick = {
                            if (playerIgn.trim().length < 2) {
                                step2Error = AppStrings.str(lang, "সঠিক ইন-গেম নাম লিখুন", "Enter a valid in-game name")
                            } else if (user.walletBalance < match.entryFee) {
                                step2Error = AppStrings.insufficientBalanceError(lang)
                            } else {
                                step2Error = null
                                step = 3
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HotRed, contentColor = PureWhite),
                        modifier = Modifier.weight(1f).testTag("join_step2_next")
                    ) {
                        Text(AppStrings.nextStep(lang), fontWeight = FontWeight.Bold)
                    }
                }
            }

            3 -> {
                val slotNum = selectedSlot ?: 1
                Text(
                    text = AppStrings.reviewJoinTitle(lang),
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite
                )

                GlowCard {
                    ReviewRow(AppStrings.str(lang, "ম্যাচ", "Match"), "${match.matchType} #${match.matchNumber}")
                    ReviewRow(AppStrings.ignLabel(lang), playerIgn.trim())
                    ReviewRow(AppStrings.slotsBtn(lang), formatSlotLabel(slotNum, mode))
                    ReviewRow(AppStrings.entryFee(lang), "৳${match.entryFee}", PrizeGold)
                }

                GlowCard(borderColor = PrizeGold) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(AppStrings.str(lang, "মোট পরিশোধযোগ্য", "Total Payable"), style = MaterialTheme.typography.titleMedium, color = PureWhite)
                        Text("৳${match.entryFee}", style = MaterialTheme.typography.titleLarge, color = PrizeGold, fontWeight = FontWeight.Bold)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { step = 2 },
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, ElectricBlueBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(AppStrings.str(lang, "পেছনে", "Back"), color = PureWhite)
                    }
                    Button(
                        onClick = {
                            onConfirmJoin(slotNum, playerIgn.trim()) {
                                step = 4
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = HotRed, contentColor = PureWhite),
                        modifier = Modifier.weight(1f).testTag("confirm_join_button")
                    ) {
                        Text(if (isBusy) "..." else AppStrings.confirmAndJoin(lang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String, valueColor: Color = PureWhite) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = MutedText, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, color = valueColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}
