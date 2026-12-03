package chronoconflux.modelo.partida;

import chronoconflux.modelo.excepciones.AccionInvalidaException;
import chronoconflux.modelo.excepciones.DespliegueException;
import chronoconflux.modelo.excepciones.HabilidadNoDisponibleException;
import chronoconflux.modelo.excepciones.MovimientoInvalidoException;
import chronoconflux.modelo.excepciones.ObjetivoInvalidoException;
import chronoconflux.modelo.excepciones.PuntosAccionInsuficientesException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.ia.ContextoIA;
import chronoconflux.modelo.objetivos.ContextoObjetivo;
import chronoconflux.modelo.premios.ContextoPremio;
import chronoconflux.modelo.premios.Premio;
import chronoconflux.modelo.tablero.Casilla;
import chronoconflux.modelo.tablero.Coordenada;
import chronoconflux.modelo.tablero.Tablero;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.modelo.unidades.Sinergias;
import chronoconflux.modelo.unidades.TipoEfecto;
import chronoconflux.modelo.unidades.Unidad;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Una misión en juego. Aplica todas las reglas: valida y ejecuta las acciones de las unidades,
 * gestiona el paso de turnos, los peligros, los premios, la experiencia y las condiciones de
 * victoria y derrota. Comunica todo lo que ocurre mediante {@link EventoJuego}.
 * <p>
 * Es el "contexto" que reciben la IA, los premios y los objetivos a través de interfaces
 * pequeñas, para que esos paquetes no dependan de esta clase.
 */
public class Partida implements ContextoIA, ContextoPremio, ContextoObjetivo, Serializable {
    private static final long serialVersionUID = 1L;

    /** Experiencia por usar una habilidad. */
    public static final int XP_HABILIDAD = 5;
    /** Bonus base de puntuación por completar una misión. */
    public static final int BONUS_VICTORIA = 300;

    private final Mision mision;
    private final Tablero tablero;
    private final List<Heroe> heroes = new ArrayList<>();
    private final List<Heroe> reserva = new ArrayList<>();
    private final List<Enemigo> enemigos;
    private final GestorTurnos turnos = new GestorTurnos();

    private EstadoPartida estado = EstadoPartida.EN_CURSO;
    private int energia;
    private int puntos;
    private int enemigosDerrotados;

    /** Los observadores (vista/controlador) no se guardan con la partida. */
    private transient List<ObservadorPartida> observadores;

    /**
     * Crea la partida y coloca a los héroes en la zona de despliegue.
     *
     * @param desplegados     héroes que empiezan en el tablero
     * @param reserva         héroes del equipo que pueden llegar como refuerzo
     * @param energiaRestante energía temporal disponible para refuerzos
     * @throws DespliegueException si no hay casillas de despliegue suficientes
     */
    public Partida(Mision mision, List<Heroe> desplegados, List<Heroe> reserva, int energiaRestante)
            throws DespliegueException {
        if (desplegados.isEmpty()) {
            throw new DespliegueException("Debes desplegar al menos un héroe");
        }
        this.mision = mision;
        this.tablero = mision.getTablero();
        this.enemigos = new ArrayList<>(mision.getEnemigos());
        this.reserva.addAll(reserva);
        this.energia = energiaRestante;
        List<Coordenada> zona = mision.getZonaDespliegue();
        if (zona.size() < desplegados.size()) {
            throw new DespliegueException("La misión solo admite " + zona.size() + " héroes desplegados");
        }
        for (Heroe h : desplegados) {
            Coordenada libre = primeraLibre(zona);
            try {
                tablero.colocar(h, libre);
            } catch (MovimientoInvalidoException e) {
                throw new DespliegueException("No se pudo desplegar a " + h.getNombre() + ": " + e.getMessage());
            }
            heroes.add(h);
        }
    }

