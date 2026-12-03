package chronoconflux;

import chronoconflux.modelo.excepciones.AccionInvalidaException;
import chronoconflux.modelo.excepciones.ChronoException;
import chronoconflux.modelo.excepciones.DatosInvalidosException;
import chronoconflux.modelo.excepciones.DespliegueException;
import chronoconflux.modelo.excepciones.HabilidadNoDisponibleException;
import chronoconflux.modelo.excepciones.MovimientoInvalidoException;
import chronoconflux.modelo.excepciones.ObjetivoInvalidoException;
import chronoconflux.modelo.excepciones.PuntosAccionInsuficientesException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.habilidades.TipoHabilidad;
import chronoconflux.modelo.ia.MantenerDistancia;
import chronoconflux.modelo.ia.Perseguir;
import chronoconflux.modelo.objetivos.CapturarPosicion;
import chronoconflux.modelo.objetivos.EliminarEnemigos;
import chronoconflux.modelo.objetivos.ObjetivoMision;
import chronoconflux.modelo.objetivos.SobrevivirRondas;
import chronoconflux.modelo.partida.Campana;
import chronoconflux.modelo.partida.Combate;
import chronoconflux.modelo.partida.EstadoPartida;
import chronoconflux.modelo.partida.Mision;
import chronoconflux.modelo.partida.Partida;
import chronoconflux.modelo.peligros.GrietaRealidad;
import chronoconflux.modelo.peligros.TormentaTemporal;
import chronoconflux.modelo.peligros.ZonaInestable;
import chronoconflux.modelo.premios.FragmentoRealidad;
import chronoconflux.modelo.premios.ReliquiaFaccion;
import chronoconflux.modelo.premios.VialEnergia;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.tablero.Tablero;
import chronoconflux.modelo.tablero.Terreno;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Estadistica;
import chronoconflux.modelo.unidades.Faccion;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Rol;
import chronoconflux.modelo.unidades.TipoEfecto;
import chronoconflux.persistencia.EntradaClasificacion;
import chronoconflux.persistencia.GestorGuardado;
import chronoconflux.persistencia.LectorCatalogo;
import chronoconflux.persistencia.LectorMisiones;
import chronoconflux.persistencia.Repositorio;
import chronoconflux.persistencia.Rutas;
import chronoconflux.persistencia.TablaClasificacion;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Plan de pruebas automatizado. No usa JUnit (el curso solo permite el JDK): cada caso es un
 * método que lanza {@link AssertionError} si falla. Se ejecuta con
 * {@code java -cp out;out-test chronoconflux.PruebasChronoConflux} y termina con código 1 si
 * algún caso falla. Los identificadores coinciden con la tabla del README.
 */
public final class PruebasChronoConflux {

    /** Caso de prueba ejecutable. */
    private interface Caso {
        void ejecutar() throws Exception;
    }

    private int superados;
    private final List<String> fallos = new ArrayList<>();

    public static void main(String[] args) {
        PruebasChronoConflux p = new PruebasChronoConflux();
        p.todos();
        System.out.println();
        System.out.println("Resultado: " + p.superados + " superados, " + p.fallos.size() + " fallidos");
        for (String f : p.fallos) {
            System.out.println("  FALLO " + f);
        }
        System.exit(p.fallos.isEmpty() ? 0 : 1);
    }

    private void caso(String id, String descripcion, Caso c) {
        try {
            c.ejecutar();
            superados++;
            System.out.println("[OK]    " + id + "  " + descripcion);
        } catch (Throwable t) {
            fallos.add(id + " " + descripcion + " -> " + t);
            System.out.println("[FALLO] " + id + "  " + descripcion + "  -> " + t);
        }
    }

    // =================================================================== utilidades

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static void igual(Object esperado, Object obtenido, String mensaje) {
        if (!esperado.equals(obtenido)) {
            throw new AssertionError(mensaje + ": esperado " + esperado + ", obtenido " + obtenido);
        }
    }

