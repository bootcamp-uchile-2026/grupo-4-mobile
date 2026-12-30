  //laSobremesa
// administra sesion
//
package com.example.lasobremesa.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val Context.userSessionDataStore by preferencesDataStore(name = "user_session_prefs")

data class SessionData(
    val userId: Int? = null,
    val token: String? = null,
    val email: String? = null
)

class UserSessionManager(
    private val context: Context? = null,
    initialUserId: Int? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sessionMutex = Mutex()
    private object Keys {
        val USER_ID = intPreferencesKey("user_id")
        val TOKEN = stringPreferencesKey("auth_token")
        val EMAIL = stringPreferencesKey("user_email")
    }

    private val _sessionState = MutableStateFlow(
        SessionData(userId = initialUserId)
    )
    val sessionState: StateFlow<SessionData> = _sessionState.asStateFlow()

    val userId: StateFlow<Int?> = sessionState
        .map { it.userId }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = initialUserId
        )

    // Flujo limpio para que ViewModels y pantallas reaccionen al ID de usuario activo
    val activeUserId: Flow<Int> = sessionState
        .mapNotNull { it.userId }
        .distinctUntilChanged()

    val currentUserId: Int?
        get() = _sessionState.value.userId

    var token: String?
        get() = _sessionState.value.token
        private set(_) {}

    var email: String?
        get() = _sessionState.value.email
        private set(_) {}

    init {
        if (context != null) {
            scope.launch {
                val prefs = context.userSessionDataStore.data.first()
                applySessionInMemory(
                    SessionData(
                        userId = prefs[Keys.USER_ID] ?: initialUserId,
                        token = prefs[Keys.TOKEN],
                        email = prefs[Keys.EMAIL]
                    )
                )
            }
        }
    }

    private fun applySessionInMemory(newState: SessionData) {
        _sessionState.value = newState
    }

    fun setUserId(id: Int) {
        val updated = _sessionState.value.copy(userId = id)
        applySessionInMemory(updated)
        context?.let { ctx ->
            scope.launch {
                ctx.userSessionDataStore.edit { prefs ->
                    prefs[Keys.USER_ID] = id
                }
            }
        }
    }

    suspend fun saveSession(userId: Int?, token: String? = null, email: String? = null) {
        sessionMutex.withLock {
            val current = _sessionState.value
            val resolvedToken = token ?: current.token
            val resolvedEmail = email ?: current.email
            val updated = SessionData(
                userId = userId ?: current.userId,
                token = resolvedToken,
                email = resolvedEmail
            )
            applySessionInMemory(updated)

            context?.let { ctx ->
                scope.launch {
                    ctx.userSessionDataStore.edit { prefs ->
                        if (updated.userId != null) {
                            prefs[Keys.USER_ID] = updated.userId
                        } else {
                            prefs.remove(Keys.USER_ID)
                        }

                        if (!resolvedToken.isNullOrBlank()) {
                            prefs[Keys.TOKEN] = resolvedToken
                        } else {
                            prefs.remove(Keys.TOKEN)
                        }
                        if (!resolvedEmail.isNullOrBlank()) {
                            prefs[Keys.EMAIL] = resolvedEmail
                        } else {
                            prefs.remove(Keys.EMAIL)
                        }
                    }
                }
            }
        }//mutex
    }

    suspend fun clear() {
        sessionMutex.withLock {
            applySessionInMemory(SessionData())
            val ctx = context ?: return
            ctx.userSessionDataStore.edit { prefs ->
                prefs.clear()
            }
        }
    }

}
