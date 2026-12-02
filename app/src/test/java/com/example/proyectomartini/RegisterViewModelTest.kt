
package com.example.proyectomartini

import android.app.Application
import com.example.proyectomartini.data.remote.PerfilRemoto
import com.example.proyectomartini.data.remote.ServiciosApi
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.data.repository.ProfileRepository
import com.example.proyectomartini.data.repository.ResultadoAuth
import com.example.proyectomartini.data.repository.ServiciosRepository
import com.example.proyectomartini.viewmodel.RegisterViewModel
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private val app = mockk<Application>(relaxed = true)
    private val auth = mockk<AuthRepository>(relaxUnitFun = true)
    private val api = mockk<ServiciosApi>()
    private val servicios = mockk<ServiciosRepository>()
    private val perfiles = mockk<ProfileRepository>(relaxUnitFun = true)

    init {
        every { servicios.api } returns api
    }

    private fun crearRegistro() =
        RegisterViewModel(app, auth, servicios, perfiles)

    @Test
    fun formularioVacioPermaneceEnPrimerPaso() {
        val registro = crearRegistro()

        registro.continuar()

        assertEquals(0, registro.uiState.value.paso)

        assertTrue(
            registro.uiState.value.errores.keys.containsAll(
                listOf("nombre", "correo", "password")
            )
        )
    }

    @Test
    fun registroSinCamposDelNegocioYConInteresesOpcionales() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        try {
            val registro = registroValido()

            registro.continuar()

            assertEquals(1, registro.uiState.value.paso)

            val perfilInicial = PerfilRemoto(
                nombre = "Ana Demo",
                correo = "ana@example.test"
            )

            val perfilConfirmado = perfilInicial.copy(
                intereses = ""
            )

            coEvery {
                auth.registrar(
                    "Ana Demo",
                    "ana@example.test",
                    "Prueba2026!"
                )
            } returns ResultadoAuth.Exito(
                "Ana Demo",
                "ana@example.test"
            )

            every {
                auth.correoSesion()
            } returns "ana@example.test"

            coEvery {
                api.perfil()
            } returnsMany listOf(
                perfilInicial,
                perfilConfirmado
            )

            coEvery {
                api.editar(any())
            } returns perfilConfirmado

            registro.continuar()

            advanceUntilIdle()

            assertTrue(registro.uiState.value.terminado)
            assertTrue(registro.uiState.value.password.isEmpty())
            assertTrue(registro.uiState.value.confirmacion.isEmpty())

            coVerify(exactly = 1) {
                auth.registrar(
                    "Ana Demo",
                    "ana@example.test",
                    "Prueba2026!"
                )
            }

            coVerify(exactly = 2) {
                api.perfil()
            }

            coVerify(exactly = 1) {
                api.editar(
                    match {
                        it.intereses.isNullOrEmpty() &&
                                it.tipoNegocio.isNullOrEmpty() &&
                                it.telefono.isNullOrEmpty()
                    }
                )
            }

            verify(exactly = 1) {
                perfiles.guardarPerfil(
                    match {
                        it.correo == "ana@example.test"
                    }
                )
            }

            verify(exactly = 1) {
                auth.cerrarSesion()
            }

        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun errorDelServidorConservaLosInteresesYPermiteReintentar() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        try {
            val registro = registroValido()

            registro.continuar()

            registro.modificar {
                it.copy(
                    perfil = it.perfil.copy(
                        intereses = "Galletas, Heladería"
                    )
                )
            }

            coEvery {
                auth.registrar(
                    any(),
                    any(),
                    any()
                )
            } returns ResultadoAuth.Error("Sin conexión")

            registro.continuar()

            advanceUntilIdle()

            assertEquals(
                "Galletas, Heladería",
                registro.uiState.value.perfil.intereses
            )

            assertEquals(
                "Sin conexión",
                registro.uiState.value.mensaje
            )

            assertFalse(registro.uiState.value.cargando)
            assertFalse(registro.uiState.value.terminado)

            registro.volver()

            assertEquals(0, registro.uiState.value.paso)

        } finally {
            Dispatchers.resetMain()
        }
    }

    private fun registroValido() = crearRegistro().apply {
        modificar {
            it.copy(
                perfil = it.perfil.copy(
                    nombre = "Ana Demo",
                    correo = "ana@example.test"
                ),
                password = "Prueba2026!",
                confirmacion = "Prueba2026!"
            )
        }
    }
}
