package cl.duoc.veterinaria.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.veterinaria.domain.InformeConsulta
import cl.duoc.veterinaria.domain.Producto
import cl.duoc.veterinaria.domain.VeterinariaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class ConsultaState(
    val productos: List<Producto> = emptyList(),
    val filas: List<InformeConsulta> = emptyList(),
    val cargando: Boolean = false,
    val generado: Boolean = false,
    val mensajeError: String? = null
)

class ConsultaViewModel(private val repository: VeterinariaRepository) : ViewModel() {
    private val _consulta = MutableLiveData(ConsultaState())
    val consulta: LiveData<ConsultaState> = _consulta

    init {
        viewModelScope.launch {
            try {
                _consulta.value = _consulta.value?.copy(productos = repository.obtenerDatos().productos)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _consulta.value = _consulta.value?.copy(mensajeError = error.message ?: "No se pudo cargar el catalogo.")
            }
        }
    }

    fun generarInforme() {
        viewModelScope.launch {
            _consulta.value = _consulta.value?.copy(cargando = true, generado = false, mensajeError = null)
            try {
                val filas = repository.generarInforme()
                _consulta.value = _consulta.value?.copy(filas = filas, cargando = false, generado = true, mensajeError = null)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _consulta.value = _consulta.value?.copy(
                    cargando = false,
                    mensajeError = error.message ?: "No se pudo generar el informe."
                )
            }
        }
    }
}