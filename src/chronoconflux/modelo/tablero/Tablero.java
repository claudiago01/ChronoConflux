package chronoconflux.modelo.tablero;

import chronoconflux.modelo.excepciones.MovimientoInvalidoException;
import chronoconflux.modelo.unidades.Unidad;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Cuadrícula de casillas (8×8 en ChronoConflux). Es la única responsable de colocar,
 * mover y retirar unidades, de modo que la posición guardada en la unidad y el
 * ocupante de la casilla nunca se desincronizan.
 */
public class Tablero implements Serializable {
    private static final long serialVersionUID = 1L;

    /** Tamaño estándar del tablero según el documento de proyecto. */
    public static final int TAMANO = 8;

    private final Casilla[][] casillas;
    private final int filas;
    private final int columnas;

    /**
     * Crea el tablero a partir de una matriz de terrenos.
     *
     * @param terrenos matriz rectangular de terrenos (no puede ser vacía)
     */
    public Tablero(Terreno[][] terrenos) {
        if (terrenos == null || terrenos.length == 0 || terrenos[0].length == 0) {
            throw new IllegalArgumentException("El tablero necesita al menos una casilla");
        }
        this.filas = terrenos.length;
        this.columnas = terrenos[0].length;
        this.casillas = new Casilla[filas][columnas];
        for (int f = 0; f < filas; f++) {
            if (terrenos[f].length != columnas) {
                throw new IllegalArgumentException("Todas las filas deben tener el mismo tamaño");
            }
            for (int c = 0; c < columnas; c++) {
                casillas[f][c] = new Casilla(new Coordenada(f, c), terrenos[f][c]);
            }
        }
    }

    /** Crea un tablero vacío de llanura (útil para pruebas). */
    public static Tablero vacio(int filas, int columnas) {
        Terreno[][] t = new Terreno[filas][columnas];
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                t[f][c] = Terreno.LLANURA;
            }
        }
        return new Tablero(t);
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public boolean dentro(Coordenada c) {
        return c != null && c.getFila() >= 0 && c.getFila() < filas
                && c.getColumna() >= 0 && c.getColumna() < columnas;
    }

    public Casilla getCasilla(Coordenada c) {
        if (!dentro(c)) {
            throw new IllegalArgumentException("Coordenada fuera del tablero: " + c);
        }
        return casillas[c.getFila()][c.getColumna()];
    }

    public Casilla getCasilla(int fila, int columna) {
        return getCasilla(new Coordenada(fila, columna));
    }

    /** @return la unidad en la coordenada o {@code null} si está vacía o fuera del tablero. */
    public Unidad getUnidad(Coordenada c) {
        return dentro(c) ? getCasilla(c).getUnidad() : null;
    }

    /**
     * Coloca una unidad que todavía no está en el tablero.
     *
     * @throws MovimientoInvalidoException si la casilla no existe, no es transitable o está ocupada
     */
    public void colocar(Unidad unidad, Coordenada destino) throws MovimientoInvalidoException {
        validarDestino(destino);
        getCasilla(destino).setUnidad(unidad);
        unidad.setPosicion(destino);
    }

    /**
     * Traslada una unidad ya colocada a otra casilla libre.
     *
     * @throws MovimientoInvalidoException si el destino no es válido
     */
    public void mover(Unidad unidad, Coordenada destino) throws MovimientoInvalidoException {
        validarDestino(destino);
        retirar(unidad);
        getCasilla(destino).setUnidad(unidad);
        unidad.setPosicion(destino);
    }

    /** Quita la unidad del tablero (por ejemplo, al caer en combate). */
    public void retirar(Unidad unidad) {
        Coordenada pos = unidad.getPosicion();
        if (pos != null && dentro(pos) && getCasilla(pos).getUnidad() == unidad) {
            getCasilla(pos).setUnidad(null);
        }
        unidad.setPosicion(null);
    }

    private void validarDestino(Coordenada destino) throws MovimientoInvalidoException {
        if (!dentro(destino)) {
            throw new MovimientoInvalidoException("La casilla " + destino + " está fuera del tablero");
        }
        Casilla casilla = getCasilla(destino);
        if (!casilla.esTransitable()) {
            throw new MovimientoInvalidoException(casilla.getTerreno().getNombre() + " no es transitable");
        }
        if (casilla.getUnidad() != null) {
            throw new MovimientoInvalidoException("La casilla " + destino + " ya está ocupada");
        }
    }

    /**
     * Devuelve todas las coordenadas a una distancia entre 1 y {@code rango} del origen.
     * Se recorre la cuadrícula completa: con un tablero de 64 casillas es trivial y evita
     * cualquier algoritmo de búsqueda.
     */
    public List<Coordenada> coordenadasEnRango(Coordenada origen, int rango) {
        List<Coordenada> resultado = new ArrayList<>();
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Coordenada coord = casillas[f][c].getCoordenada();
                int d = coord.distancia(origen);
                if (d >= 1 && d <= rango) {
                    resultado.add(coord);
                }
            }
        }
        return resultado;
    }

    /** @return lista con todas las casillas en orden de lectura. */
    public List<Casilla> todasLasCasillas() {
        List<Casilla> lista = new ArrayList<>();
        for (Casilla[] fila : casillas) {
            for (Casilla c : fila) {
                lista.add(c);
            }
        }
        return lista;
    }

    /**
     * Representación de texto del tablero para la consola (hito de la Fase 1).
     * Héroes en mayúscula, enemigos en minúscula, premios '*', peligros con su símbolo.
     */
    public String dibujarConsola() {
        StringBuilder sb = new StringBuilder("    ");
        for (int c = 0; c < columnas; c++) {
            sb.append(c).append(' ');
        }
        sb.append('\n');
        for (int f = 0; f < filas; f++) {
            sb.append(' ').append(f).append("  ");
            for (int c = 0; c < columnas; c++) {
                Casilla casilla = casillas[f][c];
                char ch;
                if (casilla.getUnidad() != null) {
                    char inicial = casilla.getUnidad().getNombre().charAt(0);
                    ch = casilla.getUnidad().esHeroe() ? Character.toUpperCase(inicial)
                            : Character.toLowerCase(inicial);
                } else if (casilla.getPremio() != null) {
                    ch = '*';
                } else if (casilla.getPeligro() != null) {
                    ch = casilla.getPeligro().getSimbolo();
                } else {
                    ch = casilla.getTerreno().getSimbolo();
                }
                sb.append(ch).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
