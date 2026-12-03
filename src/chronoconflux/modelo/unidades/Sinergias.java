package chronoconflux.modelo.unidades;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Reglas de sinergia de facción. Agrupar 2 héroes de la misma facción activa el nivel 1;
 * agrupar 3 activa el nivel 2. Clase de utilidad sin estado.
 */
public final class Sinergias {

    private Sinergias() {
    }

    /** Cuenta cuántos héroes vivos hay de cada facción. */
    public static Map<Faccion, Integer> contar(List<Heroe> heroes) {
        Map<Faccion, Integer> cuenta = new EnumMap<>(Faccion.class);
        for (Heroe h : heroes) {
            if (h.estaViva()) {
                cuenta.merge(h.getFaccion(), 1, Integer::sum);
            }
        }
        return cuenta;
    }

    /** Convierte un número de héroes en nivel de sinergia (0, 1 o 2). */
    public static int nivel(int cantidad) {
        if (cantidad >= 3) {
            return 2;
        }
        return cantidad == 2 ? 1 : 0;
    }

    /** Asigna a cada héroe el nivel de sinergia de su facción dentro del grupo. */
    public static void aplicar(List<Heroe> heroes) {
        Map<Faccion, Integer> cuenta = contar(heroes);
        for (Heroe h : heroes) {
            h.setNivelSinergia(nivel(cuenta.getOrDefault(h.getFaccion(), 0)));
        }
    }

    public static String nombre(Faccion f) {
        switch (f) {
            case ANTIGUO:
                return "Vigor Ancestral";
            case MEDIEVAL:
                return "Juramento de Caballería";
            case FUTURISTA:
                return "Red Tecnológica";
            case MISTICO:
                return "Resonancia Arcana";
            default:
                return "Sin sinergia";
        }
    }

    /** Descripción del efecto de un nivel de sinergia. */
    public static String efecto(Faccion f, int nivel) {
        if (nivel <= 0) {
            return "sin efecto";
        }
        switch (f) {
            case ANTIGUO:
                return "regenera " + regeneracion(f, nivel) + " de vida por turno";
            case MEDIEVAL:
                return "+" + bonusDefensa(f, nivel) + " defensa";
            case FUTURISTA:
                return "+" + Math.round((multiplicadorDano(f, nivel) - 1) * 100) + " % daño tecnológico";
            case MISTICO:
                return "+" + Math.round((multiplicadorPotencia(f, nivel) - 1) * 100) + " % potencia de habilidades";
            default:
                return "sin efecto";
        }
    }

    /** Lista legible de las sinergias activas de un grupo de héroes. */
    public static List<String> describirActivas(List<Heroe> heroes) {
        List<String> lineas = new ArrayList<>();
        for (Map.Entry<Faccion, Integer> e : contar(heroes).entrySet()) {
            int n = nivel(e.getValue());
            if (n > 0) {
                lineas.add(nombre(e.getKey()) + " (" + e.getValue() + " " + e.getKey().getNombre() + "): "
                        + efecto(e.getKey(), n));
            }
        }
        return lineas;
    }

    public static int regeneracion(Faccion f, int nivel) {
        return f == Faccion.ANTIGUO ? nivel * 2 : 0;
    }

    public static int bonusDefensa(Faccion f, int nivel) {
        return f == Faccion.MEDIEVAL ? nivel : 0;
    }

    public static double multiplicadorDano(Faccion f, int nivel) {
        if (f != Faccion.FUTURISTA || nivel <= 0) {
            return 1.0;
        }
        return nivel == 2 ? 1.15 : 1.08;
    }

    public static double multiplicadorPotencia(Faccion f, int nivel) {
        if (f != Faccion.MISTICO || nivel <= 0) {
            return 1.0;
        }
        return nivel == 2 ? 1.30 : 1.15;
    }
}