    private static <E extends Exception> E lanza(Class<E> tipo, Caso c) {
        try {
            c.ejecutar();
        } catch (Exception e) {
            if (tipo.isInstance(e)) {
                return tipo.cast(e);
            }
            throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " y se lanzó " + e);
        }
        throw new AssertionError("Se esperaba " + tipo.getSimpleName() + " y no se lanzó nada");
    }

    private static Habilidad dano(int potencia, int alcance, int radio, int coste, int recarga) {
        return TipoHabilidad.DANO_DIRECTO.crear("Rayo", "", potencia, alcance, radio, 0, coste, recarga);
    }

    private static Heroe heroe(String id, Faccion f, int ataque, int defensa, Habilidad h) {
        return new Heroe(id, id + ", de prueba", "Probador", "", f, Rol.DANO, 30, ataque, defensa, 3, 2, 3, h);
    }

    private static Heroe heroe(String id) {
        return heroe(id, Faccion.MEDIEVAL, 10, 2, dano(12, 3, 0, 1, 2));
    }

    private static Enemigo enemigo(String id, int vida, int ataque, int defensa) {
        return new Enemigo(id, "Blanco " + id, "", Faccion.FUTURISTA_HOSTIL, Rol.TANQUE, vida, ataque, defensa, 2, 1,
                new Perseguir(), 40);
    }

    /** Misión de pruebas en un tablero vacío con despliegue en la fila 7 y enemigos colocados. */
    private static Mision mision(ObjetivoMision objetivo, Object... enemigosYPos) throws ChronoException {
        Tablero t = Tablero.vacio(8, 8);
        for (int c = 0; c < 5; c++) {
            t.getCasilla(7, c).setZonaDespliegue(true);
        }
        List<Enemigo> enemigos = new ArrayList<>();
        for (int i = 0; i < enemigosYPos.length; i += 2) {
            Enemigo e = (Enemigo) enemigosYPos[i];
            t.colocar(e, (Coordenada) enemigosYPos[i + 1]);
            e.setPuntoGuardia(e.getPosicion());
            enemigos.add(e);
        }
        return new Mision(1, "Prueba", "", t, objetivo, enemigos, Collections.emptyList());
    }

    private static Partida partida(Mision m, Heroe... heroes) throws ChronoException {
        Partida p = new Partida(m, Arrays.asList(heroes), Collections.emptyList(), 0);
        p.iniciar();
        return p;
    }

    private static void colocar(Partida p, Heroe h, int f, int c) throws ChronoException {
        p.getTablero().mover(h, new Coordenada(f, c));
    }

    // =================================================================== casos

    private void todos() {
        Rutas.establecerBase(Path.of("").toAbsolutePath());

        caso("CP01", "Distancia Manhattan entre coordenadas", () -> {
            igual(7, new Coordenada(1, 2).distancia(new Coordenada(5, 5)), "distancia");
            igual(0, new Coordenada(3, 3).distancia(new Coordenada(3, 3)), "misma casilla");
        });

        caso("CP02", "Una casilla, una unidad: colocar en casilla ocupada falla", () -> {
            Tablero t = Tablero.vacio(8, 8);
            t.colocar(heroe("A"), new Coordenada(0, 0));
            lanza(MovimientoInvalidoException.class, () -> t.colocar(heroe("B"), new Coordenada(0, 0)));
        });

        caso("CP03", "No se puede entrar en terreno intransitable (muro)", () -> {
            Terreno[][] m = new Terreno[8][8];
            for (Terreno[] fila : m) {
                Arrays.fill(fila, Terreno.LLANURA);
            }
            m[0][1] = Terreno.MURO;
            Tablero t = new Tablero(m);
            Heroe h = heroe("A");
            t.colocar(h, new Coordenada(0, 0));
            lanza(MovimientoInvalidoException.class, () -> t.mover(h, new Coordenada(0, 1)));
            igual(new Coordenada(0, 0), h.getPosicion(), "la unidad no se movió");
        });

        caso("CP04", "Mover fuera del rango lanza excepción y no gasta PA", () -> {
            Heroe h = heroe("A");
            Partida p = partida(mision(new EliminarEnemigos(), enemigo("E", 30, 5, 1), new Coordenada(0, 7)), h);
            lanza(MovimientoInvalidoException.class, () -> p.moverUnidad(h, new Coordenada(2, 0)));
            igual(2, h.getPuntosAccion(), "PA intactos");
        });

        caso("CP05", "Mover gasta 1 PA; sin PA no se puede actuar", () -> {
            Heroe h = heroe("A");
            Partida p = partida(mision(new EliminarEnemigos(), enemigo("E", 30, 5, 1), new Coordenada(0, 7)), h);
            p.moverUnidad(h, new Coordenada(6, 0));
            igual(1, h.getPuntosAccion(), "PA tras mover");
            p.moverUnidad(h, new Coordenada(5, 0));
            lanza(PuntosAccionInsuficientesException.class, () -> p.moverUnidad(h, new Coordenada(4, 0)));
        });

        caso("CP06", "Daño = ataque − (defensa + bonus de terreno)", () -> {
            Terreno[][] m = new Terreno[8][8];
            for (Terreno[] fila : m) {
                Arrays.fill(fila, Terreno.LLANURA);
            }
            m[0][1] = Terreno.RUINAS;
            Tablero t = new Tablero(m);
            Heroe h = heroe("A");
            Enemigo e = enemigo("E", 30, 5, 2);
            t.colocar(h, new Coordenada(0, 0));
            t.colocar(e, new Coordenada(0, 1));
            igual(6, Combate.calcularDano(h, e, t), "10 − (2 + 2)");
        });

        caso("CP07", "Zona de energía inestable reduce el ataque un 30 %", () -> {
            Tablero t = Tablero.vacio(8, 8);
            Heroe h = heroe("A");
            Enemigo e = enemigo("E", 30, 5, 0);
            t.colocar(h, new Coordenada(0, 0));
            t.colocar(e, new Coordenada(0, 1));
            t.getCasilla(0, 0).setPeligro(new ZonaInestable());
            igual(7, Combate.calcularDano(h, e, t), "10 × 0.7");
        });

        caso("CP08", "El daño mínimo es 1", () -> {
            Tablero t = Tablero.vacio(8, 8);
            Heroe h = heroe("A", Faccion.MEDIEVAL, 3, 2, dano(5, 1, 0, 1, 1));
            Enemigo e = enemigo("E", 30, 5, 20);
            t.colocar(h, new Coordenada(0, 0));
            t.colocar(e, new Coordenada(0, 1));
            igual(1, Combate.calcularDano(h, e, t), "daño mínimo");
        });

        caso("CP09", "La curación no supera la vida máxima", () -> {
            Heroe h = heroe("A");
            h.recibirDano(5);
            igual(5, h.curar(50), "vida curada");
            igual(h.getVidaMax(), h.getVida(), "vida al máximo");
        });

        caso("CP10", "Control aturde: el enemigo pierde su turno", () -> {
            Habilidad control = TipoHabilidad.CONTROL.crear("Hielo", "", 0, 3, 0, 1, 1, 3);
            Heroe h = heroe("A", Faccion.MISTICO, 5, 2, control);
            Enemigo e = enemigo("E", 30, 5, 1);
            Partida p = partida(mision(new EliminarEnemigos(), e, new Coordenada(5, 0)), h);
            p.usarHabilidad(h, control, e.getPosicion());
            verificar(e.tieneEfecto(TipoEfecto.ATURDIDO), "aturdido");
            p.finalizarTurnoJugador();
            igual(0, e.getPuntosAccion(), "PA del enemigo aturdido");
            Coordenada antes = e.getPosicion();
            p.ejecutarTurnoEnemigo(e);
            igual(antes, e.getPosicion(), "no se movió");
            p.finalizarTurnoMaquina();
            verificar(!e.tieneEfecto(TipoEfecto.ATURDIDO), "el aturdimiento expira");
        });

        caso("CP11", "Grieta de realidad: inmoviliza un turno pero permite atacar", () -> {
            Heroe h = heroe("A");
            Enemigo e = enemigo("E", 60, 1, 0);
            Mision m = mision(new EliminarEnemigos(), e, new Coordenada(5, 1));
            m.getTablero().getCasilla(6, 0).setPeligro(new GrietaRealidad());
            Partida p = partida(m, h);
            p.moverUnidad(h, new Coordenada(6, 0));
            verificar(h.tieneEfecto(TipoEfecto.INMOVILIZADO), "inmovilizado");
            lanza(MovimientoInvalidoException.class, () -> p.moverUnidad(h, new Coordenada(6, 1)));
            p.atacar(h, e);
            p.finalizarTurnoJugador();
            p.finalizarTurnoMaquina();
            verificar(h.tieneEfecto(TipoEfecto.INMOVILIZADO), "sigue inmovilizado en su siguiente turno");
            lanza(MovimientoInvalidoException.class, () -> p.moverUnidad(h, new Coordenada(6, 1)));
            p.finalizarTurnoJugador();
            p.finalizarTurnoMaquina();
            p.moverUnidad(h, new Coordenada(6, 1));
        });

        caso("CP12", "Tormenta temporal: daña al final de la ronda", () -> {
            Heroe h = heroe("A");
            Mision m = mision(new EliminarEnemigos(), enemigo("E", 30, 1, 1), new Coordenada(0, 7));
            Partida p = partida(m, h);
            m.getTablero().getCasilla(h.getPosicion()).setPeligro(new TormentaTemporal());
            int vida = h.getVida();
            p.finalizarTurnoJugador();
            p.finalizarTurnoMaquina();
            igual(vida - TormentaTemporal.DANO, h.getVida(), "vida tras la tormenta");
        });

        caso("CP13", "Fragmento de Realidad: mejora permanente al pisar la casilla", () -> {
            Heroe h = heroe("A");
            Mision m = mision(new EliminarEnemigos(), enemigo("E", 30, 1, 1), new Coordenada(0, 7));
            m.getTablero().getCasilla(6, 0).setPremio(new FragmentoRealidad(Estadistica.ATAQUE));
            Partida p = partida(m, h);
            int base = h.getAtaqueBase();
            p.moverUnidad(h, new Coordenada(6, 0));
            igual(base + 2, h.getAtaqueBase(), "ataque mejorado");
            verificar(m.getTablero().getCasilla(6, 0).getPremio() == null, "el premio desaparece");
        });

        caso("CP14", "Vial de Energía Temporal suma energía", () -> {
            Heroe h = heroe("A");
            Mision m = mision(new EliminarEnemigos(), enemigo("E", 30, 1, 1), new Coordenada(0, 7));
            m.getTablero().getCasilla(6, 0).setPremio(new VialEnergia());
            Partida p = partida(m, h);
            p.moverUnidad(h, new Coordenada(6, 0));
            igual(VialEnergia.ENERGIA, p.getEnergia(), "energía");
        });

        caso("CP15", "Reliquia de Facción enseña una habilidad (solo una por héroe)", () -> {
            Map<Faccion, Habilidad> reliquias = new EnumMap<>(Faccion.class);
            reliquias.put(Faccion.MEDIEVAL, dano(15, 1, 0, 1, 2));
            ReliquiaFaccion r = new ReliquiaFaccion(reliquias);
            Heroe h = heroe("A");
            r.aplicar(h, cantidad -> { });
            igual(2, h.getHabilidades().size(), "habilidades tras la reliquia");
            verificar(h.tieneReliquia(), "marca de reliquia");
            int ataque = h.getAtaqueBase();
            r.aplicar(h, cantidad -> { });
            igual(2, h.getHabilidades().size(), "no aprende una segunda");
            igual(ataque + 2, h.getAtaqueBase(), "se convierte en ataque");
        });

        caso("CP16", "La experiencia sube de nivel y mejora estadísticas", () -> {
            Heroe h = heroe("A");
            int vida = h.getVidaMax();
            verificar(h.ganarExperiencia(Heroe.XP_POR_NIVEL), "sube de nivel");
            igual(2, h.getNivel(), "nivel");
            verificar(h.getVidaMax() > vida, "más vida");
            verificar(!h.ganarExperiencia(10), "10 XP no bastan para nivel 3");
        });

        caso("CP17", "Sinergia: 3 futuristas = +15 % de daño", () -> {
            Heroe a = heroe("A", Faccion.FUTURISTA, 20, 2, dano(10, 2, 0, 1, 2));
            Heroe b = heroe("B", Faccion.FUTURISTA, 20, 2, dano(10, 2, 0, 1, 2));
            Heroe c = heroe("C", Faccion.FUTURISTA, 20, 2, dano(10, 2, 0, 1, 2));
            Partida p = partida(mision(new EliminarEnemigos(), enemigo("E", 30, 1, 1), new Coordenada(0, 7)), a, b, c);
            igual(2, a.getNivelSinergia(), "nivel de sinergia");
            igual(23, a.getAtaque(), "20 × 1.15");
            verificar(p.getHeroesVivos().size() == 3, "tres héroes");
        });

        caso("CP18", "Catálogo: 12 héroes (3 por facción) y 6 enemigos (2 por facción)", () -> {
            Repositorio<Heroe> heroes = LectorCatalogo.cargarHeroes(Rutas.heroes());
            Repositorio<Enemigo> enemigos = LectorCatalogo.cargarEnemigos(Rutas.enemigos());
            igual(12, heroes.tamano(), "héroes");
            igual(6, enemigos.tamano(), "enemigos");
            for (Faccion f : Faccion.values()) {
                int n = f.isEnemiga() ? enemigos.filtrar(e -> e.getFaccion() == f).size()
                        : heroes.filtrar(h -> h.getFaccion() == f).size();
                igual(f.isEnemiga() ? 2 : 3, n, "unidades de " + f);
            }
            igual(4, LectorCatalogo.cargarReliquias(Rutas.reliquias()).size(), "reliquias");
        });

        caso("CP19", "Archivo con formato incorrecto: DatosInvalidosException con línea", () -> {
            Path tmp = Files.createTempFile("heroes", ".txt");
            Files.write(tmp, Arrays.asList("# comentario", "H99;solo;tres"), StandardCharsets.UTF_8);
            DatosInvalidosException e = lanza(DatosInvalidosException.class, () -> LectorCatalogo.cargarHeroes(tmp));
            verificar(e.getMessage().contains("línea 2"), "indica la línea: " + e.getMessage());
            Files.deleteIfExists(tmp);
        });

        caso("CP20", "Las misiones cargan y el mapa es idéntico en cada carga", () -> {
            Repositorio<Enemigo> enemigos = LectorCatalogo.cargarEnemigos(Rutas.enemigos());
            Map<Faccion, Habilidad> rel = LectorCatalogo.cargarReliquias(Rutas.reliquias());
            verificar(Rutas.contarMisiones() >= 2, "al menos dos escenarios");
            for (int i = 1; i <= Rutas.contarMisiones(); i++) {
                Mision a = LectorMisiones.cargar(Rutas.mision(i), i, enemigos, rel);
                Mision b = LectorMisiones.cargar(Rutas.mision(i), i, enemigos, rel);
                igual(a.getTablero().dibujarConsola(), b.getTablero().dibujarConsola(), "mapa " + i);
                verificar(a.getZonaDespliegue().size() >= 5, "zona de despliegue en misión " + i);
            }
        });

        caso("CP21", "Guardar y cargar una partida a medias conserva el estado", () -> {
            Heroe h = heroe("A");
            Campana camp = new Campana(Arrays.asList(h, heroe("B"), heroe("C")), 3);
            Mision m = mision(new EliminarEnemigos(), enemigo("E", 30, 1, 1), new Coordenada(0, 7));
            Partida p = camp.iniciarMision(m, Collections.singletonList(h));
            p.moverUnidad(h, new Coordenada(6, 0));
            h.recibirDano(7);
            Path tmp = Files.createTempFile("partida", ".sav");
            GestorGuardado.guardar(camp, tmp);
            Campana cargada = GestorGuardado.cargar(tmp);
            Files.deleteIfExists(tmp);
            Heroe hc = cargada.getPartida().getHeroes().get(0);
            igual(new Coordenada(6, 0), hc.getPosicion(), "posición");
            igual(h.getVida(), hc.getVida(), "vida");
            igual(1, hc.getPuntosAccion(), "PA");
            verificar(cargada.getPartida().getTablero().getUnidad(new Coordenada(6, 0)) == hc, "tablero coherente");
        });

        caso("CP22", "Clasificación ordenada de mayor a menor y limitada a 10", () -> {
            Path tmp = Files.createTempFile("clasif", ".txt");
            TablaClasificacion t = new TablaClasificacion(tmp);
            for (int i = 0; i < 12; i++) {
                t.agregar(new EntradaClasificacion("J" + i, i * 100, 1, "2026-01-01"));
            }
            t.guardar();
            TablaClasificacion leida = new TablaClasificacion(tmp);
            leida.cargar();
            igual(10, leida.getEntradas().size(), "tamaño");
            igual(1100, leida.getEntradas().get(0).getPuntos(), "primero");
            igual(200, leida.getEntradas().get(9).getPuntos(), "último");
            Files.deleteIfExists(tmp);
        });

        caso("CP23", "IA Perseguir: se acerca al héroe y ataca si llega", () -> {
            Heroe h = heroe("A");
            Enemigo e = new Enemigo("E", "Dron", "", Faccion.FUTURISTA_HOSTIL, Rol.DANO, 20, 6, 1, 4, 1, new Perseguir(), 30);
            Partida p = partida(mision(new EliminarEnemigos(), e, new Coordenada(3, 0)), h);
            int antes = e.getPosicion().distancia(h.getPosicion());
            p.finalizarTurnoJugador();
            p.ejecutarTurnoEnemigo(e);
            verificar(e.getPosicion().distancia(h.getPosicion()) < antes, "se acercó");
            verificar(h.getVida() < h.getVidaMax(), "atacó");
        });

        caso("CP24", "IA Mantener distancia: retrocede si está pegado al héroe", () -> {
            Heroe h = heroe("A");
            Enemigo e = new Enemigo("E", "Chamán", "", Faccion.ANTIGUO_CORROMPIDO, Rol.CONTROL, 20, 6, 1, 3, 3,
                    new MantenerDistancia(), 30);
            Partida p = partida(mision(new EliminarEnemigos(), e, new Coordenada(6, 0)), h);
            p.finalizarTurnoJugador();
            p.ejecutarTurnoEnemigo(e);
            verificar(e.getPosicion().distancia(h.getPosicion()) > 1, "se alejó");
        });

        caso("CP25", "Victoria al eliminar a todos los enemigos (con experiencia y puntos)", () -> {
            Heroe h = heroe("A");
            Enemigo e = enemigo("E", 5, 1, 0);
            Partida p = partida(mision(new EliminarEnemigos(), e, new Coordenada(6, 0)), h);
            p.atacar(h, e);
            igual(EstadoPartida.VICTORIA, p.getEstado(), "estado");
            igual(e.getRecompensaXp(), h.getExperienciaTotal(), "XP");
            verificar(p.getPuntos() > 0, "puntos");
            lanza(AccionInvalidaException.class, () -> p.moverUnidad(h, new Coordenada(5, 0)));
        });

        caso("CP26", "Derrota cuando caen todos los héroes", () -> {
            Heroe h = new Heroe("A", "A, frágil", "", "", Faccion.MEDIEVAL, Rol.DANO, 1, 1, 0, 3, 1, 3, dano(1, 1, 0, 1, 1));
            Enemigo e = enemigo("E", 50, 10, 1);
            Partida p = partida(mision(new EliminarEnemigos(), e, new Coordenada(6, 0)), h);
            p.finalizarTurnoJugador();
            p.ejecutarTurnoEnemigo(e);
            igual(EstadoPartida.DERROTA, p.getEstado(), "estado");
        });

        caso("CP27", "Objetivo sobrevivir N rondas", () -> {
            Heroe h = heroe("A");
            Enemigo e = enemigo("E", 50, 1, 50);
            Partida p = partida(mision(new SobrevivirRondas(2), e, new Coordenada(0, 7)), h);
            for (int i = 0; i < 2; i++) {
                verificar(p.enCurso(), "en curso en la ronda " + p.getRonda());
                p.finalizarTurnoJugador();
                p.finalizarTurnoMaquina();
            }
            igual(EstadoPartida.VICTORIA, p.getEstado(), "victoria por supervivencia");
        });

        caso("CP28", "Objetivo capturar el Núcleo", () -> {
            Heroe h = heroe("A");
            Enemigo e = enemigo("E", 50, 1, 50);
            Partida p = partida(mision(new CapturarPosicion(new Coordenada(6, 0), 1), e, new Coordenada(0, 7)), h);
            p.moverUnidad(h, new Coordenada(6, 0));
            p.finalizarTurnoJugador();
            p.finalizarTurnoMaquina();
            igual(EstadoPartida.VICTORIA, p.getEstado(), "victoria por captura");
        });

        caso("CP29", "Habilidad en enfriamiento no se puede usar", () -> {
            Habilidad rayo = dano(5, 3, 0, 1, 2);
            Heroe h = heroe("A", Faccion.MEDIEVAL, 10, 2, rayo);
            Enemigo e = enemigo("E", 80, 1, 0);
            Partida p = partida(mision(new EliminarEnemigos(), e, new Coordenada(5, 0)), h);
            p.usarHabilidad(h, rayo, e.getPosicion());
            lanza(HabilidadNoDisponibleException.class, () -> p.usarHabilidad(h, rayo, e.getPosicion()));
        });

        caso("CP30", "No se puede actuar fuera de turno ni atacar a un aliado", () -> {
            Heroe a = heroe("A");
            Heroe b = heroe("B");
            Enemigo e = enemigo("E", 30, 1, 1);
            Partida p = partida(mision(new EliminarEnemigos(), e, new Coordenada(5, 0)), a, b);
            lanza(ObjetivoInvalidoException.class, () -> p.atacar(a, b));
            lanza(AccionInvalidaException.class, () -> p.moverUnidad(e, new Coordenada(4, 0)));
            p.finalizarTurnoJugador();
            lanza(AccionInvalidaException.class, () -> p.moverUnidad(a, new Coordenada(6, 0)));
        });

        caso("CP31", "Campaña: equipo de 3 a 5 héroes y límite de energía", () -> {
            lanza(DespliegueException.class, () -> new Campana(Arrays.asList(heroe("A"), heroe("B")), 3));
            Heroe a = heroe("A");
            lanza(DespliegueException.class, () -> new Campana(Arrays.asList(a, a, heroe("C")), 3));
            Campana c = new Campana(Arrays.asList(heroe("A"), heroe("B"), heroe("C"), heroe("D")), 3);
            Mision m = mision(new EliminarEnemigos(), enemigo("E", 30, 1, 1), new Coordenada(0, 7));
            lanza(DespliegueException.class, () -> c.iniciarMision(m, c.getEquipo())); // 4 × 3 = 12 > 10
        });

        caso("CP32", "Refuerzo: gasta energía y aparece en la zona de despliegue", () -> {
            Heroe a = heroe("A");
            Heroe b = heroe("B");
            Mision m = mision(new EliminarEnemigos(), enemigo("E", 30, 1, 1), new Coordenada(0, 7));
            Partida p = new Partida(m, Collections.singletonList(a), Collections.singletonList(b), 5);
            p.iniciar();
            p.desplegarRefuerzo(b);
            igual(2, p.getEnergia(), "energía restante");
            verificar(m.getZonaDespliegue().contains(b.getPosicion()), "en zona de despliegue");
            igual(2, b.getPuntosAccion(), "llega con PA");
        });

        caso("CP33", "Habilidad pasiva: regenera al comienzo del turno", () -> {
            Habilidad pasiva = TipoHabilidad.PASIVA.crear("Sol", "", 4, 0, 0, 0, 0, 0);
            Heroe h = heroe("A", Faccion.ANTIGUO, 8, 2, pasiva);
            Partida p = partida(mision(new EliminarEnemigos(), enemigo("E", 30, 1, 1), new Coordenada(0, 7)), h);
            h.recibirDano(10);
            p.finalizarTurnoJugador();
            p.finalizarTurnoMaquina();
            igual(h.getVidaMax() - 6, h.getVida(), "vida regenerada");
            lanza(HabilidadNoDisponibleException.class, () -> p.usarHabilidad(h, pasiva, h.getPosicion()));
        });

        caso("CP34", "Repositorio genérico: ids únicos, filtrar y ordenar", () -> {
            Repositorio<Heroe> r = new Repositorio<>();
            r.agregar(heroe("B"));
            r.agregar(heroe("A"));
            lanza(IllegalArgumentException.class, () -> r.agregar(heroe("A")));
            igual("A", r.ordenados((x, y) -> x.getId().compareTo(y.getId())).get(0).getId(), "orden");
            verificar(r.buscar("Z").isPresent() == false, "búsqueda vacía");
        });

        caso("CP35", "Habilidad de área: daña a todos los enemigos del radio", () -> {
            Habilidad area = dano(10, 4, 1, 2, 3);
            Heroe h = heroe("A", Faccion.MISTICO, 5, 2, area);
            Enemigo e1 = enemigo("E1", 50, 1, 0);
            Enemigo e2 = enemigo("E2", 50, 1, 0);
            Enemigo e3 = enemigo("E3", 50, 1, 0);
            Partida p = partida(mision(new EliminarEnemigos(), e1, new Coordenada(4, 1), e2, new Coordenada(4, 2),
                    e3, new Coordenada(1, 6)), h);
            igual(2, p.objetivosDeHabilidad(h, area, new Coordenada(4, 1)).size(), "objetivos en el área");
            p.usarHabilidad(h, area, new Coordenada(4, 1));
            verificar(e1.getVida() < 50 && e2.getVida() < 50, "ambos dañados");
            igual(50, e3.getVida(), "el lejano no");
            igual(0, h.getPuntosAccion(), "coste de 2 PA");
        });
    }
}
