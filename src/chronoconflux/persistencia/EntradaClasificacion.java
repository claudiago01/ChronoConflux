package chronoconflux.persistencia;

/**
 * Fila de la tabla de clasificación. Su orden natural es: más puntos primero; a igualdad,
 * más misiones completadas; después, nombre en orden alfabético.
 */
public class EntradaClasificacion implements Comparable<EntradaClasificacion> {

    private final String nombre;
    private final int puntos;
    private final int misiones;
    private final String fecha;

    public EntradaClasificacion(String nombre, int puntos, int misiones, String fecha) {
        String limpio = nombre == null ? "" : nombre.replace(";", ",").trim();
        this.nombre = limpio.isEmpty() ? "Anónimo" : limpio;
        this.puntos = puntos;
        this.misiones = misiones;
        this.fecha = fecha;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getMisiones() {
        return misiones;
    }

    public String getFecha() {
        return fecha;
    }

    @Override
    public int compareTo(EntradaClasificacion o) {
        if (puntos != o.puntos) {
            return Integer.compare(o.puntos, puntos);
        }
        if (misiones != o.misiones) {
            return Integer.compare(o.misiones, misiones);
        }
        return nombre.compareToIgnoreCase(o.nombre);
    }

    /** Línea de texto con el formato del archivo. */
    String aLinea() {
        return nombre + ";" + puntos + ";" + misiones + ";" + fecha;
    }
}
