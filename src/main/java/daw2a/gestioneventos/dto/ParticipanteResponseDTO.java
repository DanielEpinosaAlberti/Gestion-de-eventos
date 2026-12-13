package daw2a.gestioneventos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter @Builder
@AllArgsConstructor
public class ParticipanteResponseDTO {
    private Long id;
    private String nombre;
    private String usuario;
    private Long eventoId;
}
