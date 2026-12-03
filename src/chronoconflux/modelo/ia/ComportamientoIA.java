package chronoconflux.modelo.ia;

import chronoconflux.modelo.unidades.Enemigo;

import java.io.Serializable;

/** Estrategia de decisión de un enemigo durante su turno. */
public interface ComportamientoIA extends Serializable {

    /** Nombre legible del comportamiento. */
    String getNombre();

    /** Ejecuta el turno completo del enemigo usando las acciones del contexto. */
    void actuar(Enemigo enemigo, ContextoIA contexto);
}
