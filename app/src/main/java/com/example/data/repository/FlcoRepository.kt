package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.FlcoDatabase
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.preferences.SessionPreferences
import com.example.data.preferences.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.math.abs

class FlcoRepository(
    private val db: FlcoDatabase,
    private val sessionPrefs: SessionPreferences
) {
    private val userDao = db.userDao()
    private val tournamentDao = db.tournamentDao()
    private val registrationDao = db.registrationDao()
    private val transactionDao = db.walletTransactionDao()

    val sessionFlow: Flow<SessionState> = sessionPrefs.sessionFlow
    val allTournamentsFlow: Flow<List<TournamentEntity>> = tournamentDao.observeAllTournaments()
    val allRegistrationsFlow: Flow<List<RegistrationEntity>> = registrationDao.observeAllRegistrations()
    val allUsersFlow: Flow<List<UserEntity>> = userDao.observeAllUsers()
    val allTransactionsFlow: Flow<List<WalletTransactionEntity>> = transactionDao.observeAllTransactions()

    val nextUserIdPreviewFlow: Flow<String> = userDao.observeMaxSequenceNumber().map { maxSeq ->
        formatSequentialUserId((maxSeq ?: 0L) + 1L)
    }

    fun observeUser(userId: String): Flow<UserEntity?> = userDao.observeUser(userId)

    fun observeUserRegistrations(userId: String): Flow<List<RegistrationEntity>> =
        registrationDao.observeUserRegistrations(userId)

    fun observeUserTransactions(userId: String): Flow<List<WalletTransactionEntity>> =
        transactionDao.observeUserTransactions(userId)

    suspend fun ensureSeedTournaments() {
        if (tournamentDao.countTournaments() == 0) {
            tournamentDao.insertAll(
                listOf(
                    TournamentEntity(
                        title = "FLCO Bermuda Solo Cup #1",
                        mode = "BR Solo",
                        mapName = "Bermuda",
                        entryFee = 30.0,
                        prizePool = 1000.0,
                        perKillReward = 15.0,
                        maxSlots = 48,
                        matchTimeText = "Today • 8:00 PM",
                        status = TournamentStatus.UPCOMING,
                        rulesSummary = "No emulators, no teaming, level 35+ ID required. Room ID opens 10 mins early."
                    ),
                    TournamentEntity(
                        title = "FLCO Clash Squad 4v4 Rush",
                        mode = "CS 4v4",
                        mapName = "Kalahari",
                        entryFee = 50.0,
                        prizePool = 1600.0,
                        perKillReward = 20.0,
                        maxSlots = 16,
                        matchTimeText = "Today • 9:30 PM",
                        status = TournamentStatus.LIVE,
                        roomId = "77841209",
                        roomPassword = "FLCO44",
                        rulesSummary = "Best of 7 rounds. Unlimited ammo off. Screenshot winner screen."
                    ),
                    TournamentEntity(
                        title = "FLCO Purgatory Squad War",
                        mode = "BR Squad",
                        mapName = "Purgatory",
                        entryFee = 40.0,
                        prizePool = 2000.0,
                        perKillReward = 15.0,
                        maxSlots = 48,
                        matchTimeText = "Tomorrow • 7:30 PM",
                        status = TournamentStatus.UPCOMING,
                        rulesSummary = "Full squad fair play. No hacks or config files."
                    )
                )
            )
        }
    }

    suspend fun registerUser(playerName: String, ffUid: String, password: String): Result<UserEntity> {
        val cleanName = playerName.trim()
        val cleanFfUid = ffUid.trim()
        if (cleanName.length !in 2..40) {
            return Result.failure(IllegalArgumentException("Enter an In-Game Name (2–40 characters)."))
        }
        if (password.length != 10) {
            return Result.failure(IllegalArgumentException("Password must be exactly 10 digits or characters."))
        }
        return runCatching {
            val created = db.withTransaction {
                val nextSeq = (userDao.getMaxSequenceNumber() ?: 0L) + 1L
                val fixedId = formatSequentialUserId(nextSeq)
                val finalFfUid = cleanFfUid.ifEmpty { "FF-${fixedId.takeLast(6)}" }.take(30)
                val user = UserEntity(
                    userId = fixedId,
                    sequenceNumber = nextSeq,
                    playerName = cleanName,
                    ffUid = finalFfUid,
                    password = password,
                    hasDownloadedRecoveryCard = false
                )
                userDao.insertUser(user)
                user
            }
            sessionPrefs.setPendingRecoveryUser(created.userId)
            created
        }
    }

    suspend fun loginUser(rawUserId: String, password: String): Result<UserEntity> {
        val cleanId = rawUserId.trim()
        if (cleanId.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your 10-digit User ID."))
        }
        if (password.length != 10) {
            return Result.failure(IllegalArgumentException("Password must be exactly 10 characters."))
        }
        val normalizedId = if (cleanId.all { it.isDigit() } && cleanId.length <= 10) {
            cleanId.padStart(10, '0')
        } else cleanId

        val user = userDao.getUserById(normalizedId)
            ?: return Result.failure(IllegalArgumentException("User ID $normalizedId not found."))
        if (user.password != password) {
            return Result.failure(IllegalArgumentException("Incorrect 10-character password."))
        }
        sessionPrefs.setPendingRecoveryUser(user.userId)
        return Result.success(user)
    }

    suspend fun completeMandatoryRecoveryDownload(userId: String): Result<Unit> = runCatching {
        val user = userDao.getUserById(userId) ?: error("User not found.")
        userDao.updateUser(user.copy(hasDownloadedRecoveryCard = true))
        sessionPrefs.setLoggedInUser(userId)
    }

    suspend fun loginAdmin(password: String): Result<Unit> {
        val expected = sessionPrefs.getAdminPassword()
        if (password != expected) {
            return Result.failure(IllegalArgumentException("Invalid admin password."))
        }
        sessionPrefs.setAdminLoggedIn(true)
        return Result.success(Unit)
    }

    suspend fun changeAdminPassword(currentPassword: String, newPassword: String): Result<Unit> {
        val expected = sessionPrefs.getAdminPassword()
        if (currentPassword != expected) {
            return Result.failure(IllegalArgumentException("Current admin password is incorrect."))
        }
        if (newPassword.length < 4) {
            return Result.failure(IllegalArgumentException("New password must be at least 4 characters."))
        }
        sessionPrefs.setAdminPassword(newPassword)
        return Result.success(Unit)
    }

    suspend fun logout() {
        sessionPrefs.logoutAll()
    }

    suspend fun clearStaleSessionIfMissing() {
        val state = sessionPrefs.sessionFlow.first()
        val activeId = state.loggedInUserId ?: state.pendingRecoveryUserId
        if (activeId != null && userDao.getUserById(activeId) == null) {
            sessionPrefs.logoutAll()
        }
    }

    suspend fun updatePlayerProfile(userId: String, playerName: String, ffUid: String): Result<Unit> {
        val cleanName = playerName.trim()
        val cleanUid = ffUid.trim()
        if (cleanName.length !in 2..40) {
            return Result.failure(IllegalArgumentException("In-Game Name must be 2–40 characters."))
        }
        if (cleanUid.length !in 1..30) {
            return Result.failure(IllegalArgumentException("Free Fire UID must be 1–30 characters."))
        }
        return runCatching {
            val user = userDao.getUserById(userId) ?: error("User not found.")
            userDao.updateUser(user.copy(playerName = cleanName, ffUid = cleanUid))
        }
    }

    suspend fun joinTournament(
        userId: String,
        tournamentId: Long,
        inGameName: String,
        ffUid: String
    ): Result<RegistrationEntity> {
        val cleanIgn = inGameName.trim()
        val cleanUid = ffUid.trim()
        if (cleanIgn.isEmpty()) return Result.failure(IllegalArgumentException("Enter a valid In-Game Name."))
        if (cleanUid.isEmpty()) return Result.failure(IllegalArgumentException("Enter a valid Free Fire UID."))

        return runCatching {
            db.withTransaction {
                val user = userDao.getUserById(userId) ?: error("Player account not found.")
                val tournament = tournamentDao.getTournamentById(tournamentId) ?: error("Tournament not found.")
                if (tournament.status == TournamentStatus.COMPLETED) {
                    error("This tournament is already completed.")
                }
                if (registrationDao.getUserRegistration(tournamentId, userId) != null) {
                    error("You already joined this tournament.")
                }
                val currentCount = registrationDao.countForTournament(tournamentId)
                if (currentCount >= tournament.maxSlots) {
                    error("All ${tournament.maxSlots} slots are full.")
                }
                if (user.walletBalance < tournament.entryFee) {
                    error("Insufficient wallet balance. Need ৳${tournament.entryFee.toInt()}.")
                }

                val slotNumber = currentCount + 1
                userDao.updateUser(
                    user.copy(
                        walletBalance = user.walletBalance - tournament.entryFee,
                        matchesPlayed = user.matchesPlayed + 1
                    )
                )
                val reg = RegistrationEntity(
                    tournamentId = tournamentId,
                    userId = userId,
                    inGameName = cleanIgn,
                    ffUid = cleanUid,
                    slotNumber = slotNumber
                )
                val regId = registrationDao.insertRegistration(reg)
                if (tournament.entryFee > 0) {
                    transactionDao.insertTransaction(
                        WalletTransactionEntity(
                            userId = userId,
                            type = TransactionType.ENTRY_FEE,
                            amount = tournament.entryFee,
                            method = "Arena Wallet",
                            accountOrSender = tournament.title,
                            referenceCode = "MATCH-$tournamentId",
                            status = TransactionStatus.COMPLETED,
                            note = "Entry fee for ${tournament.title}"
                        )
                    )
                }
                reg.copy(id = regId)
            }
        }
    }

    suspend fun requestDeposit(
        userId: String,
        amount: Double,
        method: String,
        senderNumber: String,
        trxId: String
    ): Result<Unit> {
        if (amount <= 0) return Result.failure(IllegalArgumentException("Enter a valid deposit amount."))
        val cleanSender = senderNumber.trim()
        val cleanTrx = trxId.trim().uppercase()
        if (cleanSender.length < 4) return Result.failure(IllegalArgumentException("Enter a valid sender number."))
        if (cleanTrx.length < 3) return Result.failure(IllegalArgumentException("Enter a valid Transaction ID (TrxID)."))

        return runCatching {
            transactionDao.insertTransaction(
                WalletTransactionEntity(
                    userId = userId,
                    type = TransactionType.DEPOSIT,
                    amount = amount,
                    method = method,
                    accountOrSender = cleanSender,
                    referenceCode = cleanTrx,
                    status = TransactionStatus.PENDING,
                    note = "Deposit request via $method"
                )
            )
        }
    }

    suspend fun requestWithdraw(
        userId: String,
        amount: Double,
        method: String,
        receiverNumber: String
    ): Result<Unit> {
        if (amount < 20) return Result.failure(IllegalArgumentException("Minimum withdrawal is ৳20."))
        val cleanReceiver = receiverNumber.trim()
        if (cleanReceiver.length < 4) return Result.failure(IllegalArgumentException("Enter a valid receiver number."))

        return runCatching {
            db.withTransaction {
                val user = userDao.getUserById(userId) ?: error("User not found.")
                if (user.walletBalance < amount) {
                    error("Insufficient balance (Available: ৳${user.walletBalance.toInt()}).")
                }
                userDao.updateUser(user.copy(walletBalance = user.walletBalance - amount))
                transactionDao.insertTransaction(
                    WalletTransactionEntity(
                        userId = userId,
                        type = TransactionType.WITHDRAW,
                        amount = amount,
                        method = method,
                        accountOrSender = cleanReceiver,
                        referenceCode = "WD-${System.currentTimeMillis().toString().takeLast(6)}",
                        status = TransactionStatus.PENDING,
                        note = "Withdrawal to $method ($cleanReceiver)"
                    )
                )
            }
        }
    }

    suspend fun approveTransaction(txId: Long): Result<Unit> = runCatching {
        db.withTransaction {
            val tx = transactionDao.getById(txId) ?: error("Transaction not found.")
            if (tx.status != TransactionStatus.PENDING) error("Transaction already processed.")
            if (tx.type == TransactionType.DEPOSIT) {
                val user = userDao.getUserById(tx.userId) ?: error("Player not found.")
                userDao.updateUser(user.copy(walletBalance = user.walletBalance + tx.amount))
            }
            transactionDao.updateTransaction(
                tx.copy(status = TransactionStatus.APPROVED, note = "${tx.note} • Approved")
            )
        }
    }

    suspend fun rejectTransaction(txId: Long): Result<Unit> = runCatching {
        db.withTransaction {
            val tx = transactionDao.getById(txId) ?: error("Transaction not found.")
            if (tx.status != TransactionStatus.PENDING) error("Transaction already processed.")
            if (tx.type == TransactionType.WITHDRAW) {
                val user = userDao.getUserById(tx.userId) ?: error("Player not found.")
                userDao.updateUser(user.copy(walletBalance = user.walletBalance + tx.amount))
            }
            transactionDao.updateTransaction(
                tx.copy(status = TransactionStatus.REJECTED, note = "${tx.note} • Rejected")
            )
        }
    }

    suspend fun createTournament(
        title: String,
        mode: String,
        mapName: String,
        entryFee: Double,
        prizePool: Double,
        perKillReward: Double,
        maxSlots: Int,
        matchTimeText: String,
        rulesSummary: String
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.length < 3) return Result.failure(IllegalArgumentException("Title must be at least 3 characters."))
        if (maxSlots !in 2..100) return Result.failure(IllegalArgumentException("Max slots must be between 2 and 100."))
        return runCatching {
            tournamentDao.insertTournament(
                TournamentEntity(
                    title = cleanTitle,
                    mode = mode,
                    mapName = mapName,
                    entryFee = entryFee.coerceAtLeast(0.0),
                    prizePool = prizePool.coerceAtLeast(0.0),
                    perKillReward = perKillReward.coerceAtLeast(0.0),
                    maxSlots = maxSlots,
                    matchTimeText = matchTimeText.trim().ifEmpty { "Soon" },
                    rulesSummary = rulesSummary.trim().ifEmpty {
                        "Fair play rules apply. Room ID & Password appear before match start."
                    }
                )
            )
        }
    }

    suspend fun updateTournamentRoomAndStatus(
        tournamentId: Long,
        roomId: String,
        roomPassword: String,
        status: String
    ): Result<Unit> = runCatching {
        val existing = tournamentDao.getTournamentById(tournamentId) ?: error("Tournament not found.")
        tournamentDao.updateTournament(
            existing.copy(
                roomId = roomId.trim(),
                roomPassword = roomPassword.trim(),
                status = status
            )
        )
    }

    suspend fun deleteTournament(tournament: TournamentEntity) {
        tournamentDao.deleteTournament(tournament)
    }

    suspend fun awardPrizeToParticipant(registrationId: Long, kills: Int, prizeAmount: Double): Result<Unit> {
        if (kills < 0 || prizeAmount < 0) {
            return Result.failure(IllegalArgumentException("Kills and prize cannot be negative."))
        }
        return runCatching {
            db.withTransaction {
                val reg = registrationDao.getById(registrationId) ?: error("Registration not found.")
                val user = userDao.getUserById(reg.userId) ?: error("Player not found.")
                registrationDao.updateRegistration(
                    reg.copy(
                        killsAwarded = reg.killsAwarded + kills,
                        prizeWon = reg.prizeWon + prizeAmount
                    )
                )
                if (prizeAmount > 0) {
                    userDao.updateUser(
                        user.copy(
                            walletBalance = user.walletBalance + prizeAmount,
                            totalWon = user.totalWon + prizeAmount
                        )
                    )
                    transactionDao.insertTransaction(
                        WalletTransactionEntity(
                            userId = user.userId,
                            type = TransactionType.PRIZE,
                            amount = prizeAmount,
                            method = "Arena Wallet",
                            accountOrSender = "Match #${reg.tournamentId}",
                            referenceCode = "WIN-${reg.tournamentId}",
                            status = TransactionStatus.COMPLETED,
                            note = "Prize awarded ($kills kills)"
                        )
                    )
                }
            }
        }
    }

    suspend fun adminCreditOrAdjustUserWallet(userId: String, amountDelta: Double, note: String): Result<Unit> {
        if (amountDelta == 0.0) return Result.failure(IllegalArgumentException("Amount cannot be zero."))
        return runCatching {
            db.withTransaction {
                val user = userDao.getUserById(userId) ?: error("User not found.")
                val nextBal = user.walletBalance + amountDelta
                if (nextBal < 0) error("Wallet balance cannot go below ৳0.")
                userDao.updateUser(user.copy(walletBalance = nextBal))
                transactionDao.insertTransaction(
                    WalletTransactionEntity(
                        userId = userId,
                        type = if (amountDelta > 0) TransactionType.ADMIN_CREDIT else TransactionType.WITHDRAW,
                        amount = abs(amountDelta),
                        method = "Admin Panel",
                        accountOrSender = "FLCO Admin",
                        referenceCode = "ADM-${System.currentTimeMillis().toString().takeLast(6)}",
                        status = TransactionStatus.COMPLETED,
                        note = note.trim().ifEmpty {
                            if (amountDelta > 0) "Credited by Admin" else "Deducted by Admin"
                        }
                    )
                )
            }
        }
    }

    suspend fun adminResetUserPassword(userId: String, newPassword: String): Result<Unit> {
        if (newPassword.length != 10) {
            return Result.failure(IllegalArgumentException("Password must be exactly 10 characters."))
        }
        return runCatching {
            val user = userDao.getUserById(userId) ?: error("User not found.")
            userDao.updateUser(user.copy(password = newPassword))
        }
    }

    companion object {
        fun formatSequentialUserId(sequenceNumber: Long): String {
            return sequenceNumber.toString().padStart(10, '0')
        }
    }
}
