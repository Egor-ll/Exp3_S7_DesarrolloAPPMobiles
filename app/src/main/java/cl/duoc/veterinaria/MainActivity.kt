package cl.duoc.veterinaria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.veterinaria.data.InMemoryVeterinariaRepository
import cl.duoc.veterinaria.domain.VeterinariaRepository
import cl.duoc.veterinaria.ui.ConsultaViewModel
import cl.duoc.veterinaria.ui.MainViewModel
import cl.duoc.veterinaria.ui.RegistroViewModel
import cl.duoc.veterinaria.ui.ResumenScreen

class MainActivity : ComponentActivity() {
    private val repository: VeterinariaRepository by lazy { InMemoryVeterinariaRepository() }
    private val factory: VeterinariaViewModelFactory by lazy { VeterinariaViewModelFactory(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val mainViewModel: MainViewModel = viewModel(factory = factory)
            val registroViewModel: RegistroViewModel = viewModel(factory = factory)
            val consultaViewModel: ConsultaViewModel = viewModel(factory = factory)
            ResumenScreen(mainViewModel, registroViewModel, consultaViewModel)
        }
    }
}

private class VeterinariaViewModelFactory(
    private val repository: VeterinariaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel = when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository)
            modelClass.isAssignableFrom(RegistroViewModel::class.java) -> RegistroViewModel(repository)
            modelClass.isAssignableFrom(ConsultaViewModel::class.java) -> ConsultaViewModel(repository)
            else -> throw IllegalArgumentException("ViewModel no soportado: ${modelClass.name}")
        }
        return viewModel as T
    }
}