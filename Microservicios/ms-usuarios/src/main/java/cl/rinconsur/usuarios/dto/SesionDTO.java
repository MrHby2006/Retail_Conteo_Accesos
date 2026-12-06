package cl.rinconsur.usuarios.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SesionDTO {

    private Long idUsuario;

    private String codigoRol;

    private List<String> permisos;
}
