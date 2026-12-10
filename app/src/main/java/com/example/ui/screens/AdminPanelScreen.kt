package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    allTransactions: List<WalletTransactionEntity>,
    allUsers: List<UserEntity>,
    onCreateTournament: (String, String, String, String, String, String, String, String, String) -> Unit,
    onUpdateRoomAndStatus: (Long, String, String, String) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (Long, String, String) -> Unit,
    onApproveTransaction: (Long) -> Unit,
    onRejectTransaction: (Long) -> Unit,
    onAdjustUserWallet: (String, String, Boolean, String) -> Unit,
    onResetUserPassword: (String, String) -> Unit,
    onChangeAdminPassword: (String, String) -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showAdminPasswordDialog by remember { mutableStateOf(false) }

    val pendingCount = remember(allTransactions) {
        allTransactions.count { it.status == TransactionStatus.PENDING }
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateSurface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = EmberOrangeBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("FLCO Admin Panel", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("No-Gmail Command Center", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showAdminPasswordDialog = true }) {
                        Icon(Icons.Default.Password, contentDescription = "Change Admin Password", tint = CyberGold)
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", tint = CrimsonAlert)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = EmberOrange,
                    contentColor = TextPrimary,
                    modifier = Modifier.testTag("admin_create_tournament_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Tournament")
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = SlateSurface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Matches") },
                    label = { Text("Matches") },
                    colors = adminNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (pendingCount > 0) {
                                    Badge(containerColor = CrimsonAlert, contentColor = TextPrimary) {
                                        Text("$pendingCount")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Requests")
                        }
                    },
                    label = { Text("Requests") },
                    colors = adminNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Users") },
                    label = { Text("Users (${allUsers.size})") },
                    colors = adminNavItemColors()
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
                0 -> AdminTournamentsTab(
                    tournaments = tournaments,
                    allRegistrations = allRegistrations,
                    allUsersCount = allUsers.size,
                    pendingRequestsCount = pendingCount,
                    onUpdateRoomAndStatus = onUpdateRoomAndStatus,
                    onDeleteTournament = onDeleteTournament,
                    onAwardPrize = onAwardPrize
                )
                1 -> AdminWalletRequestsTab(
                    transactions = allTransactions,
                    onApprove = onApproveTransaction,
                    onReject = onRejectTransaction
                )
                else -> AdminUsersTab(
                    users = allUsers,
                    onAdjustWallet = onAdjustUserWallet,
                    onResetPassword = onResetUserPassword
                )
            }
        }
    }

    if (showCreateDialog) {
        CreateTournamentDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, mode, map, fee, prize, kill, slots, time, rules ->
                onCreateTournament(title, mode, map, fee, prize, kill, slots, time, rules)
                showCreateDialog = false
            }
        )
    }

    if (showAdminPasswordDialog) {
        ChangeAdminPasswordDialog(
            onDismiss = { showAdminPasswordDialog = false },
            onConfirm = { curr, next ->
                onChangeAdminPassword(curr, next)
                showAdminPasswordDialog = false
            }
        )
    }
}

@Composable
private fun adminNavItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = EmberOrangeBright,
    selectedTextColor = EmberOrangeBright,
    indicatorColor = EmberOrangeContainer,
    unselectedIconColor = TextSecondary,
    unselectedTextColor = TextSecondary
)

