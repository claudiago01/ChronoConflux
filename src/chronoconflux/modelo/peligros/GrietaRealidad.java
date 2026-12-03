package chronoconflux.modelo.peligros;

import chronoconflux.modelo.unidades.EfectoTemporal;
import chronoconflux.modelo.unidades.TipoEfecto;
import chronoconflux.modelo.unidades.Unidad;

/**
 * Grieta de realidad: inmoviliza a la unidad que entra en ella. El efecto dura el resto
 * del turno actual y el siguiente turno completo de la unidad (duración 2).
 */
public class GrietaRealidad implements Peligro {
    private static final long serialVersionUID = 1L;

    @Override
    public String getNombre() {
        return "Grieta de realidad";
    }

    @Override
    public String getDescripcion() {
        return "Inmoviliza durante un turno a quien entra en ella (puede seguir atacando).";
    }

    @Override
    public char getSimbolo() {
        return 'G';
    }

    @Override
    public String alEntrar(Unidad unidad) {
        unidad.agregarEfecto(new EfectoTemporal(TipoEfecto.INMOVILIZADO, 0, 2, getNombre()));
        return unidad.getNombre() + " queda atrapado en una grieta de realidad";
    }
}
