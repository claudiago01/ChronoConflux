package chronoconflux.modelo.ia;

import chronoconflux.modelo.excepciones.AccionInvalidaException;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.tablero.Tablero;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Heroe;

import java.util.List;

/**
 * Utilidades compartidas por los comportamientos. Todas las decisiones se basan en la
 * distancia en casillas: se recorren las casillas al alcance del movimiento y se elige la
 * de mejor puntuación. No se usan algoritmos de búsqueda de caminos.
 */
public abstract class ComportamientoBase implements ComportamientoIA {
    private static final long serialVersionUID = 1L;

    /** Función de puntuación de una casilla candidata (menor es mejor). */
    protected interface Evaluador {
        int puntuar(Coordenada candidata);
    }

    /** Héroe vivo más cercano al enemigo, o {@code null} si no queda ninguno. */
    protected Heroe heroeMasCercano(Enemigo e, ContextoIA ctx) {
        Heroe mejor = null;
        int mejorDist = Integer.MAX_VALUE;
        for (Heroe h : ctx.getHeroesVivos()) {
            int d = h.getPosicion().distancia(e.getPosicion());
            if (d < mejorDist) {
                mejorDist = d;
                mejor = h;
            }
        }
        return mejor;
    }

    /** Distancia de una coordenada al héroe más cercano a ella. */
    protected int distanciaAlHeroeMasCercano(Coordenada c, ContextoIA ctx) {
        int min = Integer.MAX_VALUE;
        for (Heroe h : ctx.getHeroesVivos()) {
            min = Math.min(min, h.getPosicion().distancia(c));
        }
        return min;
    }

    /** Entre los héroes al alcance de ataque, el de menos vida (rematar es prioritario). */
    protected Heroe objetivoEnAlcance(Enemigo e, ContextoIA ctx) {
        Heroe mejor = null;
        for (Heroe h : ctx.getHeroesVivos()) {
            if (h.getPosicion().distancia(e.getPosicion()) <= e.getAlcance()
                    && (mejor == null || h.getVida() < mejor.getVida())) {
                mejor = h;
            }
        }
        return mejor;
    }

    /** Ataca si hay un objetivo al alcance. @return {@code true} si atacó. */
    protected boolean intentarAtacar(Enemigo e, ContextoIA ctx) {
        if (!e.puedeActuar()) {
            return false;
        }
        Heroe objetivo = objetivoEnAlcance(e, ctx);
        if (objetivo == null) {
            return false;
        }
        try {
            ctx.atacar(e, objetivo);
            return true;
        } catch (AccionInvalidaException ex) {
            return false;
        }
    }

    /**
     * Mueve al enemigo a la casilla libre (dentro de su movimiento) con menor puntuación.
     * Si ninguna mejora la posición actual, no se mueve.
     *
     * @return {@code true} si se movió
     */
    protected boolean moverSegun(Enemigo e, ContextoIA ctx, Evaluador evaluador) {
        if (!e.puedeMoverse()) {
            return false;
        }
        Tablero t = ctx.getTablero();
        Coordenada mejor = null;
        int mejorPuntuacion = evaluador.puntuar(e.getPosicion());
        List<Coordenada> candidatas = t.coordenadasEnRango(e.getPosicion(), e.getMovimiento());
        for (Coordenada c : candidatas) {
            if (t.getCasilla(c).estaLibre()) {
                int p = evaluador.puntuar(c);
                if (p < mejorPuntuacion) {
                    mejorPuntuacion = p;
                    mejor = c;
                }
            }
        }
        if (mejor == null) {
            return false;
        }
        try {
            ctx.moverUnidad(e, mejor);
            return true;
        } catch (AccionInvalidaException ex) {
            return false;
        }
    }
}
