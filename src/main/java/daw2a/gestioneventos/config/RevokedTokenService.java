package daw2a.gestioneventos.config;

import daw2a.gestioneventos.dominio.RevokedToken;
import daw2a.gestioneventos.repo.RevokedTokenRepo;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RevokedTokenService {

    private final RevokedTokenRepo repo;

    public RevokedTokenService(RevokedTokenRepo repo) {
        this.repo = repo;
    }

    @Transactional
    public void revocar(String jti, LocalDateTime expiresAt) {
        limpiarCaducados();
        if (jti == null || repo.existsByJti(jti)) {
            return;
        }
        repo.save(RevokedToken.builder().jti(jti).expiresAt(expiresAt).build());
    }

    @Transactional(readOnly = true)
    public boolean estaRevocado(String jti) {
        return jti != null && repo.existsByJti(jti);
    }

    @Transactional
    @Scheduled(fixedRate = 600_000)
    public void limpiarCaducados() {
        repo.deleteByExpiresAtBefore(LocalDateTime.now());
    }
}
