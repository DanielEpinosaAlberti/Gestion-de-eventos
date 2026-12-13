package daw2a.gestioneventos.exception;

public class ParticipanteNoEncontradoException extends RuntimeException {
    public ParticipanteNoEncontradoException(Long id) {
        super("Participante no encontrado con id=" + id);
    }
}
