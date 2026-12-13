package daw2a.gestioneventos.servicio;

import daw2a.gestioneventos.config.JwtService;
import daw2a.gestioneventos.config.RevokedTokenService;
import daw2a.gestioneventos.dominio.Rol;
import daw2a.gestioneventos.dominio.Usuario;
import daw2a.gestioneventos.dto.AuthResponseDTO;
import daw2a.gestioneventos.dto.LoginRequestDTO;
import daw2a.gestioneventos.dto.RegistroRequestDTO;
import daw2a.gestioneventos.dto.UsuarioResponseDTO;
import daw2a.gestioneventos.exception.UsuarioDuplicadoException;
import daw2a.gestioneventos.exception.UsuarioNoEncontradoException;
import daw2a.gestioneventos.repo.UsuarioRepo;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepo usuarioRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RevokedTokenService revokedTokenService;

    public AuthService(UsuarioRepo usuarioRepo,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       RevokedTokenService revokedTokenService) {
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.revokedTokenService = revokedTokenService;
    }

    @Transactional
    public UsuarioResponseDTO registrar(RegistroRequestDTO dto) {
        if (usuarioRepo.existsByUsername(dto.getUsername())) {
            throw new UsuarioDuplicadoException(dto.getUsername());
        }
        Rol rol = dto.getRol() != null ? dto.getRol() : Rol.PARTICIPANTE;
        Usuario usuario = Usuario.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .rol(rol)
                .build();
        Usuario guardado = usuarioRepo.save(usuario);
        return toResponse(guardado);
    }

    public AuthResponseDTO login(LoginRequestDTO dto) {
        Usuario usuario = usuarioRepo.findByUsername(dto.getUsername())
                .orElse(null);
        if (usuario == null || !passwordEncoder.matches(dto.getPassword(), usuario.getPassword())) {
            throw new BadCredentialsException("Credenciales inválidas");
        }
        String token = jwtService.generarToken(usuario);
        return AuthResponseDTO.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationMs() / 1000)
                .username(usuario.getUsername())
                .rol(usuario.getRol().name())
                .build();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO obtenerPorUsername(String username) {
        Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new UsuarioNoEncontradoException(username));
        return toResponse(usuario);
    }

    @Transactional
    public void logout(String token) {
        String jti = jwtService.extraerJti(token);
        revokedTokenService.revocar(jti, jwtService.extraerExpiracion(token));
    }

    private UsuarioResponseDTO toResponse(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .id(usuario.getId())
                .username(usuario.getUsername())
                .rol(usuario.getRol())
                .build();
    }
}
