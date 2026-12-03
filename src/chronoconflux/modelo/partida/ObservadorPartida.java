package chronoconflux.modelo.partida;

/** Recibe los eventos de una partida (lo implementa el controlador). */
public interface ObservadorPartida {

    void notificar(EventoJuego evento);
}
