package com.kitobxon.app.data.local

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.tokenDataStore by preferencesDataStore(name = "kitobxon_tokens")

/**
 * Token persistence contract. The interface lets unit tests substitute a
 * memory-backed fake without standing up DataStore (which needs a real
 * Android Context). Production code is wired via [DataStoreTokenStore].
 */
interface TokenStore {
    val accessTokenFlow: Flow<String?>
    val refreshTokenFlow: Flow<String?>

    suspend fun accessToken(): String?
    suspend fun refreshToken(): String?
    suspend fun save(access: String, refresh: String?)
    suspend fun saveAccess(access: String)
    suspend fun clear()
    suspend fun hasAccessToken(): Boolean
}

/**
 * DataStore-backed [TokenStore] implementation.
 *
 * NOTE: DataStore prefs are not encrypted at rest. For a production app we'd
 * wrap this in EncryptedSharedPreferences or similar; tracked as a follow-up.
 */
@Singleton
class DataStoreTokenStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : TokenStore {
    private val accessKey = stringPreferencesKey("access_token")
    private val refreshKey = stringPreferencesKey("refresh_token")

    /**
     * Recovers from a corrupt prefs file by emitting an empty Preferences instance.
     * Without this, an IOException during DataStore reads would propagate through
     * [accessTokenFlow] and leave RootViewModel stuck in [AuthState.Unknown],
     * blocking the UI behind the cold-start loading indicator indefinitely.
     */
    private val safeData = context.tokenDataStore.data.catch { e ->
        if (e is IOException) {
            Log.w(TAG, "TokenStore DataStore read failed; treating as empty", e)
            emit(emptyPreferences())
        } else {
            throw e
        }
    }

    override val accessTokenFlow: Flow<String?> = safeData.map { it[accessKey] }
    override val refreshTokenFlow: Flow<String?> = safeData.map { it[refreshKey] }

    /** Synchronous read, suitable for OkHttp interceptors (which run off the main thread). */
    override suspend fun accessToken(): String? = safeData.first()[accessKey]

    override suspend fun refreshToken(): String? = safeData.first()[refreshKey]

    override suspend fun save(access: String, refresh: String?) {
        context.tokenDataStore.edit { prefs ->
            prefs[accessKey] = access
            if (refresh != null) prefs[refreshKey] = refresh
        }
    }

    override suspend fun saveAccess(access: String) {
        context.tokenDataStore.edit { prefs -> prefs[accessKey] = access }
    }

    override suspend fun clear() {
        context.tokenDataStore.edit { it.clear() }
    }

    override suspend fun hasAccessToken(): Boolean = !accessToken().isNullOrBlank()

    private companion object {
        const val TAG = "TokenStore"
    }
}
