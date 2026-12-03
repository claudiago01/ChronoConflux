package chronoconflux.modelo.tablero;

import chronoconflux.modelo.peligros.Peligro;
import chronoconflux.modelo.premios.Premio;
import chronoconflux.modelo.unidades.Unidad;

import java.io.Serializable;

/**
 * Celda del tablero. Conoce su terreno y, opcionalmente, la unidad que la ocupa,
 * un peligro activo y un premio por recoger. Garantiza la regla "una casilla, una unidad".
 */
public class Casilla implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Coordenada coordenada;
    private final Terreno terreno;
    private Unidad unidad;
    private Peligro peligro;
    private Premio premio;
    private boolean zonaDespliegue;

    public Casilla(Coordenada coordenada, Terreno terreno) {
        this.coordenada = coordenada;
        this.terreno = terreno;
    }

    public Coordenada getCoordenada() {
        return coordenada;
    }

    public Terreno getTerreno() {
        return terreno;
    }

    public Unidad getUnidad() {
        return unidad;
    }

    /** Solo el {@link Tablero} cambia el ocupante, para mantener la coherencia unidad-posición. */
    void setUnidad(Unidad unidad) {
        this.unidad = unidad;
    }

    public Peligro getPeligro() {
        return peligro;
    }

    public void setPeligro(Peligro peligro) {
        this.peligro = peligro;
    }

    public Premio getPremio() {
        return premio;
    }

    public void setPremio(Premio premio) {
        this.premio = premio;
    }

    /**
     * Retira y devuelve el premio de la casilla.
     *
     * @return el premio que había o {@code null}
     */
    public Premio recogerPremio() {
        Premio p = premio;
        premio = null;
        return p;
    }

    public boolean isZonaDespliegue() {
        return zonaDespliegue;
    }

    public void setZonaDespliegue(boolean zonaDespliegue) {
        this.zonaDespliegue = zonaDespliegue;
    }

    public boolean esTransitable() {
        return terreno.isTransitable();
    }

    /** @return {@code true} si se puede entrar: transitable y sin ocupante. */
    public boolean estaLibre() {
        return esTransitable() && unidad == null;
    }

    public int getBonusDefensa() {
        return terreno.getBonusDefensa();
    }
}
