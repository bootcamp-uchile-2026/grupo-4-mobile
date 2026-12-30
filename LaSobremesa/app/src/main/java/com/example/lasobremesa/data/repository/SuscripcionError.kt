package com.example.lasobremesa.data.repository

import org.json.JSONObject

data class ApiErrorResponse(
    val statusCode: Int? = null,
    val error: String? = null,
    val message: String? = null,
    val path: String? = null,
    val requestId: String? = null,
    val campo: String? = null
) {
    companion object {
        fun fromJson(rawBody: String?): ApiErrorResponse? {
            if (rawBody.isNullOrBlank()) return null
            return runCatching {
                val json = JSONObject(rawBody)
                ApiErrorResponse(
                    statusCode = json.optInt("statusCode").takeIf { json.has("statusCode") },
                    error = json.optString("error").takeIf { it.isNotBlank() },
                    message = json.optString("message").takeIf { it.isNotBlank() },
                    path = json.optString("path").takeIf { it.isNotBlank() },
                    requestId = json.optString("requestId").takeIf { it.isNotBlank() },
                    campo = json.optString("campo").takeIf { it.isNotBlank() }
                )
            }.getOrNull()
        }
    }
}

sealed class SuscripcionError(open val mensaje: String) {
    data class Validacion(
        override val mensaje: String,
        val campo: String? = null
    ) : SuscripcionError(mensaje)

    data object NoAutenticado : SuscripcionError("Se requiere autenticación.")

    data class Prohibido(
        override val mensaje: String
    ) : SuscripcionError(mensaje)

    data class NoEncontrado(
        override val mensaje: String
    ) : SuscripcionError(mensaje)

    data class SuscripcionInactivaExistente(
        override val mensaje: String
    ) : SuscripcionError(mensaje)

    data class SinConexion(
        override val mensaje: String = "Sin conexión o tiempo de espera agotado."
    ) : SuscripcionError(mensaje)

    data class Inesperado(
        override val mensaje: String,
        val requestId: String? = null
    ) : SuscripcionError(mensaje)
}

class SuscripcionException(
    val error: SuscripcionError,
    cause: Throwable? = null
) : Exception(error.mensaje, cause)