package cl.rinconsur.usuarios.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.rinconsur.usuarios.dto.LoginDTO;
import cl.rinconsur.usuarios.dto.RecuperarDTO;
import cl.rinconsur.usuarios.dto.RestablecerDTO;
import cl.rinconsur.usuarios.service.RecuperacionService;
import cl.rinconsur.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticaciones", description = "Operaciones de las autenticaciones de los usuarios")
public class AuthController {

    @Autowired
    private UsuarioService usuarioServ;

    @Autowired
    private RecuperacionService recuperacionServ;

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión en el sistema siempre y cuando el usuario exista")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto) {
        try {
            return ResponseEntity.ok(usuarioServ.login(dto));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @GetMapping("/sesion")
    @Operation(summary = "Dice a qué usuario pertenece la llave de sesión, con su rol y permisos. Lo usa el API Gateway")
    public ResponseEntity<?> sesion(@RequestHeader(value = "Authorization", required = false) String autorizacion) {
        try {
            return ResponseEntity.ok(usuarioServ.sesion(quitarBearer(autorizacion)));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @PostMapping("/salir")
    @Operation(summary = "Cierra la sesión: la llave deja de servir")
    public ResponseEntity<?> salir(@RequestHeader(value = "Authorization", required = false) String autorizacion) {
        usuarioServ.cerrarSesion(quitarBearer(autorizacion));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recuperar")
    @Operation(summary = "Sirve para recuperar la contraseña del usuario y envier el código de recuperación")
    public ResponseEntity<?> recuperar(@RequestBody RecuperarDTO dto) {
        try {
            return ResponseEntity.ok(recuperacionServ.enviarCodigo(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/restablecer")
    @Operation(summary = "Sirva para cambiar la contraseña y poder utilizar la nueva de ahora en adelante")
    public ResponseEntity<?> restablecer(@RequestBody RestablecerDTO dto) {
        try {
            recuperacionServ.restablecer(dto);
            return ResponseEntity.ok("Contraseña cambiada. Ya puedes ingresar con ella");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private String quitarBearer(String autorizacion) {
        if (autorizacion == null || !autorizacion.startsWith("Bearer ")) {
            return null;
        }
        return autorizacion.substring(7).trim();
    }
}
