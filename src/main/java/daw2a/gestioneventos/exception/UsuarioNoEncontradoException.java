package daw2a.gestioneventos.exception;

public class UsuarioNoEncontradoException extends RuntimeException {
    public UsuarioNoEncontradoException(String username) {
        super("Usuario no encontrado con username=" + username);
    }
}
