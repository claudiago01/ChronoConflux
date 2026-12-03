package chronoconflux.control;

import chronoconflux.modelo.excepciones.AccionInvalidaException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.partida.EventoJuego;
import chronoconflux.modelo.partida.Fase;
import chronoconflux.modelo.partida.ObservadorPartida;
import chronoconflux.modelo.partida.Partida;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Unidad;
import chronoconflux.vista.AccionJuego;
import chronoconflux.vista.Animador;
import chronoconflux.vista.GestorSonido;
import chronoconflux.vista.GestorSonido.Efecto;
import chronoconflux.vista.OyenteAcciones;
import chronoconflux.vista.OyenteTablero;
import chronoconflux.vista.Paleta;
import chronoconflux.vista.PanelPartida;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controlador del combate. Traduce los clics y las teclas en acciones del modelo, captura las
 * excepciones del dominio para mostrarlas como avisos, escucha los eventos de la partida para
 * animar y sonorizar, y ejecuta el turno de la máquina con un {@link Timer} de Swing
 * (un enemigo por tick), sin hilos propios.
 */
public class ControladorPartida implements ObservadorPartida, OyenteTablero, OyenteAcciones {

    private static final int RETARDO_IA_MS = 650;

    private final ControladorAplicacion app;
    private final PanelPartida vista;
    private final GestorSonido sonido;
    private final Timer temporizadorIA;

    private Partida partida;
    private String encabezado = "";
    private Heroe seleccionado;
    private Unidad inspeccionada;
    private ModoAccion modo = ModoAccion.MOVER;
    private int indiceHabilidad;
    private Coordenada hover;
    private List<Enemigo> colaIA = new ArrayList<>();
    private int posicionCola;
    private int consejoActual;
    private boolean finNotificado;
    private final List<String> premiosPendientes = new ArrayList<>();

    public ControladorPartida(ControladorAplicacion app, PanelPartida vista, GestorSonido sonido) {
        this.app = app;
        this.vista = vista;
        this.sonido = sonido;
        this.temporizadorIA = new Timer(RETARDO_IA_MS, e -> pasoIA());
        this.temporizadorIA.setInitialDelay(RETARDO_IA_MS);
        vista.setOyente(this);
        vista.getTablero().setOyente(this);
    }

    /** Comienza a controlar una partida (nueva o cargada). */
    public void comenzar(Partida p, String encabezado) {
        detener();
        this.partida = p;
        this.encabezado = encabezado;
        this.finNotificado = false;
        this.consejoActual = 0;
        this.modo = ModoAccion.MOVER;
        this.seleccionado = null;
        this.inspeccionada = null;
        premiosPendientes.clear();
        vista.getTablero().setPartida(p);
        vista.limpiarRegistro();
        vista.agregarRegistro("== " + encabezado + ": " + p.getMision().getNombre() + " ==");
        vista.agregarRegistro("Objetivo: " + p.getMision().getObjetivo().getDescripcion());
        p.agregarObservador(this);
        mostrarSiguienteConsejo();
        seleccionarSiguienteDisponible();
        refrescar();
    }

    /** Deja de escuchar la partida actual y para la IA. */
    public void detener() {
        temporizadorIA.stop();
        if (partida != null) {
            partida.quitarObservador(this);
        }
    }

    public Partida getPartida() {
        return partida;
    }

    /** El jugador puede actuar: partida en curso, su turno y la IA parada. */
    public boolean puedeInteractuar() {
        return partida != null && partida.enCurso() && partida.getFase() == Fase.JUGADOR && !temporizadorIA.isRunning();
    }

    // =================================================================== OyenteTablero

    @Override
    public void casillaPulsada(Coordenada c, boolean secundario) {
        if (!puedeInteractuar()) {
            return;
        }
        if (secundario || c == null) {
            cancelar();
            refrescar();
            return;
        }
        Unidad u = partida.getTablero().getUnidad(c);
        try {
            if (modo == ModoAccion.HABILIDAD && seleccionado != null && habilidadPreparada() != null) {
                Habilidad h = habilidadPreparada();
                if (partida.casillasDeHabilidad(seleccionado, h).contains(c)) {
                    partida.usarHabilidad(seleccionado, h, c);
                    modo = ModoAccion.MOVER;
                } else if (u instanceof Heroe) {
                    seleccionar((Heroe) u);
                } else {
                    sonido.reproducir(Efecto.ERROR);
                    vista.mostrarAviso("Elige una casilla marcada en violeta");
                }
            } else if (u instanceof Heroe) {
                seleccionar((Heroe) u);
                sonido.reproducir(Efecto.CLIC);
            } else if (u instanceof Enemigo) {
                inspeccionada = u;
                if (seleccionado == null) {
                    vista.mostrarAviso("Selecciona primero un héroe");
                } else {
                    partida.atacar(seleccionado, u);
                }
            } else if (seleccionado != null && modo == ModoAccion.MOVER) {
                partida.moverUnidad(seleccionado, c);
            } else if (seleccionado != null) {
                vista.mostrarAviso("Modo ataque: haz clic en un enemigo marcado en rojo");
            }
        } catch (AccionInvalidaException ex) {
            sonido.reproducir(Efecto.ERROR);
            vista.mostrarAviso(ex.getMessage());
        }
        despuesDeAccion();
    }

