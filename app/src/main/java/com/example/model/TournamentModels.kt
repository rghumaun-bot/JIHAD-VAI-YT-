package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MatchMode(val key: String, val bnTitle: String, val enTitle: String, val defaultType: String, val defaultSlots: Int) {
    BR_SOLO("br_solo", "বিআর সোলো", "BR SOLO", "Solo", 48),
    BR_DUO("br_duo", "বিআর ডুও", "BR DUO", "Duo", 48),
    BR_PRO_LEAGUE("br_pro_league", "প্রো লিগ", "PRO LEAGUE", "Squad", 48),
    CLASH_SQUAD("clash_squad", "ক্ল্যাশ স্কোয়াড", "CLASH SQUAD", "Squad", 8),
    LONE_WOLF("lone_wolf", "লোন উলফ", "LONE WOLF", "1v1", 2);

    companion object {
        fun fromKey(raw: String?): MatchMode =
            entries.firstOrNull { it.key == raw } ?: BR_DUO
    }
}

enum class MatchStatus(val key: String, val bnLabel: String, val enLabel: String) {
    UPCOMING("upcoming", "আসন্ন", "Upcoming"),
    LIVE("live", "লাইভ", "Live"),
    FINISHED("finished", "সমাপ্ত", "Finished");

    companion object {
        fun fromKey(raw: String?): MatchStatus =
            entries.firstOrNull { it.key == raw } ?: UPCOMING
    }
}

enum class PaymentMethod(val key: String, val bnName: String, val enName: String) {
    BKASH("bkash", "বিকাশ", "bKash"),
    NAGAD("nagad", "নগদ", "Nagad");

    companion object {
        fun fromKey(raw: String?): PaymentMethod =
            entries.firstOrNull { it.key == raw } ?: BKASH
    }
}

enum class RequestStatus(val key: String, val bnLabel: String, val enLabel: String) {
    PENDING("pending", "অপেক্ষমান", "Pending"),
    APPROVED("approved", "অনুমোদিত", "Approved"),
    REJECTED("rejected", "বাতিল", "Rejected");

    companion object {
        fun fromKey(raw: String?): RequestStatus =
            entries.firstOrNull { it.key == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val inGameName: String = "",
    val numericId: Long = 100000L,
    val role: String = "player",
    val walletBalance: Long = 0L,
    val totalDeposit: Long = 0L,
    val totalWinnings: Long = 0L,
    val totalMatches: Long = 0L,
    val totalWins: Long = 0L,
    val lastJoinedMatchId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val bkashNumber: String = "01765452841",
    val nagadNumber: String = "01725539512",
    val groupLink: String = "https://t.me/Jihad_vai_yt",
    val supportLink: String = "https://t.me/Jihad_vai_yt",
    val firstPrize: Long = 50L,
    val secondPrize: Long = 40L,
    val thirdPrize: Long = 30L,
    val fourthPrize: Long = 20L,
    val fifthPrize: Long = 10L,
    val killRate: Long = 5L,
    val killCap: Long = 6L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun positionPrize(position: Int): Long = when (position) {
        1 -> firstPrize
        2 -> secondPrize
        3 -> thirdPrize
        4 -> fourthPrize
        5 -> fifthPrize
        else -> 0L
    }

    fun calculateTotalPrize(position: Int, kills: Int): Long {
        val cappedKills = kills.coerceIn(0, killCap.toInt())
        return positionPrize(position) + (cappedKills * killRate)
    }
}

@Keep
@IgnoreExtraProperties
data class TournamentMatch(
    @DocumentId val id: String = "",
    val matchNumber: Long = 11339L,
    val title: String = "",
    val mode: String = MatchMode.BR_DUO.key,
    val mapName: String = "Bermuda",
    val matchType: String = "Duo",
    val version: String = "TPP",
    val scheduledAtMillis: Long = 0L,
    val scheduledLabel: String = "",
    val entryFee: Long = 10L,
    val prizePool: Long = 420L,
    val perKill: Long = 5L,
    val maxSlots: Long = 48L,
    val filledSlots: Long = 0L,
    val takenSlots: List<Long> = emptyList(),
    val winnersSummary: List<String> = emptyList(),
    val status: String = MatchStatus.UPCOMING.key,
    val payoutDone: Boolean = false,
    val hasRoom: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRegistration(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val userId: String = "",
    val username: String = "",
    val inGameName: String = "",
    val slotNumber: Long = 1L,
    val slotLabel: String = "",
    val entryFee: Long = 0L,
    val paid: Boolean = false,
    val position: Long = 0L,
    val kills: Long = 0L,
    val prizeWon: Long = 0L,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomCredentials(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val groupLink: String = "",
    val paidRoster: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DepositRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val method: String = PaymentMethod.BKASH.key,
    val amount: Long = 0L,
    val trxId: String = "",
    val status: String = RequestStatus.PENDING.key,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val method: String = PaymentMethod.BKASH.key,
    val accountNumber: String = "",
    val amount: Long = 0L,
    val status: String = RequestStatus.PENDING.key,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "deposit",
    val title: String = "",
    val amount: Long = 0L,
    val credit: Boolean = false,
    val matchId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

fun formatSlotLabel(slotNumber: Int, mode: MatchMode): String {
    return when (mode) {
        MatchMode.BR_DUO -> {
            val team = ((slotNumber - 1) / 2) + 1
            val pos = ((slotNumber - 1) % 2) + 1
            "Slot $team · Pos $pos"
        }
        MatchMode.BR_PRO_LEAGUE, MatchMode.CLASH_SQUAD -> {
            val team = ((slotNumber - 1) / 4) + 1
            val pos = ((slotNumber - 1) % 4) + 1
            "Squad $team · Pos $pos"
        }
        else -> "Slot $slotNumber · Pos 1"
    }
}
