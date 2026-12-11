package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(
    isBusy: Boolean,
    authError: String?,
    signedInEmail: String?,
    initialTab: Int = 0,
    onClearError: () -> Unit,
    onPlayerGoogleSignIn: () -> Unit,
    onAdminSignInAndUnlock: (String) -> Unit,
    onAdminSwitchGoogle: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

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
                    .height(215.dp)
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
                                    ObsidianBg.copy(alpha = 0.86f),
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
                        text = "1-Tap Google Sign-In • Global User ID & Live Sync",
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
                // Mode Switcher (Player | Admin)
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
                            title = "Player",
                            selected = selectedTab == 0,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_player"),
                            onClick = {
                                selectedTab = 0
                                onClearError()
                            }
                        )
                        AuthModeTab(
                            title = "Admin",
                            selected = selectedTab == 1,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("auth_tab_admin"),
                            onClick = {
                                selectedTab = 1
                                onClearError()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                AnimatedContent(targetState = selectedTab, label = "auth_mode_content") { tab ->
                    if (tab == 0) {
                        PlayerGoogleSignInCard(
                            isBusy = isBusy,
                            authError = authError,
                            onGoogleSignIn = onPlayerGoogleSignIn
                        )
                    } else {
                        AdminGoogleSignInCard(
                            isBusy = isBusy,
                            authError = authError,
                            signedInEmail = signedInEmail,
                            onClearError = onClearError,
                            onAdminSignInAndUnlock = onAdminSignInAndUnlock,
                            onSwitchGoogle = onAdminSwitchGoogle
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
private fun PlayerGoogleSignInCard(
    isBusy: Boolean,
    authError: String?,
    onGoogleSignIn: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SlateOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "1-Tap Player Sign In",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Select your Google account and tap Continue. No passwords, OTP codes, or manual forms needed.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                color = SlateSurfaceElevated,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FeatureHighlightRow(
                        icon = Icons.Default.Badge,
                        tint = CyberGold,
                        title = "Unique 10-Digit ID",
                        subtitle = "Each Gmail gets one permanent global ID (0000000001, 0000000002...)."
                    )
                    FeatureHighlightRow(
                        icon = Icons.Default.CloudDone,
                        tint = NeonEmerald,
                        title = "Live Cloud Sync",
                        subtitle = "Matches, Room IDs, and wallet updates appear instantly across all devices."
                    )
                    FeatureHighlightRow(
                        icon = Icons.Default.VerifiedUser,
                        tint = CyanTactical,
                        title = "Safe Switch & Recovery",
                        subtitle = "Log in on any phone with the same Gmail to keep your wallet and wins."
                    )
                }
            }

            AuthErrorBanner(authError)

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onGoogleSignIn,
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_signin_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = TextPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        tint = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Continue with Google",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureHighlightRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

@Composable
private fun AdminGoogleSignInCard(
    isBusy: Boolean,
    authError: String?,
    signedInEmail: String?,
    onClearError: () -> Unit,
    onAdminSignInAndUnlock: (String) -> Unit,
    onSwitchGoogle: () -> Unit
) {
    var password by rememberSaveable { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun submit() {
        keyboard?.hide()
        focusManager.clearFocus()
        onAdminSignInAndUnlock(password)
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
                        text = "Admin Command Center",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Admin Google account + password required",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            if (!signedInEmail.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SIGNED IN GMAIL", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                            Text(signedInEmail, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = onSwitchGoogle,
                            border = BorderStroke(1.dp, SlateOutline),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Switch", color = CyberGold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                    Text(
                        text = if (signedInEmail.isNullOrBlank()) {
                            "Authorized admin Gmail will be confirmed via Google."
                        } else {
                            "Changes apply live across all installed player apps."
                        },
                        color = TextMuted
                    )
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
                    Text(
                        text = if (signedInEmail.isNullOrBlank()) "Continue with Admin Google & Unlock" else "Unlock Admin Panel",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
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
