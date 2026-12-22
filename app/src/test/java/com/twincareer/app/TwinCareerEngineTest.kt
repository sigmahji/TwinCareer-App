package com.twincareer.app

import com.twincareer.app.data.AiEngine
import com.twincareer.app.data.AuthCrypto
import com.twincareer.app.data.AuthProvider
import com.twincareer.app.data.CatalogData
import com.twincareer.app.data.PdfTextExtractor
import com.twincareer.app.data.SimpleJson
import com.twincareer.app.data.StudentAuthStore
import com.twincareer.app.data.StudentVaultSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.Deflater

class TwinCareerEngineTest {

    private fun buildCompressedSamplePdf(lines: List<String>): ByteArray {
        val textOps = buildString {
            appendLine("BT")
            appendLine("/F1 11 Tf")
            appendLine("50 750 Td")
            appendLine("16 TL")
            lines.forEachIndexed { idx, line ->
                val escaped = line.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
                if (idx == 0) appendLine("($escaped) Tj") else appendLine("T* ($escaped) Tj")
            }
            append("ET")
        }
        val rawBytes = textOps.toByteArray(StandardCharsets.ISO_8859_1)
        val deflater = Deflater()
        deflater.setInput(rawBytes)
        deflater.finish()
        val compOut = ByteArrayOutputStream()
        val buf = ByteArray(1024)
        while (!deflater.finished()) {
            val n = deflater.deflate(buf)
            compOut.write(buf, 0, n)
        }
        deflater.end()
        val compressed = compOut.toByteArray()

        val out = ByteArrayOutputStream()
        out.write("%PDF-1.4\n".toByteArray(StandardCharsets.ISO_8859_1))
        out.write("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n".toByteArray(StandardCharsets.ISO_8859_1))
        out.write("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n".toByteArray(StandardCharsets.ISO_8859_1))
        out.write("3 0 obj\n<< /Type /Page /Parent 2 0 R /Contents 4 0 R >>\nendobj\n".toByteArray(StandardCharsets.ISO_8859_1))
        out.write("4 0 obj\n<< /Length ${compressed.size} /Filter /FlateDecode >>\nstream\n".toByteArray(StandardCharsets.ISO_8859_1))
        out.write(compressed)
        out.write("\nendstream\nendobj\n%%EOF\n".toByteArray(StandardCharsets.ISO_8859_1))
        return out.toByteArray()
    }

    @Test
    fun pdfExtractor_parsesRealFlateDecodeTranscript() {
        val pdfBytes = buildCompressedSamplePdf(
            listOf(
                "COMSATS UNIVERSITY ISLAMABAD - ACADEMIC TRANSCRIPT",
                "Candidate Name: Bilal Ahmed",
                "Degree Program: BS Software Engineering (8th Semester)",
                "CGPA: 3.55 / 4.00",
                "CS201 Object Oriented Programming (Grade: A)",
                "CS301 Database Systems (Grade: A)",
                "Technical Skills: Python, Java, React, SQL, Git",
            )
        )
        val res = PdfTextExtractor.extractFromBytes(pdfBytes, "bilal_transcript.pdf")
        assertTrue(res.ok)
        assertEquals(1, res.pageCount)
        assertTrue(res.text.contains("Bilal Ahmed"))
        assertTrue(res.text.contains("3.55"))

        val twin = AiEngine.buildHeuristicTwin(res.text)
        assertEquals("Bilal Ahmed", twin.name)
        assertEquals("COMSATS UNIVERSITY ISLAMABAD", twin.institution)
        assertTrue(twin.gpa.contains("3.55"))
        assertTrue(twin.coreCompetencies.contains("Python"))
        assertTrue(twin.coreCompetencies.contains("React"))
    }

    @Test
    fun pdfExtractor_rejectsEmptyAndCorruptedGracefully() {
        val empty = PdfTextExtractor.extractFromBytes(ByteArray(0), "empty.pdf")
        assertFalse(empty.ok)
        assertNotNull(empty.warning)

        val bad = PdfTextExtractor.extractFromBytes("NOT A PDF".toByteArray(), "bad.pdf")
        assertFalse(bad.ok)
        assertTrue(bad.warning!!.contains("%PDF-"))
    }

    @Test
    fun simpleJson_roundTripsTwinAndStripsMarkdownFences() {
        val json = SimpleJson.twinToJson(CatalogData.demoPrimaryTwin, pretty = true)
        val parsed = SimpleJson.parseSafeObject("```json\n$json\n```")
        assertNotNull(parsed)
        val restored = SimpleJson.valToTwin(parsed!!)
        assertEquals(CatalogData.demoPrimaryTwin.name, restored.name)
        assertEquals(CatalogData.demoPrimaryTwin.coreCompetencies, restored.coreCompetencies)
        assertNull(SimpleJson.parseSafeObject("invalid { json"))
    }

