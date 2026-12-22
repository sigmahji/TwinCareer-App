package com.twincareer.app.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

enum class AuthProvider(val label: String) {
    EMAIL("Email Account"),
    GOOGLE("Google Account"),
}

data class StudentAccount(
    val id: String,
    val fullName: String,
    val email: String,
    val provider: AuthProvider,
    val vaultSecretHex: String = "",
    val createdAtIso: String = "",
    val lastLoginAtIso: String = "",
)

data class StoredAuthRecord(
    val account: StudentAccount,
    val passwordSaltHex: String = "",
    val passwordHashHex: String = "",
    val recoverySaltHex: String = "",
    val recoveryHashHex: String = "",
    val failedAttempts: Int = 0,
    val lockedUntilMs: Long = 0L,
)

data class AuthOutcome(
    val ok: Boolean,
    val account: StudentAccount? = null,
    val error: String? = null,
    val recoveryCode: String? = null,
    val locked: Boolean = false,
)

/**
 * Pure-Kotlin Cryptographic Student Auth & AES-256-GCM Encrypted Vault Engine.
 * - Hashes passwords and recovery codes with per-user 16-byte random salt + PBKDF2WithHmacSHA256 (31,000 iterations).
 * - Never stores plaintext passwords or recovery codes.
 * - Encrypts every student's entire persisted vault at rest with AES-256-GCM (256-bit per-account key + random 12-byte IV).
 * - Prevents Google Sign-In takeover of Email+Password protected vaults and enforces brute-force lockout protection.
 */
object AuthCrypto {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private const val RECOVERY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val PBKDF2_ITERATIONS = 31_000
    private const val KEY_LENGTH_BITS = 256
    private const val GCM_TAG_BITS = 128
    private const val GCM_IV_BYTES = 12
    private val secureRandom = SecureRandom()

    fun nowIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun normalizeEmail(email: String): String = email.trim().lowercase()

    fun isValidEmail(email: String): Boolean = emailRegex.matches(normalizeEmail(email))

    fun normalizeRecoveryCode(code: String): String =
        code.trim().uppercase().replace(Regex("\\s+"), "")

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

    fun generateSaltHex(byteLength: Int = 16): String {
        val bytes = ByteArray(byteLength)
        secureRandom.nextBytes(bytes)
        return bytesToHex(bytes)
    }

    fun generateVaultSecretHex(): String = generateSaltHex(32) // 256-bit AES key

    fun generateRecoveryCode(): String {
        val bytes = ByteArray(8)
        secureRandom.nextBytes(bytes)
        val chars = buildString(8) {
            for (b in bytes) {
                append(RECOVERY_ALPHABET[(b.toInt() and 0xFF) % RECOVERY_ALPHABET.length])
            }
        }
        return "TC-${chars.substring(0, 4)}-${chars.substring(4, 8)}"
    }

