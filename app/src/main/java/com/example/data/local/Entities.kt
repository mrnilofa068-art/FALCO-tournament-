package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["sequenceNumber"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val sequenceNumber: Long,
    val playerName: String,
    val ffUid: String,
    val password: String,
    val walletBalance: Double = 0.0,
    val totalWon: Double = 0.0,
    val matchesPlayed: Int = 0,
    val hasDownloadedRecoveryCard: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val mode: String,
    val mapName: String,
    val entryFee: Double,
    val prizePool: Double,
    val perKillReward: Double,
    val maxSlots: Int,
    val matchTimeText: String,
    val status: String = TournamentStatus.UPCOMING,
    val roomId: String = "",
    val roomPassword: String = "",
    val rulesSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "registrations")
data class RegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tournamentId: Long,
    val userId: String,
    val inGameName: String,
    val ffUid: String,
    val teamSize: Int = 1,
    val teammateUids: String = "",
    val slotNumber: Int,
    val killsAwarded: Int = 0,
    val prizeWon: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val type: String,
    val amount: Double,
    val method: String,
    val accountOrSender: String,
    val referenceCode: String,
    val status: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "verified_payment_tokens",
    indices = [Index(value = ["method", "trxId"], unique = true)]
)
data class VerifiedPaymentTokenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val method: String,
    val trxId: String,
    val amount: Double,
    val senderHint: String = "",
    val isClaimed: Boolean = false,
    val claimedByUserId: String? = null,
    val claimedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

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
