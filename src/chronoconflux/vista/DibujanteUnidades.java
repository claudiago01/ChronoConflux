package chronoconflux.vista;

import chronoconflux.modelo.unidades.Rol;
import chronoconflux.modelo.unidades.TipoEfecto;
import chronoconflux.modelo.unidades.Unidad;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Dibuja las unidades como figuras geométricas de color (según el documento de proyecto):
 * la figura indica el rol, el color la facción. Los enemigos llevan un contorno rojo con
 * púas. Encima, la barra de vida; debajo, el nombre.
 */
public final class DibujanteUnidades {

    private DibujanteUnidades() {
    }

    /** Figura según el rol: tanque = cuadrado, daño = círculo, soporte = rombo, control = hexágono. */
    public static Shape forma(Rol rol, double x, double y, double w, double h) {
        switch (rol) {
            case TANQUE:
                return new RoundRectangle2D.Double(x, y, w, h, w * 0.3, h * 0.3);
            case SOPORTE: {
                Path2D p = new Path2D.Double();
                p.moveTo(x + w / 2, y);
                p.lineTo(x + w, y + h / 2);
                p.lineTo(x + w / 2, y + h);
                p.lineTo(x, y + h / 2);
                p.closePath();
                return p;
            }
            case CONTROL: {
                Path2D p = new Path2D.Double();
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI / 3 * i + Math.PI / 6;
                    double px = x + w / 2 + Math.cos(a) * w / 2;
                    double py = y + h / 2 + Math.sin(a) * h / 2;
                    if (i == 0) {
                        p.moveTo(px, py);
                    } else {
                        p.lineTo(px, py);
                    }
                }
                p.closePath();
                return p;
            }
            case DANO:
            default:
                return new Ellipse2D.Double(x, y, w, h);
        }
    }

    /**
     * Dibuja una unidad completa en la casilla cuya esquina superior izquierda es (x, y).
     *
     * @param seleccionada resalta la unidad activa
     * @param destello     0..1, intensidad del destello de daño
     * @param agotada      dibuja la unidad atenuada (sin PA en el turno del jugador)
     */
    public static void dibujar(Graphics2D g, Unidad u, double x, double y, int tam,
                               boolean seleccionada, float destello, boolean agotada) {
        Composite original = g.getComposite();
        if (agotada) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        }
        double margen = tam * 0.2;
        double fx = x + margen;
        double fy = y + margen + 2;
        double fw = tam - 2 * margen;
        double fh = tam - 2 * margen - 6;
        Color base = Paleta.colorFaccion(u.getFaccion());

        if (seleccionada) {
            g.setColor(Paleta.conAlfa(Paleta.ACENTO, 90));
            g.fillOval((int) (x + 4), (int) (y + 6), tam - 8, tam - 10);
        }
        // Sombra
        g.setColor(new Color(0, 0, 0, 90));
        g.fillOval((int) (fx + 3), (int) (fy + fh - 4), (int) fw - 6, 8);

        Shape figura = forma(u.getRol(), fx, fy, fw, fh);
        if (!u.esHeroe()) {
            dibujarPuas(g, fx, fy, fw, fh);
        }
        g.setPaint(new GradientPaint((float) fx, (float) fy, base.brighter(),
                (float) fx, (float) (fy + fh), u.esHeroe() ? base.darker() : base.darker().darker()));
        g.fill(figura);
        g.setStroke(new BasicStroke(u.esHeroe() ? 2f : 2.6f));
        g.setColor(u.esHeroe() ? new Color(255, 255, 255, 200) : Paleta.PELIGRO);
        g.draw(figura);
        if (destello > 0) {
            g.setColor(new Color(255, 255, 255, (int) (220 * destello)));
            g.fill(figura);
        }

        // Inicial en el centro
        g.setFont(Paleta.SUBTITULO);
        FontMetrics fm = g.getFontMetrics();
        String inicial = u.getNombre().substring(0, 1).toUpperCase();
        int tx = (int) (fx + fw / 2 - fm.stringWidth(inicial) / 2.0);
        int ty = (int) (fy + fh / 2 + fm.getAscent() / 2.0 - 3);
        g.setColor(new Color(0, 0, 0, 120));
        g.drawString(inicial, tx + 1, ty + 1);
        g.setColor(u.esHeroe() ? Color.WHITE : new Color(255, 220, 220));
        g.drawString(inicial, tx, ty);

        dibujarBarraVida(g, u, x + 7, y + 4, tam - 14);
        dibujarNombre(g, u, x, y, tam);
        dibujarEstados(g, u, x, y, tam);
        g.setComposite(original);
    }

    private static void dibujarPuas(Graphics2D g, double fx, double fy, double fw, double fh) {
        g.setColor(Paleta.conAlfa(Paleta.PELIGRO, 170));
        double cx = fx + fw / 2;
        double cy = fy + fh / 2;
        double r = Math.max(fw, fh) / 2 + 5;
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i;
            Polygon p = new Polygon();
            p.addPoint((int) (cx + Math.cos(a) * r), (int) (cy + Math.sin(a) * r));
            p.addPoint((int) (cx + Math.cos(a + 0.25) * (r - 7)), (int) (cy + Math.sin(a + 0.25) * (r - 7)));
            p.addPoint((int) (cx + Math.cos(a - 0.25) * (r - 7)), (int) (cy + Math.sin(a - 0.25) * (r - 7)));
            g.fillPolygon(p);
        }
    }

    /** Barra de vida con color según el porcentaje restante. */
    public static void dibujarBarraVida(Graphics2D g, Unidad u, double x, double y, int ancho) {
        double ratio = (double) u.getVida() / u.getVidaMax();
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRoundRect((int) x, (int) y, ancho, 6, 4, 4);
        Color c = ratio > 0.6 ? Paleta.EXITO : ratio > 0.3 ? Paleta.ORO : Paleta.PELIGRO;
        g.setColor(c);
        g.fillRoundRect((int) x + 1, (int) y + 1, (int) Math.max(0, (ancho - 2) * ratio), 4, 3, 3);
    }

    private static void dibujarNombre(Graphics2D g, Unidad u, double x, double y, int tam) {
        g.setFont(Paleta.PEQUENA_NEGRITA);
        FontMetrics fm = g.getFontMetrics();
        String nombre = u.getNombreCorto();
        while (fm.stringWidth(nombre) > tam - 4 && nombre.length() > 3) {
            nombre = nombre.substring(0, nombre.length() - 1);
        }
        int nx = (int) (x + tam / 2.0 - fm.stringWidth(nombre) / 2.0);
        int ny = (int) (y + tam - 3);
        g.setColor(new Color(0, 0, 0, 200));
        g.drawString(nombre, nx + 1, ny + 1);
        g.setColor(u.esHeroe() ? Paleta.TEXTO : new Color(255, 170, 180));
        g.drawString(nombre, nx, ny);
    }

    private static void dibujarEstados(Graphics2D g, Unidad u, double x, double y, int tam) {
        int ix = (int) x + 4;
        int iy = (int) y + 13;
        g.setFont(Paleta.PEQUENA_NEGRITA);
        if (u.tieneEfecto(TipoEfecto.ATURDIDO)) {
            insignia(g, ix, iy, "zZ", Paleta.ORO);
            ix += 20;
        }
        if (u.tieneEfecto(TipoEfecto.INMOVILIZADO)) {
            insignia(g, ix, iy, "Ø", Paleta.MAGIA);
            ix += 20;
        }
        if (u.tieneEfecto(TipoEfecto.BUFF_ATAQUE)) {
            insignia(g, (int) x + tam - 22, iy, "A+", new Color(255, 140, 60));
        }
        if (u.tieneEfecto(TipoEfecto.BUFF_DEFENSA)) {
            insignia(g, (int) x + tam - 22, iy + 14, "D+", new Color(90, 170, 255));
        }
    }

    private static void insignia(Graphics2D g, int x, int y, String texto, Color color) {
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(texto) + 4;
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRoundRect(x, y, w, 13, 6, 6);
        g.setColor(color);
        g.drawString(texto, x + 2, y + 10);
    }
}
