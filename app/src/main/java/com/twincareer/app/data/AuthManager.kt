package com.twincareer.app.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

enum class AuthProvider(val label: String) {
    EMAIL("Email Account"),
    GOOGLE("Google Account"),
}

data class StudentAccount(
    val id: String,
    val fullName: String,
    val email: String,
    val provider: AuthProvider,
    val createdAtIso: String = "",
)

data class StoredAuthRecord(
    val account: StudentAccount,
    val passwordSaltHex: String = "",
    val passwordHashHex: String = "",
)

data class AuthOutcome(
    val ok: Boolean,
    val account: StudentAccount? = null,
    val error: String? = null,
)

/**
 * Pure-Kotlin Cryptographic Student Auth & Isolated Vault Engine.
 * - Hashes passwords with per-user 16-byte random salt + PBKDF2WithHmacSHA256 (31,000 iterations).
 * - Never stores plaintext passwords.
 * - Derives a deterministic SHA-256 vault key per normalized email so every student's
 *   Digital Twin, Match Score, Sprint Progress, and Resume remain strictly isolated.
 */
object AuthCrypto {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private const val PBKDF2_ITERATIONS = 31_000
    private const val KEY_LENGTH_BITS = 256

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun isValidEmail(email: String): Boolean = emailRegex.matches(normalizeEmail(email))

    fun evaluatePasswordStrength(password: String): Pair<Int, String> {
        if (password.isEmpty()) return 0 to ""
        var score = 0
        if (password.length >= 6) score++
        if (password.length >= 10) score++
        if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() } || password.any { !it.isLetterOrDigit() }) score++
        return when {
            password.length < 6 -> 1 to "Too short (min 6 chars)"
            score <= 2 -> 2 to "Fair"
            score == 3 -> 3 to "Strong"
            else -> 4 to "Very Strong"
        }
    }

    fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytesToHex(bytes)
    }

    fun hashPassword(password: String, saltHex: String): String {
        val salt = hexToBytes(saltHex)
        return try {
            val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
            val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            bytesToHex(skf.generateSecret(spec).encoded)
        } catch (_: Exception) {
            // Safe SHA-256 iterated fallback if PBKDF2 provider is unavailable
            val md = MessageDigest.getInstance("SHA-256")
            var digest = md.digest((saltHex + ":" + password).toByteArray(Charsets.UTF_8))
            repeat(1000) { digest = md.digest(digest) }
            bytesToHex(digest)
        }
    }

    fun verifyPassword(password: String, saltHex: String, expectedHashHex: String): Boolean {
        if (saltHex.isEmpty() || expectedHashHex.isEmpty()) return false
        val actual = hashPassword(password, saltHex)
        return constantTimeEquals(actual, expectedHashHex)
    }

    fun vaultIdForEmail(email: String): String {
        val norm = normalizeEmail(email)
        val md = MessageDigest.getInstance("SHA-256")
        return "vault_" + bytesToHex(md.digest(norm.toByteArray(Charsets.UTF_8))).take(16)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].code xor b[i].code)
        return diff == 0
    }

    private fun bytesToHex(bytes: ByteArray): String = buildString(bytes.size * 2) {
        for (b in bytes) append("%02x".format(b.toInt() and 0xFF))
    }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = if (hex.length % 2 == 0) hex else "0$hex"
        return ByteArray(clean.length / 2) { idx ->
            clean.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
        }
    }
}

/**
 * In-memory + serializable account store used by Android SharedPreferences and JVM unit tests.
 */
class StudentAuthStore(initialJson: String? = null) {
    private val records = LinkedHashMap<String, StoredAuthRecord>()

    init {
        if (!initialJson.isNullOrBlank()) {
            loadFromJson(initialJson)
        }
        // Seed a realistic Google demo account entry for 1-tap student testing (no plaintext password)
        ensureDefaultGoogleAccounts()
    }

    private fun ensureDefaultGoogleAccounts() {
        val defaultGoogle = listOf(
            StudentAccount(
                id = AuthCrypto.vaultIdForEmail("hamza.tariq@gmail.com"),
                fullName = "Hamza Tariq",
                email = "hamza.tariq@gmail.com",
                provider = AuthProvider.GOOGLE,
            ),
            StudentAccount(
                id = AuthCrypto.vaultIdForEmail("ayesha.khan@gmail.com"),
                fullName = "Ayesha Khan",
                email = "ayesha.khan@gmail.com",
                provider = AuthProvider.GOOGLE,
            ),
        )
        for (acc in defaultGoogle) {
            records.putIfAbsent(acc.email, StoredAuthRecord(account = acc))
        }
    }

    fun listGoogleAccounts(): List<StudentAccount> =
        records.values
            .map { it.account }
            .filter { it.provider == AuthProvider.GOOGLE }

