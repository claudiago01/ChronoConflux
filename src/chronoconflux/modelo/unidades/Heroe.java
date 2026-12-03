package chronoconflux.modelo.unidades;

import chronoconflux.modelo.habilidades.Habilidad;

import java.util.Collections;

/**
 * Héroe reclutable del jugador. Añade a {@link Unidad} la progresión por experiencia,
 * el coste en energía temporal, la sinergia de facción y la posibilidad de aprender
 * una habilidad extra gracias a una Reliquia de Facción.
 */
public class Heroe extends Unidad {
    private static final long serialVersionUID = 1L;

    /** Experiencia necesaria por nivel (nivel × XP_POR_NIVEL). */
    public static final int XP_POR_NIVEL = 50;

    private final String titulo;
    private final int costeEnergia;
    private int nivel = 1;
    private int experiencia;
    private int experienciaTotal;
    private int nivelSinergia;
    private boolean tieneReliquia;

    public Heroe(String id, String nombre, String titulo, String personalidad, Faccion faccion, Rol rol,
                 int vida, int ataque, int defensa, int movimiento, int alcance, int costeEnergia,
                 Habilidad habilidad) {
        super(id, nombre, personalidad, faccion, rol, vida, ataque, defensa, movimiento, alcance,
                Collections.singletonList(habilidad));
        if (faccion.isEnemiga()) {
            throw new IllegalArgumentException("Un héroe no puede pertenecer a una facción enemiga");
        }
        this.titulo = titulo;
        this.costeEnergia = costeEnergia;
    }

    /** Copia un héroe del catálogo para usarlo en una campaña (las plantillas no se modifican). */
    public Heroe(Heroe plantilla) {
        super(plantilla, plantilla.getId());
        this.titulo = plantilla.titulo;
        this.costeEnergia = plantilla.costeEnergia;
    }

    @Override
    public boolean esHeroe() {
        return true;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getCosteEnergia() {
        return costeEnergia;
    }

    public int getNivel() {
        return nivel;
    }

    public int getExperiencia() {
        return experiencia;
    }

    public int getExperienciaTotal() {
        return experienciaTotal;
    }

    public int getXpSiguienteNivel() {
        return nivel * XP_POR_NIVEL;
    }

    public boolean tieneReliquia() {
        return tieneReliquia;
    }

    public int getNivelSinergia() {
        return nivelSinergia;
    }

    void setNivelSinergia(int nivelSinergia) {
        this.nivelSinergia = nivelSinergia;
    }

    /**
     * Suma experiencia y sube de nivel tantas veces como corresponda.
     *
     * @return {@code true} si subió al menos un nivel
     */
    public boolean ganarExperiencia(int xp) {
        if (xp <= 0) {
            return false;
        }
        experiencia += xp;
        experienciaTotal += xp;
        boolean subio = false;
        while (experiencia >= getXpSiguienteNivel()) {
            experiencia -= getXpSiguienteNivel();
            nivel++;
            // Cada nivel: +4 vida, +1 ataque y +1 defensa en los niveles pares.
            mejorar(4, 1, nivel % 2 == 0 ? 1 : 0);
            subio = true;
        }
        return subio;
    }

    /** Mejora permanente de un Fragmento de Realidad. */
    public void aplicarFragmento(Estadistica estadistica) {
        int inc = estadistica.getIncremento();
        switch (estadistica) {
            case VIDA:
                mejorar(inc, 0, 0);
                break;
            case ATAQUE:
                mejorar(0, inc, 0);
                break;
            case DEFENSA:
                mejorar(0, 0, inc);
                break;
            default:
                break;
        }
    }

    /**
     * Aprende la habilidad de una Reliquia de Facción. Cada héroe solo puede tener una.
     *
     * @return {@code false} si ya tenía una reliquia
     */
    public boolean aprenderReliquia(Habilidad habilidad) {
        if (tieneReliquia) {
            return false;
        }
        agregarHabilidad(habilidad);
        tieneReliquia = true;
        return true;
    }

    @Override
    public double getMultiplicadorDano() {
        return Sinergias.multiplicadorDano(getFaccion(), nivelSinergia);
    }

    @Override
    public double getMultiplicadorPotencia() {
        return Sinergias.multiplicadorPotencia(getFaccion(), nivelSinergia);
    }

    @Override
    protected int bonusDefensaExtra() {
        return Sinergias.bonusDefensa(getFaccion(), nivelSinergia);
    }

    @Override
    public int regeneracionInicioTurno() {
        return super.regeneracionInicioTurno() + Sinergias.regeneracion(getFaccion(), nivelSinergia);
    }
}