    /** Aplica sinergias y abre la primera ronda. */
    public void iniciar() {
        Sinergias.aplicar(heroes);
        turnos.comenzarFase(Fase.JUGADOR, heroes);
        notificar(EventoJuego.info(TipoEvento.TURNO, "Misión " + mision.getNumero() + ": " + mision.getNombre()
                + " — Ronda 1, tu turno"));
    }

    // =================================================================== observadores

    public void agregarObservador(ObservadorPartida o) {
        if (observadores == null) {
            observadores = new ArrayList<>();
        }
        if (!observadores.contains(o)) {
            observadores.add(o);
        }
    }

    public void quitarObservador(ObservadorPartida o) {
        if (observadores != null) {
            observadores.remove(o);
        }
    }

    private void notificar(EventoJuego e) {
        if (observadores == null) {
            return;
        }
        for (ObservadorPartida o : new ArrayList<>(observadores)) {
            o.notificar(e);
        }
    }

    // =================================================================== acciones

    /**
     * Mueve una unidad a una casilla libre dentro de su rango de movimiento (1 PA).
     */
    @Override
    public void moverUnidad(Unidad u, Coordenada destino) throws AccionInvalidaException {
        validarTurno(u);
        if (u.tieneEfecto(TipoEfecto.INMOVILIZADO)) {
            throw new MovimientoInvalidoException(u.getNombreCorto() + " está inmovilizado");
        }
        if (!u.puedeMoverse()) {
            throw new PuntosAccionInsuficientesException(u.getNombreCorto() + " no tiene puntos de acción");
        }
        if (!tablero.dentro(destino)) {
            throw new MovimientoInvalidoException("Destino fuera del tablero");
        }
        int distancia = u.getPosicion().distancia(destino);
        if (distancia == 0) {
            throw new MovimientoInvalidoException(u.getNombreCorto() + " ya está en esa casilla");
        }
        if (distancia > u.getMovimiento()) {
            throw new MovimientoInvalidoException("Destino fuera del rango de movimiento ("
                    + distancia + " > " + u.getMovimiento() + ")");
        }
        Coordenada origen = u.getPosicion();
        tablero.mover(u, destino);
        u.gastarPuntosAccion(1);
        notificar(new EventoJuego(TipoEvento.MOVIMIENTO, u.getNombreCorto() + " salta a " + destino,
                u, origen, destino, distancia));
        procesarEntradaCasilla(u, tablero.getCasilla(destino));
    }

    /** Ataque básico contra un enemigo dentro del alcance (1 PA). */
    @Override
    public void atacar(Unidad atacante, Unidad objetivo) throws AccionInvalidaException {
        validarTurno(atacante);
        if (!atacante.puedeActuar()) {
            throw new PuntosAccionInsuficientesException(atacante.getNombreCorto() + " no puede actuar");
        }
        if (objetivo == null || !objetivo.estaViva() || !atacante.esEnemigoDe(objetivo)) {
            throw new ObjetivoInvalidoException("Objetivo de ataque no válido");
        }
        int distancia = atacante.getPosicion().distancia(objetivo.getPosicion());
        if (distancia > atacante.getAlcance()) {
            throw new ObjetivoInvalidoException(objetivo.getNombreCorto() + " está fuera de alcance ("
                    + distancia + " > " + atacante.getAlcance() + ")");
        }
        atacante.gastarPuntosAccion(1);
        int dano = Combate.calcularDano(atacante, objetivo, tablero);
        int real = objetivo.recibirDano(dano);
        notificar(new EventoJuego(TipoEvento.ATAQUE, atacante.getNombreCorto() + " ataca a "
                + objetivo.getNombreCorto(), atacante, atacante.getPosicion(), objetivo.getPosicion(), real));
        notificar(new EventoJuego(TipoEvento.DANO, objetivo.getNombreCorto() + " recibe " + real + " de daño",
                objetivo, atacante.getPosicion(), objetivo.getPosicion(), real));
        if (!objetivo.estaViva()) {
            procesarCaida(objetivo, atacante);
        }
        verificarFin();
    }

