package chronoconflux.persistencia;

import chronoconflux.modelo.excepciones.PersistenciaException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tabla de clasificación persistida en texto plano ({@code nombre;puntos;misiones;fecha}).
 * Se mantiene ordenada con {@link Collections#sort(List)} y limitada a {@link #MAXIMO} entradas.
 */
public class TablaClasificacion {

    public static final int MAXIMO = 10;

    private final Path archivo;
    private final List<EntradaClasificacion> entradas = new ArrayList<>();

    public TablaClasificacion(Path archivo) {
        this.archivo = archivo;
    }

    /** Lee el archivo; las líneas corruptas se ignoran para no perder el resto. */
    public void cargar() throws PersistenciaException {
        entradas.clear();
        if (!Files.isRegularFile(archivo)) {
            return;
        }
        try {
            for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
                String[] p = linea.split(";");
                if (p.length != 4) {
                    continue;
                }
                try {
                    entradas.add(new EntradaClasificacion(p[0], Integer.parseInt(p[1].trim()),
                            Integer.parseInt(p[2].trim()), p[3].trim()));
                } catch (NumberFormatException e) {
                    // Línea corrupta: se descarta.
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer la clasificación", e);
        }
        ordenarYRecortar();
    }

    public void guardar() throws PersistenciaException {
        List<String> lineas = new ArrayList<>();
        for (EntradaClasificacion e : entradas) {
            lineas.add(e.aLinea());
        }
        try {
            Files.createDirectories(archivo.toAbsolutePath().getParent());
            Files.write(archivo, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar la clasificación", e);
        }
    }

    /**
     * Inserta una entrada y reordena.
     *
     * @return posición (1..MAXIMO) en la que quedó, o -1 si no entra en la tabla
     */
    public int agregar(EntradaClasificacion entrada) {
        entradas.add(entrada);
        ordenarYRecortar();
        int pos = entradas.indexOf(entrada);
        return pos >= 0 ? pos + 1 : -1;
    }

    public List<EntradaClasificacion> getEntradas() {
        return Collections.unmodifiableList(entradas);
    }

    private void ordenarYRecortar() {
        Collections.sort(entradas);
        while (entradas.size() > MAXIMO) {
            entradas.remove(entradas.size() - 1);
        }
    }
}
