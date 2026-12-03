package chronoconflux.modelo.excepciones;

/**
 * Se lanza cuando el jugador o la máquina intenta realizar una acción que las reglas
 * del juego no permiten (mover, atacar, usar habilidad o desplegar fuera de las reglas).
 */
public class AccionInvalidaException extends ChronoException {
    private static final long serialVersionUID = 1L;

    public AccionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
