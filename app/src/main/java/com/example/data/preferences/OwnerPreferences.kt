package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private val Context.jardinPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "jardin_pro_prefs"
)

data class OwnerSettings(
    val language: AppLanguage = AppLanguage.FR,
    val authorizedEmail: String = DEFAULT_OWNER_EMAIL,
    val businessName: String = "Jardin Élégance",
    val pinHash: String = "",
    val pinSalt: String = "",
) {
    val hasPinConfigured: Boolean get() = pinHash.isNotBlank() && pinSalt.isNotBlank()

    companion object {
        const val DEFAULT_OWNER_EMAIL = "mohamedbentaher842@gmail.com"
    }
}

class OwnerPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val AUTHORIZED_EMAIL = stringPreferencesKey("authorized_email")
        val BUSINESS_NAME = stringPreferencesKey("business_name")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
    }

    val settingsFlow: Flow<OwnerSettings> = context.jardinPrefsDataStore.data.map { prefs ->
        OwnerSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            authorizedEmail = prefs[Keys.AUTHORIZED_EMAIL] ?: OwnerSettings.DEFAULT_OWNER_EMAIL,
            businessName = prefs[Keys.BUSINESS_NAME] ?: "Jardin Élégance",
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            pinSalt = prefs[Keys.PIN_SALT] ?: "",
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.jardinPrefsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setBusinessName(name: String) {
        context.jardinPrefsDataStore.edit { it[Keys.BUSINESS_NAME] = name.trim().ifBlank { "Jardin Élégance" } }
    }

    suspend fun setPin(rawPin: String) {
        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = Base64.getEncoder().encodeToString(saltBytes)
        val hash = hashPin(rawPin.trim(), salt)
        context.jardinPrefsDataStore.edit {
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
        }
    }

    fun verifyPin(rawPin: String, settings: OwnerSettings): Boolean {
        if (!settings.hasPinConfigured) return false
        return hashPin(rawPin.trim(), settings.pinSalt) == settings.pinHash
    }

    private fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt::$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
