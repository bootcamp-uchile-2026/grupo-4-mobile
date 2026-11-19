package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.model.User

class UserRepository(
    private val apiService: LaSobremesaApiService? = null
) {
    /**
     * Obtiene la lista completa de usuarios y mapea cada uno al modelo de dominio (User).
     */
    /*suspend fun obtenerUsuarios(): List<User> {
        // 1. Llama al endpoint GET de la lista
        val responseList = apiService.obtenerUsuarios()

        // 2. Mapea cada elemento de la lista al modelo de dominio de tu app
        return responseList.map { it.toDomain() }
    }*/

    /**
     * Obtiene un usuario específico por su ID y lo mapea al modelo de dominio (User).
     */
    suspend fun obtenerUsuarioPorId(id: Int): User {
        // 1. Llama al endpoint GET por ID
//        val response = apiService.obtenerUsuariosPorId(id)
        // 2. Transforma el DTO/ApiResponse al modelo de dominio usando el mapper
  //      return response.toDomain()
        val fakeUser = User(
            id = 1,
            name = "Camila",
            surname = "Rojas",
            email = "camila@gmail.cl",
            phone = "+56 9 1234 5678",
            rut = "12.345.678-9",
            rol = "CLIENTE",
            password = null
        )
        return fakeUser
    }
}