package chronoconflux.vista;

import chronoconflux.modelo.tablero.Terreno;
import chronoconflux.modelo.unidades.Faccion;

import java.awt.Color;
import java.awt.Font;

/**
 * Colores y fuentes del juego. Paletas contrastantes por facción, como pide el documento:
 * neón para los futuristas y tonos terrosos para los antiguos.
 */
public final class Paleta {

    public static final Color FONDO = new Color(13, 14, 24);
    public static final Color PANEL = new Color(22, 24, 40);
    public static final Color PANEL_CLARO = new Color(34, 37, 60);
    public static final Color BORDE = new Color(68, 74, 118);
    public static final Color TEXTO = new Color(226, 229, 242);
    public static final Color TEXTO_SUAVE = new Color(148, 154, 186);
    public static final Color ACENTO = new Color(0, 229, 255);
    public static final Color ORO = new Color(255, 200, 70);
    public static final Color PELIGRO = new Color(255, 72, 96);
    public static final Color EXITO = new Color(84, 232, 142);
    public static final Color MAGIA = new Color(192, 112, 255);

    public static final Color RESALTE_MOVER = new Color(0, 170, 255, 80);
    public static final Color RESALTE_ATAQUE = new Color(255, 60, 80, 110);
    public static final Color RESALTE_HABILIDAD = new Color(190, 100, 255, 95);
    public static final Color RESALTE_AREA = new Color(255, 255, 255, 70);

    private static final String FAMILIA = Font.SANS_SERIF;
    public static final Font TITULO = new Font(FAMILIA, Font.BOLD, 46);
    public static final Font SUBTITULO = new Font(FAMILIA, Font.BOLD, 20);
    public static final Font ENCABEZADO = new Font(FAMILIA, Font.BOLD, 15);
    public static final Font NORMAL = new Font(FAMILIA, Font.PLAIN, 13);
    public static final Font NEGRITA = new Font(FAMILIA, Font.BOLD, 13);
    public static final Font PEQUENA = new Font(FAMILIA, Font.PLAIN, 11);
    public static final Font PEQUENA_NEGRITA = new Font(FAMILIA, Font.BOLD, 11);
    public static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private Paleta() {
    }

    public static Color colorFaccion(Faccion f) {
        switch (f) {
            case ANTIGUO:
                return new Color(222, 146, 64);
            case MEDIEVAL:
                return new Color(96, 146, 236);
            case FUTURISTA:
                return new Color(0, 238, 255);
            case MISTICO:
                return new Color(196, 108, 255);
            case ANTIGUO_CORROMPIDO:
                return new Color(170, 84, 38);
            case FUTURISTA_HOSTIL:
                return new Color(255, 44, 116);
            case MISTICO_OSCURO:
                return new Color(126, 52, 170);
            default:
                return Color.GRAY;
        }
    }

    public static Color colorTerreno(Terreno t) {
        switch (t) {
            case BOSQUE:
                return new Color(30, 70, 54);
            case RUINAS:
                return new Color(88, 78, 66);
            case MURO:
                return new Color(26, 26, 38);
            case AGUA:
                return new Color(22, 54, 108);
            case LLANURA:
            default:
                return new Color(48, 54, 76);
        }
    }

    /** Mezcla lineal de dos colores (t en [0,1]). */
    public static Color mezclar(Color a, Color b, double t) {
        double u = Math.max(0, Math.min(1, t));
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * u),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * u),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * u));
    }

    public static Color conAlfa(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alfa)));
    }
}
