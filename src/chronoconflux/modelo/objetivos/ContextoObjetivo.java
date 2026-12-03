package chronoconflux.modelo.objetivos;

import chronoconflux.modelo.tablero.Tablero;

/** Información de la partida que necesitan los objetivos de misión (implementado por Partida). */
public interface ContextoObjetivo {

    Tablero getTablero();

    /** Rondas completas transcurridas desde el inicio de la misión. */
    int getRondasCompletadas();

    int contarEnemigosVivos();
}
