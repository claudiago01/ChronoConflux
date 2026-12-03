package chronoconflux.modelo.peligros;

/** Tormenta temporal: daña a quien permanezca en su zona al finalizar cada ronda. */
public class TormentaTemporal implements Peligro {
    private static final long serialVersionUID = 1L;

    /** Daño fijo por ronda. */
    public static final int DANO = 6;

    @Override
    public String getNombre() {
        return "Tormenta temporal";
    }

    @Override
    public String getDescripcion() {
        return "Inflige " + DANO + " de daño al final de cada ronda a quien esté en ella.";
    }

    @Override
    public char getSimbolo() {
        return 'T';
    }

    @Override
    public int danoFinRonda() {
        return DANO;
    }
}
