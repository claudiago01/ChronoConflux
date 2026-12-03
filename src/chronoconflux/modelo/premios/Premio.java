package chronoconflux.modelo.premios;

import chronoconflux.modelo.unidades.Heroe;

import java.io.Serializable;

/** Objeto recogible del tablero. Lo recoge el héroe que entra en su casilla. */
public interface Premio extends Serializable {

    String getNombre();

    String getDescripcion();

    /**
     * Aplica el premio al héroe que lo recoge.
     *
     * @return mensaje que describe el efecto obtenido
     */
    String aplicar(Heroe heroe, ContextoPremio contexto);
}
