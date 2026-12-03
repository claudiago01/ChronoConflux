package chronoconflux.modelo.habilidades;

import chronoconflux.modelo.unidades.EfectoTemporal;
import chronoconflux.modelo.unidades.TipoEfecto;
import chronoconflux.modelo.unidades.Unidad;

/** Aumenta temporalmente el ataque de los aliados del área. */
public class BuffAtaque extends HabilidadBase {
    private static final long serialVersionUID = 1L;

    public BuffAtaque(String nombre, String descripcion, int potencia, int alcance, int radio,
                      int duracion, int costePA, int enfriamiento) {
        super(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
    }

    @Override
    public TipoHabilidad getTipo() {
        return TipoHabilidad.BUFF_ATAQUE;
    }

    @Override
    public int aplicar(Unidad usuario, Unidad objetivo) {
        int valor = potenciaEfectiva(usuario);
        objetivo.agregarEfecto(new EfectoTemporal(TipoEfecto.BUFF_ATAQUE, valor, Math.max(1, getDuracion()), getNombre()));
        return valor;
    }
}
