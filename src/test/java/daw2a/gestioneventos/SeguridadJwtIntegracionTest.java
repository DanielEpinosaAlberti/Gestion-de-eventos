package daw2a.gestioneventos;

import daw2a.gestioneventos.dominio.Organizador;
import daw2a.gestioneventos.repo.OrganizadorRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class SeguridadJwtIntegracionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrganizadorRepo organizadorRepo;

    private String tokenDe(String responseJson) {
        var matcher = java.util.regex.Pattern.compile("\"token\"\s*:\s*\"([^\"]+)\"").matcher(responseJson);
        assertThat(matcher.find()).as("la respuesta debe contener token: %s", responseJson).isTrue();
        return matcher.group(1);
    }

    private String loginYToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return tokenDe(result.getResponse().getContentAsString());
    }

    @Test
    void flujoCompletoRegistroLoginRolesLogoutYRevocacion() throws Exception {
        String sufijo = UUID.randomUUID().toString().substring(0, 8);
        String orgUser = "org_" + sufijo;
        String partUser = "part_" + sufijo;
        String nombreEvento = "Evento JWT " + sufijo;

        Organizador organizador = organizadorRepo.save(Organizador.builder().nombre("Org " + sufijo).build());

        // 1) Registro como ORGANIZADOR y como PARTICIPANTE (por defecto)
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + orgUser + "\",\"password\":\"secreto123\",\"rol\":\"ORGANIZADOR\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value(orgUser))
                .andExpect(jsonPath("$.password").doesNotExist());
        mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + partUser + "\",\"password\":\"secreto123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("PARTICIPANTE"));

        String tokenOrg = loginYToken(orgUser, "secreto123");
        String tokenPart = loginYToken(partUser, "secreto123");

        // 2) /auth/me con token válido
        mockMvc.perform(get("/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenOrg))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(orgUser));

        // 3) Credenciales incorrectas -> 401
        mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + orgUser + "\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());

        // 4) Sin token -> 401; token basura -> 401
        mockMvc.perform(get("/api/v1/eventos")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/eventos").header(HttpHeaders.AUTHORIZATION, "Bearer token.basura"))
                .andExpect(status().isUnauthorized());

        String payloadEvento = "{\"nombre\":\"" + nombreEvento + "\",\"descripcion\":\"Desc\","
                + "\"tipo\":\"CONGRESO\",\"organizadorId\":" + organizador.getId() + ","
                + "\"fechaInicio\":\"" + LocalDateTime.now().plusDays(1) + "\","
                + "\"fechaFin\":\"" + LocalDateTime.now().plusDays(2) + "\"}";

        // 5) PARTICIPANTE no puede crear eventos -> 403
        mockMvc.perform(post("/api/v1/eventos").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenPart)
                        .contentType(MediaType.APPLICATION_JSON).content(payloadEvento))
                .andExpect(status().isForbidden());

        // 6) ORGANIZADOR sí puede crear y consultar
        mockMvc.perform(post("/api/v1/eventos").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON).content(payloadEvento))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value(nombreEvento));
        mockMvc.perform(get("/api/v1/eventos").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenPart))
                .andExpect(status().isOk());

        // 7) Logout revoca el token: reutilizarlo devuelve 401
        mockMvc.perform(post("/auth/logout").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenOrg))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenOrg))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsPreflightParaOrigenAngularDebePermitirse() throws Exception {
        mockMvc.perform(options("/api/v1/eventos")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }
}
