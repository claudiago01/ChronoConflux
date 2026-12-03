package chronoconflux.modelo.excepciones;

/** Error al formar el equipo o al desplegar héroes (energía temporal insuficiente, tamaño de equipo...). */
public class DespliegueException extends AccionInvalidaException {
    private static final long serialVersionUID = 1L;

    public DespliegueException(String mensaje) {
        super(mensaje);
    }
}
