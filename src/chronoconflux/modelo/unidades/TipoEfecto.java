package chronoconflux.modelo.unidades;

/** Estados temporales que puede tener una unidad. */
public enum TipoEfecto {
    /** Suma su valor al ataque. */
    BUFF_ATAQUE("Ataque +"),
    /** Suma su valor a la defensa. */
    BUFF_DEFENSA("Defensa +"),
    /** No puede moverse, pero sí atacar o usar habilidades. */
    INMOVILIZADO("Inmovilizado"),
    /** Pierde sus puntos de acción del turno. */
    ATURDIDO("Aturdido");

    private final String etiqueta;

    TipoEfecto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
