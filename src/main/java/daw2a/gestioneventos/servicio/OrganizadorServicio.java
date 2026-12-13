package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.dto.OrganizadorRequestDTO;
import daw2a.gestioneventos.dto.OrganizadorResponseDTO;
import daw2a.gestioneventos.exception.OrganizadorDuplicadoException;
import daw2a.gestioneventos.exception.OrganizadorNotFoundException;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganizadorServicio {

    private final OrganizadorRepo organizadorRepo;

    public OrganizadorServicio(OrganizadorRepo organizadorRepo) {
        this.organizadorRepo = organizadorRepo;
    }

    public List<OrganizadorResponseDTO> listarOrganizadores(){
        return organizadorRepo.findAll().stream().map(this::toDTO).toList();
    }

    public OrganizadorResponseDTO obtenerPorId(Long id){
        Organizador organizador = organizadorRepo.findById(id)
                .orElseThrow(() -> new OrganizadorNotFoundException(id));
        return toDTO(organizador);
    }

    public OrganizadorResponseDTO crearOrganizador(OrganizadorRequestDTO dto){
        if (organizadorRepo.existsByNombre(dto.getNombre())) {
            throw new OrganizadorDuplicadoException(dto.getNombre());
        }
        Organizador organizador = Organizador.builder().nombre(dto.getNombre()).build();
        return toDTO(organizadorRepo.save(organizador));
    }

    private OrganizadorResponseDTO toDTO(Organizador organizador) {
        return OrganizadorResponseDTO.builder()
                .id(organizador.getId())
                .nombre(organizador.getNombre())
                .build();
    }
}
