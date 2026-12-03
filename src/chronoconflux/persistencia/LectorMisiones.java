package chronoconflux.persistencia;

import chronoconflux.modelo.excepciones.DatosInvalidosException;
import chronoconflux.modelo.excepciones.MovimientoInvalidoException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.objetivos.CapturarPosicion;
import chronoconflux.modelo.objetivos.EliminarEnemigos;
import chronoconflux.modelo.objetivos.ObjetivoMision;
import chronoconflux.modelo.objetivos.SobrevivirRondas;
import chronoconflux.modelo.partida.Mision;
import chronoconflux.modelo.peligros.GrietaRealidad;
import chronoconflux.modelo.peligros.Peligro;
import chronoconflux.modelo.peligros.TormentaTemporal;
import chronoconflux.modelo.peligros.ZonaInestable;
import chronoconflux.modelo.premios.FragmentoRealidad;
import chronoconflux.modelo.premios.Premio;
import chronoconflux.modelo.premios.ReliquiaFaccion;
import chronoconflux.modelo.premios.VialEnergia;
import chronoconflux.modelo.tablero.Casilla;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.tablero.Tablero;
import chronoconflux.modelo.tablero.Terreno;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Estadistica;
import chronoconflux.modelo.unidades.Faccion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Construye una {@link Mision} a partir de un archivo de texto. Los mapas son fijos: se leen
 * del archivo y son idénticos en cada partida (no hay generación procedural).
 * <pre>
 * nombre=...   descripcion=...   consejo=... (varios, se muestran ronda a ronda)
 * objetivo=ELIMINAR | SOBREVIVIR;rondas | CAPTURAR;fila;columna;rondas
 * enemigo=ID;fila;columna
 * premio=FRAGMENTO;ESTADISTICA;fila;columna | VIAL;fila;columna | RELIQUIA;fila;columna
 * mapa=   (seguido de 8 filas de 8 símbolos)
 * </pre>
 * Símbolos: terrenos ({@code . B R M A}), {@code H} despliegue de héroes,
 * {@code T} tormenta temporal, {@code G} grieta de realidad, {@code Z} zona inestable.
 */
public final class LectorMisiones {

    private LectorMisiones() {
    }

    /** Definición pendiente de procesar (enemigo o premio) con su línea de origen. */
    private static final class Definicion {
        private final String[] partes;
        private final int linea;

        Definicion(String valor, int linea) {
            this.partes = valor.split(";");
            for (int i = 0; i < partes.length; i++) {
                partes[i] = partes[i].trim();
            }
            this.linea = linea;
        }
    }

    public static Mision cargar(Path archivo, int numero, Repositorio<Enemigo> catalogoEnemigos,
                                Map<Faccion, Habilidad> reliquias) throws DatosInvalidosException {
        List<String> lineas;
        try {
            lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DatosInvalidosException("No se pudo leer " + Rutas.mostrar(archivo) + ": " + e.getMessage(), e);
        }
        String nombreArchivo = Rutas.mostrar(archivo);
        String nombre = "Misión " + numero;
        String descripcion = "";
        ObjetivoMision objetivo = new EliminarEnemigos();
        List<String> consejos = new ArrayList<>();
        List<Definicion> defEnemigos = new ArrayList<>();
        List<Definicion> defPremios = new ArrayList<>();
        List<String> filasMapa = new ArrayList<>();
        int lineaMapa = 0;
        boolean leyendoMapa = false;

        for (int i = 0; i < lineas.size(); i++) {
            int num = i + 1;
            String l = lineas.get(i).replace("﻿", "").trim();
            if (l.isEmpty() || l.startsWith("#")) {
                continue;
            }
            if (leyendoMapa) {
                filasMapa.add(l.replace(" ", ""));
                continue;
            }
            int igual = l.indexOf('=');
            if (igual < 0) {
                throw new DatosInvalidosException(nombreArchivo, num, "se esperaba clave=valor");
            }
            String clave = l.substring(0, igual).trim().toLowerCase();
            String valor = l.substring(igual + 1).trim();
            switch (clave) {
                case "nombre":
                    nombre = valor;
                    break;
                case "descripcion":
                    descripcion = valor;
                    break;
                case "consejo":
                    consejos.add(valor);
                    break;
                case "objetivo":
                    objetivo = leerObjetivo(valor, archivo, num);
                    break;
                case "enemigo":
                    defEnemigos.add(new Definicion(valor, num));
                    break;
                case "premio":
                    defPremios.add(new Definicion(valor, num));
                    break;
                case "mapa":
                    leyendoMapa = true;
                    lineaMapa = num;
                    break;
                default:
                    throw new DatosInvalidosException(nombreArchivo, num, "clave desconocida «" + clave + "»");
            }
        }

        Tablero tablero = construirTablero(filasMapa, nombreArchivo, lineaMapa);
        if (objetivo instanceof CapturarPosicion) {
            Coordenada p = ((CapturarPosicion) objetivo).getPosicion();
            if (!tablero.dentro(p) || !tablero.getCasilla(p).esTransitable()) {
                throw new DatosInvalidosException(nombreArchivo, 0, "el punto a capturar no es válido");
            }
        }
        List<Enemigo> enemigos = colocarEnemigos(defEnemigos, tablero, catalogoEnemigos, archivo);
        colocarPremios(defPremios, tablero, reliquias, archivo);
        return new Mision(numero, nombre, descripcion, tablero, objetivo, enemigos, consejos);
    }

