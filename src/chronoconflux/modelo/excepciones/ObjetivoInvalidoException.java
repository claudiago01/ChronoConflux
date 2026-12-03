package chronoconflux.modelo.excepciones;

/** El objetivo de un ataque o habilidad no es válido (fuera de alcance, aliado, vacío...). */
public class ObjetivoInvalidoException extends AccionInvalidaException {
    private static final long serialVersionUID = 1L;

    public ObjetivoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
