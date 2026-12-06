package cl.duoc.veterinaria.domain

import cl.duoc.veterinaria.utils.exigirValido
import cl.duoc.veterinaria.utils.validarCantidad
import cl.duoc.veterinaria.utils.validarDescripcion
import cl.duoc.veterinaria.utils.validarNombre

data class Cliente(val id: Int, val nombre: String, val telefono: String = "") {
    init { exigirValido(validarNombre(nombre, "El nombre del dueño")) }
}

data class Producto(val id: Int, val nombre: String, val precio: Int) {
    init {
        exigirValido(validarDescripcion(nombre, "El nombre del producto"))
        require(precio >= 0) { "El precio no puede ser negativo." }
    }

    fun calcularCosto(cantidad: Int): Int {
        validarCantidad(cantidad)
        return Math.multiplyExact(precio, cantidad)
    }
}

data class Pedido(
    val id: Int,
    val clienteId: Int,
    val productoId: Int,
    val descripcion: String,
    val cantidad: Int,
    val total: Int
) {
    init {
        exigirValido(validarDescripcion(descripcion, "La descripción del pedido"))
        validarCantidad(cantidad)
        require(total >= 0) { "El total no puede ser negativo." }
    }
}

// clienteId vincula la mascota con su dueño y permite armar el informe.
data class Mascota(val id: Int, val nombre: String, val especie: String, val clienteId: Int) {
    init {
        exigirValido(validarNombre(nombre, "El nombre de la mascota"))
        exigirValido(validarNombre(especie, "La especie"))
    }
}

// mascotaId vincula cada consulta con la mascota atendida.
data class Consulta(val id: Int, val mascotaId: Int, val motivo: String, val costo: Int) {
    init {
        exigirValido(validarDescripcion(motivo, "El motivo de consulta"))
        require(costo >= 0) { "El costo no puede ser negativo." }
    }
}

// Fila lista para presentar una consulta junto a su mascota y responsable.
data class InformeConsulta(
    val id: Int,
    val mascota: String,
    val duenio: String,
    val consulta: String
)

data class DatosVeterinaria(
    val clientes: List<Cliente>,
    val productos: List<Producto>,
    val pedidos: List<Pedido>,
    val mascotas: List<Mascota>,
    val consultas: List<Consulta>
)
