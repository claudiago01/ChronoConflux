package chronoconflux.vista;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Botón con el estilo visual del juego (redondeado, oscuro, borde de acento). */
public class BotonChrono extends JButton {
    private static final long serialVersionUID = 1L;

    private final Color acento;

    public BotonChrono(String texto) {
        this(texto, Paleta.ACENTO);
    }

    public BotonChrono(String texto, Color acento) {
        super(texto);
        this.acento = acento;
        setFont(Paleta.NEGRITA);
        setForeground(Paleta.TEXTO);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ButtonModel m = getModel();
        Color fondo = Paleta.PANEL_CLARO;
        Color borde = Paleta.conAlfa(acento, 150);
        if (!isEnabled()) {
            fondo = Paleta.PANEL;
            borde = Paleta.BORDE;
        } else if (m.isPressed()) {
            fondo = Paleta.mezclar(Paleta.PANEL_CLARO, acento, 0.45);
            borde = acento;
        } else if (m.isRollover()) {
            fondo = Paleta.mezclar(Paleta.PANEL_CLARO, acento, 0.22);
            borde = acento;
        }
        int w = getWidth();
        int h = getHeight();
        g2.setColor(fondo);
        g2.fillRoundRect(1, 1, w - 2, h - 2, 12, 12);
        g2.setColor(borde);
        g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);
        g2.dispose();
        setForeground(isEnabled() ? Paleta.TEXTO : Paleta.TEXTO_SUAVE.darker());
        super.paintComponent(g);
    }
}
