package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FlcoDatabase
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.preferences.PaymentNumbers
import com.example.data.preferences.SessionPreferences
import com.example.data.preferences.SessionState
import com.example.data.repository.FlcoRepository
import com.example.util.CredentialsImageExporter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UiNotice {
    data class Success(val message: String) : UiNotice()
    data class Error(val message: String) : UiNotice()
}

@OptIn(ExperimentalCoroutinesApi::class)
class FlcoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FlcoDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    private val repository = FlcoRepository(db, prefs)

    val sessionState: StateFlow<SessionState> = repository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState())

    val nextUserIdPreview: StateFlow<String> = repository.nextUserIdPreviewFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "0000000001")

    val currentUser: StateFlow<UserEntity?> = sessionState
        .flatMapLatest { state ->
            val id = state.loggedInUserId
            if (id != null) repository.observeUser(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val pendingRecoveryUser: StateFlow<UserEntity?> = sessionState
        .flatMapLatest { state ->
            val id = state.pendingRecoveryUserId
            if (id != null) repository.observeUser(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tournaments: StateFlow<List<TournamentEntity>> = repository.allTournamentsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRegistrations: StateFlow<List<RegistrationEntity>> = repository.allRegistrationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userRegistrations: StateFlow<List<RegistrationEntity>> = sessionState
        .flatMapLatest { state ->
            val id = state.loggedInUserId
            if (id != null) repository.observeUserRegistrations(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<WalletTransactionEntity>> = sessionState
        .flatMapLatest { state ->
            val id = state.loggedInUserId
            if (id != null) repository.observeUserTransactions(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<WalletTransactionEntity>> = repository.allTransactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentNumbers: StateFlow<PaymentNumbers> = repository.paymentNumbersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PaymentNumbers())

    val allPaymentTokens: StateFlow<List<VerifiedPaymentTokenEntity>> = repository.allPaymentTokensFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _savedCardPath = MutableStateFlow<String?>(null)
    val savedCardPath: StateFlow<String?> = _savedCardPath.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _notices = MutableSharedFlow<UiNotice>(extraBufferCapacity = 8)
    val notices = _notices.asSharedFlow()

    init {
        viewModelScope.launch {
            runCatching {
                repository.clearStaleSessionIfMissing()
                repository.ensureSeedTournaments()
            }
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun registerUser(playerName: String, ffUid: String, password: String, confirmPassword: String) {
        if (_isBusy.value) return
        _authError.value = null
        if (password != confirmPassword) {
            _authError.value = "Passwords do not match."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            _savedCardPath.value = null
            try {
                val res = repository.registerUser(playerName, ffUid, password)
                res.onSuccess { user ->
                    _authError.value = null
                    emitSuccess("Account ${user.userId} created! Please take a screenshot.")
                }.onFailure { err ->
                    _authError.value = err.message ?: "Registration failed."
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
                val result = CredentialsImageExporter.saveRecoveryCardToGallery(context, user)
                result.onSuccess { path ->
                    _savedCardPath.value = path
                    emitSuccess("Saved to $path")
                }.onFailure { err ->
                    emitError(err.message ?: "Could not save recovery image.")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun confirmRecoveryDownloadedAndEnter(userId: String, hasCapturedOrSaved: Boolean = _savedCardPath.value != null) {
        if (!hasCapturedOrSaved && _savedCardPath.value == null) {
            emitError("Please take a screenshot or save the image first.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.completeMandatoryRecoveryDownload(userId)
                res.onSuccess {
                    _savedCardPath.value = null
                    emitSuccess("Welcome to FLCO Tournament!")
                }.onFailure { err ->
                    emitError(err.message ?: "Failed to complete setup.")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun loginUser(userId: String, password: String) {
        _authError.value = null
        viewModelScope.launch {
            _isBusy.value = true
            _savedCardPath.value = null
            try {
                val res = repository.loginUser(userId, password)
                res.onSuccess {
                    _authError.value = null
                    emitSuccess("Please take a screenshot before continuing.")
                }.onFailure { err ->
                    _authError.value = err.message ?: "Sign in failed."
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun loginAdmin(password: String) {
        _authError.value = null
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.loginAdmin(password)
                res.onSuccess {
                    _authError.value = null
                    emitSuccess("Admin Panel unlocked")
                }.onFailure { err ->
                    _authError.value = err.message ?: "Admin login failed."
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _savedCardPath.value = null
            _authError.value = null
            repository.logout()
        }
    }

    fun updateProfile(userId: String, playerName: String, ffUid: String) {
        viewModelScope.launch {
            repository.updatePlayerProfile(userId, playerName, ffUid)
                .onSuccess { emitSuccess("Profile updated") }
                .onFailure { emitError(it.message ?: "Could not update profile.") }
        }
    }

    fun joinTournament(
        userId: String,
        tournamentId: Long,
        inGameName: String,
        ffUid: String,
        teamSize: Int = 1,
        teammateUids: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinTournament(
                userId = userId,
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

    fun requestDeposit(userId: String, amountText: String, method: String, senderNumber: String, trxId: String) {
        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            emitError("Enter a valid numeric amount.")
            return
        }
        viewModelScope.launch {
            repository.requestDeposit(userId, amount, method, senderNumber, trxId)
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
                .onSuccess { emitSuccess("Payment receive numbers saved!") }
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
            emitSuccess("TrxID token removed")
        }
    }

    fun requestWithdraw(userId: String, amountText: String, method: String, receiverNumber: String) {
        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            emitError("Enter a valid numeric amount.")
            return
        }
        viewModelScope.launch {
            repository.requestWithdraw(userId, amount, method, receiverNumber)
                .onSuccess { emitSuccess("Withdrawal request submitted!") }
                .onFailure { emitError(it.message ?: "Withdrawal request failed.") }
        }
    }

    // Admin Operations
    fun approveTransaction(txId: Long) {
        viewModelScope.launch {
            repository.approveTransaction(txId)
                .onSuccess { emitSuccess("Transaction approved") }
                .onFailure { emitError(it.message ?: "Approval failed.") }
        }
    }

    fun rejectTransaction(txId: Long) {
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
                .onSuccess { emitSuccess("Tournament published!") }
                .onFailure { emitError(it.message ?: "Failed to create tournament.") }
        }
    }

    fun updateTournamentRoomAndStatus(
        tournamentId: Long,
        roomId: String,
        roomPassword: String,
        status: String
    ) {
        viewModelScope.launch {
            repository.updateTournamentRoomAndStatus(tournamentId, roomId, roomPassword, status)
                .onSuccess { emitSuccess("Match room & status updated") }
                .onFailure { emitError(it.message ?: "Update failed.") }
        }
    }

    fun deleteTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.deleteTournament(tournament)
            emitSuccess("Tournament removed")
        }
    }

    fun awardPrizeToParticipant(registrationId: Long, killsText: String, prizeText: String) {
        val kills = killsText.toIntOrNull() ?: 0
        val prize = prizeText.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            repository.awardPrizeToParticipant(registrationId, kills, prize)
                .onSuccess { emitSuccess("Prize credited to player wallet!") }
                .onFailure { emitError(it.message ?: "Could not award prize.") }
        }
    }

    fun adminAdjustUserWallet(userId: String, amountText: String, isCredit: Boolean, note: String) {
        val raw = amountText.toDoubleOrNull()
        if (raw == null || raw <= 0) {
            emitError("Enter a positive amount.")
            return
        }
        val delta = if (isCredit) raw else -raw
        viewModelScope.launch {
            repository.adminCreditOrAdjustUserWallet(userId, delta, note)
                .onSuccess { emitSuccess("Wallet updated for $userId") }
                .onFailure { emitError(it.message ?: "Wallet adjustment failed.") }
        }
    }

    fun adminResetUserPassword(userId: String, newPassword: String) {
        viewModelScope.launch {
            repository.adminResetUserPassword(userId, newPassword)
                .onSuccess { emitSuccess("Password updated for $userId") }
                .onFailure { emitError(it.message ?: "Password update failed.") }
        }
    }

    fun changeAdminPassword(
        currentPassword: String,
        newPassword: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.changeAdminPassword(currentPassword, newPassword)
                .onSuccess {
                    emitSuccess("Admin password changed!")
                    onSuccess()
                }
                .onFailure { err ->
                    val msg = err.message ?: "Could not change admin password."
                    onError(msg)
                    emitError(msg)
                }
        }
    }

    private fun emitSuccess(msg: String) {
        _notices.tryEmit(UiNotice.Success(msg))
    }

    private fun emitError(msg: String) {
        _notices.tryEmit(UiNotice.Error(msg))
    }
}
