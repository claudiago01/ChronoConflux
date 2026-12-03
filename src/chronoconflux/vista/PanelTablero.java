package chronoconflux.vista;

import chronoconflux.modelo.objetivos.CapturarPosicion;
import chronoconflux.modelo.partida.Fase;
import chronoconflux.modelo.partida.Partida;
import chronoconflux.modelo.peligros.GrietaRealidad;
import chronoconflux.modelo.peligros.Peligro;
import chronoconflux.modelo.peligros.TormentaTemporal;
import chronoconflux.modelo.peligros.ZonaInestable;
import chronoconflux.modelo.premios.FragmentoRealidad;
import chronoconflux.modelo.premios.Premio;
import chronoconflux.modelo.premios.VialEnergia;
import chronoconflux.modelo.tablero.Casilla;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.tablero.Tablero;
import chronoconflux.modelo.unidades.Unidad;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tablero gráfico de 8×8. Solo dibuja el estado del modelo y las marcas que le indica el
 * controlador (movimiento, ataque, habilidad); los clics se reenvían a un {@link OyenteTablero}.
 */
public class PanelTablero extends JPanel {
    private static final long serialVersionUID = 1L;

    public static final int TAM = 74;
    private static final int MARGEN = 22;

    private transient Partida partida;
    private transient Unidad seleccionada;
    private final Set<Coordenada> movimiento = new HashSet<>();
    private final Set<Coordenada> ataque = new HashSet<>();
    private final Set<Coordenada> habilidad = new HashSet<>();
    private final Set<Coordenada> area = new HashSet<>();
    private Coordenada hover;
    private transient OyenteTablero oyente;
    private final transient Animador animador;

