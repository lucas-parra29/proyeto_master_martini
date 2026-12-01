package com.example.proyectomartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomartini.data.remote.*
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.ui.screens.ContenidoDemo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FavoritosViewModel(app: Application) : AndroidViewModel(app) {
    private val auth = AuthRepository(app)
    private val mutex = Mutex()
    private val _favoritos = MutableStateFlow<List<FavoritoDto>>(emptyList())
    val favoritos = _favoritos.asStateFlow()
    private val _titulos = MutableStateFlow<Set<String>>(emptySet())
    val titulosFavoritos = _titulos.asStateFlow()
    private val _catalogo = MutableStateFlow<List<ContenidoDemo>>(emptyList())
    val catalogo = _catalogo.asStateFlow()
    private val _categorias = MutableStateFlow(listOf("Todas"))
    val categorias = _categorias.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()
    private var sesion: String? = null

    private fun limpiar() {
        _favoritos.value = emptyList(); _titulos.value = emptySet()
        _catalogo.value = emptyList(); _categorias.value = listOf("Todas")
    }
    private fun actualizar(lista: List<FavoritoDto>) {
        _favoritos.value = lista
        _titulos.value = lista.map { it.tipo + ":" + it.contenidoId }.toSet()
    }
    private fun ejecutar(accion: suspend (MartiniApi, String) -> Unit) {
        viewModelScope.launch {
            mutex.withLock {
                val token = auth.obtenerToken()
                if (sesion != token) { limpiar(); sesion = token }
                if (token == null) { _error.value = "Inicia sesion"; return@withLock }
                _cargando.value = true; _error.value = null
                try {
                    val api = RetrofitClient.crear { token }.create(MartiniApi::class.java)
                    accion(api, token)
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { _error.value = "No se pudo completar la operacion. Reintenta." }
                finally {
                    if (auth.obtenerToken() != token) limpiar()
                    _cargando.value = false
                }
            }
        }
    }
    fun cargar(catalogoCompleto: Boolean) = ejecutar { api, token ->
        if (catalogoCompleto) {
            val cats = api.categorias()
            val recetas = api.recetas().map { r -> ContenidoDemo(r.titulo, "RECETA", "Preparación paso a paso", nivelVisible(r.nivel), r.categoria.nombre, recetaId = r.id, imagenUrl = r.imagenUrl, consultaImagen = r.consultaImagen, contenidoId = r.id) }
            val videos = api.videos().map { v -> ContenidoDemo(v.titulo, "VIDEO", "YouTube", nivelVisible(v.nivel), v.categoria.nombre, videoId = v.youtubeId, busquedaVideo = v.busquedaVideo, consultaImagen = if (v.youtubeId == null) v.busquedaVideo else null, contenidoId = v.id) }
            if (auth.obtenerToken() == token) { _categorias.value = listOf("Todas") + cats.map { it.nombre }; _catalogo.value = recetas + videos }
        }
        val lista = api.favoritos()
        if (auth.obtenerToken() == token) actualizar(lista)
    }
    fun alternar(c: ContenidoDemo) = ejecutar { api, token ->
        val actual = api.favoritos().find { it.tipo == c.tipo && it.contenidoId == c.contenidoId }
        if (actual != null) api.quitar(actual.id) else api.agregar(FavoritoEntrada(c.tipo, c.contenidoId))
        val lista = api.favoritos()
        if (auth.obtenerToken() == token) actualizar(lista)
    }
    fun quitar(id: Long) = ejecutar { api, token ->
        api.quitar(id)
        val lista = api.favoritos()
        if (auth.obtenerToken() == token) actualizar(lista)
    }
}
