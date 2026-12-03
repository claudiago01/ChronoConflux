package chronoconflux.modelo.ia;

import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Heroe;

/**
 * Protege su punto de guardia: ataca a quien esté a su alcance, sale al paso de los héroes
 * que se acercan a la posición, pero nunca se aleja más de {@link #RADIO_GUARDIA} casillas.
 */
public class DefenderPosicion extends ComportamientoBase {
    private static final long serialVersionUID = 1L;

    public static final int RADIO_GUARDIA = 2;
    public static final int RADIO_ALERTA = 4;

    @Override
    public String getNombre() {
        return "Defender posición";
    }

    @Override
    public void actuar(Enemigo e, ContextoIA ctx) {
        if (ctx.getHeroesVivos().isEmpty() || intentarAtacar(e, ctx)) {
            return;
        }
        Coordenada guardia = e.getPuntoGuardia() != null ? e.getPuntoGuardia() : e.getPosicion();
        Heroe intruso = heroeMasCercano(e, ctx);
        if (intruso != null && intruso.getPosicion().distancia(guardia) <= RADIO_ALERTA) {
            Coordenada objetivo = intruso.getPosicion();
            moverSegun(e, ctx, c -> c.distancia(guardia) > RADIO_GUARDIA ? 1000 : c.distancia(objetivo));
        } else {
            moverSegun(e, ctx, c -> c.distancia(guardia));
        }
        intentarAtacar(e, ctx);
    }
}
