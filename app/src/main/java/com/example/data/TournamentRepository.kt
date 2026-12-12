package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppSettings
import com.example.model.DepositRequest
import com.example.model.MatchMode
import com.example.model.MatchRegistration
import com.example.model.MatchStatus
import com.example.model.PaymentMethod
import com.example.model.RequestStatus
import com.example.model.RoomCredentials
import com.example.model.TournamentMatch
import com.example.model.UserProfile
import com.example.model.WalletTransaction
import com.example.model.WithdrawalRequest
import com.example.model.formatSlotLabel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class TournamentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        private const val SETTINGS_DOC = "app_config"
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, uid: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- Real-Time Streams ---

    fun observeUserProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, "users/$uid", uid)

    fun observeSettings(uid: String): Flow<AppSettings> =
        db.collection("settings").document(SETTINGS_DOC)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) AppSettings(id = SETTINGS_DOC)
                else snapshot.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AppSettings(id = SETTINGS_DOC)
            }
            .logFirestoreErrors(OperationType.GET, "settings/$SETTINGS_DOC", uid)

    fun observeMatches(uid: String): Flow<List<TournamentMatch>> =
        db.collection("matches")
            .whereIn(
                "status",
                listOf(
                    MatchStatus.UPCOMING.key,
                    MatchStatus.LIVE.key,
                    MatchStatus.FINISHED.key
                )
            )
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(TournamentMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.scheduledAtMillis }
            }
            .logFirestoreErrors(OperationType.LIST, "matches", uid)

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeMyRegistrations(uid: String): Flow<List<MatchRegistration>> =
        observeMatches(uid).flatMapLatest { matches ->
            if (matches.isEmpty()) {
                flowOf(emptyList())
            } else {
                val perMatchFlows = matches.map { match ->
                    db.collection("matches")
                        .document(match.id)
                        .collection("registrations")
                        .document(uid)
                        .snapshots()
                        .map { snapshot ->
                            if (!snapshot.exists()) null
                            else snapshot.toObject(MatchRegistration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val toLog = firestoreError ?: (error as? Exception)
                            if (toLog != null && auth.currentUser?.uid == uid) {
                                handleFirestoreError(toLog, OperationType.GET, "matches/${match.id}/registrations/$uid")
                            }
                            emit(null)
                        }
                }
                combine(perMatchFlows) { items ->
                    items.filterNotNull()
                        .sortedByDescending { it.joinedAt?.seconds ?: 0L }
                }
            }
        }

    fun observeMyDeposits(uid: String): Flow<List<DepositRequest>> =
        db.collection("deposits")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(DepositRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "deposits", uid)

    fun observeMyWithdrawals(uid: String): Flow<List<WithdrawalRequest>> =
        db.collection("withdrawals")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "withdrawals", uid)

    fun observeMyTransactions(uid: String): Flow<List<WalletTransaction>> =
        db.collection("transactions")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "transactions", uid)

    fun observeRoomCredentialsRealTime(matchId: String, uid: String): Flow<RoomCredentials?> = flow {
        val path = "matches/$matchId/room/credentials"
        db.collection("matches").document(matchId)
            .collection("room").document("credentials")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(RoomCredentials::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .logFirestoreErrors(OperationType.GET, path, uid)
            .collect { emit(it) }
    }

    // --- User Profile ---

    suspend fun createUserProfile(
        username: String,
        phone: String,
        inGameName: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val user = auth.currentUser ?: error("Not signed in")
            val uid = user.uid
            path = "users/$uid"
            val cleanName = username.trim().take(40)
            require(cleanName.length >= 2) { "Username must be at least 2 characters" }
            val cleanPhone = phone.trim().take(20)
            val cleanIgn = inGameName.trim().take(40)
            val numericId = 100000L + (abs(uid.hashCode().toLong()) % 899999L)
            val role = "player"

            val payload = mapOf(
                "userId" to uid,
                "username" to cleanName,
                "email" to (user.email ?: "").take(120),
                "phone" to cleanPhone,
                "inGameName" to cleanIgn,
                "numericId" to numericId,
                "role" to role,
                "walletBalance" to 0L,
                "totalDeposit" to 0L,
                "totalWinnings" to 0L,
                "totalMatches" to 0L,
                "totalWins" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        username: String,
        phone: String,
        inGameName: String
    ): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val cleanName = username.trim().take(40)
            require(cleanName.length >= 2) { "Username must be at least 2 characters" }
            db.collection("users").document(uid).update(
                mapOf(
                    "username" to cleanName,
                    "phone" to phone.trim().take(20),
                    "inGameName" to inGameName.trim().take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Join Match (Atomic Transaction) ---

    suspend fun joinMatchAtomically(
        match: TournamentMatch,
        user: UserProfile,
        slotNumber: Int,
        inGameName: String
    ): Result<Unit> {
        val path = "matches/${match.id}/registrations/${user.userId}"
        return try {
            val uid = requireUserId()
            check(uid == user.userId) { "User mismatch" }
            val cleanIgn = inGameName.trim().take(40)
            require(cleanIgn.length >= 2) { "In-Game Name must be at least 2 characters" }

            val userRef = db.collection("users").document(uid)
            val matchRef = db.collection("matches").document(match.id)
            val regRef = matchRef.collection("registrations").document(uid)
            val txRef = db.collection("transactions").document()

            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val matchSnap = tx.get(matchRef)
                require(userSnap.exists()) { "Player profile not found" }
                require(matchSnap.exists()) { "Match not found" }

                val liveStatus = matchSnap.getString("status") ?: MatchStatus.UPCOMING.key
                require(liveStatus == MatchStatus.UPCOMING.key) { "Match is not open for registration" }

                val liveMaxSlots = matchSnap.getLong("maxSlots") ?: match.maxSlots
                val liveFilledSlots = matchSnap.getLong("filledSlots") ?: 0L
                val liveEntryFee = matchSnap.getLong("entryFee") ?: match.entryFee
                val liveTaken = (matchSnap.get("takenSlots") as? List<*>)
                    ?.mapNotNull { (it as? Number)?.toLong() } ?: emptyList()

                require(slotNumber in 1..liveMaxSlots.toInt()) { "Invalid slot" }
                require(liveFilledSlots < liveMaxSlots) { "Match is already full" }
                require(!liveTaken.contains(slotNumber.toLong())) { "Slot already taken" }

                val liveBalance = userSnap.getLong("walletBalance") ?: 0L
                val liveTotalMatches = userSnap.getLong("totalMatches") ?: 0L
                val liveUsername = userSnap.getString("username") ?: user.username
                require(liveBalance >= liveEntryFee) { "Insufficient wallet balance" }

                val liveMode = MatchMode.fromKey(matchSnap.getString("mode") ?: match.mode)
                val liveMatchType = matchSnap.getString("matchType") ?: match.matchType
                val liveMatchNumber = matchSnap.getLong("matchNumber") ?: match.matchNumber
                val slotLabel = formatSlotLabel(slotNumber, liveMode)
                val updatedTakenSlots = (liveTaken + slotNumber.toLong()).distinct()

                tx.update(
                    userRef,
                    mapOf(
                        "walletBalance" to (liveBalance - liveEntryFee),
                        "totalMatches" to (liveTotalMatches + 1L),
                        "inGameName" to cleanIgn,
                        "lastJoinedMatchId" to match.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    matchRef,
                    mapOf(
                        "filledSlots" to (liveFilledSlots + 1L),
                        "takenSlots" to updatedTakenSlots,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    regRef,
                    mapOf(
                        "matchId" to match.id,
                        "userId" to uid,
                        "username" to liveUsername,
                        "inGameName" to cleanIgn,
                        "slotNumber" to slotNumber.toLong(),
                        "slotLabel" to slotLabel,
                        "entryFee" to liveEntryFee,
                        "paid" to false,
                        "position" to 0L,
                        "kills" to 0L,
                        "prizeWon" to 0L,
                        "joinedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "userId" to uid,
                        "type" to "entry_fee",
                        "title" to "$liveMatchType #$liveMatchNumber",
                        "amount" to liveEntryFee,
                        "credit" to false,
                        "matchId" to match.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Wallet Requests (Send Money Deposit & Withdraw) ---

    suspend fun submitDepositRequest(
        user: UserProfile,
        method: PaymentMethod,
        amount: Long,
        trxId: String
    ): Result<Unit> {
        val path = "deposits"
        return try {
            val uid = requireUserId()
            require(amount in 10L..600L) { "Amount must be between 10 and 600" }
            val cleanTrx = trxId.trim().take(40)
            require(cleanTrx.length >= 4) { "Invalid TrxID" }

            val docRef = db.collection("deposits").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "username" to user.username,
                    "method" to method.key,
                    "amount" to amount,
                    "trxId" to cleanTrx,
                    "status" to RequestStatus.PENDING.key,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitWithdrawalRequest(
        user: UserProfile,
        method: PaymentMethod,
        accountNumber: String,
        amount: Long
    ): Result<Unit> {
        val path = "withdrawals"
        return try {
            val uid = requireUserId()
            val cleanAcc = accountNumber.trim().take(20)
            require(cleanAcc.length >= 11) { "Invalid account number" }
            require(amount in 50L..minOf(user.walletBalance, 50000L)) { "Invalid withdrawal amount" }

            val docRef = db.collection("withdrawals").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "username" to user.username,
                    "method" to method.key,
                    "accountNumber" to cleanAcc,
                    "amount" to amount,
                    "status" to RequestStatus.PENDING.key,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

}
