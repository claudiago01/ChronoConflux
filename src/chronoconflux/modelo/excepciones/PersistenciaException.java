package chronoconflux.modelo.excepciones;

/** Error de entrada/salida al guardar o cargar partidas o la tabla de clasificación. */
public class PersistenciaException extends ChronoException {
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}
