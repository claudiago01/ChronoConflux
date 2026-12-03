package chronoconflux.modelo.premios;

import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.unidades.Estadistica;
import chronoconflux.modelo.unidades.Faccion;
import chronoconflux.modelo.unidades.Heroe;

import java.util.EnumMap;
import java.util.Map;

/**
 * Reliquia de Facción: enseña al héroe la habilidad propia de su facción. Si el héroe
 * ya tenía una reliquia, se convierte en un fragmento de ataque para no perderse.
 */
public class ReliquiaFaccion implements Premio {
    private static final long serialVersionUID = 1L;

    private final Map<Faccion, Habilidad> habilidadesPorFaccion;

    public ReliquiaFaccion(Map<Faccion, Habilidad> habilidadesPorFaccion) {
        this.habilidadesPorFaccion = new EnumMap<>(Faccion.class);
        this.habilidadesPorFaccion.putAll(habilidadesPorFaccion);
    }

    @Override
    public String getNombre() {
        return "Reliquia de Facción";
    }

    @Override
    public String getDescripcion() {
        return "Desbloquea la habilidad secreta de la facción del héroe";
    }

    @Override
    public String aplicar(Heroe heroe, ContextoPremio contexto) {
        Habilidad h = habilidadesPorFaccion.get(heroe.getFaccion());
        if (h != null && heroe.aprenderReliquia(h.copiar())) {
            return heroe.getNombreCorto() + " desbloquea «" + h.getNombre() + "» (" + h.getTipo().getNombre() + ")";
        }
        heroe.aplicarFragmento(Estadistica.ATAQUE);
        return heroe.getNombreCorto() + " ya domina una reliquia: la energía se convierte en +"
                + Estadistica.ATAQUE.getIncremento() + " de ataque";
    }
}
