package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Evento;
import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.dominio.Participante;
import daw2a.gestioneventos.dto.EventoRequestDTO;
import daw2a.gestioneventos.dto.EventoResponseDTO;
import daw2a.gestioneventos.exception.EventoDuplicadoException;
import daw2a.gestioneventos.exception.EventoNoEncontradoException;
import daw2a.gestioneventos.exception.OrganizadorNotFoundException;
import daw2a.gestioneventos.exception.ParticipanteNoEncontradoException;
import daw2a.gestioneventos.mapper.EventoMapper;
import daw2a.gestioneventos.repo.EventoRepo;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import daw2a.gestioneventos.repo.ParticipanteRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class EventoServicio {
    private final EventoRepo eventoRepo;
    private final OrganizadorRepo organizadorRepo;
    private final ParticipanteRepo participanteRepo;

    public EventoServicio(EventoRepo eventoRepo, OrganizadorRepo organizadorRepo, ParticipanteRepo participanteRepo) {
        this.eventoRepo = eventoRepo;
        this.organizadorRepo = organizadorRepo;
        this.participanteRepo = participanteRepo;
    }

    public Page<EventoResponseDTO> listarEventos(Pageable pageable){
        return eventoRepo.findAll(pageable).map(EventoMapper::toDTO);
    }

    public EventoResponseDTO obtenEventoPorId(Long id){
        Evento evento = eventoRepo.findById(id)
                         .orElseThrow(() -> new EventoNoEncontradoException(id));
        return EventoMapper.toDTO(evento);
    }

    public EventoResponseDTO obtenEventoPorNombre(String nombre){
        Evento evento = eventoRepo.findByNombre(nombre);
        if (evento == null) {
            throw new EventoNoEncontradoException(nombre);
        }
        return EventoMapper.toDTO(evento);
    }

    public EventoResponseDTO crearEvento(EventoRequestDTO dto){
        if(eventoRepo.existsByNombre(dto.getNombre())){
            throw new EventoDuplicadoException(dto.getNombre());
        }
        Organizador organizador = organizadorRepo.findById(dto.getOrganizadorId())
                .orElseThrow(() -> new OrganizadorNotFoundException(dto.getOrganizadorId()));
        Evento evento = EventoMapper.toEntity(dto);
        evento.setOrganizador(organizador);
        Evento guardado = eventoRepo.save(evento);
        return EventoMapper.toDTO(guardado);
    }

    public EventoResponseDTO actualizarEvento(Long id, EventoRequestDTO dto) {
        Evento existente = eventoRepo.findById(id).orElseThrow(()-> new EventoNoEncontradoException(id));
        Organizador organizador = organizadorRepo.findById(dto.getOrganizadorId())
                .orElseThrow(() -> new OrganizadorNotFoundException(dto.getOrganizadorId()));
        existente.setOrganizador(organizador);
        actualizaCamposBasicos(dto, existente);
        Evento actualizado = eventoRepo.save(existente);
        return EventoMapper.toDTO(actualizado);
    }

    private void actualizaCamposBasicos(EventoRequestDTO evento, Evento eventoActualizado) {
        Optional.ofNullable(evento.getNombre()).ifPresent(eventoActualizado::setNombre);
        Optional.ofNullable(evento.getDescripcion()).ifPresent(eventoActualizado::setDescripcion);
        Optional.ofNullable(evento.getTipo()).ifPresent(eventoActualizado::setTipo);
        Optional.ofNullable(evento.getFechaInicio()).ifPresent(eventoActualizado::setFechaInicio);
        Optional.ofNullable(evento.getFechaFin()).ifPresent(eventoActualizado::setFechaFin);
    }

    public void eliminarEvento(Long id) {
        Evento evento = eventoRepo.findById(id)
                .orElseThrow(() -> new EventoNoEncontradoException(id));
        eventoRepo.delete(evento);
    }

    @Transactional
    public EventoResponseDTO agregarParticipante(Long idEvento, Long idParticipante) {
        Evento evento = eventoRepo.findById(idEvento)
                .orElseThrow(() -> new EventoNoEncontradoException(idEvento));
        Participante participante = participanteRepo.findById(idParticipante)
                .orElseThrow(() -> new ParticipanteNoEncontradoException(idParticipante));
        participante.setEvento(evento);
        participanteRepo.save(participante);
        return EventoMapper.toDTO(evento);
    }
}
