package daw2a.gestioneventos.web;

import daw2a.gestioneventos.config.SecurityConfig;
import daw2a.gestioneventos.dto.OrganizadorRequestDTO;
import daw2a.gestioneventos.dto.OrganizadorResponseDTO;
import daw2a.gestioneventos.servicio.OrganizadorServicio;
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

@WebMvcTest(OrganizadorControlador.class)
@Import(SecurityConfig.class)
class OrganizadorControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrganizadorServicio organizadorServicio;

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
    void listShouldReturnOrganizadores() throws Exception {
        autenticarComo("participante1", "PARTICIPANTE");
        OrganizadorResponseDTO o = OrganizadorResponseDTO.builder().id(1L).nombre("ACME").build();
        when(organizadorServicio.listarOrganizadores()).thenReturn(List.of(o));

        mockMvc.perform(get("/api/v1/organizadores").header("Authorization", "Bearer token-test").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void createShouldReturnCreated() throws Exception {
        autenticarComo("organizador1", "ORGANIZADOR");
        OrganizadorRequestDTO in = new OrganizadorRequestDTO("ACME");
        OrganizadorResponseDTO saved = OrganizadorResponseDTO.builder().id(5L).nombre("ACME").build();
        when(organizadorServicio.crearOrganizador(any(OrganizadorRequestDTO.class))).thenReturn(saved);

        mockMvc.perform(post("/api/v1/organizadores")
                .header("Authorization", "Bearer token-test")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(in)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }
}
