package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.TournamentRepository
import com.example.data.attemptAutoSignIn
import com.example.data.signOutUser
import com.example.localization.AppLanguage
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.model.MatchMode
import com.example.model.TournamentMatch
import com.example.model.UserProfile
import com.example.ui.components.GroupDetailsDialog
import com.example.ui.components.JihadTopBar
import com.example.ui.components.NightArenaBackground
import com.example.ui.components.PrizeInfoDialog
import com.example.ui.components.RoomDetailsDialog
import com.example.ui.components.SlotPeekDialog
import com.example.ui.screens.AddMoneyScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.JoinMatchFlowScreen
import com.example.ui.screens.MatchListScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WithdrawScreen
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotRed
import com.example.ui.theme.JihadVaiTheme
import com.example.ui.theme.MutedText
import com.example.ui.theme.PrizeGold
import com.example.ui.theme.PureWhite
import com.example.viewmodel.TournamentViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab {
    RESULTS, PLAY, MY_MATCHES, PROFILE
}

private sealed interface SubScreen {
    data class MatchList(val mode: MatchMode) : SubScreen
    data class JoinFlow(val match: TournamentMatch) : SubScreen
    data object Wallet : SubScreen
    data object AddMoney : SubScreen
    data object Withdraw : SubScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JihadVaiTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var authLang by remember { mutableStateOf(AppLanguage.BN) }
    var autoSignInChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    autoSignInChecked = true
                },
                onUnauthenticated = {
                    autoSignInChecked = true
                },
                scope = scope
            )
        }
    }

    val user = currentUser
    if (!autoSignInChecked && user == null) {
        NightArenaBackground {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ElectricBlue)
            }
        }
    } else if (user == null) {
        AuthScreen(
            lang = authLang,
            onToggleLang = { authLang = if (authLang == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedAppShell(
                currentUserId = uid,
                userEmail = user.email ?: "",
                userDisplayName = user.displayName ?: "Player",
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String,
    onSignOut: () -> Unit
) {
    val tournamentViewModel: TournamentViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                TournamentViewModel(TournamentRepository(db), currentUserId)
            }
        }
    )

    val lang by tournamentViewModel.language.collectAsStateWithLifecycle()
    val profileState by tournamentViewModel.userProfileState.collectAsStateWithLifecycle()
    val settings by tournamentViewModel.settingsState.collectAsStateWithLifecycle()
    val matchesState by tournamentViewModel.matchesState.collectAsStateWithLifecycle()
    val regsState by tournamentViewModel.myRegistrationsState.collectAsStateWithLifecycle()
    val depositsState by tournamentViewModel.myDepositsState.collectAsStateWithLifecycle()
    val withdrawalsState by tournamentViewModel.myWithdrawalsState.collectAsStateWithLifecycle()
    val txState by tournamentViewModel.myTransactionsState.collectAsStateWithLifecycle()
    val activeRoomState by tournamentViewModel.activeRoomState.collectAsStateWithLifecycle()
    val nowMillis by tournamentViewModel.currentTimeMillis.collectAsStateWithLifecycle()
    val isBusy by tournamentViewModel.isBusy.collectAsStateWithLifecycle()
    val actionMessage by tournamentViewModel.actionMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            tournamentViewModel.clearActionMessage()
        }
    }

    CompositionLocalProvider(LocalAppLanguage provides lang) {
        when (val pState = profileState) {
            is UiState.Loading -> {
                NightArenaBackground {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ElectricBlue)
                    }
                }
            }
            is UiState.Error -> {
                NightArenaBackground {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(pState.message, color = HotRed)
                    }
                }
            }
            is UiState.Success -> {
                val userProfile = pState.data
                if (userProfile == null) {
                    ProfileSetupScreen(
                        lang = lang,
                        defaultEmail = userEmail,
                        defaultName = userDisplayName,
                        isBusy = isBusy,
                        onSubmit = { name, phone, ign ->
                            tournamentViewModel.createProfile(name, phone, ign) {}
                        }
                    )
                } else {
                    MainTournamentScaffold(
                        userProfile = userProfile,
                        tournamentViewModel = tournamentViewModel,
                        settings = settings,
                        matches = (matchesState as? UiState.Success)?.data ?: emptyList(),
                        registrations = (regsState as? UiState.Success)?.data ?: emptyList(),
                        deposits = (depositsState as? UiState.Success)?.data ?: emptyList(),
                        withdrawals = (withdrawalsState as? UiState.Success)?.data ?: emptyList(),
                        transactions = (txState as? UiState.Success)?.data ?: emptyList(),
                        activeRoomState = activeRoomState,
                        nowMillis = nowMillis,
                        isBusy = isBusy,
                        lang = lang,
                        snackbarHostState = snackbarHostState,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}

@Composable
private fun MainTournamentScaffold(
    userProfile: UserProfile,
    tournamentViewModel: TournamentViewModel,
    settings: com.example.model.AppSettings,
    matches: List<TournamentMatch>,
    registrations: List<com.example.model.MatchRegistration>,
    deposits: List<com.example.model.DepositRequest>,
    withdrawals: List<com.example.model.WithdrawalRequest>,
    transactions: List<com.example.model.WalletTransaction>,
    activeRoomState: UiState<com.example.model.RoomCredentials?>,
    nowMillis: Long,
    isBusy: Boolean,
    lang: AppLanguage,
    snackbarHostState: SnackbarHostState,
    onSignOut: () -> Unit
) {
    var activeTab by remember { mutableStateOf(MainTab.PLAY) }
    var subScreen by remember { mutableStateOf<SubScreen?>(null) }

    var roomDialogMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var groupDialogMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var prizeDialogMatch by remember { mutableStateOf<TournamentMatch?>(null) }
    var slotsDialogMatch by remember { mutableStateOf<TournamentMatch?>(null) }

    BackHandler(enabled = subScreen != null) {
        subScreen = when (val current = subScreen) {
            is SubScreen.JoinFlow -> SubScreen.MatchList(MatchMode.fromKey(current.match.mode))
            is SubScreen.AddMoney -> SubScreen.Wallet
            is SubScreen.Withdraw -> SubScreen.Wallet
            else -> null
        }
    }

    val topTitleOverride = when (val s = subScreen) {
        is SubScreen.MatchList -> if (lang == AppLanguage.BN) s.mode.bnTitle else s.mode.enTitle
        is SubScreen.JoinFlow -> AppStrings.joinNow(lang)
        is SubScreen.Wallet -> AppStrings.walletTitle(lang)
        is SubScreen.AddMoney -> AppStrings.addMoney(lang)
        is SubScreen.Withdraw -> AppStrings.withdrawMoney(lang)
        null -> null
    }

    NightArenaBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                JihadTopBar(
                    lang = lang,
                    onToggleLang = { tournamentViewModel.toggleLanguage() },
                    onBack = if (subScreen != null) {
                        {
                            subScreen = when (val current = subScreen) {
                                is SubScreen.JoinFlow -> SubScreen.MatchList(MatchMode.fromKey(current.match.mode))
                                is SubScreen.AddMoney -> SubScreen.Wallet
                                is SubScreen.Withdraw -> SubScreen.Wallet
                                else -> null
                            }
                        }
                    } else null,
                    titleOverride = topTitleOverride
                )
            },
            bottomBar = {
                if (subScreen == null) {
                    NavigationBar(
                        containerColor = CardSurface,
                        contentColor = PureWhite
                    ) {
                        val items = listOf(
                            Triple(MainTab.RESULTS, AppStrings.tabResults(lang), Icons.Filled.Leaderboard),
                            Triple(MainTab.PLAY, AppStrings.tabPlay(lang), Icons.Filled.SportsEsports),
                            Triple(MainTab.MY_MATCHES, AppStrings.tabMyMatches(lang), Icons.Filled.EmojiEvents),
                            Triple(MainTab.PROFILE, AppStrings.tabProfile(lang), Icons.Filled.Person)
                        )
                        items.forEach { (tab, label, icon) ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PrizeGold,
                                    selectedTextColor = PrizeGold,
                                    indicatorColor = ElectricBlue.copy(alpha = 0.25f),
                                    unselectedIconColor = MutedText,
                                    unselectedTextColor = MutedText
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (val s = subScreen) {
                    null -> {
                        when (activeTab) {
                            MainTab.RESULTS -> ResultsScreen(matches = matches, lang = lang)
                            MainTab.PLAY -> PlayScreen(
                                matches = matches,
                                lang = lang,
                                onSelectMode = { mode -> subScreen = SubScreen.MatchList(mode) },
                                onNoMatches = { msg -> tournamentViewModel.showMessage(msg) }
                            )
                            MainTab.MY_MATCHES -> MyMatchesScreen(
                                registrations = registrations,
                                matches = matches,
                                lang = lang,
                                onRoomClick = { match ->
                                    val reg = registrations.firstOrNull { it.matchId == match.id }
                                    if (reg?.paid == true) tournamentViewModel.openRoomObserver(match.id)
                                    roomDialogMatch = match
                                },
                                onGroupClick = { match ->
                                    val reg = registrations.firstOrNull { it.matchId == match.id }
                                    if (reg?.paid == true) tournamentViewModel.openRoomObserver(match.id)
                                    groupDialogMatch = match
                                }
                            )
                            MainTab.PROFILE -> ProfileScreen(
                                user = userProfile,
                                settings = settings,
                                matches = matches,
                                lang = lang,
                                onOpenWallet = { subScreen = SubScreen.Wallet },
                                onUpdateProfile = { name, phone, ign, onDone ->
                                    tournamentViewModel.updateProfile(name, phone, ign, onDone)
                                },
                                onLogout = onSignOut
                            )
                        }
                    }
                    is SubScreen.MatchList -> {
                        MatchListScreen(
                            mode = s.mode,
                            matches = matches,
                            myRegistrations = registrations,
                            currentTimeMillis = nowMillis,
                            lang = lang,
                            onJoinClick = { match -> subScreen = SubScreen.JoinFlow(match) },
                            onSlotsClick = { match -> slotsDialogMatch = match },
                            onRoomClick = { match ->
                                val reg = registrations.firstOrNull { it.matchId == match.id }
                                if (reg?.paid == true) tournamentViewModel.openRoomObserver(match.id)
                                roomDialogMatch = match
                            },
                            onPrizeClick = { match -> prizeDialogMatch = match },
                            onGroupClick = { match ->
                                val reg = registrations.firstOrNull { it.matchId == match.id }
                                if (reg?.paid == true) tournamentViewModel.openRoomObserver(match.id)
                                groupDialogMatch = match
                            }
                        )
                    }
                    is SubScreen.JoinFlow -> {
                        val liveMatch = matches.firstOrNull { it.id == s.match.id } ?: s.match
                        JoinMatchFlowScreen(
                            match = liveMatch,
                            user = userProfile,
                            groupLink = settings.groupLink,
                            isBusy = isBusy,
                            lang = lang,
                            onAddMoneyClick = { subScreen = SubScreen.AddMoney },
                            onConfirmJoin = { slot, ign, onDone ->
                                tournamentViewModel.joinMatch(liveMatch, userProfile, slot, ign, onDone)
                            },
                            onFinishToMyMatches = {
                                subScreen = null
                                activeTab = MainTab.MY_MATCHES
                            }
                        )
                    }
                    is SubScreen.Wallet -> {
                        WalletScreen(
                            user = userProfile,
                            settings = settings,
                            deposits = deposits,
                            withdrawals = withdrawals,
                            transactions = transactions,
                            lang = lang,
                            onAddMoneyClick = { subScreen = SubScreen.AddMoney },
                            onWithdrawClick = { subScreen = SubScreen.Withdraw }
                        )
                    }
                    is SubScreen.AddMoney -> {
                        AddMoneyScreen(
                            settings = settings,
                            isBusy = isBusy,
                            lang = lang,
                            onCopied = { msg -> tournamentViewModel.showMessage(msg) },
                            onSubmitDeposit = { method, amount, trx ->
                                tournamentViewModel.submitDeposit(userProfile, method, amount, trx) {
                                    subScreen = SubScreen.Wallet
                                }
                            }
                        )
                    }
                    is SubScreen.Withdraw -> {
                        WithdrawScreen(
                            user = userProfile,
                            isBusy = isBusy,
                            lang = lang,
                            onSubmitWithdraw = { method, acc, amount ->
                                tournamentViewModel.submitWithdrawal(userProfile, method, acc, amount) {
                                    subScreen = SubScreen.Wallet
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (roomDialogMatch != null) {
        val m = roomDialogMatch!!
        val reg = registrations.firstOrNull { it.matchId == m.id }
        RoomDetailsDialog(
            match = m,
            registration = reg,
            roomState = activeRoomState,
            lang = lang,
            onDismiss = {
                roomDialogMatch = null
                tournamentViewModel.openRoomObserver(null)
            },
            onCopied = { tournamentViewModel.showMessage(it) }
        )
    }

    if (groupDialogMatch != null) {
        val m = groupDialogMatch!!
        val reg = registrations.firstOrNull { it.matchId == m.id }
        GroupDetailsDialog(
            match = m,
            registration = reg,
            roomState = activeRoomState,
            defaultGroupLink = settings.groupLink,
            lang = lang,
            onDismiss = {
                groupDialogMatch = null
                tournamentViewModel.openRoomObserver(null)
            }
        )
    }

    if (prizeDialogMatch != null) {
        PrizeInfoDialog(
            match = prizeDialogMatch!!,
            settings = settings,
            lang = lang,
            onDismiss = { prizeDialogMatch = null }
        )
    }

    if (slotsDialogMatch != null) {
        SlotPeekDialog(
            match = slotsDialogMatch!!,
            lang = lang,
            onDismiss = { slotsDialogMatch = null }
        )
    }
}
