package cl.duoc.veterinaria.domain

/** Contrato de acceso a datos para la capa de presentacion. */
interface VeterinariaRepository {
    suspend fun obtenerDatos(): DatosVeterinaria
    suspend fun generarInforme(): List<InformeConsulta>
    suspend fun registrarCliente(nombre: String)
    suspend fun registrarPedido(descripcion: String)
    suspend fun registrarMascota(nombre: String, especie: String)
    suspend fun registrarConsulta(motivo: String)
}
