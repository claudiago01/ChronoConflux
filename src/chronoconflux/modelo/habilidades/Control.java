package chronoconflux.modelo.habilidades;

import chronoconflux.modelo.unidades.EfectoTemporal;
import chronoconflux.modelo.unidades.TipoEfecto;
import chronoconflux.modelo.unidades.Unidad;

/** Aturde a los enemigos del área: pierden sus puntos de acción durante {@code duracion} turnos. */
public class Control extends HabilidadBase {
    private static final long serialVersionUID = 1L;

    public Control(String nombre, String descripcion, int potencia, int alcance, int radio,
                   int duracion, int costePA, int enfriamiento) {
        super(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
    }

    @Override
    public TipoHabilidad getTipo() {
        return TipoHabilidad.CONTROL;
    }

    @Override
    public int aplicar(Unidad usuario, Unidad objetivo) {
        int turnos = Math.max(1, getDuracion());
        objetivo.agregarEfecto(new EfectoTemporal(TipoEfecto.ATURDIDO, 0, turnos, getNombre()));
        if (getPotencia() > 0) {
            objetivo.recibirDano(getPotencia());
        }
        return turnos;
    }
}
