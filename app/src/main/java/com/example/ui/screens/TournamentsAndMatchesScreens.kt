package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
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
import com.example.ui.theme.SlateSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TournamentsLobbyScreen(
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    userRegistrations: List<RegistrationEntity>,
    onJoinTournament: (Long, String, String, Int, List<String>) -> Unit,
    onNavigateToWallet: () -> Unit
) {
    var selectedMode by remember { mutableStateOf("All") }
    var joinTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var roomTarget by remember { mutableStateOf<Pair<TournamentEntity, RegistrationEntity>?>(null) }

    val modes = listOf("All", "BR Solo", "BR Duo", "BR Squad", "CS 4v4")
    val filteredTournaments = remember(tournaments, selectedMode) {
        if (selectedMode == "All") tournaments
        else tournaments.filter { it.mode.equals(selectedMode, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Featured Arena Banner Card
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.45f)),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.height(168.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_arena_1796888545911),
                        contentDescription = "FLCO Battle Royale Arena",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianBg.copy(alpha = 0.92f),
                                        ObsidianBg.copy(alpha = 0.65f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = EmberOrangeContainer,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, EmberOrange)
                            ) {
                                Text(
                                    text = "ID: ${user.userId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = SlateSurfaceElevated.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onNavigateToWallet)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.AccountBalanceWallet,
                                        contentDescription = "Wallet",
                                        tint = NeonEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "৳${user.walletBalance.toInt()}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonEmerald
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "WELCOME, ${user.playerName.uppercase()}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Compete in daily Free Fire rooms & win instant wallet prizes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                modes.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        label = { Text(mode) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmberOrange,
                            selectedLabelColor = TextPrimary,
                            containerColor = SlateSurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedMode == mode,
                            borderColor = SlateOutline,
                            selectedBorderColor = EmberOrange
                        )
                    )
                }
            }
        }

        if (filteredTournaments.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = "No Matches in $selectedMode",
                    subtitle = "Check other modes or wait for Admin to publish a new tournament."
                )
            }
        } else {
            items(filteredTournaments, key = { it.id }) { tournament ->
                val joinedCount = allRegistrations.count { it.tournamentId == tournament.id }
                val userReg = userRegistrations.firstOrNull { it.tournamentId == tournament.id }
                TournamentCard(
                    tournament = tournament,
                    joinedCount = joinedCount,
                    userRegistration = userReg,
                    onJoinClick = { joinTarget = tournament },
                    onViewRoomClick = {
                        if (userReg != null) roomTarget = tournament to userReg
                    }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    joinTarget?.let { tournament ->
        JoinTournamentDialog(
            tournament = tournament,
            user = user,
            onDismiss = { joinTarget = null },
            onConfirmJoin = { ign, ffUid, teamSize, teammateUids ->
                onJoinTournament(tournament.id, ign, ffUid, teamSize, teammateUids)
                joinTarget = null
            },
            onGoToWallet = {
                joinTarget = null
                onNavigateToWallet()
            }
        )
    }

    roomTarget?.let { (tournament, registration) ->
        RoomCredentialsDialog(
            tournament = tournament,
            registration = registration,
            onDismiss = { roomTarget = null }
        )
    }
}

@Composable
private fun TournamentCard(
    tournament: TournamentEntity,
    joinedCount: Int,
    userRegistration: RegistrationEntity?,
    onJoinClick: () -> Unit,
    onViewRoomClick: () -> Unit
) {
    val progress = (joinedCount.toFloat() / tournament.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)
    val isFull = joinedCount >= tournament.maxSlots

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            when {
                userRegistration != null -> NeonEmerald.copy(alpha = 0.6f)
                tournament.status == TournamentStatus.LIVE -> EmberOrange.copy(alpha = 0.7f)
                else -> SlateOutline
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Map Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tactical_map_1796888545729),
                    contentDescription = tournament.mapName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBg.copy(alpha = 0.3f), SlateSurface)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(status = tournament.status)
                        Surface(
                            color = SlateSurface.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${tournament.mode} • ${tournament.mapName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (userRegistration != null) {
                        Surface(
                            color = NeonEmeraldContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NeonEmerald)
                        ) {
                            Text(
                                text = "JOINED • SLOT #${userRegistration.slotNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tournament.matchTimeText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Metrics Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        label = "PRIZE POOL",
                        value = "৳${tournament.prizePool.toInt()}",
                        accent = CyberGold,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "PER KILL",
                        value = "৳${tournament.perKillReward.toInt()}",
                        accent = CyanTactical,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "ENTRY FEE",
                        value = if (tournament.entryFee <= 0) "FREE" else "৳${tournament.entryFee.toInt()}",
                        accent = EmberOrangeBright,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$joinedCount / ${tournament.maxSlots} Players Joined",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "${(tournament.maxSlots - joinedCount).coerceAtLeast(0)} spots left",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isFull) CrimsonAlert else NeonEmerald
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = if (isFull) CrimsonAlert else EmberOrange,
                    trackColor = SlateSurfaceHighlight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (userRegistration != null) {
                    Button(
                        onClick = onViewRoomClick,
                        colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceHighlight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("view_room_button_${tournament.id}")
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = CyberGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View Room ID & Password", color = CyberGold)
                    }
                } else {
                    Button(
                        onClick = onJoinClick,
                        enabled = !isFull && tournament.status != TournamentStatus.COMPLETED,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmberOrange,
                            disabledContainerColor = SlateSurfaceElevated
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("join_tournament_button_${tournament.id}")
                    ) {
                        Icon(Icons.Default.SportsEsports, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                tournament.status == TournamentStatus.COMPLETED -> "Match Completed"
                                isFull -> "Slots Full"
                                tournament.entryFee <= 0 -> "Join Free Match"
                                else -> "Join Match • ৳${tournament.entryFee.toInt()}"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bg, fg) = when (status) {
        TournamentStatus.LIVE -> CrimsonContainer to CrimsonAlert
        TournamentStatus.UPCOMING -> CyberGoldContainer to CyberGold
        else -> SlateSurfaceHighlight to TextSecondary
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.6f))
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun JoinTournamentDialog(
    tournament: TournamentEntity,
    user: UserEntity,
    onDismiss: () -> Unit,
    onConfirmJoin: (String, String, Int, List<String>) -> Unit,
    onGoToWallet: () -> Unit
) {
    var ign by remember { mutableStateOf(user.playerName) }
    var ffUid by remember { mutableStateOf(user.ffUid) }
    var teamSize by remember(tournament.id) {
        mutableIntStateOf(FlcoRepository.defaultTeamSizeForMode(tournament.mode))
    }
    var uid2 by remember { mutableStateOf("") }
    var uid3 by remember { mutableStateOf("") }
    var uid4 by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf<String?>(null) }

    val totalFee = FlcoRepository.calculateEntryFee(tournament.mode, tournament.entryFee, teamSize)
    val hasEnoughBalance = user.walletBalance >= totalFee
    val selectedTeammates = when (teamSize) {
        2 -> listOf(uid2)
        4 -> listOf(uid2, uid3, uid4)
        else -> emptyList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Join ${tournament.title}", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (tournament.mode.contains("Solo", ignoreCase = true) && teamSize > 1) {
                        "Entry: $teamSize × ৳${tournament.entryFee.toInt()} = ৳${totalFee.toInt()} • Wallet: ৳${user.walletBalance.toInt()}"
                    } else {
                        "Entry Fee: ৳${totalFee.toInt()} • Wallet Balance: ৳${user.walletBalance.toInt()}"
                    },
                    color = if (hasEnoughBalance) NeonEmerald else CrimsonAlert,
                    style = MaterialTheme.typography.labelLarge
                )

                Text("Select Slots / Team Size", style = MaterialTheme.typography.labelMedium, color = CyberGold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1 to "Solo (1)", 2 to "Duo (2)", 4 to "Squad (4)").forEach { (size, label) ->
                        FilterChip(
                            selected = teamSize == size,
                            onClick = {
                                teamSize = size
                                dialogError = null
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmberOrange,
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                if (!hasEnoughBalance) {
                    Text(
                        text = "Your wallet balance is too low (need ৳${totalFee.toInt()}). Add money in the Wallet tab to enter.",
                        color = TextSecondary
                    )
                } else {
                    Text(text = tournament.rulesSummary, style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = ign,
                        onValueChange = {
                            ign = it
                            dialogError = null
                        },
                        label = { Text("Your In-Game Name (Leader)") },
                        trailingIcon = { PasteIconButton(onPaste = { ign = it.replace("\n", "").trim(); dialogError = null }) },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("join_ign_input")
                    )
                    OutlinedTextField(
                        value = ffUid,
                        onValueChange = {
                            ffUid = sanitizeDigitsInput(it, 15)
                            dialogError = null
                        },
                        label = { Text("Player 1 FF UID (You)") },
                        trailingIcon = { PasteIconButton(onPaste = { ffUid = sanitizeDigitsInput(it, 15); dialogError = null }) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("join_uid1_input")
                    )

                    if (teamSize >= 2) {
                        OutlinedTextField(
                            value = uid2,
                            onValueChange = {
                                uid2 = sanitizeDigitsInput(it, 15)
                                dialogError = null
                            },
                            label = { Text("Teammate 2 FF UID") },
                            trailingIcon = { PasteIconButton(onPaste = { uid2 = sanitizeDigitsInput(it, 15); dialogError = null }) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("join_uid2_input")
                        )
                    }

                    if (teamSize == 4) {
                        OutlinedTextField(
                            value = uid3,
                            onValueChange = {
                                uid3 = sanitizeDigitsInput(it, 15)
                                dialogError = null
                            },
                            label = { Text("Teammate 3 FF UID") },
                            trailingIcon = { PasteIconButton(onPaste = { uid3 = sanitizeDigitsInput(it, 15); dialogError = null }) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("join_uid3_input")
                        )
                        OutlinedTextField(
                            value = uid4,
                            onValueChange = {
                                uid4 = sanitizeDigitsInput(it, 15)
                                dialogError = null
                            },
                            label = { Text("Teammate 4 FF UID") },
                            trailingIcon = { PasteIconButton(onPaste = { uid4 = sanitizeDigitsInput(it, 15); dialogError = null }) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("join_uid4_input")
                        )
                    }

                    dialogError?.let { err ->
                        Text(err, style = MaterialTheme.typography.labelMedium, color = CrimsonAlert)
                    }
                }
            }
        },
        confirmButton = {
            if (hasEnoughBalance) {
                Button(
                    onClick = {
                        val cleanIgn = ign.trim()
                        val cleanUid1 = ffUid.trim()
                        val cleanTeammates = selectedTeammates.map { it.trim() }
                        val allUids = listOf(cleanUid1) + cleanTeammates
                        when {
                            cleanIgn.isEmpty() -> dialogError = "Enter your In-Game Name."
                            cleanUid1.isEmpty() -> dialogError = "Enter Player 1 Free Fire UID."
                            cleanTeammates.any { it.isEmpty() } -> dialogError = "Enter all $teamSize player UIDs for your team."
                            allUids.distinct().size != allUids.size -> dialogError = "Each teammate must have a unique UID."
                            else -> onConfirmJoin(cleanIgn, cleanUid1, teamSize, cleanTeammates)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    modifier = Modifier.testTag("join_confirm_button")
                ) {
                    Text(
                        if (totalFee <= 0) "Join ($teamSize)" else "Pay ৳${totalFee.toInt()} & Join ($teamSize)"
                    )
                }
            } else {
                Button(
                    onClick = onGoToWallet,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = ObsidianBg)
                ) {
                    Text("Go to Wallet")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun RoomCredentialsDialog(
    tournament: TournamentEntity,
    registration: RegistrationEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasRoom = tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSurface,
        title = { Text("Match Room Details", style = MaterialTheme.typography.headlineMedium, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${tournament.title} • Slot #${registration.slotNumber}" +
                        if (registration.teamSize > 1) " (${registration.teamSize} Players)" else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberGold
                )
                if (registration.teammateUids.isNotBlank()) {
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SlateOutline)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Text("REGISTERED UIDs", style = MaterialTheme.typography.labelSmall, color = CyanTactical)
                            Text(
                                text = "Leader: ${registration.ffUid}\nTeammates: ${registration.teammateUids}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
                if (hasRoom) {
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("ROOM ID", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(
                                        text = tournament.roomId,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                IconButton(onClick = { copyText(context, "Room ID", tournament.roomId) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Room ID", tint = EmberOrangeBright)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("PASSWORD", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(
                                        text = tournament.roomPassword,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                IconButton(onClick = { copyText(context, "Room Password", tournament.roomPassword) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Room Password", tint = CyberGold)
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Room ID & Password are not released yet. Admin publishes them 10-15 minutes before ${tournament.matchTimeText}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)) {
                Text("Close")
            }
        }
    )
}

@Composable
fun MyMatchesScreen(
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>
) {
    var selectedRoom by remember { mutableStateOf<Pair<TournamentEntity, RegistrationEntity>?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "My Joined Matches",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                text = "Check your slot numbers, Room IDs, and match winnings.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        if (userRegistrations.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = "No Matches Joined Yet",
                    subtitle = "Join a Free Fire tournament from the Arena tab to get your Room ID & slot."
                )
            }
        } else {
            items(userRegistrations, key = { it.id }) { reg ->
                val tournament = tournaments.firstOrNull { it.id == reg.tournamentId }
                if (tournament != null) {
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
                                Text(
                                    text = tournament.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusBadge(status = tournament.status)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${tournament.mode} • ${tournament.mapName} • ${tournament.matchTimeText}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricBox(
                                    label = if (reg.teamSize > 1) "SLOT (${reg.teamSize}P)" else "SLOT",
                                    value = "#${reg.slotNumber}",
                                    accent = CyberGold,
                                    modifier = Modifier.weight(1f)
                                )
                                MetricBox("KILLS", "${reg.killsAwarded}", CyanTactical, Modifier.weight(1f))
                                MetricBox("WON", "৳${reg.prizeWon.toInt()}", NeonEmerald, Modifier.weight(1f))
                            }
                            if (reg.teammateUids.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Squad UIDs: ${reg.ffUid}, ${reg.teammateUids}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanTactical
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { selectedRoom = tournament to reg },
                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Default.Key, contentDescription = null, tint = CyberGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Room ID & Password", color = CyberGold)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedRoom?.let { (t, r) ->
        RoomCredentialsDialog(tournament = t, registration = r, onDismiss = { selectedRoom = null })
    }
}

@Composable
fun EmptyArenaCard(title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SlateOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

fun copyText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun readClipboardText(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    val text = clip.getItemAt(0).coerceToText(context)?.toString()
    return text?.takeIf { it.isNotBlank() }
}

@Composable
fun PasteIconButton(
    onPaste: (String) -> Unit,
    tint: Color = CyberGold,
    contentDescription: String = "Paste"
) {
    val context = LocalContext.current
    IconButton(
        onClick = {
            val clipText = readClipboardText(context)
            if (clipText != null) {
                onPaste(clipText)
            } else {
                Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
            }
        }
    ) {
        Icon(
            imageVector = Icons.Default.ContentPaste,
            contentDescription = contentDescription,
            tint = tint
        )
    }
}

fun sanitizePasswordInput(current: String, incoming: String): String {
    val noNewlines = incoming.replace("\r", "").replace("\n", "")
    if (noNewlines.length <= 10) return noNewlines
    val isPaste = noNewlines.length - current.length > 1 || current.isEmpty()
    return if (isPaste) {
        noNewlines.trim().take(10)
    } else {
        current
    }
}

fun sanitizeDigitsInput(incoming: String, maxLen: Int): String {
    return incoming.filter { it.isDigit() }.take(maxLen)
}

fun sanitizePhonePaste(incoming: String): String {
    val cleaned = incoming.replace("\r", "").replace("\n", "").trim()
    val noPrefix = if (cleaned.startsWith("+88")) cleaned.removePrefix("+88") else cleaned
    return noPrefix.replace(" ", "").replace("-", "")
}
