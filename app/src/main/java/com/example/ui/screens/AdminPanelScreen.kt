package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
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
import com.example.data.repository.FlcoRepository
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
    paymentNumbers: PaymentNumbers,
    paymentTokens: List<VerifiedPaymentTokenEntity>,
    adminConfig: AdminConfig,
    onCreateTournament: (String, String, String, String, String, String, String, String, String) -> Unit,
    onUpdateRoomAndStatus: (String, String, String, String) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (String, String, String) -> Unit,
    onApproveTransaction: (String) -> Unit,
    onRejectTransaction: (String) -> Unit,
    onSavePaymentNumbers: (String, String, String, String) -> Unit,
    onAddPaymentToken: (String, String, String, String) -> Unit,
    onDeletePaymentToken: (VerifiedPaymentTokenEntity) -> Unit,
    onAdjustUserWallet: (String, String, String, Boolean, String) -> Unit,
    onUpdateAdminCredentials: (String, String, String, () -> Unit, (String) -> Unit) -> Unit,
    onExitAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showAdminCredentialsDialog by remember { mutableStateOf(false) }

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
                            Text("Cloud Command Center • Live Sync", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showAdminCredentialsDialog = true }) {
                        Icon(Icons.Default.Password, contentDescription = "Admin Email & Password", tint = CyberGold)
                    }
                    IconButton(
                        onClick = onExitAdmin,
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Exit Admin Panel", tint = CrimsonAlert)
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
                    paymentNumbers = paymentNumbers,
                    paymentTokens = paymentTokens,
                    onApprove = onApproveTransaction,
                    onReject = onRejectTransaction,
                    onSavePaymentNumbers = onSavePaymentNumbers,
                    onAddPaymentToken = onAddPaymentToken,
                    onDeletePaymentToken = onDeletePaymentToken
                )
                else -> AdminUsersTab(
                    users = allUsers,
                    adminConfig = adminConfig,
                    onAdjustWallet = onAdjustUserWallet,
                    onOpenChangeAdminCredentials = { showAdminCredentialsDialog = true },
                    onSignOut = onSignOut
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

    if (showAdminCredentialsDialog) {
        ChangeAdminCredentialsDialog(
            currentAdminEmail = adminConfig.adminEmail,
            onDismiss = { showAdminCredentialsDialog = false },
            onConfirm = { currPass, newEmail, newPass, onSuccess, onError ->
                onUpdateAdminCredentials(currPass, newEmail, newPass, onSuccess, onError)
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
    onUpdateRoomAndStatus: (String, String, String, String) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (String, String, String) -> Unit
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
    paymentNumbers: PaymentNumbers,
    paymentTokens: List<VerifiedPaymentTokenEntity>,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit,
    onSavePaymentNumbers: (String, String, String, String) -> Unit,
    onAddPaymentToken: (String, String, String, String) -> Unit,
    onDeletePaymentToken: (VerifiedPaymentTokenEntity) -> Unit
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Queue, 1 = Auto-TrxID Setup
    val requests = remember(transactions) {
        transactions.filter { it.type == TransactionType.DEPOSIT || it.type == TransactionType.WITHDRAW }
    }
    val pendingQueueCount = remember(requests) {
        requests.count { it.status == TransactionStatus.PENDING }
    }
    val readyTokensCount = remember(paymentTokens) {
        paymentTokens.count { !it.isClaimed }
    }

    var bkashNum by remember(paymentNumbers.bkash) { mutableStateOf(paymentNumbers.bkash) }
    var nagadNum by remember(paymentNumbers.nagad) { mutableStateOf(paymentNumbers.nagad) }
    var rocketNum by remember(paymentNumbers.rocket) { mutableStateOf(paymentNumbers.rocket) }
    var binanceId by remember(paymentNumbers.binancePay) { mutableStateOf(paymentNumbers.binancePay) }

    val context = LocalContext.current
    val methods = listOf("bKash", "Nagad", "Rocket", "Binance Pay")
    var smsText by remember { mutableStateOf("") }
    var tokenMethod by remember { mutableStateOf("bKash") }
    var tokenAmount by remember { mutableStateOf("") }
    var tokenTrxId by remember { mutableStateOf("") }
    var tokenSender by remember { mutableStateOf("") }
    var parseNotice by remember { mutableStateOf<String?>(null) }

    fun applyParsedSms(raw: String) {
        smsText = raw
        val parsed = FlcoRepository.parsePaymentSms(raw, tokenMethod)
        tokenMethod = parsed.method
        if (parsed.amountText.isNotEmpty()) tokenAmount = parsed.amountText
        if (parsed.trxId.isNotEmpty()) tokenTrxId = parsed.trxId
        if (parsed.senderHint.isNotEmpty()) tokenSender = parsed.senderHint
        parseNotice = if (parsed.trxId.isNotEmpty() || parsed.amountText.isNotEmpty()) {
            "Extracted ${parsed.method}: ৳${parsed.amountText.ifEmpty { "?" }} | TrxID: ${parsed.trxId.ifEmpty { "?" }}"
        } else {
            "Could not auto-detect TrxID or amount from text. Please fill fields below."
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("Queue ($pendingQueueCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmberOrange,
                        selectedLabelColor = TextPrimary,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    )
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("Auto-TrxID Setup ($readyTokensCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGold,
                        selectedLabelColor = ObsidianBg,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        if (subTab == 1) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Receive Payment Numbers", style = MaterialTheme.typography.titleLarge, color = CyberGold)
                        Text(
                            "Players see these numbers in Add Money so they know where to send money.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = bkashNum,
                            onValueChange = { bkashNum = it.replace("\r", "").replace("\n", "") },
                            label = { Text("bKash Personal / Agent Number") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { bkashNum = sanitizePhonePaste(it) })
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = nagadNum,
                            onValueChange = { nagadNum = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Nagad Number (Optional)") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { nagadNum = sanitizePhonePaste(it) })
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = rocketNum,
                            onValueChange = { rocketNum = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Rocket Number (Optional)") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { rocketNum = sanitizePhonePaste(it) })
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = binanceId,
                            onValueChange = { binanceId = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Binance Pay ID (Optional)") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { binanceId = it.replace("\r", "").replace("\n", "").trim() })
                            },
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSavePaymentNumbers(bkashNum, nagadNum, rocketNum, binanceId) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = ObsidianBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Save Payment Numbers")
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Add Received TrxID (Auto-Credit)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            "Paste your bKash/Nagad SMS or enter the TrxID & amount manually. When a player submits this TrxID, their wallet credits automatically!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = smsText,
                            onValueChange = {
                                smsText = it
                                parseNotice = null
                            },
                            label = { Text("Paste Received Payment SMS (Optional)") },
                            trailingIcon = {
                                PasteIconButton(
                                    onPaste = { pasted -> applyParsedSms(pasted) },
                                    contentDescription = "Paste Payment SMS"
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val clip = readClipboardText(context)
                                    if (clip != null) {
                                        applyParsedSms(clip)
                                    } else {
                                        Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.8f)),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Paste SMS", color = CyberGold)
                            }
                            OutlinedButton(
                                onClick = { applyParsedSms(smsText) },
                                border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text("Extract TrxID", color = CyanTactical)
                            }
                        }

                        parseNotice?.let { msg ->
                            Text(msg, style = MaterialTheme.typography.labelMedium, color = CyberGold)
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            methods.forEach { method ->
                                FilterChip(
                                    selected = tokenMethod == method,
                                    onClick = { tokenMethod = method },
                                    label = { Text(method) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmberOrange,
                                        selectedLabelColor = TextPrimary
                                    )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tokenAmount,
                                onValueChange = { tokenAmount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Amount (৳)") },
                                trailingIcon = {
                                    PasteIconButton(onPaste = { tokenAmount = it.filter { ch -> ch.isDigit() || ch == '.' } })
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = flcoFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tokenTrxId,
                                onValueChange = { tokenTrxId = it.replace("\r", "").replace("\n", "") },
                                label = { Text("TrxID") },
                                trailingIcon = {
                                    PasteIconButton(onPaste = { tokenTrxId = it.replace("\r", "").replace("\n", "").trim().uppercase() })
                                },
                                singleLine = true,
                                colors = flcoFieldColors(),
                                modifier = Modifier.weight(1.4f)
                            )
                        }

                        OutlinedTextField(
                            value = tokenSender,
                            onValueChange = { tokenSender = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Sender Number (Optional)") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { tokenSender = sanitizePhonePaste(it) })
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                onAddPaymentToken(tokenMethod, tokenTrxId, tokenAmount, tokenSender)
                                smsText = ""
                                tokenAmount = ""
                                tokenTrxId = ""
                                tokenSender = ""
                                parseNotice = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save TrxID for Auto-Credit")
                        }
                    }
                }
            }

            item {
                Text(
                    "Recorded TrxID Tokens (${paymentTokens.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            if (paymentTokens.isEmpty()) {
                item {
                    EmptyArenaCard(
                        title = "No TrxID Tokens Saved",
                        subtitle = "Add a received bKash/Nagad TrxID above for automatic wallet verification."
                    )
                }
            } else {
                items(paymentTokens, key = { it.id }) { token ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (token.isClaimed) NeonEmerald.copy(alpha = 0.5f) else CyberGold.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${token.method} • ৳${token.amount.toInt()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (token.isClaimed) NeonEmerald else CyberGold
                                )
                                Text(
                                    text = "TrxID: ${token.trxId}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (token.isClaimed) {
                                        "CLAIMED by User ${token.claimedByUserId ?: "-"}"
                                    } else {
                                        "READY • Waiting for player to submit"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (token.isClaimed) NeonEmerald else TextSecondary
                                )
                            }
                            if (!token.isClaimed) {
                                IconButton(onClick = { onDeletePaymentToken(token) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete token", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Text("Deposit & Withdraw Queue", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    "Matched TrxIDs auto-approve instantly. Unmatched requests appear here for manual review.",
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
}

@Composable
private fun AdminUsersTab(
    users: List<UserEntity>,
    adminConfig: AdminConfig,
    onAdjustWallet: (String, String, String, Boolean, String) -> Unit,
    onOpenChangeAdminCredentials: () -> Unit,
    onSignOut: () -> Unit
) {
    var walletTarget by remember { mutableStateOf<UserEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Security", style = MaterialTheme.typography.titleMedium, color = CyberGold)
                            Text(
                                text = "Email: ${adminConfig.adminEmail}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Change your admin Google email or password anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenChangeAdminCredentials,
                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("open_change_admin_pass_button")
                        ) {
                            Icon(Icons.Default.Password, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Change Email / Pass")
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out", color = CrimsonAlert)
                        }
                    }
                }
            }
        }

        item {
            Text("Registered Player Accounts", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            Text(
                "Global sequential User IDs: 0000000001, 0000000002 ... 0000000100+",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        if (users.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = "No Players Registered Yet",
                    subtitle = "Player #1 via Google Sign-In receives global User ID 0000000001."
                )
            }
        } else {
            items(users, key = { it.authUid.ifBlank { it.userId } }) { user ->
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
                                if (user.email.isNotBlank()) {
                                    Text(
                                        text = user.email,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Text(
                                text = "৳${user.walletBalance.toInt()}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { walletTarget = user },
                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Adjust Player Wallet")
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
                        onAdjustWallet(user.authUid, user.userId, amount, isCredit, note)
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
                    onValueChange = { roomId = it.replace("\r", "").replace("\n", "") },
                    label = { Text("Room ID") },
                    trailingIcon = {
                        PasteIconButton(onPaste = { roomId = it.replace("\r", "").replace("\n", "").trim() })
                    },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roomPass,
                    onValueChange = { roomPass = it.replace("\r", "").replace("\n", "") },
                    label = { Text("Room Password") },
                    trailingIcon = {
                        PasteIconButton(onPaste = { roomPass = it.replace("\r", "").replace("\n", "").trim() })
                    },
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
    onAwardPrize: (String, String, String) -> Unit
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
                                        text = "Slot #${reg.slotNumber} • ${reg.inGameName}" +
                                            if (reg.teamSize > 1) " (${reg.teamSize}P)" else "",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "ID: ${reg.userId} | Leader FF: ${reg.ffUid}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberGold
                                    )
                                    if (reg.teammateUids.isNotBlank()) {
                                        Text(
                                            text = "Teammates: ${reg.teammateUids}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanTactical
                                        )
                                    }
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
private fun ChangeAdminCredentialsDialog(
    currentAdminEmail: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, () -> Unit, (String) -> Unit) -> Unit
) {
    var adminEmail by remember(currentAdminEmail) { mutableStateOf(currentAdminEmail) }
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Update Admin Email & Password", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Change the authorized Admin Gmail and/or Admin Password. Leave New Password blank to keep your existing password.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = adminEmail,
                    onValueChange = {
                        adminEmail = it.replace("\r", "").replace("\n", "").trim().take(120)
                        dialogError = null
                    },
                    label = { Text("Admin Google Email", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = CyberGold) },
                    trailingIcon = {
                        PasteIconButton(onPaste = {
                            adminEmail = it.replace("\r", "").replace("\n", "").trim().take(120)
                            dialogError = null
                        })
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_email_input")
                )
                OutlinedTextField(
                    value = currentPass,
                    onValueChange = {
                        currentPass = it.replace("\r", "").replace("\n", "").take(24)
                        dialogError = null
                    },
                    label = { Text("Current Admin Password", maxLines = 1) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PasteIconButton(onPaste = {
                                currentPass = it.replace("\r", "").replace("\n", "").trim().take(24)
                                dialogError = null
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
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_current_pass_input")
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = {
                        newPass = it.replace("\r", "").replace("\n", "").take(24)
                        dialogError = null
                    },
                    label = { Text("New Password (Optional, 6–24)", maxLines = 1) },
                    trailingIcon = {
                        PasteIconButton(onPaste = {
                            newPass = it.replace("\r", "").replace("\n", "").trim().take(24)
                            dialogError = null
                        })
                    },
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_new_pass_input")
                )
                if (newPass.isNotEmpty()) {
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = {
                            confirmPass = it.replace("\r", "").replace("\n", "").take(24)
                            dialogError = null
                        },
                        label = { Text("Confirm New Password", maxLines = 1) },
                        trailingIcon = {
                            PasteIconButton(onPaste = {
                                confirmPass = it.replace("\r", "").replace("\n", "").trim().take(24)
                                dialogError = null
                            })
                        },
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_confirm_new_pass_input")
                    )
                }

                dialogError?.let { err ->
                    Text(err, style = MaterialTheme.typography.labelMedium, color = CrimsonAlert)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanCurr = currentPass.trim()
                    val cleanEmail = adminEmail.trim().lowercase()
                    val cleanNew = newPass.trim()
                    val cleanConfirm = confirmPass.trim()
                    when {
                        cleanEmail.length !in 5..120 || !Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""").matches(cleanEmail) ->
                            dialogError = "Enter a valid Admin Google Email."
                        cleanCurr.isEmpty() -> dialogError = "Enter your current admin password."
                        cleanNew.isNotEmpty() && cleanNew.length !in 6..24 ->
                            dialogError = "New password must be 6–24 characters."
                        cleanNew.isNotEmpty() && cleanNew != cleanConfirm ->
                            dialogError = "New passwords do not match."
                        else -> onConfirm(
                            cleanCurr,
                            cleanEmail,
                            cleanNew,
                            { onDismiss() },
                            { errMsg -> dialogError = errMsg }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.testTag("admin_change_pass_save_button")
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
