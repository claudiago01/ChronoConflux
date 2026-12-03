package chronoconflux.modelo.partida;

import chronoconflux.modelo.unidades.Unidad;

import java.io.Serializable;
import java.util.List;

/**
 * Lleva la ronda actual y el bando activo, y aplica el inicio y el fin de turno a las
 * unidades de un bando. Usa comodines genéricos ({@code List<? extends Unidad>}) para
 * aceptar listas de héroes o de enemigos con el mismo código.
 */
public class GestorTurnos implements Serializable {
    private static final long serialVersionUID = 1L;

    private int ronda = 1;
    private Fase fase = Fase.JUGADOR;

    public int getRonda() {
        return ronda;
    }

    public Fase getFase() {
        return fase;
    }

    /** Activa un bando: sus unidades vivas recargan puntos de acción. */
    public void comenzarFase(Fase nuevaFase, List<? extends Unidad> bando) {
        this.fase = nuevaFase;
        for (Unidad u : bando) {
            if (u.estaViva()) {
                u.iniciarTurno();
            }
        }
    }

    /** Cierra el turno de un bando: se descuentan efectos y enfriamientos. */
    public void terminarFase(List<? extends Unidad> bando) {
        for (Unidad u : bando) {
            if (u.estaViva()) {
                u.finalizarTurno();
            }
        }
    }

    public void avanzarRonda() {
        ronda++;
    }
}
