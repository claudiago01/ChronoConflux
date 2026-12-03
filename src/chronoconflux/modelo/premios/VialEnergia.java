package chronoconflux.modelo.premios;

import chronoconflux.modelo.unidades.Heroe;

/** Vial de Energía Temporal: recupera energía para desplegar refuerzos. */
public class VialEnergia implements Premio {
    private static final long serialVersionUID = 1L;

    public static final int ENERGIA = 4;

    @Override
    public String getNombre() {
        return "Vial de Energía Temporal";
    }

    @Override
    public String getDescripcion() {
        return "+" + ENERGIA + " de energía temporal para desplegar refuerzos";
    }

    @Override
    public String aplicar(Heroe heroe, ContextoPremio contexto) {
        contexto.agregarEnergia(ENERGIA);
        return heroe.getNombreCorto() + " recupera un Vial: " + getDescripcion();
    }
}
