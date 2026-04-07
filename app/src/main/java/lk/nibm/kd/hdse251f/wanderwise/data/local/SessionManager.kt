package lk.nibm.kd.hdse251f.wanderwise.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persists the logged-in user session to DataStore so it survives app restarts.
 */
@Singleton
class SessionManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_SESSION_EMAIL = stringPreferencesKey("session_email")
        private val KEY_SESSION_TIMESTAMP = longPreferencesKey("session_timestamp")
    }

    /** Observe session email reactively. */
    val sessionEmailFlow: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_SESSION_EMAIL]
    }

    /** Read session email once (suspend). */
    suspend fun getSessionEmail(): String? {
        return dataStore.data.first()[KEY_SESSION_EMAIL]
    }

    /** Save the session after login / register. */
    suspend fun saveSession(email: String) {
        dataStore.edit { prefs ->
            prefs[KEY_SESSION_EMAIL] = email
            prefs[KEY_SESSION_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    /** Clear the session on logout. */
    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_SESSION_EMAIL)
            prefs.remove(KEY_SESSION_TIMESTAMP)
        }
    }
}

