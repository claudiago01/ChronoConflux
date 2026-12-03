package chronoconflux.vista;

import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.partida.Campana;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Sinergias;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Pantalla de selección de equipo: 12 tarjetas de héroe (3 a 5 seleccionables), ficha del
 * héroe bajo el ratón y vista previa de coste y sinergias. Permite ordenar el catálogo
 * con distintos {@link Comparator}.
 */
public class PanelSeleccionEquipo extends JPanel {
    private static final long serialVersionUID = 1L;

    private final int minimo;
    private final int maximo;
    private final List<Heroe> catalogo;
    private final List<Heroe> seleccion = new ArrayList<>();
    private final JPanel rejilla = new JPanel(new GridLayout(3, 4, 10, 10));
    private final JTextPane detalle = new JTextPane();
    private final JLabel resumen = new JLabel();
    private final BotonChrono confirmar = new BotonChrono("Confirmar equipo", Paleta.ORO);
    private final BotonChrono volver = new BotonChrono("Volver");
    private final JComboBox<String> orden = new JComboBox<>(new String[]{"Facción", "Rol", "Nombre", "Coste de energía"});
    private transient Consumer<List<Heroe>> alConfirmar;

    public PanelSeleccionEquipo(List<Heroe> catalogo, int minimo, int maximo) {
        super(new BorderLayout(12, 12));
        this.catalogo = new ArrayList<>(catalogo);
        this.minimo = minimo;
        this.maximo = maximo;
        setBackground(Paleta.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        JLabel titulo = new JLabel("Recluta a tus Conductores Temporales");
        titulo.setFont(Paleta.SUBTITULO.deriveFont(26f));
        titulo.setForeground(Paleta.ACENTO);
        JLabel sub = new JLabel("Elige entre " + minimo + " y " + maximo
                + " héroes. Agrupar héroes de la misma facción activa sinergias.");
        sub.setFont(Paleta.NORMAL);
        sub.setForeground(Paleta.TEXTO_SUAVE);
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(sub);
        cabecera.add(textos, BorderLayout.CENTER);
        JPanel panelOrden = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelOrden.setOpaque(false);
        JLabel etiquetaOrden = new JLabel("Ordenar por:");
        etiquetaOrden.setForeground(Paleta.TEXTO_SUAVE);
        panelOrden.add(etiquetaOrden);
        orden.addActionListener(e -> reconstruirRejilla());
        panelOrden.add(orden);
        cabecera.add(panelOrden, BorderLayout.EAST);
        add(cabecera, BorderLayout.NORTH);

        rejilla.setOpaque(false);
        add(rejilla, BorderLayout.CENTER);

        JPanel lateral = new JPanel(new BorderLayout(0, 10));
        lateral.setOpaque(false);
        lateral.setPreferredSize(new Dimension(330, 400));
        detalle.setEditable(false);
        detalle.setContentType("text/html");
        detalle.setBackground(Paleta.PANEL);
        JScrollPane sp = new JScrollPane(detalle);
        sp.setBorder(BorderFactory.createLineBorder(Paleta.BORDE));
        lateral.add(sp, BorderLayout.CENTER);
        resumen.setVerticalAlignment(JLabel.TOP);
        resumen.setOpaque(true);
        resumen.setBackground(Paleta.PANEL);
        resumen.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Paleta.BORDE),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        resumen.setPreferredSize(new Dimension(330, 240));
        lateral.add(resumen, BorderLayout.SOUTH);
        add(lateral, BorderLayout.EAST);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pie.setOpaque(false);
        pie.add(volver);
        pie.add(confirmar);
        add(pie, BorderLayout.SOUTH);
        confirmar.addActionListener(e -> {
            if (alConfirmar != null && seleccion.size() >= minimo && seleccion.size() <= maximo) {
                alConfirmar.accept(new ArrayList<>(seleccion));
            }
        });

        reconstruirRejilla();
        if (!catalogo.isEmpty()) {
            mostrarDetalle(catalogo.get(0));
        }
        actualizarResumen();
    }

