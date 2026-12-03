package chronoconflux.persistencia;

import chronoconflux.modelo.excepciones.DatosInvalidosException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.habilidades.TipoHabilidad;
import chronoconflux.modelo.ia.TipoComportamiento;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Faccion;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Rol;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Lee los catálogos de texto (héroes, enemigos y reliquias). Formato: un registro por línea,
 * campos separados por {@code ;}; las líneas vacías y las que empiezan por {@code #} se ignoran.
 * Cualquier error de formato se informa con archivo y número de línea.
 */
public final class LectorCatalogo {

    private static final int CAMPOS_HEROE = 21;
    private static final int CAMPOS_ENEMIGO = 12;
    private static final int CAMPOS_RELIQUIA = 10;

    private LectorCatalogo() {
    }

    /** Registro leído: campos y número de línea original. */
    private static final class Registro {
        private final String[] campos;
        private final int linea;

        Registro(String[] campos, int linea) {
            this.campos = campos;
            this.linea = linea;
        }
    }

    /**
     * Formato de héroe (21 campos):
     * id;nombre;titulo;faccion;rol;vida;ataque;defensa;movimiento;alcance;coste;personalidad;
     * tipoHab;nombreHab;potencia;alcanceHab;radio;duracion;costePA;enfriamiento;descripcionHab
     */
    public static Repositorio<Heroe> cargarHeroes(Path archivo) throws DatosInvalidosException {
        Repositorio<Heroe> repo = new Repositorio<>();
        for (Registro r : leer(archivo, CAMPOS_HEROE)) {
            String[] c = r.campos;
            int n = r.linea;
            Habilidad hab = crearHabilidad(archivo, n, c[12], c[13], c[20], c[14], c[15], c[16], c[17], c[18], c[19]);
            try {
                Heroe h = new Heroe(c[0], c[1], c[2], c[11],
                        enumerado(Faccion.class, c[3], archivo, n), enumerado(Rol.class, c[4], archivo, n),
                        entero(c[5], archivo, n), entero(c[6], archivo, n), entero(c[7], archivo, n),
                        entero(c[8], archivo, n), entero(c[9], archivo, n), entero(c[10], archivo, n), hab);
                repo.agregar(h);
            } catch (IllegalArgumentException e) {
                throw new DatosInvalidosException(Rutas.mostrar(archivo), n, e.getMessage());
            }
        }
        return repo;
    }

    /**
     * Formato de enemigo (12 campos):
     * id;nombre;faccion;rol;vida;ataque;defensa;movimiento;alcance;comportamiento;xp;descripcion
     */
    public static Repositorio<Enemigo> cargarEnemigos(Path archivo) throws DatosInvalidosException {
        Repositorio<Enemigo> repo = new Repositorio<>();
        for (Registro r : leer(archivo, CAMPOS_ENEMIGO)) {
            String[] c = r.campos;
            int n = r.linea;
            try {
                Enemigo e = new Enemigo(c[0], c[1], c[11],
                        enumerado(Faccion.class, c[2], archivo, n), enumerado(Rol.class, c[3], archivo, n),
                        entero(c[4], archivo, n), entero(c[5], archivo, n), entero(c[6], archivo, n),
                        entero(c[7], archivo, n), entero(c[8], archivo, n),
                        enumerado(TipoComportamiento.class, c[9], archivo, n).crear(),
                        entero(c[10], archivo, n));
                repo.agregar(e);
            } catch (IllegalArgumentException e) {
                throw new DatosInvalidosException(Rutas.mostrar(archivo), n, e.getMessage());
            }
        }
        return repo;
    }

    /**
     * Formato de reliquia (10 campos, una por facción de héroes):
     * faccion;tipoHab;nombre;potencia;alcance;radio;duracion;costePA;enfriamiento;descripcion
     */
    public static Map<Faccion, Habilidad> cargarReliquias(Path archivo) throws DatosInvalidosException {
        Map<Faccion, Habilidad> mapa = new EnumMap<>(Faccion.class);
        for (Registro r : leer(archivo, CAMPOS_RELIQUIA)) {
            String[] c = r.campos;
            Faccion f = enumerado(Faccion.class, c[0], archivo, r.linea);
            if (f.isEnemiga()) {
                throw new DatosInvalidosException(Rutas.mostrar(archivo), r.linea,
                        "las reliquias pertenecen a facciones de héroes");
            }
            mapa.put(f, crearHabilidad(archivo, r.linea, c[1], c[2], c[9], c[3], c[4], c[5], c[6], c[7], c[8]));
        }
        return mapa;
    }

    private static Habilidad crearHabilidad(Path archivo, int linea, String tipo, String nombre, String desc,
                                            String potencia, String alcance, String radio, String duracion,
                                            String costePA, String enfriamiento) throws DatosInvalidosException {
        TipoHabilidad t = enumerado(TipoHabilidad.class, tipo, archivo, linea);
        try {
            return t.crear(nombre, desc, entero(potencia, archivo, linea), entero(alcance, archivo, linea),
                    entero(radio, archivo, linea), entero(duracion, archivo, linea),
                    entero(costePA, archivo, linea), entero(enfriamiento, archivo, linea));
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException(Rutas.mostrar(archivo), linea, e.getMessage());
        }
    }

    /** Lee el archivo y devuelve los registros, exigiendo exactamente {@code campos} campos. */
    private static List<Registro> leer(Path archivo, int campos) throws DatosInvalidosException {
        List<Registro> registros = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            int numero = 0;
            while ((linea = in.readLine()) != null) {
                numero++;
                String limpia = linea.replace("﻿", "").trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }
                String[] partes = limpia.split(";", -1);
                if (partes.length != campos) {
                    throw new DatosInvalidosException(Rutas.mostrar(archivo), numero,
                            "se esperaban " + campos + " campos y hay " + partes.length);
                }
                for (int i = 0; i < partes.length; i++) {
                    partes[i] = partes[i].trim();
                }
                registros.add(new Registro(partes, numero));
            }
        } catch (IOException e) {
            throw new DatosInvalidosException("No se pudo leer " + Rutas.mostrar(archivo) + ": " + e.getMessage(), e);
        }
        if (registros.isEmpty()) {
            throw new DatosInvalidosException(Rutas.mostrar(archivo), 0, "el archivo no contiene registros");
        }
        return registros;
    }

    static int entero(String texto, Path archivo, int linea) throws DatosInvalidosException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException(Rutas.mostrar(archivo), linea, "«" + texto + "» no es un número");
        }
    }

    /** Método genérico: convierte un texto en una constante de cualquier enumerado. */
    static <E extends Enum<E>> E enumerado(Class<E> tipo, String texto, Path archivo, int linea)
            throws DatosInvalidosException {
        try {
            return Enum.valueOf(tipo, texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException(Rutas.mostrar(archivo), linea,
                    "«" + texto + "» no es un valor válido de " + tipo.getSimpleName());
        }
    }
}
