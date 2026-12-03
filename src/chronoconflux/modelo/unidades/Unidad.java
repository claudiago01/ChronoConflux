package chronoconflux.modelo.unidades;

import chronoconflux.modelo.Identificable;
import chronoconflux.modelo.excepciones.PuntosAccionInsuficientesException;
import chronoconflux.modelo.habilidades.Habilidad;
import chronoconflux.modelo.tablero.Coordenada;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Unidad abstracta del tablero. Reúne el estado y las reglas comunes a héroes y enemigos:
 * vida, estadísticas, puntos de acción, efectos temporales y habilidades.
 * <p>
 * Invariantes: {@code 0 <= vida <= vidaMax}, {@code 0 <= puntosAccion <= PA_POR_TURNO}.
 * Los atributos son privados y solo se modifican mediante métodos que respetan las reglas.
 */
public abstract class Unidad implements Identificable, Serializable {
    private static final long serialVersionUID = 1L;

    /** Puntos de acción por turno definidos en las reglas del juego. */
    public static final int PA_POR_TURNO = 2;

    private final String id;
    private final String nombre;
    private final String descripcion;
    private final Faccion faccion;
    private final Rol rol;
    private final int movimiento;
    private final int alcance;

    private int vidaMax;
    private int vida;
    private int ataqueBase;
    private int defensaBase;
    private int puntosAccion;
    private Coordenada posicion;

    private final List<EfectoTemporal> efectos = new ArrayList<>();
    private final List<Habilidad> habilidades = new ArrayList<>();

    protected Unidad(String id, String nombre, String descripcion, Faccion faccion, Rol rol,
                     int vida, int ataque, int defensa, int movimiento, int alcance,
                     List<Habilidad> habilidadesIniciales) {
        if (vida <= 0 || ataque < 0 || defensa < 0 || movimiento < 0 || alcance < 1) {
            throw new IllegalArgumentException("Estadísticas inválidas para " + nombre);
        }
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.faccion = faccion;
        this.rol = rol;
        this.vidaMax = vida;
        this.vida = vida;
        this.ataqueBase = ataque;
        this.defensaBase = defensa;
        this.movimiento = movimiento;
        this.alcance = alcance;
        this.habilidades.addAll(habilidadesIniciales);
    }

    /** Constructor de copia: crea una instancia nueva a partir de una plantilla del catálogo. */
    protected Unidad(Unidad plantilla, String nuevoId) {
        this(nuevoId, plantilla.nombre, plantilla.descripcion, plantilla.faccion, plantilla.rol,
                plantilla.vidaMax, plantilla.ataqueBase, plantilla.defensaBase,
                plantilla.movimiento, plantilla.alcance, copiarHabilidades(plantilla.habilidades));
    }

    private static List<Habilidad> copiarHabilidades(List<Habilidad> originales) {
        List<Habilidad> copias = new ArrayList<>();
        for (Habilidad h : originales) {
            copias.add(h.copiar());
        }
        return copias;
    }

    // ------------------------------------------------------------------ consultas

