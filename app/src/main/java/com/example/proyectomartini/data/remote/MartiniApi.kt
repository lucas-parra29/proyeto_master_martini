package com.example.proyectomartini.data.remote

import retrofit2.http.*

data class CategoriaDto(val id: Long, val nombre: String, val codigo: String)
data class RecetaDto(val id: String, val titulo: String, val categoria: CategoriaDto, val nivel: String, val imagenUrl: String?, val consultaImagen: String?, val ingredientes: List<String>?, val pasos: List<String>?)
data class VideoDto(val id: String, val titulo: String, val categoria: CategoriaDto, val nivel: String, val youtubeId: String?, val busquedaVideo: String?)
data class FavoritoDto(val id: Long, val tipo: String, val contenidoId: String, val titulo: String, val fechaAgregado: String)
data class FavoritoEntrada(val tipo: String, val contenidoId: String)
data class LeccionDto(val indice: Int, val titulo: String, val descripcion: String)
data class CursoDto(val id: String, val titulo: String, val categoria: String, val nivel: String, val descripcion: String, val lecciones: List<LeccionDto>)
data class ProgresoDto(val lecciones: Set<String>)
data class PerfilDto(val id: Long, val nombre: String, val correo: String, val telefono: String?, val tipoNegocio: String?, val intereses: String?, val foto: String?, val nombreEmpresa: String?, val direccionEmpresa: String?, val cargoEmpresa: String?, val descripcionEmpresa: String?)
data class PerfilEntrada(val nombre: String, val telefono: String?, val tipoNegocio: String?, val intereses: String?, val foto: String?, val nombreEmpresa: String?, val direccionEmpresa: String?, val cargoEmpresa: String?, val descripcionEmpresa: String?)
data class RecordatorioDto(val id: Long, val titulo: String, val mensaje: String, val programadoPara: String, val activo: Boolean)
data class RecordatorioEntrada(val titulo: String, val mensaje: String, val programadoPara: String, val activo: Boolean)
interface MartiniApi {
 @GET("api/usuarios/me") suspend fun perfil(): PerfilDto
 @PUT("api/usuarios/me") suspend fun guardarPerfil(@Body body: PerfilEntrada): PerfilDto
 @GET("api/recetas/categorias") suspend fun categorias(): List<CategoriaDto>
 @GET("api/recetas") suspend fun recetas(@Query("categoria") categoria: String? = null, @Query("buscar") buscar: String? = null, @Query("nivel") nivel: String? = null): List<RecetaDto>
 @GET("api/recetas/{id}") suspend fun receta(@Path("id") id: String): RecetaDto
 @GET("api/videos") suspend fun videos(@Query("categoria") categoria: String? = null, @Query("buscar") buscar: String? = null, @Query("nivel") nivel: String? = null): List<VideoDto>
 @GET("api/videos/{id}") suspend fun video(@Path("id") id: String): VideoDto
 @GET("api/favoritos") suspend fun favoritos(): List<FavoritoDto>
 @POST("api/favoritos") suspend fun agregar(@Body body: FavoritoEntrada): FavoritoDto
 @DELETE("api/favoritos/{id}") suspend fun quitar(@Path("id") id: Long)
 @GET("api/cursos") suspend fun cursos(): List<CursoDto>
 @GET("api/cursos/{id}") suspend fun curso(@Path("id") id: String): CursoDto
 @GET("api/cursos/{id}/lecciones") suspend fun lecciones(@Path("id") id: String): List<LeccionDto>
 @GET("api/cursos/progreso") suspend fun progreso(): ProgresoDto
 @POST("api/cursos/progreso") suspend fun progreso(@Body body: ProgresoDto): ProgresoDto
 @POST("api/me/aprendizaje/sincronizar") suspend fun sincronizar(@Body body: ProgresoDto): ProgresoDto
 @GET("api/notificaciones") suspend fun recordatorios(): List<RecordatorioDto>
 @POST("api/notificaciones") suspend fun crear(@Body body: RecordatorioEntrada): RecordatorioDto
 @PUT("api/notificaciones/{id}") suspend fun actualizar(@Path("id") id: Long,@Body body: RecordatorioEntrada): RecordatorioDto
 @DELETE("api/notificaciones/{id}") suspend fun eliminar(@Path("id") id: Long)
}

fun nivelVisible(nivel: String): String = when (nivel) {
    "BASICO" -> "Básico"
    "INTERMEDIO" -> "Intermedio"
    "AVANZADO" -> "Avanzado"
    else -> nivel
}
