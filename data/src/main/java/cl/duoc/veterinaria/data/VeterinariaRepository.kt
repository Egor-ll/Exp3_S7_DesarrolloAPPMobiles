package cl.duoc.veterinaria.data

import cl.duoc.veterinaria.domain.*

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import cl.duoc.veterinaria.utils.normalizarEspacios

/** Repositorio de demostración en memoria para la actividad. */
class InMemoryVeterinariaRepository : VeterinariaRepository {
    private val clientes = mutableListOf(
        Cliente(1, "Camila Rojas", "+56 9 1111 2222"),
        Cliente(2, "Diego Muñoz", "+56 9 3333 4444")
    )
    private val productos = mutableListOf(
        Producto(1, "Consulta general", 25000),
        Producto(2, "Alimento premium", 18990),
        Producto(3, "Antiparasitario", 12990)
    )
    private val pedidos = mutableListOf(
        Pedido(1, 1, 2, "Alimento premium", 1, 18990),
        Pedido(2, 2, 1, "Consulta general", 1, 25000),
        Pedido(3, 1, 3, "Antiparasitario", 1, 12990)
    )
    private val mascotas = mutableListOf(
        Mascota(1, "Luna", "Perro", 1),
        Mascota(2, "Michi", "Gato", 2),
        Mascota(3, "Toby", "Perro", 1)
    )
    private val consultas = mutableListOf(
        Consulta(1, 1, "Control anual", 25000),
        Consulta(2, 2, "Vacunación", 18000),
        Consulta(3, 3, "Revisión general", 25000)
    )

    override suspend fun obtenerDatos(): DatosVeterinaria = withContext(Dispatchers.IO) {
        // Entrega copias de las listas para que la interfaz no acceda a las listas mutables.
        DatosVeterinaria(clientes.toList(), productos.toList(), pedidos.toList(), mascotas.toList(), consultas.toList())
    }

    override suspend fun generarInforme(): List<InformeConsulta> = withContext(Dispatchers.IO) {
        // La pausa hace visible el progreso en este repositorio de demostración en memoria.
        delay(700)
        consultas.map { consulta ->
            val mascota = mascotas.firstOrNull { it.id == consulta.mascotaId }
            val duenio = mascota?.let { paciente ->
                clientes.firstOrNull { it.id == paciente.clienteId }
            }
            InformeConsulta(
                id = consulta.id,
                mascota = mascota?.nombre ?: "Mascota no encontrada",
                duenio = duenio?.nombre ?: "Dueño no encontrado",
                consulta = consulta.motivo
            )
        }
    }

    override suspend fun registrarCliente(nombre: String) = withContext(Dispatchers.IO) {
        clientes += Cliente((clientes.maxOfOrNull { it.id } ?: 0) + 1, nombre.normalizarEspacios())
    }

    override suspend fun registrarPedido(descripcion: String) = withContext(Dispatchers.IO) {
        // En este ejemplo, el pedido queda asociado al último dueño y al primer producto.
        val cliente = clientes.lastOrNull() ?: error("Registra un dueño antes de crear un pedido.")
        val producto = productos.first()
        val cantidad = 1
        pedidos += Pedido(
            id = (pedidos.maxOfOrNull { it.id } ?: 0) + 1,
            clienteId = cliente.id,
            productoId = producto.id,
            descripcion = descripcion.normalizarEspacios(),
            cantidad = cantidad,
            total = producto.calcularCosto(cantidad)
        )
    }

    override suspend fun registrarMascota(nombre: String, especie: String) = withContext(Dispatchers.IO) {
        // La mascota nueva se relaciona con el dueño registrado más recientemente.
        val cliente = clientes.lastOrNull() ?: error("Registra un dueño antes de agregar una mascota.")
        mascotas += Mascota((mascotas.maxOfOrNull { it.id } ?: 0) + 1, nombre.normalizarEspacios(), especie.normalizarEspacios(), cliente.id)
    }

    override suspend fun registrarConsulta(motivo: String) = withContext(Dispatchers.IO) {
        // La consulta se asocia a la última mascota para mantener el vínculo del informe.
        val mascota = mascotas.lastOrNull() ?: error("Agrega una mascota antes de registrar una consulta.")
        val costo = productos.first().calcularCosto(1)
        consultas += Consulta((consultas.maxOfOrNull { it.id } ?: 0) + 1, mascota.id, motivo.normalizarEspacios(), costo)
    }
}
