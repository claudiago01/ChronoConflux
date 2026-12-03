package chronoconflux.modelo.excepciones;

/**
 * Excepción raíz del dominio de ChronoConflux. Todas las excepciones propias del juego
 * heredan de ella, lo que permite capturarlas de forma uniforme en el controlador.
 */
public class ChronoException extends Exception {
    private static final long serialVersionUID = 1L;

    public ChronoException(String mensaje) {
        super(mensaje);
    }

    public ChronoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