    @Test
    fun semanticMatcher_evaluatesAllSixPakistaniRolesAndRanksBestFit() {
        assertEquals(6, CatalogData.localMarketCatalog.size)
        val twin = CatalogData.demoPrimaryTwin
        for (job in CatalogData.localMarketCatalog) {
            val match = AiEngine.buildHeuristicMatch(twin, job)
            assertTrue(match.matchScore in 22..98)
            assertEquals(job.requiredSkills.size, match.matchedSkills.size + match.missingSkills.size)
        }
        val rankings = AiEngine.evaluateAllRolesRanking(twin)
        assertEquals(6, rankings.size)
        assertTrue(rankings.first().matchScore >= rankings.last().matchScore)
    }

    @Test
    fun sprintGenerator_boostsMatchWhenSkillsAcquired() {
        val twin = CatalogData.demoPrimaryTwin
        val job = CatalogData.localMarketCatalog[1] // Python Backend
        val initialMatch = AiEngine.buildHeuristicMatch(twin, job)
        assertTrue(initialMatch.missingSkills.isNotEmpty())

        val sprint = AiEngine.buildHeuristicSprint(twin, job, initialMatch.missingSkills)
        assertEquals(4, sprint.dailyPlan.size)
        assertTrue(sprint.microProject.title.isNotBlank())

        val boostedTwin = twin.copy(
            coreCompetencies = twin.coreCompetencies + sprint.dailyPlan.take(2).map { it.keySkill }
        )
        val boostedMatch = AiEngine.buildHeuristicMatch(boostedTwin, job)
        assertTrue(boostedMatch.matchScore > initialMatch.matchScore)
        assertTrue(boostedMatch.missingSkills.size < initialMatch.missingSkills.size)
    }

    @Test
    fun resumeTailor_usesGoogleXyzAndPrioritizesSprintSkills() {
        val twin = CatalogData.demoPrimaryTwin
        val job = CatalogData.localMarketCatalog[1]
        val md = AiEngine.buildHeuristicResume(twin, job, listOf("FastAPI", "Docker"))
        assertTrue(md.contains("HAMZA TARIQ"))
        assertTrue(md.contains("Accomplished "))
        assertTrue(md.contains("FastAPI"))
        assertTrue(md.contains("Docker"))
        assertTrue(md.contains("PROFESSIONAL SUMMARY"))
    }

    @Test
    fun interviewDrill_generatesAccurateDomainStacks() {
        val twin = CatalogData.demoPrimaryTwin
        for (job in CatalogData.localMarketCatalog) {
            val drill = AiEngine.buildHeuristicInterview(twin, job)
            assertEquals(3, drill.behavioralQuestions.size)
            assertEquals(3, drill.technicalQuestions.size)
        }
        val backendDrill = AiEngine.buildHeuristicInterview(twin, CatalogData.localMarketCatalog[1])
        assertEquals("FastAPI", backendDrill.technicalQuestions[0].stackFocus)
        assertEquals("PostgreSQL", backendDrill.technicalQuestions[1].stackFocus)
        assertEquals("Docker", backendDrill.technicalQuestions[2].stackFocus)

        val devopsDrill = AiEngine.buildHeuristicInterview(twin, CatalogData.localMarketCatalog[4])
        assertEquals("Docker Security", devopsDrill.technicalQuestions[0].stackFocus)
        val flutterDrill = AiEngine.buildHeuristicInterview(twin, CatalogData.localMarketCatalog[5])
        assertEquals("Flutter Rendering", flutterDrill.technicalQuestions[0].stackFocus)
    }

