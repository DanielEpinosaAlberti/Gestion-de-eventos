package daw2a.gestioneventos.repo;

import daw2a.gestioneventos.dominio.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.time.LocalDateTime;

public interface RevokedTokenRepo extends JpaRepository<RevokedToken, Long> {
    boolean existsByJti(String jti);

    @Modifying
    long deleteByExpiresAtBefore(LocalDateTime fecha);
}
