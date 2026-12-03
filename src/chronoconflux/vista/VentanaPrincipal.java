package chronoconflux.vista;

import chronoconflux.modelo.partida.Mision;
import chronoconflux.modelo.unidades.Heroe;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Ventana principal. Agrupa las pantallas en un {@link CardLayout} y ofrece diálogos
 * comunes (mensajes, confirmaciones, texto). No contiene lógica de juego.
 */
public class VentanaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    public static final String MENU = "menu";
    public static final String SELECCION = "seleccion";
    public static final String PARTIDA = "partida";
    public static final String INSTRUCCIONES = "instrucciones";
    public static final String CLASIFICACION = "clasificacion";

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedor = new JPanel(tarjetas);
    private final PanelMenu menu = new PanelMenu();
    private final PanelPartida partida = new PanelPartida();
    private final PanelInstrucciones instrucciones = new PanelInstrucciones();
    private final PanelClasificacion clasificacion = new PanelClasificacion();
    private PanelSeleccionEquipo seleccion;

    public VentanaPrincipal(PanelSeleccionEquipo seleccion) {
        super("ChronoConflux: Fractures of Eternity");
        this.seleccion = seleccion;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setIconImage(crearIcono());
        contenedor.add(menu, MENU);
        contenedor.add(seleccion, SELECCION);
        contenedor.add(partida, PARTIDA);
        contenedor.add(instrucciones, INSTRUCCIONES);
        contenedor.add(clasificacion, CLASIFICACION);
        setContentPane(contenedor);
        setMinimumSize(new Dimension(1180, 820));
        setSize(new Dimension(1240, 860));
        setLocationRelativeTo(null);
    }

    /** Aplica el tema oscuro a los diálogos estándar de Swing. Llamar antes de crear la ventana. */
    public static void aplicarTema() {
        UIManager.put("OptionPane.background", Paleta.PANEL);
        UIManager.put("Panel.background", Paleta.PANEL);
        UIManager.put("OptionPane.messageForeground", Paleta.TEXTO);
        UIManager.put("Label.foreground", Paleta.TEXTO);
        UIManager.put("CheckBox.foreground", Paleta.TEXTO);
        UIManager.put("ComboBox.background", Paleta.PANEL_CLARO);
        UIManager.put("ComboBox.foreground", Paleta.TEXTO);
        UIManager.put("ComboBox.selectionBackground", Paleta.BORDE);
        UIManager.put("ComboBox.selectionForeground", Paleta.TEXTO);
        UIManager.put("TextField.background", Paleta.PANEL_CLARO);
        UIManager.put("TextField.foreground", Paleta.TEXTO);
        UIManager.put("TextField.caretForeground", Paleta.ACENTO);
        UIManager.put("List.background", Paleta.PANEL_CLARO);
        UIManager.put("List.foreground", Paleta.TEXTO);
        UIManager.put("ScrollBar.background", Paleta.PANEL);
        UIManager.put("ScrollPane.background", Paleta.PANEL);
    }

    /** Al pulsar la X de la ventana se ejecuta la acción indicada (normalmente confirmar salida). */
    public void alCerrar(Runnable accion) {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                accion.run();
            }
        });
    }

    public void mostrar(String tarjeta) {
        tarjetas.show(contenedor, tarjeta);
        contenedor.requestFocusInWindow();
    }

    public PanelMenu getMenu() {
        return menu;
    }

    public PanelPartida getPanelPartida() {
        return partida;
    }

    public PanelInstrucciones getInstrucciones() {
        return instrucciones;
    }

    public PanelClasificacion getClasificacion() {
        return clasificacion;
    }

    public PanelSeleccionEquipo getSeleccion() {
        return seleccion;
    }

    // ------------------------------------------------------------------ diálogos

    public void informar(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public void error(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public boolean confirmar(String titulo, String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, titulo, JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public String pedirTexto(String titulo, String mensaje, String inicial) {
        Object r = JOptionPane.showInputDialog(this, mensaje, titulo, JOptionPane.QUESTION_MESSAGE, null, null, inicial);
        return r == null ? null : r.toString();
    }

    /** Lista desplegable para elegir un elemento (por ejemplo, un refuerzo). */
    public <T> T elegir(String titulo, String mensaje, List<T> opciones) {
        if (opciones.isEmpty()) {
            return null;
        }
        Object[] arr = opciones.toArray();
        Object r = JOptionPane.showInputDialog(this, mensaje, titulo, JOptionPane.QUESTION_MESSAGE, null, arr, arr[0]);
        if (r == null) {
            return null;
        }
        return opciones.get(java.util.Arrays.asList(arr).indexOf(r));
    }

    /** Muestra el diálogo de despliegue de una misión. */
    public List<Heroe> dialogoDespliegue(Mision mision, int numero, int total, List<Heroe> equipo, int energia, int maximo) {
        return new DialogoDespliegue(this, mision, numero, total, equipo, energia, maximo).mostrar();
    }

    private static BufferedImage crearIcono() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Paleta.FONDO);
        g.fillOval(2, 2, 60, 60);
        g.setStroke(new BasicStroke(4f));
        g.setColor(Paleta.ACENTO);
        g.drawOval(6, 6, 52, 52);
        g.setColor(Paleta.ORO);
        g.drawLine(32, 32, 32, 14);
        g.drawLine(32, 32, 46, 40);
        g.setColor(Paleta.MAGIA);
        g.drawLine(12, 50, 26, 36);
        g.dispose();
        return img;
    }
}
