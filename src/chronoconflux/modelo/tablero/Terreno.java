package chronoconflux.modelo.tablero;

/**
 * Tipos de terreno del tablero. Cada terreno define si es transitable y el bonus
 * de defensa que otorga a la unidad que lo ocupa.
 */
public enum Terreno {
    LLANURA('.', "Llanura temporal", 0, true),
    BOSQUE('B', "Bosque fosilizado", 1, true),
    RUINAS('R', "Ruinas de una era", 2, true),
    MURO('M', "Muro cronal", 0, false),
    AGUA('A', "Río del tiempo", 0, false);

    private final char simbolo;
    private final String nombre;
    private final int bonusDefensa;
    private final boolean transitable;

    Terreno(char simbolo, String nombre, int bonusDefensa, boolean transitable) {
        this.simbolo = simbolo;
        this.nombre = nombre;
        this.bonusDefensa = bonusDefensa;
        this.transitable = transitable;
    }

    public char getSimbolo() {
        return simbolo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getBonusDefensa() {
        return bonusDefensa;
    }

    public boolean isTransitable() {
        return transitable;
    }

    /**
     * Busca el terreno asociado a un símbolo de los archivos de mapa.
     *
     * @return el terreno o {@code null} si el símbolo no es un terreno
     */
    public static Terreno desdeSimbolo(char c) {
        for (Terreno t : values()) {
            if (t.simbolo == c) {
                return t;
            }
        }
        return null;
    }
}
