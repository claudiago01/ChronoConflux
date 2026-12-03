package chronoconflux.vista;

import chronoconflux.modelo.tablero.Coordenada;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Animaciones del tablero gestionadas con un {@link javax.swing.Timer} (sin hilos manuales):
 * desplazamiento suave de unidades, textos flotantes de daño/curación, destellos al recibir
 * daño y ondas al usar habilidades. El temporizador solo corre mientras hay animaciones
 * activas, para no repintar innecesariamente.
 */
public class Animador {

    private static final int INTERVALO_MS = 30;
    private static final int TICKS_DESLIZAR = 7;
    private static final int TICKS_TEXTO = 38;
    private static final int TICKS_DESTELLO = 8;
    private static final int TICKS_ONDA = 16;

    /** Texto que asciende y se desvanece sobre una casilla. */
    private static final class TextoFlotante {
        private final Coordenada casilla;
        private final String texto;
        private final Color color;
        private final int desfase;
        private int tick;

        TextoFlotante(Coordenada casilla, String texto, Color color, int desfase) {
            this.casilla = casilla;
            this.texto = texto;
            this.color = color;
            this.desfase = desfase;
        }
    }

    private static final class Deslizamiento {
        private final Coordenada desde;
        private final Coordenada hasta;
        private int tick;

        Deslizamiento(Coordenada desde, Coordenada hasta) {
            this.desde = desde;
            this.hasta = hasta;
        }
    }

    private static final class Onda {
        private final Coordenada centro;
        private final int radio;
        private final Color color;
        private int tick;

        Onda(Coordenada centro, int radio, Color color) {
            this.centro = centro;
            this.radio = radio;
            this.color = color;
        }
    }

    private final JComponent lienzo;
    private final Timer temporizador;
    private final List<TextoFlotante> textos = new ArrayList<>();
    private final Map<String, Deslizamiento> deslizamientos = new HashMap<>();
    private final Map<String, Integer> destellos = new HashMap<>();
    private final List<Onda> ondas = new ArrayList<>();

    public Animador(JComponent lienzo) {
        this.lienzo = lienzo;
        this.temporizador = new Timer(INTERVALO_MS, e -> avanzar());
    }

    public void deslizar(String idUnidad, Coordenada desde, Coordenada hasta) {
        if (idUnidad != null && desde != null && hasta != null) {
            deslizamientos.put(idUnidad, new Deslizamiento(desde, hasta));
            activar();
        }
    }

    public void textoFlotante(Coordenada casilla, String texto, Color color) {
        if (casilla == null) {
            return;
        }
        int apilados = 0;
        for (TextoFlotante t : textos) {
            if (t.casilla.equals(casilla) && t.tick < TICKS_TEXTO / 2) {
                apilados++;
            }
        }
        textos.add(new TextoFlotante(casilla, texto, color, apilados * 19));
        activar();
    }

    public void destello(String idUnidad) {
        if (idUnidad != null) {
            destellos.put(idUnidad, TICKS_DESTELLO);
            activar();
        }
    }

    public void onda(Coordenada centro, int radio, Color color) {
        if (centro != null) {
            ondas.add(new Onda(centro, radio, color));
            activar();
        }
    }

    /** Cancela todas las animaciones (al cambiar de partida). */
    public void limpiar() {
        textos.clear();
        deslizamientos.clear();
        destellos.clear();
        ondas.clear();
        temporizador.stop();
    }

    public boolean estaAnimando() {
        return temporizador.isRunning();
    }

    /**
     * Posición visual (fila, columna en coma flotante) de una unidad, teniendo en cuenta
     * el desplazamiento en curso.
     */
    public double[] posicionVisual(String idUnidad, Coordenada real) {
        Deslizamiento d = deslizamientos.get(idUnidad);
        if (d == null || !d.hasta.equals(real)) {
            return new double[]{real.getFila(), real.getColumna()};
        }
        double t = (double) d.tick / TICKS_DESLIZAR;
        double suave = t * t * (3 - 2 * t);
        double salto = Math.sin(Math.PI * t) * 0.18;
        return new double[]{
                d.desde.getFila() + (d.hasta.getFila() - d.desde.getFila()) * suave - salto,
                d.desde.getColumna() + (d.hasta.getColumna() - d.desde.getColumna()) * suave};
    }

    /** Intensidad del destello blanco (0..1) de una unidad. */
    public float destelloDe(String idUnidad) {
        Integer t = destellos.get(idUnidad);
        return t == null ? 0f : (float) t / TICKS_DESTELLO;
    }

    /** Dibuja ondas y textos flotantes por encima de las unidades. */
    public void dibujar(Graphics2D g, int tam, int ox, int oy) {
        for (Onda o : ondas) {
            double t = (double) o.tick / TICKS_ONDA;
            int alfa = (int) (200 * (1 - t));
            double r = (o.radio + 0.5) * tam * (0.3 + 0.7 * t);
            int cx = ox + o.centro.getColumna() * tam + tam / 2;
            int cy = oy + o.centro.getFila() * tam + tam / 2;
            g.setStroke(new BasicStroke(3f));
            g.setColor(Paleta.conAlfa(o.color, alfa));
            g.drawOval((int) (cx - r), (int) (cy - r), (int) (2 * r), (int) (2 * r));
        }
        Font f = new Font(Font.SANS_SERIF, Font.BOLD, 17);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        for (TextoFlotante t : textos) {
            double p = (double) t.tick / TICKS_TEXTO;
            int alfa = p < 0.6 ? 255 : (int) (255 * (1 - (p - 0.6) / 0.4));
            int x = ox + t.casilla.getColumna() * tam + tam / 2 - fm.stringWidth(t.texto) / 2;
            int y = oy + t.casilla.getFila() * tam + tam / 3 - (int) (p * 26) - t.desfase;
            g.setColor(new Color(0, 0, 0, Math.max(0, alfa - 60)));
            g.drawString(t.texto, x + 1, y + 1);
            g.setColor(Paleta.conAlfa(t.color, alfa));
            g.drawString(t.texto, x, y);
        }
    }

    private void activar() {
        if (!temporizador.isRunning()) {
            temporizador.start();
        }
        lienzo.repaint();
    }

    private void avanzar() {
        for (Iterator<TextoFlotante> it = textos.iterator(); it.hasNext(); ) {
            TextoFlotante t = it.next();
            if (++t.tick >= TICKS_TEXTO) {
                it.remove();
            }
        }
        for (Iterator<Deslizamiento> it = deslizamientos.values().iterator(); it.hasNext(); ) {
            Deslizamiento d = it.next();
            if (++d.tick >= TICKS_DESLIZAR) {
                it.remove();
            }
        }
        for (Iterator<Map.Entry<String, Integer>> it = destellos.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getValue() <= 1) {
                it.remove();
            } else {
                e.setValue(e.getValue() - 1);
            }
        }
        for (Iterator<Onda> it = ondas.iterator(); it.hasNext(); ) {
            Onda o = it.next();
            if (++o.tick >= TICKS_ONDA) {
                it.remove();
            }
        }
        if (textos.isEmpty() && deslizamientos.isEmpty() && destellos.isEmpty() && ondas.isEmpty()) {
            temporizador.stop();
        }
        lienzo.repaint();
    }
}
