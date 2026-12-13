package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Participante;
import daw2a.gestioneventos.dto.ParticipanteRequestDTO;
import daw2a.gestioneventos.dto.ParticipanteResponseDTO;
import daw2a.gestioneventos.exception.EventoNoEncontradoException;
import daw2a.gestioneventos.exception.ParticipanteDuplicadoException;
import daw2a.gestioneventos.exception.ParticipanteNoEncontradoException;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.ParticipanteRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParticipanteServicio {

    private final ParticipanteRepo participanteRepo;
    private final EventoRepo eventoRepo;
    private final PasswordEncoder passwordEncoder;

    public ParticipanteServicio(ParticipanteRepo participanteRepo,
                                EventoRepo eventoRepo,
                                PasswordEncoder passwordEncoder) {
        this.participanteRepo = participanteRepo;
        this.eventoRepo = eventoRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public List<ParticipanteResponseDTO> listarParticipantes(){
        return participanteRepo.findAll().stream().map(this::toDTO).toList();
    }

    public ParticipanteResponseDTO obtenerPorId(Long id){
        Participante participante = participanteRepo.findById(id)
                .orElseThrow(() -> new ParticipanteNoEncontradoException(id));
        return toDTO(participante);
    }

    public ParticipanteResponseDTO crearParticipante(ParticipanteRequestDTO dto){
        if (participanteRepo.existsByUsuario(dto.getUsuario())) {
            throw new ParticipanteDuplicadoException(dto.getUsuario());
        }
        Evento evento = eventoRepo.findById(dto.getEventoId())
                .orElseThrow(() -> new EventoNoEncontradoException(dto.getEventoId()));
        Participante participante = Participante.builder()
                .nombre(dto.getNombre())
                .usuario(dto.getUsuario())
                .contrasenia(passwordEncoder.encode(dto.getContrasenia()))
                .evento(evento)
                .build();
        return toDTO(participanteRepo.save(participante));
    }

    private ParticipanteResponseDTO toDTO(Participante participante) {
        return ParticipanteResponseDTO.builder()
                .id(participante.getId())
                .nombre(participante.getNombre())
                .usuario(participante.getUsuario())
                .eventoId(participante.getEvento() != null ? participante.getEvento().getId() : null)
                .build();
    }
}