@Composable
private fun AdminTournamentsTab(
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    allUsersCount: Int,
    pendingRequestsCount: Int,
    onUpdateRoomAndStatus: (Long, String, String, String) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (Long, String, String) -> Unit
) {
    var roomTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var playersTarget by remember { mutableStateOf<TournamentEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricBox("USERS", "$allUsersCount", CyanTactical, Modifier.weight(1f))
                MetricBox("MATCHES", "${tournaments.size}", CyberGold, Modifier.weight(1f))
                MetricBox("PENDING", "$pendingRequestsCount", CrimsonAlert, Modifier.weight(1f))
            }
        }

        items(tournaments, key = { it.id }) { tournament ->
            val joined = allRegistrations.filter { it.tournamentId == tournament.id }
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tournament.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                "${tournament.mode} • ${tournament.mapName} • ${tournament.matchTimeText}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        StatusBadge(status = tournament.status)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricBox("FEE", "৳${tournament.entryFee.toInt()}", EmberOrangeBright, Modifier.weight(1f))
                        MetricBox("PRIZE", "৳${tournament.prizePool.toInt()}", CyberGold, Modifier.weight(1f))
                        MetricBox("SLOTS", "${joined.size}/${tournament.maxSlots}", NeonEmerald, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (tournament.roomId.isBlank()) "Room: Not set yet"
                        else "Room ID: ${tournament.roomId}  |  Pass: ${tournament.roomPassword}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tournament.roomId.isBlank()) TextMuted else CyberGold
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { roomTarget = tournament },
                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Room / Status")
                        }
                        OutlinedButton(
                            onClick = { playersTarget = tournament },
                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Players (${joined.size})", color = CyberGold)
                        }
                        IconButton(onClick = { onDeleteTournament(tournament) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    roomTarget?.let { tournament ->
        EditRoomStatusDialog(
            tournament = tournament,
            onDismiss = { roomTarget = null },
            onSave = { roomId, roomPass, status ->
                onUpdateRoomAndStatus(tournament.id, roomId, roomPass, status)
                roomTarget = null
            }
        )
    }

    playersTarget?.let { tournament ->
        val regs = allRegistrations.filter { it.tournamentId == tournament.id }
        TournamentPlayersDialog(
            tournament = tournament,
            registrations = regs,
            onDismiss = { playersTarget = null },
            onAwardPrize = onAwardPrize
        )
    }
}

@Composable
private fun AdminWalletRequestsTab(
    transactions: List<WalletTransactionEntity>,
    onApprove: (Long) -> Unit,
    onReject: (Long) -> Unit
) {
    val requests = remember(transactions) {
        transactions.filter { it.type == TransactionType.DEPOSIT || it.type == TransactionType.WITHDRAW }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Deposit & Withdraw Queue", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(
                "Approve deposits to credit user wallets, or approve/reject withdrawals.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        if (requests.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = "No Wallet Requests",
                    subtitle = "User deposit and withdrawal submissions will appear here."
                )
            }
        } else {
            items(requests, key = { it.id }) { tx ->
                val isPending = tx.status == TransactionStatus.PENDING
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (isPending) CyberGold.copy(alpha = 0.6f) else SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${tx.type} • ৳${tx.amount.toInt()}",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (tx.type == TransactionType.DEPOSIT) NeonEmerald else CyberGold
                            )
                            Surface(
                                color = when (tx.status) {
                                    TransactionStatus.PENDING -> CyberGoldContainer
                                    TransactionStatus.REJECTED -> CrimsonContainer
                                    else -> NeonEmeraldContainer
                                },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = tx.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (tx.status) {
                                        TransactionStatus.PENDING -> CyberGold
                                        TransactionStatus.REJECTED -> CrimsonAlert
                                        else -> NeonEmerald
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "User ID: ${tx.userId}  |  Method: ${tx.method}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Number: ${tx.accountOrSender}  |  Ref/TrxID: ${tx.referenceCode}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (isPending) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onApprove(tx.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonEmerald,
                                        contentColor = ObsidianBg
                                    ),
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Approve")
                                }
                                OutlinedButton(
                                    onClick = { onReject(tx.id) },
                                    border = BorderStroke(1.dp, CrimsonAlert),
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = CrimsonAlert)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reject", color = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserEntity>,
    onAdjustWallet: (String, String, Boolean, String) -> Unit,
    onResetPassword: (String, String) -> Unit
) {
    var walletTarget by remember { mutableStateOf<UserEntity?>(null) }
    var resetTarget by remember { mutableStateOf<UserEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Registered Player Accounts", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(
                "Sequential fixed User IDs: 0000000001, 0000000002 ... 0000001001+",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        if (users.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = "No Players Registered Yet",
                    subtitle = "Account #1 will automatically receive fixed User ID 0000000001."
                )
            }
        } else {
            items(users, key = { it.userId }) { user ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "#${user.sequenceNumber} • ${user.userId}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberGold
                                )
                                Text(
                                    text = "${user.playerName} (FF UID: ${user.ffUid})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "৳${user.walletBalance.toInt()}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { walletTarget = user },
                                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Adjust Wallet")
                            }
                            OutlinedButton(
                                onClick = { resetTarget = user },
                                border = BorderStroke(1.dp, SlateOutline),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(Icons.Default.LockReset, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reset Pass", color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    walletTarget?.let { user ->
        var amount by remember { mutableStateOf("") }
        var isCredit by remember { mutableStateOf(true) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { walletTarget = null },
            containerColor = SlateSurface,
            title = { Text("Wallet: ${user.userId}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Player: ${user.playerName} • Current: ৳${user.walletBalance.toInt()}", color = CyberGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isCredit,
                            onClick = { isCredit = true },
                            label = { Text("+ Credit") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonEmerald,
                                selectedLabelColor = ObsidianBg
                            )
                        )
                        FilterChip(
                            selected = !isCredit,
                            onClick = { isCredit = false },
                            label = { Text("- Deduct") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonAlert,
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Reason / Note") },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAdjustWallet(user.userId, amount, isCredit, note)
                        walletTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { walletTarget = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    resetTarget?.let { user ->
        var newPass by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { resetTarget = null },
            containerColor = SlateSurface,
            title = { Text("Reset Password: ${user.userId}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Set a new 10-character/digit password for ${user.playerName}.", color = TextSecondary)
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { if (it.length <= 10) newPass = it },
                        label = { Text("New Password (${newPass.length}/10)") },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetPassword(user.userId, newPass)
                        resetTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) {
                    Text("Update")
                }
            },
            dismissButton = {
                TextButton(onClick = { resetTarget = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun CreateTournamentDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("BR Solo") }
    var mapName by remember { mutableStateOf("Bermuda") }
    var entryFee by remember { mutableStateOf("30") }
    var prizePool by remember { mutableStateOf("1000") }
    var perKill by remember { mutableStateOf("15") }
    var maxSlots by remember { mutableStateOf("48") }
    var matchTime by remember { mutableStateOf("Today • 9:30 PM") }
    var rules by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Create Tournament", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tournament Title") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("BR Solo", "BR Duo", "BR Squad", "CS 4v4").forEach { item ->
                        FilterChip(
                            selected = mode == item,
                            onClick = { mode = item },
                            label = { Text(item) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmberOrange, selectedLabelColor = TextPrimary)
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Bermuda", "Purgatory", "Kalahari", "Nexterra").forEach { item ->
                        FilterChip(
                            selected = mapName == item,
                            onClick = { mapName = item },
                            label = { Text(item) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberGold, selectedLabelColor = ObsidianBg)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = entryFee,
                        onValueChange = { entryFee = it },
                        label = { Text("Entry ৳") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prizePool,
                        onValueChange = { prizePool = it },
                        label = { Text("Prize ৳") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = perKill,
                        onValueChange = { perKill = it },
                        label = { Text("Per Kill ৳") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxSlots,
                        onValueChange = { maxSlots = it },
                        label = { Text("Max Slots") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = matchTime,
                    onValueChange = { matchTime = it },
                    label = { Text("Schedule (e.g. Today • 9:30 PM)") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rules,
                    onValueChange = { rules = it },
                    label = { Text("Rules (Optional)") },
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, mode, mapName, entryFee, prizePool, perKill, maxSlots, matchTime, rules) },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun EditRoomStatusDialog(
    tournament: TournamentEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var roomId by remember { mutableStateOf(tournament.roomId) }
    var roomPass by remember { mutableStateOf(tournament.roomPassword) }
    var status by remember { mutableStateOf(tournament.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Update Room & Status", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it },
                    label = { Text("Room ID") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roomPass,
                    onValueChange = { roomPass = it },
                    label = { Text("Room Password") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        TournamentStatus.UPCOMING,
                        TournamentStatus.LIVE,
                        TournamentStatus.COMPLETED
                    ).forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmberOrange, selectedLabelColor = TextPrimary)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(roomId, roomPass, status) },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun TournamentPlayersDialog(
    tournament: TournamentEntity,
    registrations: List<RegistrationEntity>,
    onDismiss: () -> Unit,
    onAwardPrize: (Long, String, String) -> Unit
) {
    var awardTarget by remember { mutableStateOf<RegistrationEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Players (${registrations.size})", color = TextPrimary) },
        text = {
            if (registrations.isEmpty()) {
                Text("No players have joined ${tournament.title} yet.", color = TextSecondary)
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    registrations.forEach { reg ->
                        Surface(
                            color = SlateSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SlateOutline)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Slot #${reg.slotNumber} • ${reg.inGameName}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "ID: ${reg.userId} | FF: ${reg.ffUid}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberGold
                                    )
                                    Text(
                                        text = "Kills: ${reg.killsAwarded} • Won: ৳${reg.prizeWon.toInt()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonEmerald
                                    )
                                }
                                Button(
                                    onClick = { awardTarget = reg },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Award")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)) {
                Text("Done")
            }
        }
    )

    awardTarget?.let { reg ->
        var kills by remember { mutableStateOf("0") }
        var prize by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { awardTarget = null },
            containerColor = SlateSurface,
            title = { Text("Award ${reg.inGameName}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("User ID: ${reg.userId} (Slot #${reg.slotNumber})", color = CyberGold)
                    OutlinedTextField(
                        value = kills,
                        onValueChange = { kills = it },
                        label = { Text("Kills") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = prize,
                        onValueChange = { prize = it },
                        label = { Text("Total Prize Amount (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAwardPrize(reg.id, kills, prize)
                        awardTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = ObsidianBg)
                ) {
                    Text("Credit Wallet")
                }
            },
            dismissButton = {
                TextButton(onClick = { awardTarget = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun ChangeAdminPasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Change Admin Password", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = currentPass,
                    onValueChange = { currentPass = it },
                    label = { Text("Current Password") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("New Admin Password") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(currentPass, newPass) },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
