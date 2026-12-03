package chronoconflux.modelo.objetivos;

import java.io.Serializable;

/**
 * Objetivo alternativo de una misión. Eliminar a todos los enemigos siempre da la victoria;
 * el objetivo define además otra forma de ganar (sobrevivir, capturar...).
 */
public interface ObjetivoMision extends Serializable {

    String getDescripcion();

    /** Texto breve con el progreso actual, para el HUD. */
    String getProgreso(ContextoObjetivo ctx);

    boolean cumplido(ContextoObjetivo ctx);

    /** Se invoca al cerrar cada ronda (para objetivos que acumulan progreso). */
    default void alFinalizarRonda(ContextoObjetivo ctx) {
    }
}
