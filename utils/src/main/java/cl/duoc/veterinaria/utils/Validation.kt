package cl.duoc.veterinaria.utils

import java.text.NumberFormat
import java.util.Locale

// Devuelve un mensaje si el nombre no cumple las reglas; null significa que es válido.
fun validarNombre(valor: String, etiqueta: String = "El nombre"): String? {
    val texto = valor.trim()
    if (texto.isEmpty()) return "$etiqueta no puede estar vacío."
    if (texto.length > 60) return "$etiqueta no puede superar 60 caracteres."
    if (!texto.all { it.isLetter() || it.isWhitespace() || it in "-'’." }) {
        return "$etiqueta solo puede contener letras, espacios, apóstrofes, puntos o guiones."
    }
    val partes = texto.split(Regex("[\\s.-]+" )).filter { it.isNotBlank() }
    if (partes.isEmpty() || partes.any { parte -> parte.count(Char::isLetter) < 2 }) {
        return "Escribe al menos dos letras en cada parte del nombre."
    }
    return null
}

// Comprueba textos como motivos de consulta, pedidos y nombres de productos.
fun validarDescripcion(valor: String, etiqueta: String = "La descripción"): String? {
    val texto = valor.trim()
    if (texto.isEmpty()) return "$etiqueta no puede estar vacía."
    if (texto.length < 3) return "$etiqueta debe tener al menos 3 caracteres."
    if (texto.length > 100) return "$etiqueta no puede superar 100 caracteres."
    if (texto.none(Char::isLetterOrDigit)) return "$etiqueta debe incluir letras o números."
    if (texto.any(Char::isISOControl)) return "$etiqueta contiene caracteres no permitidos."
    return null
}

// Convierte el resultado de una validación en una excepción si hay un error.
fun exigirValido(error: String?) {
    require(error == null) { error ?: "El valor ingresado no es válido." }
}

fun String.normalizarEspacios(): String = trim().replace(Regex("\\s+"), " ")

fun validarCantidad(cantidad: Int) {
    require(cantidad > 0) { "La cantidad debe ser mayor que cero." }
}

fun Long.toPesoChileno(): String = NumberFormat.getCurrencyInstance(Locale("es", "CL")).format(this)
fun Int.toPesoChileno(): String = toLong().toPesoChileno()
