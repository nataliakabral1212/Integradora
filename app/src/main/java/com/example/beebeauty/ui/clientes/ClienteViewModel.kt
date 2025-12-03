package com.example.beebeauty.ui.clientes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.beebeauty.data.models.Cliente
import com.example.beebeauty.data.models.ClientePayload
import com.example.beebeauty.data.models.ClienteStatsResponse
import com.example.beebeauty.data.repository.ClienteRepository
import com.example.beebeauty.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClienteViewModel(private val repository: ClienteRepository) : ViewModel() {

    var clienteSeleccionado: Cliente? = null

    private val _statsState = MutableStateFlow<Resource<ClienteStatsResponse>>(Resource.Loading())
    val statsState: StateFlow<Resource<ClienteStatsResponse>> = _statsState

    private val _clientesListState = MutableStateFlow<Resource<List<Cliente>>>(Resource.Loading())
    val clientesListState: StateFlow<Resource<List<Cliente>>> = _clientesListState

    private val _deleteState = MutableStateFlow<Resource<String>?>(null)
    val deleteState: StateFlow<Resource<String>?> = _deleteState

    private val _saveState = MutableStateFlow<Resource<Cliente>?>(null)
    val saveState: StateFlow<Resource<Cliente>?> = _saveState

    private val _updateState = MutableStateFlow<Resource<Cliente>?>(null)
    val updateState: StateFlow<Resource<Cliente>?> = _updateState

    private var searchJob: Job? = null

    init {
        fetchClienteStats()
        fetchClientes()
    }

    // LECTURA
    fun fetchClienteStats() {
        viewModelScope.launch {
            _statsState.value = Resource.Loading()
            _statsState.value = repository.getClientesStats()
        }
    }

    fun onSearchQueryChanged(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500L)
            fetchClientes(query)
        }
    }

    fun fetchClientes(query: String? = null) {
        viewModelScope.launch {
            _clientesListState.value = Resource.Loading()
            _clientesListState.value = repository.getClientes(query)
        }
    }

    fun crearCliente(nombre: String, correo: String, telefono: String) {
        if (nombre.isBlank() || correo.isBlank() || telefono.isBlank()) {
            _saveState.value = Resource.Error("Por favor llena todos los campos")
            return
        }
        viewModelScope.launch {
            _saveState.value = Resource.Loading()
            val payload = ClientePayload(nombre, correo, telefono)
            val result = repository.createCliente(payload)
            _saveState.value = result

            if (result is Resource.Success) {
                fetchClientes()
                fetchClienteStats()
            }
        }
    }

    fun actualizarCliente(id: Int, nombre: String, correo: String, telefono: String) {
        if (nombre.isBlank() || correo.isBlank() || telefono.isBlank()) {
            _updateState.value = Resource.Error("Por favor llena todos los campos")
            return
        }
        viewModelScope.launch {
            _updateState.value = Resource.Loading()
            val payload = ClientePayload(nombre, correo, telefono)
            val result = repository.updateCliente(id, payload)
            _updateState.value = result

            if (result is Resource.Success) {
                fetchClientes()
                fetchClienteStats()
            }
        }
    }

    fun deleteCliente(idCliente: Int) {
        viewModelScope.launch {
            _deleteState.value = Resource.Loading()
            val result = repository.deleteCliente(idCliente)
            _deleteState.value = result

            if (result is Resource.Success) {
                fetchClientes()
                fetchClienteStats()
            }
        }
    }

    fun resetDeleteState() { _deleteState.value = null }
    fun resetSaveState() { _saveState.value = null }
    fun resetUpdateState() { _updateState.value = null }
}