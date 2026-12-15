package com.twincareer.app

import com.twincareer.app.data.AiEngine
import com.twincareer.app.data.AuthCrypto
import com.twincareer.app.data.AuthProvider
import com.twincareer.app.data.CatalogData
import com.twincareer.app.data.PdfTextExtractor
import com.twincareer.app.data.SimpleJson
import com.twincareer.app.data.StudentAuthStore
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
    fun semanticMatcher_evaluatesAllFourPakistaniRoles() {
        assertEquals(4, CatalogData.localMarketCatalog.size)
        val twin = CatalogData.demoPrimaryTwin
        for (job in CatalogData.localMarketCatalog) {
            val match = AiEngine.buildHeuristicMatch(twin, job)
            assertTrue(match.matchScore in 22..98)
            assertEquals(job.requiredSkills.size, match.matchedSkills.size + match.missingSkills.size)
        }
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
    }

    @Test
    fun studentAuthStore_hashesPasswordsAndIsolatesPerStudentVaults() {
        val store = StudentAuthStore()

        // Email sign-up with validation & PBKDF2 hashing
        val badEmail = store.registerWithEmail("Ali", "not-an-email", "secret123", "secret123")
        assertFalse(badEmail.ok)
        val mismatch = store.registerWithEmail("Ali", "ali@nu.edu.pk", "secret123", "different")
        assertFalse(mismatch.ok)

        val reg = store.registerWithEmail("Ali Raza", "ali@nu.edu.pk", "StrongPass99", "StrongPass99")
        assertTrue(reg.ok)
        assertEquals(AuthProvider.EMAIL, reg.account!!.provider)

        // Ensure plaintext password is NEVER stored in serialized JSON
        val serialized = store.toJson()
        assertFalse(serialized.contains("StrongPass99"))

        // Restore store from JSON and verify sign-in + wrong password rejection
        val restored = StudentAuthStore(serialized)
        assertFalse(restored.signInWithEmail("ali@nu.edu.pk", "WrongPass").ok)
        val goodLogin = restored.signInWithEmail("ALI@NU.EDU.PK", "StrongPass99")
        assertTrue(goodLogin.ok)
        assertEquals("Ali Raza", goodLogin.account!!.fullName)

        // Google sign-in & distinct vault IDs for strict data isolation
        val googleLogin = restored.signInWithGoogle("Sana Malik", "sana.malik@gmail.com")
        assertTrue(googleLogin.ok)
        assertEquals(AuthProvider.GOOGLE, googleLogin.account!!.provider)
        assertFalse(goodLogin.account!!.id == googleLogin.account!!.id)
        assertEquals(AuthCrypto.vaultIdForEmail("ali@nu.edu.pk"), goodLogin.account!!.id)
    }
}
