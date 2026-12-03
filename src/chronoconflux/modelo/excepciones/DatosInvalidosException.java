package chronoconflux.modelo.excepciones;

/**
 * Error de formato en un archivo de datos (catálogo de héroes, enemigos, reliquias o mapas).
 * Indica el archivo y la línea donde se detectó el problema.
 */
public class DatosInvalidosException extends ChronoException {
    private static final long serialVersionUID = 1L;

    public DatosInvalidosException(String archivo, int linea, String detalle) {
        super(archivo + (linea > 0 ? " (línea " + linea + ")" : "") + ": " + detalle);
    }

    public DatosInvalidosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
