package com.example.rentail_conteo.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SesionActual {
    @Volatile
    var token: String? = null

    private val _expirada = MutableStateFlow(false)
    val expirada: StateFlow<Boolean> = _expirada.asStateFlow()

    fun marcarExpirada() {
        _expirada.value = true
    }

    fun avisoMostrado() {
        _expirada.value = false
    }
}