    public PanelTablero() {
        setBackground(Paleta.FONDO);
        int lado = MARGEN + Tablero.TAMANO * TAM + 6;
        setPreferredSize(new Dimension(lado, lado));
        setMinimumSize(getPreferredSize());
        animador = new Animador(this);
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Coordenada c = casillaEn(e.getX(), e.getY());
                if (oyente != null && c != null) {
                    oyente.casillaPulsada(c, SwingUtilities.isRightMouseButton(e));
                } else if (oyente != null && SwingUtilities.isRightMouseButton(e)) {
                    oyente.casillaPulsada(null, true);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                Coordenada c = casillaEn(e.getX(), e.getY());
                if (c == null ? hover != null : !c.equals(hover)) {
                    hover = c;
                    if (oyente != null) {
                        oyente.casillaSobrevolada(c);
                    }
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = null;
                if (oyente != null) {
                    oyente.casillaSobrevolada(null);
                }
                repaint();
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    public void setOyente(OyenteTablero oyente) {
        this.oyente = oyente;
    }

    public Animador getAnimador() {
        return animador;
    }

    public void setPartida(Partida partida) {
        this.partida = partida;
        animador.limpiar();
        limpiarMarcas();
        repaint();
    }

    /** Actualiza selección y resaltados y repinta una sola vez. */
    public void setMarcas(Unidad seleccionada, Collection<Coordenada> mov, Collection<Coordenada> atq,
                          Collection<Coordenada> hab, Collection<Coordenada> zona) {
        this.seleccionada = seleccionada;
        reemplazar(movimiento, mov);
        reemplazar(ataque, atq);
        reemplazar(habilidad, hab);
        reemplazar(area, zona);
        repaint();
    }

    public void limpiarMarcas() {
        setMarcas(null, null, null, null, null);
    }

    private static void reemplazar(Set<Coordenada> destino, Collection<Coordenada> origen) {
        destino.clear();
        if (origen != null) {
            destino.addAll(origen);
        }
    }

    private Coordenada casillaEn(int px, int py) {
        int c = (px - MARGEN) / TAM;
        int f = (py - MARGEN) / TAM;
        if (px < MARGEN || py < MARGEN || f >= Tablero.TAMANO || c >= Tablero.TAMANO) {
            return null;
        }
        return new Coordenada(f, c);
    }

    // =================================================================== dibujo

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        dibujarCoordenadas(g2);
        if (partida == null) {
            g2.dispose();
            return;
        }
        Tablero t = partida.getTablero();
        for (Casilla casilla : t.todasLasCasillas()) {
            int x = MARGEN + casilla.getCoordenada().getColumna() * TAM;
            int y = MARGEN + casilla.getCoordenada().getFila() * TAM;
            dibujarTerreno(g2, casilla, x, y);
            if (casilla.getPeligro() != null) {
                dibujarPeligro(g2, casilla.getPeligro(), x, y);
            }
            if (casilla.isZonaDespliegue()) {
                dibujarZonaDespliegue(g2, x, y);
            }
        }
        dibujarObjetivo(g2);
        for (Casilla casilla : t.todasLasCasillas()) {
            if (casilla.getPremio() != null) {
                int x = MARGEN + casilla.getCoordenada().getColumna() * TAM;
                int y = MARGEN + casilla.getCoordenada().getFila() * TAM;
                dibujarPremio(g2, casilla.getPremio(), x, y);
            }
        }
        dibujarResaltados(g2);
        dibujarUnidades(g2, t);
        animador.dibujar(g2, TAM, MARGEN, MARGEN);
        g2.dispose();
    }

    private void dibujarCoordenadas(Graphics2D g) {
        g.setFont(Paleta.PEQUENA);
        g.setColor(Paleta.TEXTO_SUAVE);
        for (int i = 0; i < Tablero.TAMANO; i++) {
            g.drawString(String.valueOf(i), MARGEN + i * TAM + TAM / 2 - 3, 15);
            g.drawString(String.valueOf(i), 7, MARGEN + i * TAM + TAM / 2 + 4);
        }
    }

    private void dibujarTerreno(Graphics2D g, Casilla casilla, int x, int y) {
        Color base = Paleta.colorTerreno(casilla.getTerreno());
        int f = casilla.getCoordenada().getFila();
        int c = casilla.getCoordenada().getColumna();
        if ((f + c) % 2 == 0) {
            base = Paleta.mezclar(base, Color.WHITE, 0.035);
        }
        g.setPaint(new GradientPaint(x, y, base.brighter(), x, y + TAM, base));
        g.fillRect(x, y, TAM, TAM);
        switch (casilla.getTerreno()) {
            case BOSQUE:
                arbol(g, x + 14, y + 40, 15);
                arbol(g, x + 40, y + 26, 18);
                arbol(g, x + 52, y + 52, 13);
                break;
            case RUINAS:
                g.setColor(new Color(150, 136, 112));
                g.fillRect(x + 12, y + 22, 9, 34);
                g.fillRect(x + 48, y + 34, 9, 22);
                g.fillRect(x + 9, y + 18, 15, 5);
                g.setColor(new Color(120, 108, 90));
                g.fillRect(x + 27, y + 50, 18, 7);
                g.fillRect(x + 46, y + 30, 13, 4);
                break;
            case MURO:
                g.setColor(new Color(48, 48, 66));
                for (int fila = 0; fila < 4; fila++) {
                    int desfase = fila % 2 == 0 ? 0 : TAM / 6;
                    for (int col = -1; col < 3; col++) {
                        g.drawRect(x + desfase + col * TAM / 3, y + fila * TAM / 4, TAM / 3, TAM / 4);
                    }
                }
                g.setColor(new Color(90, 90, 130, 120));
                g.fillRect(x, y, TAM, 3);
                break;
            case AGUA:
                g.setColor(new Color(90, 160, 255, 120));
                g.setStroke(new BasicStroke(2f));
                for (int k = 0; k < 3; k++) {
                    Path2D ola = new Path2D.Double();
                    int oy = y + 18 + k * 18;
                    ola.moveTo(x + 6, oy);
                    for (int i = 0; i <= 6; i++) {
                        ola.lineTo(x + 6 + i * 10, oy + (i % 2 == 0 ? 0 : 4));
                    }
                    g.draw(ola);
                }
                break;
            case LLANURA:
            default:
                g.setColor(new Color(255, 255, 255, 16));
                int semilla = f * 31 + c * 17;
                for (int i = 0; i < 5; i++) {
                    int px = x + 8 + (semilla * (i + 3) * 7) % (TAM - 16);
                    int py = y + 8 + (semilla * (i + 5) * 11) % (TAM - 16);
                    g.fillOval(px, py, 3, 3);
                }
        }
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(0, 0, 0, 90));
        g.drawRect(x, y, TAM, TAM);
    }

    private static void arbol(Graphics2D g, int cx, int base, int alto) {
        Polygon p = new Polygon();
        p.addPoint(cx, base - alto);
        p.addPoint(cx - alto / 2, base);
        p.addPoint(cx + alto / 2, base);
        g.setColor(new Color(60, 140, 96));
        g.fillPolygon(p);
        g.setColor(new Color(90, 70, 50));
        g.fillRect(cx - 2, base, 4, 5);
    }

    private void dibujarPeligro(Graphics2D g, Peligro p, int x, int y) {
        Stroke previo = g.getStroke();
        if (p instanceof TormentaTemporal) {
            g.setColor(new Color(110, 170, 255, 60));
            g.fillRect(x, y, TAM, TAM);
            g.setStroke(new BasicStroke(2f));
            g.setColor(new Color(170, 210, 255, 170));
            for (int i = 0; i < 3; i++) {
                g.drawArc(x + 10 + i * 6, y + 10 + i * 6, TAM - 20 - i * 12, TAM - 20 - i * 12, 30 + i * 70, 220);
            }
            g.setColor(new Color(255, 230, 90));
            Polygon rayo = new Polygon(new int[]{x + 40, x + 30, x + 38, x + 32, x + 46, x + 38},
                    new int[]{y + 16, y + 36, y + 36, y + 56, y + 32, y + 32}, 6);
            g.fillPolygon(rayo);
        } else if (p instanceof GrietaRealidad) {
            g.setColor(new Color(150, 60, 220, 55));
            g.fillRect(x, y, TAM, TAM);
            Path2D grieta = new Path2D.Double();
            grieta.moveTo(x + 10, y + 14);
            grieta.lineTo(x + 28, y + 30);
            grieta.lineTo(x + 22, y + 40);
            grieta.lineTo(x + 44, y + 50);
            grieta.lineTo(x + 40, y + 58);
            grieta.lineTo(x + 62, y + 64);
            g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(200, 120, 255, 90));
            g.draw(grieta);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(20, 0, 30));
            g.draw(grieta);
        } else if (p instanceof ZonaInestable) {
            g.setColor(new Color(255, 210, 60, 45));
            g.fillRect(x, y, TAM, TAM);
            g.setColor(new Color(255, 210, 60, 90));
            g.setStroke(new BasicStroke(2f));
            for (int i = -TAM; i < TAM; i += 12) {
                g.drawLine(x + Math.max(0, i), y + Math.max(0, -i), x + Math.min(TAM, TAM + i), y + Math.min(TAM, TAM - i));
            }
            g.setColor(new Color(255, 230, 120));
            g.setFont(Paleta.PEQUENA_NEGRITA);
            g.drawString("-30%", x + TAM - 30, y + TAM - 6);
        }
        g.setStroke(previo);
    }

    private void dibujarZonaDespliegue(Graphics2D g, int x, int y) {
        Stroke previo = g.getStroke();
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
        g.setColor(Paleta.conAlfa(Paleta.ACENTO, 90));
        g.drawRect(x + 4, y + 4, TAM - 8, TAM - 8);
        g.setStroke(previo);
    }

    private void dibujarObjetivo(Graphics2D g) {
        if (!(partida.getMision().getObjetivo() instanceof CapturarPosicion)) {
            return;
        }
        Coordenada c = ((CapturarPosicion) partida.getMision().getObjetivo()).getPosicion();
        int x = MARGEN + c.getColumna() * TAM;
        int y = MARGEN + c.getFila() * TAM;
        g.setColor(Paleta.conAlfa(Paleta.ORO, 60));
        g.fillRect(x, y, TAM, TAM);
        g.setStroke(new BasicStroke(3f));
        g.setColor(Paleta.ORO);
        g.drawOval(x + 6, y + 6, TAM - 12, TAM - 12);
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(x + 14, y + 14, TAM - 28, TAM - 28);
        g.setFont(Paleta.PEQUENA_NEGRITA);
        g.drawString("NÚCLEO", x + TAM / 2 - 20, y + TAM - 4);
    }

    private void dibujarPremio(Graphics2D g, Premio p, int x, int y) {
        int cx = x + TAM / 2;
        int cy = y + TAM / 2;
        Color color = p instanceof FragmentoRealidad ? new Color(120, 240, 255)
                : p instanceof VialEnergia ? new Color(90, 255, 150) : Paleta.ORO;
        g.setColor(Paleta.conAlfa(color, 60));
        g.fillOval(cx - 22, cy - 22, 44, 44);
        if (p instanceof FragmentoRealidad) {
            Polygon gema = new Polygon(new int[]{cx, cx + 12, cx, cx - 12}, new int[]{cy - 16, cy, cy + 16, cy}, 4);
            g.setColor(color);
            g.fillPolygon(gema);
            g.setColor(Color.WHITE);
            g.drawPolygon(gema);
            g.drawLine(cx - 12, cy, cx + 12, cy);
        } else if (p instanceof VialEnergia) {
            g.setColor(new Color(220, 240, 255));
            g.fillRect(cx - 4, cy - 16, 8, 8);
            g.setColor(color);
            g.fillRoundRect(cx - 10, cy - 9, 20, 24, 10, 10);
            g.setColor(Color.WHITE);
            g.drawRoundRect(cx - 10, cy - 9, 20, 24, 10, 10);
        } else {
            Polygon estrella = new Polygon();
            for (int i = 0; i < 10; i++) {
                double a = Math.PI / 5 * i - Math.PI / 2;
                double r = i % 2 == 0 ? 17 : 7;
                estrella.addPoint((int) (cx + Math.cos(a) * r), (int) (cy + Math.sin(a) * r));
            }
            g.setColor(color);
            g.fillPolygon(estrella);
            g.setColor(Color.WHITE);
            g.drawPolygon(estrella);
        }
    }

    private void dibujarResaltados(Graphics2D g) {
        rellenar(g, movimiento, Paleta.RESALTE_MOVER, new Color(0, 190, 255));
        rellenar(g, habilidad, Paleta.RESALTE_HABILIDAD, Paleta.MAGIA);
        rellenar(g, ataque, Paleta.RESALTE_ATAQUE, Paleta.PELIGRO);
        rellenar(g, area, Paleta.RESALTE_AREA, Color.WHITE);
        if (hover != null) {
            int x = MARGEN + hover.getColumna() * TAM;
            int y = MARGEN + hover.getFila() * TAM;
            g.setStroke(new BasicStroke(2f));
            g.setColor(new Color(255, 255, 255, 160));
            g.drawRect(x + 1, y + 1, TAM - 2, TAM - 2);
        }
    }

    private void rellenar(Graphics2D g, Set<Coordenada> casillas, Color relleno, Color borde) {
        g.setStroke(new BasicStroke(2f));
        for (Coordenada c : casillas) {
            int x = MARGEN + c.getColumna() * TAM;
            int y = MARGEN + c.getFila() * TAM;
            g.setColor(relleno);
            g.fillRect(x + 2, y + 2, TAM - 4, TAM - 4);
            g.setColor(Paleta.conAlfa(borde, 200));
            g.drawRect(x + 3, y + 3, TAM - 6, TAM - 6);
        }
    }

    private void dibujarUnidades(Graphics2D g, Tablero t) {
        boolean turnoJugador = partida.getFase() == Fase.JUGADOR && partida.enCurso();
        List<Unidad> unidades = new ArrayList<>();
        for (Casilla c : t.todasLasCasillas()) {
            if (c.getUnidad() != null) {
                unidades.add(c.getUnidad());
            }
        }
        for (Unidad u : unidades) {
            double[] pos = animador.posicionVisual(u.getId(), u.getPosicion());
            double x = MARGEN + pos[1] * TAM;
            double y = MARGEN + pos[0] * TAM;
            boolean agotada = turnoJugador && u.esHeroe() && !u.puedeActuar();
            DibujanteUnidades.dibujar(g, u, x, y, TAM, u == seleccionada, animador.destelloDe(u.getId()), agotada);
        }
        if (!partida.enCurso()) {
            g.setColor(new Color(0, 0, 0, 120));
            g.fillRect(MARGEN, MARGEN, TAM * Tablero.TAMANO, TAM * Tablero.TAMANO);
            String texto = partida.getEstado().name();
            g.setFont(Paleta.TITULO);
            FontMetrics fm = g.getFontMetrics();
            g.setColor(partida.getEstado().name().equals("VICTORIA") ? Paleta.ORO : Paleta.PELIGRO);
            g.drawString(texto, MARGEN + TAM * 4 - fm.stringWidth(texto) / 2, MARGEN + TAM * 4);
        }
    }
}
