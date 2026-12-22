package com.twincareer.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twincareer.app.data.AiProviderConfig
import com.twincareer.app.data.AiProviderPreset
import com.twincareer.app.data.AuthProvider
import com.twincareer.app.data.StudentAccount
import com.twincareer.app.data.TwinCareerUiState
import com.twincareer.app.ui.theme.BrandAmber600
import com.twincareer.app.ui.theme.BrandBlue600
import com.twincareer.app.ui.theme.BrandEmerald500
import com.twincareer.app.ui.theme.BrandEmerald600
import com.twincareer.app.ui.theme.BrandIndigo600
import com.twincareer.app.ui.theme.BrandRose600
import com.twincareer.app.ui.theme.BrandSlate900
import com.twincareer.app.ui.theme.BrandTeal400
import com.twincareer.app.ui.theme.BrandTeal600
import com.twincareer.app.ui.theme.BrandTeal700

/**
 * Animated Radial Gauge drawn via Compose Canvas (used for Match Score % and Completeness %).
 */
@Composable
fun AnimatedRadialGauge(
    score: Int,
    caption: String,
    size: Dp = 132.dp,
    strokeWidth: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val clamped = score.coerceIn(0, 100)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "gaugeProgress",
    )

    val activeColor = when {
        clamped >= 75 -> BrandEmerald500
        clamped >= 50 -> BrandTeal600
        else -> BrandRose600
    }
    val trackColor = MaterialTheme.colorScheme.outlineVariant

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            // Soft outer glow ring
            drawArc(
                color = activeColor.copy(alpha = 0.16f),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx * 1.45f, cap = StrokeCap.Round),
            )
            // Primary progress arc
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = activeColor,
            )
            Text(
                text = caption.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
            )
        }
    }
}

/**
 * Compact Live Workforce Scorecards Strip visible across tabs.
 */
