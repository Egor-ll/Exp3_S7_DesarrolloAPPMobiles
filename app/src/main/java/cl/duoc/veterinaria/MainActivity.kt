package cl.duoc.veterinaria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.veterinaria.ui.ResumenScreen
import cl.duoc.veterinaria.ui.VeterinariaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // El ViewModel conserva el estado de la clínica mientras se usa la pantalla.
            val vm: VeterinariaViewModel = viewModel(factory = VeterinariaViewModel.factory())
            ResumenScreen(viewModel = vm)
        }
    }
}
