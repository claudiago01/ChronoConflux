package chronoconflux.modelo.ia;

import chronoconflux.modelo.unidades.Enemigo;

/** Se acerca todo lo posible al héroe más cercano y ataca. */
public class Perseguir extends ComportamientoBase {
    private static final long serialVersionUID = 1L;

    @Override
    public String getNombre() {
        return "Perseguir";
    }

    @Override
    public void actuar(Enemigo e, ContextoIA ctx) {
        if (ctx.getHeroesVivos().isEmpty() || intentarAtacar(e, ctx)) {
            return;
        }
        moverSegun(e, ctx, c -> distanciaAlHeroeMasCercano(c, ctx));
        intentarAtacar(e, ctx);
    }
}
