package com.example.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Pure JVM PIN hashing and brute-force lockout helper.
 * Stores PINs as salted SHA-256 digests ("sha256$<saltHex>$<digestHex>") and compares
 * using constant-time byte comparison while transparently verifying legacy plaintext values
 * during one-time startup migration.
 */
object PinSecurityManager {
    const val DEFAULT_PIN = "1111"
    const val MAX_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MS = 30_000L

    private const val HASH_PREFIX = "sha256$"
    private const val SALT_BYTES = 16
    private val secureRandom = SecureRandom()

    data class LockoutState(
        val failedAttempts: Int = 0,
        val lockoutUntilMs: Long = 0L
    ) {
        fun isLockedOut(nowMs: Long): Boolean = lockoutUntilMs > nowMs

        fun remainingSeconds(nowMs: Long): Int {
            if (lockoutUntilMs <= nowMs) return 0
            return ((lockoutUntilMs - nowMs + 999L) / 1000L).toInt().coerceAtLeast(1)
        }

        fun remainingAttempts(): Int = (MAX_ATTEMPTS - failedAttempts).coerceAtLeast(0)
    }

    fun generateSaltHex(): String {
        val bytes = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(bytes)
        return bytes.toHex()
    }

    fun isHashed(storedValue: String): Boolean {
        if (!storedValue.startsWith(HASH_PREFIX)) return false
        val parts = storedValue.split("$")
        return parts.size == 3 && parts[1].isNotEmpty() && parts[2].length == 64
    }

    fun hashPin(pin: String, saltHex: String = generateSaltHex()): String {
        val cleanSalt = saltHex.trim().lowercase()
        val digest = computeDigest(pin, cleanSalt)
        return "$HASH_PREFIX$cleanSalt\$$digest"
    }

    fun verifyPin(input: String, storedValue: String): Boolean {
        val candidate = input.trim()
        if (candidate.isEmpty()) return false
        val effectiveStored = storedValue.ifBlank { DEFAULT_PIN }
        return if (isHashed(effectiveStored)) {
            val parts = effectiveStored.split("$")
            val salt = parts[1]
            val expectedHex = parts[2]
            val actualHex = computeDigest(candidate, salt)
            MessageDigest.isEqual(
                actualHex.toByteArray(Charsets.UTF_8),
                expectedHex.toByteArray(Charsets.UTF_8)
            )
        } else {
            MessageDigest.isEqual(
                candidate.toByteArray(Charsets.UTF_8),
                effectiveStored.toByteArray(Charsets.UTF_8)
            )
        }
    }

    fun isDefaultPin(storedValue: String): Boolean = verifyPin(DEFAULT_PIN, storedValue)

    fun recordFailure(
        currentAttempts: Int,
        currentLockoutUntilMs: Long,
        nowMs: Long
    ): LockoutState {
        if (currentLockoutUntilMs > nowMs) {
            return LockoutState(failedAttempts = currentAttempts.coerceAtLeast(MAX_ATTEMPTS), lockoutUntilMs = currentLockoutUntilMs)
        }
        val baseAttempts = if (currentLockoutUntilMs > 0L && currentLockoutUntilMs <= nowMs) 0 else currentAttempts
        val nextAttempts = baseAttempts + 1
        return if (nextAttempts >= MAX_ATTEMPTS) {
            LockoutState(
                failedAttempts = nextAttempts,
                lockoutUntilMs = nowMs + LOCKOUT_DURATION_MS
            )
        } else {
            LockoutState(
                failedAttempts = nextAttempts,
                lockoutUntilMs = 0L
            )
        }
    }

    fun resetLockout(): LockoutState = LockoutState(failedAttempts = 0, lockoutUntilMs = 0L)

    private fun computeDigest(pin: String, saltHex: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(saltHex.toByteArray(Charsets.UTF_8))
        md.update(':'.code.toByte())
        md.update(pin.toByteArray(Charsets.UTF_8))
        return md.digest().toHex()
    }

    private fun ByteArray.toHex(): String = buildString(size * 2) {
        for (b in this@toHex) {
            val v = b.toInt() and 0xFF
            append("0123456789abcdef"[v ushr 4])
            append("0123456789abcdef"[v and 0x0F])
        }
    }
}