    fun registerWithEmail(fullName: String, email: String, password: String, confirmPassword: String): AuthOutcome {
        val cleanName = fullName.trim()
        val normEmail = AuthCrypto.normalizeEmail(email)

        if (cleanName.length < 2) {
            return AuthOutcome(ok = false, error = "Please enter your full name (at least 2 characters).")
        }
        if (!AuthCrypto.isValidEmail(normEmail)) {
            return AuthOutcome(ok = false, error = "Please enter a valid email address (e.g., student@nu.edu.pk).")
        }
        if (password.length < 6) {
            return AuthOutcome(ok = false, error = "Password must be at least 6 characters to keep your vault safe.")
        }
        if (password != confirmPassword) {
            return AuthOutcome(ok = false, error = "Passwords do not match. Please re-enter carefully.")
        }

        val existing = records[normEmail]
        if (existing != null) {
            return if (existing.account.provider == AuthProvider.GOOGLE) {
                AuthOutcome(ok = false, error = "This email is linked with Google Sign-In. Tap \"Continue with Google\" instead.")
            } else {
                AuthOutcome(ok = false, error = "An account already exists for $normEmail. Please switch to Sign In.")
            }
        }

        val salt = AuthCrypto.generateSaltHex()
        val hash = AuthCrypto.hashPassword(password, salt)
        val account = StudentAccount(
            id = AuthCrypto.vaultIdForEmail(normEmail),
            fullName = cleanName,
            email = normEmail,
            provider = AuthProvider.EMAIL,
        )
        records[normEmail] = StoredAuthRecord(account = account, passwordSaltHex = salt, passwordHashHex = hash)
        return AuthOutcome(ok = true, account = account)
    }

    fun signInWithEmail(email: String, password: String): AuthOutcome {
        val normEmail = AuthCrypto.normalizeEmail(email)
        if (!AuthCrypto.isValidEmail(normEmail)) {
            return AuthOutcome(ok = false, error = "Please enter a valid email address.")
        }
        if (password.isEmpty()) {
            return AuthOutcome(ok = false, error = "Please enter your password.")
        }

        val stored = records[normEmail]
            ?: return AuthOutcome(ok = false, error = "No account found for $normEmail. Switch to Create Account to sign up.")

        if (stored.account.provider == AuthProvider.GOOGLE && stored.passwordHashHex.isEmpty()) {
            return AuthOutcome(ok = false, error = "This account uses Google Sign-In. Tap \"Continue with Google\".")
        }

        if (!AuthCrypto.verifyPassword(password, stored.passwordSaltHex, stored.passwordHashHex)) {
            return AuthOutcome(ok = false, error = "Incorrect password. Please try again.")
        }
        return AuthOutcome(ok = true, account = stored.account)
    }

    fun signInWithGoogle(fullName: String, email: String): AuthOutcome {
        val normEmail = AuthCrypto.normalizeEmail(email)
        if (!AuthCrypto.isValidEmail(normEmail)) {
            return AuthOutcome(ok = false, error = "Please enter a valid Google email address.")
        }
        val cleanName = fullName.trim().ifEmpty {
            normEmail.substringBefore("@")
                .split('.', '_', '-')
                .filter { it.isNotBlank() }
                .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
                .ifEmpty { "Student" }
        }

        val existing = records[normEmail]
        val account = if (existing != null) {
            existing.account.copy(fullName = existing.account.fullName.ifBlank { cleanName })
        } else {
            val created = StudentAccount(
                id = AuthCrypto.vaultIdForEmail(normEmail),
                fullName = cleanName,
                email = normEmail,
                provider = AuthProvider.GOOGLE,
            )
            records[normEmail] = StoredAuthRecord(account = created)
            created
        }
        return AuthOutcome(ok = true, account = account)
    }

    fun findByEmail(email: String): StudentAccount? = records[AuthCrypto.normalizeEmail(email)]?.account

    fun toJson(): String {
        val arr = JsonVal.Arr(
            records.values.map { rec ->
                JsonVal.Obj(
                    linkedMapOf(
                        "id" to JsonVal.Str(rec.account.id),
                        "full_name" to JsonVal.Str(rec.account.fullName),
                        "email" to JsonVal.Str(rec.account.email),
                        "provider" to JsonVal.Str(rec.account.provider.name),
                        "salt" to JsonVal.Str(rec.passwordSaltHex),
                        "hash" to JsonVal.Str(rec.passwordHashHex),
                    )
                )
            }
        )
        return SimpleJson.stringify(JsonVal.Obj(linkedMapOf("accounts" to arr)))
    }

    private fun loadFromJson(json: String) {
        val root = SimpleJson.parseSafeObject(json) ?: return
        val arr = root.arr("accounts")?.items ?: return
        for (item in arr) {
            val obj = item as? JsonVal.Obj ?: continue
            val email = AuthCrypto.normalizeEmail(obj.str("email") ?: continue)
            val provider = if (obj.str("provider") == AuthProvider.GOOGLE.name) AuthProvider.GOOGLE else AuthProvider.EMAIL
            val acc = StudentAccount(
                id = obj.str("id") ?: AuthCrypto.vaultIdForEmail(email),
                fullName = obj.str("full_name") ?: "Student",
                email = email,
                provider = provider,
            )
            records[email] = StoredAuthRecord(
                account = acc,
                passwordSaltHex = obj.str("salt") ?: "",
                passwordHashHex = obj.str("hash") ?: "",
            )
        }
    }
}
