
package com.example.proyectomartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomartini.data.remote.PerfilRemoto
import com.example.proyectomartini.data.remote.PerfilActualizacion
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.data.repository.ServiciosRepository
import com.example.proyectomartini.data.repository.ProfileRepository
import com.example.proyectomartini.data.repository.UserProfile
import com.example.proyectomartini.data.repository.ResultadoAuth
import com.example.proyectomartini.utils.ValidadorFormulario
import com.example.proyectomartini.utils.PerfilCompleto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class RegisterUiState(
    val paso: Int = 0,
    val perfil: PerfilRemoto = PerfilRemoto(),
    val password: String = "",
    val confirmacion: String = "",
    val errores: Map<String, String> = emptyMap(),
    val mensaje: String? = null,
    val terminado: Boolean = false,
    val cargando: Boolean = false
)

class RegisterViewModel internal constructor(
    application: Application,
    private val auth: AuthRepository
) : AndroidViewModel(application) {

    constructor(application: Application) :
            this(application, AuthRepository(application))

    private val servicios = ServiciosRepository(application)
    private val perfiles = ProfileRepository(application)

    private val state = MutableStateFlow(RegisterUiState())

    private var cuentaCreada: String? = null

    val uiState = state.asStateFlow()

    fun modificar(
        cambio: (RegisterUiState) -> RegisterUiState
    ) {

        if (state.value.cargando || state.value.terminado) return

        state.update {
            cambio(it).copy(
                errores = emptyMap(),
                mensaje = null
            )
        }
    }

    fun volver() {

        if (cuentaCreada != null) {

            state.update {
                it.copy(
                    mensaje = "Tu cuenta ya fue creada. Completa el guardado de tus intereses."
                )
            }

            return
        }

        modificar {
            it.copy(
                paso = (it.paso - 1).coerceAtLeast(0)
            )
        }
    }

    fun omitirIntereses() {

        if (
            state.value.paso != 1 ||
            state.value.cargando ||
            state.value.terminado
        ) return

        modificar {
            it.copy(
                perfil = it.perfil.copy(intereses = "")
            )
        }

        continuar()
    }

    fun continuar() {

        val actual = state.value

        if (actual.cargando || actual.terminado) return

        // Primera etapa: datos personales.
        if (actual.paso == 0) {

            val perfil = actual.perfil

            val errores = listOf(

                "nombre" to ValidadorFormulario
                    .validarNombre(perfil.nombre),

                "correo" to ValidadorFormulario
                    .validarCorreo(perfil.correo.trim()),

                "password" to ValidadorFormulario
                    .validarPasswordRegistro(actual.password),

                "confirmacion" to ValidadorFormulario
                    .validarConfirmarPassword(
                        actual.password,
                        actual.confirmacion
                    )

            ).mapNotNull { (campo, error) ->
                error?.let { campo to it }
            }.toMap()

            if (errores.isNotEmpty()) {

                state.update {
                    it.copy(errores = errores)
                }

                return
            }

            modificar {
                it.copy(paso = 1)
            }

            return
        }

        // Segunda etapa: intereses profesionales.
        val p = actual.perfil

        val correo = p.correo.trim().lowercase()

        val interesesSeleccionados =
            PerfilCompleto.intereses(p.intereses)

        val interesesTexto =
            interesesSeleccionados.joinToString(", ")

        state.update {
            it.copy(
                cargando = true,
                mensaje = null
            )
        }

        viewModelScope.launch {

            try {

                // Evitar duplicar una cuenta si el
                // registro anterior quedo incompleto.

                val resultado = if (cuentaCreada == correo) {

                    auth.iniciarSesion(
                        correo,
                        actual.password
                    )

                } else {

                    auth.registrar(
                        p.nombre.trim(),
                        correo,
                        actual.password
                    )
                }

                when (resultado) {

                    is ResultadoAuth.Exito -> {

                        cuentaCreada = correo

                        check(
                            auth.correoSesion() == correo
                        ) {
                            "La sesión no corresponde al registro"
                        }

                        // Obtener el perfil creado en AWS.

                        val remoto = servicios.api.perfil()

                        check(
                            remoto.correo.orEmpty()
                                .equals(correo, ignoreCase = true)
                        ) {
                            "El perfil no corresponde a la cuenta"
                        }

                        // Guardar los intereses sin sobrescribir
                        // los datos empresariales existentes.

                        servicios.api.editar(

                            PerfilActualizacion(

                                nombre = p.nombre.trim(),

                                telefono =
                                    remoto.telefono.orEmpty(),

                                tipoNegocio =
                                    remoto.tipoNegocio.orEmpty(),

                                intereses = interesesTexto,

                                foto = remoto.foto,

                                nombreEmpresa =
                                    remoto.nombreEmpresa.orEmpty(),

                                direccionEmpresa =
                                    remoto.direccionEmpresa.orEmpty(),

                                cargoEmpresa =
                                    remoto.cargoEmpresa.orEmpty(),

                                descripcionEmpresa =
                                    remoto.descripcionEmpresa.orEmpty(),

                                tamanoEmpresa =
                                    remoto.tamanoEmpresa,

                                rutEmpresa =
                                    remoto.rutEmpresa,

                                declaraEmpresa =
                                    remoto.declaraEmpresa
                            )
                        )

                        // Confirmar los datos guardados en MySQL.

                        val confirmado =
                            servicios.api.perfil()

                        check(
                            confirmado.correo.orEmpty()
                                .equals(correo, ignoreCase = true)
                        ) {
                            "No coincide la cuenta del perfil"
                        }

                        val interesesGuardados =
                            PerfilCompleto.intereses(
                                confirmado.intereses.orEmpty()
                            )

                        if (
                            interesesGuardados !=
                            interesesSeleccionados
                        ) {

                            state.update {
                                it.copy(
                                    mensaje = "Tu cuenta fue creada, pero el servidor no confirmó tus intereses. Presiona Crear cuenta para reintentar."
                                )
                            }

                            return@launch
                        }

                        check(
                            auth.correoSesion() == correo
                        ) {
                            "La sesión ha cambiado"
                        }

                        // Guardar una copia local del perfil
                        // confirmado por el backend.

                        perfiles.guardarPerfil(

                            UserProfile(

                                nombre = confirmado.nombre
                                    .orEmpty()
                                    .ifBlank { p.nombre.trim() },

                                correo = correo,

                                telefono =
                                    confirmado.telefono.orEmpty(),

                                tipoNegocio =
                                    confirmado.tipoNegocio.orEmpty(),

                                intereses =
                                    confirmado.intereses.orEmpty(),

                                foto =
                                    confirmado.foto.orEmpty(),

                                nombreEmpresa =
                                    confirmado.nombreEmpresa.orEmpty(),

                                direccionEmpresa =
                                    confirmado.direccionEmpresa.orEmpty(),

                                cargoEmpresa =
                                    confirmado.cargoEmpresa.orEmpty(),

                                descripcionEmpresa =
                                    confirmado.descripcionEmpresa.orEmpty(),

                                tamanoEmpresa =
                                    confirmado.tamanoEmpresa.orEmpty(),

                                rutEmpresa =
                                    confirmado.rutEmpresa.orEmpty(),

                                declaraEmpresa =
                                    confirmado.declaraEmpresa
                            )
                        )

                        // Finalizar el registro solamente
                        // cuando el servidor confirme los datos.

                        state.update {
                            it.copy(
                                password = "",
                                confirmacion = "",
                                terminado = true,
                                mensaje = null
                            )
                        }
                    }

                    is ResultadoAuth.Error -> {

                        state.update {
                            it.copy(
                                mensaje = resultado.mensaje
                            )
                        }
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: HttpException) {

                state.update {
                    it.copy(
                        mensaje = if (cuentaCreada != null) {

                            "La cuenta fue creada, pero no se pudieron guardar los intereses. Error del servidor: ${e.code()}. Reintenta."

                        } else {

                            "Error del servidor: ${e.code()}."
                        }
                    )
                }

            } catch (e: IOException) {

                state.update {
                    it.copy(
                        mensaje = "No se pudo conectar con el servidor. Revisa tu conexión y reintenta."
                    )
                }

            } catch (e: Exception) {

                state.update {
                    it.copy(
                        mensaje = if (cuentaCreada != null) {

                            "Tu cuenta fue creada, pero no se pudo confirmar el perfil. Reintenta o inicia sesión y completa tus datos."

                        } else {

                            "No se pudo completar el registro."
                        }
                    )
                }

            } finally {

                // Cerrar la sesion temporal del registro.
                if (
                    cuentaCreada == correo &&
                    auth.correoSesion() == correo
                ) {

                    auth.cerrarSesion()
                }

                state.update {
                    it.copy(cargando = false)
                }
            }
        }
    }
}
