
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

    private val profileRepository =
        ProfileRepository(application)

    private val serviciosRepository =
        ServiciosRepository(application)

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

                            // Obtener el perfil desde AWS.
                            val remoto =
                                serviciosRepository.api.perfil()

                            // Verificar que corresponde a la cuenta.
                            check(
                                remoto.correo.orEmpty().equals(
                                    resultado.correo,
                                    ignoreCase = true
                                )
                            ) {
                                "El perfil no corresponde a la cuenta"
                            }

                            val nombreEmpresa =
                                remoto.nombreEmpresa.orEmpty()

                            val tipoNegocio =
                                remoto.tipoNegocio.orEmpty()

                            // Priorizar la confirmacion del servidor.
                            val tieneEmpresa =
                                remoto.declaraEmpresa ?: when {

                                    nombreEmpresa.isNotBlank() ||
                                            tipoNegocio.isNotBlank() -> true

                                    mismoUsuario ->
                                        perfilLocal.declaraEmpresa

                                    else -> null
                                }

                            val perfilActualizado = UserProfile(

                                nombre = remoto.nombre.orEmpty()
                                    .ifBlank { resultado.nombre },

                                correo = resultado.correo,

                                telefono = remoto.telefono.orEmpty(),

                                tipoNegocio =
                                    if (tieneEmpresa == false) {
                                        ""
                                    } else {
                                        tipoNegocio
                                    },

                                intereses =
                                    remoto.intereses.orEmpty(),

                                // Conservar la foto local.
                                foto = if (
                                    mismoUsuario &&
                                    perfilLocal.foto.isNotBlank()
                                ) {
                                    perfilLocal.foto
                                } else {
                                    remoto.foto.orEmpty()
                                },

                                nombreEmpresa =
                                    if (tieneEmpresa == false) {
                                        ""
                                    } else {
                                        nombreEmpresa
                                    },

                                direccionEmpresa =
                                    if (tieneEmpresa == false) {
                                        ""
                                    } else {
                                        remoto.direccionEmpresa.orEmpty()
                                    },

                                cargoEmpresa =
                                    if (tieneEmpresa == false) {
                                        ""
                                    } else {
                                        remoto.cargoEmpresa.orEmpty()
                                    },

                                descripcionEmpresa =
                                    if (tieneEmpresa == false) {
                                        ""
                                    } else {
                                        remoto.descripcionEmpresa.orEmpty()
                                    },

                                // Recuperar el tamano desde MySQL.
                                tamanoEmpresa =
                                    if (tieneEmpresa == false) {
                                        ""
                                    } else {
                                        remoto.tamanoEmpresa
                                            ?: if (mismoUsuario) {
                                                perfilLocal.tamanoEmpresa
                                            } else {
                                                ""
                                            }
                                    },

                                // Recuperar el RUT desde MySQL.
                                rutEmpresa =
                                    if (tieneEmpresa == false) {
                                        ""
                                    } else {
                                        remoto.rutEmpresa
                                            ?: if (mismoUsuario) {
                                                perfilLocal.rutEmpresa
                                            } else {
                                                ""
                                            }
                                    },

                                declaraEmpresa = tieneEmpresa
                            )

                            // Guardar una copia local del perfil.
                            profileRepository.guardarPerfil(
                                perfilActualizado
                            )

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            // Conservar los datos de la cuenta
                            // si usuarios-service no responde.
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
