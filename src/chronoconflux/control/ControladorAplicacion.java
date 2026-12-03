package chronoconflux.control;

import chronoconflux.modelo.excepciones.ChronoException;
import chronoconflux.modelo.excepciones.DatosInvalidosException;
import chronoconflux.modelo.excepciones.PersistenciaException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.partida.Campana;
import chronoconflux.modelo.partida.EstadoPartida;
import chronoconflux.modelo.partida.Mision;
import chronoconflux.modelo.partida.Partida;
import chronoconflux.modelo.unidades.Enemigo;
import chronoconflux.modelo.unidades.Faccion;
import chronoconflux.modelo.unidades.Heroe;
import chronoconflux.persistencia.EntradaClasificacion;
import chronoconflux.persistencia.GestorGuardado;
import chronoconflux.persistencia.LectorCatalogo;
import chronoconflux.persistencia.LectorMisiones;
import chronoconflux.persistencia.Repositorio;
import chronoconflux.persistencia.Rutas;
import chronoconflux.persistencia.TablaClasificacion;
import chronoconflux.vista.GestorSonido;
import chronoconflux.vista.GestorSonido.Efecto;
import chronoconflux.vista.PanelMenu.Opcion;
import chronoconflux.vista.PanelSeleccionEquipo;
import chronoconflux.vista.VentanaPrincipal;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Controlador principal: carga los datos al iniciar, gestiona la navegación entre pantallas,
 * el flujo de la campaña (selección de equipo, despliegue, misiones, resumen) y la
 * persistencia (guardar, cargar y clasificación).
 */
public class ControladorAplicacion {

    private final GestorSonido sonido = new GestorSonido();
    private final List<String> equipoIds = new ArrayList<>();
    private Repositorio<Heroe> catalogoHeroes;
    private Repositorio<Enemigo> catalogoEnemigos;
    private Map<Faccion, Habilidad> reliquias;
    private TablaClasificacion clasificacion;
    private int totalMisiones;

    private VentanaPrincipal ventana;
    private ControladorPartida controladorPartida;
    private Campana campana;
    private boolean iniciarTrasSeleccion;

    /** Carga los datos y muestra el menú principal. */
    public void iniciar() {
        try {
            catalogoHeroes = LectorCatalogo.cargarHeroes(Rutas.heroes());
            catalogoEnemigos = LectorCatalogo.cargarEnemigos(Rutas.enemigos());
            reliquias = LectorCatalogo.cargarReliquias(Rutas.reliquias());
            totalMisiones = Rutas.contarMisiones();
            if (totalMisiones == 0) {
                throw new DatosInvalidosException("data/misiones", 0, "no se encontró mision1.txt");
            }
        } catch (DatosInvalidosException e) {
            JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos del juego:\n" + e.getMessage()
                            + "\n\nCarpeta buscada: " + Rutas.datos(), "ChronoConflux", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }
        clasificacion = new TablaClasificacion(Rutas.clasificacion());
        try {
            clasificacion.cargar();
        } catch (PersistenciaException e) {
            // Se empieza con una tabla vacía.
        }

        PanelSeleccionEquipo seleccion = new PanelSeleccionEquipo(catalogoHeroes.todos(),
                Campana.MIN_EQUIPO, Campana.MAX_EQUIPO);
        ventana = new VentanaPrincipal(seleccion);
        controladorPartida = new ControladorPartida(this, ventana.getPanelPartida(), sonido);

        ventana.getMenu().alPulsar(Opcion.INICIAR, this::iniciarPartida);
        ventana.getMenu().alPulsar(Opcion.CONTINUAR, this::cargarPartida);
        ventana.getMenu().alPulsar(Opcion.SELECCIONAR_EQUIPO, () -> seleccionarEquipo(false));
        ventana.getMenu().alPulsar(Opcion.INSTRUCCIONES, () -> navegar(VentanaPrincipal.INSTRUCCIONES));
        ventana.getMenu().alPulsar(Opcion.CLASIFICACION, this::verClasificacion);
        ventana.getMenu().alPulsar(Opcion.SONIDO, this::alternarSonido);
        ventana.getMenu().alPulsar(Opcion.SALIR, this::salir);
        ventana.alCerrar(this::salir);
        seleccion.setAlConfirmar(this::equipoConfirmado);
        seleccion.setAlVolver(this::mostrarMenu);
        ventana.getInstrucciones().setAlVolver(this::mostrarMenu);
        ventana.getClasificacion().setAlVolver(this::mostrarMenu);

        mostrarMenu();
        ventana.setVisible(true);
        if (!sonido.isDisponible()) {
            ventana.getMenu().setTextoEquipo("Aviso: no se encontró dispositivo de audio; el juego sonará en silencio.");
        }
    }

