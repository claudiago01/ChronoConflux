package chronoconflux.modelo.partida;

import chronoconflux.modelo.tablero.Casilla;
import chronoconflux.modelo.tablero.Tablero;
import chronoconflux.modelo.unidades.Unidad;

/**
 * Reglas de cálculo del daño de un ataque básico. Es determinista para que el jugador
 * pueda prever el resultado:
 * <pre>daño = max(1, ataque × modificadorPeligro − (defensa + bonusTerreno))</pre>
 */
public final class Combate {

    private Combate() {
    }

    public static int calcularDano(Unidad atacante, Unidad defensor, Tablero tablero) {
        double ataque = atacante.getAtaque();
        Casilla casillaAtacante = tablero.getCasilla(atacante.getPosicion());
        if (casillaAtacante.getPeligro() != null) {
            ataque *= casillaAtacante.getPeligro().modificadorAtaque();
        }
        int defensa = defensor.getDefensa() + tablero.getCasilla(defensor.getPosicion()).getBonusDefensa();
        return Math.max(1, (int) Math.round(ataque) - defensa);
    }
}
