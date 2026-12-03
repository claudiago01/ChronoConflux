package chronoconflux.app;

import chronoconflux.control.ControladorAplicacion;
import chronoconflux.vista.VentanaPrincipal;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada de ChronoConflux: Fractures of Eternity.
 * <p>
 * Uso: {@code java -cp out chronoconflux.app.Main} desde la raíz del proyecto
 * (o con {@code -Dchrono.home=<ruta>} si se ejecuta desde otra carpeta).
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal.aplicarTema();
            new ControladorAplicacion().iniciar();
        });
    }
}
