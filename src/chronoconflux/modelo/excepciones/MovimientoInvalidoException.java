package chronoconflux.modelo.excepciones;

/** Movimiento a una casilla ocupada, intransitable, fuera del tablero o fuera del rango. */
public class MovimientoInvalidoException extends AccionInvalidaException {
    private static final long serialVersionUID = 1L;

    public MovimientoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
