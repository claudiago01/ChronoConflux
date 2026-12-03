package chronoconflux.modelo.habilidades;

import chronoconflux.modelo.unidades.Unidad;

/**
 * Implementación común de {@link Habilidad}: almacena los valores del catálogo y gestiona
 * el enfriamiento. Las subclases solo redefinen {@link #aplicar(Unidad, Unidad)} y, si
 * procede, {@link #esActivable()} o {@link #efectoPasivo(Unidad)}.
 */
public abstract class HabilidadBase implements Habilidad {
    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final String descripcion;
    private final int potencia;
    private final int alcance;
    private final int radio;
    private final int duracion;
    private final int costePA;
    private final int enfriamiento;
    private int enfriamientoRestante;

    protected HabilidadBase(String nombre, String descripcion, int potencia, int alcance, int radio,
                            int duracion, int costePA, int enfriamiento) {
        if (potencia < 0 || alcance < 0 || radio < 0 || duracion < 0 || costePA < 0 || enfriamiento < 0) {
            throw new IllegalArgumentException("Valores negativos en la habilidad " + nombre);
        }
        if (costePA > Unidad.PA_POR_TURNO) {
            throw new IllegalArgumentException("El coste de " + nombre + " supera los PA por turno");
        }
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.potencia = potencia;
        this.alcance = alcance;
        this.radio = radio;
        this.duracion = duracion;
        this.costePA = costePA;
        this.enfriamiento = enfriamiento;
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public int getPotencia() {
        return potencia;
    }

    @Override
    public int getAlcance() {
        return alcance;
    }

    @Override
    public int getRadio() {
        return radio;
    }

    @Override
    public int getDuracion() {
        return duracion;
    }

    @Override
    public int getCostePA() {
        return costePA;
    }

    @Override
    public int getEnfriamiento() {
        return enfriamiento;
    }

    @Override
    public int getEnfriamientoRestante() {
        return enfriamientoRestante;
    }

    @Override
    public boolean esActivable() {
        return true;
    }

    @Override
    public boolean estaDisponible() {
        return esActivable() && enfriamientoRestante == 0;
    }

    @Override
    public boolean afectaAliados() {
        return getTipo().isAfectaAliados();
    }

    @Override
    public void iniciarEnfriamiento() {
        enfriamientoRestante = enfriamiento;
    }

    @Override
    public void reducirEnfriamiento() {
        if (enfriamientoRestante > 0) {
            enfriamientoRestante--;
        }
    }

    @Override
    public void reiniciarEnfriamiento() {
        enfriamientoRestante = 0;
    }

    /** Potencia tras aplicar el multiplicador del usuario (sinergia mística). */
    protected int potenciaEfectiva(Unidad usuario) {
        return (int) Math.round(potencia * usuario.getMultiplicadorPotencia());
    }

    @Override
    public Habilidad copiar() {
        return getTipo().crear(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
    }

    /** Resumen breve para la interfaz. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(nombre).append(" [").append(getTipo().getNombre());
        if (esActivable()) {
            sb.append(", ").append(costePA).append(" PA, alcance ").append(alcance);
            if (radio > 0) {
                sb.append(", área ").append(radio);
            }
        }
        return sb.append(']').toString();
    }
}
