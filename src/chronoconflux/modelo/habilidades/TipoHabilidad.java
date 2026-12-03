package chronoconflux.modelo.habilidades;

/**
 * Los seis tipos reutilizables de habilidad definidos en el documento de proyecto.
 * Actúa además como fábrica: a partir del tipo y de los valores del catálogo crea la
 * implementación concreta.
 */
public enum TipoHabilidad {
    DANO_DIRECTO("Daño directo", false),
    CURACION("Curación", true),
    BUFF_DEFENSA("Buff de defensa", true),
    BUFF_ATAQUE("Buff de ataque", true),
    PASIVA("Pasiva", true),
    CONTROL("Control", false);

    private final String nombre;
    private final boolean afectaAliados;

    TipoHabilidad(String nombre, boolean afectaAliados) {
        this.nombre = nombre;
        this.afectaAliados = afectaAliados;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isAfectaAliados() {
        return afectaAliados;
    }

    /** Método fábrica: crea la habilidad del tipo correspondiente. */
    public Habilidad crear(String nombre, String descripcion, int potencia, int alcance, int radio,
                           int duracion, int costePA, int enfriamiento) {
        switch (this) {
            case DANO_DIRECTO:
                return new DanoDirecto(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
            case CURACION:
                return new Curacion(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
            case BUFF_DEFENSA:
                return new BuffDefensa(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
            case BUFF_ATAQUE:
                return new BuffAtaque(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
            case PASIVA:
                return new Pasiva(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
            case CONTROL:
                return new Control(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
            default:
                throw new IllegalStateException("Tipo no soportado: " + this);
        }
    }
}