    public VentanaPrincipal getVentana() {
        return ventana;
    }

    public ControladorPartida getControladorPartida() {
        return controladorPartida;
    }

    // =================================================================== navegación

    private void navegar(String tarjeta) {
        sonido.reproducir(Efecto.CLIC);
        ventana.mostrar(tarjeta);
    }

    public void mostrarMenu() {
        ventana.getMenu().setContinuarDisponible(GestorGuardado.existe(Rutas.partidaGuardada()));
        ventana.getMenu().setSonidoActivo(sonido.isActivo());
        if (equipoIds.isEmpty()) {
            ventana.getMenu().setTextoEquipo("Equipo: sin seleccionar");
        } else {
            List<String> nombres = new ArrayList<>();
            for (String id : equipoIds) {
                catalogoHeroes.buscar(id).ifPresent(h -> nombres.add(h.getNombreCorto()));
            }
            ventana.getMenu().setTextoEquipo("Equipo: " + String.join(", ", nombres));
        }
        ventana.mostrar(VentanaPrincipal.MENU);
    }

    private void seleccionarEquipo(boolean iniciarDespues) {
        iniciarTrasSeleccion = iniciarDespues;
        ventana.getSeleccion().preseleccionar(equipoIds);
        navegar(VentanaPrincipal.SELECCION);
    }

    private void equipoConfirmado(List<Heroe> plantillas) {
        equipoIds.clear();
        for (Heroe h : plantillas) {
            equipoIds.add(h.getId());
        }
        sonido.reproducir(Efecto.PREMIO);
        if (iniciarTrasSeleccion) {
            iniciarTrasSeleccion = false;
            nuevaCampana();
        } else {
            mostrarMenu();
        }
    }

    private void verClasificacion() {
        List<String[]> filas = new ArrayList<>();
        for (EntradaClasificacion e : clasificacion.getEntradas()) {
            filas.add(new String[]{e.getNombre(), String.valueOf(e.getPuntos()), String.valueOf(e.getMisiones()), e.getFecha()});
        }
        ventana.getClasificacion().mostrar(filas);
        navegar(VentanaPrincipal.CLASIFICACION);
    }

    private void alternarSonido() {
        sonido.setActivo(!sonido.isActivo());
        ventana.getMenu().setSonidoActivo(sonido.isActivo());
        sonido.reproducir(Efecto.CLIC);
    }

    private void salir() {
        if (ventana.confirmar("Salir", "¿Seguro que quieres salir de ChronoConflux?\nEl progreso no guardado se perderá.")) {
            controladorPartida.detener();
            ventana.dispose();
            System.exit(0);
        }
    }

    // =================================================================== campaña

    private void iniciarPartida() {
        if (equipoIds.isEmpty()) {
            seleccionarEquipo(true);
        } else {
            nuevaCampana();
        }
    }

    private void nuevaCampana() {
        List<Heroe> equipo = new ArrayList<>();
        for (String id : equipoIds) {
            catalogoHeroes.buscar(id).ifPresent(h -> equipo.add(new Heroe(h)));
        }
        try {
            campana = new Campana(equipo, totalMisiones);
        } catch (ChronoException e) {
            ventana.error("Equipo no válido", e.getMessage());
            seleccionarEquipo(true);
            return;
        }
        prepararMision();
    }

    /** Muestra el despliegue de la misión actual y arranca el combate. */
    private void prepararMision() {
        int numero = campana.getMisionActual();
        Mision mision;
        try {
            mision = LectorMisiones.cargar(Rutas.mision(numero), numero, catalogoEnemigos, reliquias);
        } catch (DatosInvalidosException e) {
            ventana.error("Error en el mapa", e.getMessage());
            mostrarMenu();
            return;
        }
        int maximo = mision.getZonaDespliegue().size();
        List<Heroe> seleccion = ventana.dialogoDespliegue(mision, numero, campana.getTotalMisiones(),
                campana.getEquipo(), campana.getEnergiaMaxima(), maximo);
        if (seleccion == null) {
            mostrarMenu();
            return;
        }
        try {
            Partida p = campana.iniciarMision(mision, seleccion);
            ventana.mostrar(VentanaPrincipal.PARTIDA);
            controladorPartida.comenzar(p, encabezado());
        } catch (ChronoException e) {
            ventana.error("Despliegue no válido", e.getMessage());
            prepararMision();
        }
    }

    private String encabezado() {
        return "Misión " + campana.getMisionActual() + " de " + campana.getTotalMisiones();
    }

