package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.preferences.PaymentNumbers
import com.example.ui.FlcoViewModel
import com.example.ui.UiNotice
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MandatoryRecoveryDownloadScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TournamentsLobbyScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.FlcoTournamentTheme
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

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
fun FlcoTournamentApp(viewModel: FlcoViewModel = viewModel()) {
    val context = LocalContext.current
    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val nextUserIdPreview by viewModel.nextUserIdPreview.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val pendingRecoveryUser by viewModel.pendingRecoveryUser.collectAsStateWithLifecycle()
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val allRegistrations by viewModel.allRegistrations.collectAsStateWithLifecycle()
    val userRegistrations by viewModel.userRegistrations.collectAsStateWithLifecycle()
    val userTransactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val savedCardPath by viewModel.savedCardPath.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val paymentNumbers by viewModel.paymentNumbers.collectAsStateWithLifecycle()
    val allPaymentTokens by viewModel.allPaymentTokens.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var lastNoticeIsError by remember { mutableIntStateOf(0) }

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
            !session.isInitialized -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmberOrange)
                }
            }

            session.isAdminLoggedIn -> {
                AdminPanelScreen(
                    tournaments = tournaments,
                    allRegistrations = allRegistrations,
                    allTransactions = allTransactions,
                    allUsers = allUsers,
                    paymentNumbers = paymentNumbers,
                    paymentTokens = allPaymentTokens,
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
                    onResetUserPassword = viewModel::adminResetUserPassword,
                    onChangeAdminPassword = { curr, next, onSuccess, onError ->
                        viewModel.changeAdminPassword(curr, next, onSuccess, onError)
                    },
                    onLogout = viewModel::logout
                )
            }

            session.pendingRecoveryUserId != null && pendingRecoveryUser != null -> {
                val user = pendingRecoveryUser!!
                MandatoryRecoveryDownloadScreen(
                    user = user,
                    savedCardPath = savedCardPath,
                    isBusy = isBusy,
                    onDownloadImage = { viewModel.downloadRecoveryCard(context, user) },
                    onContinueToApp = { viewModel.confirmRecoveryDownloadedAndEnter(user.userId, hasCapturedOrSaved = true) },
                    onCancelLogout = viewModel::logout
                )
            }

            session.loggedInUserId != null && currentUser != null -> {
                val user = currentUser!!
                UserMainShell(
                    user = user,
                    tournaments = tournaments,
                    allRegistrations = allRegistrations,
                    userRegistrations = userRegistrations,
                    userTransactions = userTransactions,
                    paymentNumbers = paymentNumbers,
                    onJoinTournament = { tId, ign, uid, teamSize, teammates ->
                        viewModel.joinTournament(user.userId, tId, ign, uid, teamSize, teammates)
                    },
                    onRequestDeposit = { amt, method, sender, trx ->
                        viewModel.requestDeposit(user.userId, amt, method, sender, trx)
                    },
                    onRequestWithdraw = { amt, method, num ->
                        viewModel.requestWithdraw(user.userId, amt, method, num)
                    },
                    onUpdateProfile = { name, uid -> viewModel.updateProfile(user.userId, name, uid) },
                    onDownloadRecoveryCard = {
                        viewModel.downloadRecoveryCard(context, user)
                    },
                    onLogout = viewModel::logout
                )
            }

            else -> {
                AuthScreen(
                    nextUserIdPreview = nextUserIdPreview,
                    isBusy = isBusy,
                    authError = authError,
                    onClearError = viewModel::clearAuthError,
                    onLoginUser = viewModel::loginUser,
                    onRegisterUser = viewModel::registerUser,
                    onLoginAdmin = viewModel::loginAdmin
                )
            }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserMainShell(
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    userRegistrations: List<RegistrationEntity>,
    userTransactions: List<WalletTransactionEntity>,
    paymentNumbers: PaymentNumbers,
    onJoinTournament: (Long, String, String, Int, List<String>) -> Unit,
    onRequestDeposit: (String, String, String, String) -> Unit,
    onRequestWithdraw: (String, String, String) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onDownloadRecoveryCard: () -> Unit,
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
                    allRegistrations = allRegistrations,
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
                    onUpdateProfile = onUpdateProfile,
                    onDownloadRecoveryCard = onDownloadRecoveryCard,
                    onLogout = onLogout
                )
            }
        }
    }
}
