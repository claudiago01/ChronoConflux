package chronoconflux.modelo.objetivos;

import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.unidades.Unidad;

/**
 * Capturar un punto: un héroe debe ocupar la casilla objetivo al final de varias rondas
 * (acumulativas). Mantiene su propio contador, por eso se serializa con la partida.
 */
public class CapturarPosicion implements ObjetivoMision {
    private static final long serialVersionUID = 1L;

    private final Coordenada posicion;
    private final int rondasNecesarias;
    private int rondasControladas;

    public CapturarPosicion(Coordenada posicion, int rondasNecesarias) {
        if (rondasNecesarias <= 0) {
            throw new IllegalArgumentException("Las rondas necesarias deben ser positivas");
        }
        this.posicion = posicion;
        this.rondasNecesarias = rondasNecesarias;
    }

    public Coordenada getPosicion() {
        return posicion;
    }

    public int getRondasControladas() {
        return rondasControladas;
    }

    @Override
    public String getDescripcion() {
        return "Controla el Núcleo " + posicion + " al final de " + rondasNecesarias
                + " rondas (o elimina a todos los enemigos)";
    }

    @Override
    public String getProgreso(ContextoObjetivo ctx) {
        return "Núcleo controlado: " + rondasControladas + "/" + rondasNecesarias + " rondas";
    }

    @Override
    public boolean cumplido(ContextoObjetivo ctx) {
        return rondasControladas >= rondasNecesarias;
    }

    @Override
    public void alFinalizarRonda(ContextoObjetivo ctx) {
        Unidad u = ctx.getTablero().getUnidad(posicion);
        if (u != null && u.esHeroe() && u.estaViva()) {
            rondasControladas++;
        }
    }
}
