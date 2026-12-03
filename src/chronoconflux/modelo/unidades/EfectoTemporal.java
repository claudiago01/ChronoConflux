package chronoconflux.modelo.unidades;

import java.io.Serializable;

/**
 * Efecto con duración limitada aplicado a una unidad. La duración se cuenta en turnos
 * propios de la unidad: se descuenta al finalizar cada turno de su bando.
 */
public class EfectoTemporal implements Serializable {
    private static final long serialVersionUID = 1L;

    private final TipoEfecto tipo;
    private final int valor;
    private final String origen;
    private int turnosRestantes;

    public EfectoTemporal(TipoEfecto tipo, int valor, int turnos, String origen) {
        if (turnos <= 0) {
            throw new IllegalArgumentException("La duración debe ser positiva");
        }
        this.tipo = tipo;
        this.valor = valor;
        this.turnosRestantes = turnos;
        this.origen = origen;
    }

    public TipoEfecto getTipo() {
        return tipo;
    }

    public int getValor() {
        return valor;
    }

    public String getOrigen() {
        return origen;
    }

    public int getTurnosRestantes() {
        return turnosRestantes;
    }

    /** Resta un turno de duración. */
    void reducir() {
        turnosRestantes--;
    }

    public boolean haExpirado() {
        return turnosRestantes <= 0;
    }

    @Override
    public String toString() {
        String v = (tipo == TipoEfecto.BUFF_ATAQUE || tipo == TipoEfecto.BUFF_DEFENSA) ? String.valueOf(valor) : "";
        return tipo.getEtiqueta() + v + " (" + turnosRestantes + "t)";
    }
}