    /**
     * Usa una habilidad activable centrada en una casilla.
     *
     * @throws HabilidadNoDisponibleException si es pasiva o está en enfriamiento
     * @throws ObjetivoInvalidoException      si el centro está fuera de alcance o no hay objetivos
     */
    public void usarHabilidad(Unidad u, Habilidad h, Coordenada centro) throws AccionInvalidaException {
        validarTurno(u);
        if (!u.getHabilidades().contains(h)) {
            throw new HabilidadNoDisponibleException(u.getNombreCorto() + " no conoce esa habilidad");
        }
        if (!h.esActivable()) {
            throw new HabilidadNoDisponibleException(h.getNombre() + " es pasiva");
        }
        if (!h.estaDisponible()) {
            throw new HabilidadNoDisponibleException(h.getNombre() + " se recarga en "
                    + h.getEnfriamientoRestante() + " turno(s)");
        }
        if (!u.puedeActuar() || u.getPuntosAccion() < h.getCostePA()) {
            throw new PuntosAccionInsuficientesException(h.getNombre() + " cuesta " + h.getCostePA() + " PA");
        }
        if (!tablero.dentro(centro) || u.getPosicion().distancia(centro) > h.getAlcance()) {
            throw new ObjetivoInvalidoException("Casilla fuera del alcance de " + h.getNombre());
        }
        List<Unidad> objetivos = objetivosDeHabilidad(u, h, centro);
        if (objetivos.isEmpty()) {
            throw new ObjetivoInvalidoException("No hay objetivos válidos para " + h.getNombre());
        }
        u.gastarPuntosAccion(h.getCostePA());
        h.iniciarEnfriamiento();
        notificar(new EventoJuego(TipoEvento.HABILIDAD, u.getNombreCorto() + " usa «" + h.getNombre() + "»",
                u, u.getPosicion(), centro, objetivos.size()));
        for (Unidad obj : objetivos) {
            int valor = h.aplicar(u, obj);
            notificar(new EventoJuego(tipoEventoDe(h), describirEfecto(h, obj, valor), obj,
                    u.getPosicion(), obj.getPosicion(), valor));
            if (!obj.estaViva()) {
                procesarCaida(obj, u);
            }
        }
        if (u instanceof Heroe) {
            otorgarExperiencia((Heroe) u, XP_HABILIDAD);
        }
        verificarFin();
    }

    /**
     * Despliega como refuerzo a un héroe de la reserva gastando energía temporal.
     */
    public void desplegarRefuerzo(Heroe h) throws AccionInvalidaException {
        if (estado != EstadoPartida.EN_CURSO || turnos.getFase() != Fase.JUGADOR) {
            throw new DespliegueException("Solo puedes pedir refuerzos durante tu turno");
        }
        if (!reserva.contains(h)) {
            throw new DespliegueException(h.getNombreCorto() + " no está en la reserva");
        }
        if (h.getCosteEnergia() > energia) {
            throw new DespliegueException("Energía temporal insuficiente (" + energia + "/" + h.getCosteEnergia() + ")");
        }
        Coordenada libre = primeraLibre(mision.getZonaDespliegue());
        if (libre == null) {
            throw new DespliegueException("La zona de despliegue está ocupada");
        }
        tablero.colocar(h, libre);
        reserva.remove(h);
        heroes.add(h);
        energia -= h.getCosteEnergia();
        Sinergias.aplicar(heroes);
        h.iniciarTurno();
        notificar(new EventoJuego(TipoEvento.DESPLIEGUE, h.getNombreCorto() + " llega a través del tiempo ("
                + h.getCosteEnergia() + " de energía)", h, null, libre, h.getCosteEnergia()));
        procesarEntradaCasilla(h, tablero.getCasilla(libre));
    }

    // =================================================================== turnos

