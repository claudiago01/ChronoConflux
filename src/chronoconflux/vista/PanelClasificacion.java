package chronoconflux.vista;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Tabla de clasificación. Recibe las filas ya preparadas por el controlador, de modo que
 * la vista no depende del paquete de persistencia.
 */
public class PanelClasificacion extends JPanel {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"#", "Conductor", "Puntos", "Misiones", "Fecha"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final BotonChrono volver = new BotonChrono("Volver al menú");

    public PanelClasificacion() {
        super(new BorderLayout(10, 10));
        setBackground(Paleta.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 120, 16, 120));
        JLabel titulo = new JLabel("Tabla de clasificación");
        titulo.setFont(Paleta.SUBTITULO.deriveFont(28f));
        titulo.setForeground(Paleta.ORO);
        add(titulo, BorderLayout.NORTH);

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setFont(Paleta.NORMAL);
        tabla.setBackground(Paleta.PANEL);
        tabla.setForeground(Paleta.TEXTO);
        tabla.setGridColor(Paleta.BORDE);
        tabla.setSelectionBackground(Paleta.PANEL_CLARO);
        tabla.setSelectionForeground(Paleta.ORO);
        tabla.getTableHeader().setBackground(Paleta.PANEL_CLARO);
        tabla.getTableHeader().setForeground(Paleta.ACENTO);
        tabla.getTableHeader().setFont(Paleta.NEGRITA);
        tabla.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(JLabel.CENTER);
        for (int i : new int[]{0, 2, 3, 4}) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(centrado);
        }
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        JScrollPane sp = new JScrollPane(tabla);
        sp.getViewport().setBackground(Paleta.PANEL);
        sp.setBorder(BorderFactory.createLineBorder(Paleta.BORDE));
        add(sp, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        pie.add(volver);
        add(pie, BorderLayout.SOUTH);
    }

    public void setAlVolver(Runnable accion) {
        volver.addActionListener(e -> accion.run());
    }

    /** Sustituye las filas: cada una es {nombre, puntos, misiones, fecha}. */
    public void mostrar(List<String[]> filas) {
        modelo.setRowCount(0);
        int pos = 1;
        for (String[] f : filas) {
            modelo.addRow(new Object[]{pos++, f[0], f[1], f[2], f[3]});
        }
        if (filas.isEmpty()) {
            modelo.addRow(new Object[]{"-", "Todavía no hay partidas registradas", "", "", ""});
        }
    }
}
