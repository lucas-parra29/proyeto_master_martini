
package com.example.proyectomartini.data.repository

import com.example.proyectomartini.data.remote.MartiniApi
import com.example.proyectomartini.data.remote.PerfilDto
import com.example.proyectomartini.data.remote.PerfilEntrada
import com.example.proyectomartini.data.remote.RetrofitClient

class PerfilRemotoRepository(
    obtenerToken: () -> String?
) {

    private val api = RetrofitClient
        .crear(obtenerToken)
        .create(MartiniApi::class.java)

    suspend fun obtenerPerfil(): UserProfile {
        return convertirPerfil(api.perfil())
    }

    suspend fun guardarPerfil(
        perfil: UserProfile,
        fotoRemota: String?
    ): UserProfile {

        val solicitud = PerfilEntrada(
            nombre = perfil.nombre.trim(),
            telefono = perfil.telefono.trim(),
            tipoNegocio = perfil.tipoNegocio.trim(),
            intereses = perfil.intereses.trim(),
            foto = fotoRemota,
            nombreEmpresa = perfil.nombreEmpresa.trim(),
            direccionEmpresa = perfil.direccionEmpresa.trim(),
            cargoEmpresa = perfil.cargoEmpresa.trim(),
            descripcionEmpresa = perfil.descripcionEmpresa.trim()
        )

        val respuesta = api.guardarPerfil(solicitud)

        return convertirPerfil(respuesta)
    }

    private fun convertirPerfil(
        perfil: PerfilDto
    ): UserProfile {

        return UserProfile(
            nombre = perfil.nombre,
            correo = perfil.correo,
            telefono = perfil.telefono.orEmpty(),
            tipoNegocio = perfil.tipoNegocio.orEmpty(),
            intereses = perfil.intereses.orEmpty(),
            foto = perfil.foto.orEmpty(),
            nombreEmpresa = perfil.nombreEmpresa.orEmpty(),
            direccionEmpresa = perfil.direccionEmpresa.orEmpty(),
            cargoEmpresa = perfil.cargoEmpresa.orEmpty(),
            descripcionEmpresa = perfil.descripcionEmpresa.orEmpty()
        )
    }
}