    public void setAlConfirmar(Consumer<List<Heroe>> alConfirmar) {
        this.alConfirmar = alConfirmar;
    }

    public void setAlVolver(Runnable accion) {
        volver.addActionListener(e -> accion.run());
    }

    /** Marca como seleccionados los héroes cuyos ids se indican. */
    public void preseleccionar(List<String> ids) {
        seleccion.clear();
        for (Heroe h : catalogo) {
            if (ids.contains(h.getId())) {
                seleccion.add(h);
            }
        }
        actualizarResumen();
        rejilla.repaint();
    }

    private Comparator<Heroe> comparadorActual() {
        switch (orden.getSelectedIndex()) {
            case 1:
                return Comparator.comparing((Heroe h) -> h.getRol()).thenComparing(Heroe::getNombre);
            case 2:
                return Comparator.comparing(Heroe::getNombre);
            case 3:
                return Comparator.comparingInt(Heroe::getCosteEnergia).thenComparing(Heroe::getNombre);
            default:
                return Comparator.comparing((Heroe h) -> h.getFaccion()).thenComparing(Heroe::getId);
        }
    }

    private void reconstruirRejilla() {
        rejilla.removeAll();
        List<Heroe> ordenados = new ArrayList<>(catalogo);
        ordenados.sort(comparadorActual());
        for (Heroe h : ordenados) {
            rejilla.add(new Tarjeta(h));
        }
        rejilla.revalidate();
        rejilla.repaint();
    }

    private void alternar(Heroe h) {
        if (seleccion.contains(h)) {
            seleccion.remove(h);
        } else if (seleccion.size() < maximo) {
            seleccion.add(h);
        } else {
            getToolkit().beep();
        }
        actualizarResumen();
        rejilla.repaint();
    }

    private void actualizarResumen() {
        StringBuilder sb = new StringBuilder("<html><body style='color:#e2e5f2;font-family:sans-serif;font-size:11px'>");
        sb.append("<b style='color:#ffc846;font-size:13px'>Equipo: ").append(seleccion.size()).append(" / ")
                .append(maximo).append("</b><br>");
        int coste = 0;
        for (Heroe h : seleccion) {
            coste += h.getCosteEnergia();
            sb.append("• ").append(h.getNombreCorto()).append(" <span style='color:#949aba'>(")
                    .append(h.getFaccion().getNombre()).append(", ").append(h.getRol().getNombre())
                    .append(", ").append(h.getCosteEnergia()).append(" energía)</span><br>");
        }
        sb.append("<br><span style='color:#949aba'>Coste total: ").append(coste)
                .append(" · energía por misión: ").append(Campana.ENERGIA_INICIAL).append(" (+")
                .append(Campana.ENERGIA_POR_MISION).append(" por misión superada)</span><br>");
        List<String> sinergias = Sinergias.describirActivas(seleccion);
        if (sinergias.isEmpty()) {
            sb.append("<span style='color:#949aba'>Sin sinergias (agrupa 2 o 3 de una facción).</span>");
        } else {
            for (String s : sinergias) {
                sb.append("<span style='color:#54e88e'>• ").append(s).append("</span><br>");
            }
        }
        sb.append("</body></html>");
        resumen.setText(sb.toString());
        confirmar.setEnabled(seleccion.size() >= minimo && seleccion.size() <= maximo);
    }

