package daw2a.gestioneventos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter @Builder
@AllArgsConstructor
public class OrganizadorResponseDTO {
    private Long id;
    private String nombre;
}
