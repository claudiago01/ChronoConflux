package chronoconflux.vista;

import javax.swing.BorderFactory;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Instrucciones del juego (controles, reglas y leyenda), accesibles desde el menú principal. */
public class PanelInstrucciones extends JPanel {
    private static final long serialVersionUID = 1L;

    private final BotonChrono volver = new BotonChrono("Volver al menú");

    public PanelInstrucciones() {
        super(new BorderLayout(10, 10));
        setBackground(Paleta.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 40, 16, 40));
        JLabel titulo = new JLabel("Instrucciones");
        titulo.setFont(Paleta.SUBTITULO.deriveFont(28f));
        titulo.setForeground(Paleta.ACENTO);
        add(titulo, BorderLayout.NORTH);

        JEditorPane texto = new JEditorPane("text/html", html());
        texto.setEditable(false);
        texto.setBackground(Paleta.PANEL);
        texto.setCaretPosition(0);
        JScrollPane sp = new JScrollPane(texto);
        sp.setBorder(BorderFactory.createLineBorder(Paleta.BORDE));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        pie.add(volver);
        add(pie, BorderLayout.SOUTH);
    }

    public void setAlVolver(Runnable accion) {
        volver.addActionListener(e -> accion.run());
    }

    private static String html() {
        return "<html><body style='font-family:sans-serif;font-size:12px;color:#e2e5f2;background:#161828;padding:10px 18px'>"
                + "<h2 style='color:#ffc846'>Objetivo</h2>"
                + "<p>Oblivion Core devora realidades. Como Conductor Temporal, recluta entre 3 y 5 héroes de cuatro "
                + "eras (Antiguo, Medieval, Futurista y Místico) y supera las misiones de la campaña. Cada misión se "
                + "gana eliminando a todos los enemigos <b>o</b> cumpliendo su objetivo (capturar el Núcleo, sobrevivir "
                + "varias rondas...). Se pierde si caen todos los héroes desplegados.</p>"
                + "<h2 style='color:#ffc846'>Controles</h2>"
                + "<table cellpadding='4' style='color:#e2e5f2;font-size:12px'>"
                + fila("Clic izquierdo en un héroe", "Seleccionarlo (muestra su movimiento en azul y objetivos en rojo)")
                + fila("Clic en casilla azul", "Mover al héroe seleccionado (1 PA)")
                + fila("Clic en enemigo rojo", "Atacar (1 PA)")
                + fila("1 / H · 2", "Preparar la habilidad principal · la habilidad de reliquia; luego clic en casilla violeta")
                + fila("M · A", "Modo mover · modo atacar")
                + fila("N", "Seleccionar el siguiente héroe con PA")
                + fila("R", "Desplegar un refuerzo de la reserva (cuesta energía temporal)")
                + fila("Espacio / Intro", "Terminar el turno")
                + fila("Clic derecho / Esc", "Cancelar la acción o deseleccionar")
                + fila("Ctrl+S", "Guardar la partida (solo en tu turno)")
                + fila("Pasar el ratón", "Inspeccionar una unidad y ver el daño previsto")
                + "</table>"
                + "<h2 style='color:#ffc846'>Reglas</h2><ul>"
                + "<li><b>Puntos de acción:</b> cada unidad tiene 2 PA por turno. Moverse y atacar cuestan 1 PA; "
                + "las habilidades, 1 o 2 PA y tienen tiempo de recarga.</li>"
                + "<li><b>Movimiento:</b> los héroes saltan a cualquier casilla libre a una distancia (en casillas) "
                + "igual o menor que su movimiento. Una casilla, una unidad. Muros y ríos no se pueden ocupar.</li>"
                + "<li><b>Daño:</b> ataque − (defensa + bonus de terreno), mínimo 1. Bosque +1 y ruinas +2 de defensa.</li>"
                + "<li><b>Sinergias de facción:</b> 2 héroes de la misma facción activan el nivel 1 y 3 el nivel 2. "
                + "Antiguo: regeneración · Medieval: +defensa · Futurista: +8/15 % daño · Místico: +15/30 % potencia.</li>"
                + "<li><b>Energía temporal:</b> limita los héroes desplegados (10 al principio, +2 por misión superada). "
                + "La sobrante permite pedir refuerzos durante la misión.</li>"
                + "<li><b>Progresión:</b> los héroes ganan experiencia al derrotar enemigos (y 5 XP por habilidad) y "
                + "suben de nivel (+vida, +ataque, +defensa). Entre misiones se curan por completo.</li></ul>"
                + "<h2 style='color:#ffc846'>Peligros</h2><ul>"
                + "<li><b style='color:#aad2ff'>Tormenta temporal:</b> 6 de daño al final de cada ronda a quien esté dentro.</li>"
                + "<li><b style='color:#c070ff'>Grieta de realidad:</b> inmoviliza un turno a quien entra (puede seguir atacando).</li>"
                + "<li><b style='color:#ffd23c'>Zona de energía inestable:</b> −30 % de ataque mientras se permanezca en ella.</li></ul>"
                + "<h2 style='color:#ffc846'>Premios</h2><ul>"
                + "<li><b style='color:#78f0ff'>Fragmento de Realidad</b> (rombo): mejora permanente de vida, ataque o defensa.</li>"
                + "<li><b style='color:#5aff96'>Vial de Energía Temporal</b> (frasco): +4 de energía para refuerzos.</li>"
                + "<li><b style='color:#ffc846'>Reliquia de Facción</b> (estrella): enseña una habilidad nueva propia de la facción.</li></ul>"
                + "<h2 style='color:#ffc846'>Leyenda de figuras</h2>"
                + "<p>Cuadrado = tanque · Círculo = daño · Rombo = soporte · Hexágono = control. El color indica la "
                + "facción; los enemigos tienen contorno rojo con púas. La barra superior es la vida.</p>"
                + "</body></html>";
    }

    private static String fila(String tecla, String accion) {
        return "<tr><td style='color:#00e5ff'><b>" + tecla + "</b></td><td>" + accion + "</td></tr>";
    }
}