    /** El jugador termina su turno: empieza el turno de la máquina. */
    public void finalizarTurnoJugador() throws AccionInvalidaException {
        if (estado != EstadoPartida.EN_CURSO || turnos.getFase() != Fase.JUGADOR) {
            throw new AccionInvalidaException("No es tu turno");
        }
        turnos.terminarFase(heroes);
        turnos.comenzarFase(Fase.MAQUINA, getEnemigosVivos());
        notificar(EventoJuego.info(TipoEvento.TURNO, "Ronda " + turnos.getRonda() + " — turno de Oblivion Core"));
    }

    /** Ejecuta el turno de un enemigo concreto (el controlador los va llamando con un temporizador). */
    public void ejecutarTurnoEnemigo(Enemigo e) {
        if (estado != EstadoPartida.EN_CURSO || turnos.getFase() != Fase.MAQUINA || !e.estaViva()) {
            return;
        }
        if (e.tieneEfecto(TipoEfecto.ATURDIDO)) {
            notificar(new EventoJuego(TipoEvento.INFO, e.getNombreCorto() + " está aturdido y pierde su turno",
                    e, null, e.getPosicion(), 0));
            return;
        }
        e.actuar(this);
    }

    /** Cierra la ronda: peligros, objetivos, cambio de ronda y comienzo del turno del jugador. */
    public void finalizarTurnoMaquina() {
        if (estado != EstadoPartida.EN_CURSO || turnos.getFase() != Fase.MAQUINA) {
            return;
        }
        turnos.terminarFase(enemigos);
        aplicarPeligrosFinRonda();
        if (estado != EstadoPartida.EN_CURSO) {
            return;
        }
        mision.getObjetivo().alFinalizarRonda(this);
        turnos.avanzarRonda();
        verificarFin();
        if (estado != EstadoPartida.EN_CURSO) {
            return;
        }
        turnos.comenzarFase(Fase.JUGADOR, heroes);
        for (Heroe h : getHeroesVivos()) {
            int curado = h.curar(h.regeneracionInicioTurno());
            if (curado > 0) {
                notificar(new EventoJuego(TipoEvento.CURACION, h.getNombreCorto() + " regenera " + curado + " de vida",
                        h, null, h.getPosicion(), curado));
            }
        }
        notificar(EventoJuego.info(TipoEvento.TURNO, "Ronda " + turnos.getRonda() + " — tu turno"));
    }

    // =================================================================== consultas para la interfaz

    /** Casillas a las que la unidad puede moverse ahora mismo. */
    public List<Coordenada> casillasDeMovimiento(Unidad u) {
        List<Coordenada> lista = new ArrayList<>();
        if (u == null || u.getPosicion() == null || !u.puedeMoverse()) {
            return lista;
        }
        for (Coordenada c : tablero.coordenadasEnRango(u.getPosicion(), u.getMovimiento())) {
            if (tablero.getCasilla(c).estaLibre()) {
                lista.add(c);
            }
        }
        return lista;
    }

    /** Enemigos que la unidad puede atacar ahora mismo. */
    public List<Unidad> objetivosDeAtaque(Unidad u) {
        List<Unidad> lista = new ArrayList<>();
        if (u == null || u.getPosicion() == null || !u.puedeActuar()) {
            return lista;
        }
        for (Coordenada c : tablero.coordenadasEnRango(u.getPosicion(), u.getAlcance())) {
            Unidad otra = tablero.getUnidad(c);
            if (otra != null && otra.estaViva() && u.esEnemigoDe(otra)) {
                lista.add(otra);
            }
        }
        return lista;
    }

    /** Casillas donde puede centrarse la habilidad con al menos un objetivo válido. */
    public List<Coordenada> casillasDeHabilidad(Unidad u, Habilidad h) {
        List<Coordenada> lista = new ArrayList<>();
        if (u == null || u.getPosicion() == null || h == null || !h.estaDisponible()
                || !u.puedeActuar() || u.getPuntosAccion() < h.getCostePA()) {
            return lista;
        }
        List<Coordenada> candidatas = tablero.coordenadasEnRango(u.getPosicion(), h.getAlcance());
        candidatas.add(u.getPosicion());
        for (Coordenada c : candidatas) {
            if (!objetivosDeHabilidad(u, h, c).isEmpty()) {
                lista.add(c);
            }
        }
        return lista;
    }

