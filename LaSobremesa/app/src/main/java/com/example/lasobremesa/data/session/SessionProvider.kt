package com.example.lasobremesa.data.session

// TODO: Ajustar o quitar el ID inicial cuando exista el flujo real de login
//private const val DEFAULT_DEBUG_USER_ID = 26

object SessionProvider {
    val userSessionManager: UserSessionManager by lazy {
        UserSessionManager()
        //initialUserId = DEFAULT_DEBUG_USER_ID)
    }
}