package com.example.beebeauty.data.repository

import com.example.beebeauty.data.api.ClienteApiService
import com.example.beebeauty.data.models.*
import com.example.beebeauty.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ClienteRepository(private val apiService: ClienteApiService) {
    suspend fun getClientesStats(): Resource<ClienteStatsResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getClientesStats()
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error(response.message() ?: "Error al obtener estadísticas")
                }
            } catch (e: Exception) {
                Resource.Error("Fallo de conexión: ${e.localizedMessage}")
            }
        }
    }

    suspend fun getClientes(searchKeyword: String? = null): Resource<List<Cliente>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getClientes(searchKeyword)
                if (response.isSuccessful && response.body() != null) {
                    val respCliente = response.body()!!
                    if (respCliente.success) {
                        Resource.Success(respCliente.data)
                    } else {
                        Resource.Error("Error al obtener clientes")
                    }
                } else {
                    Resource.Error(response.message() ?: "Error de servidor")
                }
            } catch (e: Exception) {
                Resource.Error("Fallo de conexión: ${e.localizedMessage}")
            }
        }
    }

    suspend fun getClienteById(idCliente: Int): Resource<Cliente> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getClienteById(idCliente)
                if (response.isSuccessful && response.body() != null) {
                    val respClienteUnico = response.body()!!
                    if (respClienteUnico.success) {
                        Resource.Success(respClienteUnico.data)
                    } else {
                        Resource.Error("Cliente no encontrado")
                    }
                } else {
                    Resource.Error(response.message() ?: "Error de servidor")
                }
            } catch (e: Exception) {
                Resource.Error("Fallo de conexión: ${e.localizedMessage}")
            }
        }
    }

    suspend fun createCliente(payload: ClientePayload): Resource<Cliente> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.createCliente(payload)
                if (response.isSuccessful && response.body() != null) {
                    val respStore = response.body()!!
                    if (respStore.success) {
                        Resource.Success(respStore.data)
                    } else {
                        Resource.Error(respStore.message)
                    }
                } else {
                    Resource.Error(response.message() ?: "Error al crear cliente")
                }
            } catch (e: Exception) {
                Resource.Error("Fallo de conexión: ${e.localizedMessage}")
            }
        }
    }

    suspend fun updateCliente(idCliente: Int, payload: ClientePayload): Resource<Cliente> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateCliente(idCliente, payload)
                if (response.isSuccessful && response.body() != null) {
                    val respGeneric = response.body()!!
                    if (respGeneric.success && respGeneric.data != null) {
                        Resource.Success(respGeneric.data)
                    } else {
                        Resource.Error(respGeneric.message)
                    }
                } else {
                    Resource.Error(response.message() ?: "Error al actualizar")
                }
            } catch (e: Exception) {
                Resource.Error("Fallo de conexión: ${e.localizedMessage}")
            }
        }
    }

    suspend fun deleteCliente(idCliente: Int): Resource<String> {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("ClienteRepo", "🔵 Intentando eliminar cliente ID: $idCliente")

                val response = apiService.deleteCliente(idCliente)

                android.util.Log.d("ClienteRepo", "🔵 Response code: ${response.code()}")

                when {
                    response.isSuccessful && response.body() != null -> {
                        val respGeneric = response.body()!!
                        if (respGeneric.success) {
                            Resource.Success(respGeneric.message)
                        } else {
                            Resource.Error(respGeneric.message)
                        }
                    }
                    response.code() == 409 -> {
                        // ✅ Código 409 = Conflicto (tiene citas asociadas)
                        android.util.Log.e("ClienteRepo", "⚠️ Conflicto 409: Cliente tiene citas")
                        Resource.Error("No se puede eliminar. El cliente tiene citas asociadas.")
                    }
                    else -> {
                        // Otros errores
                        android.util.Log.e("ClienteRepo", "❌ Error código: ${response.code()}")
                        Resource.Error("Error al eliminar cliente")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ClienteRepo", "❌ Exception: ${e.message}", e)
                Resource.Error("Error de conexión: ${e.localizedMessage}")
            }
        }
    }
}