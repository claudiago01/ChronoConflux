package chronoconflux.persistencia;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Ubicación de los archivos de datos y de guardado. Busca la carpeta {@code data/} en el
 * directorio de trabajo, en la propiedad {@code chrono.home} o junto a las clases compiladas,
 * para que el juego funcione igual desde el IDE, desde la consola o desde el JAR.
 */
public final class Rutas {

    private static Path base;

    private Rutas() {
    }

    /** Carpeta raíz del proyecto (la que contiene {@code data/}). */
    public static synchronized Path base() {
        if (base == null) {
            base = localizarBase();
        }
        return base;
    }

    /** Permite fijar la raíz explícitamente (pruebas). */
    public static synchronized void establecerBase(Path nuevaBase) {
        base = nuevaBase;
    }

    private static Path localizarBase() {
        String propiedad = System.getProperty("chrono.home");
        if (propiedad != null && Files.isDirectory(Paths.get(propiedad, "data"))) {
            return Paths.get(propiedad).toAbsolutePath();
        }
        Path actual = Paths.get("").toAbsolutePath();
        if (Files.isDirectory(actual.resolve("data"))) {
            return actual;
        }
        try {
            Path codigo = Paths.get(Rutas.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path p = codigo.toFile().isFile() ? codigo.getParent() : codigo;
            for (int i = 0; i < 3 && p != null; i++) {
                if (Files.isDirectory(p.resolve("data"))) {
                    return p;
                }
                p = p.getParent();
            }
        } catch (URISyntaxException | SecurityException | NullPointerException e) {
            // Se usa el directorio actual como último recurso.
        }
        return actual;
    }

    public static Path datos() {
        return base().resolve("data");
    }

    public static Path heroes() {
        return datos().resolve("heroes.txt");
    }

    public static Path enemigos() {
        return datos().resolve("enemigos.txt");
    }

    public static Path reliquias() {
        return datos().resolve("reliquias.txt");
    }

    public static Path mision(int numero) {
        return datos().resolve("misiones").resolve("mision" + numero + ".txt");
    }

    /** Número de misiones consecutivas disponibles (mision1.txt, mision2.txt...). */
    public static int contarMisiones() {
        int n = 0;
        while (Files.isRegularFile(mision(n + 1))) {
            n++;
        }
        return n;
    }

    public static Path carpetaGuardado() {
        return base().resolve("saves");
    }

    public static Path partidaGuardada() {
        return carpetaGuardado().resolve("partida.sav");
    }

    public static Path clasificacion() {
        return carpetaGuardado().resolve("clasificacion.txt");
    }

    /** Ruta legible (relativa a la raíz) para mensajes de error. */
    public static String mostrar(Path p) {
        try {
            return base().relativize(p.toAbsolutePath()).toString().replace(File.separatorChar, '/');
        } catch (IllegalArgumentException e) {
            return p.toString();
        }
    }
}
