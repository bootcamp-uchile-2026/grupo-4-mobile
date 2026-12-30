//laSobremesa
// punto acceso compartido para consultar o actualizar sesión
//
package com.example.lasobremesa.data.session

object SessionProvider {
    val userSessionManager: UserSessionManager by lazy {
        UserSessionManager()
    }
}