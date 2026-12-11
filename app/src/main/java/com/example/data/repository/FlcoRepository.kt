package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.AdminConfig
import com.example.data.local.PaymentNumbers
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = Firebase.auth
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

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
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun statusRank(status: String): Int = when (status) {
        TournamentStatus.LIVE -> 0
        TournamentStatus.UPCOMING -> 1
        else -> 2
    }

    fun observePlayer(uid: String): Flow<UserEntity?> = flow {
        requireUserId()
        val docRef = db.collection("players").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.GET, docRef.path, uid)
                }
        )
    }

    fun observeTournaments(): Flow<List<TournamentEntity>> = flow {
        val uid = requireUserId()
        val path = "tournaments"
        emitAll(
            db.collection(path)
                .whereIn("status", listOf(TournamentStatus.UPCOMING, TournamentStatus.LIVE, TournamentStatus.COMPLETED))
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TournamentEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<TournamentEntity> { statusRank(it.status) }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeUserRegistrations(uid: String): Flow<List<RegistrationEntity>> = flow {
        requireUserId()
        val path = "registrations"
        emitAll(
            db.collection(path)
                .whereEqualTo("authUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RegistrationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeUserTransactions(uid: String): Flow<List<WalletTransactionEntity>> = flow {
        requireUserId()
        val path = "wallet_transactions"
        emitAll(
            db.collection(path)
                .whereEqualTo("authUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WalletTransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observePaymentNumbers(): Flow<PaymentNumbers> = flow {
        val uid = requireUserId()
        val docRef = db.collection("config").document("payment_numbers")
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PaymentNumbers::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: PaymentNumbers()
                    } else PaymentNumbers()
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.GET, docRef.path, uid)
                }
        )
    }

    fun observeAllUsersForAdmin(): Flow<List<UserEntity>> = flow {
        val uid = requireUserId()
        val path = "players"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sequenceNumber }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeAllRegistrationsForAdmin(): Flow<List<RegistrationEntity>> = flow {
        val uid = requireUserId()
        val path = "registrations"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RegistrationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.slotNumber }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeAllTransactionsForAdmin(): Flow<List<WalletTransactionEntity>> = flow {
        val uid = requireUserId()
        val path = "wallet_transactions"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WalletTransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<WalletTransactionEntity> { if (it.status == TransactionStatus.PENDING) 0 else 1 }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observePaymentTokensForAdmin(): Flow<List<VerifiedPaymentTokenEntity>> = flow {
        val uid = requireUserId()
        val path = "verified_payment_tokens"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VerifiedPaymentTokenEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<VerifiedPaymentTokenEntity> { if (it.claimed) 1 else 0 }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeAdminConfigForAdmin(): Flow<AdminConfig> = flow {
        val uid = requireUserId()
        val docRef = db.collection("config").document("admin")
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(AdminConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: AdminConfig(
                                adminEmail = auth.currentUser?.email?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL
                            )
                    } else {
                        AdminConfig(
                            adminEmail = auth.currentUser?.email?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL
                        )
                    }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.GET, docRef.path, uid)
                }
        )
    }

    private fun logAndRethrowIfNeeded(error: Throwable, op: OperationType, path: String, expectedUid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun ensurePlayerProfile(firebaseUser: FirebaseUser): Result<UserEntity> {
        val uid = firebaseUser.uid
        val path = "players/$uid"
        return try {
            val playerRef = db.collection("players").document(uid)
            val counterRef = db.collection("counters").document("users")
            val email = firebaseUser.email.orEmpty().trim().lowercase().take(120)
            val rawName = firebaseUser.displayName.orEmpty().trim()

            val resultUser = db.runTransaction { tx ->
                val existingSnap = tx.get(playerRef)
                if (existingSnap.exists()) {
                    return@runTransaction existingSnap.toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: throw IllegalStateException("Corrupt player record.")
                }

                val counterSnap = tx.get(counterRef)
                val assignedSeq: Long
                if (counterSnap.exists()) {
                    assignedSeq = counterSnap.getLong("nextSeq") ?: 1L
                    tx.update(
                        counterRef,
                        mapOf(
                            "nextSeq" to (assignedSeq + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    assignedSeq = 1L
                    tx.set(
                        counterRef,
                        mapOf(
                            "nextSeq" to 2L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val fixedUserId = formatSequentialUserId(assignedSeq)
                val safeName = rawName.take(40).let {
                    if (it.length >= 2) it else "Player ${fixedUserId.takeLast(4)}"
                }
                val defaultFfUid = "FF-${fixedUserId.takeLast(6)}"

                val payload = mapOf(
                    "authUid" to uid,
                    "email" to email,
                    "userId" to fixedUserId,
                    "sequenceNumber" to assignedSeq,
                    "playerName" to safeName,
                    "ffUid" to defaultFfUid,
                    "walletBalance" to 0.0,
                    "totalWon" to 0.0,
                    "matchesPlayed" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                tx.set(playerRef, payload)

                UserEntity(
                    authUid = uid,
                    email = email,
                    userId = fixedUserId,
                    sequenceNumber = assignedSeq,
                    playerName = safeName,
                    ffUid = defaultFfUid,
                    walletBalance = 0.0,
                    totalWon = 0.0,
                    matchesPlayed = 0
                )
            }.await()

            Result.success(resultUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIsCurrentUserAdmin(): Boolean {
        val current = auth.currentUser ?: return false
        return try {
            db.collection("config").document("admin").get().await()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val fse = generateSequence<Throwable>(e) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fse?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                false
            } else {
                current.email?.equals(AdminConfig.DEFAULT_ADMIN_EMAIL, ignoreCase = true) == true &&
                    current.isEmailVerified
            }
        }
    }

    suspend fun verifyAdminPassword(enteredPassword: String): Result<AdminConfig> {
        val cleanPass = enteredPassword.trim()
        if (cleanPass.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your admin password."))
        }
        val path = "config/admin"
        return try {
            val current = auth.currentUser
                ?: throw IllegalArgumentException("Sign in with your Admin Google account first.")

            val docRef = db.collection("config").document("admin")
            val snap = try {
                docRef.get().await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    throw IllegalArgumentException("This Google account (${current.email ?: "-"}) does not have Admin access.")
                }
                throw e
            }

            if (!snap.exists()) {
                val expected = AdminConfig.DEFAULT_ADMIN_PASSWORD
                val isDefaultWithSpaceQuirk = cleanPass.replace(" ", "").equals(expected, ignoreCase = true)
                if (cleanPass != expected && !isDefaultWithSpaceQuirk) {
                    throw IllegalArgumentException("Invalid admin password. Please try again.")
                }
                val bootstrapEmail = current.email?.trim()?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL
                docRef.set(
                    mapOf(
                        "adminEmail" to bootstrapEmail,
                        "adminPassword" to AdminConfig.DEFAULT_ADMIN_PASSWORD,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(AdminConfig(adminEmail = bootstrapEmail, adminPassword = AdminConfig.DEFAULT_ADMIN_PASSWORD))
            } else {
                val config = snap.toObject(AdminConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Admin config invalid.")
                val isDefaultWithSpaceQuirk = config.adminPassword == AdminConfig.DEFAULT_ADMIN_PASSWORD &&
                    cleanPass.replace(" ", "").equals(config.adminPassword, ignoreCase = true)
                if (cleanPass != config.adminPassword && !isDefaultWithSpaceQuirk) {
                    throw IllegalArgumentException("Invalid admin password. Please try again.")
                }
                Result.success(config)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun updateAdminCredentials(
        currentPassword: String,
        newEmail: String,
        newPassword: String
    ): Result<AdminConfig> {
        val cleanCurr = currentPassword.trim()
        val cleanEmail = newEmail.trim().lowercase()
        val cleanNewPass = newPassword.trim()
        val path = "config/admin"

        if (cleanCurr.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your current admin password."))
        }
        if (cleanEmail.length !in 5..120 || !Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""").matches(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid Admin Google Email (e.g. name@gmail.com)."))
        }

        return try {
            val current = auth.currentUser ?: error("Admin must be signed in with Google.")
            val docRef = db.collection("config").document("admin")
            val snap = docRef.get().await()
            val existingCfg = if (snap.exists()) {
                snap.toObject(AdminConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AdminConfig(adminEmail = current.email?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL)
            } else {
                AdminConfig(adminEmail = current.email?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL)
            }

            if (cleanCurr != existingCfg.adminPassword) {
                return Result.failure(IllegalArgumentException("Current admin password is incorrect."))
            }

            val finalPassword = if (cleanNewPass.isEmpty()) {
                existingCfg.adminPassword
            } else {
                if (cleanNewPass.length !in 6..24) {
                    return Result.failure(IllegalArgumentException("New admin password must be 6–24 characters."))
                }
                cleanNewPass
            }

            docRef.set(
                mapOf(
                    "adminEmail" to cleanEmail,
                    "adminPassword" to finalPassword,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(AdminConfig(adminEmail = cleanEmail, adminPassword = finalPassword))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureSeedTournamentsIfAdmin(): Result<Unit> {
        val path = "tournaments"
        return try {
            requireUserId()
            val existing = db.collection(path).limit(1).get().await()
            if (existing.isEmpty) {
                val batch = db.batch()
                val seeds = listOf(
                    mapOf(
                        "title" to "FLCO Bermuda Solo Cup #1",
                        "mode" to "BR Solo",
                        "mapName" to "Bermuda",
                        "entryFee" to 30.0,
                        "prizePool" to 1000.0,
                        "perKillReward" to 15.0,
                        "maxSlots" to 48,
                        "joinedCount" to 0,
                        "matchTimeText" to "Today • 8:00 PM",
                        "status" to TournamentStatus.UPCOMING,
                        "roomId" to "",
                        "roomPassword" to "",
                        "rulesSummary" to "No emulators, no teaming, level 35+ ID required. Room ID opens 10 mins early.",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    mapOf(
                        "title" to "FLCO Clash Squad 4v4 Rush",
                        "mode" to "CS 4v4",
                        "mapName" to "Kalahari",
                        "entryFee" to 50.0,
                        "prizePool" to 1600.0,
                        "perKillReward" to 20.0,
                        "maxSlots" to 16,
                        "joinedCount" to 0,
                        "matchTimeText" to "Today • 9:30 PM",
                        "status" to TournamentStatus.LIVE,
                        "roomId" to "77841209",
                        "roomPassword" to "FLCO44",
                        "rulesSummary" to "Best of 7 rounds. Unlimited ammo off. Screenshot winner screen.",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    mapOf(
                        "title" to "FLCO Purgatory Squad War",
                        "mode" to "BR Squad",
                        "mapName" to "Purgatory",
                        "entryFee" to 40.0,
                        "prizePool" to 2000.0,
                        "perKillReward" to 15.0,
                        "maxSlots" to 48,
                        "joinedCount" to 0,
                        "matchTimeText" to "Tomorrow • 7:30 PM",
                        "status" to TournamentStatus.UPCOMING,
                        "roomId" to "",
                        "roomPassword" to "",
                        "rulesSummary" to "Full squad fair play. No hacks or config files.",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                seeds.forEach { data ->
                    val ref = db.collection(path).document()
                    batch.set(ref, data)
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerProfile(playerName: String, ffUid: String): Result<Unit> {
        val cleanName = playerName.trim()
        val cleanUid = ffUid.trim()
        if (cleanName.length !in 2..40) {
            return Result.failure(IllegalArgumentException("In-Game Name must be 2–40 characters."))
        }
        if (cleanUid.length !in 1..30) {
            return Result.failure(IllegalArgumentException("Free Fire UID must be 1–30 characters."))
        }
        var docPath = "players"
        return try {
            val uid = requireUserId()
            val ref = db.collection("players").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "playerName" to cleanName,
                    "ffUid" to cleanUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinTournament(
        tournamentId: String,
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

        val path = "registrations/${tournamentId}"
        return try {
            val uid = requireUserId()
            val playerRef = db.collection("players").document(uid)
            val tourRef = db.collection("tournaments").document(tournamentId)
            val regRef = db.collection("registrations").document("${tournamentId}_$uid")
            val txRef = db.collection("wallet_transactions").document()

            val joined = db.runTransaction { tx ->
                val playerSnap = tx.get(playerRef)
                val player = playerSnap.toObject(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: error("Player account not found.")
                val tourSnap = tx.get(tourRef)
                val tournament = tourSnap.toObject(TournamentEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: error("Tournament not found.")

                if (tournament.status == TournamentStatus.COMPLETED) {
                    error("This tournament is already completed.")
                }
                if (tx.get(regRef).exists()) {
                    error("You already joined this tournament.")
                }
                if (tournament.joinedCount >= tournament.maxSlots) {
                    error("All ${tournament.maxSlots} slots are full.")
                }
                val totalFee = calculateEntryFee(tournament.mode, tournament.entryFee, normalizedTeamSize)
                if (player.walletBalance < totalFee) {
                    error("Insufficient wallet balance. Need ৳${totalFee.toInt()}.")
                }

                val slotNumber = tournament.joinedCount + 1
                val teammatesJoined = cleanTeammates.joinToString(", ").take(160)

                tx.update(
                    playerRef,
                    mapOf(
                        "walletBalance" to (player.walletBalance - totalFee),
                        "matchesPlayed" to (player.matchesPlayed + 1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    tourRef,
                    mapOf(
                        "joinedCount" to slotNumber,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    regRef,
                    mapOf(
                        "tournamentId" to tournamentId,
                        "authUid" to uid,
                        "userId" to player.userId,
                        "inGameName" to cleanIgn.take(40),
                        "ffUid" to cleanUid.take(30),
                        "teamSize" to normalizedTeamSize,
                        "teammateUids" to teammatesJoined,
                        "slotNumber" to slotNumber,
                        "killsAwarded" to 0,
                        "prizeWon" to 0.0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (totalFee > 0) {
                    val label = if (normalizedTeamSize > 1) "$normalizedTeamSize Players" else "Solo"
                    tx.set(
                        txRef,
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "type" to TransactionType.ENTRY_FEE,
                            "amount" to totalFee,
                            "method" to "Arena Wallet",
                            "accountOrSender" to tournament.title.take(80),
                            "referenceCode" to "MATCH-${tournamentId.take(12)}",
                            "status" to TransactionStatus.COMPLETED,
                            "note" to "Entry fee for ${tournament.title} ($label)".take(200),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                RegistrationEntity(
                    id = regRef.id,
                    tournamentId = tournamentId,
                    authUid = uid,
                    userId = player.userId,
                    inGameName = cleanIgn,
                    ffUid = cleanUid,
                    teamSize = normalizedTeamSize,
                    teammateUids = teammatesJoined,
                    slotNumber = slotNumber
                )
            }.await()

            Result.success(joined)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun savePaymentNumbers(numbers: PaymentNumbers): Result<Unit> {
        val path = "config/payment_numbers"
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "bkash" to numbers.bkash.trim().take(30),
                    "nagad" to numbers.nagad.trim().take(30),
                    "rocket" to numbers.rocket.trim().take(30),
                    "binancePay" to numbers.binancePay.trim().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddPaymentToken(
        method: String,
        trxId: String,
        amount: Double,
        senderHint: String = ""
    ): Result<String> {
        val cleanTrx = trxId.trim().uppercase().replace(" ", "")
        if (cleanTrx.length < 4 || cleanTrx.length > 40) {
            return Result.failure(IllegalArgumentException("Enter a valid TrxID (4–40 characters)."))
        }
        if (amount <= 0) {
            return Result.failure(IllegalArgumentException("Enter a valid positive amount."))
        }
        val tokenId = makeTokenDocId(method, cleanTrx)
        val path = "verified_payment_tokens/$tokenId"

        return try {
            requireUserId()
            val tokenRef = db.collection("verified_payment_tokens").document(tokenId)
            val existingPendingSnap = db.collection("wallet_transactions")
                .whereEqualTo("type", TransactionType.DEPOSIT)
                .whereEqualTo("method", method)
                .whereEqualTo("referenceCode", cleanTrx)
                .get()
                .await()

            val alreadyApproved = existingPendingSnap.documents.any {
                it.getString("status") == TransactionStatus.APPROVED
            }
            if (alreadyApproved) {
                return Result.failure(IllegalArgumentException("TrxID $cleanTrx for $method has already been credited."))
            }

            val pendingDoc = existingPendingSnap.documents.firstOrNull {
                it.getString("status") == TransactionStatus.PENDING
            }
            val pendingTx = pendingDoc?.toObject(
                WalletTransactionEntity::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val msg = db.runTransaction { tx ->
                if (tx.get(tokenRef).exists()) {
                    error("TrxID $cleanTrx for $method is already recorded.")
                }

                if (pendingTx != null && pendingDoc != null && abs(pendingTx.amount - amount) < 0.01) {
                    val playerRef = db.collection("players").document(pendingTx.authUid)
                    val player = tx.get(playerRef).toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: error("Pending player not found.")

                    tx.set(
                        tokenRef,
                        mapOf(
                            "method" to method,
                            "trxId" to cleanTrx,
                            "amount" to amount,
                            "senderHint" to senderHint.trim().take(40),
                            "claimed" to true,
                            "claimedByUserId" to player.userId,
                            "claimedByAuthUid" to player.authUid,
                            "claimedAt" to FieldValue.serverTimestamp(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + pendingTx.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        pendingDoc.reference,
                        mapOf(
                            "status" to TransactionStatus.APPROVED,
                            "note" to "${pendingTx.note} • Auto-matched by TrxID".take(200),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    "TrxID $cleanTrx matched pending deposit & auto-credited ৳${amount.toInt()} to ${player.userId}!"
                } else {
                    tx.set(
                        tokenRef,
                        mapOf(
                            "method" to method,
                            "trxId" to cleanTrx,
                            "amount" to amount,
                            "senderHint" to senderHint.trim().take(40),
                            "claimed" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    "TrxID $cleanTrx (৳${amount.toInt()}) saved! Player wallet auto-credits when they submit it."
                }
            }.await()

            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePaymentToken(token: VerifiedPaymentTokenEntity): Result<Unit> {
        val path = "verified_payment_tokens/${token.id}"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun requestDeposit(
        amount: Double,
        method: String,
        senderNumber: String,
        trxId: String
    ): Result<DepositOutcome> {
        if (amount <= 0) return Result.failure(IllegalArgumentException("Enter a valid deposit amount."))
        val cleanSender = senderNumber.trim().take(80)
        val cleanTrx = trxId.trim().uppercase().replace(" ", "").take(60)
        if (cleanSender.length < 4) return Result.failure(IllegalArgumentException("Enter a valid sender number."))
        if (cleanTrx.length < 4) return Result.failure(IllegalArgumentException("Enter a valid Transaction ID (TrxID)."))

        val tokenId = makeTokenDocId(method, cleanTrx)
        val path = "wallet_transactions"

        return try {
            val uid = requireUserId()
            val myTxSnap = db.collection("wallet_transactions")
                .whereEqualTo("authUid", uid)
                .get()
                .await()

            val myDeposits = myTxSnap.toObjects(
                WalletTransactionEntity::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).filter { it.type == TransactionType.DEPOSIT && it.method == method && it.referenceCode == cleanTrx }

            if (myDeposits.any { it.status == TransactionStatus.APPROVED }) {
                return Result.failure(IllegalArgumentException("This TrxID ($cleanTrx) has already been credited."))
            }

            val playerRef = db.collection("players").document(uid)
            val tokenRef = db.collection("verified_payment_tokens").document(tokenId)
            val txRef = db.collection("wallet_transactions").document()

            val outcome = db.runTransaction { tx ->
                val player = tx.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("User not found.")

                val tokenSnap = tx.get(tokenRef)
                if (tokenSnap.exists()) {
                    val token = tokenSnap.toObject(
                        VerifiedPaymentTokenEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: error("Invalid token.")

                    if (token.claimed) {
                        error("This TrxID ($cleanTrx) was already claimed.")
                    }
                    if (abs(token.amount - amount) >= 0.01) {
                        error("Amount mismatch! TrxID $cleanTrx is verified for ৳${token.amount.toInt()}, not ৳${amount.toInt()}.")
                    }

                    tx.update(
                        tokenRef,
                        mapOf(
                            "claimed" to true,
                            "claimedByUserId" to player.userId,
                            "claimedByAuthUid" to uid,
                            "claimedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + amount),
                            "lastClaimedTokenId" to tokenId,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        txRef,
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "type" to TransactionType.DEPOSIT,
                            "amount" to amount,
                            "method" to method,
                            "accountOrSender" to cleanSender,
                            "referenceCode" to cleanTrx,
                            "status" to TransactionStatus.APPROVED,
                            "note" to "Auto-verified via $method TrxID",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    DepositOutcome(autoApproved = true, amount = amount, trxId = cleanTrx)
                } else {
                    if (myDeposits.any { it.status == TransactionStatus.PENDING }) {
                        error("This TrxID ($cleanTrx) is already pending verification.")
                    }
                    tx.set(
                        txRef,
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "type" to TransactionType.DEPOSIT,
                            "amount" to amount,
                            "method" to method,
                            "accountOrSender" to cleanSender,
                            "referenceCode" to cleanTrx,
                            "status" to TransactionStatus.PENDING,
                            "note" to "Deposit via $method (Waiting for TrxID match)",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    DepositOutcome(autoApproved = false, amount = amount, trxId = cleanTrx)
                }
            }.await()

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun requestWithdraw(
        amount: Double,
        method: String,
        receiverNumber: String
    ): Result<Unit> {
        if (amount < 20) return Result.failure(IllegalArgumentException("Minimum withdrawal is ৳20."))
        val cleanReceiver = receiverNumber.trim().take(80)
        if (cleanReceiver.length < 4) return Result.failure(IllegalArgumentException("Enter a valid receiver number."))
        val path = "wallet_transactions"

        return try {
            val uid = requireUserId()
            val playerRef = db.collection("players").document(uid)
            val txRef = db.collection("wallet_transactions").document()

            db.runTransaction { tx ->
                val player = tx.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("User not found.")
                if (player.walletBalance < amount) {
                    error("Insufficient balance (Available: ৳${player.walletBalance.toInt()}).")
                }
                tx.update(
                    playerRef,
                    mapOf(
                        "walletBalance" to (player.walletBalance - amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "authUid" to uid,
                        "userId" to player.userId,
                        "type" to TransactionType.WITHDRAW,
                        "amount" to amount,
                        "method" to method,
                        "accountOrSender" to cleanReceiver,
                        "referenceCode" to "WD-${System.currentTimeMillis().toString().takeLast(6)}",
                        "status" to TransactionStatus.PENDING,
                        "note" to "Withdrawal to $method ($cleanReceiver)".take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun approveTransaction(txId: String): Result<Unit> {
        val path = "wallet_transactions/$txId"
        return try {
            requireUserId()
            val txRef = db.document(path)
            db.runTransaction { tr ->
                val item = tr.get(txRef).toObject(
                    WalletTransactionEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Transaction not found.")
                if (item.status != TransactionStatus.PENDING) error("Transaction already processed.")

                if (item.type == TransactionType.DEPOSIT) {
                    val playerRef = db.collection("players").document(item.authUid)
                    val player = tr.get(playerRef).toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: error("Player not found.")
                    tr.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + item.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tr.update(
                    txRef,
                    mapOf(
                        "status" to TransactionStatus.APPROVED,
                        "note" to "${item.note} • Approved".take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rejectTransaction(txId: String): Result<Unit> {
        val path = "wallet_transactions/$txId"
        return try {
            requireUserId()
            val txRef = db.document(path)
            db.runTransaction { tr ->
                val item = tr.get(txRef).toObject(
                    WalletTransactionEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Transaction not found.")
                if (item.status != TransactionStatus.PENDING) error("Transaction already processed.")

                if (item.type == TransactionType.WITHDRAW) {
                    val playerRef = db.collection("players").document(item.authUid)
                    val player = tr.get(playerRef).toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: error("Player not found.")
                    tr.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + item.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tr.update(
                    txRef,
                    mapOf(
                        "status" to TransactionStatus.REJECTED,
                        "note" to "${item.note} • Rejected".take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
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
        if (cleanTitle.length !in 3..80) return Result.failure(IllegalArgumentException("Title must be 3–80 characters."))
        if (maxSlots !in 2..100) return Result.failure(IllegalArgumentException("Max slots must be between 2 and 100."))
        val path = "tournaments"

        return try {
            requireUserId()
            db.collection(path).document().set(
                mapOf(
                    "title" to cleanTitle,
                    "mode" to mode,
                    "mapName" to mapName,
                    "entryFee" to entryFee.coerceAtLeast(0.0),
                    "prizePool" to prizePool.coerceAtLeast(0.0),
                    "perKillReward" to perKillReward.coerceAtLeast(0.0),
                    "maxSlots" to maxSlots,
                    "joinedCount" to 0,
                    "matchTimeText" to matchTimeText.trim().ifEmpty { "Soon" }.take(60),
                    "status" to TournamentStatus.UPCOMING,
                    "roomId" to "",
                    "roomPassword" to "",
                    "rulesSummary" to rulesSummary.trim().ifEmpty {
                        "Fair play rules apply. Room ID & Password appear before match start."
                    }.take(400),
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

    suspend fun updateTournamentRoomAndStatus(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        status: String
    ): Result<Unit> {
        val path = "tournaments/$tournamentId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "roomId" to roomId.trim().take(40),
                    "roomPassword" to roomPassword.trim().take(40),
                    "status" to status,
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

    suspend fun deleteTournament(tournament: TournamentEntity): Result<Unit> {
        val path = "tournaments/${tournament.id}"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun awardPrizeToParticipant(registrationId: String, kills: Int, prizeAmount: Double): Result<Unit> {
        if (kills < 0 || prizeAmount < 0) {
            return Result.failure(IllegalArgumentException("Kills and prize cannot be negative."))
        }
        val path = "registrations/$registrationId"
        return try {
            requireUserId()
            val regRef = db.document(path)
            val txRef = db.collection("wallet_transactions").document()

            db.runTransaction { tr ->
                val reg = tr.get(regRef).toObject(
                    RegistrationEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Registration not found.")
                val playerRef = db.collection("players").document(reg.authUid)
                val player = tr.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Player not found.")

                tr.update(
                    regRef,
                    mapOf(
                        "killsAwarded" to (reg.killsAwarded + kills),
                        "prizeWon" to (reg.prizeWon + prizeAmount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (prizeAmount > 0) {
                    tr.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + prizeAmount),
                            "totalWon" to (player.totalWon + prizeAmount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tr.set(
                        txRef,
                        mapOf(
                            "authUid" to player.authUid,
                            "userId" to player.userId,
                            "type" to TransactionType.PRIZE,
                            "amount" to prizeAmount,
                            "method" to "Arena Wallet",
                            "accountOrSender" to "Match #${reg.tournamentId.take(10)}",
                            "referenceCode" to "WIN-${reg.tournamentId.take(12)}",
                            "status" to TransactionStatus.COMPLETED,
                            "note" to "Prize awarded ($kills kills)".take(200),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreditOrAdjustUserWallet(playerAuthUid: String, amountDelta: Double, note: String): Result<Unit> {
        if (amountDelta == 0.0) return Result.failure(IllegalArgumentException("Amount cannot be zero."))
        val path = "players/$playerAuthUid"
        return try {
            requireUserId()
            val playerRef = db.document(path)
            val txRef = db.collection("wallet_transactions").document()

            db.runTransaction { tr ->
                val player = tr.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("User not found.")
                val nextBal = player.walletBalance + amountDelta
                if (nextBal < 0) error("Wallet balance cannot go below ৳0.")

                tr.update(
                    playerRef,
                    mapOf(
                        "walletBalance" to nextBal,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tr.set(
                    txRef,
                    mapOf(
                        "authUid" to player.authUid,
                        "userId" to player.userId,
                        "type" to if (amountDelta > 0) TransactionType.ADMIN_CREDIT else TransactionType.WITHDRAW,
                        "amount" to abs(amountDelta),
                        "method" to "Admin Panel",
                        "accountOrSender" to "FLCO Admin",
                        "referenceCode" to "ADM-${System.currentTimeMillis().toString().takeLast(6)}",
                        "status" to TransactionStatus.COMPLETED,
                        "note" to note.trim().ifEmpty {
                            if (amountDelta > 0) "Credited by Admin" else "Deducted by Admin"
                        }.take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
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

    companion object {
        fun formatSequentialUserId(sequenceNumber: Long): String {
            return sequenceNumber.toString().padStart(10, '0')
        }

        fun makeTokenDocId(method: String, trxId: String): String {
            val cleanMethod = method.lowercase().replace(Regex("[^a-z0-9]"), "").ifEmpty { "pay" }
            val cleanTrx = trxId.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
            return "${cleanMethod}_${cleanTrx}".take(120)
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
