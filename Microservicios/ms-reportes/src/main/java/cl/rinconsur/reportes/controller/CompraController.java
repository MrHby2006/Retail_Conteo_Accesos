package cl.rinconsur.reportes.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import org.springframework.web.multipart.MultipartFile;

import cl.rinconsur.reportes.dto.CompraDTO;
import cl.rinconsur.reportes.dto.CompraNuevaDTO;
import cl.rinconsur.reportes.service.CompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/compras")
@Tag(name = "Compras", description = "Operaciones de las compras")
public class CompraController {

    @Autowired
    private CompraService serv;

    @PostMapping
    @Operation(summary = "Crea la compra en la base de datos")
    public ResponseEntity<?> registrar(@RequestBody CompraNuevaDTO dto,
                                       @RequestHeader(value = "X-Usuario-Id", required = false) Long idSesion) {
        try {
            if (idSesion != null) {
                dto.setIdCajero(idSesion);
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(serv.registrar(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    @Operation(summary = "Retorna la lista de las compras creadas")
    public ResponseEntity<?> listar(@RequestParam(required = false) LocalDate fecha) {
        List<CompraDTO> lista = serv.listar(fecha);
        if (lista.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retorna una compra dependiendo de su id")
    public ResponseEntity<?> buscar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(serv.buscarPorId(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita la información de la compra en caso de que sea erronea")
    public ResponseEntity<?> editar(@PathVariable Long id, @RequestBody CompraNuevaDTO dto) {
        try {
            return ResponseEntity.ok(serv.editar(id, dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Elimina una compra del sistema en base a su id")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        try {
            serv.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping(value = "/{id}/boleta", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Se encarga de subir la foto de la boleta en el registro de la compra")
    public ResponseEntity<?> subirBoleta(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo) {
        try {
            return ResponseEntity.ok(serv.guardarFotoBoleta(id, archivo));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/boleta")
    @Operation(summary = "Retorna la foto de la boleta")
    public ResponseEntity<?> verBoleta(@PathVariable Long id) {
        try {
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(serv.leerFotoBoleta(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
