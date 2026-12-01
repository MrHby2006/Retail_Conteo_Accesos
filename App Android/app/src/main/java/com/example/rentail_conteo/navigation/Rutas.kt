package com.example.rentail_conteo.navigation

sealed class Ruta(val ruta: String) {
    data object Login : Ruta("login")

    data object RecuperarContrasena : Ruta("recuperarContrasena")

    data object Division : Ruta("division")

    data object Indicadores : Ruta("indicadores/{idAcceso}") {
        fun conAcceso(idAcceso: Int) = "indicadores/$idAcceso"
    }

    data object CambiarContrasena : Ruta("cambiarContrasena")

    data object Admin : Ruta("admin")

    data object Empleados : Ruta("empleados")

    data object FormularioEmpleado : Ruta("formularioEmpleado?idEmpleado={idEmpleado}") {
        fun crear() = "formularioEmpleado"
        fun editar(idEmpleado: Long) = "formularioEmpleado?idEmpleado=$idEmpleado"
    }

    data object Turnos : Ruta("turnos")

    data object Horario : Ruta("horario")

    data object InicioTrabajador : Ruta("inicioTrabajador")

    data object Porton : Ruta("porton")

    data object RegistrosClientes : Ruta("registroClientes")

    data object Perfil : Ruta("perfil")
}
