package chronoconflux.modelo.ia;

/** Comportamientos disponibles en el catálogo de enemigos (fábrica de estrategias). */
public enum TipoComportamiento {
    PERSEGUIR,
    MANTENER_DISTANCIA,
    DEFENDER;

    public ComportamientoIA crear() {
        switch (this) {
            case PERSEGUIR:
                return new Perseguir();
            case MANTENER_DISTANCIA:
                return new MantenerDistancia();
            case DEFENDER:
                return new DefenderPosicion();
            default:
                throw new IllegalStateException("Comportamiento no soportado: " + this);
        }
    }
}
