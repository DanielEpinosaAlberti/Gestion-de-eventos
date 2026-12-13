package daw2a.gestioneventos.web;

import daw2a.gestioneventos.config.SecurityConfig;
import daw2a.gestioneventos.dominio.Rol;
import daw2a.gestioneventos.dto.AuthResponseDTO;
import daw2a.gestioneventos.dto.LoginRequestDTO;
import daw2a.gestioneventos.dto.RegistroRequestDTO;
import daw2a.gestioneventos.dto.UsuarioResponseDTO;
import daw2a.gestioneventos.servicio.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthControlador.class)
@Import(SecurityConfig.class)
class AuthControladorTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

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

    @Test
    void registerShouldReturnCreated() throws Exception {
        var creado = UsuarioResponseDTO.builder().id(1L).username("alice01").rol(Rol.PARTICIPANTE).build();
        when(authService.registrar(any(RegistroRequestDTO.class))).thenReturn(creado);

        String json = "{\"username\":\"alice01\",\"password\":\"secreto123\"}";
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("alice01"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void registerWithBlankUsernameShouldReturnBadRequest() throws Exception {
        String json = "{\"username\":\"\",\"password\":\"secreto123\"}";
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginShouldReturnToken() throws Exception {
        var auth = AuthResponseDTO.builder().token("jwt-token").tokenType("Bearer").expiresIn(3600L).username("alice01").rol("PARTICIPANTE").build();
        when(authService.login(any(LoginRequestDTO.class))).thenReturn(auth);

        String json = "{\"username\":\"alice01\",\"password\":\"secreto123\"}";
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void meShouldReturnCurrentUser() throws Exception {
        autenticarComo("alice01", "PARTICIPANTE");
        var me = UsuarioResponseDTO.builder().id(1L).username("alice01").rol(Rol.PARTICIPANTE).build();
        when(authService.obtenerPorUsername("alice01")).thenReturn(me);

        mockMvc.perform(get("/auth/me").header("Authorization", "Bearer token-test").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice01"));
    }

    @Test
    void meWithoutAuthenticationShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/auth/me").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }
}
