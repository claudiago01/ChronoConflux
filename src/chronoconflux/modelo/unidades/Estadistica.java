package chronoconflux.modelo.unidades;

/** Estadísticas que un Fragmento de Realidad puede mejorar de forma permanente. */
public enum Estadistica {
    VIDA("Vida máxima", 8),
    ATAQUE("Ataque", 2),
    DEFENSA("Defensa", 1);

    private final String nombre;
    private final int incremento;

    Estadistica(String nombre, int incremento) {
        this.nombre = nombre;
        this.incremento = incremento;
    }

    public String getNombre() {
        return nombre;
    }

    public int getIncremento() {
        return incremento;
    }
}
