package daw2a.gestioneventos.config;

import daw2a.gestioneventos.dominio.Rol;
import daw2a.gestioneventos.dominio.Usuario;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "test-only-secret-for-jwt-signing-in-tests-change-me-123456";

    private Usuario usuario() {
        return Usuario.builder().id(1L).username("alice01").password("hash").rol(Rol.ORGANIZADOR).build();
    }

    @Test
    void generarTokenShouldIncludeSubjectRolesAndJti() {
        JwtService jwt = new JwtService(SECRET, 3_600_000L);
        String token = jwt.generarToken(usuario());

        assertThat(jwt.extraerUsername(token)).isEqualTo("alice01");
        assertThat(jwt.extraerJti(token)).isNotBlank();
        assertThat(jwt.parseClaims(token).get("roles", java.util.List.class)).contains("ROLE_ORGANIZADOR");
        assertThat(jwt.extraerExpiracion(token)).isAfter(java.time.LocalDateTime.now());
    }

    @Test
    void parseClaimsShouldRejectTamperedToken() {
        JwtService jwt = new JwtService(SECRET, 3_600_000L);
        String token = jwt.generarToken(usuario());
        String manipulado = token.substring(0, token.length() - 2) + "xx";

        assertThatThrownBy(() -> jwt.parseClaims(manipulado)).isInstanceOf(JwtException.class);
    }

    @Test
    void parseClaimsShouldRejectExpiredToken() {
        JwtService jwt = new JwtService(SECRET, -60_000L);
        String token = jwt.generarToken(usuario());

        assertThatThrownBy(() -> jwt.parseClaims(token)).isInstanceOf(JwtException.class);
    }
}
