package chronoconflux.modelo.unidades;

/** Rol táctico de una unidad. Determina también la figura con la que se dibuja. */
public enum Rol {
    TANQUE("Tanque"),
    DANO("Daño"),
    SOPORTE("Soporte"),
    CONTROL("Control");

    private final String nombre;

    Rol(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
