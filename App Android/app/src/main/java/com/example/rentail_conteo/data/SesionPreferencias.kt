package com.example.rentail_conteo.data

import android.content.Context
import androidx.core.content.edit

class SesionPreferencias(context: Context) {
    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    companion object {
        private const val CLAVE_ID_USUARIO = "id_usuario"
        private const val CLAVE_TOKEN = "token"
        private const val SIN_SESION = -1L
    }

    fun guardar(idUsuario: Long, token: String?) {
        prefs.edit {
            putLong(CLAVE_ID_USUARIO, idUsuario)
            putString(CLAVE_TOKEN, token)
        }
    }

    fun leer(): Long = prefs.getLong(CLAVE_ID_USUARIO, SIN_SESION)

    fun leerToken(): String? = prefs.getString(CLAVE_TOKEN, null)

    fun borrar() {
        prefs.edit {
            remove(CLAVE_ID_USUARIO)
            remove(CLAVE_TOKEN)
        }
    }
}
