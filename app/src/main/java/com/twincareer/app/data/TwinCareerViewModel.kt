package com.twincareer.app.data

import android.app.Application
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TwinCareerUiState(
    val showOnboarding: Boolean = true,
    val currentUser: StudentAccount? = null,
    val googleAccounts: List<StudentAccount> = emptyList(),
    val authError: String? = null,
    val keepSignedIn: Boolean = true,
    val issuedRecoveryCode: String? = null,
    val darkTheme: Boolean = false,
    val activeTab: MainTab = MainTab.TWIN,
    val aiConfig: AiProviderConfig = AiProviderConfig(),
    val digitalTwin: DigitalTwin? = null,
    val extractedRawText: String = "",
    val cityFilter: String = "All",
    val selectedJobId: String = "job_2",
    val customJob: JobOpportunity = JobOpportunity(
        id = "custom",
        title = "Junior Software Engineer (Full-Stack)",
        company = "PakTech Ventures",
        city = "Islamabad",
        cityDisplay = "Islamabad / Hybrid",
        salaryPkr = "Market Competitive",
        workMode = "Hybrid",
        description = "Seeking an entry-level developer to build REST APIs with FastAPI and PostgreSQL, responsive React UIs, and Docker deployments.",
        requiredSkills = listOf("Python", "FastAPI", "React", "PostgreSQL", "Docker", "Git"),
        niceToHave = listOf("TypeScript", "CI/CD", "Unit Testing (pytest)"),
    ),
    val matchResult: MatchResult? = null,
    val baseMatchScoreBeforeSprint: Int? = null,
    val sprintRoadmap: SprintRoadmap? = null,
    val completedMilestoneIds: Set<String> = emptySet(),
    val sprintAcquiredSkills: Set<String> = emptySet(),
    val tailoredResumeMarkdown: String? = null,
    val interviewDrill: InterviewDrill? = null,
    val practicedQuestionKeys: Set<String> = emptySet(),
    val timerSecondsLeft: Int = 90,
    val timerRunning: Boolean = false,
    val isBusy: Boolean = false,
    val busyMessage: String = "",
    val lastPdfWarning: String? = null,
) {
    val activeJob: JobOpportunity
        get() = if (selectedJobId == "custom") {
            val skills = customJob.requiredSkills.ifEmpty {
                AiEngine.detectSkillsInText(customJob.description).ifEmpty { listOf("Python", "SQL", "Git", "REST APIs") }
            }
            customJob.copy(requiredSkills = skills)
        } else {
            CatalogData.localMarketCatalog.firstOrNull { it.id == selectedJobId }
                ?: CatalogData.localMarketCatalog[1]
        }

    val profileCompleteness: Int
        get() = AiEngine.calculateProfileCompleteness(digitalTwin)

    val matchBoostDelta: Int
        get() {
            val base = baseMatchScoreBeforeSprint ?: return 0
            val cur = matchResult?.matchScore ?: return 0
            return (cur - base).coerceAtLeast(0)
        }

    val allRoleRankings: List<RoleMatchRank>
        get() = digitalTwin?.let(AiEngine::evaluateAllRolesRanking) ?: emptyList()
}

class TwinCareerViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("twincareer_app_prefs_v1", Context.MODE_PRIVATE)
    private val authStore = StudentAuthStore(prefs.getString("auth_accounts_json", null))

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<TwinCareerUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var timerJob: Job? = null

    private fun vaultPrefix(account: StudentAccount?): String =
        account?.id ?: "guest_vault"

    private fun loadInitialState(): TwinCareerUiState {
        val seenOnboarding = prefs.getBoolean("seen_onboarding", false)
        val darkTheme = prefs.getBoolean("dark_theme", false)
        val keepSignedIn = prefs.getBoolean("keep_signed_in", true)
        val activeEmail = if (keepSignedIn) prefs.getString("active_user_email", null) else null
        val activeUser = activeEmail?.let { authStore.findByEmail(it) }

        val base = TwinCareerUiState(
            showOnboarding = !seenOnboarding,
            currentUser = activeUser,
            googleAccounts = authStore.listGoogleAccounts(),
            keepSignedIn = keepSignedIn,
            darkTheme = darkTheme,
        )
        return if (activeUser != null) loadVaultIntoState(base, activeUser) else base
    }

    private fun loadVaultIntoState(base: TwinCareerUiState, account: StudentAccount): TwinCareerUiState {
        val vp = vaultPrefix(account)
        val encryptedBlob = prefs.getString("${vp}_encrypted_vault", null)
        val decryptedJson = if (encryptedBlob != null && account.vaultSecretHex.length == 64) {
            AuthCrypto.decryptVault(encryptedBlob, account.vaultSecretHex)
        } else {
            null
        }
        val snapshot = decryptedJson?.let(SimpleJson::jsonToVault)

        if (snapshot != null) {
            return base.copy(
                currentUser = account,
                googleAccounts = authStore.listGoogleAccounts(),
                authError = null,
                activeTab = MainTab.TWIN,
                selectedJobId = snapshot.selectedJobId,
                customJob = snapshot.customJob ?: base.customJob,
                digitalTwin = snapshot.digitalTwin,
                extractedRawText = snapshot.extractedRawText,
                matchResult = snapshot.matchResult,
                baseMatchScoreBeforeSprint = snapshot.baseMatchScoreBeforeSprint,
                sprintRoadmap = snapshot.sprintRoadmap,
                completedMilestoneIds = snapshot.completedMilestoneIds,
                sprintAcquiredSkills = snapshot.sprintAcquiredSkills,
                tailoredResumeMarkdown = snapshot.tailoredResumeMarkdown,
                interviewDrill = snapshot.interviewDrill,
                practicedQuestionKeys = snapshot.practicedQuestionKeys,
                lastPdfWarning = null,
            )
        }

        // Seamless one-time migration from legacy v1.1.0 plaintext vault keys
        val selectedJob = prefs.getString("${vp}_selected_job_id", "job_2") ?: "job_2"
        val savedTwinJson = prefs.getString("${vp}_digital_twin_json", null)
        val savedTwin = savedTwinJson?.let { SimpleJson.parseSafeObject(it)?.let(SimpleJson::valToTwin) }
        val savedResume = prefs.getString("${vp}_tailored_resume", null)
        val acquiredCsv = prefs.getString("${vp}_sprint_acquired", "") ?: ""
        val acquired = acquiredCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

        return base.copy(
            currentUser = account,
            googleAccounts = authStore.listGoogleAccounts(),
            authError = null,
            activeTab = MainTab.TWIN,
            selectedJobId = selectedJob,
            digitalTwin = savedTwin,
            extractedRawText = "",
            matchResult = null,
            baseMatchScoreBeforeSprint = null,
            sprintRoadmap = null,
            completedMilestoneIds = emptySet(),
            sprintAcquiredSkills = acquired,
            tailoredResumeMarkdown = savedResume,
            interviewDrill = null,
            practicedQuestionKeys = emptySet(),
            lastPdfWarning = null,
        )
    }

    private fun persistCore() {
        val s = _uiState.value
        val editor = prefs.edit()
            .putBoolean("seen_onboarding", !s.showOnboarding)
            .putBoolean("dark_theme", s.darkTheme)
            .putBoolean("keep_signed_in", s.keepSignedIn)
            .putString("auth_accounts_json", authStore.toJson())
            .putString("active_user_email", if (s.keepSignedIn) s.currentUser?.email else null)

        val user = s.currentUser
        if (user != null) {
            val vp = vaultPrefix(user)
            val snapshot = StudentVaultSnapshot(
                selectedJobId = s.selectedJobId,
                customJob = s.customJob,
                digitalTwin = s.digitalTwin,
                extractedRawText = s.extractedRawText,
                matchResult = s.matchResult,
                baseMatchScoreBeforeSprint = s.baseMatchScoreBeforeSprint,
                sprintRoadmap = s.sprintRoadmap,
                completedMilestoneIds = s.completedMilestoneIds,
                sprintAcquiredSkills = s.sprintAcquiredSkills,
                tailoredResumeMarkdown = s.tailoredResumeMarkdown,
                interviewDrill = s.interviewDrill,
                practicedQuestionKeys = s.practicedQuestionKeys,
            )
            val rawJson = SimpleJson.vaultToJson(snapshot)
            val payload = if (user.vaultSecretHex.length == 64) {
                AuthCrypto.encryptVault(rawJson, user.vaultSecretHex)
            } else {
                rawJson
            }
            editor
                .putString("${vp}_encrypted_vault", payload)
                // Remove legacy plaintext keys so sensitive student data never rests unencrypted
                .remove("${vp}_selected_job_id")
                .remove("${vp}_digital_twin_json")
                .remove("${vp}_tailored_resume")
                .remove("${vp}_sprint_acquired")
        }
        editor.apply()
    }

    private fun emitToast(msg: String) {
        _messages.tryEmit(msg)
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun dismissIssuedRecoveryCode() {
        _uiState.update { it.copy(issuedRecoveryCode = null) }
    }

    fun setKeepSignedIn(enabled: Boolean) {
        _uiState.update { it.copy(keepSignedIn = enabled) }
        persistCore()
    }

    fun signInWithEmail(email: String, password: String, keepSignedIn: Boolean = _uiState.value.keepSignedIn) {
        val outcome = authStore.signInWithEmail(email, password)
        if (!outcome.ok || outcome.account == null) {
            _uiState.update { it.copy(authError = outcome.error ?: "Sign-in failed.") }
            persistCore()
            return
        }
        val account = outcome.account
        _uiState.update { loadVaultIntoState(it.copy(keepSignedIn = keepSignedIn), account) }
        persistCore()
        emitToast("Welcome back, ${account.fullName}! Your AES-256-GCM vault is unlocked.")
    }

    fun registerWithEmail(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        keepSignedIn: Boolean = _uiState.value.keepSignedIn,
    ) {
        val outcome = authStore.registerWithEmail(fullName, email, password, confirmPassword)
        if (!outcome.ok || outcome.account == null) {
            _uiState.update { it.copy(authError = outcome.error ?: "Could not create account.") }
            return
        }
        val account = outcome.account
        _uiState.update {
            loadVaultIntoState(it.copy(keepSignedIn = keepSignedIn), account).copy(
                issuedRecoveryCode = outcome.recoveryCode,
            )
        }
        persistCore()
        emitToast("Encrypted AES-256-GCM vault created for ${account.fullName}!")
    }

    fun signInWithGoogle(fullName: String, email: String, keepSignedIn: Boolean = _uiState.value.keepSignedIn) {
        val outcome = authStore.signInWithGoogle(fullName, email)
        if (!outcome.ok || outcome.account == null) {
            _uiState.update { it.copy(authError = outcome.error ?: "Google Sign-In failed.") }
            return
        }
        val account = outcome.account
        _uiState.update { loadVaultIntoState(it.copy(keepSignedIn = keepSignedIn), account) }
        persistCore()
        emitToast("Signed in via Google as ${account.fullName} (${account.email}).")
    }

    fun resetPasswordWithRecoveryCode(
        email: String,
        recoveryCode: String,
        newPassword: String,
        confirmPassword: String,
    ): String? {
        val outcome = authStore.resetPasswordWithRecoveryCode(email, recoveryCode, newPassword, confirmPassword)
        if (!outcome.ok || outcome.account == null) {
            return outcome.error ?: "Password reset failed."
        }
        val account = outcome.account
        _uiState.update {
            loadVaultIntoState(it, account).copy(issuedRecoveryCode = outcome.recoveryCode)
        }
        persistCore()
        emitToast("Password reset! Your encrypted vault is unlocked.")
        return null
    }

    fun updateDisplayName(newName: String): String? {
        val email = _uiState.value.currentUser?.email ?: return "Not signed in."
        val outcome = authStore.updateDisplayName(email, newName)
        if (!outcome.ok || outcome.account == null) return outcome.error ?: "Update failed."
        _uiState.update { it.copy(currentUser = outcome.account) }
        persistCore()
        emitToast("Updated display name to ${outcome.account.fullName}!")
        return null
    }

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String): String? {
        val email = _uiState.value.currentUser?.email ?: return "Not signed in."
        val outcome = authStore.changePassword(email, currentPassword, newPassword, confirmPassword)
        if (!outcome.ok) return outcome.error ?: "Could not update password."
        persistCore()
        emitToast("Password re-hashed and updated safely!")
        return null
    }

    fun regenerateRecoveryCode(currentPassword: String): String? {
        val email = _uiState.value.currentUser?.email ?: return "Not signed in."
        val outcome = authStore.regenerateRecoveryCode(email, currentPassword)
        if (!outcome.ok) return outcome.error ?: "Could not rotate recovery code."
        _uiState.update { it.copy(issuedRecoveryCode = outcome.recoveryCode) }
        persistCore()
        emitToast("New Vault Recovery Code issued!")
        return null
    }

    fun deleteAccountAndWipeVault(verificationInput: String): String? {
        val user = _uiState.value.currentUser ?: return "Not signed in."
        val outcome = authStore.deleteAccount(user.email, verificationInput)
        if (!outcome.ok) return outcome.error ?: "Account deletion cancelled."

        val vp = vaultPrefix(user)
        timerJob?.cancel()
        val keepDark = _uiState.value.darkTheme
        val keepConfig = _uiState.value.aiConfig
        prefs.edit()
            .remove("active_user_email")
            .remove("${vp}_encrypted_vault")
            .remove("${vp}_selected_job_id")
            .remove("${vp}_digital_twin_json")
            .remove("${vp}_tailored_resume")
            .remove("${vp}_sprint_acquired")
            .putString("auth_accounts_json", authStore.toJson())
            .apply()

        _uiState.value = TwinCareerUiState(
            showOnboarding = false,
            currentUser = null,
            googleAccounts = authStore.listGoogleAccounts(),
            darkTheme = keepDark,
            aiConfig = keepConfig,
        )
        emitToast("Account deleted & encrypted student vault permanently wiped.")
        return null
    }

    fun signOutAndLockVault() {
        persistCore()
        timerJob?.cancel()
        val keepDark = _uiState.value.darkTheme
        val keepConfig = _uiState.value.aiConfig
        val keepSignedInPref = _uiState.value.keepSignedIn
        prefs.edit().remove("active_user_email").apply()
        _uiState.value = TwinCareerUiState(
            showOnboarding = false,
            currentUser = null,
            googleAccounts = authStore.listGoogleAccounts(),
            keepSignedIn = keepSignedInPref,
            darkTheme = keepDark,
            aiConfig = keepConfig,
        )
        emitToast("Encrypted vault locked & signed out safely.")
    }

    fun completeOnboarding(loadDemoImmediately: Boolean = false) {
        _uiState.update { it.copy(showOnboarding = false) }
        if (loadDemoImmediately && _uiState.value.currentUser == null) {
            // Sign into default Google demo account so the quick-start remains protected in a personal vault
            val outcome = authStore.signInWithGoogle("Hamza Tariq", "hamza.tariq@gmail.com")
            if (outcome.ok && outcome.account != null) {
                _uiState.update { loadVaultIntoState(it, outcome.account) }
            }
        }
        persistCore()
        if (loadDemoImmediately) {
            loadDemoProfile(primary = true)
        }
    }

    fun replayOnboarding() {
        _uiState.update { it.copy(showOnboarding = true) }
    }

    fun toggleDarkTheme() {
        _uiState.update { it.copy(darkTheme = !it.darkTheme) }
        persistCore()
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updateAiConfig(preset: AiProviderPreset? = null, apiKey: String? = null, baseUrl: String? = null, model: String? = null) {
        _uiState.update { s ->
            val cur = s.aiConfig
            val updated = if (preset != null && preset != cur.preset) {
                cur.copy(preset = preset, baseUrl = preset.defaultBaseUrl, model = preset.defaultModel)
            } else {
                cur.copy(
                    apiKey = apiKey ?: cur.apiKey,
                    baseUrl = baseUrl ?: cur.baseUrl,
                    model = model ?: cur.model,
                )
            }
            s.copy(aiConfig = updated)
        }
    }

    // =========================================================================
    // TAB 1: DIGITAL TWIN INGESTION
    // =========================================================================
    fun loadDemoProfile(primary: Boolean) {
        val rawText = if (primary) CatalogData.demoPrimaryRawText else CatalogData.demoSecondaryRawText
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Synthesizing Digital Twin...", lastPdfWarning = null) }
            val result = AiEngine.extractDigitalTwin(rawText, _uiState.value.aiConfig)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    busyMessage = "",
                    digitalTwin = result.data,
                    extractedRawText = rawText,
                    matchResult = null,
                    baseMatchScoreBeforeSprint = null,
                    sprintRoadmap = null,
                    completedMilestoneIds = emptySet(),
                    sprintAcquiredSkills = emptySet(),
                    tailoredResumeMarkdown = null,
                    interviewDrill = null,
                    practicedQuestionKeys = emptySet(),
                )
            }
            persistCore()
            emitToast("Loaded Digital Twin for ${result.data.name} (${result.data.institution})")
            result.notice?.let { emitToast(it) }
        }
    }

    fun ingestDocumentUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Extracting PDF text...", lastPdfWarning = null) }
            val (fileName, bytes) = withContext(Dispatchers.IO) {
                val cr = getApplication<Application>().contentResolver
                var name = "transcript.pdf"
                cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) name = c.getString(idx) ?: name
                    }
                }
                val data = cr.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                name to data
            }

            val extraction = withContext(Dispatchers.Default) {
                PdfTextExtractor.extractFromBytes(bytes, fileName)
            }
            if (!extraction.ok) {
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        busyMessage = "",
                        lastPdfWarning = extraction.warning ?: "Unable to extract text from $fileName",
                    )
                }
                emitToast(extraction.warning ?: "Could not extract text from PDF")
                return@launch
            }

            _uiState.update { it.copy(busyMessage = "Building Digital Twin...") }
            val result = AiEngine.extractDigitalTwin(extraction.text, _uiState.value.aiConfig)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    busyMessage = "",
                    digitalTwin = result.data,
                    extractedRawText = extraction.text,
                    lastPdfWarning = null,
                    matchResult = null,
                    baseMatchScoreBeforeSprint = null,
                    sprintRoadmap = null,
                    completedMilestoneIds = emptySet(),
                    sprintAcquiredSkills = emptySet(),
                    tailoredResumeMarkdown = null,
                    interviewDrill = null,
                )
            }
            persistCore()
            emitToast("Parsed ${extraction.pageCount} page(s) from \"$fileName\"!")
            result.notice?.let { emitToast(it) }
        }
    }

    fun ingestPastedText(rawText: String) {
        val clean = rawText.trim()
        if (clean.length < 20) {
            emitToast("Please paste at least a few lines of coursework or skills.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Parsing transcript text...", lastPdfWarning = null) }
            val result = AiEngine.extractDigitalTwin(clean, _uiState.value.aiConfig)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    busyMessage = "",
                    digitalTwin = result.data,
                    extractedRawText = clean,
                    matchResult = null,
                    baseMatchScoreBeforeSprint = null,
                    sprintRoadmap = null,
                    completedMilestoneIds = emptySet(),
                    sprintAcquiredSkills = emptySet(),
                    tailoredResumeMarkdown = null,
                    interviewDrill = null,
                )
            }
            persistCore()
            emitToast("Built Digital Twin for ${result.data.name}!")
            result.notice?.let { emitToast(it) }
        }
    }

    fun addManualSkill(rawInput: String) {
        val twin = _uiState.value.digitalTwin ?: return
        val newSkills = rawInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (newSkills.isEmpty()) return

        val current = twin.coreCompetencies.toMutableList()
        var added = 0
        for (s in newSkills) {
            if (current.none { it.equals(s, ignoreCase = true) }) {
                current.add(s)
                added++
            }
        }
        if (added == 0) {
            emitToast("Skill already exists in your Digital Twin.")
            return
        }
        val updatedTwin = twin.copy(coreCompetencies = current)
        _uiState.update { s ->
            val updatedMatch = s.matchResult?.let { old ->
                val recalc = AiEngine.buildHeuristicMatch(updatedTwin, s.activeJob)
                old.copy(
                    matchScore = recalc.matchScore,
                    matchedSkills = recalc.matchedSkills,
                    missingSkills = recalc.missingSkills,
                    matchVerdict = recalc.matchVerdict,
                )
            }
            s.copy(digitalTwin = updatedTwin, matchResult = updatedMatch)
        }
        persistCore()
        emitToast("Added $added verified skill(s) to Digital Twin!")
    }

    fun removeSkill(skill: String) {
        val twin = _uiState.value.digitalTwin ?: return
        val updatedTwin = twin.copy(coreCompetencies = twin.coreCompetencies.filterNot { it == skill })
        _uiState.update { s ->
            val updatedMatch = s.matchResult?.let { old ->
                val recalc = AiEngine.buildHeuristicMatch(updatedTwin, s.activeJob)
                old.copy(
                    matchScore = recalc.matchScore,
                    matchedSkills = recalc.matchedSkills,
                    missingSkills = recalc.missingSkills,
                    matchVerdict = recalc.matchVerdict,
                )
            }
            s.copy(
                digitalTwin = updatedTwin,
                sprintAcquiredSkills = s.sprintAcquiredSkills - skill,
                matchResult = updatedMatch,
            )
        }
        persistCore()
        emitToast("Removed \"$skill\" from Digital Twin.")
    }

    fun updateTwinProfile(
        name: String,
        institution: String,
        degree: String,
        gpa: String,
        experienceLevel: String,
        strengthsSummary: String,
    ) {
        val twin = _uiState.value.digitalTwin ?: return
        val updated = twin.copy(
            name = name.trim().ifEmpty { twin.name },
            institution = institution.trim().ifEmpty { twin.institution },
            degree = degree.trim().ifEmpty { twin.degree },
            gpa = gpa.trim().ifEmpty { twin.gpa },
            experienceLevel = experienceLevel.trim().ifEmpty { twin.experienceLevel },
            strengthsSummary = strengthsSummary.trim().ifEmpty { twin.strengthsSummary },
        )
        _uiState.update { it.copy(digitalTwin = updated) }
        persistCore()
        emitToast("Digital Twin profile updated & encrypted in vault!")
    }

    // =========================================================================
    // TAB 2: MARKET MATCHER
    // =========================================================================
    fun setCityFilter(city: String) {
        _uiState.update { s ->
            val nextJobId = if (city == "Custom") {
                "custom"
            } else {
                val filtered = CatalogData.localMarketCatalog.filter { city == "All" || it.city.equals(city, ignoreCase = true) }
                if (filtered.any { it.id == s.selectedJobId }) s.selectedJobId else (filtered.firstOrNull()?.id ?: s.selectedJobId)
            }
            if (nextJobId != s.selectedJobId) {
                s.copy(
                    cityFilter = city,
                    selectedJobId = nextJobId,
                    matchResult = null,
                    baseMatchScoreBeforeSprint = null,
                    sprintRoadmap = null,
                    completedMilestoneIds = emptySet(),
                    tailoredResumeMarkdown = null,
                    interviewDrill = null,
                )
            } else {
                s.copy(cityFilter = city)
            }
        }
        persistCore()
    }

    fun selectJob(jobId: String) {
        _uiState.update { s ->
            if (jobId != s.selectedJobId) {
                s.copy(
                    selectedJobId = jobId,
                    matchResult = null,
                    baseMatchScoreBeforeSprint = null,
                    sprintRoadmap = null,
                    completedMilestoneIds = emptySet(),
                    tailoredResumeMarkdown = null,
                    interviewDrill = null,
                )
            } else {
                s
            }
        }
        persistCore()
    }

    fun updateCustomJob(title: String, company: String, city: String, skillsCsv: String, description: String) {
        val skills = skillsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        _uiState.update { s ->
            s.copy(
                selectedJobId = "custom",
                customJob = s.customJob.copy(
                    title = title,
                    company = company,
                    city = city.substringBefore("/").trim().ifEmpty { "Islamabad" },
                    cityDisplay = city.ifEmpty { "Islamabad / Hybrid" },
                    requiredSkills = skills,
                    description = description,
                ),
            )
        }
        persistCore()
    }

    fun runSemanticMatch() {
        val twin = _uiState.value.digitalTwin
        if (twin == null) {
            emitToast("Load or upload a Student Digital Twin first!")
            selectTab(MainTab.TWIN)
            return
        }
        val job = _uiState.value.activeJob
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Running AI Semantic Matcher...") }
            val result = AiEngine.evaluateSemanticMatch(twin, job, _uiState.value.aiConfig)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    busyMessage = "",
                    matchResult = result.data,
                    baseMatchScoreBeforeSprint = result.data.matchScore,
                    sprintRoadmap = null,
                    completedMilestoneIds = emptySet(),
                    tailoredResumeMarkdown = null,
                    interviewDrill = null,
                )
            }
            persistCore()
            emitToast("Match Index: ${result.data.matchScore}% for ${job.title}")
            result.notice?.let { emitToast(it) }
        }
    }

    // =========================================================================
    // TAB 3: 7-DAY SPRINT & LIVE TWIN EVOLUTION
    // =========================================================================
    fun generateSprint() {
        val s = _uiState.value
        val twin = s.digitalTwin
        val match = s.matchResult
        if (twin == null || match == null) {
            emitToast("Run Market Match first to target your exact missing gaps.")
            return
        }
        val job = s.activeJob
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Architecting 7-Day Micro-Sprint...") }
            val result = AiEngine.generateSprintRoadmap(twin, job, match.missingSkills, s.aiConfig)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    busyMessage = "",
                    sprintRoadmap = result.data,
                    completedMilestoneIds = emptySet(),
                )
            }
            persistCore()
            emitToast("7-Day Micro-Sprint ready! Check off milestones to evolve your Twin.")
            result.notice?.let { emitToast(it) }
        }
    }

    fun toggleMilestone(milestoneId: String) {
        val s = _uiState.value
        val twin = s.digitalTwin ?: return
        val roadmap = s.sprintRoadmap ?: return
        val milestone = roadmap.dailyPlan.firstOrNull { it.id == milestoneId } ?: return
        val nowChecked = milestoneId !in s.completedMilestoneIds
        val skill = milestone.keySkill.trim()

        val updatedCompleted = if (nowChecked) s.completedMilestoneIds + milestoneId else s.completedMilestoneIds - milestoneId
        val updatedSkills = twin.coreCompetencies.toMutableList()
        val updatedAcquired = s.sprintAcquiredSkills.toMutableSet()

        if (nowChecked) {
            if (skill.isNotEmpty() && updatedSkills.none { it.equals(skill, ignoreCase = true) }) {
                updatedSkills.add(skill)
                updatedAcquired.add(skill)
            }
        } else {
            val stillGranted = roadmap.dailyPlan.any {
                it.id != milestoneId && it.id in updatedCompleted && it.keySkill.equals(skill, ignoreCase = true)
            }
            if (skill.isNotEmpty() && skill in updatedAcquired && !stillGranted) {
                updatedAcquired.remove(skill)
                updatedSkills.removeAll { it.equals(skill, ignoreCase = true) }
            }
        }

        val updatedTwin = twin.copy(coreCompetencies = updatedSkills)
        val prevScore = s.matchResult?.matchScore ?: 0
        val updatedMatch = s.matchResult?.let { old ->
            val recalc = AiEngine.buildHeuristicMatch(updatedTwin, s.activeJob)
            old.copy(
                matchScore = recalc.matchScore,
                matchedSkills = recalc.matchedSkills,
                missingSkills = recalc.missingSkills,
                matchVerdict = recalc.matchVerdict,
            )
        }

        _uiState.update {
            it.copy(
                digitalTwin = updatedTwin,
                completedMilestoneIds = updatedCompleted,
                sprintAcquiredSkills = updatedAcquired,
                matchResult = updatedMatch,
            )
        }
        persistCore()

        val newScore = updatedMatch?.matchScore ?: prevScore
        if (nowChecked) {
            emitToast("Mastered $skill! Match Index boosted $prevScore% → $newScore%")
        } else {
            emitToast("Unchecked milestone — Twin & Match Index recalculated ($newScore%)")
        }
    }

    // =========================================================================
    // TAB 4: ATS CV TAILOR & INTERVIEW DRILL + PRACTICE TIMER
    // =========================================================================
    fun synthesizeResume() {
        val s = _uiState.value
        val twin = s.digitalTwin ?: run {
            emitToast("Initialize your Digital Twin first!")
            selectTab(MainTab.TWIN)
            return
        }
        val job = s.activeJob
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Synthesizing Google X-Y-Z ATS Resume...") }
            val result = AiEngine.synthesizeTailoredResume(twin, job, s.sprintAcquiredSkills.toList(), s.aiConfig)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    busyMessage = "",
                    tailoredResumeMarkdown = result.data,
                )
            }
            persistCore()
            emitToast("Tailored ATS Resume synthesized with X-Y-Z metrics!")
            result.notice?.let { emitToast(it) }
        }
    }

    fun generateInterview() {
        val s = _uiState.value
        val twin = s.digitalTwin ?: run {
            emitToast("Initialize your Digital Twin first!")
            selectTab(MainTab.TWIN)
            return
        }
        val job = s.activeJob
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, busyMessage = "Generating 3 Behavioral + 3 Technical Questions...") }
            val result = AiEngine.generateMockInterview(twin, job, s.aiConfig)
            _uiState.update {
                it.copy(
                    isBusy = false,
                    busyMessage = "",
                    interviewDrill = result.data,
                    practicedQuestionKeys = emptySet(),
                )
            }
            persistCore()
            emitToast("Mock Interview Drill ready (6 tailored questions)!")
            result.notice?.let { emitToast(it) }
        }
    }

    fun toggleQuestionPracticed(key: String) {
        _uiState.update { s ->
            val next = if (key in s.practicedQuestionKeys) s.practicedQuestionKeys - key else s.practicedQuestionKeys + key
            s.copy(practicedQuestionKeys = next)
        }
        persistCore()
    }

    fun togglePracticeTimer() {
        if (_uiState.value.timerRunning) {
            timerJob?.cancel()
            _uiState.update { it.copy(timerRunning = false) }
        } else {
            if (_uiState.value.timerSecondsLeft <= 0) {
                _uiState.update { it.copy(timerSecondsLeft = 90) }
            }
            _uiState.update { it.copy(timerRunning = true) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_uiState.value.timerSecondsLeft > 0) {
                    delay(1000L)
                    _uiState.update { it.copy(timerSecondsLeft = (it.timerSecondsLeft - 1).coerceAtLeast(0)) }
                }
                _uiState.update { it.copy(timerRunning = false) }
                emitToast("90s STAR Answer Timer Complete!")
            }
        }
    }

    fun resetPracticeTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(timerRunning = false, timerSecondsLeft = 90) }
    }

    fun exportResumeToUri(uri: Uri) {
        val md = _uiState.value.tailoredResumeMarkdown ?: return
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(md.toByteArray(Charsets.UTF_8))
                    }
                    true
                } catch (_: Exception) {
                    false
                }
            }
            emitToast(if (ok) "Saved Tailored_Resume.md to device!" else "Failed to save resume file.")
        }
    }

    fun resetAllState() {
        timerJob?.cancel()
        val keepDark = _uiState.value.darkTheme
        val keepConfig = _uiState.value.aiConfig
        val keepUser = _uiState.value.currentUser
        _uiState.value = TwinCareerUiState(
            showOnboarding = false,
            currentUser = keepUser,
            googleAccounts = authStore.listGoogleAccounts(),
            darkTheme = keepDark,
            aiConfig = keepConfig,
        )
        persistCore()
        emitToast("Your student vault data has been reset cleanly.")
    }
}
