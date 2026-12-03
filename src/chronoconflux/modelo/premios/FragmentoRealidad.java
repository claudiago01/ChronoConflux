package chronoconflux.modelo.premios;

import chronoconflux.modelo.unidades.Estadistica;
import chronoconflux.modelo.unidades.Heroe;

/** Fragmento de Realidad: mejora permanente de una estadística del héroe. */
public class FragmentoRealidad implements Premio {
    private static final long serialVersionUID = 1L;

    private final Estadistica estadistica;

    public FragmentoRealidad(Estadistica estadistica) {
        this.estadistica = estadistica;
    }

    public Estadistica getEstadistica() {
        return estadistica;
    }

    @Override
    public String getNombre() {
        return "Fragmento de Realidad";
    }

    @Override
    public String getDescripcion() {
        return "+" + estadistica.getIncremento() + " " + estadistica.getNombre() + " permanente";
    }

    @Override
    public String aplicar(Heroe heroe, ContextoPremio contexto) {
        heroe.aplicarFragmento(estadistica);
        return heroe.getNombreCorto() + " absorbe un Fragmento de Realidad: " + getDescripcion();
    }
}
