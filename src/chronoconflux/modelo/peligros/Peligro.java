package chronoconflux.modelo.peligros;

import chronoconflux.modelo.unidades.Unidad;

import java.io.Serializable;

/**
 * Peligro ambiental asociado a una casilla. Se modela como interfaz con métodos por defecto
 * porque cada peligro solo redefine el momento en que actúa (al entrar, al final de la ronda
 * o modificando el ataque); no comparten estado, así que una clase abstracta no aportaría nada.
 */
public interface Peligro extends Serializable {

    String getNombre();

    String getDescripcion();

    /** Símbolo usado en los archivos de mapa y en la consola. */
    char getSimbolo();

    /**
     * Efecto al entrar en la casilla.
     *
     * @return mensaje descriptivo o {@code null} si no ocurre nada
     */
    default String alEntrar(Unidad unidad) {
        return null;
    }

    /** @return daño que sufre la unidad que permanece en la casilla al terminar la ronda. */
    default int danoFinRonda() {
        return 0;
    }

    /** @return multiplicador del ataque de la unidad situada en la casilla. */
    default double modificadorAtaque() {
        return 1.0;
    }
}
