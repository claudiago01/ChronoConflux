package chronoconflux.modelo.objetivos;

/** Objetivo clásico: derrotar a todas las fuerzas de Oblivion Core. */
public class EliminarEnemigos implements ObjetivoMision {
    private static final long serialVersionUID = 1L;

    @Override
    public String getDescripcion() {
        return "Elimina a todos los enemigos";
    }

    @Override
    public String getProgreso(ContextoObjetivo ctx) {
        return "Enemigos restantes: " + ctx.contarEnemigosVivos();
    }

    @Override
    public boolean cumplido(ContextoObjetivo ctx) {
        return ctx.contarEnemigosVivos() == 0;
    }
}
