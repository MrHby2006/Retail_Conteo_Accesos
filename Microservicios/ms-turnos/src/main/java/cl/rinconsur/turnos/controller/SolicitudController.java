package cl.rinconsur.turnos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.rinconsur.turnos.dto.RespuestaSolicitudDTO;
import cl.rinconsur.turnos.dto.SolicitudDTO;
import cl.rinconsur.turnos.dto.SolicitudNuevaDTO;
import cl.rinconsur.turnos.service.SolicitudService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/solicitudes")
@Tag(name = "Solicitudes", description = "Operaciones de las solicitudes")
public class SolicitudController {

    @Autowired
    private SolicitudService serv;

    @PostMapping
    @Operation(summary = "Crea una solicitud nueva")
    public ResponseEntity<?> crear(@RequestBody SolicitudNuevaDTO dto,
                                   @RequestHeader(value = "X-Usuario-Id", required = false) Long idSesion) {
        try {
            if (idSesion != null) {
                dto.setIdSupervisor(idSesion);
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(serv.crear(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/pendientes")
    @Operation(summary = "Retorna todas las solicitudes que quedan pendientes")
    public ResponseEntity<?> pendientes() {
        List<SolicitudDTO> lista = serv.pendientes();
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/pendientes/{idUsuario}")
    @Operation(summary = "Retorna todas las solicitudes que estan pendientes en base al id del usuario")
    public ResponseEntity<?> pendientesPara(@PathVariable Long idUsuario) {
        List<SolicitudDTO> lista = serv.pendientesPara(idUsuario);
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{id}/responder")
    @Operation(summary = "Actualiza la solicitud respondiendo a esta")
    public ResponseEntity<?> responder(@PathVariable Long id, @RequestBody RespuestaSolicitudDTO dto,
                                       @RequestHeader(value = "X-Usuario-Id", required = false) Long idSesion) {
        try {
            if (idSesion != null) {
                dto.setIdUsuario(idSesion);
            }
            return ResponseEntity.ok(serv.responder(id, dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