    @Override
    public void casillaSobrevolada(Coordenada c) {
        hover = c;
        if (partida != null && c != null) {
            Unidad u = partida.getTablero().getUnidad(c);
            if (u != null) {
                inspeccionada = u;
            }
        }
        refrescar();
    }

    // =================================================================== OyenteAcciones

    @Override
    public void accion(AccionJuego accion) {
        if (accion == AccionJuego.MENU) {
            app.abandonarPartida();
            return;
        }
        if (!puedeInteractuar()) {
            return;
        }
        switch (accion) {
            case MOVER:
                modo = ModoAccion.MOVER;
                break;
            case ATACAR:
                modo = ModoAccion.ATACAR;
                break;
            case HABILIDAD_1:
                prepararHabilidad(0);
                break;
            case HABILIDAD_2:
                prepararHabilidad(1);
                break;
            case REFUERZO:
                pedirRefuerzo();
                break;
            case SIGUIENTE:
                seleccionarSiguienteDisponible();
                break;
            case FIN_TURNO:
                finalizarTurno();
                break;
            case GUARDAR:
                app.guardarPartida();
                break;
            case CANCELAR:
                cancelar();
                break;
            default:
                break;
        }
        refrescar();
    }

    // =================================================================== acciones del jugador

    private void seleccionar(Heroe h) {
        seleccionado = h;
        inspeccionada = h;
        modo = ModoAccion.MOVER;
    }

    private void cancelar() {
        if (modo != ModoAccion.MOVER) {
            modo = ModoAccion.MOVER;
        } else {
            seleccionado = null;
        }
    }

    private void prepararHabilidad(int indice) {
        List<Habilidad> activables = activables(seleccionado);
        if (indice >= activables.size()) {
            vista.mostrarAviso(indice == 0 ? "Este héroe solo tiene una habilidad pasiva" : "Necesitas una Reliquia de Facción");
            return;
        }
        Habilidad h = activables.get(indice);
        if (partida.casillasDeHabilidad(seleccionado, h).isEmpty()) {
            sonido.reproducir(Efecto.ERROR);
            vista.mostrarAviso(!h.estaDisponible() ? h.getNombre() + " se está recargando"
                    : seleccionado.getPuntosAccion() < h.getCostePA() ? "Faltan PA para " + h.getNombre()
                    : "No hay objetivos al alcance de " + h.getNombre());
            return;
        }
        indiceHabilidad = indice;
        modo = ModoAccion.HABILIDAD;
    }

    private void pedirRefuerzo() {
        List<Heroe> asequibles = new ArrayList<>();
        for (Heroe h : partida.getReserva()) {
            if (h.getCosteEnergia() <= partida.getEnergia()) {
                asequibles.add(h);
            }
        }
        if (asequibles.isEmpty()) {
            vista.mostrarAviso("No hay refuerzos asequibles (energía: " + partida.getEnergia() + ")");
            return;
        }
        List<String> nombres = new ArrayList<>();
        for (Heroe h : asequibles) {
            nombres.add(h.getNombre() + " (" + h.getCosteEnergia() + " de energía)");
        }
        String elegido = app.getVentana().elegir("Refuerzo temporal",
                "Energía disponible: " + partida.getEnergia() + ". ¿Quién cruza el tiempo?", nombres);
        if (elegido == null) {
            return;
        }
        Heroe h = asequibles.get(nombres.indexOf(elegido));
        try {
            partida.desplegarRefuerzo(h);
            seleccionar(h);
        } catch (AccionInvalidaException ex) {
            sonido.reproducir(Efecto.ERROR);
            vista.mostrarAviso(ex.getMessage());
        }
        despuesDeAccion();
    }

