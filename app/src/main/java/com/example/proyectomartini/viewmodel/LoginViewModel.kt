
package com.example.proyectomartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.data.repository.ProfileRepository
import com.example.proyectomartini.data.repository.ResultadoAuth
import com.example.proyectomartini.data.repository.ServiciosRepository
import com.example.proyectomartini.data.repository.UserProfile
import com.example.proyectomartini.utils.ValidadorFormulario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val correoError: String? = null,
    val passwordError: String? = null,
    val loginError: String? = null,
    val loginExitoso: Boolean = false,
    val cargando: Boolean = false
)

class LoginViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(application)
    private val profileRepository = ProfileRepository(application)
    private val serviciosRepository = ServiciosRepository(application)

    private val _uiState = MutableStateFlow(LoginUiState())

    val uiState: StateFlow<LoginUiState> =
        _uiState.asStateFlow()

    fun onCorreoChange(valor: String) {
        _uiState.update {
            it.copy(
                correo = valor,
                correoError = null,
                loginError = null
            )
        }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update {
            it.copy(
                password = valor,
                passwordError = null,
                loginError = null
            )
        }
    }

    fun iniciarSesion() {

        val estado = _uiState.value

        if (estado.cargando) return

        val correoLimpio =
            ValidadorFormulario.limpiarCorreo(estado.correo)

        val correoError =
            ValidadorFormulario.validarCorreo(correoLimpio)

        val passwordError =
            ValidadorFormulario.validarPasswordLogin(
                estado.password
            )

        if (correoError != null || passwordError != null) {

            _uiState.update {
                it.copy(
                    correo = correoLimpio,
                    correoError = correoError,
                    passwordError = passwordError,
                    loginExitoso = false
                )
            }

            return
        }

        _uiState.update {
            it.copy(
                correo = correoLimpio,
                cargando = true,
                loginError = null,
                loginExitoso = false
            )
        }

        viewModelScope.launch {

            try {

                when (
                    val resultado = authRepository.iniciarSesion(
                        correo = correoLimpio,
                        password = estado.password
                    )
                ) {

                    is ResultadoAuth.Exito -> {

                        val perfilLocal =
                            profileRepository.obtenerPerfil()

                        val mismoUsuario =
                            perfilLocal.correo.equals(
                                resultado.correo,
                                ignoreCase = true
                            )

                        try {

                            // Obtener perfil desde AWS
                            val remoto =
                                serviciosRepository.api.perfil()

                            val nombreEmpresa =
                                remoto.nombreEmpresa.orEmpty()

                            val tipoNegocio =
                                remoto.tipoNegocio.orEmpty()

                            val tieneEmpresa =
                                nombreEmpresa.isNotBlank() ||
                                        tipoNegocio.isNotBlank()

                            val perfilActualizado = UserProfile(

                                nombre = remoto.nombre.orEmpty()
                                    .ifBlank { resultado.nombre },

                                correo = remoto.correo.orEmpty()
                                    .ifBlank { resultado.correo },

                                telefono = remoto.telefono.orEmpty(),

                                tipoNegocio = tipoNegocio,

                                intereses = remoto.intereses.orEmpty(),

                                foto = if (
                                    mismoUsuario &&
                                    perfilLocal.foto.isNotBlank()
                                ) {
                                    perfilLocal.foto
                                } else {
                                    remoto.foto.orEmpty()
                                },

                                nombreEmpresa = nombreEmpresa,

                                direccionEmpresa =
                                    remoto.direccionEmpresa.orEmpty(),

                                cargoEmpresa =
                                    remoto.cargoEmpresa.orEmpty(),

                                descripcionEmpresa =
                                    remoto.descripcionEmpresa.orEmpty(),

                                tamanoEmpresa = if (mismoUsuario) {
                                    perfilLocal.tamanoEmpresa
                                } else {
                                    ""
                                },

                                rutEmpresa = if (mismoUsuario) {
                                    perfilLocal.rutEmpresa
                                } else {
                                    ""
                                },

                                declaraEmpresa = when {
                                    tieneEmpresa -> true
                                    mismoUsuario &&
                                            perfilLocal.declaraEmpresa == false -> false
                                    else -> null
                                }
                            )

                            // Actualizar almacenamiento local
                            profileRepository.guardarPerfil(
                                perfilActualizado
                            )

                        } catch (e: CancellationException) {
                            throw e

                        } catch (e: Exception) {

                            // Conservar los datos locales si
                            // el servicio de usuarios no responde.
                            if (!mismoUsuario) {

                                profileRepository.guardarPerfil(
                                    UserProfile(
                                        nombre = resultado.nombre,
                                        correo = resultado.correo
                                    )
                                )
                            }
                        }

                        _uiState.update {
                            it.copy(
                                loginExitoso = true,
                                password = "",
                                loginError = null
                            )
                        }
                    }

                    is ResultadoAuth.Error -> {

                        _uiState.update {
                            it.copy(
                                loginExitoso = false,
                                loginError = resultado.mensaje
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        loginExitoso = false,
                        loginError =
                            "No se pudo iniciar sesión. Intenta nuevamente."
                    )
                }

            } finally {

                _uiState.update {
                    it.copy(cargando = false)
                }
            }
        }
    }

    fun consumirLoginExitoso() {
        _uiState.update {
            it.copy(loginExitoso = false)
        }
    }
}