    private static List<Enemigo> colocarEnemigos(List<Definicion> defs, Tablero tablero,
                                                 Repositorio<Enemigo> catalogo, Path archivo)
            throws DatosInvalidosException {
        String nombreArchivo = Rutas.mostrar(archivo);
        List<Enemigo> enemigos = new ArrayList<>();
        int contador = 0;
        for (Definicion d : defs) {
            if (d.partes.length != 3) {
                throw new DatosInvalidosException(nombreArchivo, d.linea, "formato: enemigo=ID;fila;columna");
            }
            Enemigo plantilla = catalogo.buscar(d.partes[0]).orElse(null);
            if (plantilla == null) {
                throw new DatosInvalidosException(nombreArchivo, d.linea, "enemigo desconocido «" + d.partes[0] + "»");
            }
            contador++;
            Enemigo e = new Enemigo(plantilla, plantilla.getId() + "-" + contador);
            Coordenada pos = coordenada(d.partes[1], d.partes[2], tablero, archivo, d.linea);
            try {
                tablero.colocar(e, pos);
            } catch (MovimientoInvalidoException ex) {
                throw new DatosInvalidosException(nombreArchivo, d.linea, ex.getMessage());
            }
            e.setPuntoGuardia(pos);
            enemigos.add(e);
        }
        if (enemigos.isEmpty()) {
            throw new DatosInvalidosException(nombreArchivo, 0, "la misión no tiene enemigos");
        }
        return enemigos;
    }

    private static void colocarPremios(List<Definicion> defs, Tablero tablero, Map<Faccion, Habilidad> reliquias,
                                       Path archivo) throws DatosInvalidosException {
        String nombreArchivo = Rutas.mostrar(archivo);
        for (Definicion d : defs) {
            String[] p = d.partes;
            String tipo = p[0].toUpperCase();
            Premio premio;
            int base;
            if ("FRAGMENTO".equals(tipo) && p.length == 4) {
                premio = new FragmentoRealidad(LectorCatalogo.enumerado(Estadistica.class, p[1], archivo, d.linea));
                base = 2;
            } else if ("VIAL".equals(tipo) && p.length == 3) {
                premio = new VialEnergia();
                base = 1;
            } else if ("RELIQUIA".equals(tipo) && p.length == 3) {
                premio = new ReliquiaFaccion(reliquias);
                base = 1;
            } else {
                throw new DatosInvalidosException(nombreArchivo, d.linea, "premio no válido «" + String.join(";", p) + "»");
            }
            Casilla c = tablero.getCasilla(coordenada(p[base], p[base + 1], tablero, archivo, d.linea));
            if (!c.estaLibre() || c.getPremio() != null) {
                throw new DatosInvalidosException(nombreArchivo, d.linea, "la casilla del premio no está disponible");
            }
            c.setPremio(premio);
        }
    }

