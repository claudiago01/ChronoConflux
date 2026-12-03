package chronoconflux.modelo.ia;

import chronoconflux.modelo.excepciones.AccionInvalidaException;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.tablero.Tablero;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Unidad;

import java.util.List;

/**
 * Lo que un comportamiento de IA necesita saber y hacer. La Partida lo implementa;
 * así el paquete de IA no depende de la clase Partida (inversión de dependencias).
 */
public interface ContextoIA {

    Tablero getTablero();

    List<Heroe> getHeroesVivos();

    void moverUnidad(Unidad unidad, Coordenada destino) throws AccionInvalidaException;

    void atacar(Unidad atacante, Unidad objetivo) throws AccionInvalidaException;
}
