package daw2a.gestioneventos;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConformidadTest {

    @Test
    void contratoVersionadoDeclaraAuthJwtErroresYSlice() throws Exception {
        String yaml = new ClassPathResource("static/api-docs/gestioneventos-v1.yaml")
                .getContentAsString(StandardCharsets.UTF_8);

        // Operaciones del slice de seguridad
        assertThat(yaml).contains("/auth/register", "/auth/login", "/auth/me", "/auth/logout");
        assertThat(yaml).contains("/api/v1/eventos");
        // Esquema de seguridad JWT
        assertThat(yaml).contains("bearerAuth");
        assertThat(yaml).contains("bearerFormat: JWT");
        // Esquemas y respuestas de error compartidas
        assertThat(yaml).contains("ApiError", "EventoRequest", "EventoResponse");
        assertThat(yaml).contains("401", "403");
    }
}
