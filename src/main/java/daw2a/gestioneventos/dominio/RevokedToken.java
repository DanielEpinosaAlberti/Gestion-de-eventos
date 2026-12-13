package daw2a.gestioneventos.dominio;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
public class RevokedToken {
    @Id
    @Column(nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "revoked_token_seq_gen")
    @SequenceGenerator(name = "revoked_token_seq_gen", sequenceName = "revoked_token_seq", allocationSize = 1)
    private Long id;

    @Column(nullable = false, unique = true)
    private String jti;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
}
