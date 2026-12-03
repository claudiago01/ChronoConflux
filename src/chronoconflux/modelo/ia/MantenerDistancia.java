package chronoconflux.modelo.ia;

import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Heroe;

/**
 * Busca quedarse exactamente a su alcance de ataque del héroe más cercano: si está
 * demasiado cerca retrocede antes de atacar; si puede atacar desde lejos, ataca y se
 * recoloca.
 */
public class MantenerDistancia extends ComportamientoBase {
    private static final long serialVersionUID = 1L;

    @Override
    public String getNombre() {
        return "Mantener distancia";
    }

    @Override
    public void actuar(Enemigo e, ContextoIA ctx) {
        Heroe cercano = heroeMasCercano(e, ctx);
        if (cercano == null) {
            return;
        }
        Evaluador distanciaIdeal = c -> {
            int d = distanciaAlHeroeMasCercano(c, ctx);
            // Penaliza más estar demasiado cerca que demasiado lejos.
            return d < e.getAlcance() ? (e.getAlcance() - d) * 3 : d - e.getAlcance();
        };
        boolean demasiadoCerca = cercano.getPosicion().distancia(e.getPosicion()) <= 1 && e.getAlcance() > 1;
        if (!demasiadoCerca && intentarAtacar(e, ctx)) {
            moverSegun(e, ctx, distanciaIdeal);
            return;
        }
        moverSegun(e, ctx, distanciaIdeal);
        intentarAtacar(e, ctx);
    }
}