    /** Unidades afectadas si la habilidad se centra en la casilla dada. */
    public List<Unidad> objetivosDeHabilidad(Unidad u, Habilidad h, Coordenada centro) {
        List<Unidad> lista = new ArrayList<>();
        for (Casilla c : tablero.todasLasCasillas()) {
            Unidad otra = c.getUnidad();
            if (otra == null || !otra.estaViva() || c.getCoordenada().distancia(centro) > h.getRadio()) {
                continue;
            }
            boolean aliado = !u.esEnemigoDe(otra);
            if (aliado == h.afectaAliados()) {
                lista.add(otra);
            }
        }
        return lista;
    }

    // =================================================================== ContextoIA / Premio / Objetivo

    @Override
    public Tablero getTablero() {
        return tablero;
    }

    @Override
    public List<Heroe> getHeroesVivos() {
        List<Heroe> vivos = new ArrayList<>();
        for (Heroe h : heroes) {
            if (h.estaViva()) {
                vivos.add(h);
            }
        }
        return vivos;
    }

    @Override
    public void agregarEnergia(int cantidad) {
        energia += cantidad;
    }

    @Override
    public int getRondasCompletadas() {
        return turnos.getRonda() - 1;
    }

    @Override
    public int contarEnemigosVivos() {
        return getEnemigosVivos().size();
    }

    // =================================================================== getters

    public Mision getMision() {
        return mision;
    }

    public List<Heroe> getHeroes() {
        return Collections.unmodifiableList(heroes);
    }

    public List<Heroe> getReserva() {
        return Collections.unmodifiableList(reserva);
    }

    public List<Enemigo> getEnemigos() {
        return Collections.unmodifiableList(enemigos);
    }

    public List<Enemigo> getEnemigosVivos() {
        List<Enemigo> vivos = new ArrayList<>();
        for (Enemigo e : enemigos) {
            if (e.estaViva()) {
                vivos.add(e);
            }
        }
        return vivos;
    }

    public int getRonda() {
        return turnos.getRonda();
    }

