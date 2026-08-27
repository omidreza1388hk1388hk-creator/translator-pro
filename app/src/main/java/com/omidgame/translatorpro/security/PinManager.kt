package com.omidgame.translatorpro.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * مدیریت PIN بخش خصوصی:
 *  - PIN هرگز به صورت متن ساده ذخیره نمی‌شود، فقط هش PBKDF2 آن + یک salt تصادفی.
 *  - محل ذخیره‌سازی، EncryptedSharedPreferences است که کلید رمزنگاری‌اش
 *    داخل Android Keystore نگه‌داری می‌شود (قابل استخراج نیست).
 *  - بعد از چند تلاش ناموفق پشت‌سرهم، ورود برای مدتی قفل می‌شود (lockout).
 */
class PinManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "private_section_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun isPinSet(): Boolean = prefs.contains("pin_hash")

    fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = hash(pin, salt)
        prefs.edit()
            .putString("pin_hash", hash)
            .putString("pin_salt", salt.joinToString(",") { it.toString() })
            .putInt("fail_count", 0)
            .putLong("lock_until", 0L)
            .apply()
    }

    fun verify(pin: String): Boolean {
        val storedHash = prefs.getString("pin_hash", null) ?: return false
        val saltString = prefs.getString("pin_salt", null) ?: return false
        val salt = saltString.split(",").map { it.toByte() }.toByteArray()
        val candidate = hash(pin, salt)

        val ok = constantTimeEquals(candidate, storedHash)
        if (ok) {
            prefs.edit().putInt("fail_count", 0).putLong("lock_until", 0L).apply()
        } else {
            registerFailure()
        }
        return ok
    }

    fun isLockedOut(): Boolean {
        val until = prefs.getLong("lock_until", 0L)
        return System.currentTimeMillis() < until
    }

    fun lockoutRemainingSeconds(): Long {
        val until = prefs.getLong("lock_until", 0L)
        val remaining = (until - System.currentTimeMillis()) / 1000
        return remaining.coerceAtLeast(0)
    }

    private fun registerFailure() {
        val fails = prefs.getInt("fail_count", 0) + 1
        val editor = prefs.edit().putInt("fail_count", fails)
        // پس از هر ۵ تلاش ناموفق، قفل موقت با زمان تصاعدی
        if (fails % 5 == 0) {
            val lockMinutes = (fails / 5).coerceAtMost(30) // حداکثر ۳۰ دقیقه
            editor.putLong("lock_until", System.currentTimeMillis() + lockMinutes * 60_000L)
        }
        editor.apply()
    }

    private fun hash(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 120_000, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(spec).encoded
        return bytes.joinToString(",") { it.toString() }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var result = 0
        for (i in a.indices) result = result or (a[i].code xor b[i].code)
        return result == 0
    }
}
