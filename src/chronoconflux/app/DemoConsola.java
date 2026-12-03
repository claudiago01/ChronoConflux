package chronoconflux.app;

import chronoconflux.modelo.excepciones.ChronoException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.partida.Campana;
import chronoconflux.modelo.partida.Mision;
import chronoconflux.modelo.partida.Partida;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Unidad;
import chronoconflux.persistencia.GestorGuardado;
import chronoconflux.persistencia.LectorCatalogo;
import chronoconflux.persistencia.LectorMisiones;
import chronoconflux.persistencia.Repositorio;
import chronoconflux.persistencia.Rutas;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Demostración por consola de los hitos de las fases 1 a 3:
 * imprimir el tablero y mover una unidad, simular un combate completo entre héroes
 * (controlados por una IA sencilla) y Oblivion Core, y guardar/cargar la partida a medias.
 * <p>
 * Uso: {@code java -cp out chronoconflux.app.DemoConsola}
 */
public final class DemoConsola {

    private static final int MAX_RONDAS = 20;

    private DemoConsola() {
    }

    public static void main(String[] args) throws Exception {
        Repositorio<Heroe> heroes = LectorCatalogo.cargarHeroes(Rutas.heroes());
        Repositorio<Enemigo> enemigos = LectorCatalogo.cargarEnemigos(Rutas.enemigos());
        Map<chronoconflux.modelo.unidades.Faccion, Habilidad> reliquias = LectorCatalogo.cargarReliquias(Rutas.reliquias());
        System.out.println("Catálogo cargado: " + heroes.tamano() + " héroes, " + enemigos.tamano() + " enemigos.");

        List<Heroe> equipo = new ArrayList<>();
        for (String id : new String[]{"H04", "H07", "H08"}) {
            equipo.add(new Heroe(heroes.buscar(id).orElseThrow(IllegalStateException::new)));
        }
        Campana campana = new Campana(equipo, Rutas.contarMisiones());
        Mision mision = LectorMisiones.cargar(Rutas.mision(1), 1, enemigos, reliquias);
        Partida partida = campana.iniciarMision(mision, equipo);
        partida.agregarObservador(e -> System.out.println("   · " + e.getMensaje()));

        // ---- Fase 1: imprimir tablero y mover una unidad
        System.out.println("\n=== FASE 1: tablero inicial ===");
        System.out.println(partida.getTablero().dibujarConsola());
        Heroe gareth = partida.getHeroes().get(0);
        Coordenada destino = partida.casillasDeMovimiento(gareth).get(0);
        partida.moverUnidad(gareth, destino);
        System.out.println(partida.getTablero().dibujarConsola());

        // ---- Fase 3: guardar a medias y recuperar
        System.out.println("=== FASE 3: guardar y cargar a mitad de misión ===");
        Path temporal = Files.createTempFile("chrono", ".sav");
        GestorGuardado.guardar(campana, temporal);
        Campana recuperada = GestorGuardado.cargar(temporal);
        Files.deleteIfExists(temporal);
        partida = recuperada.getPartida();
        partida.agregarObservador(e -> System.out.println("   · " + e.getMensaje()));
        System.out.println("Partida recuperada: ronda " + partida.getRonda() + ", "
                + partida.getHeroesVivos().size() + " héroes vivos, PA de "
                + partida.getHeroes().get(0).getNombreCorto() + " = " + partida.getHeroes().get(0).getPuntosAccion());

        // ---- Fase 2: combate simulado
        System.out.println("\n=== FASE 2: combate simulado ===");
        while (partida.enCurso() && partida.getRonda() <= MAX_RONDAS) {
            for (Heroe h : partida.getHeroesVivos()) {
                jugarHeroeAutomatico(partida, h);
            }
            if (!partida.enCurso()) {
                break;
            }
            partida.finalizarTurnoJugador();
            for (Enemigo e : partida.getEnemigosVivos()) {
                partida.ejecutarTurnoEnemigo(e);
            }
            partida.finalizarTurnoMaquina();
            System.out.println(partida.getTablero().dibujarConsola());
        }
        System.out.println("Resultado: " + partida.getEstado() + " en la ronda " + partida.getRonda()
                + " — puntos: " + partida.getPuntos());
    }

    /** IA mínima para los héroes: habilidad si hay objetivo, ataque, o acercarse al enemigo. */
    private static void jugarHeroeAutomatico(Partida p, Heroe h) {
        try {
            for (Habilidad hab : h.getHabilidades()) {
                List<Coordenada> zonas = p.casillasDeHabilidad(h, hab);
                if (!zonas.isEmpty() && (!hab.afectaAliados() || necesitaApoyo(p))) {
                    p.usarHabilidad(h, hab, zonas.get(0));
                }
            }
            while (h.puedeActuar() && p.enCurso()) {
                List<Unidad> objetivos = p.objetivosDeAtaque(h);
                if (!objetivos.isEmpty()) {
                    p.atacar(h, objetivos.get(0));
                } else if (!acercarse(p, h)) {
                    break;
                }
            }
        } catch (ChronoException e) {
            System.out.println("   (acción rechazada: " + e.getMessage() + ")");
        }
    }

    private static boolean necesitaApoyo(Partida p) {
        for (Heroe h : p.getHeroesVivos()) {
            if (h.getVida() < h.getVidaMax() * 0.7) {
                return true;
            }
        }
        return false;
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
        if (mejor == null) {
            return false;
        }
        p.moverUnidad(h, mejor);
        return true;
    }
}
