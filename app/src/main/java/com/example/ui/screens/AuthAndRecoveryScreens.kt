package com.example.ui.screens

import android.app.Activity
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserEntity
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

@Composable
fun AuthScreen(
    nextUserIdPreview: String,
    isBusy: Boolean,
    authError: String?,
    onClearError: () -> Unit,
    onLoginUser: (String, String) -> Unit,
    onRegisterUser: (String, String, String, String) -> Unit,
    onLoginAdmin: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0=Sign In, 1=Register, 2=Admin

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Esports Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_arena_1796888545911),
                    contentDescription = "FLCO Tournament Arena",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.25f),
                                    ObsidianBg.copy(alpha = 0.85f),
                                    ObsidianBg
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Surface(
                        color = EmberOrangeContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "FREE FIRE ESPORTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmberOrangeBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "FLCO TOURNAMENT",
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "No Gmail required • Instant 10-digit User ID access",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                // Mode Switcher
                Surface(
                    color = SlateSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SlateOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AuthModeTab(
                            title = "Sign In",
                            selected = selectedTab == 0,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_signin"),
                            onClick = {
                                selectedTab = 0
                                onClearError()
                            }
                        )
                        AuthModeTab(
                            title = "New ID",
                            selected = selectedTab == 1,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_register"),
                            onClick = {
                                selectedTab = 1
                                onClearError()
                            }
                        )
                        AuthModeTab(
                            title = "Admin",
                            selected = selectedTab == 2,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_admin"),
                            onClick = {
                                selectedTab = 2
                                onClearError()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedContent(targetState = selectedTab, label = "auth_mode_content") { tab ->
                    when (tab) {
                        0 -> SignInCard(
                            isBusy = isBusy,
                            authError = authError,
                            onClearError = onClearError,
                            onLoginUser = onLoginUser
                        )
                        1 -> RegisterCard(
                            nextUserIdPreview = nextUserIdPreview,
                            isBusy = isBusy,
                            authError = authError,
                            onClearError = onClearError,
                            onRegisterUser = onRegisterUser
                        )
                        else -> AdminLoginCard(
                            isBusy = isBusy,
                            authError = authError,
                            onClearError = onClearError,
                            onLoginAdmin = onLoginAdmin
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AuthModeTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) EmberOrange else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) TextPrimary else TextSecondary
            )
        }
    }
}

@Composable
private fun AuthErrorBanner(errorMessage: String?) {
    AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
        Surface(
            color = CrimsonContainer,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Error",
                    tint = CrimsonAlert,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun SignInCard(
    isBusy: Boolean,
    authError: String?,
    onClearError: () -> Unit,
    onLoginUser: (String, String) -> Unit
) {
    var userId by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun submit() {
        keyboard?.hide()
        focusManager.clearFocus()
        onLoginUser(userId, password)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SlateOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Player Login",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "Enter your fixed 10-digit User ID and 10-character password. New players: switch to New ID tab first.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = userId,
                onValueChange = { input ->
                    userId = sanitizeDigitsInput(input, 10)
                    onClearError()
                },
                label = { Text("User ID (10 digits)", maxLines = 1) },
                placeholder = { Text("0000000001") },
                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = CyberGold) },
                trailingIcon = {
                    PasteIconButton(
                        onPaste = { pasted ->
                            userId = sanitizeDigitsInput(pasted, 10)
                            onClearError()
                        },
                        contentDescription = "Paste User ID"
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signin_userid_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = sanitizePasswordInput(password, it)
                    onClearError()
                },
                label = { Text("Password (${password.length}/10)", maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = EmberOrange) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PasteIconButton(
                            onPaste = { pasted ->
                                password = sanitizePasswordInput(password, pasted)
                                onClearError()
                            },
                            contentDescription = "Paste Password"
                        )
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(
                                imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password visibility",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signin_password_input")
            )

            AuthErrorBanner(authError)

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { submit() },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("signin_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Sign In to Arena", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun RegisterCard(
    nextUserIdPreview: String,
    isBusy: Boolean,
    authError: String?,
    onClearError: () -> Unit,
    onRegisterUser: (String, String, String, String) -> Unit
) {
    var playerName by rememberSaveable { mutableStateOf("") }
    var ffUid by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun submit() {
        keyboard?.hide()
        focusManager.clearFocus()
        onRegisterUser(playerName, ffUid, password, confirmPassword)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SlateOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Create New Player ID",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "No Gmail needed. Your sequential User ID is permanently locked to your account.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Fixed User ID Display (Strictly non-interactive, fixed number only)
            Surface(
                color = CyberGoldContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "USER ID",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberGold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = nextUserIdPreview,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        letterSpacing = 2.sp,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = playerName,
                onValueChange = {
                    playerName = it.replace("\r", "").replace("\n", "")
                    onClearError()
                },
                label = { Text("In-Game Name (IGN)") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = EmberOrange) },
                trailingIcon = {
                    PasteIconButton(
                        onPaste = { pasted ->
                            playerName = pasted.replace("\r", "").replace("\n", "").trim()
                            onClearError()
                        },
                        contentDescription = "Paste IGN"
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_ign_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = ffUid,
                onValueChange = {
                    ffUid = sanitizeDigitsInput(it, 15)
                    onClearError()
                },
                label = { Text("FF UID (Optional)", maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.SportsEsports, contentDescription = null, tint = TextSecondary) },
                trailingIcon = {
                    PasteIconButton(
                        onPaste = { pasted ->
                            ffUid = sanitizeDigitsInput(pasted, 15)
                            onClearError()
                        },
                        contentDescription = "Paste Free Fire UID"
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_ffuid_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = sanitizePasswordInput(password, it)
                    onClearError()
                },
                label = { Text("Password (${password.length}/10)", maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = EmberOrange) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PasteIconButton(
                            onPaste = { pasted ->
                                password = sanitizePasswordInput(password, pasted)
                                onClearError()
                            },
                            contentDescription = "Paste Password"
                        )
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
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                supportingText = {
                    Text(
                        text = if (password.length == 10) "10/10 ready" else "Enter exactly 10 digits or characters",
                        color = if (password.length == 10) NeonEmerald else TextMuted
                    )
                },
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_password_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = sanitizePasswordInput(confirmPassword, it)
                    onClearError()
                },
                label = { Text("Confirm (${confirmPassword.length}/10)", maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = TextSecondary) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PasteIconButton(
                            onPaste = { pasted ->
                                confirmPassword = sanitizePasswordInput(confirmPassword, pasted)
                                onClearError()
                            },
                            contentDescription = "Paste Confirm Password"
                        )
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
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                supportingText = if (confirmPassword.isNotEmpty() && confirmPassword == password) {
                    {
                        Text(
                            text = "Passwords match",
                            color = NeonEmerald
                        )
                    }
                } else null,
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_confirm_password_input")
            )

            AuthErrorBanner(authError)

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { submit() },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("register_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Create Account & Get Recovery Card", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun AdminLoginCard(
    isBusy: Boolean,
    authError: String?,
    onClearError: () -> Unit,
    onLoginAdmin: (String) -> Unit
) {
    var password by rememberSaveable { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun submit() {
        keyboard?.hide()
        focusManager.clearFocus()
        onLoginAdmin(password)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(EmberOrangeContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = EmberOrangeBright)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Admin Panel Access",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "No Gmail required • Password only",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it.replace("\r", "").replace("\n", "").take(24)
                    onClearError()
                },
                label = { Text("Admin Password", maxLines = 1) },
                leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, tint = EmberOrange) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PasteIconButton(
                            onPaste = { pasted ->
                                password = pasted.replace("\r", "").replace("\n", "").trim().take(24)
                                onClearError()
                            },
                            contentDescription = "Paste Admin Password"
                        )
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
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                supportingText = {
                    Text("Authorized admin access only.", color = TextMuted)
                },
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_password_input")
            )

            AuthErrorBanner(authError)

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { submit() },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("admin_login_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Unlock Admin Panel", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun MandatoryRecoveryDownloadScreen(
    user: UserEntity,
    savedCardPath: String?,
    isBusy: Boolean,
    onDownloadImage: () -> Unit,
    onContinueToApp: () -> Unit,
    onCancelLogout: () -> Unit
) {
    val context = LocalContext.current
    var screenshotCaptured by rememberSaveable(user.userId) { mutableStateOf(false) }

    // Detect hardware/system screenshots automatically on Android 14+ (API 34+)
    DisposableEffect(context, user.userId) {
        val activity = context as? Activity
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val callback = Activity.ScreenCaptureCallback {
                screenshotCaptured = true
            }
            try {
                activity.registerScreenCaptureCallback(activity.mainExecutor, callback)
            } catch (_: SecurityException) {
                // Fallback handled by manual/save confirmation buttons
            }
            onDispose {
                try {
                    activity.unregisterScreenCaptureCallback(callback)
                } catch (_: IllegalStateException) {
                }
            }
        } else {
            onDispose { }
        }
    }

    val hasDownloaded = savedCardPath != null
    val canSkip = screenshotCaptured || hasDownloaded

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = EmberOrangeContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmberOrange)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = CyberGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NOTICE: PLEASE SCREENSHOT",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Please Screenshot",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Before entering the main page, please take a screenshot or download this card image. If you ever forget your User ID or password, you can recover your account from this picture.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Visual Account Recovery Card Preview (Non-interactive User ID)
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(EmberOrange, CyberGold))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(listOf(EmberOrange, Color(0xFFD84315)))
                                )
                                .padding(18.dp)
                        ) {
                            Column {
                                Text(
                                    text = "FLCO TOURNAMENT",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "ACCOUNT RECOVERY DETAILS • PLEASE SCREENSHOT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFE0B2)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("PLAYER IGN", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(user.playerName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("FF UID", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(user.ffUid, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Fixed User ID Box (Strictly number only, non-interactive)
                            Surface(
                                color = SlateSurfaceElevated,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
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
                                        fontSize = 28.sp,
                                        letterSpacing = 2.5.sp,
                                        color = TextPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Password Box
                            Surface(
                                color = SlateSurfaceElevated,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "ACCOUNT PASSWORD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmberOrangeBright
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = user.password,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        letterSpacing = 2.sp,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedVisibility(visible = canSkip) {
                    Surface(
                        color = NeonEmeraldContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonEmerald)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (hasDownloaded) "Image Saved to Phone Folder!" else "Screenshot Confirmed!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonEmerald
                                )
                                Text(
                                    text = savedCardPath?.let { "Saved: $it" }
                                        ?: "You can now tap Skip to enter the main page.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                // Option 1: Save Card Image directly to Phone Folder
                Button(
                    onClick = onDownloadImage,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasDownloaded) SlateSurfaceHighlight else EmberOrange
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mandatory_download_card_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextPrimary, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Download, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasDownloaded) "Save Image Again" else "Save Screenshot Card to Phone",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                }

                // Option 2: Manual confirmation after taking phone screenshot
                if (!canSkip) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { screenshotCaptured = true },
                        border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("confirm_screenshot_button")
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = CyberGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("I Took a Screenshot", color = CyberGold)
                    }
                }

                // Skip Button appears AFTER screenshot or image download!
                AnimatedVisibility(visible = canSkip) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onContinueToApp,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonEmerald,
                                contentColor = ObsidianBg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("skip_to_main_button")
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.titleLarge,
                                color = ObsidianBg
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Skip to main page",
                                tint = ObsidianBg
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onCancelLogout,
                    border = BorderStroke(1.dp, SlateOutline),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Switch Account", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
fun flcoFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = EmberOrange,
    unfocusedBorderColor = SlateOutline,
    focusedLabelColor = EmberOrangeBright,
    unfocusedLabelColor = TextSecondary,
    cursorColor = EmberOrangeBright,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = SlateSurfaceElevated,
    unfocusedContainerColor = SlateSurfaceElevated
)
