package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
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
import com.example.ui.theme.SlateSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    user: UserEntity,
    transactions: List<WalletTransactionEntity>,
    onRequestDeposit: (String, String, String, String) -> Unit,
    onRequestWithdraw: (String, String, String) -> Unit
) {
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var filterStatus by remember { mutableStateOf("All") }

    val filteredTx = remember(transactions, filterStatus) {
        when (filterStatus) {
            "Pending" -> transactions.filter { it.status == TransactionStatus.PENDING }
            "Approved" -> transactions.filter {
                it.status == TransactionStatus.APPROVED || it.status == TransactionStatus.COMPLETED
            }
            "Rejected" -> transactions.filter { it.status == TransactionStatus.REJECTED }
            else -> transactions
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Balance Hero Card
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.55f)),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(EmberOrangeContainer, SlateSurface, SlateSurfaceElevated)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ARENA WALLET BALANCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGold
                            )
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = CyberGold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "৳${String.format(Locale.US, "%.2f", user.walletBalance)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricBox(
                                label = "TOTAL WON",
                                value = "৳${user.totalWon.toInt()}",
                                accent = NeonEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "MATCHES",
                                value = "${user.matchesPlayed}",
                                accent = CyberGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { showDepositDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_add_money_button")
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Money")
                            }
                            OutlinedButton(
                                onClick = { showWithdrawDialog = true },
                                border = BorderStroke(1.dp, CyberGold),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_withdraw_button")
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = CyberGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Withdraw", color = CyberGold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Transaction History", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Pending", "Approved", "Rejected").forEach { label ->
                    FilterChip(
                        selected = filterStatus == label,
                        onClick = { filterStatus = label },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmberOrange,
                            selectedLabelColor = TextPrimary,
                            containerColor = SlateSurface,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        if (filteredTx.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No transactions yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "Deposits, withdrawals, match fees, and prizes appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredTx, key = { it.id }) { tx ->
                TransactionRowCard(tx)
            }
        }
    }

    if (showDepositDialog) {
        DepositDialog(
            onDismiss = { showDepositDialog = false },
            onSubmit = { amount, method, sender, trxId ->
                onRequestDeposit(amount, method, sender, trxId)
                showDepositDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        WithdrawDialog(
            availableBalance = user.walletBalance,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { amount, method, receiver ->
                onRequestWithdraw(amount, method, receiver)
                showWithdrawDialog = false
            }
        )
    }
}

@Composable
private fun TransactionRowCard(tx: WalletTransactionEntity) {
    val isCredit = tx.type in listOf(
        TransactionType.DEPOSIT,
        TransactionType.PRIZE,
        TransactionType.REFUND,
        TransactionType.ADMIN_CREDIT
    )
    val amountColor = if (isCredit) NeonEmerald else EmberOrangeBright
    val prefix = if (isCredit) "+" else "-"
    val dateStr = remember(tx.createdAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tx.createdAt))
    }
    val (statusBg, statusFg) = when (tx.status) {
        TransactionStatus.PENDING -> CyberGoldContainer to CyberGold
        TransactionStatus.REJECTED -> CrimsonContainer to CrimsonAlert
        else -> NeonEmeraldContainer to NeonEmerald
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isCredit) NeonEmeraldContainer else EmberOrangeContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCredit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                    contentDescription = null,
                    tint = amountColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${tx.type.replace("_", " ")} • ${tx.method}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = tx.note.ifEmpty { "${tx.accountOrSender} (${tx.referenceCode})" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${prefix}৳${tx.amount.toInt()}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(color = statusBg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = tx.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DepositDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    val methods = listOf("bKash", "Nagad", "Rocket", "Binance Pay")
    var selectedMethod by remember { mutableStateOf(methods.first()) }
    var amount by remember { mutableStateOf("") }
    var senderNumber by remember { mutableStateOf("") }
    var trxId by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Add Money to Wallet", style = MaterialTheme.typography.headlineMedium, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select payment method and submit your TrxID. Admin approves deposits into your wallet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    methods.forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            label = { Text(method) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmberOrange,
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                )
                OutlinedTextField(
                    value = senderNumber,
                    onValueChange = { senderNumber = it },
                    label = { Text("Sender Number / Wallet ID") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_sender_input")
                )
                OutlinedTextField(
                    value = trxId,
                    onValueChange = { trxId = it },
                    label = { Text("Transaction ID (TrxID)") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_trx_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount, selectedMethod, senderNumber, trxId) },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.testTag("deposit_submit_button")
            ) {
                Text("Submit Deposit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun WithdrawDialog(
    availableBalance: Double,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    val methods = listOf("bKash", "Nagad", "Rocket")
    var selectedMethod by remember { mutableStateOf(methods.first()) }
    var amount by remember { mutableStateOf("") }
    var receiverNumber by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Withdraw Winnings", style = MaterialTheme.typography.headlineMedium, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Available: ৳${availableBalance.toInt()} • Minimum ৳20",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    methods.forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            label = { Text(method) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberGold,
                                selectedLabelColor = ObsidianBg
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Withdraw Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                )
                OutlinedTextField(
                    value = receiverNumber,
                    onValueChange = { receiverNumber = it },
                    label = { Text("Receiver Account Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_number_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount, selectedMethod, receiverNumber) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = ObsidianBg),
                modifier = Modifier.testTag("withdraw_submit_button")
            ) {
                Text("Request Withdraw")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun ProfileScreen(
    user: UserEntity,
    onUpdateProfile: (String, String) -> Unit,
    onDownloadRecoveryCard: () -> Unit,
    onLogout: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_player_avatar_1796888545969),
                        contentDescription = "Player Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .border(2.dp, EmberOrange, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = user.playerName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(text = "FF UID: ${user.ffUid}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Fixed Uneditable User ID Box (No tap response, number only)
                    Surface(
                        color = CyberGoldContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "USER ID",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = user.userId,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                letterSpacing = 2.sp,
                                color = TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricBox("WALLET", "৳${user.walletBalance.toInt()}", NeonEmerald, Modifier.weight(1f))
                        MetricBox("WON", "৳${user.totalWon.toInt()}", CyberGold, Modifier.weight(1f))
                        MetricBox("MATCHES", "${user.matchesPlayed}", EmberOrangeBright, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Account Actions", style = MaterialTheme.typography.titleLarge, color = TextPrimary)

                    Button(
                        onClick = onDownloadRecoveryCard,
                        colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("profile_download_card_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Download Credentials Card Image")
                    }

                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        border = BorderStroke(1.dp, SlateOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit IGN & Free Fire UID", color = TextPrimary)
                    }

                    OutlinedButton(
                        onClick = onLogout,
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAlert)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out", color = CrimsonAlert)
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var newName by remember { mutableStateOf(user.playerName) }
        var newUid by remember { mutableStateOf(user.ffUid) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = SlateSurface,
            title = { Text("Edit Player Details", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Fixed User ID (${user.userId}) is permanent and cannot be modified.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberGold
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("In-Game Name") },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newUid,
                        onValueChange = { newUid = it },
                        label = { Text("Free Fire UID") },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(newName, newUid)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}
