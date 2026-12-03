package chronoconflux.modelo.partida;

import chronoconflux.modelo.excepciones.DespliegueException;
import chronoconflux.modelo.unidades.Heroe;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Campaña de un jugador: el equipo reclutado, la energía temporal, la misión actual y la
 * puntuación acumulada. La campaña es dueña de la partida en curso (composición): si la
 * campaña se descarta, la partida también.
 */
public class Campana implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int MIN_EQUIPO = 3;
    public static final int MAX_EQUIPO = 5;
    public static final int ENERGIA_INICIAL = 10;
    public static final int ENERGIA_POR_MISION = 2;

    private final List<Heroe> equipo;
    private final int totalMisiones;
    private int misionActual = 1;
    private int energiaMaxima = ENERGIA_INICIAL;
    private int puntuacion;
    private int enemigosDerrotados;
    private boolean derrotada;
    private Partida partida;

    /**
     * @param equipo        héroes elegidos (copias, no las plantillas del catálogo)
     * @param totalMisiones número de misiones de la campaña
     * @throws DespliegueException si el equipo no tiene entre 3 y 5 héroes distintos
     */
    public Campana(List<Heroe> equipo, int totalMisiones) throws DespliegueException {
        validarEquipo(equipo);
        this.equipo = new ArrayList<>(equipo);
        this.totalMisiones = totalMisiones;
    }

    /** Comprueba el tamaño del equipo y que no haya héroes repetidos. */
    public static void validarEquipo(List<Heroe> equipo) throws DespliegueException {
        if (equipo.size() < MIN_EQUIPO || equipo.size() > MAX_EQUIPO) {
            throw new DespliegueException("El equipo debe tener entre " + MIN_EQUIPO + " y " + MAX_EQUIPO + " héroes");
        }
        for (int i = 0; i < equipo.size(); i++) {
            for (int j = i + 1; j < equipo.size(); j++) {
                if (equipo.get(i).getId().equals(equipo.get(j).getId())) {
                    throw new DespliegueException("Héroe repetido: " + equipo.get(i).getNombre());
                }
            }
        }
    }

    /**
     * Comienza una misión con los héroes seleccionados; el resto del equipo queda en reserva.
     *
     * @throws DespliegueException si la selección supera la energía temporal
     */
    public Partida iniciarMision(Mision mision, List<Heroe> seleccion) throws DespliegueException {
        int coste = costeEnergia(seleccion);
        if (coste > energiaMaxima) {
            throw new DespliegueException("La selección cuesta " + coste + " de energía y solo hay " + energiaMaxima);
        }
        for (Heroe h : seleccion) {
            if (!equipo.contains(h)) {
                throw new DespliegueException(h.getNombre() + " no pertenece al equipo");
            }
        }
        List<Heroe> reserva = new ArrayList<>();
        for (Heroe h : equipo) {
            h.restaurar();
            if (!seleccion.contains(h)) {
                reserva.add(h);
            }
        }
        partida = new Partida(mision, seleccion, reserva, energiaMaxima - coste);
        partida.iniciar();
        return partida;
    }

    /** Suma el resultado de la partida terminada y prepara la siguiente misión. */
    public void registrarResultado() {
        if (partida == null || partida.enCurso()) {
            return;
        }
        puntuacion += partida.getPuntos();
        enemigosDerrotados += partida.getEnemigosDerrotados();
        if (partida.getEstado() == EstadoPartida.VICTORIA) {
            misionActual++;
            energiaMaxima += ENERGIA_POR_MISION;
        } else {
            derrotada = true;
        }
        partida = null;
    }

    public static int costeEnergia(List<Heroe> heroes) {
        int total = 0;
        for (Heroe h : heroes) {
            total += h.getCosteEnergia();
        }
        return total;
    }

    public boolean estaTerminada() {
        return derrotada || misionActual > totalMisiones;
    }

    public boolean esVictoriaFinal() {
        return !derrotada && misionActual > totalMisiones;
    }

    public List<Heroe> getEquipo() {
        return Collections.unmodifiableList(equipo);
    }

    public int getMisionActual() {
        return misionActual;
    }

    public int getTotalMisiones() {
        return totalMisiones;
    }

    public int getMisionesCompletadas() {
        return misionActual - 1;
    }

    public int getEnergiaMaxima() {
        return energiaMaxima;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public int getEnemigosDerrotados() {
        return enemigosDerrotados;
    }

    public Partida getPartida() {
        return partida;
    }
}
