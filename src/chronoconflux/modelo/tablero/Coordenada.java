package chronoconflux.modelo.tablero;

import java.io.Serializable;

/**
 * Posición inmutable (fila, columna) dentro del tablero.
 * Las distancias se miden en casillas con la métrica Manhattan, tal como exigen
 * las restricciones del curso (sin algoritmos de búsqueda de caminos).
 */
public final class Coordenada implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int fila;
    private final int columna;

    public Coordenada(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    /**
     * Distancia en casillas (|Δfila| + |Δcolumna|).
     *
     * @param otra coordenada destino
     * @return número de casillas entre ambas posiciones
     */
    public int distancia(Coordenada otra) {
        return Math.abs(fila - otra.fila) + Math.abs(columna - otra.columna);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Coordenada)) {
            return false;
        }
        Coordenada otra = (Coordenada) o;
        return fila == otra.fila && columna == otra.columna;
    }

    @Override
    public int hashCode() {
        return 31 * fila + columna;
    }

    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
}
