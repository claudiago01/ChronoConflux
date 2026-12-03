package chronoconflux.modelo.objetivos;

/** Resistir un número de rondas con al menos un héroe en pie. */
public class SobrevivirRondas implements ObjetivoMision {
    private static final long serialVersionUID = 1L;

    private final int rondas;

    public SobrevivirRondas(int rondas) {
        if (rondas <= 0) {
            throw new IllegalArgumentException("El número de rondas debe ser positivo");
        }
        this.rondas = rondas;
    }

    public int getRondas() {
        return rondas;
    }

    @Override
    public String getDescripcion() {
        return "Sobrevive " + rondas + " rondas (o elimina a todos los enemigos)";
    }

    @Override
    public String getProgreso(ContextoObjetivo ctx) {
        return "Rondas resistidas: " + Math.min(ctx.getRondasCompletadas(), rondas) + "/" + rondas;
    }

    @Override
    public boolean cumplido(ContextoObjetivo ctx) {
        return ctx.getRondasCompletadas() >= rondas;
    }
}
