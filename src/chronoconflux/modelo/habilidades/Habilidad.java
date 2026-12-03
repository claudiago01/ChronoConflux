package chronoconflux.modelo.habilidades;

import chronoconflux.modelo.unidades.Unidad;

import java.io.Serializable;

/**
 * Habilidad de una unidad. Es una interfaz porque el resto del sistema (Partida, vista,
 * controlador) solo necesita el contrato; la implementación común se ofrece en
 * {@link HabilidadBase}. El comportamiento se define por el {@link TipoHabilidad} y por los
 * valores leídos del catálogo, nunca por una clase por personaje.
 */
public interface Habilidad extends Serializable {

    String getNombre();

    String getDescripcion();

    TipoHabilidad getTipo();

    /** Magnitud del efecto (daño, curación, bonificación...). */
    int getPotencia();

    /** Distancia máxima, en casillas, al centro del efecto (0 = sobre uno mismo). */
    int getAlcance();

    /** Radio del área alrededor del centro (0 = un único objetivo). */
    int getRadio();

    /** Duración en turnos para bonificaciones y control. */
    int getDuracion();

    int getCostePA();

    int getEnfriamiento();

    int getEnfriamientoRestante();

    /** @return {@code false} para habilidades pasivas. */
    boolean esActivable();

    /** @return {@code true} si se puede usar ahora (activable y sin enfriamiento). */
    boolean estaDisponible();

    /** @return {@code true} si afecta a aliados; {@code false} si afecta a enemigos. */
    boolean afectaAliados();

    /**
     * Aplica el efecto sobre un objetivo concreto.
     *
     * @return magnitud aplicada (daño causado, vida curada, bonificación o turnos de control)
     */
    int aplicar(Unidad usuario, Unidad objetivo);

    /** Efecto automático al comenzar el turno del propietario (solo pasivas). */
    default int efectoPasivo(Unidad propietario) {
        return 0;
    }

    void iniciarEnfriamiento();

    void reducirEnfriamiento();

    void reiniciarEnfriamiento();

    /** @return copia independiente (cada unidad tiene su propio enfriamiento). */
    Habilidad copiar();
}
