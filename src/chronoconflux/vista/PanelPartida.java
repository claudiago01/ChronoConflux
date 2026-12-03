package chronoconflux.vista;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;

/**
 * Pantalla de combate: tablero en el centro, HUD a la derecha y, abajo, el consejo actual,
 * la barra de acciones y el registro de eventos. Todos los atajos de teclado se registran
 * aquí y se traducen a {@link AccionJuego}.
 */
public class PanelPartida extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int MAX_LINEAS_REGISTRO = 200;

    private final PanelTablero tablero = new PanelTablero();
    private final PanelInfo info = new PanelInfo();
    private final JTextArea registro = new JTextArea(5, 40);
    private final JLabel consejo = new JLabel(" ");
    private final JLabel aviso = new JLabel(" ");
    private final Map<AccionJuego, BotonChrono> botones = new EnumMap<>(AccionJuego.class);
    private final Timer temporizadorAviso;
    private transient OyenteAcciones oyente;

    public PanelPartida() {
        super(new BorderLayout());
        setBackground(Paleta.FONDO);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(Paleta.FONDO);
        centro.add(tablero);
        add(centro, BorderLayout.CENTER);

        info.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Paleta.BORDE));
        add(info, BorderLayout.EAST);

        JPanel sur = new JPanel();
        sur.setLayout(new BoxLayout(sur, BoxLayout.Y_AXIS));
        sur.setBackground(Paleta.PANEL);
        sur.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Paleta.BORDE));

        JPanel lineaConsejo = new JPanel(new BorderLayout());
        lineaConsejo.setOpaque(false);
        lineaConsejo.setBorder(BorderFactory.createEmptyBorder(6, 12, 0, 12));
        consejo.setFont(Paleta.NEGRITA);
        consejo.setForeground(Paleta.ORO);
        aviso.setFont(Paleta.NEGRITA);
        aviso.setForeground(Paleta.PELIGRO);
        aviso.setHorizontalAlignment(JLabel.RIGHT);
        aviso.setPreferredSize(new Dimension(430, 20));
        lineaConsejo.add(consejo, BorderLayout.CENTER);
        lineaConsejo.add(aviso, BorderLayout.EAST);
        sur.add(lineaConsejo);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        barra.setOpaque(false);
        agregarBoton(barra, AccionJuego.MOVER, "Mover [M]", Paleta.ACENTO);
        agregarBoton(barra, AccionJuego.ATACAR, "Atacar [A]", Paleta.PELIGRO);
        agregarBoton(barra, AccionJuego.HABILIDAD_1, "Habilidad [1]", Paleta.MAGIA);
        agregarBoton(barra, AccionJuego.HABILIDAD_2, "Reliquia [2]", Paleta.MAGIA);
        agregarBoton(barra, AccionJuego.REFUERZO, "Refuerzo [R]", Paleta.EXITO);
        agregarBoton(barra, AccionJuego.SIGUIENTE, "Siguiente [N]", Paleta.ACENTO);
        agregarBoton(barra, AccionJuego.FIN_TURNO, "Fin de turno [Espacio]", Paleta.ORO);
        barra.add(Box.createHorizontalStrut(14));
        agregarBoton(barra, AccionJuego.GUARDAR, "Guardar [Ctrl+S]", Paleta.TEXTO_SUAVE);
        agregarBoton(barra, AccionJuego.MENU, "Menú", Paleta.TEXTO_SUAVE);
        sur.add(barra);

        registro.setEditable(false);
        registro.setFocusable(false);
        registro.setLineWrap(true);
        registro.setWrapStyleWord(true);
        registro.setBackground(Paleta.FONDO);
        registro.setForeground(Paleta.TEXTO_SUAVE);
        registro.setFont(Paleta.MONO);
        JScrollPane scroll = new JScrollPane(registro);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Paleta.BORDE));
        scroll.setPreferredSize(new Dimension(800, 96));
        sur.add(scroll);
        add(sur, BorderLayout.SOUTH);

        temporizadorAviso = new Timer(3500, e -> aviso.setText(" "));
        temporizadorAviso.setRepeats(false);
        registrarAtajos();
    }

    private void agregarBoton(JPanel barra, AccionJuego accion, String texto, Color acento) {
        BotonChrono b = new BotonChrono(texto, acento);
        b.setFocusable(false);
        b.addActionListener(e -> disparar(accion));
        botones.put(accion, b);
        barra.add(b);
    }

    private void registrarAtajos() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), AccionJuego.MOVER);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), AccionJuego.ATACAR);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_1, 0), AccionJuego.HABILIDAD_1);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_H, 0), AccionJuego.HABILIDAD_1);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_2, 0), AccionJuego.HABILIDAD_2);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), AccionJuego.REFUERZO);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_N, 0), AccionJuego.SIGUIENTE);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), AccionJuego.FIN_TURNO);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), AccionJuego.FIN_TURNO);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_S, java.awt.event.InputEvent.CTRL_DOWN_MASK), AccionJuego.GUARDAR);
        atajo(im, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), AccionJuego.CANCELAR);
    }

    private void atajo(InputMap im, KeyStroke tecla, AccionJuego accion) {
        String clave = accion.name() + tecla;
        im.put(tecla, clave);
        getActionMap().put(clave, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                BotonChrono b = botones.get(accion);
                if (b == null || b.isEnabled()) {
                    disparar(accion);
                }
            }
        });
    }

    private void disparar(AccionJuego accion) {
        if (oyente != null) {
            oyente.accion(accion);
        }
    }

    public void setOyente(OyenteAcciones oyente) {
        this.oyente = oyente;
    }

    public PanelTablero getTablero() {
        return tablero;
    }

    public PanelInfo getInfo() {
        return info;
    }

    public void habilitar(AccionJuego accion, boolean habilitado) {
        BotonChrono b = botones.get(accion);
        if (b != null && b.isEnabled() != habilitado) {
            b.setEnabled(habilitado);
        }
    }

    public void setTextoBoton(AccionJuego accion, String texto) {
        BotonChrono b = botones.get(accion);
        if (b != null && !b.getText().equals(texto)) {
            b.setText(texto);
        }
    }

    public void limpiarRegistro() {
        registro.setText("");
    }

    public void agregarRegistro(String linea) {
        registro.append(linea + "\n");
        if (registro.getLineCount() > MAX_LINEAS_REGISTRO) {
            try {
                int fin = registro.getLineEndOffset(registro.getLineCount() - MAX_LINEAS_REGISTRO);
                registro.replaceRange("", 0, fin);
            } catch (javax.swing.text.BadLocationException e) {
                registro.setText("");
            }
        }
        registro.setCaretPosition(registro.getDocument().getLength());
    }

    public void mostrarConsejo(String texto) {
        consejo.setText(texto == null || texto.isEmpty() ? " " : "Consejo: " + texto);
    }

    /** Mensaje breve en rojo que desaparece solo (acciones inválidas). */
    public void mostrarAviso(String texto) {
        aviso.setText(texto);
        temporizadorAviso.restart();
    }

    /** Diálogo de premio recogido, con un icono dibujado. */
    public void mostrarPremio(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "¡Premio temporal!", JOptionPane.INFORMATION_MESSAGE, iconoPremio());
    }

    private static ImageIcon iconoPremio() {
        BufferedImage img = new BufferedImage(56, 56, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Paleta.conAlfa(Paleta.ORO, 70));
        g.fillOval(2, 2, 52, 52);
        Polygon estrella = new Polygon();
        for (int i = 0; i < 10; i++) {
            double a = Math.PI / 5 * i - Math.PI / 2;
            double r = i % 2 == 0 ? 24 : 10;
            estrella.addPoint((int) (28 + Math.cos(a) * r), (int) (29 + Math.sin(a) * r));
        }
        g.setColor(Paleta.ORO);
        g.fillPolygon(estrella);
        g.setColor(Color.WHITE);
        g.drawPolygon(estrella);
        g.dispose();
        return new ImageIcon(img);
    }
}
