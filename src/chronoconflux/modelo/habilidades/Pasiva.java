package chronoconflux.modelo.habilidades;

import chronoconflux.modelo.unidades.Unidad;

/**
 * Habilidad pasiva: no se activa; al comenzar cada turno del propietario le hace
 * recuperar tanta vida como su potencia.
 */
public class Pasiva extends HabilidadBase {
    private static final long serialVersionUID = 1L;

    public Pasiva(String nombre, String descripcion, int potencia, int alcance, int radio,
                  int duracion, int costePA, int enfriamiento) {
        super(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
    }

    @Override
    public TipoHabilidad getTipo() {
        return TipoHabilidad.PASIVA;
    }

    @Override
    public boolean esActivable() {
        return false;
    }

    @Override
    public int aplicar(Unidad usuario, Unidad objetivo) {
        return 0;
    }

    @Override
    public int efectoPasivo(Unidad propietario) {
        return potenciaEfectiva(propietario);
    }
}
