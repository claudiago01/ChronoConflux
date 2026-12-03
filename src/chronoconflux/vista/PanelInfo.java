package chronoconflux.vista;

import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.partida.Combate;
import chronoconflux.modelo.partida.Fase;
import chronoconflux.modelo.partida.Partida;
import chronoconflux.modelo.tablero.Casilla;
import chronoconflux.modelo.unidades.EfectoTemporal;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Sinergias;
import chronoconflux.modelo.unidades.Unidad;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * HUD lateral: misión y objetivo, ronda y bando activo, energía temporal, ficha de la unidad
 * activa (vida, PA, experiencia, estadísticas, efectos y habilidades), unidad inspeccionada
 * con previsión de daño y sinergias activas. Se pinta a mano para controlar el estilo.
 */
public class PanelInfo extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int ANCHO = 310;
    private static final int PAD = 14;

    private transient Partida partida;
    private transient Unidad activa;
    private transient Unidad inspeccionada;
    private String encabezado = "";

    public PanelInfo() {
        setBackground(Paleta.PANEL);
        setPreferredSize(new Dimension(ANCHO, 640));
    }

    /** Actualiza los datos mostrados y repinta. */
    public void actualizar(Partida partida, String encabezado, Unidad activa, Unidad inspeccionada) {
        this.partida = partida;
        this.encabezado = encabezado;
        this.activa = activa;
        this.inspeccionada = inspeccionada;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (partida == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int ancho = getWidth() - 2 * PAD;
        int y = PAD;

        // --- Misión
        g2.setColor(Paleta.TEXTO_SUAVE);
        g2.setFont(Paleta.PEQUENA_NEGRITA);
        g2.drawString(encabezado.toUpperCase(), PAD, y + 10);
        y += 16;
        y = texto(g2, partida.getMision().getNombre(), Paleta.ENCABEZADO, Paleta.ORO, PAD, y, ancho);
        y = texto(g2, partida.getMision().getObjetivo().getDescripcion(), Paleta.PEQUENA, Paleta.TEXTO, PAD, y, ancho);
        y = texto(g2, "» " + partida.getMision().getObjetivo().getProgreso(partida), Paleta.PEQUENA_NEGRITA,
                Paleta.ACENTO, PAD, y, ancho);
        y += 6;

        // --- Ronda y fase
        boolean jugador = partida.getFase() == Fase.JUGADOR;
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        g2.setColor(Paleta.TEXTO);
        g2.drawString("RONDA " + partida.getRonda(), PAD, y + 22);
        String fase = jugador ? "TU TURNO" : "OBLIVION";
        g2.setFont(Paleta.PEQUENA_NEGRITA);
        int fw = g2.getFontMetrics().stringWidth(fase) + 16;
        g2.setColor(jugador ? Paleta.EXITO : Paleta.PELIGRO);
        g2.fillRoundRect(PAD + ancho - fw, y + 6, fw, 20, 10, 10);
        g2.setColor(Paleta.FONDO);
        g2.drawString(fase, PAD + ancho - fw + 8, y + 20);
        y += 34;

        // --- Energía temporal
        int reserva = partida.getReserva().size();
        etiquetaBarra(g2, "Energía temporal", partida.getEnergia() + (reserva > 0 ? "  · reserva: " + reserva : ""),
                PAD, y, ancho);
        y += 16;
        barra(g2, PAD, y, ancho, 8, Math.min(1.0, partida.getEnergia() / 12.0), Paleta.ACENTO);
        y += 18;
        separador(g2, y, ancho);
        y += 10;

        // --- Unidad activa
        if (activa != null) {
            y = fichaUnidad(g2, activa, y, ancho, true);
        } else {
            y = texto(g2, jugador ? "Selecciona un héroe con el ratón (o pulsa N)." : "Oblivion Core está actuando...",
                    Paleta.NORMAL, Paleta.TEXTO_SUAVE, PAD, y, ancho);
        }

        // --- Inspección
        if (inspeccionada != null && inspeccionada != activa && inspeccionada.estaViva()) {
            separador(g2, y, ancho);
            y += 10;
            y = fichaUnidad(g2, inspeccionada, y, ancho, false);
            if (activa != null && activa.esEnemigoDe(inspeccionada) && activa.getPosicion() != null
                    && inspeccionada.getPosicion() != null) {
                int dano = Combate.calcularDano(activa, inspeccionada, partida.getTablero());
                int dist = activa.getPosicion().distancia(inspeccionada.getPosicion());
                String linea = "Daño previsto de " + activa.getNombreCorto() + ": " + dano
                        + (dist <= activa.getAlcance() ? "  (al alcance)" : "  (fuera de alcance)");
                y = texto(g2, linea, Paleta.PEQUENA_NEGRITA, Paleta.ORO, PAD, y, ancho);
            }
        }

        // --- Sinergias
        List<String> sinergias = Sinergias.describirActivas(partida.getHeroesVivos());
        if (!sinergias.isEmpty() && y < getHeight() - 60) {
            separador(g2, y, ancho);
            y += 10;
            y = texto(g2, "SINERGIAS ACTIVAS", Paleta.PEQUENA_NEGRITA, Paleta.TEXTO_SUAVE, PAD, y, ancho);
            for (String s : sinergias) {
                y = texto(g2, "• " + s, Paleta.PEQUENA, Paleta.EXITO, PAD, y, ancho);
            }
        }
        g2.dispose();
    }

    private int fichaUnidad(Graphics2D g, Unidad u, int y, int ancho, boolean completa) {
        Color colorFaccion = Paleta.colorFaccion(u.getFaccion());
        g.setColor(colorFaccion);
        g.fillRect(PAD - 8, y, 3, completa ? 40 : 30);
        y = texto(g, u.getNombre(), Paleta.NEGRITA, completa ? Paleta.TEXTO : Paleta.TEXTO_SUAVE, PAD, y, ancho);
        String sub = u.getFaccion().getNombre() + " · " + u.getRol().getNombre();
        if (u instanceof Heroe) {
            sub += " · Nivel " + ((Heroe) u).getNivel();
        } else if (u instanceof Enemigo) {
            sub += " · IA: " + ((Enemigo) u).getComportamiento().getNombre();
        }
        y = texto(g, sub, Paleta.PEQUENA, colorFaccion, PAD, y, ancho);
        y += 2;

        etiquetaBarra(g, "Vida", u.getVida() + " / " + u.getVidaMax(), PAD, y, ancho);
        y += 15;
        double ratio = (double) u.getVida() / u.getVidaMax();
        barra(g, PAD, y, ancho, 9, ratio, ratio > 0.6 ? Paleta.EXITO : ratio > 0.3 ? Paleta.ORO : Paleta.PELIGRO);
        y += 15;

        if (completa) {
            g.setFont(Paleta.PEQUENA_NEGRITA);
            g.setColor(Paleta.TEXTO_SUAVE);
            g.drawString("Puntos de acción", PAD, y + 11);
            for (int i = 0; i < Unidad.PA_POR_TURNO; i++) {
                int cx = PAD + 112 + i * 20;
                g.setColor(i < u.getPuntosAccion() ? Paleta.ACENTO : Paleta.PANEL_CLARO);
                g.fillOval(cx, y + 1, 13, 13);
                g.setColor(Paleta.BORDE);
                g.drawOval(cx, y + 1, 13, 13);
            }
            y += 20;
            if (u instanceof Heroe) {
                Heroe h = (Heroe) u;
                etiquetaBarra(g, "Experiencia", h.getExperiencia() + " / " + h.getXpSiguienteNivel()
                        + "  (total " + h.getExperienciaTotal() + ")", PAD, y, ancho);
                y += 15;
                barra(g, PAD, y, ancho, 6, (double) h.getExperiencia() / h.getXpSiguienteNivel(), Paleta.MAGIA);
                y += 13;
            }
        }

        int bonusTerreno = 0;
        if (u.getPosicion() != null) {
            Casilla c = partida.getTablero().getCasilla(u.getPosicion());
            bonusTerreno = c.getBonusDefensa();
        }
        String stats = "ATQ " + u.getAtaque() + "   DEF " + u.getDefensa() + (bonusTerreno > 0 ? "+" + bonusTerreno : "")
                + "   MOV " + u.getMovimiento() + "   ALC " + u.getAlcance();
        y = texto(g, stats, Paleta.MONO, Paleta.TEXTO, PAD, y, ancho);

        if (!u.getEfectos().isEmpty()) {
            List<String> efectos = new ArrayList<>();
            for (EfectoTemporal e : u.getEfectos()) {
                efectos.add(e.toString());
            }
            y = texto(g, "Efectos: " + String.join(", ", efectos), Paleta.PEQUENA, Paleta.MAGIA, PAD, y, ancho);
        }
        if (completa) {
            int i = 1;
            for (Habilidad h : u.getHabilidades()) {
                String estado;
                if (!h.esActivable()) {
                    estado = "pasiva";
                } else if (h.getEnfriamientoRestante() > 0) {
                    estado = "recarga " + h.getEnfriamientoRestante();
                } else {
                    estado = "lista · " + h.getCostePA() + " PA";
                }
                String cabecera = (h.esActivable() ? "[" + (i++) + "] " : "") + h.getNombre() + " (" + estado + ")";
                y = texto(g, cabecera, Paleta.PEQUENA_NEGRITA,
                        h.estaDisponible() || !h.esActivable() ? Paleta.ORO : Paleta.TEXTO_SUAVE, PAD, y, ancho);
                y = texto(g, h.getDescripcion(), Paleta.PEQUENA, Paleta.TEXTO_SUAVE, PAD + 8, y, ancho - 8);
            }
        }
        return y + 6;
    }

    // =================================================================== utilidades de dibujo

    /** Dibuja texto con ajuste de línea y devuelve la nueva coordenada y. */
    private static int texto(Graphics2D g, String texto, Font fuente, Color color, int x, int y, int ancho) {
        g.setFont(fuente);
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics();
        StringBuilder linea = new StringBuilder();
        int alto = fm.getHeight();
        for (String palabra : texto.split(" ")) {
            String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
            if (fm.stringWidth(prueba) > ancho && linea.length() > 0) {
                g.drawString(linea.toString(), x, y + fm.getAscent());
                y += alto;
                linea = new StringBuilder(palabra);
            } else {
                linea = new StringBuilder(prueba);
            }
        }
        if (linea.length() > 0) {
            g.drawString(linea.toString(), x, y + fm.getAscent());
            y += alto;
        }
        return y + 1;
    }

    private static void etiquetaBarra(Graphics2D g, String etiqueta, String valor, int x, int y, int ancho) {
        g.setFont(Paleta.PEQUENA_NEGRITA);
        g.setColor(Paleta.TEXTO_SUAVE);
        g.drawString(etiqueta, x, y + 11);
        g.setColor(Paleta.TEXTO);
        int w = g.getFontMetrics().stringWidth(valor);
        g.drawString(valor, x + ancho - w, y + 11);
    }

    private static void barra(Graphics2D g, int x, int y, int ancho, int alto, double ratio, Color color) {
        g.setColor(Paleta.FONDO);
        g.fillRoundRect(x, y, ancho, alto, alto, alto);
        g.setColor(color);
        g.fillRoundRect(x, y, (int) (ancho * Math.max(0, Math.min(1, ratio))), alto, alto, alto);
    }

    private void separador(Graphics2D g, int y, int ancho) {
        g.setColor(Paleta.BORDE);
        g.drawLine(PAD, y, PAD + ancho, y);
    }
}
