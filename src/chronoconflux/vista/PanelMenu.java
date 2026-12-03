package chronoconflux.vista;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * Menú principal: iniciar partida, continuar, seleccionar equipo, instrucciones,
 * clasificación, sonido y salir. El fondo (cielo estrellado y anillos de reloj) se pinta
 * con Java2D.
 */
public class PanelMenu extends JPanel {
    private static final long serialVersionUID = 1L;

    /** Opciones del menú. */
    public enum Opcion {
        INICIAR("Iniciar partida"),
        CONTINUAR("Continuar partida guardada"),
        SELECCIONAR_EQUIPO("Seleccionar equipo"),
        INSTRUCCIONES("Instrucciones"),
        CLASIFICACION("Tabla de clasificación"),
        SONIDO("Sonido: activado"),
        SALIR("Salir");

        private final String texto;

        Opcion(String texto) {
            this.texto = texto;
        }
    }

    private final Map<Opcion, BotonChrono> botones = new EnumMap<>(Opcion.class);
    private final JLabel equipo = new JLabel(" ", SwingConstants.CENTER);
    private final int[][] estrellas = new int[140][3];

    public PanelMenu() {
        super(new GridBagLayout());
        setBackground(Paleta.FONDO);
        Random r = new Random(7);
        for (int[] e : estrellas) {
            e[0] = r.nextInt(2000);
            e[1] = r.nextInt(1200);
            e[2] = 1 + r.nextInt(3);
        }
        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        columna.add(Box.createVerticalStrut(190));
        for (Opcion o : Opcion.values()) {
            BotonChrono b = new BotonChrono(o.texto, o == Opcion.INICIAR ? Paleta.ORO : Paleta.ACENTO);
            b.setFont(Paleta.ENCABEZADO);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            Dimension d = new Dimension(320, 44);
            b.setPreferredSize(d);
            b.setMaximumSize(d);
            botones.put(o, b);
            columna.add(b);
            columna.add(Box.createVerticalStrut(9));
        }
        equipo.setForeground(Paleta.TEXTO_SUAVE);
        equipo.setFont(Paleta.NORMAL);
        equipo.setAlignmentX(Component.CENTER_ALIGNMENT);
        equipo.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        columna.add(equipo);
        add(columna);
    }

    /** Asocia una acción a una opción del menú. */
    public void alPulsar(Opcion opcion, Runnable accion) {
        botones.get(opcion).addActionListener(e -> accion.run());
    }

    public void setTextoEquipo(String texto) {
        equipo.setText(texto);
    }

    public void setSonidoActivo(boolean activo) {
        botones.get(Opcion.SONIDO).setText("Sonido: " + (activo ? "activado" : "desactivado"));
    }

    public void setContinuarDisponible(boolean disponible) {
        botones.get(Opcion.CONTINUAR).setEnabled(disponible);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, new Color(10, 10, 22), 0, h, new Color(38, 16, 60)));
        g2.fillRect(0, 0, w, h);
        for (int[] e : estrellas) {
            g2.setColor(new Color(255, 255, 255, 60 + e[2] * 50));
            g2.fillOval(e[0] % Math.max(1, w), e[1] % Math.max(1, h), e[2], e[2]);
        }
        // Anillos de reloj
        int cx = w / 2;
        int cy = h / 2 + 40;
        for (int i = 0; i < 4; i++) {
            int r = 230 + i * 70;
            g2.setStroke(new BasicStroke(i == 0 ? 2.5f : 1.2f));
            g2.setColor(new Color(0, 229, 255, 38 - i * 7));
            g2.drawOval(cx - r, cy - r, 2 * r, 2 * r);
            for (int k = 0; k < 12; k++) {
                double a = Math.PI / 6 * k;
                int x1 = (int) (cx + Math.cos(a) * (r - 8));
                int y1 = (int) (cy + Math.sin(a) * (r - 8));
                int x2 = (int) (cx + Math.cos(a) * (r + 8));
                int y2 = (int) (cy + Math.sin(a) * (r + 8));
                g2.drawLine(x1, y1, x2, y2);
            }
        }
        // Agujas y fractura
        g2.setStroke(new BasicStroke(3f));
        g2.setColor(new Color(255, 200, 70, 50));
        g2.drawLine(cx, cy, cx + 170, cy - 120);
        g2.drawLine(cx, cy, cx - 90, cy + 190);
        g2.setColor(new Color(192, 112, 255, 70));
        int[] xs = {cx - 420, cx - 300, cx - 330, cx - 160, cx - 190};
        int[] ys = {cy - 300, cy - 220, cy - 150, cy - 110, cy - 30};
        g2.drawPolyline(xs, ys, xs.length);

        // Título
        String titulo = "CHRONOCONFLUX";
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 64));
        FontMetrics fm = g2.getFontMetrics();
        int tx = cx - fm.stringWidth(titulo) / 2;
        int ty = 120;
        g2.setColor(new Color(0, 229, 255, 60));
        g2.drawString(titulo, tx + 3, ty + 3);
        g2.setPaint(new GradientPaint(tx, ty - 50, Paleta.ACENTO, tx + fm.stringWidth(titulo), ty, Paleta.MAGIA));
        g2.drawString(titulo, tx, ty);
        String sub = "Fractures of Eternity";
        g2.setFont(new Font(Font.SERIF, Font.ITALIC, 26));
        fm = g2.getFontMetrics();
        g2.setColor(Paleta.ORO);
        g2.drawString(sub, cx - fm.stringWidth(sub) / 2, ty + 40);
        g2.setFont(Paleta.PEQUENA);
        g2.setColor(Paleta.TEXTO_SUAVE);
        String pie = "Universidad de Matanzas · Diseño y Programación Orientada a Objetos";
        fm = g2.getFontMetrics();
        g2.drawString(pie, cx - fm.stringWidth(pie) / 2, h - 16);
        g2.dispose();
    }
}
