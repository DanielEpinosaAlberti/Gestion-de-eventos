package daw2a.gestioneventos.web;

import daw2a.gestioneventos.config.SecurityConfig;
import daw2a.gestioneventos.dto.ParticipanteRequestDTO;
import daw2a.gestioneventos.dto.ParticipanteResponseDTO;
import daw2a.gestioneventos.servicio.ParticipanteServicio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ParticipanteControlador.class)
@Import(SecurityConfig.class)
class ParticipanteControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ParticipanteServicio participanteServicio;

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
    void listShouldReturnParticipantes() throws Exception {
        autenticarComo("participante1", "PARTICIPANTE");
        ParticipanteResponseDTO p = ParticipanteResponseDTO.builder().id(1L).nombre("Alice").usuario("alice01").eventoId(3L).build();
        when(participanteServicio.listarParticipantes()).thenReturn(List.of(p));

        mockMvc.perform(get("/api/v1/participantes").header("Authorization", "Bearer token-test").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].contrasenia").doesNotExist());
    }

    @Test
    void createShouldReturnCreated() throws Exception {
        autenticarComo("organizador1", "ORGANIZADOR");
        ParticipanteRequestDTO in = new ParticipanteRequestDTO("Alice", "alice01", "secreto123", 3L);
        ParticipanteResponseDTO saved = ParticipanteResponseDTO.builder().id(7L).nombre("Alice").usuario("alice01").eventoId(3L).build();
        when(participanteServicio.crearParticipante(any(ParticipanteRequestDTO.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/participantes")
                .header("Authorization", "Bearer token-test")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(in)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }
}
