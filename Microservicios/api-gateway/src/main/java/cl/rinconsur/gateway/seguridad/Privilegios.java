package cl.rinconsur.gateway.seguridad;

import java.util.List;
import java.util.Map;

import org.springframework.util.AntPathMatcher;

import cl.rinconsur.gateway.dto.SesionDTO;

public class Privilegios {

    public static final String PUBLICO = "PUBLICO";
    public static final String SESION = "SESION";
    public static final String PROPIO = "PROPIO";

    private static final AntPathMatcher RUTAS = new AntPathMatcher();

    private record Regla(String metodo, String ruta, List<String> permitidos) {
    }

    private static final List<Regla> REGLAS = List.of(
        new Regla("POST", "/api/v1/auth/login", List.of(PUBLICO)),
        new Regla("POST", "/api/v1/auth/recuperar", List.of(PUBLICO)),
        new Regla("POST", "/api/v1/auth/restablecer", List.of(PUBLICO)),
        new Regla("POST", "/api/v1/auth/salir", List.of(PUBLICO)),
        new Regla("GET", "/api/v1/usuarios/{id}/foto", List.of(PUBLICO)),
        new Regla("GET", "/api/v1/auth/sesion", List.of(SESION)),

        new Regla("PUT", "/api/v1/usuarios/{id}/perfil", List.of(PROPIO)),
        new Regla("PUT", "/api/v1/usuarios/{id}/contrasena", List.of(PROPIO)),
        new Regla("POST", "/api/v1/usuarios/{id}/foto", List.of(PROPIO)),
        new Regla("GET", "/api/v1/usuarios/{id}", List.of(PROPIO, "EMPLEADO_GESTIONAR", "TURNO_GESTIONAR")),
        new Regla("GET", "/api/v1/usuarios", List.of("EMPLEADO_GESTIONAR", "TURNO_GESTIONAR")),
        new Regla("*", "/api/v1/usuarios/**", List.of("EMPLEADO_GESTIONAR")),
        new Regla("GET", "/api/v1/roles/**", List.of(SESION)),

        new Regla("GET", "/api/v1/turnos/usuario/{id}/**", List.of(PROPIO, "TURNO_GESTIONAR", "EMPLEADO_GESTIONAR")),
        new Regla("GET", "/api/v1/turnos/franjas", List.of(SESION)),
        new Regla("GET", "/api/v1/turnos/puestos", List.of(SESION)),
        new Regla("GET", "/api/v1/turnos/semana", List.of("HORARIO_VER")),
        new Regla("GET", "/api/v1/turnos", List.of("HORARIO_VER")),
        new Regla("*", "/api/v1/turnos/**", List.of("TURNO_GESTIONAR")),

        new Regla("POST", "/api/v1/solicitudes", List.of("SOLICITUD_CREAR")),
        new Regla("GET", "/api/v1/solicitudes/pendientes/{id}", List.of(PROPIO)),
        new Regla("GET", "/api/v1/solicitudes/pendientes", List.of("TURNO_GESTIONAR")),
        new Regla("PUT", "/api/v1/solicitudes/{id}/responder", List.of(SESION)),

        new Regla("PUT", "/api/v1/accesos/{id}/estado", List.of("ACCESO_GESTIONAR")),
        new Regla("GET", "/api/v1/accesos/**", List.of(SESION)),

        new Regla("POST", "/api/v1/ingresos", List.of("INGRESO_REGISTRAR")),
        new Regla("GET", "/api/v1/ingresos/contar", List.of("INGRESO_REGISTRAR")),
        new Regla("PUT", "/api/v1/ingresos/{id}/anular", List.of("INGRESO_REGISTRAR")),
        new Regla("GET", "/api/v1/ingresos/candidatos", List.of("COMPRA_REGISTRAR")),
        new Regla("PUT", "/api/v1/ingresos/{id}/compra", List.of("COMPRA_REGISTRAR")),
        new Regla("PUT", "/api/v1/ingresos/{id}/quitar-compra", List.of("COMPRA_REGISTRAR")),
        new Regla("GET", "/api/v1/ingresos/**", List.of("INDICADOR_VER")),

        new Regla("GET", "/api/v1/compras/**", List.of("COMPRA_REGISTRAR", "INDICADOR_VER")),
        new Regla("*", "/api/v1/compras/**", List.of("COMPRA_REGISTRAR")),

        new Regla("*", "/api/v1/reportes/**", List.of("INDICADOR_VER")),
        new Regla("*", "/api/v1/notificaciones/**", List.of("EMPLEADO_GESTIONAR"))
    );

    private Privilegios() {
    }

    public static boolean esPublica(String metodo, String ruta) {
        Regla regla = buscarRegla(metodo, ruta);
        return regla != null && regla.permitidos().contains(PUBLICO);
    }

    public static String revisar(String metodo, String ruta, SesionDTO sesion) {
        Regla regla = buscarRegla(metodo, ruta);
        if (regla == null) {
            return "No tienes permiso para hacer esto";
        }
        for (String permitido : regla.permitidos()) {
            if (permitido.equals(SESION)) {
                return null;
            }
            if (permitido.equals(PROPIO) && esSuyo(regla.ruta(), ruta, sesion)) {
                return null;
            }
            if (sesion.getPermisos() != null && sesion.getPermisos().contains(permitido)) {
                return null;
            }
        }
        if (regla.permitidos().equals(List.of(PROPIO))) {
            return "Solo puedes ver o cambiar tus propios datos";
        }
        return "Tu rol no tiene permiso para hacer esto";
    }

    private static Regla buscarRegla(String metodo, String ruta) {
        for (Regla regla : REGLAS) {
            boolean mismoMetodo = regla.metodo().equals("*") || regla.metodo().equals(metodo);
            if (mismoMetodo && RUTAS.match(regla.ruta(), ruta)) {
                return regla;
            }
        }
        return null;
    }

    private static boolean esSuyo(String patron, String ruta, SesionDTO sesion) {
        Map<String, String> valores = RUTAS.extractUriTemplateVariables(patron, ruta);
        String id = valores.get("id");
        return id != null && id.equals(String.valueOf(sesion.getIdUsuario()));
    }
}
