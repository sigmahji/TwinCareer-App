package com.twincareer.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.twincareer.app.data.MainTab
import com.twincareer.app.data.SimpleJson
import com.twincareer.app.data.TwinCareerViewModel
import com.twincareer.app.ui.components.BusyOverlay
import com.twincareer.app.ui.components.JsonInspectorSheet
import com.twincareer.app.ui.components.RecoveryCodeDialog
import com.twincareer.app.ui.components.SettingsBottomSheet
import com.twincareer.app.ui.components.WorkforceScorecardStrip
import com.twincareer.app.ui.screens.CareerScreen
import com.twincareer.app.ui.screens.LoginScreen
import com.twincareer.app.ui.screens.MarketScreen
import com.twincareer.app.ui.screens.OnboardingScreen
import com.twincareer.app.ui.screens.SprintScreen
import com.twincareer.app.ui.screens.TwinScreen
import com.twincareer.app.ui.theme.BrandAmber600
import com.twincareer.app.ui.theme.BrandBlue600
import com.twincareer.app.ui.theme.BrandEmerald600
import com.twincareer.app.ui.theme.BrandTeal600
import com.twincareer.app.ui.theme.TwinCareerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TwinCareerAppRoot()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TwinCareerAppRoot(vm: TwinCareerViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var showSettingsSheet by remember { mutableStateOf(false) }
    var showJsonSheet by remember { mutableStateOf(false) }

    // Collect toast / snackbar messages from ViewModel
    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Native Android Document Picker for PDF / TXT transcripts
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) vm.ingestDocumentUri(uri)
    }

    // Native Android Document Creator for saving Tailored_Resume.md
    val saveResumeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri != null) vm.exportResumeToUri(uri)
    }

    fun shareText(title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    val view = LocalView.current
    val isDarkAuthSurface = state.showOnboarding || state.currentUser == null
    val useLightStatusBars = !state.darkTheme && !isDarkAuthSurface
    SideEffect {
        val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = useLightStatusBars
        controller.isAppearanceLightNavigationBars = useLightStatusBars
    }

    TwinCareerTheme(darkTheme = state.darkTheme) {
        if (state.showOnboarding) {
            OnboardingScreen(
                onLaunchEmpty = { vm.completeOnboarding(loadDemoImmediately = false) },
                onQuickStartDemo = { vm.completeOnboarding(loadDemoImmediately = true) },
            )
        } else if (state.currentUser == null) {
            LoginScreen(
                googleAccounts = state.googleAccounts,
                authError = state.authError,
                keepSignedIn = state.keepSignedIn,
                onToggleKeepSignedIn = { vm.setKeepSignedIn(it) },
                onClearError = { vm.clearAuthError() },
                onSignInEmail = { email, password, keep -> vm.signInWithEmail(email, password, keep) },
                onRegisterEmail = { name, email, pass, confirm, keep -> vm.registerWithEmail(name, email, pass, confirm, keep) },
                onSignInGoogle = { name, email, keep -> vm.signInWithGoogle(name, email, keep) },
                onResetPasswordWithCode = { email, code, newPw, confirmPw ->
                    vm.resetPasswordWithRecoveryCode(email, code, newPw, confirmPw)
                },
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(
                                                Brush.linearGradient(listOf(BrandTeal600, BrandBlue600)),
                                                RoundedCornerShape(10.dp),
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "TwinCareer",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Text(
                                            text = "AI Workforce Launchpad",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            },
                            actions = {
                                // Live / Demo AI Status Pill (taps open settings)
                                val live = state.aiConfig.isLiveConfigured
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (live) BrandEmerald600.copy(alpha = 0.14f) else BrandAmber600.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, if (live) BrandEmerald600.copy(alpha = 0.35f) else BrandAmber600.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .clickable { showSettingsSheet = true },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (live) BrandEmerald600 else BrandAmber600)
                                        )
                                        Text(
                                            text = if (live) "Live AI" else "Demo AI",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (live) BrandEmerald600 else BrandAmber600,
                                        )
                                    }
                                }

                                IconButton(onClick = { vm.toggleDarkTheme() }) {
                                    Icon(
                                        imageVector = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = "Toggle theme",
                                    )
                                }
                                IconButton(onClick = { showSettingsSheet = true }) {
                                    Icon(Icons.Rounded.Tune, contentDescription = "AI & Workspace Settings")
                                }
                            },
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            MainTab.entries.forEach { tab ->
                                val selected = state.activeTab == tab
                                val icon = when (tab) {
                                    MainTab.TWIN -> Icons.Rounded.Fingerprint
                                    MainTab.MARKET -> Icons.Rounded.Radar
                                    MainTab.SPRINT -> Icons.Rounded.RocketLaunch
                                    MainTab.CAREER -> Icons.Rounded.Description
                                }
                                val isDone = when (tab) {
                                    MainTab.TWIN -> state.digitalTwin != null
                                    MainTab.MARKET -> state.matchResult != null
                                    MainTab.SPRINT -> state.completedMilestoneIds.isNotEmpty()
                                    MainTab.CAREER -> state.tailoredResumeMarkdown != null
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab) },
                                    icon = {
                                        Box {
                                            Icon(icon, contentDescription = tab.title)
                                            if (isDone) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .align(Alignment.TopEnd)
                                                        .clip(CircleShape)
                                                        .background(BrandEmerald600)
                                                )
                                            }
                                        }
                                    },
                                    label = { Text(tab.title, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        // Persistent Live Metric Scorecards
                        WorkforceScorecardStrip(state = state)

                        // Active Screen Content
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (state.activeTab) {
                                MainTab.TWIN -> TwinScreen(
                                    state = state,
                                    onLoadDemoPrimary = { vm.loadDemoProfile(primary = true) },
                                    onLoadDemoSecondary = { vm.loadDemoProfile(primary = false) },
                                    onPickPdf = { pdfPickerLauncher.launch(arrayOf("application/pdf", "text/plain")) },
                                    onPasteTranscript = { vm.ingestPastedText(it) },
                                    onAddSkill = { vm.addManualSkill(it) },
                                    onRemoveSkill = { vm.removeSkill(it) },
                                    onUpdateTwinProfile = { name, inst, deg, gpa, lvl, sum ->
                                        vm.updateTwinProfile(name, inst, deg, gpa, lvl, sum)
                                    },
                                    onInspectJson = { showJsonSheet = true },
                                    onGoToMarket = { vm.selectTab(MainTab.MARKET) },
                                )
                                MainTab.MARKET -> MarketScreen(
                                    state = state,
                                    onSelectCityFilter = { vm.setCityFilter(it) },
                                    onSelectJob = { vm.selectJob(it) },
                                    onUpdateCustomJob = { t, c, city, s, d -> vm.updateCustomJob(t, c, city, s, d) },
                                    onRunMatch = { vm.runSemanticMatch() },
                                    onGoToSprint = { vm.selectTab(MainTab.SPRINT) },
                                )
                                MainTab.SPRINT -> SprintScreen(
                                    state = state,
                                    onGenerateSprint = { vm.generateSprint() },
                                    onToggleMilestone = { vm.toggleMilestone(it) },
                                    onCopyGitCommand = { cmd ->
                                        clipboard.setText(AnnotatedString(cmd))
                                        scope.launch { snackbarHostState.showSnackbar("Copied Git setup command!") }
                                    },
                                    onGoToTwin = { vm.selectTab(MainTab.TWIN) },
                                    onGoToMarket = { vm.selectTab(MainTab.MARKET) },
                                    onGoToCareer = { vm.selectTab(MainTab.CAREER) },
                                )
                                MainTab.CAREER -> CareerScreen(
                                    state = state,
                                    onSynthesizeResume = { vm.synthesizeResume() },
                                    onCopyResume = { md ->
                                        clipboard.setText(AnnotatedString(md))
                                        scope.launch { snackbarHostState.showSnackbar("Copied Markdown ATS Resume!") }
                                    },
                                    onShareResume = { md ->
                                        val name = state.digitalTwin?.name ?: "Student"
                                        shareText("TwinCareer ATS Resume — $name", md)
                                    },
                                    onSaveResumeFile = {
                                        val slug = (state.digitalTwin?.name ?: "Student").replace(" ", "_")
                                        saveResumeLauncher.launch("Tailored_Resume_$slug.md")
                                    },
                                    onGenerateInterview = { vm.generateInterview() },
                                    onTogglePracticed = { vm.toggleQuestionPracticed(it) },
                                    onToggleTimer = { vm.togglePracticeTimer() },
                                    onResetTimer = { vm.resetPracticeTimer() },
                                    onGoToTwin = { vm.selectTab(MainTab.TWIN) },
                                )
                            }
                        }
                    }
                }

                // Busy Loading Overlay
                BusyOverlay(visible = state.isBusy, message = state.busyMessage)

                // Settings Bottom Sheet
                if (showSettingsSheet) {
                    SettingsBottomSheet(
                        currentUser = state.currentUser,
                        keepSignedIn = state.keepSignedIn,
                        config = state.aiConfig,
                        darkTheme = state.darkTheme,
                        hasTwin = state.digitalTwin != null,
                        onDismiss = { showSettingsSheet = false },
                        onToggleKeepSignedIn = { vm.setKeepSignedIn(it) },
                        onUpdateDisplayName = { vm.updateDisplayName(it) },
                        onChangePassword = { cur, next, conf -> vm.changePassword(cur, next, conf) },
                        onRotateRecoveryCode = { vm.regenerateRecoveryCode(it) },
                        onDeleteAccount = { vm.deleteAccountAndWipeVault(it) },
                        onUpdateConfig = { preset, key, url, model -> vm.updateAiConfig(preset, key, url, model) },
                        onToggleTheme = { vm.toggleDarkTheme() },
                        onShareTwinJson = {
                            state.digitalTwin?.let { twin ->
                                shareText("TwinCareer Digital Twin — ${twin.name}", SimpleJson.twinToJson(twin, pretty = true))
                            }
                        },
                        onReplayOnboarding = { vm.replayOnboarding() },
                        onResetState = { vm.resetAllState() },
                        onSignOut = { vm.signOutAndLockVault() },
                    )
                }

                // One-Time Vault Recovery Code Dialog
                state.issuedRecoveryCode?.let { recoveryCode ->
                    RecoveryCodeDialog(
                        code = recoveryCode,
                        onCopy = {
                            clipboard.setText(AnnotatedString(recoveryCode))
                            scope.launch { snackbarHostState.showSnackbar("Copied Vault Recovery Code!") }
                        },
                        onDismiss = { vm.dismissIssuedRecoveryCode() },
                    )
                }

                // Live JSON Inspector Sheet
                if (showJsonSheet && state.digitalTwin != null) {
                    val prettyJson = remember(state.digitalTwin) {
                        SimpleJson.twinToJson(state.digitalTwin!!, pretty = true)
                    }
                    JsonInspectorSheet(
                        jsonText = prettyJson,
                        onCopy = {
                            clipboard.setText(AnnotatedString(prettyJson))
                            scope.launch { snackbarHostState.showSnackbar("Copied Digital Twin JSON!") }
                        },
                        onShare = {
                            shareText("TwinCareer Digital Twin JSON", prettyJson)
                        },
                        onDismiss = { showJsonSheet = false },
                    )
                }
            }
        }
    }
}
