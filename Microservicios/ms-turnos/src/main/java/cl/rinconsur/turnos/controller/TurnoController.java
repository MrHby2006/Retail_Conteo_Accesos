package cl.rinconsur.turnos.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.rinconsur.turnos.dto.CopiaDiaDTO;
import cl.rinconsur.turnos.dto.FranjaDTO;
import cl.rinconsur.turnos.dto.PublicacionDTO;
import cl.rinconsur.turnos.dto.PuestoDTO;
import cl.rinconsur.turnos.dto.TurnoDTO;
import cl.rinconsur.turnos.dto.TurnoNuevoDTO;
import cl.rinconsur.turnos.service.TurnoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/turnos")
@Tag(name = "Turnos", description = "Operaciones de los turnos")
public class TurnoController {

    private static final String TRABAJADOR = "TRABAJADOR";

    @Autowired
    private TurnoService serv;

    @GetMapping("/franjas")
    @Operation(summary = "Retorna todas las franjas creadas hasta el momento")
    public ResponseEntity<?> franjas() {
        List<FranjaDTO> lista = serv.franjas();
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/puestos")
    @Operation(summary = "Retorna todos los turnos creados hasta el momento")
    public ResponseEntity<?> puestos() {
        List<PuestoDTO> lista = serv.puestosDisponibles();
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping
    @Operation(summary = "Retorna los turnos en base a su fecha")
    public ResponseEntity<?> listarDia(@RequestParam LocalDate fecha,
                                       @RequestHeader(value = "X-Usuario-Rol", required = false) String rolSesion) {
        List<TurnoDTO> lista;
        if (TRABAJADOR.equals(rolSesion)) {
            lista = serv.listarRango(fecha, fecha, true);
        } else {
            lista = serv.listarDia(fecha);
        }
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/semana")
    @Operation(summary = "Retorna la lista de semanas")
    public ResponseEntity<?> listarSemana(@RequestParam LocalDate desde, @RequestParam LocalDate hasta,
                                          @RequestParam(defaultValue = "true") boolean soloPublicados,
                                          @RequestHeader(value = "X-Usuario-Id", required = false) Long idSesion,
                                          @RequestHeader(value = "X-Usuario-Rol", required = false) String rolSesion) {
        List<TurnoDTO> lista;
        if (TRABAJADOR.equals(rolSesion)) {
            lista = serv.turnosDelUsuario(idSesion, desde, hasta);
        } else {
            lista = serv.listarRango(desde, hasta, soloPublicados);
        }
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/usuario/{idUsuario}/hoy")
    @Operation(summary = "Retorna los turnos que tienen los usuarios en base a su id")
    public ResponseEntity<?> turnoDeHoy(@PathVariable Long idUsuario) {
        TurnoDTO turno = serv.turnoDeHoy(idUsuario);
        return turno == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(turno);
    }

    @GetMapping("/usuario/{idUsuario}/proximo")
    @Operation(summary = "Retorna los proximos turnos de los usuarios en base a su id")
    public ResponseEntity<?> proximoTurno(@PathVariable Long idUsuario) {
        TurnoDTO turno = serv.proximoTurno(idUsuario);
        return turno == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(turno);
    }

    @GetMapping("/usuario/{idUsuario}/pendientes")
    @Operation(summary = "Retorna los turnos pendientes de los usuarios en base a su id")
    public ResponseEntity<?> contarPendientes(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(serv.contarPendientes(idUsuario));
    }

    @PostMapping
    @Operation(summary = "Crea los turnos")
    public ResponseEntity<?> crear(@RequestBody TurnoNuevoDTO dto,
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

    @PutMapping("/{id}")
    @Operation(summary = "Edita la información de un turno en base a su id")
    public ResponseEntity<?> editar(@PathVariable Long id, @RequestBody TurnoNuevoDTO dto) {
        try {
            return ResponseEntity.ok(serv.editar(id, dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borra un turno en base a su id")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            serv.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/copiar")
    @Operation(summary = "Copia los turnos de un día a los días de la semana que están vacíos")
    public ResponseEntity<?> copiarDia(@RequestBody CopiaDiaDTO dto) {
        try {
            return ResponseEntity.ok(serv.copiarDia(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/publicar")
    @Operation(summary = "Publica los turnos registrados de cada uno una vez ya creados")
    public ResponseEntity<?> publicar(@RequestBody PublicacionDTO dto) {
        try {
            return ResponseEntity.ok(serv.publicar(dto.getDesde(), dto.getHasta()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
