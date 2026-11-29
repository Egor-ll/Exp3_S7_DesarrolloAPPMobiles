package cl.duoc.veterinaria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.veterinaria.data.Cliente
import cl.duoc.veterinaria.data.Consulta
import cl.duoc.veterinaria.data.Mascota
import cl.duoc.veterinaria.data.InformeConsulta
import cl.duoc.veterinaria.data.Pedido
import cl.duoc.veterinaria.data.Producto
import cl.duoc.veterinaria.data.VeterinariaRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException

// Estado que la interfaz observa: datos, errores y mensajes de progreso.
data class ResumenState(
    val clientes: List<Cliente> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val mascotas: List<Mascota> = emptyList(),
    val consultas: List<Consulta> = emptyList(),
    val mensajeError: String? = null,
    val cargando: Boolean = true,
    val mensajeProgreso: String = "Cargando datos...",
    val mensajeExito: String? = null,
    val informe: List<InformeConsulta> = emptyList(),
    val informeCargando: Boolean = false,
    val informeGenerado: Boolean = false
) {
    val ultimoCliente: String get() = clientes.lastOrNull()?.nombre ?: "Aún no hay dueños"
}

// Une las acciones de la pantalla con las operaciones del repositorio.
class VeterinariaViewModel(private val repository: VeterinariaRepository) : ViewModel() {
    private val _resumen = MutableLiveData(ResumenState())
    val resumen: LiveData<ResumenState> = _resumen

    // La primera carga comienza al crear el ViewModel.
    init { viewModelScope.launch { actualizar("Cargando datos...") } }

    fun registrarCliente(nombre: String) = ejecutar("Guardando dueño...") { repository.registrarCliente(nombre) }
    fun registrarPedido(descripcion: String) = ejecutar("Actualizando pedidos...") { repository.registrarPedido(descripcion) }
    fun registrarMascota(nombre: String, especie: String) = ejecutar("Actualizando pacientes...") { repository.registrarMascota(nombre, especie) }
    fun registrarConsulta(motivo: String) = ejecutar("Generando resumen...") { repository.registrarConsulta(motivo) }

    fun generarInforme() {
        viewModelScope.launch {
            _resumen.value = _resumen.value?.copy(
                informeCargando = true,
                informeGenerado = false,
                mensajeError = null
            )
            try {
                val filas = repository.generarInforme()
                _resumen.value = _resumen.value?.copy(
                    informe = filas,
                    informeCargando = false,
                    informeGenerado = true
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _resumen.value = _resumen.value?.copy(
                    informeCargando = false,
                    mensajeError = error.message ?: "No se pudo generar el informe."
                )
            }
        }
    }

    fun limpiarMensajeExito() {
        _resumen.value = _resumen.value?.copy(mensajeExito = null)
    }

    private fun ejecutar(mensaje: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            // Informa el progreso y, al finalizar, vuelve a leer los datos para refrescar las listas.
            _resumen.value = _resumen.value?.copy(cargando = true, mensajeProgreso = mensaje, mensajeError = null, mensajeExito = null)
            try {
                accion()
                actualizar(mensaje)
                _resumen.value = _resumen.value?.copy(mensajeExito = "Registro guardado. Resumen actualizado.")
            } catch (error: IllegalArgumentException) {
                _resumen.value = _resumen.value?.copy(cargando = false, mensajeError = error.message ?: "Revisa los datos ingresados.")
            } catch (error: IllegalStateException) {
                _resumen.value = _resumen.value?.copy(cargando = false, mensajeError = error.message ?: "No se pudo completar la operación.")
            }
        }
    }

    private suspend fun actualizar(mensaje: String) {
        _resumen.value = _resumen.value?.copy(cargando = true, mensajeProgreso = mensaje)
        val datos = repository.obtenerDatos()
        // El repositorio de demostración trabaja en memoria; esta pausa permite ver el indicador.
        delay(450)
        _resumen.value = ResumenState(
            clientes = datos.clientes,
            productos = datos.productos,
            pedidos = datos.pedidos,
            mascotas = datos.mascotas,
            consultas = datos.consultas,
            cargando = false
        )
    }

    companion object {
        // Crea el ViewModel con el repositorio de ejemplo usado en esta actividad.
        fun factory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return VeterinariaViewModel(VeterinariaRepository()) as T
            }
        }
    }
}
