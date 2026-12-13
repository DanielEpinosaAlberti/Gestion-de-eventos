package daw2a.gestioneventos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ParticipanteRequestDTO {
    @NotBlank(message = "El nombre del participante es obligatorio")
    private String nombre;

    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 6, max = 15, message = "El usuario debe tener entre 6 y 15 caracteres")
    private String usuario;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    private String contrasenia;

    @NotNull(message = "El evento asociado es obligatorio")
    private Long eventoId;
}
