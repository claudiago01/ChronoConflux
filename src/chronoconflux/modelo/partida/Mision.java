package chronoconflux.modelo.partida;

import chronoconflux.modelo.objetivos.ObjetivoMision;
import chronoconflux.modelo.tablero.Casilla;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.tablero.Tablero;
import chronoconflux.modelo.unidades.Enemigo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Escenario jugable: tablero con sus peligros y premios, enemigos colocados, objetivo
 * y consejos de introducción. Se construye a partir de un archivo de mapa.
 */
public class Mision implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int numero;
    private final String nombre;
    private final String descripcion;
    private final Tablero tablero;
    private final ObjetivoMision objetivo;
    private final List<Enemigo> enemigos;
    private final List<String> consejos;

    public Mision(int numero, String nombre, String descripcion, Tablero tablero, ObjetivoMision objetivo,
                  List<Enemigo> enemigos, List<String> consejos) {
        this.numero = numero;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tablero = tablero;
        this.objetivo = objetivo;
        this.enemigos = new ArrayList<>(enemigos);
        this.consejos = new ArrayList<>(consejos);
    }

    public int getNumero() {
        return numero;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public ObjetivoMision getObjetivo() {
        return objetivo;
    }

    public List<Enemigo> getEnemigos() {
        return Collections.unmodifiableList(enemigos);
    }

    public List<String> getConsejos() {
        return Collections.unmodifiableList(consejos);
    }

    /** Casillas marcadas como zona de despliegue de héroes, en orden de lectura. */
    public List<Coordenada> getZonaDespliegue() {
        List<Coordenada> zona = new ArrayList<>();
        for (Casilla c : tablero.todasLasCasillas()) {
            if (c.isZonaDespliegue()) {
                zona.add(c.getCoordenada());
            }
        }
        return zona;
    }
}
