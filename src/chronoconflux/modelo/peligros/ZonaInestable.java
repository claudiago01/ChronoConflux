package chronoconflux.modelo.peligros;

/** Zona de energía inestable: reduce un 30 % el ataque de quien la ocupa. */
public class ZonaInestable implements Peligro {
    private static final long serialVersionUID = 1L;

    public static final double FACTOR = 0.7;

    @Override
    public String getNombre() {
        return "Zona de energía inestable";
    }

    @Override
    public String getDescripcion() {
        return "Reduce un 30 % el ataque de la unidad que la ocupa.";
    }

    @Override
    public char getSimbolo() {
        return 'Z';
    }

    @Override
    public double modificadorAtaque() {
        return FACTOR;
    }
}
