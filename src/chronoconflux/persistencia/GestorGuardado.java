package chronoconflux.persistencia;

import chronoconflux.modelo.excepciones.PersistenciaException;
import chronoconflux.modelo.partida.Campana;

import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Guarda y carga la campaña completa (incluida la misión en curso) mediante la serialización
 * estándar del JDK. Se escribe primero en un archivo temporal para no corromper la partida
 * guardada anterior si algo falla a mitad.
 */
public final class GestorGuardado {

    private GestorGuardado() {
    }

    public static void guardar(Campana campana, Path archivo) throws PersistenciaException {
        try {
            Files.createDirectories(archivo.toAbsolutePath().getParent());
            Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temporal))) {
                out.writeObject(campana);
            }
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar la partida: " + e.getMessage(), e);
        }
    }

    public static Campana cargar(Path archivo) throws PersistenciaException {
        if (!Files.isRegularFile(archivo)) {
            throw new PersistenciaException("No hay ninguna partida guardada");
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object leido = in.readObject();
            if (!(leido instanceof Campana)) {
                throw new PersistenciaException("El archivo no contiene una campaña de ChronoConflux");
            }
            return (Campana) leido;
        } catch (InvalidClassException e) {
            throw new PersistenciaException("La partida guardada pertenece a otra versión del juego", e);
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("No se pudo cargar la partida: " + e.getMessage(), e);
        }
    }

    public static boolean existe(Path archivo) {
        return Files.isRegularFile(archivo);
    }

    /** Borra la partida guardada (al terminar una campaña). */
    public static void borrar(Path archivo) {
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException e) {
            // No es crítico: la partida terminada simplemente seguirá en disco.
        }
    }
}
