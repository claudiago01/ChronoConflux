package chronoconflux.modelo.premios;

/** Servicios de la partida que un premio puede necesitar (implementado por Partida). */
public interface ContextoPremio {

    /** Suma energía temporal disponible para desplegar refuerzos. */
    void agregarEnergia(int cantidad);
}
