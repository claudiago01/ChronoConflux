package chronoconflux.modelo.excepciones;

/** La habilidad es pasiva o está en enfriamiento. */
public class HabilidadNoDisponibleException extends AccionInvalidaException {
    private static final long serialVersionUID = 1L;

    public HabilidadNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