    fun hashPassword(password: String, saltHex: String): String {
        val salt = hexToBytes(saltHex)
        return try {
            val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
            val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            bytesToHex(skf.generateSecret(spec).encoded)
        } catch (_: Exception) {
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

    /**
     * Encrypts sensitive student vault JSON at rest using AES-256-GCM.
     */
    fun encryptVault(plainText: String, vaultSecretHex: String): String {
        require(vaultSecretHex.length == 64) { "Expected 256-bit hex vault key" }
        val keySpec = SecretKeySpec(hexToBytes(vaultSecretHex), "AES")
        val iv = ByteArray(GCM_IV_BYTES)
        secureRandom.nextBytes(iv)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return "enc_v1:${bytesToHex(iv)}:${bytesToHex(cipherBytes)}"
    }

    /**
     * Decrypts AES-256-GCM student vault payload. Returns null if ciphertext is tampered or wrong key is used.
     */
    fun decryptVault(storedText: String?, vaultSecretHex: String): String? {
        if (storedText.isNullOrBlank()) return null
        if (!storedText.startsWith("enc_v1:")) {
            // Legacy plaintext JSON fallback (re-encrypted on next save)
            return storedText
        }
        val parts = storedText.split(":")
        if (parts.size != 3 || vaultSecretHex.length != 64) return null
        return try {
            val iv = hexToBytes(parts[1])
            val cipherBytes = hexToBytes(parts[2])
            val keySpec = SecretKeySpec(hexToBytes(vaultSecretHex), "AES")
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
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

    companion object {
        private const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_MS = 30_000L
    }

    init {
        if (!initialJson.isNullOrBlank()) {
            loadFromJson(initialJson)
        }
        ensureDefaultGoogleAccounts()
    }

    private fun ensureDefaultGoogleAccounts() {
        val now = AuthCrypto.nowIso()
        val defaultGoogle = listOf(
            StudentAccount(
                id = AuthCrypto.vaultIdForEmail("hamza.tariq@gmail.com"),
                fullName = "Hamza Tariq",
                email = "hamza.tariq@gmail.com",
                provider = AuthProvider.GOOGLE,
                vaultSecretHex = AuthCrypto.generateVaultSecretHex(),
                createdAtIso = now,
            ),
            StudentAccount(
                id = AuthCrypto.vaultIdForEmail("ayesha.khan@gmail.com"),
                fullName = "Ayesha Khan",
                email = "ayesha.khan@gmail.com",
                provider = AuthProvider.GOOGLE,
                vaultSecretHex = AuthCrypto.generateVaultSecretHex(),
                createdAtIso = now,
            ),
        )
        for (acc in defaultGoogle) {
            val existing = records[acc.email]
            if (existing == null) {
                records[acc.email] = StoredAuthRecord(account = acc)
            } else if (existing.account.vaultSecretHex.length != 64) {
                records[acc.email] = existing.copy(
                    account = existing.account.copy(vaultSecretHex = AuthCrypto.generateVaultSecretHex())
                )
            }
        }
    }

    private fun ensureSecret(rec: StoredAuthRecord): StoredAuthRecord {
        if (rec.account.vaultSecretHex.length == 64) return rec
        val updated = rec.copy(
            account = rec.account.copy(vaultSecretHex = AuthCrypto.generateVaultSecretHex())
        )
        records[rec.account.email] = updated
        return updated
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
        val recoveryCode = AuthCrypto.generateRecoveryCode()
        val recoverySalt = AuthCrypto.generateSaltHex()
        val recoveryHash = AuthCrypto.hashPassword(AuthCrypto.normalizeRecoveryCode(recoveryCode), recoverySalt)
        val nowIso = AuthCrypto.nowIso()

        val account = StudentAccount(
            id = AuthCrypto.vaultIdForEmail(normEmail),
            fullName = cleanName,
            email = normEmail,
            provider = AuthProvider.EMAIL,
            vaultSecretHex = AuthCrypto.generateVaultSecretHex(),
            createdAtIso = nowIso,
            lastLoginAtIso = nowIso,
        )
        records[normEmail] = StoredAuthRecord(
            account = account,
            passwordSaltHex = salt,
            passwordHashHex = hash,
            recoverySaltHex = recoverySalt,
            recoveryHashHex = recoveryHash,
        )
        return AuthOutcome(ok = true, account = account, recoveryCode = recoveryCode)
    }

    fun signInWithEmail(email: String, password: String, nowMs: Long = System.currentTimeMillis()): AuthOutcome {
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

        if (stored.lockedUntilMs > nowMs) {
            val secs = ((stored.lockedUntilMs - nowMs + 999L) / 1000L).coerceAtLeast(1L)
            return AuthOutcome(
                ok = false,
                locked = true,
                error = "Too many failed attempts. Student vault temporarily locked for ${secs}s.",
            )
        }

        if (!AuthCrypto.verifyPassword(password, stored.passwordSaltHex, stored.passwordHashHex)) {
            val fails = stored.failedAttempts + 1
            return if (fails >= MAX_FAILED_ATTEMPTS) {
                records[normEmail] = stored.copy(failedAttempts = 0, lockedUntilMs = nowMs + LOCKOUT_MS)
                AuthOutcome(
                    ok = false,
                    locked = true,
                    error = "5 incorrect passwords entered. Vault locked for 30s to protect student data.",
                )
            } else {
                records[normEmail] = stored.copy(failedAttempts = fails)
                val remaining = MAX_FAILED_ATTEMPTS - fails
                AuthOutcome(
                    ok = false,
                    error = "Incorrect password. Please try again ($remaining attempt${if (remaining == 1) "" else "s"} remaining).",
                )
            }
        }

        val hydrated = ensureSecret(stored)
        val refreshedAccount = hydrated.account.copy(lastLoginAtIso = AuthCrypto.nowIso())
        records[normEmail] = hydrated.copy(account = refreshedAccount, failedAttempts = 0, lockedUntilMs = 0L)
        return AuthOutcome(ok = true, account = refreshedAccount)
    }

    fun signInWithGoogle(fullName: String, email: String): AuthOutcome {
        val normEmail = AuthCrypto.normalizeEmail(email)
        if (!AuthCrypto.isValidEmail(normEmail)) {
            return AuthOutcome(ok = false, error = "Please enter a valid Google email address.")
        }

        val existing = records[normEmail]
        // Block account takeover of Email+Password protected vaults via Google Sign-In
        if (existing != null && existing.account.provider == AuthProvider.EMAIL) {
            return AuthOutcome(
                ok = false,
                error = "This email is protected by Email & Password sign-in. Please sign in with your password to unlock this vault.",
            )
        }

        val cleanName = fullName.trim().ifEmpty {
            normEmail.substringBefore("@")
                .split('.', '_', '-')
                .filter { it.isNotBlank() }
                .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
                .ifEmpty { "Student" }
        }
        val nowIso = AuthCrypto.nowIso()

        val account = if (existing != null) {
            val withSecret = ensureSecret(existing)
            val updatedAcc = withSecret.account.copy(
                fullName = withSecret.account.fullName.ifBlank { cleanName },
                lastLoginAtIso = nowIso,
            )
            records[normEmail] = withSecret.copy(account = updatedAcc)
            updatedAcc
        } else {
            val created = StudentAccount(
                id = AuthCrypto.vaultIdForEmail(normEmail),
                fullName = cleanName,
                email = normEmail,
                provider = AuthProvider.GOOGLE,
                vaultSecretHex = AuthCrypto.generateVaultSecretHex(),
                createdAtIso = nowIso,
                lastLoginAtIso = nowIso,
            )
            records[normEmail] = StoredAuthRecord(account = created)
            created
        }
        return AuthOutcome(ok = true, account = account)
    }

    fun resetPasswordWithRecoveryCode(
        email: String,
        recoveryCode: String,
        newPassword: String,
        confirmPassword: String,
    ): AuthOutcome {
        val normEmail = AuthCrypto.normalizeEmail(email)
        val cleanCode = AuthCrypto.normalizeRecoveryCode(recoveryCode)

        if (!AuthCrypto.isValidEmail(normEmail)) {
            return AuthOutcome(ok = false, error = "Please enter a valid email address.")
        }
        val stored = records[normEmail]
        if (stored == null || stored.account.provider != AuthProvider.EMAIL) {
            return AuthOutcome(ok = false, error = "No Email & Password account found for that address.")
        }
        if (stored.recoverySaltHex.isEmpty() || stored.recoveryHashHex.isEmpty()) {
            return AuthOutcome(ok = false, error = "No recovery code is configured for this account.")
        }
        if (!AuthCrypto.verifyPassword(cleanCode, stored.recoverySaltHex, stored.recoveryHashHex)) {
            return AuthOutcome(ok = false, error = "Invalid Vault Recovery Code. Please double-check and try again.")
        }
        if (newPassword.length < 6) {
            return AuthOutcome(ok = false, error = "New password must be at least 6 characters.")
        }
        if (newPassword != confirmPassword) {
            return AuthOutcome(ok = false, error = "New passwords do not match.")
        }

        val withSecret = ensureSecret(stored)
        val newSalt = AuthCrypto.generateSaltHex()
        val newHash = AuthCrypto.hashPassword(newPassword, newSalt)
        val nextRecovery = AuthCrypto.generateRecoveryCode()
        val nextRecoverySalt = AuthCrypto.generateSaltHex()
        val nextRecoveryHash = AuthCrypto.hashPassword(AuthCrypto.normalizeRecoveryCode(nextRecovery), nextRecoverySalt)
        val updatedAccount = withSecret.account.copy(lastLoginAtIso = AuthCrypto.nowIso())

        records[normEmail] = withSecret.copy(
            account = updatedAccount,
            passwordSaltHex = newSalt,
            passwordHashHex = newHash,
            recoverySaltHex = nextRecoverySalt,
            recoveryHashHex = nextRecoveryHash,
            failedAttempts = 0,
            lockedUntilMs = 0L,
        )
        return AuthOutcome(ok = true, account = updatedAccount, recoveryCode = nextRecovery)
    }

    fun changePassword(email: String, currentPassword: String, newPassword: String, confirmPassword: String): AuthOutcome {
        val normEmail = AuthCrypto.normalizeEmail(email)
        val stored = records[normEmail]
            ?: return AuthOutcome(ok = false, error = "Account not found.")
        if (stored.account.provider != AuthProvider.EMAIL) {
            return AuthOutcome(ok = false, error = "Password changes apply only to Email & Password accounts.")
        }
        if (!AuthCrypto.verifyPassword(currentPassword, stored.passwordSaltHex, stored.passwordHashHex)) {
            return AuthOutcome(ok = false, error = "Current password is incorrect.")
        }
        if (newPassword.length < 6) {
            return AuthOutcome(ok = false, error = "New password must be at least 6 characters.")
        }
        if (newPassword == currentPassword) {
            return AuthOutcome(ok = false, error = "New password must differ from your current password.")
        }
        if (newPassword != confirmPassword) {
            return AuthOutcome(ok = false, error = "New passwords do not match.")
        }

        val newSalt = AuthCrypto.generateSaltHex()
        val newHash = AuthCrypto.hashPassword(newPassword, newSalt)
        records[normEmail] = stored.copy(passwordSaltHex = newSalt, passwordHashHex = newHash)
        return AuthOutcome(ok = true, account = stored.account)
    }

    fun regenerateRecoveryCode(email: String, currentPassword: String): AuthOutcome {
        val normEmail = AuthCrypto.normalizeEmail(email)
        val stored = records[normEmail]
            ?: return AuthOutcome(ok = false, error = "Account not found.")
        if (stored.account.provider != AuthProvider.EMAIL) {
            return AuthOutcome(ok = false, error = "Recovery codes apply only to Email & Password accounts.")
        }
        if (!AuthCrypto.verifyPassword(currentPassword, stored.passwordSaltHex, stored.passwordHashHex)) {
            return AuthOutcome(ok = false, error = "Enter your current password to rotate your recovery code.")
        }
        val nextCode = AuthCrypto.generateRecoveryCode()
        val nextSalt = AuthCrypto.generateSaltHex()
        val nextHash = AuthCrypto.hashPassword(AuthCrypto.normalizeRecoveryCode(nextCode), nextSalt)
        records[normEmail] = stored.copy(recoverySaltHex = nextSalt, recoveryHashHex = nextHash)
        return AuthOutcome(ok = true, account = stored.account, recoveryCode = nextCode)
    }

    fun updateDisplayName(email: String, newFullName: String): AuthOutcome {
        val cleanName = newFullName.trim()
        if (cleanName.length < 2) {
            return AuthOutcome(ok = false, error = "Display name must be at least 2 characters.")
        }
        val normEmail = AuthCrypto.normalizeEmail(email)
        val stored = records[normEmail] ?: return AuthOutcome(ok = false, error = "Account not found.")
        val updated = stored.account.copy(fullName = cleanName)
        records[normEmail] = stored.copy(account = updated)
        return AuthOutcome(ok = true, account = updated)
    }

    fun deleteAccount(email: String, verificationInput: String): AuthOutcome {
        val normEmail = AuthCrypto.normalizeEmail(email)
        val stored = records[normEmail] ?: return AuthOutcome(ok = false, error = "Account not found.")
        if (stored.account.provider == AuthProvider.EMAIL) {
            if (!AuthCrypto.verifyPassword(verificationInput, stored.passwordSaltHex, stored.passwordHashHex)) {
                return AuthOutcome(ok = false, error = "Incorrect password. Account deletion cancelled.")
            }
        } else {
            if (verificationInput.trim().uppercase() != "DELETE") {
                return AuthOutcome(ok = false, error = "Type DELETE to confirm wiping your Google-linked student vault.")
            }
        }
        records.remove(normEmail)
        return AuthOutcome(ok = true, account = stored.account)
    }

    fun findByEmail(email: String): StudentAccount? {
        val rec = records[AuthCrypto.normalizeEmail(email)] ?: return null
        return ensureSecret(rec).account
    }

    fun toJson(): String {
        val arr = JsonVal.Arr(
            records.values.map { rec ->
                JsonVal.Obj(
                    linkedMapOf(
                        "id" to JsonVal.Str(rec.account.id),
                        "full_name" to JsonVal.Str(rec.account.fullName),
                        "email" to JsonVal.Str(rec.account.email),
                        "provider" to JsonVal.Str(rec.account.provider.name),
                        "vault_secret" to JsonVal.Str(rec.account.vaultSecretHex),
                        "created_at" to JsonVal.Str(rec.account.createdAtIso),
                        "last_login_at" to JsonVal.Str(rec.account.lastLoginAtIso),
                        "salt" to JsonVal.Str(rec.passwordSaltHex),
                        "hash" to JsonVal.Str(rec.passwordHashHex),
                        "recovery_salt" to JsonVal.Str(rec.recoverySaltHex),
                        "recovery_hash" to JsonVal.Str(rec.recoveryHashHex),
                        "failed_attempts" to JsonVal.Num(rec.failedAttempts.toDouble()),
                        "locked_until" to JsonVal.Num(rec.lockedUntilMs.toDouble()),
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
            val secret = obj.str("vault_secret")?.takeIf { it.length == 64 } ?: AuthCrypto.generateVaultSecretHex()
            val acc = StudentAccount(
                id = obj.str("id") ?: AuthCrypto.vaultIdForEmail(email),
                fullName = obj.str("full_name") ?: "Student",
                email = email,
                provider = provider,
                vaultSecretHex = secret,
                createdAtIso = obj.str("created_at") ?: "",
                lastLoginAtIso = obj.str("last_login_at") ?: "",
            )
            records[email] = StoredAuthRecord(
                account = acc,
                passwordSaltHex = obj.str("salt") ?: "",
                passwordHashHex = obj.str("hash") ?: "",
                recoverySaltHex = obj.str("recovery_salt") ?: "",
                recoveryHashHex = obj.str("recovery_hash") ?: "",
                failedAttempts = obj.intVal("failed_attempts") ?: 0,
                lockedUntilMs = obj.num("locked_until")?.toLong() ?: 0L,
            )
        }
    }
}
