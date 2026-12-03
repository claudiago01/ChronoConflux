package chronoconflux;

import chronoconflux.control.ControladorAplicacion;
import chronoconflux.modelo.excepciones.ChronoException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.partida.Fase;
import chronoconflux.modelo.partida.Partida;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Unidad;
import chronoconflux.vista.PanelTablero;
import chronoconflux.vista.VentanaPrincipal;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JDialog;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Prueba de integración de la interfaz y generador de capturas para {@code docs/img/}.
 * Arranca el juego real y lo maneja como lo haría un jugador: pulsa botones, hace clic en las
 * tarjetas y en el tablero, despliega, combate y termina la primera misión. En cada pantalla
 * relevante guarda una imagen. No forma parte del juego.
 * <p>
 * Uso: {@code java -cp out;out-test chronoconflux.GeneradorCapturas docs/img}
 */
public final class GeneradorCapturas {

    private static final int TAM = PanelTablero.TAM;
    private static final int MARGEN = 22;

    private final ControladorAplicacion app = new ControladorAplicacion();
    private final File carpeta;
    private final List<Runnable> pasos = new ArrayList<>();
    private int paso;
    private int turnosAutomaticos;

    private GeneradorCapturas(File carpeta) {
        this.carpeta = carpeta;
    }

    public static void main(String[] args) {
        File destino = new File(args.length > 0 ? args[0] : "docs/img");
        if (!destino.isDirectory() && !destino.mkdirs()) {
            throw new IllegalStateException("No se pudo crear " + destino);
        }
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal.aplicarTema();
            new GeneradorCapturas(destino).ejecutar();
        });
    }

    private VentanaPrincipal v() {
        return app.getVentana();
    }

    private Partida partida() {
        return app.getControladorPartida().getPartida();
    }

    private void ejecutar() {
        app.iniciar();
        pasos.add(() -> capturar(v().getRootPane(), "01_menu_principal.png"));
        pasos.add(() -> pulsar(v(), "Instrucciones"));
        pasos.add(() -> capturar(v().getRootPane(), "02_instrucciones.png"));
        pasos.add(() -> pulsar(v(), "Volver al menú"));
        pasos.add(() -> pulsar(v(), "Seleccionar equipo"));
        pasos.add(() -> {
            // Neon-7, Vex y Titan-X (sinergia futurista) + Elysia en reserva
            for (String nombre : new String[]{"Neon-7", "Vex", "Titan-X", "Elysia"}) {
                clicTarjeta(nombre);
            }
        });
        pasos.add(() -> capturar(v().getRootPane(), "03_seleccion_equipo.png"));
        pasos.add(() -> pulsar(v(), "Confirmar equipo"));
        pasos.add(() -> pulsar(v(), "Iniciar partida")); // abre el diálogo modal de despliegue
        pasos.add(() -> {
            JDialog d = dialogoVisible();
            capturar(d.getRootPane(), "04_despliegue.png");
            pulsar(d, "¡Desplegar!");
        });
        pasos.add(() -> capturar(v().getRootPane(), "05_tablero_hud.png"));
        // Neon-7 (5,0) salta al vial de energía (2,1)
        pasos.add(() -> clicCasilla(new Coordenada(5, 0), false));
        pasos.add(() -> clicCasilla(new Coordenada(2, 1), false));
        pasos.add(() -> {
            JDialog d = dialogoVisible();
            if (d != null) {
                capturar(d.getRootPane(), "06_dialogo_premio.png");
                d.dispose();
            }
        });
        // Titan-X avanza, Vex se coloca en el bosque
        pasos.add(() -> clicCasilla(new Coordenada(6, 1), false));
        pasos.add(() -> clicCasilla(new Coordenada(4, 1), false));
        pasos.add(() -> {
            JDialog d = dialogoVisible();
            if (d != null) {
                d.dispose();
            }
        });
        pasos.add(() -> clicCasilla(new Coordenada(6, 0), false));
        pasos.add(() -> clicCasilla(new Coordenada(5, 2), false));
        pasos.add(() -> pulsar(v(), "Fin de turno"));
        pasos.add(this::esperarTurnoJugador);
        pasos.add(this::prepararHabilidadConVistaPrevia);
        pasos.add(() -> capturar(v().getRootPane(), "07_habilidad_area.png"));
        pasos.add(this::lanzarHabilidadOAtacar);
        pasos.add(() -> capturar(v().getRootPane(), "08_combate_en_curso.png"));
        pasos.add(this::jugarHastaElFinal);
        pasos.add(() -> {
            JDialog d = dialogoVisible();
            capturar(d.getRootPane(), "09_fin_de_mision.png");
            d.dispose();
        });
        pasos.add(() -> {
            JDialog d = dialogoVisible();
            if (d != null && d.getTitle().contains("Despliegue")) {
                capturar(d.getRootPane(), "10_despliegue_mision2.png");
                pulsar(d, "Volver al menú");
            } else if (d != null) {
                d.dispose();
            }
        });
        pasos.add(() -> pulsar(v(), "Tabla de clasificación"));
        pasos.add(() -> capturar(v().getRootPane(), "11_clasificacion.png"));
        pasos.add(() -> {
            System.out.println("Capturas generadas en " + carpeta.getAbsolutePath());
            System.exit(0);
        });
        siguiente(1500);
    }

    /** Programa el siguiente paso con un temporizador nuevo (sigue funcionando bajo diálogos modales). */
    private void siguiente(int retardo) {
        Timer t = new Timer(retardo, e -> {
            if (paso >= pasos.size()) {
                return;
            }
            Runnable r = pasos.get(paso++);
            siguiente(900);
            try {
                r.run();
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                System.exit(2);
            }
        });
        t.setRepeats(false);
        t.start();
    }

    // =================================================================== pasos compuestos

    private void esperarTurnoJugador() {
        if (!app.getControladorPartida().puedeInteractuar() && partida().enCurso()) {
            paso--; // repetir este paso
        }
    }

    private void prepararHabilidadConVistaPrevia() {
        Partida p = partida();
        for (Heroe h : p.getHeroesVivos()) {
            for (Habilidad hab : h.getHabilidades()) {
                if (hab.esActivable() && !hab.afectaAliados() && !p.casillasDeHabilidad(h, hab).isEmpty()) {
                    clicCasilla(h.getPosicion(), false);
                    pulsar(v(), hab.getNombre());
                    sobrevolar(p.casillasDeHabilidad(h, hab).get(0));
                    return;
                }
            }
        }
        // Si nadie tiene objetivo, se muestra el movimiento del primer héroe.
        clicCasilla(p.getHeroesVivos().get(0).getPosicion(), false);
    }

    private void lanzarHabilidadOAtacar() {
        Partida p = partida();
        for (Heroe h : p.getHeroesVivos()) {
            for (Habilidad hab : h.getHabilidades()) {
                if (hab.esActivable() && !hab.afectaAliados() && !p.casillasDeHabilidad(h, hab).isEmpty()) {
                    clicCasilla(h.getPosicion(), false);
                    pulsar(v(), hab.getNombre());
                    clicCasilla(p.casillasDeHabilidad(h, hab).get(0), false);
                    return;
                }
            }
        }
    }

    /** Juega de forma automática (mediante la API del modelo y el botón de fin de turno). */
    private void jugarHastaElFinal() {
        Partida p = partida();
        if (p == null || !p.enCurso()) {
            if (dialogoVisible() == null) {
                paso--;
            }
            return;
        }
        paso--; // este paso se repite hasta que termina la misión
        if (!app.getControladorPartida().puedeInteractuar() || p.getFase() != Fase.JUGADOR) {
            return;
        }
        if (++turnosAutomaticos > 30) {
            throw new IllegalStateException("La misión no terminó en 30 turnos");
        }
        for (Heroe h : p.getHeroesVivos()) {
            try {
                while (h.puedeActuar() && p.enCurso()) {
                    List<Unidad> objetivos = p.objetivosDeAtaque(h);
                    if (!objetivos.isEmpty()) {
                        p.atacar(h, objetivos.get(0));
                    } else if (!acercarse(p, h)) {
                        break;
                    }
                }
            } catch (ChronoException e) {
                System.out.println("Acción rechazada: " + e.getMessage());
            }
        }
        if (p.enCurso()) {
            pulsar(v(), "Fin de turno");
        }
    }

    private static boolean acercarse(Partida p, Heroe h) throws ChronoException {
        Coordenada mejor = null;
        int mejorDist = Integer.MAX_VALUE;
        for (Coordenada c : p.casillasDeMovimiento(h)) {
            for (Enemigo e : p.getEnemigosVivos()) {
                int d = c.distancia(e.getPosicion());
                if (d < mejorDist) {
                    mejorDist = d;
                    mejor = c;
                }
            }
        }
        int actual = Integer.MAX_VALUE;
        for (Enemigo e : p.getEnemigosVivos()) {
            actual = Math.min(actual, h.getPosicion().distancia(e.getPosicion()));
        }
        if (mejor == null || mejorDist >= actual) {
            return false;
        }
        p.moverUnidad(h, mejor);
        return true;
    }

    // =================================================================== utilidades de interfaz

    private void clicTarjeta(String nombre) {
        for (Component c : todos(v().getSeleccion())) {
            if (c.getClass().getName().endsWith("Tarjeta") && c.toString() != null) {
                // La tarjeta pinta el nombre; se identifica por el tooltip-less orden: probamos con el héroe asociado
                if (tarjetaDe(c, nombre)) {
                    MouseEvent ev = new MouseEvent(c, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, 10, 10, 1, false);
                    c.dispatchEvent(ev);
                    return;
                }
            }
        }
        throw new IllegalStateException("Tarjeta no encontrada: " + nombre);
    }

    private static boolean tarjetaDe(Component tarjeta, String nombre) {
        try {
            java.lang.reflect.Field f = tarjeta.getClass().getDeclaredField("heroe");
            f.setAccessible(true);
            return ((Heroe) f.get(tarjeta)).getNombre().startsWith(nombre);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private void clicCasilla(Coordenada c, boolean derecho) {
        PanelTablero t = v().getPanelPartida().getTablero();
        int x = MARGEN + c.getColumna() * TAM + TAM / 2;
        int y = MARGEN + c.getFila() * TAM + TAM / 2;
        int boton = derecho ? MouseEvent.BUTTON3 : MouseEvent.BUTTON1;
        int mod = derecho ? MouseEvent.BUTTON3_DOWN_MASK : MouseEvent.BUTTON1_DOWN_MASK;
        t.dispatchEvent(new MouseEvent(t, MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), mod, x, y, 1, false, boton));
    }

    private void sobrevolar(Coordenada c) {
        PanelTablero t = v().getPanelPartida().getTablero();
        int x = MARGEN + c.getColumna() * TAM + TAM / 2;
        int y = MARGEN + c.getFila() * TAM + TAM / 2;
        t.dispatchEvent(new MouseEvent(t, MouseEvent.MOUSE_MOVED, System.currentTimeMillis(), 0, x, y, 0, false));
    }

    private static void pulsar(Container raiz, String prefijo) {
        for (Component c : todos(raiz)) {
            if (c instanceof AbstractButton && c.isShowing() && ((AbstractButton) c).getText() != null
                    && ((AbstractButton) c).getText().startsWith(prefijo)) {
                ((AbstractButton) c).doClick();
                return;
            }
        }
        throw new IllegalStateException("Botón no encontrado: " + prefijo);
    }

    private static JDialog dialogoVisible() {
        for (Window w : Window.getWindows()) {
            if (w instanceof JDialog && w.isShowing()) {
                return (JDialog) w;
            }
        }
        return null;
    }

    private static List<Component> todos(Container raiz) {
        List<Component> lista = new ArrayList<>();
        for (Component c : raiz.getComponents()) {
            lista.add(c);
            if (c instanceof Container) {
                lista.addAll(todos((Container) c));
            }
        }
        return lista;
    }

    private void capturar(JRootPane raiz, String archivo) {
        BufferedImage img = new BufferedImage(raiz.getWidth(), raiz.getHeight(), BufferedImage.TYPE_INT_RGB);
        raiz.paint(img.createGraphics());
        try {
            ImageIO.write(img, "png", new File(carpeta, archivo));
            System.out.println("Captura: " + archivo);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