    private void finalizarTurno() {
        try {
            partida.finalizarTurnoJugador();
        } catch (AccionInvalidaException ex) {
            vista.mostrarAviso(ex.getMessage());
            return;
        }
        seleccionado = null;
        modo = ModoAccion.MOVER;
        colaIA = partida.getEnemigosVivos();
        posicionCola = 0;
        temporizadorIA.start();
    }

    /** Un tick del temporizador: actúa el siguiente enemigo vivo, o se cierra la ronda. */
    private void pasoIA() {
        if (partida == null || !partida.enCurso()) {
            temporizadorIA.stop();
            return;
        }
        while (posicionCola < colaIA.size() && !colaIA.get(posicionCola).estaViva()) {
            posicionCola++;
        }
        if (posicionCola < colaIA.size()) {
            Enemigo e = colaIA.get(posicionCola++);
            inspeccionada = e;
            partida.ejecutarTurnoEnemigo(e);
        } else {
            temporizadorIA.stop();
            partida.finalizarTurnoMaquina();
            if (partida.enCurso()) {
                mostrarSiguienteConsejo();
                seleccionarSiguienteDisponible();
            }
        }
        refrescar();
    }

    private void despuesDeAccion() {
        if (partida.enCurso() && seleccionado != null && !seleccionado.puedeActuar()) {
            seleccionarSiguienteDisponible();
        }
        if (seleccionado != null && !seleccionado.estaViva()) {
            seleccionado = null;
        }
        if (!premiosPendientes.isEmpty()) {
            List<String> mensajes = new ArrayList<>(premiosPendientes);
            premiosPendientes.clear();
            SwingUtilities.invokeLater(() -> vista.mostrarPremio(String.join("\n", mensajes)));
        }
        refrescar();
    }

    private void seleccionarSiguienteDisponible() {
        if (partida == null) {
            return;
        }
        List<Heroe> vivos = partida.getHeroesVivos();
        int inicio = seleccionado == null ? 0 : vivos.indexOf(seleccionado) + 1;
        for (int i = 0; i < vivos.size(); i++) {
            Heroe h = vivos.get((inicio + i) % vivos.size());
            if (h.puedeActuar()) {
                seleccionar(h);
                return;
            }
        }
    }

    private void mostrarSiguienteConsejo() {
        List<String> consejos = partida.getMision().getConsejos();
        if (consejoActual < consejos.size()) {
            vista.mostrarConsejo(consejos.get(consejoActual++));
        } else {
            vista.mostrarConsejo(partida.getMision().getObjetivo().getProgreso(partida));
        }
    }

    private Habilidad habilidadPreparada() {
        List<Habilidad> lista = activables(seleccionado);
        return indiceHabilidad < lista.size() ? lista.get(indiceHabilidad) : null;
    }

    private static List<Habilidad> activables(Unidad u) {
        List<Habilidad> lista = new ArrayList<>();
        if (u != null) {
            for (Habilidad h : u.getHabilidades()) {
                if (h.esActivable()) {
                    lista.add(h);
                }
            }
        }
        return lista;
    }

    // =================================================================== refresco de la vista

    /** Recalcula los resaltados, el HUD y el estado de los botones. */
    private void refrescar() {
        if (partida == null) {
            return;
        }
        boolean interactuar = puedeInteractuar();
        List<Coordenada> mov = Collections.emptyList();
        List<Coordenada> atq = new ArrayList<>();
        List<Coordenada> hab = Collections.emptyList();
        List<Coordenada> area = new ArrayList<>();
        if (interactuar && seleccionado != null) {
            if (modo == ModoAccion.MOVER) {
                mov = partida.casillasDeMovimiento(seleccionado);
            }
            if (modo != ModoAccion.HABILIDAD) {
                for (Unidad u : partida.objetivosDeAtaque(seleccionado)) {
                    atq.add(u.getPosicion());
                }
            } else {
                Habilidad h = habilidadPreparada();
                hab = partida.casillasDeHabilidad(seleccionado, h);
                if (hover != null && hab.contains(hover)) {
                    for (Coordenada c : partida.getTablero().coordenadasEnRango(hover, h.getRadio())) {
                        area.add(c);
                    }
                    area.add(hover);
                }
            }
        }
        vista.getTablero().setMarcas(seleccionado, mov, atq, hab, area);
        vista.getInfo().actualizar(partida, encabezado, seleccionado, inspeccionada);

        boolean conHeroe = interactuar && seleccionado != null;
        vista.habilitar(AccionJuego.MOVER, conHeroe && seleccionado.puedeMoverse());
        vista.habilitar(AccionJuego.ATACAR, conHeroe && !partida.objetivosDeAtaque(seleccionado).isEmpty());
        List<Habilidad> activables = activables(seleccionado);
        for (int i = 0; i < 2; i++) {
            AccionJuego a = i == 0 ? AccionJuego.HABILIDAD_1 : AccionJuego.HABILIDAD_2;
            if (i < activables.size()) {
                Habilidad h = activables.get(i);
                String txt = h.getNombre() + (h.getEnfriamientoRestante() > 0 ? " (" + h.getEnfriamientoRestante() + ")" : "")
                        + " [" + (i + 1) + "]";
                vista.setTextoBoton(a, txt);
                vista.habilitar(a, conHeroe && !partida.casillasDeHabilidad(seleccionado, h).isEmpty());
            } else {
                vista.setTextoBoton(a, i == 0 ? "Habilidad [1]" : "Reliquia [2]");
                vista.habilitar(a, false);
            }
        }
        boolean refuerzo = false;
        for (Heroe h : partida.getReserva()) {
            refuerzo |= h.getCosteEnergia() <= partida.getEnergia();
        }
        vista.habilitar(AccionJuego.REFUERZO, interactuar && refuerzo);
        vista.habilitar(AccionJuego.SIGUIENTE, interactuar);
        vista.habilitar(AccionJuego.FIN_TURNO, interactuar);
        vista.habilitar(AccionJuego.GUARDAR, interactuar);
    }

