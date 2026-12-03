package chronoconflux.modelo.habilidades;

import chronoconflux.modelo.unidades.EfectoTemporal;
import chronoconflux.modelo.unidades.TipoEfecto;
import chronoconflux.modelo.unidades.Unidad;

/** Aumenta temporalmente la defensa de los aliados del área. */
public class BuffDefensa extends HabilidadBase {
    private static final long serialVersionUID = 1L;

    public BuffDefensa(String nombre, String descripcion, int potencia, int alcance, int radio,
                       int duracion, int costePA, int enfriamiento) {
        super(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
    }

    @Override
    public TipoHabilidad getTipo() {
        return TipoHabilidad.BUFF_DEFENSA;
    }

    @Override
    public int aplicar(Unidad usuario, Unidad objetivo) {
        int valor = potenciaEfectiva(usuario);
        objetivo.agregarEfecto(new EfectoTemporal(TipoEfecto.BUFF_DEFENSA, valor, Math.max(1, getDuracion()), getNombre()));
        return valor;
    }
}
