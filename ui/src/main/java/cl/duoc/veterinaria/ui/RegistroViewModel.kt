package cl.duoc.veterinaria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.veterinaria.domain.VeterinariaRepository
import cl.duoc.veterinaria.utils.validarDescripcion as validarDescripcionEntrada
import cl.duoc.veterinaria.utils.validarNombre as validarNombreEntrada
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class RegistroState(
    val cargando: Boolean = false,
    val mensajeProgreso: String = "",
    val mensajeError: String? = null,
    val mensajeExito: String? = null,
    val registroGuardado: Boolean = false
)

class RegistroViewModel(private val repository: VeterinariaRepository) : ViewModel() {
    private val _registro = MutableLiveData(RegistroState())
    val registro: LiveData<RegistroState> = _registro

    fun validarNombre(valor: String, etiqueta: String): String? = validarNombreEntrada(valor, etiqueta)
    fun validarDescripcion(valor: String, etiqueta: String): String? = validarDescripcionEntrada(valor, etiqueta)

    fun registrarCliente(nombre: String) = ejecutar("Guardando due\u00F1o...") { repository.registrarCliente(nombre) }
    fun registrarPedido(descripcion: String) = ejecutar("Actualizando pedidos...") { repository.registrarPedido(descripcion) }
    fun registrarMascota(nombre: String, especie: String) = ejecutar("Actualizando pacientes...") { repository.registrarMascota(nombre, especie) }
    fun registrarConsulta(motivo: String) = ejecutar("Guardando consulta...") { repository.registrarConsulta(motivo) }

    fun limpiarMensajeExito() { _registro.value = _registro.value?.copy(mensajeExito = null) }
    fun consumirRegistroGuardado() { _registro.value = _registro.value?.copy(registroGuardado = false) }

    private fun ejecutar(mensaje: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            _registro.value = RegistroState(cargando = true, mensajeProgreso = mensaje)
            try {
                accion()
                _registro.value = RegistroState(
                    mensajeExito = "Registro guardado. Actualizando resumen.",
                    registroGuardado = true
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _registro.value = RegistroState(mensajeError = error.message ?: "No se pudo completar el registro.")
            }
        }
    }
}