    private void mostrarDetalle(Heroe h) {
        String color = String.format("#%06x", Paleta.colorFaccion(h.getFaccion()).getRGB() & 0xffffff);
        StringBuilder sb = new StringBuilder("<html><body style='color:#e2e5f2;font-family:sans-serif;font-size:11px;"
                + "background:#161828;padding:8px'>");
        sb.append("<div style='font-size:15px;font-weight:bold;color:").append(color).append("'>")
                .append(h.getNombre()).append("</div>");
        sb.append("<div style='color:#949aba'>").append(h.getFaccion().getNombre()).append(" · ")
                .append(h.getRol().getNombre()).append(" · coste ").append(h.getCosteEnergia())
                .append(" de energía</div><p><i>").append(h.getDescripcion()).append("</i></p>");
        sb.append("<table cellpadding='2' style='color:#e2e5f2;font-size:11px'>")
                .append(fila("Vida", h.getVidaMax())).append(fila("Ataque", h.getAtaqueBase()))
                .append(fila("Defensa", h.getDefensaBase())).append(fila("Movimiento", h.getMovimiento()))
                .append(fila("Alcance", h.getAlcance())).append("</table>");
        for (Habilidad hab : h.getHabilidades()) {
            sb.append("<p><b style='color:#ffc846'>").append(hab.getNombre()).append("</b> <span style='color:#c070ff'>[")
                    .append(hab.getTipo().getNombre()).append("]</span><br>").append(hab.getDescripcion());
            if (hab.esActivable()) {
                sb.append("<br><span style='color:#949aba'>").append(hab.getCostePA()).append(" PA · alcance ")
                        .append(hab.getAlcance()).append(hab.getRadio() > 0 ? " · área " + hab.getRadio() : "")
                        .append(" · recarga ").append(hab.getEnfriamiento()).append("</span>");
            }
            sb.append("</p>");
        }
        sb.append("</body></html>");
        detalle.setText(sb.toString());
        detalle.setCaretPosition(0);
    }

    private static String fila(String nombre, int valor) {
        return "<tr><td style='color:#949aba'>" + nombre + "</td><td><b>" + valor + "</b></td></tr>";
    }

    /** Tarjeta clicable de un héroe. */
    private final class Tarjeta extends JComponent {
        private static final long serialVersionUID = 1L;
        private final transient Heroe heroe;
        private boolean encima;

        Tarjeta(Heroe heroe) {
            this.heroe = heroe;
            setPreferredSize(new Dimension(210, 126));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    alternar(heroe);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    mostrarDetalle(heroe);
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean elegido = seleccion.contains(heroe);
            Color faccion = Paleta.colorFaccion(heroe.getFaccion());
            g2.setColor(encima ? Paleta.PANEL_CLARO : Paleta.PANEL);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setStroke(new BasicStroke(elegido ? 3f : 1f));
            g2.setColor(elegido ? Paleta.ORO : Paleta.conAlfa(faccion, 140));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
            g2.setColor(faccion);
            g2.fillRoundRect(0, 0, 6, getHeight() - 1, 6, 6);

            DibujanteUnidades.dibujar(g2, heroe, 6, 18, 70, false, 0f, false);

            int x = 82;
            g2.setFont(Paleta.NEGRITA);
            g2.setColor(Paleta.TEXTO);
            g2.drawString(heroe.getNombreCorto(), x, 24);
            g2.setFont(Paleta.PEQUENA);
            g2.setColor(faccion);
            g2.drawString(heroe.getTitulo(), x, 40);
            g2.setColor(Paleta.TEXTO_SUAVE);
            g2.drawString(heroe.getFaccion().getNombre() + " · " + heroe.getRol().getNombre(), x, 55);
            g2.setFont(Paleta.MONO.deriveFont(11f));
            g2.setColor(Paleta.TEXTO);
            g2.drawString("PV " + heroe.getVidaMax() + " ATQ " + heroe.getAtaqueBase(), x, 74);
            g2.drawString("DEF " + heroe.getDefensaBase() + " MOV " + heroe.getMovimiento()
                    + " ALC " + heroe.getAlcance(), x, 88);
            g2.setFont(Paleta.PEQUENA_NEGRITA);
            g2.setColor(Paleta.MAGIA);
            g2.drawString(heroe.getHabilidades().get(0).getNombre(), x, 106);
            g2.setColor(Paleta.ACENTO);
            g2.drawString("Energía " + heroe.getCosteEnergia(), getWidth() - 74, getHeight() - 8);
            if (elegido) {
                g2.setColor(Paleta.ORO);
                g2.fillOval(getWidth() - 28, 8, 20, 20);
                g2.setColor(Paleta.FONDO);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawLine(getWidth() - 23, 18, getWidth() - 19, 23);
                g2.drawLine(getWidth() - 19, 23, getWidth() - 12, 13);
            }
            g2.dispose();
        }
    }
}
