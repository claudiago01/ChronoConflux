package chronoconflux.modelo.partida;

import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.unidades.Unidad;

/**
 * Notificación inmutable de algo que ocurrió en la partida. El modelo la emite sin saber
 * quién la escucha, de modo que no depende de la vista (patrón Observador).
 */
public final class EventoJuego {

    private final TipoEvento tipo;
    private final String mensaje;
    private final String idUnidad;
    private final Coordenada origen;
    private final Coordenada posicion;
    private final int valor;

    public EventoJuego(TipoEvento tipo, String mensaje, Unidad unidad, Coordenada origen,
                       Coordenada posicion, int valor) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.idUnidad = unidad != null ? unidad.getId() : null;
        this.origen = origen;
        this.posicion = posicion;
        this.valor = valor;
    }

    /** Evento informativo sin posición. */
    public static EventoJuego info(TipoEvento tipo, String mensaje) {
        return new EventoJuego(tipo, mensaje, null, null, null, 0);
    }

    public TipoEvento getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public String getIdUnidad() {
        return idUnidad;
    }

    public Coordenada getOrigen() {
        return origen;
    }

    public Coordenada getPosicion() {
        return posicion;
    }

    public int getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return "[" + tipo + "] " + mensaje;
    }
}
