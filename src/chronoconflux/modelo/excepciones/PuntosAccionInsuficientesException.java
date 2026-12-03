package chronoconflux.modelo.excepciones;

/** La unidad no dispone de puntos de acción suficientes para la acción solicitada. */
public class PuntosAccionInsuficientesException extends AccionInvalidaException {
    private static final long serialVersionUID = 1L;

    public PuntosAccionInsuficientesException(String mensaje) {
        super(mensaje);
    }
}
