package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.PaymentNumbers
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.FlcoRepository
import com.example.ui.FlcoViewModel
import com.example.ui.UiNotice
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOutFromGoogle
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.PasteIconButton
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TournamentsLobbyScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.flcoFieldColors
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.FlcoTournamentTheme
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FlcoTournamentTheme {
                FlcoTournamentApp()
            }
        }
    }
}

@Composable
fun FlcoTournamentApp() {
    val context = LocalContext.current
    val isFirebaseReady = remember(context) {
        FirebaseApp.getApps(context).isNotEmpty() ||
            runCatching { FirebaseApp.initializeApp(context) }.getOrNull() != null
    }
    if (!isFirebaseReady) {
        MissingFirebaseConfigScreen()
        return
    }

    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val authStateFlow = remember { Firebase.auth.authStateFlow() }
    val currentFirebaseUser by authStateFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var autoSignInDone by remember { mutableStateOf(Firebase.auth.currentUser != null) }
    var isGoogleSignInBusy by remember { mutableStateOf(false) }
    var googleAuthError by remember { mutableStateOf<String?>(null) }

    // Holds password entered on AuthScreen Admin tab while Google Sign-In completes
    var pendingAdminPassword by remember { mutableStateOf<String?>(null) }
    var showAuthScreenInsteadOfShell by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!autoSignInDone) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { autoSignInDone = true },
                onUnauthenticated = { autoSignInDone = true },
                scope = scope
            )
        }
    }

    fun triggerGoogleSignIn(forAdminWithPassword: String? = null) {
        googleAuthError = null
        isGoogleSignInBusy = true
        pendingAdminPassword = forAdminWithPassword
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { user ->
                isGoogleSignInBusy = false
                if (user != null) {
                    showAuthScreenInsteadOfShell = false
                }
            },
            onAuthError = { msg ->
                isGoogleSignInBusy = false
                pendingAdminPassword = null
                googleAuthError = msg
            },
            onAuthCancelled = {
                isGoogleSignInBusy = false
                pendingAdminPassword = null
            },
            scope = scope
        )
    }

    val activeUser = currentFirebaseUser
    if (!autoSignInDone && activeUser == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = EmberOrange)
        }
        return
    }

    if (activeUser == null || showAuthScreenInsteadOfShell) {
        AuthScreen(
            isBusy = isGoogleSignInBusy,
            authError = googleAuthError,
            signedInEmail = activeUser?.email,
            initialTab = if (activeUser != null) 1 else 0,
            onClearError = { googleAuthError = null },
            onPlayerGoogleSignIn = { triggerGoogleSignIn(null) },
            onAdminSignInAndUnlock = { enteredPass ->
                if (enteredPass.trim().isEmpty()) {
                    googleAuthError = "Enter your admin password."
                } else if (activeUser != null) {
                    pendingAdminPassword = enteredPass.trim()
                    showAuthScreenInsteadOfShell = false
                } else {
                    triggerGoogleSignIn(enteredPass.trim())
                }
            },
            onAdminSwitchGoogle = {
                signOutFromGoogle(
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = {
                        googleAuthError = null
                        pendingAdminPassword = null
                        showAuthScreenInsteadOfShell = false
                    }
                )
            }
        )
    } else {
        key(activeUser.uid) {
            AuthenticatedFlcoApp(
                firebaseUser = activeUser,
                initialPendingAdminPassword = pendingAdminPassword,
                onConsumePendingAdminPassword = { pendingAdminPassword = null },
                onReturnToAdminLoginError = { msg ->
                    googleAuthError = msg
                    showAuthScreenInsteadOfShell = true
                },
                onSignOut = {
                    signOutFromGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = {
                            googleAuthError = null
                            pendingAdminPassword = null
                            showAuthScreenInsteadOfShell = false
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun MissingFirebaseConfigScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = EmberOrangeBright,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "Firebase Config Missing",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "This APK was built without app/google-services.json. Upload app/google-services.json to your GitHub app/ folder and rebuild the APK, or generate the APK directly from AI Studio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedFlcoApp(
    firebaseUser: FirebaseUser,
    initialPendingAdminPassword: String?,
    onConsumePendingAdminPassword: () -> Unit,
    onReturnToAdminLoginError: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val uid = firebaseUser.uid

    val viewModel: FlcoViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                val repo = FlcoRepository(db)
                FlcoViewModel(repo, uid)
            }
        }
    )

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isProfileInitializing by viewModel.isProfileInitializing.collectAsStateWithLifecycle()
    val profileError by viewModel.profileError.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val isCurrentUserAdmin by viewModel.isCurrentUserAdmin.collectAsStateWithLifecycle()
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val userRegistrations by viewModel.userRegistrations.collectAsStateWithLifecycle()
    val userTransactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val paymentNumbers by viewModel.paymentNumbers.collectAsStateWithLifecycle()

    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allRegistrations by viewModel.allRegistrations.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val allPaymentTokens by viewModel.allPaymentTokens.collectAsStateWithLifecycle()
    val adminConfig by viewModel.adminConfig.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var lastNoticeIsError by remember { mutableIntStateOf(0) }
    var showProfileAdminUnlockDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uid) {
        viewModel.ensurePlayerProfile(firebaseUser)
    }

    LaunchedEffect(initialPendingAdminPassword) {
        val pendingPass = initialPendingAdminPassword
        if (!pendingPass.isNullOrBlank()) {
            onConsumePendingAdminPassword()
            viewModel.unlockAdmin(
                password = pendingPass,
                onError = { errMsg ->
                    onReturnToAdminLoginError(errMsg)
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.notices.collect { notice ->
            lastNoticeIsError = if (notice is UiNotice.Error) 1 else 0
            val msg = when (notice) {
                is UiNotice.Success -> notice.message
                is UiNotice.Error -> notice.message
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        when {
            isAdminUnlocked -> {
                AdminPanelScreen(
                    tournaments = tournaments,
                    allRegistrations = allRegistrations,
                    allTransactions = allTransactions,
                    allUsers = allUsers,
                    paymentNumbers = paymentNumbers,
                    paymentTokens = allPaymentTokens,
                    adminConfig = adminConfig,
                    onCreateTournament = viewModel::createTournament,
                    onUpdateRoomAndStatus = viewModel::updateTournamentRoomAndStatus,
                    onDeleteTournament = viewModel::deleteTournament,
                    onAwardPrize = viewModel::awardPrizeToParticipant,
                    onApproveTransaction = viewModel::approveTransaction,
                    onRejectTransaction = viewModel::rejectTransaction,
                    onSavePaymentNumbers = viewModel::savePaymentNumbers,
                    onAddPaymentToken = viewModel::adminAddPaymentToken,
                    onDeletePaymentToken = viewModel::deletePaymentToken,
                    onAdjustUserWallet = viewModel::adminAdjustUserWallet,
                    onUpdateAdminCredentials = viewModel::updateAdminCredentials,
                    onExitAdmin = viewModel::lockAdmin,
                    onSignOut = {
                        viewModel.lockAdmin()
                        onSignOut()
                    }
                )
            }

            currentUser != null -> {
                val user = currentUser!!
                UserMainShell(
                    user = user,
                    isAdminCandidate = isCurrentUserAdmin,
                    tournaments = tournaments,
                    userRegistrations = userRegistrations,
                    userTransactions = userTransactions,
                    paymentNumbers = paymentNumbers,
                    onJoinTournament = viewModel::joinTournament,
                    onRequestDeposit = viewModel::requestDeposit,
                    onRequestWithdraw = viewModel::requestWithdraw,
                    onUpdateProfile = viewModel::updateProfile,
                    onDownloadRecoveryCard = { viewModel.downloadRecoveryCard(context, user) },
                    onOpenAdminMode = { showProfileAdminUnlockDialog = true },
                    onLogout = onSignOut
                )
            }

            isProfileInitializing || profileError == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = EmberOrange)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Syncing your FLCO player profile...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Could Not Load Profile",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = profileError ?: "Please check your internet connection and retry.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { viewModel.ensurePlayerProfile(firebaseUser) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Retry")
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                border = BorderStroke(1.dp, SlateOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Sign Out", color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        if (showProfileAdminUnlockDialog) {
            ProfileAdminUnlockDialog(
                adminEmail = firebaseUser.email.orEmpty(),
                isBusy = isBusy,
                onDismiss = { showProfileAdminUnlockDialog = false },
                onUnlock = { pass, onError ->
                    viewModel.unlockAdmin(
                        password = pass,
                        onSuccess = { showProfileAdminUnlockDialog = false },
                        onError = onError
                    )
                }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = if (lastNoticeIsError == 1) CrimsonContainer else NeonEmeraldContainer,
                contentColor = if (lastNoticeIsError == 1) TextPrimary else NeonEmerald
            )
        }
    }
}

@Composable
private fun ProfileAdminUnlockDialog(
    adminEmail: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onUnlock: (String, (String) -> Unit) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Unlock Admin Command Center", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Signed in as $adminEmail",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberGold
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it.replace("\r", "").replace("\n", "").take(24)
                        errorText = null
                    },
                    label = { Text("Admin Password") },
                    leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, tint = EmberOrange) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PasteIconButton(onPaste = {
                                password = it.replace("\r", "").replace("\n", "").trim().take(24)
                                errorText = null
                            })
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let { err ->
                    Text(err, style = MaterialTheme.typography.labelMedium, color = CrimsonAlert)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (password.trim().isEmpty()) {
                        errorText = "Enter your admin password."
                    } else {
                        onUnlock(password.trim()) { err -> errorText = err }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = TextPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Unlock")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserMainShell(
    user: UserEntity,
    isAdminCandidate: Boolean,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    userTransactions: List<WalletTransactionEntity>,
    paymentNumbers: PaymentNumbers,
    onJoinTournament: (String, String, String, Int, List<String>) -> Unit,
    onRequestDeposit: (String, String, String, String) -> Unit,
    onRequestWithdraw: (String, String, String) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onDownloadRecoveryCard: () -> Unit,
    onOpenAdminMode: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateSurface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("FLCO TOURNAMENT", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = EmberOrangeContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = user.userId,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SlateSurface,
                windowInsets = WindowInsets.navigationBars
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = EmberOrangeBright,
                    selectedTextColor = EmberOrangeBright,
                    indicatorColor = EmberOrangeContainer,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Arena") },
                    label = { Text("Arena") },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_arena")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.SportsEsports, contentDescription = "Matches") },
                    label = { Text("Matches") },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_matches")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Wallet") },
                    label = { Text("Wallet") },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_wallet")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_profile")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> TournamentsLobbyScreen(
                    user = user,
                    tournaments = tournaments,
                    userRegistrations = userRegistrations,
                    onJoinTournament = onJoinTournament,
                    onNavigateToWallet = { selectedTab = 2 }
                )
                1 -> MyMatchesScreen(
                    tournaments = tournaments,
                    userRegistrations = userRegistrations
                )
                2 -> WalletScreen(
                    user = user,
                    transactions = userTransactions,
                    paymentNumbers = paymentNumbers,
                    onRequestDeposit = onRequestDeposit,
                    onRequestWithdraw = onRequestWithdraw
                )
                else -> ProfileScreen(
                    user = user,
                    isAdminCandidate = isAdminCandidate,
                    onOpenAdminMode = onOpenAdminMode,
                    onUpdateProfile = onUpdateProfile,
                    onDownloadRecoveryCard = onDownloadRecoveryCard,
                    onLogout = onLogout
                )
            }
        }
    }
}