    public Fase getFase() {
        return turnos.getFase();
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public boolean enCurso() {
        return estado == EstadoPartida.EN_CURSO;
    }

    public int getEnergia() {
        return energia;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getEnemigosDerrotados() {
        return enemigosDerrotados;
    }

    // =================================================================== reglas internas

    private void validarTurno(Unidad u) throws AccionInvalidaException {
        if (estado != EstadoPartida.EN_CURSO) {
            throw new AccionInvalidaException("La misión ha terminado");
        }
        if (u == null || !u.estaViva() || u.getPosicion() == null) {
            throw new AccionInvalidaException("La unidad no está en combate");
        }
        boolean turnoHeroes = turnos.getFase() == Fase.JUGADOR;
        if (u.esHeroe() != turnoHeroes) {
            throw new AccionInvalidaException("No es el turno de " + u.getNombreCorto());
        }
    }

    private Coordenada primeraLibre(List<Coordenada> zona) {
        for (Coordenada c : zona) {
            if (tablero.getCasilla(c).estaLibre()) {
                return c;
            }
        }
        return null;
    }

    private void procesarEntradaCasilla(Unidad u, Casilla casilla) {
        if (casilla.getPeligro() != null) {
            String msg = casilla.getPeligro().alEntrar(u);
            if (msg != null) {
                notificar(new EventoJuego(TipoEvento.PELIGRO, msg, u, null, casilla.getCoordenada(), 0));
            }
        }
        if (u instanceof Heroe && casilla.getPremio() != null) {
            Premio premio = casilla.recogerPremio();
            String msg = premio.aplicar((Heroe) u, this);
            Sinergias.aplicar(heroes);
            notificar(new EventoJuego(TipoEvento.PREMIO, msg, u, null, casilla.getCoordenada(), 0));
        }
    }

    private void procesarCaida(Unidad caida, Unidad autor) {
        Coordenada pos = caida.getPosicion();
        tablero.retirar(caida);
        notificar(new EventoJuego(TipoEvento.MUERTE, caida.getNombreCorto() + " ha caído", caida, null, pos, 0));
        if (caida instanceof Enemigo) {
            Enemigo e = (Enemigo) caida;
            enemigosDerrotados++;
            puntos += e.getRecompensaXp();
            if (autor instanceof Heroe) {
                otorgarExperiencia((Heroe) autor, e.getRecompensaXp());
            }
        } else {
            Sinergias.aplicar(heroes);
        }
    }

    private void otorgarExperiencia(Heroe h, int xp) {
        boolean subio = h.ganarExperiencia(xp);
        notificar(new EventoJuego(TipoEvento.EXPERIENCIA, h.getNombreCorto() + " gana " + xp + " XP",
                h, null, h.getPosicion(), xp));
        if (subio) {
            notificar(new EventoJuego(TipoEvento.SUBIDA_NIVEL, h.getNombreCorto() + " sube a nivel " + h.getNivel(),
                    h, null, h.getPosicion(), h.getNivel()));
        }
    }

    private void aplicarPeligrosFinRonda() {
        List<Unidad> todas = new ArrayList<>(getHeroesVivos());
        todas.addAll(getEnemigosVivos());
        for (Unidad u : todas) {
            Casilla c = tablero.getCasilla(u.getPosicion());
            if (c.getPeligro() != null && c.getPeligro().danoFinRonda() > 0) {
                int real = u.recibirDano(c.getPeligro().danoFinRonda());
                notificar(new EventoJuego(TipoEvento.DANO, c.getPeligro().getNombre() + ": " + u.getNombreCorto()
                        + " sufre " + real + " de daño", u, null, u.getPosicion(), real));
                if (!u.estaViva()) {
                    procesarCaida(u, null);
                }
            }
        }
        verificarFin();
    }

    private void verificarFin() {
        if (estado != EstadoPartida.EN_CURSO) {
            return;
        }
        if (getHeroesVivos().isEmpty()) {
            estado = EstadoPartida.DERROTA;
            notificar(EventoJuego.info(TipoEvento.DERROTA, "Todos los héroes han caído. Oblivion Core avanza..."));
            return;
        }
        if (getEnemigosVivos().isEmpty() || mision.getObjetivo().cumplido(this)) {
            estado = EstadoPartida.VICTORIA;
            int bonus = Math.max(50, BONUS_VICTORIA - 10 * getRondasCompletadas()) + 50 * getHeroesVivos().size();
            puntos += bonus;
            notificar(EventoJuego.info(TipoEvento.VICTORIA, "¡Misión completada! +" + bonus + " puntos"));
        }
    }

    private static TipoEvento tipoEventoDe(Habilidad h) {
        switch (h.getTipo()) {
            case DANO_DIRECTO:
                return TipoEvento.DANO;
            case CURACION:
                return TipoEvento.CURACION;
            case CONTROL:
                return TipoEvento.CONTROL;
            default:
                return TipoEvento.BUFF;
        }
    }

    private static String describirEfecto(Habilidad h, Unidad obj, int valor) {
        switch (h.getTipo()) {
            case DANO_DIRECTO:
                return obj.getNombreCorto() + " recibe " + valor + " de daño";
            case CURACION:
                return obj.getNombreCorto() + " recupera " + valor + " de vida";
            case BUFF_ATAQUE:
                return obj.getNombreCorto() + " gana +" + valor + " de ataque";
            case BUFF_DEFENSA:
                return obj.getNombreCorto() + " gana +" + valor + " de defensa";
            case CONTROL:
                return obj.getNombreCorto() + " queda aturdido " + valor + " turno(s)";
            default:
                return obj.getNombreCorto() + " se ve afectado";
        }
    }
}
