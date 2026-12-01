
package com.example.proyectomartini.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.data.repository.PerfilRemotoRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import com.example.proyectomartini.data.repository.ProfileRepository
import com.example.proyectomartini.data.repository.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EditProfileUiState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val tipoNegocio: String = "",
    val intereses: String = "",
    val foto: String = "",
    val nombreEmpresa: String = "",
    val direccionEmpresa: String = "",
    val cargoEmpresa: String = "",
    val descripcionEmpresa: String = "",
    val nombreError: String? = null,
    val correoError: String? = null,
    val telefonoError: String? = null,
    val negocioError: String? = null,
    val interesesError: String? = null,
    val guardadoExitoso: Boolean = false,
    val cargando: Boolean = true,
    val listo: Boolean = false,
    val guardando: Boolean = false,
    val errorRemoto: String? = null
)

class EditProfileViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = ProfileRepository(application)
    private val auth = AuthRepository(application)
    private val token = auth.obtenerToken()
    private val remoto = PerfilRemotoRepository { token }
    private var fotoServidor: String? = null
    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState = _uiState.asStateFlow()

    init { cargarPerfil() }

    fun cargarPerfil() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, listo = false, errorRemoto = null) }
            try {
                check(token != null && auth.obtenerToken() == token)
                val p = remoto.obtenerPerfil()
                check(auth.obtenerToken() == token)
                fotoServidor = p.foto.takeIf { it.isNotBlank() }
                _uiState.value = EditProfileUiState(
                    nombre = p.nombre, correo = p.correo, telefono = p.telefono,
                    tipoNegocio = p.tipoNegocio, intereses = p.intereses,
                    foto = repository.fotoLocal(), nombreEmpresa = p.nombreEmpresa,
                    direccionEmpresa = p.direccionEmpresa, cargoEmpresa = p.cargoEmpresa,
                    descripcionEmpresa = p.descripcionEmpresa, cargando = false, listo = true
                )
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, errorRemoto = "No se pudo cargar el perfil. Revisa la conexión o vuelve a iniciar sesión.") }
            }
        }
    }

    fun nuevoArchivoFoto(): java.io.File {
        check(token != null && auth.obtenerToken() == token)
        return repository.nuevoArchivoFoto()
    }

    fun cambiarNombre(valor: String) {
        _uiState.update {
            it.copy(
                nombre = valor,
                nombreError = null,
                guardadoExitoso = false
            )
        }
    }

    fun cambiarCorreo(valor: String) {
        _uiState.update {
            it.copy(
                correo = valor,
                correoError = null,
                guardadoExitoso = false
            )
        }
    }

    fun cambiarTelefono(valor: String) {
        _uiState.update {
            it.copy(
                telefono = valor,
                telefonoError = null,
                guardadoExitoso = false
            )
        }
    }

    fun cambiarNegocio(valor: String) {
        _uiState.update {
            it.copy(
                tipoNegocio = valor,
                negocioError = null,
                guardadoExitoso = false
            )
        }
    }

    fun cambiarIntereses(valor: String) {
        _uiState.update {
            it.copy(
                intereses = valor,
                interesesError = null,
                guardadoExitoso = false
            )
        }
    }

    fun agregarInteres(valor: String) {
        val nuevo = valor.trim()
        if (nuevo.isBlank() || nuevo.contains(",")) return

        val actuales = _uiState.value.intereses
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (actuales.any { it.equals(nuevo, ignoreCase = true) }) return

        cambiarIntereses((actuales + nuevo).joinToString(", "))
    }

    fun eliminarInteres(valor: String) {
        val restantes = _uiState.value.intereses
            .split(",")
            .map { it.trim() }
            .filter {
                it.isNotEmpty() && !it.equals(valor, ignoreCase = true)
            }

        cambiarIntereses(restantes.joinToString(", "))
    }

    fun cambiarFoto(ruta: String) {
        _uiState.update {
            it.copy(foto = ruta, guardadoExitoso = false)
        }
    }

    fun cambiarNombreEmpresa(valor: String) {
        _uiState.update {
            it.copy(nombreEmpresa = valor, guardadoExitoso = false)
        }
    }

    fun cambiarDireccionEmpresa(valor: String) {
        _uiState.update {
            it.copy(direccionEmpresa = valor, guardadoExitoso = false)
        }
    }

    fun cambiarCargoEmpresa(valor: String) {
        _uiState.update {
            it.copy(cargoEmpresa = valor, guardadoExitoso = false)
        }
    }

    fun cambiarDescripcionEmpresa(valor: String) {
        _uiState.update {
            it.copy(descripcionEmpresa = valor, guardadoExitoso = false)
        }
    }

    fun guardarPerfil() {
        val estado = _uiState.value
        if (!estado.listo || estado.guardando) return

        val nombreError = if (estado.nombre.trim().length < 2) {
            "Ingresa un nombre válido"
        } else null

        val correoError = if (
            !Patterns.EMAIL_ADDRESS
                .matcher(estado.correo.trim())
                .matches()
        ) {
            "Ingresa un correo válido"
        } else null

        val telefonoError = if (
            !Regex("""^\+?[0-9]{8,15}$""")
                .matches(estado.telefono.trim().replace(" ", ""))
        ) {
            "Ingresa un teléfono válido"
        } else null

        val negocioError = if (estado.tipoNegocio.isBlank()) {
            "Ingresa tu tipo de negocio"
        } else null

        val interesesError = if (estado.intereses.isBlank()) {
            "Agrega al menos un interés"
        } else null

        val valido = listOf(
            nombreError,
            correoError,
            telefonoError,
            negocioError,
            interesesError
        ).all { it == null }

        _uiState.update {
            it.copy(
                nombreError = nombreError,
                correoError = correoError,
                telefonoError = telefonoError,
                negocioError = negocioError,
                interesesError = interesesError,
                guardadoExitoso = false, errorRemoto = null
            )
        }

        if (!valido) return
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            try {
                check(token != null && auth.obtenerToken() == token)
                val actualizado = remoto.guardarPerfil(
                UserProfile(
                    nombre = estado.nombre.trim(),
                    correo = estado.correo.trim(),
                    telefono = estado.telefono.trim(),
                    tipoNegocio = estado.tipoNegocio.trim(),
                    intereses = estado.intereses.trim(),
                    foto = estado.foto,
                    nombreEmpresa = estado.nombreEmpresa.trim(),
                    direccionEmpresa = estado.direccionEmpresa.trim(),
                    cargoEmpresa = estado.cargoEmpresa.trim(),
                    descripcionEmpresa = estado.descripcionEmpresa.trim()
                ), fotoServidor
                )
                check(auth.obtenerToken() == token)
                fotoServidor = actualizado.foto.takeIf { it.isNotBlank() }
                repository.guardarPerfil(actualizado.copy(foto = estado.foto))
                _uiState.update { it.copy(guardadoExitoso = true) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                _uiState.update { it.copy(errorRemoto = "No se pudo confirmar el guardado. Revisa la conexión y vuelve a intentar.") }
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }
}
