package chronoconflux.modelo.partida;

/** Tipos de evento que la partida comunica a sus observadores (vista, sonido, registro). */
public enum TipoEvento {
    INFO,
    TURNO,
    MOVIMIENTO,
    ATAQUE,
    HABILIDAD,
    DANO,
    CURACION,
    BUFF,
    CONTROL,
    MUERTE,
    EXPERIENCIA,
    SUBIDA_NIVEL,
    PREMIO,
    PELIGRO,
    DESPLIEGUE,
    VICTORIA,
    DERROTA
}
