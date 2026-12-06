package cl.duoc.veterinaria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.veterinaria.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ResumenState(
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val mascotas: List<Mascota> = emptyList(),
    val consultas: List<Consulta> = emptyList(),
    val mensajeError: String? = null,
    val cargando: Boolean = true,
    val mensajeProgreso: String = "Cargando datos..."
) {
    val ultimoCliente: String get() = clientes.lastOrNull()?.nombre ?: "A\u00FAn no hay due\u00F1os"
}

class MainViewModel(private val repository: VeterinariaRepository) : ViewModel() {
    private val _resumen = MutableLiveData(ResumenState())
    val resumen: LiveData<ResumenState> = _resumen

    init { actualizar() }

    fun actualizar() {
        viewModelScope.launch {
            _resumen.value = _resumen.value?.copy(cargando = true, mensajeProgreso = "Cargando datos...", mensajeError = null)
            try {
                val datos = repository.obtenerDatos()
                delay(450)
                _resumen.value = ResumenState(
                    clientes = datos.clientes,
                    pedidos = datos.pedidos,
                    mascotas = datos.mascotas,
                    consultas = datos.consultas,
                    cargando = false
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _resumen.value = _resumen.value?.copy(
                    cargando = false,
                    mensajeError = error.message ?: "No se pudieron cargar los datos."
                )
            }
        }
    }
}