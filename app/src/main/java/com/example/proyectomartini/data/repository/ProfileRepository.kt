
package com.example.proyectomartini.data.repository

import android.content.Context

data class UserProfile(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val tipoNegocio: String = "",
    val intereses: String = "",
    val foto: String = "",
    val nombreEmpresa: String = "",
    val direccionEmpresa: String = "",
    val cargoEmpresa: String = "",
    val descripcionEmpresa: String = ""
)

class ProfileRepository(private val context: Context) {

    private val sesion = context.getSharedPreferences("auth_master_martini", Context.MODE_PRIVATE)
    private fun claveCuenta(): String {
        val correo = sesion.getString("correo", "").orEmpty().trim().lowercase(java.util.Locale.ROOT)
        return java.security.MessageDigest.getInstance("SHA-256")
            .digest(correo.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }
    fun fotoLocal(): String = preferences.getString("foto", "").orEmpty()
    fun guardarFotoLocal(ruta: String) { preferences.edit().putString("foto", ruta).apply() }
    fun nuevoArchivoFoto(): java.io.File = java.io.File(context.filesDir,
        "foto_${claveCuenta()}_${java.util.UUID.randomUUID()}.png")


    private val preferences get() = context.getSharedPreferences(
        "perfil_master_martini_${claveCuenta()}", Context.MODE_PRIVATE
    )

    fun obtenerPerfil(): UserProfile {
        return UserProfile(
            nombre = preferences.getString("nombre", "") ?: "",
            correo = preferences.getString("correo", "") ?: "",
            telefono = preferences.getString("telefono", "") ?: "",
            tipoNegocio = preferences.getString("tipoNegocio", "") ?: "",
            intereses = preferences.getString("intereses", "") ?: "",
            foto = preferences.getString("foto", "") ?: "",
            nombreEmpresa = preferences.getString("nombreEmpresa", "") ?: "",
            direccionEmpresa = preferences.getString("direccionEmpresa", "") ?: "",
            cargoEmpresa = preferences.getString("cargoEmpresa", "") ?: "",
            descripcionEmpresa = preferences.getString("descripcionEmpresa", "") ?: ""
        )
    }

    fun guardarPerfil(perfil: UserProfile) {
        preferences.edit()
            .putString("nombre", perfil.nombre)
            .putString("correo", perfil.correo)
            .putString("telefono", perfil.telefono)
            .putString("tipoNegocio", perfil.tipoNegocio)
            .putString("intereses", perfil.intereses)
            .putString("foto", perfil.foto)
            .putString("nombreEmpresa", perfil.nombreEmpresa)
            .putString("direccionEmpresa", perfil.direccionEmpresa)
            .putString("cargoEmpresa", perfil.cargoEmpresa)
            .putString("descripcionEmpresa", perfil.descripcionEmpresa)
            .apply()
    }
}
