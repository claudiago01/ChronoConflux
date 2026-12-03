package chronoconflux.modelo;

/**
 * Contrato para cualquier elemento del dominio que posee un identificador único.
 * Permite almacenar héroes, enemigos y otros elementos en un {@code Repositorio<T>} genérico.
 */
public interface Identificable {

    /** @return identificador único e inmutable del elemento. */
    String getId();
}