    @Test
    fun studentAuthStore_enforcesAesGcmVaultEncryptionTakeoverBlockLockoutAndRecovery() {
        val store = StudentAuthStore()

        // 1. Validation & PBKDF2 registration with Vault Recovery Code
        assertFalse(store.registerWithEmail("Ali", "not-an-email", "secret123", "secret123").ok)
        assertFalse(store.registerWithEmail("Ali", "ali@nu.edu.pk", "secret123", "different").ok)

        val reg = store.registerWithEmail("Ali Raza", "ali@nu.edu.pk", "StrongPass99", "StrongPass99")
        assertTrue(reg.ok)
        val aliAcc = requireNotNull(reg.account)
        val initialRecoveryCode = requireNotNull(reg.recoveryCode)
        assertEquals(AuthProvider.EMAIL, aliAcc.provider)
        assertTrue(initialRecoveryCode.startsWith("TC-"))
        assertEquals(64, aliAcc.vaultSecretHex.length)

        // 2. Plaintext password and recovery code must NEVER be persisted
        val serialized = store.toJson()
        assertFalse(serialized.contains("StrongPass99"))
        assertFalse(serialized.contains(initialRecoveryCode))

        // 3. Google Sign-In must NOT bypass Email+Password protection (account takeover check)
        val restored = StudentAuthStore(serialized)
        val takeoverAttempt = restored.signInWithGoogle("Attacker", "ali@nu.edu.pk")
        assertFalse(takeoverAttempt.ok)

        // 4. Brute-force lockout after 5 wrong attempts
        val baseTime = 1_700_000_000_000L
        repeat(4) {
            val fail = restored.signInWithEmail("ali@nu.edu.pk", "WrongPass", nowMs = baseTime)
            assertFalse(fail.ok)
            assertFalse(fail.locked)
        }
        val fifthFail = restored.signInWithEmail("ali@nu.edu.pk", "WrongPass", nowMs = baseTime)
        assertFalse(fifthFail.ok)
        assertTrue(fifthFail.locked)
        // Even correct password is blocked while cooldown is active
        assertFalse(restored.signInWithEmail("ali@nu.edu.pk", "StrongPass99", nowMs = baseTime + 5_000L).ok)
        // After 30s cooldown, valid password unlocks cleanly
        val afterCooldown = restored.signInWithEmail("ALI@NU.EDU.PK", "StrongPass99", nowMs = baseTime + 35_000L)
        assertTrue(afterCooldown.ok)
        val unlockedAcc = requireNotNull(afterCooldown.account)
        assertEquals("Ali Raza", unlockedAcc.fullName)

        // 5. AES-256-GCM full StudentVaultSnapshot encryption + tamper & wrong-key rejection
        val sampleMatch = AiEngine.buildHeuristicMatch(CatalogData.demoPrimaryTwin, CatalogData.localMarketCatalog[1])
        val sampleSprint = AiEngine.buildHeuristicSprint(CatalogData.demoPrimaryTwin, CatalogData.localMarketCatalog[1], sampleMatch.missingSkills)
        val sampleInterview = AiEngine.buildHeuristicInterview(CatalogData.demoPrimaryTwin, CatalogData.localMarketCatalog[1])
        val snapshot = StudentVaultSnapshot(
            selectedJobId = "job_2",
            digitalTwin = CatalogData.demoPrimaryTwin,
            extractedRawText = "FAST-NUCES Official Transcript",
            matchResult = sampleMatch,
            baseMatchScoreBeforeSprint = sampleMatch.matchScore,
            sprintRoadmap = sampleSprint,
            completedMilestoneIds = setOf(sampleSprint.dailyPlan.first().id),
            sprintAcquiredSkills = setOf("FastAPI"),
            tailoredResumeMarkdown = "# HAMZA TARIQ",
            interviewDrill = sampleInterview,
            practicedQuestionKeys = setOf("b_0"),
        )
        val vaultJson = SimpleJson.vaultToJson(snapshot)
        val encrypted = AuthCrypto.encryptVault(vaultJson, unlockedAcc.vaultSecretHex)
        assertTrue(encrypted.startsWith("enc_v1:"))
        assertFalse(encrypted.contains("FAST-NUCES"))
        assertFalse(encrypted.contains("HAMZA TARIQ"))

        val decrypted = requireNotNull(AuthCrypto.decryptVault(encrypted, unlockedAcc.vaultSecretHex))
        val restoredVault = requireNotNull(SimpleJson.jsonToVault(decrypted))
        assertEquals("Hamza Tariq", restoredVault.digitalTwin?.name)
        assertEquals(sampleMatch.matchScore, restoredVault.matchResult?.matchScore)
        assertEquals(setOf("FastAPI"), restoredVault.sprintAcquiredSkills)
        assertEquals(setOf("b_0"), restoredVault.practicedQuestionKeys)

        // Tampered ciphertext and wrong student's key must both fail closed
        val tampered = encrypted.dropLast(2) + if (encrypted.endsWith("00")) "ff" else "00"
        assertNull(AuthCrypto.decryptVault(tampered, unlockedAcc.vaultSecretHex))
        val googleOutcome = restored.signInWithGoogle("Sana Malik", "sana.malik@gmail.com")
        assertTrue(googleOutcome.ok)
        val sanaAcc = requireNotNull(googleOutcome.account)
        assertFalse(unlockedAcc.id == sanaAcc.id)
        assertNull(AuthCrypto.decryptVault(encrypted, sanaAcc.vaultSecretHex))

        // 6. Recovery code password reset (rotates code & invalidates old code) + change password + delete
        val resetRes = restored.resetPasswordWithRecoveryCode("ali@nu.edu.pk", initialRecoveryCode, "NewPass2026", "NewPass2026")
        assertTrue(resetRes.ok)
        assertFalse(restored.resetPasswordWithRecoveryCode("ali@nu.edu.pk", initialRecoveryCode, "Another99", "Another99").ok)
        assertTrue(restored.signInWithEmail("ali@nu.edu.pk", "NewPass2026").ok)
        assertTrue(restored.changePassword("ali@nu.edu.pk", "NewPass2026", "FinalPass99", "FinalPass99").ok)
        assertTrue(restored.updateDisplayName("ali@nu.edu.pk", "Ali Raza Khan").ok)
        assertEquals("Ali Raza Khan", restored.findByEmail("ali@nu.edu.pk")?.fullName)
        assertFalse(restored.deleteAccount("ali@nu.edu.pk", "WrongPw").ok)
        assertTrue(restored.deleteAccount("ali@nu.edu.pk", "FinalPass99").ok)
        assertNull(restored.findByEmail("ali@nu.edu.pk"))
    }
}
