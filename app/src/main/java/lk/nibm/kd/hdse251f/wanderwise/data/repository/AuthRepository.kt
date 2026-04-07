package lk.nibm.kd.hdse251f.wanderwise.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import lk.nibm.kd.hdse251f.wanderwise.data.local.SessionManager
import lk.nibm.kd.hdse251f.wanderwise.data.local.UserProfile
import lk.nibm.kd.hdse251f.wanderwise.data.local.UserProfileDao
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val sessionManager: SessionManager
) {
    /**
     * In-memory cache — kept in sync with DataStore for fast reads.
     * Populated from DataStore on first access via [initSession].
     */
    @Volatile
    private var sessionEmail: String? = null
    private var sessionInitialised = false

    /** Returns true only when a persisted session exists. */
    val isLoggedIn: Boolean
        get() = sessionEmail != null

    /** Observe logged-in state reactively. */
    val isLoggedInFlow: Flow<Boolean> = sessionManager.sessionEmailFlow.map { it != null }

    /** Simple data holder that mirrors the old FirebaseUser surface used by AuthViewModel. */
    data class LocalUser(val email: String?)

    val currentUser: LocalUser?
        get() = sessionEmail?.let { LocalUser(it) }

    /**
     * Called once at app start. Always clears any persisted session so the user
     * is required to log in every time the app is opened.
     */
    suspend fun initSession() {
        if (!sessionInitialised) {
            // Always start fresh — force login on every app launch
            sessionEmail = null
            sessionManager.clearSession()
            sessionInitialised = true
        }
    }

    suspend fun login(email: String, password: String): Result<LocalUser> {
        return try {
            val profile = userProfileDao.getByEmail(email)
                ?: return Result.failure(Exception("No account found with this email"))

            if (profile.passwordHash != hashPassword(password)) {
                return Result.failure(Exception("Incorrect password"))
            }

            // Persist to DataStore + in-memory cache
            sessionEmail = email
            sessionManager.saveSession(email)
            Result.success(LocalUser(email))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, password: String): Result<LocalUser> {
        return try {
            val existing = userProfileDao.getByEmail(email)
            if (existing != null) {
                return Result.failure(Exception("An account with this email already exists"))
            }

            val profile = UserProfile(
                name = email.substringBefore("@"),
                email = email,
                passwordHash = hashPassword(password)
            )
            userProfileDao.insertProfile(profile)

            // Persist to DataStore + in-memory cache
            sessionEmail = email
            sessionManager.saveSession(email)
            Result.success(LocalUser(email))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionEmail = null
        sessionManager.clearSession()
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(password.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }
}
