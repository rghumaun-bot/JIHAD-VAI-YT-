package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.model.AppSettings
import com.example.model.DepositRequest
import com.example.model.PaymentMethod
import com.example.model.RequestStatus
import com.example.model.TournamentMatch
import com.example.model.UserProfile
import com.example.model.WalletTransaction
import com.example.model.WithdrawalRequest
import com.example.ui.components.CopyableInfoRow
import com.example.ui.components.GlowCard
import com.example.ui.components.PrimaryRedButton
import com.example.ui.components.copyToClipboard
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.BkashPink
import com.example.ui.theme.BrushDisplayFont
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBorder
import com.example.ui.theme.HotRed
import com.example.ui.theme.HotRedSoft
import com.example.ui.theme.MutedText
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.PrizeGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SuccessGreen

@Composable
fun ProfileScreen(
    user: UserProfile,
    settings: AppSettings,
    matches: List<TournamentMatch>,
    lang: AppLanguage,
    onOpenWallet: () -> Unit,
    onUpdateProfile: (String, String, String, () -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var showRules by remember { mutableStateOf(false) }
    var showLeaderboard by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlowCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricBlue, HotRed))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.username.take(1).uppercase(),
                            fontFamily = BrushDisplayFont,
                            fontSize = 26.sp,
                            color = PureWhite
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.username, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                        Text("LTB ID: #${user.numericId}", style = MaterialTheme.typography.bodyMedium, color = PrizeGold)
                        Text("IGN: ${user.inGameName}", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        if (user.email.isNotBlank()) {
                            Text(user.email, style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        }
                    }
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = ElectricBlue)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                ProfileStatBox(AppStrings.str(lang, "মোট ম্যাচ", "Matches"), "${user.totalMatches}", PureWhite, Modifier.weight(1f))
                ProfileStatBox(AppStrings.str(lang, "ব্যালেন্স", "Balance"), "৳${user.walletBalance}", PrizeGold, Modifier.weight(1f))
                ProfileStatBox(AppStrings.str(lang, "মোট বিজয়", "Wins"), "${user.totalWins}", SuccessGreen, Modifier.weight(1f))
            }

            ProfileMenuButton(
                label = AppStrings.walletTitle(lang),
                icon = Icons.Filled.AccountBalanceWallet,
                tint = PrizeGold,
                testTag = "profile_wallet_button",
                onClick = onOpenWallet
            )
            ProfileMenuButton(
                label = AppStrings.str(lang, "সমস্ত নিয়মাবলী", "Tournament Rules"),
                icon = Icons.Filled.Gavel,
                tint = ElectricBlue,
                onClick = { showRules = true }
            )
            ProfileMenuButton(
                label = AppStrings.str(lang, "লিডারবোর্ড", "Leaderboard"),
                icon = Icons.Filled.Leaderboard,
                tint = SuccessGreen,
                onClick = { showLeaderboard = true }
            )
            ProfileMenuButton(
                label = AppStrings.str(lang, "সাপোর্ট টেলিগ্রাম টিম (@Jihad_vai_yt)", "Support Telegram Team (@Jihad_vai_yt)"),
                icon = Icons.Filled.SupportAgent,
                tint = ElectricBlue,
                testTag = "profile_support_button",
                onClick = { showSupportDialog = true }
            )

            OutlinedButton(
                onClick = onLogout,
                border = BorderStroke(1.dp, HotRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = HotRed)
                Spacer(Modifier.width(8.dp))
                Text(AppStrings.str(lang, "লগ আউট", "Logout"), color = HotRed, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "${AppStrings.BRAND_NAME} · v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelSmall,
                color = MutedText,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(64.dp))
        }

        FloatingActionButton(
            onClick = { showSupportDialog = true },
            containerColor = ElectricBlue,
            contentColor = PureWhite,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("support_chat_fab")
        ) {
            Icon(Icons.Filled.SupportAgent, contentDescription = AppStrings.str(lang, "সাপোর্ট", "Support"))
        }
    }

    if (showSupportDialog) {
        SupportTelegramDialog(
            supportLink = settings.supportLink,
            lang = lang,
            onDismiss = { showSupportDialog = false }
        )
    }

    if (showRules) {
        AlertDialog(
            onDismissRequest = { showRules = false },
            containerColor = CardSurface,
            titleContentColor = PrizeGold,
            textContentColor = PureWhite,
            title = { Text(AppStrings.str(lang, "টুর্নামেন্ট নিয়মাবলী", "Tournament Rules")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(AppStrings.str(lang, "১) কোনো হ্যাক, কনফিগ বা গ্লিচ ব্যবহার করলে সরাসরি ব্যান।", "1) No hacks, configs, or glitches — instant permanent ban."))
                    Text(AppStrings.str(lang, "২) স্লট অনুযায়ী নির্দিষ্ট পজিশনে বসতে হবে।", "2) Sit strictly in your booked slot and position."))
                    Text(AppStrings.str(lang, "৩) ম্যাচ শুরু হওয়ার ১০ মিনিট আগে রুম আইডি ও পাসওয়ার্ড দেওয়া হবে।", "3) Room ID & Password appear 10 minutes before match start."))
                    Text(AppStrings.str(lang, "৪) শুধু বিকাশ/নগদ Send Money দিয়ে ব্যালেন্স অ্যাড করুন।", "4) Add balance only via bKash/Nagad Send Money."))
                }
            },
            confirmButton = {
                TextButton(onClick = { showRules = false }) {
                    Text(AppStrings.str(lang, "বুঝেছি", "Got It"), color = ElectricBlue)
                }
            }
        )
    }

    if (showLeaderboard) {
        val allWinners = matches.flatMap { it.winnersSummary }.take(15)
        AlertDialog(
            onDismissRequest = { showLeaderboard = false },
            containerColor = CardSurface,
            titleContentColor = PrizeGold,
            textContentColor = PureWhite,
            title = { Text(AppStrings.str(lang, "টপ বিজয়ী লিডারবোর্ড", "Top Winners Leaderboard")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${user.username}: ${user.totalWins} Wins · ৳${user.totalWinnings}",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    if (allWinners.isEmpty()) {
                        Text(AppStrings.str(lang, "ম্যাচ সমাপ্ত হলে এখানে বিজয়ীরা যুক্ত হবে।", "Finished match winners will appear here."), color = MutedText)
                    } else {
                        allWinners.forEach { entry ->
                            Text("🏆 $entry", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLeaderboard = false }) {
                    Text(AppStrings.str(lang, "বন্ধ করুন", "Close"), color = ElectricBlue)
                }
            }
        )
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(user.username) }
        var phone by remember { mutableStateOf(user.phone) }
        var ign by remember { mutableStateOf(user.inGameName) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = CardSurface,
            titleContentColor = PureWhite,
            title = { Text(AppStrings.str(lang, "প্রোফাইল এডিট", "Edit Profile")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(AppStrings.usernameLabel(lang)) })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(AppStrings.phoneLabel(lang)) })
                    OutlinedTextField(value = ign, onValueChange = { ign = it }, label = { Text(AppStrings.ignLabel(lang)) })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(name, phone, ign) { showEditDialog = false }
                }) {
                    Text(AppStrings.str(lang, "সেভ করুন", "Save"), color = SuccessGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(AppStrings.str(lang, "বাতিল", "Cancel"), color = MutedText)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlowCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText)
        }
    }
}

