package daw2a.gestioneventos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter @Builder
@AllArgsConstructor
public class AuthResponseDTO {
    private String token;
    private String tokenType;
    private long expiresIn;
    private String username;
    private String rol;
}
