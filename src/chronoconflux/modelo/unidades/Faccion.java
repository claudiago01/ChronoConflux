package chronoconflux.modelo.unidades;

/**
 * Facciones temporales. Las cuatro primeras reclutan héroes; las tres últimas son las
 * facciones enemigas corrompidas por Oblivion Core.
 */
public enum Faccion {
    ANTIGUO("Antiguo", false),
    MEDIEVAL("Medieval", false),
    FUTURISTA("Futurista", false),
    MISTICO("Místico", false),
    ANTIGUO_CORROMPIDO("Antiguo corrompido", true),
    FUTURISTA_HOSTIL("Futurista hostil", true),
    MISTICO_OSCURO("Místico oscuro", true);

    private final String nombre;
    private final boolean enemiga;

    Faccion(String nombre, boolean enemiga) {
        this.nombre = nombre;
        this.enemiga = enemiga;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isEnemiga() {
        return enemiga;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
