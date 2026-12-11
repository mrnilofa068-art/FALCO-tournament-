package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdminConfig
import com.example.data.local.PaymentNumbers
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.FlcoRepository
import com.example.util.CredentialsImageExporter
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UiNotice {
    data class Success(val message: String) : UiNotice()
    data class Error(val message: String) : UiNotice()
}

@OptIn(ExperimentalCoroutinesApi::class)
class FlcoViewModel(
    private val repository: FlcoRepository,
    val currentUserId: String
) : ViewModel() {

    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _isCurrentUserAdmin = MutableStateFlow(false)
    val isCurrentUserAdmin: StateFlow<Boolean> = _isCurrentUserAdmin.asStateFlow()

    private val _isProfileInitializing = MutableStateFlow(true)
    val isProfileInitializing: StateFlow<Boolean> = _isProfileInitializing.asStateFlow()

    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _adminAuthError = MutableStateFlow<String?>(null)
    val adminAuthError: StateFlow<String?> = _adminAuthError.asStateFlow()

    private val _notices = MutableSharedFlow<UiNotice>(extraBufferCapacity = 8)
    val notices = _notices.asSharedFlow()

    private fun unwrapFirestoreError(error: Throwable): Exception? {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: (error as? Exception)
    }

    val currentUser: StateFlow<UserEntity?> = repository.observePlayer(currentUserId)
        .catch { err ->
            val fse = unwrapFirestoreError(err)
            if (fse != null) _profileError.value = fse.localizedMessage ?: "Failed to load player profile."
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tournaments: StateFlow<List<TournamentEntity>> = repository.observeTournaments()
        .catch { err ->
            val fse = unwrapFirestoreError(err)
            if (fse != null) emitError(fse.localizedMessage ?: "Failed to sync tournaments.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userRegistrations: StateFlow<List<RegistrationEntity>> = repository.observeUserRegistrations(currentUserId)
        .catch { err ->
            unwrapFirestoreError(err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<WalletTransactionEntity>> = repository.observeUserTransactions(currentUserId)
        .catch { err ->
            unwrapFirestoreError(err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentNumbers: StateFlow<PaymentNumbers> = repository.observePaymentNumbers()
        .catch { err ->
            unwrapFirestoreError(err)
            emit(PaymentNumbers())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PaymentNumbers())

    // Admin-only real-time listeners: strictly gated by isAdminUnlocked so regular players never hit PERMISSION_DENIED
    val allUsers: StateFlow<List<UserEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeAllUsersForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRegistrations: StateFlow<List<RegistrationEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeAllRegistrationsForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<WalletTransactionEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeAllTransactionsForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPaymentTokens: StateFlow<List<VerifiedPaymentTokenEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observePaymentTokensForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminConfig: StateFlow<AdminConfig> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeAdminConfigForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(AdminConfig())
                }
            } else flowOf(AdminConfig())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminConfig())

    fun ensurePlayerProfile(firebaseUser: FirebaseUser) {
        viewModelScope.launch {
            _isProfileInitializing.value = true
            _profileError.value = null
            try {
                val adminStatus = repository.checkIsCurrentUserAdmin()
                _isCurrentUserAdmin.value = adminStatus

                val res = repository.ensurePlayerProfile(firebaseUser)
                res.onFailure { err ->
                    _profileError.value = err.localizedMessage ?: "Failed to create your player profile."
                }
                if (adminStatus) {
                    repository.ensureSeedTournamentsIfAdmin()
                }
            } finally {
                _isProfileInitializing.value = false
            }
        }
    }

    fun clearAdminAuthError() {
        _adminAuthError.value = null
    }

    fun unlockAdmin(
        password: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (_isBusy.value) return
        _adminAuthError.value = null
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.verifyAdminPassword(password)
                res.onSuccess {
                    _isCurrentUserAdmin.value = true
                    _isAdminUnlocked.value = true
                    _adminAuthError.value = null
                    repository.ensureSeedTournamentsIfAdmin()
                    emitSuccess("Admin Panel unlocked")
                    onSuccess()
                }.onFailure { err ->
                    val msg = err.message ?: "Admin verification failed."
                    _adminAuthError.value = msg
                    onError(msg)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun lockAdmin() {
        _isAdminUnlocked.value = false
        _adminAuthError.value = null
    }

    fun updateAdminCredentials(
        currentPassword: String,
        newEmail: String,
        newPassword: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.updateAdminCredentials(currentPassword, newEmail, newPassword)
                res.onSuccess { updated ->
                    val currentSignedInEmail = Firebase.auth.currentUser?.email?.trim()?.lowercase()
                    if (currentSignedInEmail != updated.adminEmail.lowercase()) {
                        _isAdminUnlocked.value = false
                        _isCurrentUserAdmin.value = false
                        emitSuccess("Admin credentials updated! Sign in with ${updated.adminEmail} for Admin access.")
                    } else {
                        emitSuccess("Admin email & password updated!")
                    }
                    onSuccess()
                }.onFailure { err ->
                    val msg = err.message ?: "Could not update admin credentials."
                    onError(msg)
                    emitError(msg)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun downloadRecoveryCard(context: Context, user: UserEntity) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                CredentialsImageExporter.saveRecoveryCardToGallery(context, user)
                    .onSuccess { path -> emitSuccess("ID Card saved to $path") }
                    .onFailure { err -> emitError(err.message ?: "Could not save ID card image.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun updateProfile(playerName: String, ffUid: String) {
        viewModelScope.launch {
            repository.updatePlayerProfile(playerName, ffUid)
                .onSuccess { emitSuccess("Profile updated") }
                .onFailure { emitError(it.message ?: "Could not update profile.") }
        }
    }

    fun joinTournament(
        tournamentId: String,
        inGameName: String,
        ffUid: String,
        teamSize: Int = 1,
        teammateUids: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinTournament(
                tournamentId = tournamentId,
                inGameName = inGameName,
                ffUid = ffUid,
                teamSize = teamSize,
                teammateUids = teammateUids
            )
            _isBusy.value = false
            res.onSuccess { reg ->
                val teamText = if (reg.teamSize > 1) " (${reg.teamSize} Players)" else ""
                emitSuccess("Joined match! Your Slot #${reg.slotNumber}$teamText")
            }.onFailure { err ->
                emitError(err.message ?: "Could not join tournament.")
            }
        }
    }

    fun requestDeposit(amountText: String, method: String, senderNumber: String, trxId: String) {
        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            emitError("Enter a valid numeric amount.")
            return
        }
        viewModelScope.launch {
            repository.requestDeposit(amount, method, senderNumber, trxId)
                .onSuccess { outcome ->
                    if (outcome.autoApproved) {
                        emitSuccess("Auto-verified! ৳${outcome.amount.toInt()} added to your wallet instantly!")
                    } else {
                        emitSuccess("Submitted! Wallet updates automatically once TrxID ${outcome.trxId} is verified.")
                    }
                }
                .onFailure { emitError(it.message ?: "Deposit request failed.") }
        }
    }

    fun requestWithdraw(amountText: String, method: String, receiverNumber: String) {
        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            emitError("Enter a valid numeric amount.")
            return
        }
        viewModelScope.launch {
            repository.requestWithdraw(amount, method, receiverNumber)
                .onSuccess { emitSuccess("Withdrawal request submitted!") }
                .onFailure { emitError(it.message ?: "Withdrawal request failed.") }
        }
    }

    // Admin Operations
    fun savePaymentNumbers(bkash: String, nagad: String, rocket: String, binancePay: String) {
        viewModelScope.launch {
            repository.savePaymentNumbers(
                PaymentNumbers(
                    bkash = bkash,
                    nagad = nagad,
                    rocket = rocket,
                    binancePay = binancePay
                )
            )
                .onSuccess { emitSuccess("Payment receive numbers synced live!") }
                .onFailure { emitError(it.message ?: "Could not save payment numbers.") }
        }
    }

    fun adminAddPaymentToken(method: String, trxId: String, amountText: String, senderHint: String = "") {
        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            emitError("Enter a valid positive amount.")
            return
        }
        viewModelScope.launch {
            repository.adminAddPaymentToken(method, trxId, amount, senderHint)
                .onSuccess { msg -> emitSuccess(msg) }
                .onFailure { emitError(it.message ?: "Could not save TrxID token.") }
        }
    }

    fun deletePaymentToken(token: VerifiedPaymentTokenEntity) {
        viewModelScope.launch {
            repository.deletePaymentToken(token)
                .onSuccess { emitSuccess("TrxID token removed") }
                .onFailure { emitError(it.message ?: "Could not delete TrxID token.") }
        }
    }

    fun approveTransaction(txId: String) {
        viewModelScope.launch {
            repository.approveTransaction(txId)
                .onSuccess { emitSuccess("Transaction approved") }
                .onFailure { emitError(it.message ?: "Approval failed.") }
        }
    }

    fun rejectTransaction(txId: String) {
        viewModelScope.launch {
            repository.rejectTransaction(txId)
                .onSuccess { emitSuccess("Transaction rejected") }
                .onFailure { emitError(it.message ?: "Rejection failed.") }
        }
    }

    fun createTournament(
        title: String,
        mode: String,
        mapName: String,
        entryFeeText: String,
        prizePoolText: String,
        perKillText: String,
        maxSlotsText: String,
        matchTimeText: String,
        rulesSummary: String
    ) {
        val entryFee = entryFeeText.toDoubleOrNull() ?: 0.0
        val prizePool = prizePoolText.toDoubleOrNull() ?: 0.0
        val perKill = perKillText.toDoubleOrNull() ?: 0.0
        val maxSlots = maxSlotsText.toIntOrNull() ?: 48
        viewModelScope.launch {
            repository.createTournament(
                title = title,
                mode = mode,
                mapName = mapName,
                entryFee = entryFee,
                prizePool = prizePool,
                perKillReward = perKill,
                maxSlots = maxSlots,
                matchTimeText = matchTimeText,
                rulesSummary = rulesSummary
            )
                .onSuccess { emitSuccess("Tournament published live to all players!") }
                .onFailure { emitError(it.message ?: "Failed to create tournament.") }
        }
    }

    fun updateTournamentRoomAndStatus(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        status: String
    ) {
        viewModelScope.launch {
            repository.updateTournamentRoomAndStatus(tournamentId, roomId, roomPassword, status)
                .onSuccess { emitSuccess("Match room & status synced live") }
                .onFailure { emitError(it.message ?: "Update failed.") }
        }
    }

    fun deleteTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.deleteTournament(tournament)
                .onSuccess { emitSuccess("Tournament removed") }
                .onFailure { emitError(it.message ?: "Delete failed.") }
        }
    }

    fun awardPrizeToParticipant(registrationId: String, killsText: String, prizeText: String) {
        val kills = killsText.toIntOrNull() ?: 0
        val prize = prizeText.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            repository.awardPrizeToParticipant(registrationId, kills, prize)
                .onSuccess { emitSuccess("Prize credited to player wallet!") }
                .onFailure { emitError(it.message ?: "Could not award prize.") }
        }
    }

    fun adminAdjustUserWallet(playerAuthUid: String, userIdLabel: String, amountText: String, isCredit: Boolean, note: String) {
        val raw = amountText.toDoubleOrNull()
        if (raw == null || raw <= 0) {
            emitError("Enter a positive amount.")
            return
        }
        val delta = if (isCredit) raw else -raw
        viewModelScope.launch {
            repository.adminCreditOrAdjustUserWallet(playerAuthUid, delta, note)
                .onSuccess { emitSuccess("Wallet updated for $userIdLabel") }
                .onFailure { emitError(it.message ?: "Wallet adjustment failed.") }
        }
    }

    private fun emitSuccess(msg: String) {
        _notices.tryEmit(UiNotice.Success(msg))
    }

    private fun emitError(msg: String) {
        _notices.tryEmit(UiNotice.Error(msg))
    }
}
