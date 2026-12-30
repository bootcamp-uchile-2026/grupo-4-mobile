package com.example.lasobremesa.data.repository

import com.example.lasobremesa.data.model.CreateSubscriptionRequestDto
import com.example.lasobremesa.data.model.Subscription
import com.example.lasobremesa.data.model.UpdateSubscriptionRequestDto
import com.example.lasobremesa.data.model.UserSubscriptionResponseDto
import com.example.lasobremesa.data.network.LaSobremesaApiService
import com.example.lasobremesa.data.network.Mapper.UserSubscriptionDomain
import com.example.lasobremesa.data.network.Mapper.toDomain
import com.example.lasobremesa.data.network.Mapper.toLegacySubscription
import com.google.gson.Gson
import kotlin.jvm.java

class SuscripcionRepository(
    private val apiService: LaSobremesaApiService
) {
    suspend fun getSubscriptions(): Result<List<Subscription>> {
        return runCatching {
            apiService.obtenerSuscripciones().map { it.toDomain() }
        }
    }

    suspend fun getSubscriptionsWithMaxDeliveries(): Result<Pair<List<Subscription>, Map<String, Int>>> {
        return runCatching {
            val dtos = apiService.obtenerSuscripciones()
            val subscriptions = dtos.map { it.toDomain() }
            val maxDeliveriesById = dtos.associate { dto ->
                dto.id.orEmpty() to (dto.maxEntregas ?:1)
            }
            subscriptions to maxDeliveriesById
        }
    }

    suspend fun getSubscriptionById(id: String): Result<Subscription> {
        return runCatching {
            apiService.obtenerSuscripcionPorId(id).toDomain()
        }
    }
    //misuscripcion
    suspend fun getMySubscription(): Result<Subscription> {
        return runCatching {
            apiService.obtenerMiSuscripcion().toLegacySubscription()
        }
    }
    suspend fun getMySubscriptionDto(): Result<UserSubscriptionResponseDto?>{
        return runCatching{apiService.obtenerMiSuscripcion()}
    }
    suspend fun createMySubscription(
        request: CreateSubscriptionRequestDto
    ): Result<Subscription> = runCatchingApi {
        return runCatching {
            apiService.crearMiSuscripcion(request).toDomain()
        }
    }
    suspend fun updateMySubscription(
        request: UpdateSubscriptionRequestDto
    ): Result<Subscription> {
        return runCatching {
            apiService.actualizarMiSuscripcion(request).toDomain()
        }
    }
    suspend fun cancelMySubscription(): Result<Unit> {
        return runCatching {
            val response = apiService.cancelarMiSuscripcion()
            if (!response.isSuccessful){
                error("HTTP ${response.code()}")
            }
            Unit
        }
    }
    private inline fun <T> runCatchingApi(
        gson: Gson = Gson(),
        block: () -> T
    ): Result<T> = try {
        Result.success(block())
    } catch (e: retrofit2.HttpException) {
        val err = mapHttpError(e.code(), e.response()?.errorBody()?.string(), gson)
        Result.failure(SuscripcionException(err, e))
    } catch (e: java.io.IOException) {
        Result.failure(SuscripcionException(SuscripcionError.SinConexion(), e))
    } catch (e: SuscripcionException) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun mapHttpError(
        code: Int,
        rawBody: String?,
        gson: Gson = Gson()
    ): SuscripcionError {
        val parsed = rawBody?.takeIf { it.isNotBlank() }?.let {
            runCatching { gson.fromJson(it, ApiErrorResponse::class.java) }.getOrNull()
        }
        val msg = parsed?.message?.takeIf { it.isNotBlank() }

        if (parsed?.error.equals("INACTIVE_SUBSCRIPTION_EXISTS", ignoreCase = true)) {
            return SuscripcionError.SuscripcionInactivaExistente(
                msg ?: "Ya existe una suscripción inactiva para este país."
            )
        }

        return when (code) {
            400 -> SuscripcionError.Validacion(
                mensaje = msg?.takeIf { it.isNotBlank() && !it.contains("HTTP 400", ignoreCase = true)&& !it.contains("Bad Request", ignoreCase = true) }
                    ?: "Selección incompatible con el plan. Revisa kit o regalos",
                campo = parsed?.campo
            )
            401 -> SuscripcionError.NoAutenticado
            403 -> SuscripcionError.Prohibido(msg ?: "Solo para clientes.")
            404 -> SuscripcionError.NoEncontrado(msg ?: "Suscripción o recurso no encontrado.")
            409 -> SuscripcionError.SuscripcionInactivaExistente(
                msg ?: "Ya existe una suscripción activa"
            )
            else -> SuscripcionError.Inesperado(
                mensaje = msg ?: "Error HTTP $code.",
                requestId = parsed?.requestId
            )
        }
    }

} // fin class
