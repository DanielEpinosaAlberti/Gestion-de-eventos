package daw2a.gestioneventos.mapper;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dto.EventoRequestDTO;
import daw2a.gestioneventos.dto.EventoResponseDTO;

import java.time.LocalDateTime;

public class EventoMapper {

    public static Evento toEntity(EventoRequestDTO dto) {
        Evento evento = new Evento();
        evento.setNombre(dto.getNombre());
        evento.setDescripcion(dto.getDescripcion());
        if (dto.getTipo() != null) {
            evento.setTipo(dto.getTipo());
        }
        evento.setFechaInicio(dto.getFechaInicio());
        evento.setFechaFin(dto.getFechaFin());
        return evento;
    }

    public static Evento toEntity(EventoResponseDTO dto) {
        Evento evento = new Evento();
        evento.setId(dto.getId());
        evento.setNombre(dto.getNombre());
        evento.setTipo(dto.getTipo());
        evento.setFechaInicio(dto.getFechaInicio() != null ? LocalDateTime.parse(dto.getFechaInicio()) : null);
        evento.setFechaFin(dto.getFechaFin() != null ? LocalDateTime.parse(dto.getFechaFin()) : null);
        return evento;
    }

    public static EventoResponseDTO toDTO(Evento evento) {
        return new EventoResponseDTO(
                evento.getId(),
                evento.getNombre(),
                evento.getTipo(),
                evento.getFechaInicio() != null ? evento.getFechaInicio().toString() : null,
                evento.getFechaFin() != null ? evento.getFechaFin().toString() : null,
                evento.getOrganizador() != null ? evento.getOrganizador().getId() : null
        );
    }

    public static EventoRequestDTO requestToDTO(Evento evento) {
        return new EventoRequestDTO(
                evento.getNombre(),
                evento.getDescripcion(),
                evento.getTipo(),
                evento.getFechaInicio(),
                evento.getFechaFin(),
                evento.getOrganizador() != null ? evento.getOrganizador().getId() : null
        );
    }
}
