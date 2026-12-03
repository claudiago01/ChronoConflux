package chronoconflux.modelo.habilidades;

import chronoconflux.modelo.unidades.Unidad;

/** Restaura vida a los aliados del área. */
public class Curacion extends HabilidadBase {
    private static final long serialVersionUID = 1L;

    public Curacion(String nombre, String descripcion, int potencia, int alcance, int radio,
                    int duracion, int costePA, int enfriamiento) {
        super(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
    }

    @Override
    public TipoHabilidad getTipo() {
        return TipoHabilidad.CURACION;
    }

    @Override
    public int aplicar(Unidad usuario, Unidad objetivo) {
        return objetivo.curar(potenciaEfectiva(usuario));
    }
}
