package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.FlcoDatabase
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.preferences.PaymentNumbers
import com.example.data.preferences.SessionPreferences
import com.example.data.preferences.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlin.math.abs

data class DepositOutcome(
    val autoApproved: Boolean,
    val amount: Double,
    val trxId: String
)

data class ParsedPaymentSms(
    val method: String,
    val amountText: String,
    val trxId: String,
    val senderHint: String
)

class FlcoRepository(
    private val db: FlcoDatabase,
    private val sessionPrefs: SessionPreferences
) {
    private val userDao = db.userDao()
    private val tournamentDao = db.tournamentDao()
    private val registrationDao = db.registrationDao()
    private val transactionDao = db.walletTransactionDao()
    private val tokenDao = db.verifiedPaymentTokenDao()

    val sessionFlow: Flow<SessionState> = sessionPrefs.sessionFlow
    val paymentNumbersFlow: Flow<PaymentNumbers> = sessionPrefs.paymentNumbersFlow
    val allTournamentsFlow: Flow<List<TournamentEntity>> = tournamentDao.observeAllTournaments()
    val allRegistrationsFlow: Flow<List<RegistrationEntity>> = registrationDao.observeAllRegistrations()
    val allUsersFlow: Flow<List<UserEntity>> = userDao.observeAllUsers()
    val allTransactionsFlow: Flow<List<WalletTransactionEntity>> = transactionDao.observeAllTransactions()
    val allPaymentTokensFlow: Flow<List<VerifiedPaymentTokenEntity>> = tokenDao.observeAllTokens()

    val nextUserIdPreviewFlow: Flow<String> = combine(
        userDao.observeMaxSequenceNumber(),
        sessionPrefs.lastUserSequenceFlow
    ) { dbMaxSeq, prefsLastSeq ->
        formatSequentialUserId(maxOf(dbMaxSeq ?: 0L, prefsLastSeq) + 1L)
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
            val lastAllocated = sessionPrefs.getLastUserSequence()
            val created = db.withTransaction {
                if (cleanFfUid.isNotEmpty()) {
                    val existingUidUser = userDao.getUserByFfUid(cleanFfUid)
                    if (existingUidUser != null) {
                        throw IllegalArgumentException(
                            "Free Fire UID $cleanFfUid is already linked to User ID ${existingUidUser.userId}. Duplicate accounts are not allowed."
                        )
                    }
                }
                var nextSeq = maxOf(userDao.getMaxSequenceNumber() ?: 0L, lastAllocated) + 1L
                var fixedId = formatSequentialUserId(nextSeq)
                while (userDao.getUserById(fixedId) != null || userDao.getUserBySequenceNumber(nextSeq) != null) {
                    nextSeq += 1L
                    fixedId = formatSequentialUserId(nextSeq)
                }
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
            sessionPrefs.updateLastUserSequence(created.sequenceNumber)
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

        return runCatching {
            val user = userDao.getUserById(normalizedId)
                ?: throw IllegalArgumentException("User ID $normalizedId not found. Create a New ID first.")
            if (user.password != password) {
                throw IllegalArgumentException("Incorrect 10-character password.")
            }
            sessionPrefs.setPendingRecoveryUser(user.userId)
            user
        }
    }

    suspend fun completeMandatoryRecoveryDownload(userId: String): Result<Unit> = runCatching {
        val user = userDao.getUserById(userId) ?: error("User not found.")
        userDao.updateUser(user.copy(hasDownloadedRecoveryCard = true))
        sessionPrefs.setLoggedInUser(userId)
    }

    suspend fun loginAdmin(password: String): Result<Unit> = runCatching {
        val cleanPass = password.trim()
        if (cleanPass.isEmpty()) {
            throw IllegalArgumentException("Enter your admin password.")
        }
        val expected = sessionPrefs.getAdminPassword()
        val isDefaultWithKeyboardQuirk = expected == SessionPreferences.DEFAULT_ADMIN_PASSWORD &&
            cleanPass.replace(" ", "").equals(expected, ignoreCase = true)
        if (cleanPass != expected && !isDefaultWithKeyboardQuirk) {
            throw IllegalArgumentException("Invalid admin password. Please try again.")
        }
        sessionPrefs.setAdminLoggedIn(true)
    }

    suspend fun changeAdminPassword(currentPassword: String, newPassword: String): Result<Unit> {
        val expected = sessionPrefs.getAdminPassword()
        if (currentPassword.trim() != expected) {
            return Result.failure(IllegalArgumentException("Current admin password is incorrect."))
        }
        val cleanNew = newPassword.trim()
        if (cleanNew.length !in 6..24) {
            return Result.failure(IllegalArgumentException("New admin password must be 6–24 characters."))
        }
        sessionPrefs.setAdminPassword(cleanNew)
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
            val existingUidUser = userDao.getUserByFfUid(cleanUid)
            if (existingUidUser != null && existingUidUser.userId != userId) {
                throw IllegalArgumentException(
                    "Free Fire UID $cleanUid is already used by User ID ${existingUidUser.userId}."
                )
            }
            val user = userDao.getUserById(userId) ?: error("User not found.")
            userDao.updateUser(user.copy(playerName = cleanName, ffUid = cleanUid))
        }
    }

    suspend fun joinTournament(
        userId: String,
        tournamentId: Long,
        inGameName: String,
        ffUid: String,
        teamSize: Int = 1,
        teammateUids: List<String> = emptyList()
    ): Result<RegistrationEntity> {
        val cleanIgn = inGameName.trim()
        val cleanUid = ffUid.trim()
        val normalizedTeamSize = if (teamSize in listOf(1, 2, 4)) teamSize else 1
        val requiredTeammates = (normalizedTeamSize - 1).coerceAtLeast(0)
        val cleanTeammates = teammateUids.take(requiredTeammates).map { it.trim() }

        if (cleanIgn.isEmpty()) return Result.failure(IllegalArgumentException("Enter a valid In-Game Name."))
        if (cleanUid.isEmpty()) return Result.failure(IllegalArgumentException("Enter Player 1 Free Fire UID."))
        if (cleanTeammates.size < requiredTeammates || cleanTeammates.any { it.isEmpty() }) {
            return Result.failure(
                IllegalArgumentException("Enter all $normalizedTeamSize Free Fire UIDs for your squad/team.")
            )
        }
        val allUids = listOf(cleanUid) + cleanTeammates
        if (allUids.distinct().size != allUids.size) {
            return Result.failure(IllegalArgumentException("Each player in the team must have a different Free Fire UID."))
        }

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
                val totalFee = calculateEntryFee(tournament.mode, tournament.entryFee, normalizedTeamSize)
                if (user.walletBalance < totalFee) {
                    error("Insufficient wallet balance. Need ৳${totalFee.toInt()}.")
                }

                val slotNumber = currentCount + 1
                userDao.updateUser(
                    user.copy(
                        walletBalance = user.walletBalance - totalFee,
                        matchesPlayed = user.matchesPlayed + 1
                    )
                )
                val reg = RegistrationEntity(
                    tournamentId = tournamentId,
                    userId = userId,
                    inGameName = cleanIgn,
                    ffUid = cleanUid,
                    teamSize = normalizedTeamSize,
                    teammateUids = cleanTeammates.joinToString(", "),
                    slotNumber = slotNumber
                )
                val regId = registrationDao.insertRegistration(reg)
                if (totalFee > 0) {
                    val label = if (normalizedTeamSize > 1) "$normalizedTeamSize Players" else "Solo"
                    transactionDao.insertTransaction(
                        WalletTransactionEntity(
                            userId = userId,
                            type = TransactionType.ENTRY_FEE,
                            amount = totalFee,
                            method = "Arena Wallet",
                            accountOrSender = tournament.title,
                            referenceCode = "MATCH-$tournamentId",
                            status = TransactionStatus.COMPLETED,
                            note = "Entry fee for ${tournament.title} ($label)"
                        )
                    )
                }
                reg.copy(id = regId)
            }
        }
    }

    suspend fun savePaymentNumbers(numbers: PaymentNumbers): Result<Unit> = runCatching {
        sessionPrefs.setPaymentNumbers(numbers)
    }

    suspend fun adminAddPaymentToken(
        method: String,
        trxId: String,
        amount: Double,
        senderHint: String = ""
    ): Result<String> {
        val cleanTrx = trxId.trim().uppercase().replace(" ", "")
        if (cleanTrx.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid TrxID (at least 4 characters)."))
        }
        if (amount <= 0) {
            return Result.failure(IllegalArgumentException("Enter a valid positive amount."))
        }
        return runCatching {
            db.withTransaction {
                if (tokenDao.getByMethodAndTrxId(method, cleanTrx) != null) {
                    error("TrxID $cleanTrx for $method is already recorded.")
                }
                if (transactionDao.findDepositByMethodTrxStatus(method, cleanTrx, TransactionStatus.APPROVED) != null) {
                    error("TrxID $cleanTrx for $method has already been credited.")
                }

                val pendingTx = transactionDao.findDepositByMethodTrxStatus(
                    method = method,
                    trxId = cleanTrx,
                    status = TransactionStatus.PENDING
                )

                if (pendingTx != null && abs(pendingTx.amount - amount) < 0.01) {
                    val user = userDao.getUserById(pendingTx.userId) ?: error("Pending player not found.")
                    val now = System.currentTimeMillis()
                    tokenDao.insertToken(
                        VerifiedPaymentTokenEntity(
                            method = method,
                            trxId = cleanTrx,
                            amount = amount,
                            senderHint = senderHint.trim(),
                            isClaimed = true,
                            claimedByUserId = user.userId,
                            claimedAt = now
                        )
                    )
                    userDao.updateUser(user.copy(walletBalance = user.walletBalance + pendingTx.amount))
                    transactionDao.updateTransaction(
                        pendingTx.copy(
                            status = TransactionStatus.APPROVED,
                            note = "${pendingTx.note} • Auto-matched by TrxID"
                        )
                    )
                    "TrxID $cleanTrx matched pending deposit & auto-credited ৳${amount.toInt()} to ${user.userId}!"
                } else {
                    tokenDao.insertToken(
                        VerifiedPaymentTokenEntity(
                            method = method,
                            trxId = cleanTrx,
                            amount = amount,
                            senderHint = senderHint.trim(),
                            isClaimed = false
                        )
                    )
                    "TrxID $cleanTrx (৳${amount.toInt()}) saved! Player wallet auto-credits when they submit it."
                }
            }
        }
    }

    suspend fun deletePaymentToken(token: VerifiedPaymentTokenEntity) {
        tokenDao.deleteToken(token)
    }

    suspend fun requestDeposit(
        userId: String,
        amount: Double,
        method: String,
        senderNumber: String,
        trxId: String
    ): Result<DepositOutcome> {
        if (amount <= 0) return Result.failure(IllegalArgumentException("Enter a valid deposit amount."))
        val cleanSender = senderNumber.trim()
        val cleanTrx = trxId.trim().uppercase().replace(" ", "")
        if (cleanSender.length < 4) return Result.failure(IllegalArgumentException("Enter a valid sender number."))
        if (cleanTrx.length < 4) return Result.failure(IllegalArgumentException("Enter a valid Transaction ID (TrxID)."))

        return runCatching {
            db.withTransaction {
                if (transactionDao.findDepositByMethodTrxStatus(method, cleanTrx, TransactionStatus.APPROVED) != null) {
                    error("This TrxID ($cleanTrx) has already been credited.")
                }

                val matchedToken = tokenDao.getByMethodAndTrxId(method, cleanTrx)
                if (matchedToken != null) {
                    if (matchedToken.isClaimed) {
                        error("This TrxID ($cleanTrx) was already claimed.")
                    }
                    if (abs(matchedToken.amount - amount) >= 0.01) {
                        error("Amount mismatch! TrxID $cleanTrx is verified for ৳${matchedToken.amount.toInt()}, not ৳${amount.toInt()}.")
                    }
                    val user = userDao.getUserById(userId) ?: error("User not found.")
                    val now = System.currentTimeMillis()
                    tokenDao.updateToken(
                        matchedToken.copy(
                            isClaimed = true,
                            claimedByUserId = userId,
                            claimedAt = now
                        )
                    )
                    userDao.updateUser(user.copy(walletBalance = user.walletBalance + amount))
                    transactionDao.insertTransaction(
                        WalletTransactionEntity(
                            userId = userId,
                            type = TransactionType.DEPOSIT,
                            amount = amount,
                            method = method,
                            accountOrSender = cleanSender,
                            referenceCode = cleanTrx,
                            status = TransactionStatus.APPROVED,
                            note = "Auto-verified via $method TrxID"
                        )
                    )
                    DepositOutcome(autoApproved = true, amount = amount, trxId = cleanTrx)
                } else {
                    if (transactionDao.findDepositByMethodTrxStatus(method, cleanTrx, TransactionStatus.PENDING) != null) {
                        error("This TrxID ($cleanTrx) is already pending verification.")
                    }
                    transactionDao.insertTransaction(
                        WalletTransactionEntity(
                            userId = userId,
                            type = TransactionType.DEPOSIT,
                            amount = amount,
                            method = method,
                            accountOrSender = cleanSender,
                            referenceCode = cleanTrx,
                            status = TransactionStatus.PENDING,
                            note = "Deposit via $method (Waiting for TrxID match)"
                        )
                    )
                    DepositOutcome(autoApproved = false, amount = amount, trxId = cleanTrx)
                }
            }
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
                val matchingToken = tokenDao.getByMethodAndTrxId(tx.method, tx.referenceCode)
                if (matchingToken != null && !matchingToken.isClaimed) {
                    tokenDao.updateToken(
                        matchingToken.copy(
                            isClaimed = true,
                            claimedByUserId = user.userId,
                            claimedAt = System.currentTimeMillis()
                        )
                    )
                }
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

        fun defaultTeamSizeForMode(mode: String): Int = when {
            mode.contains("Squad", ignoreCase = true) || mode.contains("4v4", ignoreCase = true) -> 4
            mode.contains("Duo", ignoreCase = true) -> 2
            else -> 1
        }

        fun calculateEntryFee(mode: String, baseFee: Double, teamSize: Int): Double {
            val safeBase = baseFee.coerceAtLeast(0.0)
            return if (mode.contains("Solo", ignoreCase = true) && teamSize > 1) {
                safeBase * teamSize
            } else {
                safeBase
            }
        }

        fun parsePaymentSms(rawText: String, fallbackMethod: String = "bKash"): ParsedPaymentSms {
            val text = rawText.trim()
            val detectedMethod = when {
                text.contains("nagad", ignoreCase = true) -> "Nagad"
                text.contains("rocket", ignoreCase = true) -> "Rocket"
                text.contains("binance", ignoreCase = true) -> "Binance Pay"
                text.contains("bkash", ignoreCase = true) -> "bKash"
                else -> fallbackMethod
            }

            val primaryTrxRegex = Regex(
                """(?:TrxID|TxnID|TxnId|TxID|Transaction\s*ID|Trx\s*ID)[:\s#-]*([A-Za-z0-9]{5,30})""",
                RegexOption.IGNORE_CASE
            )
            val fallbackRefRegex = Regex(
                """\bRef(?:erence)?[:\s#-]*([A-Za-z0-9]{5,30})""",
                RegexOption.IGNORE_CASE
            )
            val trxId = (
                primaryTrxRegex.find(text)?.groupValues?.getOrNull(1)
                    ?: fallbackRefRegex.find(text)?.groupValues?.getOrNull(1)
                )?.uppercase().orEmpty()

            val prefixAmountRegex = Regex(
                """(?:Tk\.?|BDT|৳)\s*([0-9]+(?:,[0-9]{3})*(?:\.[0-9]+)?)""",
                RegexOption.IGNORE_CASE
            )
            val suffixAmountRegex = Regex(
                """\b([1-9][0-9]{0,5}(?:,[0-9]{3})*(?:\.[0-9]+)?)\s*(?:Tk\.?|BDT|taka)\b""",
                RegexOption.IGNORE_CASE
            )
            val rawAmt = prefixAmountRegex.find(text)?.groupValues?.getOrNull(1)
                ?: suffixAmountRegex.find(text)?.groupValues?.getOrNull(1).orEmpty()
            val cleanAmt = rawAmt.replace(",", "").let { numStr ->
                val dbl = numStr.toDoubleOrNull()
                if (dbl != null && dbl % 1.0 == 0.0) dbl.toInt().toString() else numStr
            }

            val senderRegex = Regex("""\b(01[3-9][0-9]{8})\b""")
            val sender = senderRegex.find(text)?.groupValues?.getOrNull(1).orEmpty()

            return ParsedPaymentSms(
                method = detectedMethod,
                amountText = cleanAmt,
                trxId = trxId,
                senderHint = sender
            )
        }
    }
}
