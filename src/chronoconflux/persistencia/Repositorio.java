package chronoconflux.persistencia;

import chronoconflux.modelo.Identificable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Colección genérica de elementos identificables, indexados por su id y en orden de
 * inserción. Se reutiliza para el catálogo de héroes y el de enemigos sin duplicar código.
 *
 * @param <T> tipo de elemento almacenado
 */
public class Repositorio<T extends Identificable> implements Iterable<T> {

    private final Map<String, T> elementos = new LinkedHashMap<>();

    /**
     * Añade un elemento.
     *
     * @throws IllegalArgumentException si ya existe un elemento con el mismo id
     */
    public void agregar(T elemento) {
        if (elementos.containsKey(elemento.getId())) {
            throw new IllegalArgumentException("Id duplicado: " + elemento.getId());
        }
        elementos.put(elemento.getId(), elemento);
    }

    public Optional<T> buscar(String id) {
        return Optional.ofNullable(elementos.get(id));
    }

    public boolean contiene(String id) {
        return elementos.containsKey(id);
    }

    public int tamano() {
        return elementos.size();
    }

    /** @return copia inmutable de todos los elementos en orden de inserción. */
    public List<T> todos() {
        return Collections.unmodifiableList(new ArrayList<>(elementos.values()));
    }

    /** Elementos que cumplen el predicado. */
    public List<T> filtrar(Predicate<? super T> criterio) {
        List<T> resultado = new ArrayList<>();
        for (T e : elementos.values()) {
            if (criterio.test(e)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    /** Copia ordenada según el comparador dado (el repositorio no se modifica). */
    public List<T> ordenados(Comparator<? super T> comparador) {
        List<T> lista = new ArrayList<>(elementos.values());
        lista.sort(comparador);
        return lista;
    }

    @Override
    public Iterator<T> iterator() {
        return todos().iterator();
    }
}
