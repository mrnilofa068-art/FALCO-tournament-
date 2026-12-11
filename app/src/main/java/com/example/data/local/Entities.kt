package com.example.data.local

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserEntity(
    val authUid: String = "",
    val email: String = "",
    val userId: String = "",
    val sequenceNumber: Long = 0L,
    val playerName: String = "",
    val ffUid: String = "",
    val walletBalance: Double = 0.0,
    val totalWon: Double = 0.0,
    val matchesPlayed: Int = 0,
    val lastClaimedTokenId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class TournamentEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val mode: String = "BR Solo",
    val mapName: String = "Bermuda",
    val entryFee: Double = 0.0,
    val prizePool: Double = 0.0,
    val perKillReward: Double = 0.0,
    val maxSlots: Int = 48,
    val joinedCount: Int = 0,
    val matchTimeText: String = "",
    val status: String = TournamentStatus.UPCOMING,
    val roomId: String = "",
    val roomPassword: String = "",
    val rulesSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RegistrationEntity(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val authUid: String = "",
    val userId: String = "",
    val inGameName: String = "",
    val ffUid: String = "",
    val teamSize: Int = 1,
    val teammateUids: String = "",
    val slotNumber: Int = 0,
    val killsAwarded: Int = 0,
    val prizeWon: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransactionEntity(
    @DocumentId val id: String = "",
    val authUid: String = "",
    val userId: String = "",
    val type: String = "",
    val amount: Double = 0.0,
    val method: String = "",
    val accountOrSender: String = "",
    val referenceCode: String = "",
    val status: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class VerifiedPaymentTokenEntity(
    @DocumentId val id: String = "",
    val method: String = "",
    val trxId: String = "",
    val amount: Double = 0.0,
    val senderHint: String = "",
    val claimed: Boolean = false,
    val claimedByUserId: String? = null,
    val claimedByAuthUid: String? = null,
    @ServerTimestamp val claimedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isClaimed: Boolean
        get() = claimed
}

@Keep
@IgnoreExtraProperties
data class PaymentNumbers(
    val bkash: String = "",
    val nagad: String = "",
    val rocket: String = "",
    val binancePay: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun forMethod(method: String): String = when (method) {
        "bKash" -> bkash
        "Nagad" -> nagad
        "Rocket" -> rocket
        "Binance Pay" -> binancePay
        else -> ""
    }
}

@Keep
@IgnoreExtraProperties
data class AdminConfig(
    val adminEmail: String = DEFAULT_ADMIN_EMAIL,
    val adminPassword: String = DEFAULT_ADMIN_PASSWORD,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_ADMIN_EMAIL = "mrnilofa068@gmail.com"
        const val DEFAULT_ADMIN_PASSWORD = "1122334455"
    }
}

object TournamentStatus {
    const val UPCOMING = "UPCOMING"
    const val LIVE = "LIVE"
    const val COMPLETED = "COMPLETED"
}

object TransactionType {
    const val DEPOSIT = "DEPOSIT"
    const val WITHDRAW = "WITHDRAW"
    const val ENTRY_FEE = "ENTRY_FEE"
    const val PRIZE = "PRIZE"
    const val REFUND = "REFUND"
    const val ADMIN_CREDIT = "ADMIN_CREDIT"
}

object TransactionStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
    const val COMPLETED = "COMPLETED"
}
