package chronoconflux.modelo.unidades;

import chronoconflux.modelo.ia.ComportamientoIA;
import chronoconflux.modelo.ia.ContextoIA;
import chronoconflux.modelo.tablero.Coordenada;

import java.util.Collections;

/**
 * Enemigo controlado por la máquina. Delega su toma de decisiones en un
 * {@link ComportamientoIA} (patrón Estrategia), de modo que el mismo tipo de enemigo
 * podría cambiar de comportamiento sin crear subclases nuevas.
 */
public class Enemigo extends Unidad {
    private static final long serialVersionUID = 1L;

    private final ComportamientoIA comportamiento;
    private final int recompensaXp;
    private final String plantillaId;
    private Coordenada puntoGuardia;

    public Enemigo(String id, String nombre, String descripcion, Faccion faccion, Rol rol,
                   int vida, int ataque, int defensa, int movimiento, int alcance,
                   ComportamientoIA comportamiento, int recompensaXp) {
        super(id, nombre, descripcion, faccion, rol, vida, ataque, defensa, movimiento, alcance,
                Collections.emptyList());
        if (!faccion.isEnemiga()) {
            throw new IllegalArgumentException("Un enemigo debe pertenecer a una facción enemiga");
        }
        this.comportamiento = comportamiento;
        this.recompensaXp = recompensaXp;
        this.plantillaId = id;
    }

    /** Crea una instancia concreta (con id propio) a partir de la plantilla del catálogo. */
    public Enemigo(Enemigo plantilla, String nuevoId) {
        super(plantilla, nuevoId);
        this.comportamiento = plantilla.comportamiento;
        this.recompensaXp = plantilla.recompensaXp;
        this.plantillaId = plantilla.plantillaId;
    }

    @Override
    public boolean esHeroe() {
        return false;
    }

    public ComportamientoIA getComportamiento() {
        return comportamiento;
    }

    public int getRecompensaXp() {
        return recompensaXp;
    }

    public String getPlantillaId() {
        return plantillaId;
    }

    /** Posición que defiende el comportamiento "defender posición". */
    public Coordenada getPuntoGuardia() {
        return puntoGuardia;
    }

    public void setPuntoGuardia(Coordenada puntoGuardia) {
        this.puntoGuardia = puntoGuardia;
    }

    /** Ejecuta el turno de este enemigo según su comportamiento. */
    public void actuar(ContextoIA contexto) {
        comportamiento.actuar(this, contexto);
    }
}
