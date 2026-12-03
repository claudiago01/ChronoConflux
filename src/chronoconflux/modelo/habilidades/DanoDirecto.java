package chronoconflux.modelo.habilidades;

import chronoconflux.modelo.unidades.Unidad;

/** Inflige daño a los enemigos del área. La defensa del objetivo amortigua la mitad. */
public class DanoDirecto extends HabilidadBase {
    private static final long serialVersionUID = 1L;

    public DanoDirecto(String nombre, String descripcion, int potencia, int alcance, int radio,
                       int duracion, int costePA, int enfriamiento) {
        super(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento);
    }

    @Override
    public TipoHabilidad getTipo() {
        return TipoHabilidad.DANO_DIRECTO;
    }

    @Override
    public int aplicar(Unidad usuario, Unidad objetivo) {
        double bruto = potenciaEfectiva(usuario) * usuario.getMultiplicadorDano();
        int dano = Math.max(1, (int) Math.round(bruto) - objetivo.getDefensa() / 2);
        return objetivo.recibirDano(dano);
    }
}
