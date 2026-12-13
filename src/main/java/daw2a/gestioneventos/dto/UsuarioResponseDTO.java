package daw2a.gestioneventos.dto;

import daw2a.gestioneventos.dominio.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter @Builder
@AllArgsConstructor
public class UsuarioResponseDTO {
    private Long id;
    private String username;
    private Rol rol;
}
