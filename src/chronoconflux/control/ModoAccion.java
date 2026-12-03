package chronoconflux.control;

/** Qué hará el próximo clic sobre el tablero. */
public enum ModoAccion {
    /** Modo por defecto: clic en casilla azul = mover, clic en enemigo rojo = atacar. */
    MOVER,
    /** Solo se marcan y aceptan objetivos de ataque. */
    ATACAR,
    /** Se espera la casilla central de la habilidad preparada. */
    HABILIDAD
}