    private static ObjetivoMision leerObjetivo(String valor, Path archivo, int num) throws DatosInvalidosException {
        String nombreArchivo = Rutas.mostrar(archivo);
        String[] p = valor.split(";");
        try {
            switch (p[0].trim().toUpperCase()) {
                case "ELIMINAR":
                    return new EliminarEnemigos();
                case "SOBREVIVIR":
                    if (p.length != 2) {
                        throw new DatosInvalidosException(nombreArchivo, num, "formato: SOBREVIVIR;rondas");
                    }
                    return new SobrevivirRondas(LectorCatalogo.entero(p[1], archivo, num));
                case "CAPTURAR":
                    if (p.length != 4) {
                        throw new DatosInvalidosException(nombreArchivo, num, "formato: CAPTURAR;fila;columna;rondas");
                    }
                    return new CapturarPosicion(new Coordenada(LectorCatalogo.entero(p[1], archivo, num),
                            LectorCatalogo.entero(p[2], archivo, num)), LectorCatalogo.entero(p[3], archivo, num));
                default:
                    throw new DatosInvalidosException(nombreArchivo, num, "objetivo desconocido «" + p[0] + "»");
            }
        } catch (IllegalArgumentException e) {
            throw new DatosInvalidosException(nombreArchivo, num, e.getMessage());
        }
    }

    private static Tablero construirTablero(List<String> filas, String nombreArchivo, int lineaMapa)
            throws DatosInvalidosException {
        int n = Tablero.TAMANO;
        if (filas.size() != n) {
            throw new DatosInvalidosException(nombreArchivo, lineaMapa, "el mapa debe tener " + n + " filas");
        }
        Terreno[][] terrenos = new Terreno[n][n];
        char[][] simbolos = new char[n][n];
        for (int f = 0; f < n; f++) {
            String fila = filas.get(f);
            if (fila.length() != n) {
                throw new DatosInvalidosException(nombreArchivo, lineaMapa + f + 1,
                        "cada fila debe tener " + n + " símbolos");
            }
            for (int c = 0; c < n; c++) {
                char s = fila.charAt(c);
                simbolos[f][c] = s;
                Terreno t = Terreno.desdeSimbolo(s);
                if (t == null) {
                    if ("HTGZ".indexOf(s) < 0) {
                        throw new DatosInvalidosException(nombreArchivo, lineaMapa + f + 1,
                                "símbolo desconocido '" + s + "'");
                    }
                    t = Terreno.LLANURA;
                }
                terrenos[f][c] = t;
            }
        }
        Tablero tablero = new Tablero(terrenos);
        int despliegue = 0;
        for (int f = 0; f < n; f++) {
            for (int c = 0; c < n; c++) {
                Casilla casilla = tablero.getCasilla(f, c);
                Peligro peligro = null;
                switch (simbolos[f][c]) {
                    case 'H':
                        casilla.setZonaDespliegue(true);
                        despliegue++;
                        break;
                    case 'T':
                        peligro = new TormentaTemporal();
                        break;
                    case 'G':
                        peligro = new GrietaRealidad();
                        break;
                    case 'Z':
                        peligro = new ZonaInestable();
                        break;
                    default:
                        break;
                }
                casilla.setPeligro(peligro);
            }
        }
        if (despliegue == 0) {
            throw new DatosInvalidosException(nombreArchivo, lineaMapa, "el mapa no tiene zona de despliegue (H)");
        }
        return tablero;
    }

    private static Coordenada coordenada(String f, String c, Tablero t, Path archivo, int num)
            throws DatosInvalidosException {
        Coordenada coord = new Coordenada(LectorCatalogo.entero(f, archivo, num), LectorCatalogo.entero(c, archivo, num));
        if (!t.dentro(coord)) {
            throw new DatosInvalidosException(Rutas.mostrar(archivo), num, "coordenada fuera del tablero " + coord);
        }
        return coord;
    }
}