    // =================================================================== ObservadorPartida

    @Override
    public void notificar(EventoJuego e) {
        Animador anim = vista.getTablero().getAnimador();
        vista.agregarRegistro(e.getMensaje());
        switch (e.getTipo()) {
            case MOVIMIENTO:
                anim.deslizar(e.getIdUnidad(), e.getOrigen(), e.getPosicion());
                sonido.reproducir(Efecto.MOVER);
                break;
            case ATAQUE:
                anim.onda(e.getPosicion(), 0, Paleta.PELIGRO);
                sonido.reproducir(Efecto.ATAQUE);
                break;
            case HABILIDAD:
                anim.onda(e.getPosicion(), 1, Paleta.MAGIA);
                sonido.reproducir(Efecto.HABILIDAD);
                break;
            case DANO:
                anim.textoFlotante(e.getPosicion(), "-" + e.getValor(), Paleta.PELIGRO);
                anim.destello(e.getIdUnidad());
                sonido.reproducir(Efecto.DANO);
                break;
            case CURACION:
                anim.textoFlotante(e.getPosicion(), "+" + e.getValor(), Paleta.EXITO);
                sonido.reproducir(Efecto.CURACION);
                break;
            case BUFF:
                anim.textoFlotante(e.getPosicion(), "+" + e.getValor(), Paleta.ORO);
                break;
            case CONTROL:
                anim.textoFlotante(e.getPosicion(), "¡Aturdido!", Paleta.MAGIA);
                break;
            case MUERTE:
                anim.textoFlotante(e.getPosicion(), "Caído", Paleta.TEXTO_SUAVE);
                anim.onda(e.getPosicion(), 0, Paleta.TEXTO_SUAVE);
                break;
            case SUBIDA_NIVEL:
                anim.textoFlotante(e.getPosicion(), "¡Nivel " + e.getValor() + "!", Paleta.ORO);
                sonido.reproducir(Efecto.NIVEL);
                break;
            case PREMIO:
                anim.onda(e.getPosicion(), 0, Paleta.ORO);
                sonido.reproducir(Efecto.PREMIO);
                premiosPendientes.add(e.getMensaje());
                break;
            case PELIGRO:
                anim.textoFlotante(e.getPosicion(), "¡Atrapado!", Paleta.MAGIA);
                sonido.reproducir(Efecto.ERROR);
                break;
            case DESPLIEGUE:
                anim.onda(e.getPosicion(), 1, Paleta.ACENTO);
                sonido.reproducir(Efecto.HABILIDAD);
                break;
            case TURNO:
                if (partida != null && partida.getFase() == Fase.JUGADOR) {
                    sonido.reproducir(Efecto.TURNO);
                }
                break;
            case VICTORIA:
            case DERROTA:
                temporizadorIA.stop();
                if (!finNotificado) {
                    finNotificado = true;
                    Partida terminada = partida;
                    // Se deja terminar la animación antes de mostrar el resumen.
                    Timer espera = new Timer(900, ev -> app.misionTerminada(terminada));
                    espera.setRepeats(false);
                    espera.start();
                }
                break;
            default:
                break;
        }
    }
}
