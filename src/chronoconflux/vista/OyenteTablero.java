package chronoconflux.vista;

import chronoconflux.modelo.tablero.Coordenada;

/**
 * Recibe la interacción del ratón con el tablero. Lo implementa el controlador; así la
 * vista no depende del paquete de control.
 */
public interface OyenteTablero {

    /** Clic sobre una casilla ({@code secundario} = botón derecho). */
    void casillaPulsada(Coordenada casilla, boolean secundario);

    /** El ratón pasa sobre una casilla ({@code null} si sale del tablero). */
    void casillaSobrevolada(Coordenada casilla);
}
