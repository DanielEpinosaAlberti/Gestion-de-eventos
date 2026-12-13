package daw2a.gestioneventos.web;

import daw2a.gestioneventos.dto.ParticipanteRequestDTO;
import daw2a.gestioneventos.dto.ParticipanteResponseDTO;
import daw2a.gestioneventos.servicio.ParticipanteServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/participantes")
public class ParticipanteControlador {

    private final ParticipanteServicio participanteServicio;

    public ParticipanteControlador(ParticipanteServicio participanteServicio) {
        this.participanteServicio = participanteServicio;
    }

    @GetMapping
    public ResponseEntity<List<ParticipanteResponseDTO>> listar() {
        return ResponseEntity.ok(participanteServicio.listarParticipantes());
    }

    @PostMapping
    public ResponseEntity<ParticipanteResponseDTO> crear(@Valid @RequestBody ParticipanteRequestDTO dto) {
        ParticipanteResponseDTO creado = participanteServicio.crearParticipante(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}
