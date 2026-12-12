package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.TournamentRepository
import com.example.localization.AppLanguage
import com.example.model.AppSettings
import com.example.model.DepositRequest
import com.example.model.MatchRegistration
import com.example.model.PaymentMethod
import com.example.model.RoomCredentials
import com.example.model.TournamentMatch
import com.example.model.UserProfile
import com.example.model.WalletTransaction
import com.example.model.WithdrawalRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class TournamentViewModel(
    private val repository: TournamentRepository,
    val currentUserId: String
) : ViewModel() {

    private val _language = MutableStateFlow(AppLanguage.BN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _activeRoomMatchId = MutableStateFlow<String?>(null)

    // Live ticker for countdowns (updates every 1 second)
    val currentTimeMillis: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), System.currentTimeMillis())

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(tag, "Stream error", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load data"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("UserProfileVM")

    val settingsState: StateFlow<AppSettings> =
        repository.observeSettings(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w("SettingsVM", "Using default settings", error)
                emit(AppSettings())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    val matchesState: StateFlow<UiState<List<TournamentMatch>>> =
        repository.observeMatches(currentUserId).toUiState("MatchesVM")

    val myRegistrationsState: StateFlow<UiState<List<MatchRegistration>>> =
        repository.observeMyRegistrations(currentUserId).toUiState("MyRegsVM")

    val myDepositsState: StateFlow<UiState<List<DepositRequest>>> =
        repository.observeMyDeposits(currentUserId).toUiState("MyDepositsVM")

    val myWithdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        repository.observeMyWithdrawals(currentUserId).toUiState("MyWithdrawalsVM")

    val myTransactionsState: StateFlow<UiState<List<WalletTransaction>>> =
        repository.observeMyTransactions(currentUserId).toUiState("MyTxVM")

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomState: StateFlow<UiState<RoomCredentials?>> =
        _activeRoomMatchId.flatMapLatest { matchId ->
            if (matchId == null) flowOf(UiState.Success(null))
            else repository.observeRoomCredentialsRealTime(matchId, currentUserId)
                .map<RoomCredentials?, UiState<RoomCredentials?>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "Room locked"))
                }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(null))

    fun toggleLanguage() {
        _language.value = if (_language.value == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun showMessage(msg: String) {
        _actionMessage.value = msg
    }

    fun openRoomObserver(matchId: String?) {
        _activeRoomMatchId.value = matchId
    }

    fun createProfile(username: String, phone: String, inGameName: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createUserProfile(username, phone, inGameName)
            _isBusy.value = false
            res.onSuccess { onDone() }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to create profile" }
        }
    }

    fun updateProfile(username: String, phone: String, inGameName: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateUserProfile(username, phone, inGameName)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = if (_language.value == AppLanguage.BN) "প্রোফাইল আপডেট হয়েছে" else "Profile updated"
                onDone()
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Update failed"
            }
        }
    }

    fun joinMatch(
        match: TournamentMatch,
        user: UserProfile,
        slotNumber: Int,
        inGameName: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinMatchAtomically(match, user, slotNumber, inGameName)
            _isBusy.value = false
            res.onSuccess { onSuccess() }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Join failed" }
        }
    }

    fun submitDeposit(
        user: UserProfile,
        method: PaymentMethod,
        amount: Long,
        trxId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitDepositRequest(user, method, amount, trxId)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = if (_language.value == AppLanguage.BN) {
                    "ডিপোজিট অনুরোধ জমা হয়েছে! অ্যাডমিন অনুমোদন করলে ব্যালেন্স যোগ হবে।"
                } else {
                    "Deposit request submitted! Balance will be added after admin approval."
                }
                onSuccess()
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Deposit submission failed"
            }
        }
    }

    fun submitWithdrawal(
        user: UserProfile,
        method: PaymentMethod,
        accountNumber: String,
        amount: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitWithdrawalRequest(user, method, accountNumber, amount)
            _isBusy.value = false
            res.onSuccess {
                _actionMessage.value = if (_language.value == AppLanguage.BN) {
                    "উত্তোলন অনুরোধ পাঠানো হয়েছে!"
                } else {
                    "Withdrawal request submitted!"
                }
                onSuccess()
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Withdrawal failed"
            }
        }
    }
}