@Composable
private fun ProfileMenuButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    testTag: String? = null,
    onClick: () -> Unit
) {
    GlowCard(
        onClick = onClick,
        modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(icon, contentDescription = label, tint = tint)
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, color = PureWhite)
        }
    }
}

@Composable
fun WalletScreen(
    user: UserProfile,
    settings: AppSettings,
    deposits: List<DepositRequest>,
    withdrawals: List<WithdrawalRequest>,
    transactions: List<WalletTransaction>,
    lang: AppLanguage,
    onAddMoneyClick: () -> Unit,
    onWithdrawClick: () -> Unit
) {
    val context = LocalContext.current
    var helpTopic by remember { mutableStateOf<String?>(null) }
    var showSupportDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0E1B4D), Color(0xFF8B111E))))
                    .border(1.dp, PrizeGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(AppStrings.BRAND_NAME, fontFamily = BrushDisplayFont, fontSize = 20.sp, color = PureWhite)
                        Text(AppStrings.walletTitle(lang), style = MaterialTheme.typography.labelLarge, color = PrizeGold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("৳ ${user.walletBalance}", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = PrizeGold)
                    Text(AppStrings.availableBalance(lang), style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.8f))
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(AppStrings.totalDeposit(lang), style = MaterialTheme.typography.labelSmall, color = MutedText)
                            Text("৳${user.totalDeposit}", style = MaterialTheme.typography.titleMedium, color = PureWhite, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(AppStrings.totalWinnings(lang), style = MaterialTheme.typography.labelSmall, color = MutedText)
                            Text("৳${user.totalWinnings}", style = MaterialTheme.typography.titleMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onAddMoneyClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("wallet_add_money_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(AppStrings.addMoney(lang), fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onWithdrawClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = PureWhite),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("wallet_withdraw_btn")
                ) {
                    Icon(Icons.Filled.ArrowUpward, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(AppStrings.withdrawMoney(lang), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Pending Deposit / Withdrawal Requests
        val pendingDeps = deposits.filter { it.status == RequestStatus.PENDING.key }
        val pendingWds = withdrawals.filter { it.status == RequestStatus.PENDING.key }
        if (pendingDeps.isNotEmpty() || pendingWds.isNotEmpty()) {
            item {
                GlowCard(borderColor = PrizeGold) {
                    Text(
                        AppStrings.str(lang, "অপেক্ষমাণ অনুরোধ", "Pending Requests"),
                        style = MaterialTheme.typography.titleMedium,
                        color = PrizeGold
                    )
                    Spacer(Modifier.height(6.dp))
                    pendingDeps.forEach { d ->
                        Text("• Deposit ${d.method.uppercase()} ৳${d.amount} (${d.trxId}) - Pending", color = PureWhite, style = MaterialTheme.typography.bodyMedium)
                    }
                    pendingWds.forEach { w ->
                        Text("• Withdraw ${w.method.uppercase()} ৳${w.amount} (${w.accountNumber}) - Pending", color = PureWhite, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            Text(AppStrings.txHistory(lang), style = MaterialTheme.typography.titleMedium, color = PrizeGold)
        }

        if (transactions.isEmpty()) {
            item {
                GlowCard {
                    Text(
                        AppStrings.str(lang, "এখনো কোনো লেনদেন হয়নি।", "No transactions yet."),
                        color = MutedText
                    )
                }
            }
        } else {
            items(transactions, key = { it.id }) { tx ->
                GlowCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                            Text(tx.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                        Text(
                            text = "${if (tx.credit) "+" else "-"}৳${tx.amount}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (tx.credit) SuccessGreen else HotRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Text(AppStrings.str(lang, "সাহায্য ও নির্দেশিকা", "Help & Guides"), style = MaterialTheme.typography.titleMedium, color = ElectricBlue)
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HelpLinkCard(AppStrings.str(lang, "কিভাবে টাকা অ্যাড করবেন (Send Money)?", "How to Add Money (Send Money)?")) {
                    helpTopic = AppStrings.str(
                        lang,
                        "বিকাশ বা নগদ থেকে শুধু Send Money অপশন ব্যবহার করে আমাদের নাম্বারে টাকা পাঠিয়ে TrxID জমা দিন। অ্যাডমিন যাচাই করে ব্যালেন্স যোগ করে দেবেন।",
                        "Use only Send Money from bKash or Nagad to our number and submit the TrxID. Admin will verify and add your balance."
                    )
                }
                HelpLinkCard(AppStrings.str(lang, "কিভাবে ম্যাচে রুম আইডি পাবেন?", "How to get Match Room ID?")) {
                    helpTopic = AppStrings.roomLockedMsg(lang)
                }
                HelpLinkCard(AppStrings.str(lang, "সাপোর্ট টেলিগ্রাম টিম (@Jihad_vai_yt)", "Support Telegram Team (@Jihad_vai_yt)")) {
                    showSupportDialog = true
                }
            }
        }
    }

    if (showSupportDialog) {
        SupportTelegramDialog(
            supportLink = settings.supportLink,
            lang = lang,
            onDismiss = { showSupportDialog = false }
        )
    }

    if (helpTopic != null) {
        AlertDialog(
            onDismissRequest = { helpTopic = null },
            containerColor = CardSurface,
            titleContentColor = PrizeGold,
            textContentColor = PureWhite,
            title = { Text(AppStrings.str(lang, "সাহায্য", "Help")) },
            text = { Text(helpTopic!!) },
            confirmButton = {
                TextButton(onClick = { helpTopic = null }) {
                    Text("OK", color = ElectricBlue)
                }
            }
        )
    }
}

@Composable
fun SupportTelegramDialog(
    supportLink: String,
    lang: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val telegramHandle = "@Jihad_vai_yt"
    val targetUrl = supportLink.ifBlank { "https://t.me/Jihad_vai_yt" }
    var copied by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = PureWhite,
        textContentColor = PureWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = ElectricBlue)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = AppStrings.str(lang, "সাপোর্ট টেলিগ্রাম টিম", "SUPPORT TELEGRAM TEAM"),
                        style = MaterialTheme.typography.titleMedium,
                        color = PrizeGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = AppStrings.str(lang, "২৪/৭ প্লেয়ার সাপোর্ট", "24/7 Player Support"),
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = AppStrings.str(
                        lang,
                        "সাহায্য প্রয়োজন? আমাদের অফিশিয়াল সাপোর্ট টিমের সাথে যোগাযোগ করুন।",
                        "Need Help? Contact Our Official Support Team."
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
                CopyableInfoRow(
                    label = "📩 Telegram Support",
                    value = telegramHandle,
                    onCopy = {
                        copyToClipboard(context, "Telegram Support", telegramHandle)
                        copied = true
                    }
                )
                if (copied) {
                    Text(
                        text = AppStrings.str(lang, "@Jihad_vai_yt কপি করা হয়েছে!", "@Jihad_vai_yt copied!"),
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessGreen
                    )
                }
                Text(
                    text = AppStrings.str(
                        lang,
                        "টুর্নামেন্ট, পেমেন্ট, রেজিস্ট্রেশন বা অ্যাকাউন্ট সংক্রান্ত যেকোনো সমস্যায় টেলিগ্রামে আমাদের সাপোর্ট টিমের সাথে যোগাযোগ করুন।",
                        "For any issues related to tournaments, payments, registration, or account problems, contact our support team on Telegram."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )
                Button(
                    onClick = { openExternalUrl(context, targetUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = PureWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("open_telegram_support_btn")
                ) {
                    Text(
                        text = AppStrings.str(lang, "টেলিগ্রামে মেসেজ করুন", "Open Telegram Support"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.str(lang, "বন্ধ করুন", "Close"), color = MutedText)
            }
        }
    )
}

@Composable
private fun HelpLinkCard(title: String, onClick: () -> Unit) {
    GlowCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = ElectricBlue)
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge, color = PureWhite)
        }
    }
}

@Composable
fun AddMoneyScreen(
    settings: AppSettings,
    isBusy: Boolean,
    lang: AppLanguage,
    onCopied: (String) -> Unit,
    onSubmitDeposit: (PaymentMethod, Long, String) -> Unit
) {
    val context = LocalContext.current
    var selectedMethod by remember { mutableStateOf(PaymentMethod.BKASH) }
    var amountText by remember { mutableStateOf("") }
    var trxId by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val receiverNumber = if (selectedMethod == PaymentMethod.BKASH) settings.bkashNumber else settings.nagadNumber

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(AppStrings.addMoney(lang), style = MaterialTheme.typography.headlineSmall, color = PureWhite)

        Text(AppStrings.str(lang, "১. পেমেন্ট মেথড নির্বাচন করুন (শুধু Send Money)", "1. Select Method (Send Money Only)"), color = MutedText)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            PaymentMethod.entries.forEach { method ->
                val isSelected = selectedMethod == method
                val accent = if (method == PaymentMethod.BKASH) BkashPink else NagadOrange
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accent.copy(alpha = 0.25f) else CardSurface,
                    border = BorderStroke(2.dp, if (isSelected) accent else ElectricBlueBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedMethod = method }
                        .testTag("method_${method.key}")
                ) {
                    Text(
                        text = if (lang == AppLanguage.BN) method.bnName else method.enName,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricBlue,
            unfocusedBorderColor = ElectricBlueBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            focusedLabelColor = ElectricBlue,
            unfocusedLabelColor = MutedText
        )

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; errorMsg = null },
            label = { Text(AppStrings.str(lang, "২. পরিমাণ (৳১০ - ৳৬০০)", "2. Amount (৳10 - ৳600)")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("add_money_amount_input")
        )

        GlowCard(borderColor = PrizeGold) {
            Text(
                text = AppStrings.str(
                    lang,
                    "${selectedMethod.bnName} Send Money নাম্বার:",
                    "${selectedMethod.enName} Send Money Number:"
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MutedText
            )
            Spacer(Modifier.height(6.dp))
            CopyableInfoRow(
                label = "Send Money",
                value = receiverNumber,
                onCopy = {
                    copyToClipboard(context, "Payment Number", receiverNumber)
                    onCopied(AppStrings.copiedMsg(lang))
                }
            )
            Spacer(Modifier.height(10.dp))
            AppStrings.sendMoneySteps(lang).forEach { step ->
                Text(
                    text = step,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }

        GlowCard(borderColor = HotRed, containerColor = HotRedSoft) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = HotRed)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = AppStrings.sendMoneyWarningRed(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = HotRed,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        OutlinedTextField(
            value = trxId,
            onValueChange = { trxId = it; errorMsg = null },
            label = { Text(AppStrings.str(lang, "ট্রানজেকশন আইডি (TrxID)", "Transaction ID (TrxID)")) },
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("add_money_trx_input")
        )

        if (errorMsg != null) {
            Text(text = errorMsg!!, color = HotRed, style = MaterialTheme.typography.bodyMedium)
        }

        PrimaryRedButton(
            text = if (isBusy) "..." else AppStrings.verifyBtn(lang),
            enabled = !isBusy,
            testTag = "verify_deposit_button",
            onClick = {
                val amt = amountText.toLongOrNull() ?: 0L
                val cleanTrx = trxId.trim()
                if (amt !in 10L..600L) {
                    errorMsg = AppStrings.str(lang, "৳১০ থেকে ৳৬০০ এর মধ্যে পরিমাণ লিখুন", "Amount must be between ৳10 and ৳600")
                } else if (cleanTrx.length < 4) {
                    errorMsg = AppStrings.str(lang, "সঠিক TrxID লিখুন", "Enter a valid TrxID")
                } else {
                    errorMsg = null
                    onSubmitDeposit(selectedMethod, amt, cleanTrx)
                }
            }
        )
    }
}

@Composable
fun WithdrawScreen(
    user: UserProfile,
    isBusy: Boolean,
    lang: AppLanguage,
    onSubmitWithdraw: (PaymentMethod, String, Long) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.BKASH) }
    var accountNumber by remember { mutableStateOf(user.phone.removePrefix("+88")) }
    var amountText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(AppStrings.withdrawMoney(lang), style = MaterialTheme.typography.headlineSmall, color = PureWhite)
        GlowCard {
            Text("${AppStrings.availableBalance(lang)}: ৳${user.walletBalance}", color = PrizeGold, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            PaymentMethod.entries.forEach { method ->
                val isSelected = selectedMethod == method
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) ElectricBlue.copy(alpha = 0.25f) else CardSurface,
                    border = BorderStroke(2.dp, if (isSelected) ElectricBlue else ElectricBlueBorder),
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { selectedMethod = method }
                ) {
                    Text(
                        text = if (lang == AppLanguage.BN) method.bnName else method.enName,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricBlue,
            unfocusedBorderColor = ElectricBlueBorder,
            focusedTextColor = PureWhite,
            unfocusedTextColor = PureWhite,
            focusedLabelColor = ElectricBlue,
            unfocusedLabelColor = MutedText
        )

        OutlinedTextField(
            value = accountNumber,
            onValueChange = { accountNumber = it; errorMsg = null },
            label = { Text(AppStrings.str(lang, "বিকাশ / নগদ নাম্বার", "bKash / Nagad Number")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; errorMsg = null },
            label = { Text(AppStrings.str(lang, "পরিমাণ (সর্বনিম্ন ৳৫০)", "Amount (Min ৳50)")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMsg != null) {
            Text(errorMsg!!, color = HotRed)
        }

        PrimaryRedButton(
            text = if (isBusy) "..." else AppStrings.withdrawMoney(lang),
            enabled = !isBusy,
            onClick = {
                val amt = amountText.toLongOrNull() ?: 0L
                val acc = accountNumber.trim()
                if (acc.length < 11) {
                    errorMsg = AppStrings.str(lang, "সঠিক ১১ ডিজিটের নাম্বার দিন", "Enter a valid 11-digit number")
                } else if (amt < 50L) {
                    errorMsg = AppStrings.str(lang, "সর্বনিম্ন ৳৫০ উত্তোলন করা যাবে", "Minimum withdrawal is ৳50")
                } else if (amt > user.walletBalance) {
                    errorMsg = AppStrings.str(lang, "পর্যাপ্ত ব্যালেন্স নেই", "Insufficient balance")
                } else {
                    errorMsg = null
                    onSubmitWithdraw(selectedMethod, acc, amt)
                }
            }
        )
    }
}
