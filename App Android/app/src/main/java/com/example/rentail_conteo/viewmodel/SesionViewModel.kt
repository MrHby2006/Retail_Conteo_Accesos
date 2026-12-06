package com.example.rentail_conteo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentail_conteo.data.SesionActual
import com.example.rentail_conteo.data.SesionPreferencias
import com.example.rentail_conteo.data.UsuarioRepository
import com.example.rentail_conteo.model.Usuario
import com.example.rentail_conteo.notificaciones.AvisoTurno
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SesionViewModel(application: Application) : AndroidViewModel(application) {
    private val repositorio = UsuarioRepository()
    private val sesion = SesionPreferencias(application)

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    init {
        restaurarSesion()
    }

    private fun restaurarSesion() {
        val id = sesion.leer()
        SesionActual.token = sesion.leerToken()
        if (id == -1L || SesionActual.token == null) {
            _cargando.value = false
            return
        }
        viewModelScope.launch {
            try {
                _usuarioActual.value = repositorio.obtener(id)
            } catch (e: Exception) {
                _usuarioActual.value = null
                SesionActual.token = null
                sesion.borrar()
            } finally {
                _cargando.value = false
            }
        }
    }

    fun iniciarSesion(usuario: Usuario) {
        _usuarioActual.value = usuario
        sesion.guardar(usuario.id, SesionActual.token)
    }

    fun cerrarSesion() {
        AvisoTurno.cancelarTodos(getApplication())
        _usuarioActual.value = null
        sesion.borrar()
        val token = SesionActual.token ?: return
        SesionActual.token = null
        viewModelScope.launch {
            try {
                repositorio.cerrarSesion(token)
            } catch (e: Exception) {
            }
        }
    }
}
