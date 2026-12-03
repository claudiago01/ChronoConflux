package chronoconflux.modelo.partida;

/** Bando que tiene el turno. */
public enum Fase {
    JUGADOR("Tu turno"),
    MAQUINA("Turno de Oblivion Core");

    private final String descripcion;

    Fase(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