    @Override
    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    /** Nombre corto (antes de la coma) para etiquetas del tablero. */
    public String getNombreCorto() {
        int coma = nombre.indexOf(',');
        return coma > 0 ? nombre.substring(0, coma) : nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Faccion getFaccion() {
        return faccion;
    }

    public Rol getRol() {
        return rol;
    }

    public int getVida() {
        return vida;
    }

    public int getVidaMax() {
        return vidaMax;
    }

    public int getAtaqueBase() {
        return ataqueBase;
    }

    public int getDefensaBase() {
        return defensaBase;
    }

    public int getMovimiento() {
        return movimiento;
    }

    public int getAlcance() {
        return alcance;
    }

    public int getPuntosAccion() {
        return puntosAccion;
    }

    public Coordenada getPosicion() {
        return posicion;
    }

    /** Solo debe llamarlo el Tablero para mantener la coherencia casilla-unidad. */
    public void setPosicion(Coordenada posicion) {
        this.posicion = posicion;
    }

    /** Ataque efectivo: base + bonificaciones temporales, multiplicado por el modificador de daño. */
    public int getAtaque() {
        int total = ataqueBase + sumaEfectos(TipoEfecto.BUFF_ATAQUE);
        return (int) Math.round(total * getMultiplicadorDano());
    }

    /** Defensa efectiva: base + bonificaciones temporales + bonus propios de la subclase. */
    public int getDefensa() {
        return defensaBase + sumaEfectos(TipoEfecto.BUFF_DEFENSA) + bonusDefensaExtra();
    }

    /** Gancho polimórfico: los héroes lo redefinen para aplicar la sinergia futurista. */
    public double getMultiplicadorDano() {
        return 1.0;
    }

    /** Gancho polimórfico: los héroes lo redefinen para aplicar la sinergia mística. */
    public double getMultiplicadorPotencia() {
        return 1.0;
    }

    /** Gancho polimórfico: los héroes lo redefinen para aplicar la sinergia medieval. */
    protected int bonusDefensaExtra() {
        return 0;
    }

    public boolean estaViva() {
        return vida > 0;
    }

    public boolean tieneEfecto(TipoEfecto tipo) {
        for (EfectoTemporal e : efectos) {
            if (e.getTipo() == tipo) {
                return true;
            }
        }
        return false;
    }

    public boolean puedeActuar() {
        return estaViva() && puntosAccion > 0 && !tieneEfecto(TipoEfecto.ATURDIDO);
    }

    public boolean puedeMoverse() {
        return puedeActuar() && movimiento > 0 && !tieneEfecto(TipoEfecto.INMOVILIZADO);
    }

    public List<EfectoTemporal> getEfectos() {
        return Collections.unmodifiableList(efectos);
    }

    public List<Habilidad> getHabilidades() {
        return Collections.unmodifiableList(habilidades);
    }

    /** @return {@code true} si es un héroe del jugador; {@code false} si pertenece a la máquina. */
    public abstract boolean esHeroe();

    /** @return {@code true} si ambas unidades pertenecen a bandos distintos. */
    public boolean esEnemigoDe(Unidad otra) {
        return esHeroe() != otra.esHeroe();
    }

    // ------------------------------------------------------------------ modificadores

    /**
     * Aplica daño respetando el invariante de vida.
     *
     * @return daño realmente recibido
     */
    public int recibirDano(int cantidad) {
        int real = Math.min(vida, Math.max(0, cantidad));
        vida -= real;
        return real;
    }

    /**
     * Cura sin superar la vida máxima. Las unidades caídas no se curan.
     *
     * @return vida realmente recuperada
     */
    public int curar(int cantidad) {
        if (!estaViva() || cantidad <= 0) {
            return 0;
        }
        int real = Math.min(vidaMax - vida, cantidad);
        vida += real;
        return real;
    }

    /** Restaura la vida al máximo y elimina efectos y enfriamientos (entre misiones). */
    public void restaurar() {
        vida = vidaMax;
        efectos.clear();
        puntosAccion = 0;
        posicion = null;
        for (Habilidad h : habilidades) {
            h.reiniciarEnfriamiento();
        }
    }

    /**
     * Consume puntos de acción.
     *
     * @throws PuntosAccionInsuficientesException si no hay suficientes
     */
    public void gastarPuntosAccion(int cantidad) throws PuntosAccionInsuficientesException {
        if (cantidad > puntosAccion) {
            throw new PuntosAccionInsuficientesException(nombre + " necesita " + cantidad
                    + " PA y solo tiene " + puntosAccion);
        }
        puntosAccion -= cantidad;
    }

    /**
     * Agrega un efecto. Un mismo tipo no se acumula: se conserva el de mayor valor y duración.
     */
    public void agregarEfecto(EfectoTemporal nuevo) {
        Iterator<EfectoTemporal> it = efectos.iterator();
        while (it.hasNext()) {
            EfectoTemporal e = it.next();
            if (e.getTipo() == nuevo.getTipo()) {
                if (e.getValor() >= nuevo.getValor() && e.getTurnosRestantes() >= nuevo.getTurnosRestantes()) {
                    return;
                }
                it.remove();
            }
        }
        efectos.add(nuevo);
    }

    /** Comienzo del turno del bando: recarga PA salvo que esté aturdido. */
    public void iniciarTurno() {
        puntosAccion = tieneEfecto(TipoEfecto.ATURDIDO) ? 0 : PA_POR_TURNO;
    }

    /** Final del turno del bando: descuenta duraciones de efectos y enfriamientos. */
    public void finalizarTurno() {
        puntosAccion = 0;
        Iterator<EfectoTemporal> it = efectos.iterator();
        while (it.hasNext()) {
            EfectoTemporal e = it.next();
            e.reducir();
            if (e.haExpirado()) {
                it.remove();
            }
        }
        for (Habilidad h : habilidades) {
            h.reducirEnfriamiento();
        }
    }

    /**
     * Vida que la unidad recupera al comenzar su turno (habilidades pasivas).
     * Las subclases pueden ampliarlo.
     */
    public int regeneracionInicioTurno() {
        int total = 0;
        for (Habilidad h : habilidades) {
            total += h.efectoPasivo(this);
        }
        return total;
    }

    protected final void agregarHabilidad(Habilidad habilidad) {
        habilidades.add(habilidad);
    }

    /** Mejora permanente de estadísticas (fragmentos de realidad y subidas de nivel). */
    protected void mejorar(int vidaExtra, int ataqueExtra, int defensaExtra) {
        vidaMax += vidaExtra;
        if (vidaExtra > 0 && estaViva()) {
            vida += vidaExtra;
        }
        ataqueBase += ataqueExtra;
        defensaBase += defensaExtra;
    }

    private int sumaEfectos(TipoEfecto tipo) {
        int suma = 0;
        for (EfectoTemporal e : efectos) {
            if (e.getTipo() == tipo) {
                suma += e.getValor();
            }
        }
        return suma;
    }

    @Override
    public String toString() {
        return nombre + " [" + vida + "/" + vidaMax + " PV, PA " + puntosAccion + "]";
    }
}
