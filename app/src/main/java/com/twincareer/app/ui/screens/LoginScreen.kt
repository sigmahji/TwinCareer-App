package com.twincareer.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twincareer.app.data.AuthCrypto
import com.twincareer.app.data.StudentAccount
import com.twincareer.app.ui.components.GradientActionButton
import com.twincareer.app.ui.theme.BrandAmber600
import com.twincareer.app.ui.theme.BrandBlue600
import com.twincareer.app.ui.theme.BrandEmerald500
import com.twincareer.app.ui.theme.BrandEmerald600
import com.twincareer.app.ui.theme.BrandRose600
import com.twincareer.app.ui.theme.BrandSlate900
import com.twincareer.app.ui.theme.BrandTeal400
import com.twincareer.app.ui.theme.BrandTeal600
import com.twincareer.app.ui.theme.BrandTeal700

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    googleAccounts: List<StudentAccount>,
    authError: String?,
    keepSignedIn: Boolean,
    onToggleKeepSignedIn: (Boolean) -> Unit,
    onClearError: () -> Unit,
    onSignInEmail: (email: String, password: String, keepSignedIn: Boolean) -> Unit,
    onRegisterEmail: (fullName: String, email: String, password: String, confirmPassword: String, keepSignedIn: Boolean) -> Unit,
    onSignInGoogle: (fullName: String, email: String, keepSignedIn: Boolean) -> Unit,
    onResetPasswordWithCode: (email: String, recoveryCode: String, newPassword: String, confirmPassword: String) -> String?,
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Sign In, 1 = Create Account
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showGoogleSheet by remember { mutableStateOf(false) }
    var showRecoverySheet by remember { mutableStateOf(false) }

    val (strengthLevel, strengthLabel) = remember(password) {
        AuthCrypto.evaluatePasswordStrength(password)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BrandSlate900, Color(0xFF0E293C), Color(0xFF0B3B40))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(6.dp))

            // Brand Lockup & Privacy Shield Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandTeal600,
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                }
                Column {
                    Text(
                        text = "TwinCareer",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                    )
                    Text(
                        text = "Student Digital Twin Vault",
                        color = BrandTeal400,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = BrandEmerald500.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, BrandEmerald500.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(15.dp))
                    Text(
                        text = "AES-256-GCM Encrypted Vault • PBKDF2 Protected",
                        color = Color(0xFFA7F3D0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // Main Interactive Auth Surface Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 14.dp,
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (mode == 0) "Welcome Back, Student" else "Create Your Safe Student Vault",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Sign in with Google or your university email to keep your transcripts, Digital Twin, and resumes safe and private.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // 1. Continue with Google Primary Social Button
                    OutlinedButton(
                        onClick = {
                            onClearError()
                            showGoogleSheet = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        GoogleGLogo(modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Continue with Google",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // Clean OR Divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f))
                        Text(
                            text = "OR USE EMAIL",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f))
                    }

                    // Segmented Switch: Sign In | Create Account
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            listOf("Sign In", "Create Account").forEachIndexed { idx, label ->
                                val active = mode == idx
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable {
                                            mode = idx
                                            onClearError()
                                        },
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (active) BrandTeal600 else Color.Transparent,
                                ) {
                                    Text(
                                        text = label,
                                        textAlign = TextAlign.Center,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(vertical = 9.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Inline Error Alert
                    AnimatedVisibility(visible = !authError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BrandRose600.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, BrandRose600.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(11.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = BrandRose600, modifier = Modifier.size(18.dp))
                                Text(
                                    text = authError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandRose600,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    // Full Name (Sign Up only)
                    AnimatedVisibility(visible = mode == 1) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                onClearError()
                            },
                            label = { Text("Student Full Name") },
                            placeholder = { Text("e.g., Hamza Tariq") },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }

                    // Email Field
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            onClearError()
                        },
                        label = { Text("Email Address") },
                        placeholder = { Text("student@nu.edu.pk or gmail.com") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )

                    // Password Field
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = { Text("Password") },
                        placeholder = { Text(if (mode == 0) "Enter your password" else "Min 6 characters") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password visibility",
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )

                    // Password Strength Bar (Sign Up)
                    AnimatedVisibility(visible = mode == 1 && password.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val barColor = when (strengthLevel) {
                                1 -> BrandRose600
                                2 -> BrandAmber600
                                3 -> BrandTeal600
                                else -> BrandEmerald600
                            }
                            LinearProgressIndicator(
                                progress = { strengthLevel / 4f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = barColor,
                                trackColor = MaterialTheme.colorScheme.outlineVariant,
                            )
                            Text(
                                text = "Password strength: $strengthLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = barColor,
                            )
                        }
                    }

                    // Confirm Password (Sign Up)
                    AnimatedVisibility(visible = mode == 1) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                onClearError()
                            },
                            label = { Text("Confirm Password") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                    }

                    // Keep Signed In Toggle & Forgot Password Link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Switch(
                                checked = keepSignedIn,
                                onCheckedChange = onToggleKeepSignedIn,
                            )
                            Text(
                                text = "Keep signed in",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { showRecoverySheet = true }) {
                            Text("Forgot password?", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Submit Button
                    GradientActionButton(
                        text = if (mode == 0) "Sign In with Email" else "Create Protected Account",
                        onClick = {
                            if (mode == 0) {
                                onSignInEmail(email, password, keepSignedIn)
                            } else {
                                onRegisterEmail(fullName, email, password, confirmPassword, keepSignedIn)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = listOf(BrandTeal600, BrandTeal700),
                    )

                    Text(
                        text = "Passwords are salted with PBKDF2-SHA256 and your transcripts, skills, and ATS resumes are encrypted at rest with AES-256-GCM.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }

    // Authentic Google Account Picker Bottom Sheet
    if (showGoogleSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var customGoogleMode by remember { mutableStateOf(false) }
        var customGoogleName by remember { mutableStateOf("") }
        var customGoogleEmail by remember { mutableStateOf("") }
        var sheetError by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showGoogleSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GoogleGLogo(modifier = Modifier.size(22.dp))
                        Column {
                            Text("Choose a Google account", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "to continue safely to TwinCareer",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = { showGoogleSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Google sign-in")
                    }
                }

                HorizontalDivider()

                googleAccounts.forEach { acc ->
                    val initials = acc.fullName.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifEmpty { "G" }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                showGoogleSheet = false
                                onSignInGoogle(acc.fullName, acc.email, keepSignedIn)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(BrandBlue600, BrandTeal600))),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(acc.fullName, style = MaterialTheme.typography.titleMedium)
                                Text(acc.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = BrandTeal600.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    "Sign in",
                                    color = BrandTeal700,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                if (!customGoogleMode) {
                    OutlinedButton(
                        onClick = { customGoogleMode = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Use another Google account")
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = customGoogleName,
                            onValueChange = {
                                customGoogleName = it
                                sheetError = null
                            },
                            label = { Text("Your Name") },
                            placeholder = { Text("e.g., Bilal Ahmed") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                        OutlinedTextField(
                            value = customGoogleEmail,
                            onValueChange = {
                                customGoogleEmail = it
                                sheetError = null
                            },
                            label = { Text("Google / University Email") },
                            placeholder = { Text("you@gmail.com") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        )
                        if (sheetError != null) {
                            Text(sheetError!!, color = BrandRose600, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                if (!AuthCrypto.isValidEmail(customGoogleEmail)) {
                                    sheetError = "Enter a valid Google email address."
                                } else {
                                    showGoogleSheet = false
                                    onSignInGoogle(customGoogleName, customGoogleEmail, keepSignedIn)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Continue with this Google Account")
                        }
                    }
                }
            }
        }
    }

    // Forgot Password / Vault Recovery Code Sheet
    if (showRecoverySheet) {
        val recSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var recEmail by remember { mutableStateOf(email) }
        var recCode by remember { mutableStateOf("") }
        var recNewPw by remember { mutableStateOf("") }
        var recConfirmPw by remember { mutableStateOf("") }
        var recError by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { showRecoverySheet = false },
            sheetState = recSheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Reset Password via Recovery Code", style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = { showRecoverySheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close recovery sheet")
                    }
                }
                Text(
                    "Enter the Vault Recovery Code (TC-XXXX-XXXX) saved when you created your account to set a new password without losing your encrypted vault.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!recError.isNullOrBlank()) {
                    Text(recError.orEmpty(), color = BrandRose600, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
                OutlinedTextField(
                    value = recEmail,
                    onValueChange = { recEmail = it; recError = null },
                    label = { Text("Account Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = recCode,
                    onValueChange = { recCode = it; recError = null },
                    label = { Text("Vault Recovery Code") },
                    placeholder = { Text("TC-XXXX-XXXX") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = recNewPw,
                    onValueChange = { recNewPw = it; recError = null },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                OutlinedTextField(
                    value = recConfirmPw,
                    onValueChange = { recConfirmPw = it; recError = null },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                GradientActionButton(
                    text = "Reset Password & Unlock Vault",
                    onClick = {
                        val err = onResetPasswordWithCode(recEmail, recCode, recNewPw, recConfirmPw)
                        if (err != null) recError = err else showRecoverySheet = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = listOf(BrandTeal600, BrandTeal700),
                )
            }
        }
    }
}

/**
 * Crisp 4-color Google "G" emblem drawn natively on Compose Canvas.
 */
@Composable
fun GoogleGLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.21f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        // Blue (right + bottom-right)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -10f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Green (bottom)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 60f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Yellow (left)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 160f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Red (top)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 230f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt),
        )
        // Horizontal bar of G
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.52f),
            end = Offset(size.width - inset, size.height * 0.52f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt,
        )
    }
}
