package chronoconflux.vista;

import chronoconflux.modelo.partida.Mision;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Sinergias;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Diálogo modal previo a cada misión: presenta el escenario y permite elegir qué héroes
 * del equipo se despliegan sin superar la energía temporal. El resto queda en reserva.
 */
public class DialogoDespliegue extends JDialog {
    private static final long serialVersionUID = 1L;

    private final Map<JCheckBox, Heroe> casillas = new LinkedHashMap<>();
    private final JLabel estado = new JLabel();
    private final JLabel sinergias = new JLabel();
    private final BotonChrono desplegar = new BotonChrono("¡Desplegar!", Paleta.ORO);
    private final int energia;
    private final int maximo;
    private transient List<Heroe> resultado;

    public DialogoDespliegue(Window duena, Mision mision, int numero, int total, List<Heroe> equipo,
                             int energia, int maximo) {
        super(duena, "Misión " + numero + " de " + total + " — Despliegue", ModalityType.APPLICATION_MODAL);
        this.energia = energia;
        this.maximo = maximo;
        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBackground(Paleta.PANEL);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        JPanel cabecera = new JPanel();
        cabecera.setOpaque(false);
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Misión " + numero + ": " + mision.getNombre());
        titulo.setFont(Paleta.SUBTITULO);
        titulo.setForeground(Paleta.ORO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(titulo);
        JTextArea desc = new JTextArea(mision.getDescripcion() + "\n\nObjetivo: "
                + mision.getObjetivo().getDescripcion() + ".");
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setEditable(false);
        desc.setFocusable(false);
        desc.setOpaque(false);
        desc.setForeground(Paleta.TEXTO);
        desc.setFont(Paleta.NORMAL);
        desc.setColumns(46);
        desc.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(desc);
        JLabel instruccion = new JLabel("Elige qué héroes viajan a esta era (" + energia
                + " de energía temporal, máximo " + maximo + "):");
        instruccion.setForeground(Paleta.ACENTO);
        instruccion.setFont(Paleta.NEGRITA);
        instruccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        cabecera.add(instruccion);
        raiz.add(cabecera, BorderLayout.NORTH);

        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        int gastado = 0;
        for (Heroe h : equipo) {
            JCheckBox cb = new JCheckBox(h.getNombre() + "  —  " + h.getFaccion().getNombre() + ", "
                    + h.getRol().getNombre() + ", nivel " + h.getNivel() + "  —  coste " + h.getCosteEnergia());
            cb.setOpaque(false);
            cb.setForeground(Paleta.colorFaccion(h.getFaccion()));
            cb.setFont(Paleta.NEGRITA);
            cb.setFocusPainted(false);
            if (gastado + h.getCosteEnergia() <= energia && casillas.size() < maximo) {
                cb.setSelected(true);
                gastado += h.getCosteEnergia();
            }
            cb.addActionListener(e -> actualizar());
            casillas.put(cb, h);
            lista.add(cb);
        }
        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(lista, BorderLayout.NORTH);
        estado.setFont(Paleta.NEGRITA);
        sinergias.setFont(Paleta.PEQUENA);
        sinergias.setForeground(Paleta.EXITO);
        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        info.add(estado, BorderLayout.NORTH);
        info.add(sinergias, BorderLayout.CENTER);
        centro.add(info, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        BotonChrono cancelar = new BotonChrono("Volver al menú");
        cancelar.addActionListener(e -> {
            resultado = null;
            dispose();
        });
        desplegar.addActionListener(e -> {
            resultado = seleccionados();
            dispose();
        });
        pie.add(cancelar);
        pie.add(desplegar);
        raiz.add(pie, BorderLayout.SOUTH);

        setContentPane(raiz);
        actualizar();
        pack();
        setResizable(false);
        setLocationRelativeTo(duena);
        getRootPane().setDefaultButton(desplegar);
    }

    /** Muestra el diálogo y devuelve los héroes elegidos, o {@code null} si se canceló. */
    public List<Heroe> mostrar() {
        setVisible(true);
        return resultado;
    }

    private List<Heroe> seleccionados() {
        List<Heroe> lista = new ArrayList<>();
        for (Map.Entry<JCheckBox, Heroe> e : casillas.entrySet()) {
            if (e.getKey().isSelected()) {
                lista.add(e.getValue());
            }
        }
        return lista;
    }

    private void actualizar() {
        List<Heroe> sel = seleccionados();
        int coste = 0;
        for (Heroe h : sel) {
            coste += h.getCosteEnergia();
        }
        boolean valido = !sel.isEmpty() && coste <= energia && sel.size() <= maximo;
        estado.setText("Energía: " + coste + " / " + energia + "   ·   Héroes: " + sel.size()
                + (coste > energia ? "   (¡energía insuficiente!)" : "")
                + (sel.size() > maximo ? "   (demasiados héroes)" : "")
                + "   ·   Sobrante para refuerzos: " + Math.max(0, energia - coste));
        estado.setForeground(valido ? Paleta.TEXTO : Paleta.PELIGRO);
        List<String> s = Sinergias.describirActivas(sel);
        sinergias.setText(s.isEmpty() ? "Sin sinergias activas." : "<html>• " + String.join("<br>• ", s) + "</html>");
        desplegar.setEnabled(valido);
    }
}