@Composable
fun WorkforceScorecardStrip(state: TwinCareerUiState) {
    val totalSteps = state.sprintRoadmap?.dailyPlan?.size ?: 4
    val doneSteps = state.completedMilestoneIds.size

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MiniScorecard(
            label = "Profile",
            value = "${state.profileCompleteness}%",
            accent = BrandTeal600,
            modifier = Modifier.weight(1f),
        )
        MiniScorecard(
            label = "Match",
            value = state.matchResult?.let { "${it.matchScore}%" } ?: "--",
            accent = when {
                (state.matchResult?.matchScore ?: 0) >= 75 -> BrandEmerald600
                state.matchResult != null -> BrandBlue600
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.weight(1f),
        )
        MiniScorecard(
            label = "Gaps",
            value = state.matchResult?.let { "${it.missingSkills.size}" } ?: "--",
            accent = if ((state.matchResult?.missingSkills?.size ?: 0) == 0 && state.matchResult != null) {
                BrandEmerald600
            } else {
                BrandRose600
            },
            modifier = Modifier.weight(1f),
        )
        MiniScorecard(
            label = "Sprint",
            value = "$doneSteps/$totalSteps",
            accent = BrandIndigo600,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MiniScorecard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

/**
 * Tactile Gradient Primary Button for flagship CTAs.
 */
@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: List<Color> = listOf(BrandTeal600, BrandTeal700),
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(colors)
    } else {
        Brush.horizontalGradient(listOf(Color.Gray.copy(alpha = 0.45f), Color.Gray.copy(alpha = 0.45f)))
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = 0.7f),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                leadingIcon?.invoke()
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Styled Skill / Tag Pill with optional remove icon.
 */
@Composable
fun SkillPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = contentColor.copy(alpha = 0.25f),
    onRemove: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(
                start = 11.dp,
                end = if (onRemove != null) 6.dp else 11.dp,
                top = 5.dp,
                bottom = 5.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
            )
            if (onRemove != null) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove $text",
                    tint = contentColor.copy(alpha = 0.8f),
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .clickable { onRemove() },
                )
            }
        }
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun BusyOverlay(visible: Boolean, message: String) {
    if (!visible) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CircularProgressIndicator(color = BrandTeal600, strokeWidth = 3.5.dp)
                Text(
                    text = message.ifEmpty { "Working..." },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/**
 * Settings & AI Provider Configuration Modal Bottom Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    currentUser: StudentAccount?,
    keepSignedIn: Boolean,
    config: AiProviderConfig,
    darkTheme: Boolean,
    hasTwin: Boolean,
    onDismiss: () -> Unit,
    onToggleKeepSignedIn: (Boolean) -> Unit,
    onUpdateDisplayName: (String) -> String?,
    onChangePassword: (String, String, String) -> String?,
    onRotateRecoveryCode: (String) -> String?,
    onDeleteAccount: (String) -> String?,
    onUpdateConfig: (AiProviderPreset?, String?, String?, String?) -> Unit,
    onToggleTheme: () -> Unit,
    onShareTwinJson: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onResetState: () -> Unit,
    onSignOut: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showApiKey by remember { mutableStateOf(false) }
    var showVaultControls by remember { mutableStateOf(false) }
    var nameDraft by remember(currentUser?.fullName) { mutableStateOf(currentUser?.fullName ?: "") }
    var currentPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var deleteConfirm by remember { mutableStateOf("") }
    var securityFeedback by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandTeal600)
                    Text("Account & AI Workspace", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close settings")
                }
            }

            // Protected Signed-In Student Account Card
            if (currentUser != null) {
                val initials = currentUser.fullName.split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifEmpty { "ST" }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandTeal600.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, BrandTeal600.copy(alpha = 0.3f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(BrandTeal600, BrandBlue600))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(currentUser.fullName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    currentUser.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = BrandEmerald600.copy(alpha = 0.15f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = BrandEmerald600, modifier = Modifier.size(12.dp))
                                    Text(
                                        currentUser.provider.label.substringBefore(" "),
                                        color = BrandEmerald600,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrandTeal600, modifier = Modifier.size(14.dp))
                                Text(
                                    "AES-256-GCM Vault Encrypted",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandTeal700,
                                )
                            }
                            TextButton(onClick = { showVaultControls = !showVaultControls }) {
                                Text(if (showVaultControls) "Hide Security" else "Manage Vault")
                            }
                        }

                        if (showVaultControls) {
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Keep signed in on device", style = MaterialTheme.typography.bodySmall)
                                Switch(checked = keepSignedIn, onCheckedChange = onToggleKeepSignedIn)
                            }

                            if (!securityFeedback.isNullOrBlank()) {
                                Text(
                                    securityFeedback.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandRose600,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedTextField(
                                    value = nameDraft,
                                    onValueChange = { nameDraft = it; securityFeedback = null },
                                    label = { Text("Display Name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                Button(
                                    onClick = {
                                        val err = onUpdateDisplayName(nameDraft)
                                        securityFeedback = err
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                ) { Text("Save") }
                            }

                            if (currentUser.provider == AuthProvider.EMAIL) {
                                Text("Password & Recovery Code", style = MaterialTheme.typography.labelMedium)
                                OutlinedTextField(
                                    value = currentPw,
                                    onValueChange = { currentPw = it; securityFeedback = null },
                                    label = { Text("Current Password") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                OutlinedTextField(
                                    value = newPw,
                                    onValueChange = { newPw = it; securityFeedback = null },
                                    label = { Text("New Password (min 6 chars)") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                OutlinedTextField(
                                    value = confirmPw,
                                    onValueChange = { confirmPw = it; securityFeedback = null },
                                    label = { Text("Confirm New Password") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = {
                                            val err = onChangePassword(currentPw, newPw, confirmPw)
                                            if (err != null) {
                                                securityFeedback = err
                                            } else {
                                                currentPw = ""; newPw = ""; confirmPw = ""; securityFeedback = null
                                            }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                    ) { Text("Update Password", maxLines = 1) }
                                    OutlinedButton(
                                        onClick = {
                                            val err = onRotateRecoveryCode(currentPw)
                                            if (err != null) securityFeedback = err else { currentPw = ""; onDismiss() }
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("New Code", maxLines = 1)
                                    }
                                }
                            }

                            HorizontalDivider()
                            Text("Permanently Delete Account & Wipe Vault", style = MaterialTheme.typography.labelMedium, color = BrandRose600)
                            OutlinedTextField(
                                value = deleteConfirm,
                                onValueChange = { deleteConfirm = it; securityFeedback = null },
                                label = {
                                    Text(
                                        if (currentUser.provider == AuthProvider.EMAIL) "Confirm with current password"
                                        else "Type DELETE to confirm"
                                    )
                                },
                                visualTransformation = if (currentUser.provider == AuthProvider.EMAIL) PasswordVisualTransformation() else VisualTransformation.None,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                            )
                            OutlinedButton(
                                onClick = {
                                    val err = onDeleteAccount(deleteConfirm)
                                    if (err != null) securityFeedback = err else onDismiss()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRose600),
                                border = BorderStroke(1.dp, BrandRose600.copy(alpha = 0.5f)),
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Delete Account & Wipe Vault")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onSignOut()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRose600),
                            border = BorderStroke(1.dp, BrandRose600.copy(alpha = 0.45f)),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign Out & Lock Student Vault")
                        }
                    }
                }
            }

            // Status Pill
            val live = config.isLiveConfigured
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (live) BrandEmerald600.copy(alpha = 0.14f) else BrandAmber600.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, if (live) BrandEmerald600.copy(alpha = 0.35f) else BrandAmber600.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (live) BrandEmerald600 else BrandAmber600,
                    )
                    Column {
                        Text(
                            text = if (live) "Live AI Client Active" else "Hackathon Demo Mode Active",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (live) BrandEmerald600 else BrandAmber600,
                        )
                        Text(
                            text = if (live) "${config.preset.displayName} • ${config.model}"
                            else "Zero-failure local heuristic engine active. Add an OpenAI/Groq/Gemini key anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Text("AI Provider Preset", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AiProviderPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = config.preset == preset,
                        onClick = { onUpdateConfig(preset, null, null, null) },
                        label = {
                            Text(
                                text = when (preset) {
                                    AiProviderPreset.OPENAI -> "OpenAI"
                                    AiProviderPreset.GROQ -> "Groq"
                                    AiProviderPreset.GEMINI -> "Gemini"
                                    AiProviderPreset.CUSTOM -> "Custom"
                                },
                                fontSize = 12.sp,
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            OutlinedTextField(
                value = config.apiKey,
                onValueChange = { onUpdateConfig(null, it, null, null) },
                label = { Text("OpenAI-Compatible API Key (Optional)") },
                placeholder = { Text("sk-... or gsk_...") },
                singleLine = true,
                visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showApiKey = !showApiKey }) {
                        Icon(
                            imageVector = if (showApiKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle key visibility",
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            )

            OutlinedTextField(
                value = config.model,
                onValueChange = { onUpdateConfig(null, null, null, it) },
                label = { Text("Model ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            )

            if (config.preset == AiProviderPreset.CUSTOM) {
                OutlinedTextField(
                    value = config.baseUrl,
                    onValueChange = { onUpdateConfig(null, null, it, null) },
                    label = { Text("Custom OpenAI Base URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (darkTheme) "Light Mode" else "Dark Mode")
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onReplayOnboarding()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("App Tour")
                }
            }

            if (hasTwin) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onShareTwinJson()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Digital Twin JSON")
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onResetState()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandRose600),
                border = BorderStroke(1.dp, BrandRose600.copy(alpha = 0.45f)),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Reset All Session State")
            }
        }
    }
}

/**
 * Live Digital Twin JSON Inspector Bottom Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JsonInspectorSheet(
    jsonText: String,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Live Digital Twin JSON", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close JSON inspector")
                }
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BrandSlate900,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
            ) {
                Text(
                    text = jsonText,
                    color = BrandTeal400,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCopy, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy JSON")
                }
                Button(onClick = onShare, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share")
                }
            }
        }
    }
}

/**
 * One-time Vault Recovery Code Dialog shown when creating an Email account or resetting password.
 */
@Composable
fun RecoveryCodeDialog(
    code: String,
    onCopy: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Shield, contentDescription = null, tint = BrandTeal600) },
        title = { Text("Save Your Vault Recovery Code") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Store this recovery code securely. It is hashed with PBKDF2-SHA256 and is the only way to reset a forgotten password without losing your AES-256-GCM encrypted vault.",
                    style = MaterialTheme.typography.bodySmall,
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BrandTeal600.copy(alpha = 0.12f),
                    border = BorderStroke(1.5.dp, BrandTeal600),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = code,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = BrandTeal700,
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 16.dp),
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("I Saved It Safely") }
        },
        dismissButton = {
            TextButton(onClick = onCopy) { Text("Copy Code") }
        },
    )
}
