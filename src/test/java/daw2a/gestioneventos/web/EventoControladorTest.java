package daw2a.gestioneventos.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import daw2a.gestioneventos.config.SecurityConfig;
import daw2a.gestioneventos.dominio.TipoEvento;
import daw2a.gestioneventos.dto.EventoRequestDTO;
import daw2a.gestioneventos.dto.EventoResponseDTO;
import daw2a.gestioneventos.servicio.EventoServicio;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventoControlador.class)
@Import(SecurityConfig.class)
class EventoControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventoServicio eventoServicio;

    @MockitoBean
    private daw2a.gestioneventos.config.JwtService jwtService;

    @MockitoBean
    private daw2a.gestioneventos.config.RevokedTokenService revokedTokenService;

    @MockitoBean
    private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

    // Simula un JWT válido ya procesado por JwtAuthenticationFilter (stub de sus dependencias)
    private void autenticarComo(String username, String rol) {
        when(jwtService.extraerJti(org.mockito.ArgumentMatchers.anyString())).thenReturn("jti-test");
        when(jwtService.extraerUsername(org.mockito.ArgumentMatchers.anyString())).thenReturn(username);
        when(revokedTokenService.estaRevocado("jti-test")).thenReturn(false);
        when(userDetailsService.loadUserByUsername(username)).thenReturn(
                org.springframework.security.core.userdetails.User.builder()
                        .username(username).password("hash").authorities("ROLE_" + rol).build());
    }

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void listShouldReturnEvents() throws Exception {
        autenticarComo("participante1", "PARTICIPANTE");
        EventoResponseDTO dto = new EventoResponseDTO(1L, "Prueba", TipoEvento.CONGRESO, null, null, null);
        Page<EventoResponseDTO> page = new PageImpl<>(java.util.List.of(dto));
        when(eventoServicio.listarEventos(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/eventos").header("Authorization", "Bearer token-test").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void createShouldReturnCreated() throws Exception {
        autenticarComo("organizador1", "ORGANIZADOR");
        EventoRequestDTO in = new EventoRequestDTO();
        in.setNombre("Nuevo");
        in.setDescripcion("X");
        in.setTipo(TipoEvento.CONGRESO);
        in.setOrganizadorId(99L);

        EventoResponseDTO saved = new EventoResponseDTO(10L, "Nuevo", TipoEvento.CONGRESO, null, null, 99L);
        when(eventoServicio.crearEvento(any(EventoRequestDTO.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/eventos")
                .header("Authorization", "Bearer token-test")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(in)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }
}