    /** Llamado por el controlador de partida cuando la misión termina. */
    public void misionTerminada(Partida p) {
        if (campana == null || campana.getPartida() != p) {
            return;
        }
        controladorPartida.detener();
        boolean victoria = p.getEstado() == EstadoPartida.VICTORIA;
        sonido.reproducir(victoria ? Efecto.VICTORIA : Efecto.DERROTA);
        campana.registrarResultado();
        StringBuilder resumen = new StringBuilder();
        resumen.append(victoria ? "¡Victoria! La línea temporal se estabiliza.\n\n" : "Derrota... Oblivion Core devora esta realidad.\n\n");
        resumen.append("Puntos de la misión: ").append(p.getPuntos())
                .append("\nEnemigos derrotados: ").append(p.getEnemigosDerrotados())
                .append("\nRondas: ").append(p.getRondasCompletadas())
                .append("\nPuntuación total: ").append(campana.getPuntuacion()).append("\n\nHéroes:\n");
        for (Heroe h : campana.getEquipo()) {
            resumen.append(" • ").append(h.getNombreCorto()).append(" — nivel ").append(h.getNivel())
                    .append(", ").append(h.getExperienciaTotal()).append(" XP")
                    .append(h.tieneReliquia() ? ", con reliquia" : "").append('\n');
        }
        if (victoria && !campana.estaTerminada()) {
            resumen.append("\nLa energía temporal máxima sube a ").append(campana.getEnergiaMaxima())
                    .append(".\nLos héroes se recuperan por completo.\nProgreso guardado automáticamente.");
            guardarSilencioso();
            ventana.informar(victoria ? "Misión completada" : "Misión fallida", resumen.toString());
            prepararMision();
            return;
        }
        if (campana.esVictoriaFinal()) {
            resumen.append("\n¡Has cerrado todas las fracturas! Oblivion Core retrocede al vacío.");
        }
        ventana.informar(victoria ? "¡Campaña completada!" : "Fin de la campaña", resumen.toString());
        registrarClasificacion();
        GestorGuardado.borrar(Rutas.partidaGuardada());
        campana = null;
        verClasificacion();
    }

    private void registrarClasificacion() {
        String nombre = ventana.pedirTexto("Tabla de clasificación",
                "Puntuación: " + campana.getPuntuacion() + "\nNombre del Conductor Temporal:", "Conductor");
        EntradaClasificacion entrada = new EntradaClasificacion(nombre == null ? "Anónimo" : nombre,
                campana.getPuntuacion(), campana.getMisionesCompletadas(), LocalDate.now().toString());
        int posicion = clasificacion.agregar(entrada);
        try {
            clasificacion.guardar();
        } catch (PersistenciaException e) {
            ventana.error("Clasificación", e.getMessage());
        }
        if (posicion > 0) {
            sonido.reproducir(Efecto.NIVEL);
        }
    }

    /** Guardado manual desde la partida. */
    public void guardarPartida() {
        if (campana == null || !controladorPartida.puedeInteractuar()) {
            return;
        }
        try {
            GestorGuardado.guardar(campana, Rutas.partidaGuardada());
            sonido.reproducir(Efecto.PREMIO);
            ventana.getPanelPartida().agregarRegistro("Partida guardada en " + Rutas.mostrar(Rutas.partidaGuardada()));
            ventana.getPanelPartida().mostrarAviso("Partida guardada");
        } catch (PersistenciaException e) {
            ventana.error("Guardar", e.getMessage());
        }
    }

    private void guardarSilencioso() {
        try {
            GestorGuardado.guardar(campana, Rutas.partidaGuardada());
        } catch (PersistenciaException e) {
            ventana.error("Autoguardado", e.getMessage());
        }
    }

    private void cargarPartida() {
        try {
            campana = GestorGuardado.cargar(Rutas.partidaGuardada());
        } catch (PersistenciaException e) {
            ventana.error("Cargar partida", e.getMessage());
            mostrarMenu();
            return;
        }
        sonido.reproducir(Efecto.CLIC);
        equipoIds.clear();
        for (Heroe h : campana.getEquipo()) {
            equipoIds.add(h.getId());
        }
        Partida p = campana.getPartida();
        if (p != null && p.enCurso()) {
            ventana.mostrar(VentanaPrincipal.PARTIDA);
            controladorPartida.comenzar(p, encabezado());
            ventana.getPanelPartida().agregarRegistro("Partida cargada: ronda " + p.getRonda() + ".");
        } else {
            prepararMision();
        }
    }

    /** Botón «Menú» durante la partida. */
    public void abandonarPartida() {
        if (ventana.confirmar("Volver al menú", "¿Abandonar la misión actual?\nPodrás continuarla si la guardaste antes.")) {
            controladorPartida.detener();
            campana = null;
            mostrarMenu();
        }
    }
}
