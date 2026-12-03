# ChronoConflux: Fractures of Eternity — Curso 2026-2027

**Equipo:** _[Nombre del equipo]_ · **Integrantes:** _[Integrante 1]_, _[Integrante 2]_, _[Integrante 3]_ · **Grupo:** _[Grupo]_ · **Asignatura:** Diseño y Programación Orientada a Objetos (DPOO) · **Profesor:** Randy Reyna Hernández · **Universidad de Matanzas** · **Repositorio:** _[URL del repositorio en GitHub]_

> Juego de estrategia por turnos en un tablero 2D, escrito en Java usando solo la biblioteca estándar del JDK (Swing, Java Sound y serialización).

---

## Descripción del juego

**Género.** Estrategia táctica por turnos sobre un tablero de 8 × 8 casillas, con elementos de rol: experiencia, niveles, mejoras permanentes y habilidades especiales.

**Temática e historia.** Una entidad llamada **Oblivion Core** está fracturando la línea temporal para borrar la historia. Los **Conductores Temporales**, héroes sacados de cuatro eras distintas, cruzan las grietas para detenerla. Hay cuatro facciones jugables, **Antiguo**, **Medieval**, **Futurista** y **Místico**, con tres héroes cada una. Se enfrentan a las fuerzas corrompidas de Oblivion: Antiguos corrompidos, Futuristas hostiles y Místicos oscuros. Cada facción tiene su propio color: tonos tierra para los antiguos, azul real para los medievales, neón cian para los futuristas y violeta para los místicos. Cada unidad se dibuja con una figura geométrica distinta según su rol: rombo para el control, círculo para el daño, cuadrado redondeado para el tanque y hexágono para el soporte.

**Cómo se juega.**

1. En el menú principal se **recluta un equipo de 3 a 5 héroes** de entre los 12 del catálogo. Si se juntan héroes de la misma facción se activan **sinergias**:

   | Facción | Sinergia | 2 héroes | 3 héroes |
   |---|---|---|---|
   | Antiguo | Vigor Ancestral | regenera 2 PV por turno | regenera 4 PV por turno |
   | Medieval | Juramento de Caballería | +1 defensa | +2 defensa |
   | Futurista | Red Tecnológica | +8 % de daño | **+15 % de daño tecnológico** |
   | Místico | Resonancia Arcana | +15 % de potencia de habilidades | +30 % de potencia de habilidades |

2. Antes de cada misión se **despliegan** héroes en la zona marcada. Cada héroe cuesta **energía temporal**: la campaña empieza con 10 de energía máxima y gana +2 por cada misión superada. La energía que sobra queda en **reserva** y sirve para llamar refuerzos a mitad de la misión.
3. Cada turno, todos los héroes tienen **2 puntos de acción (PA)**. Moverse, atacar o usar una habilidad cuesta PA. Un héroe **salta** a cualquier casilla libre que esté dentro de su movimiento (distancia Manhattan; los muros y el agua no se pueden ocupar). Ataca a los enemigos que tenga dentro de su alcance.
4. El terreno da defensa (bosque +1, ruinas +2). Hay tres **peligros**: la *tormenta temporal* hace 6 de daño al final de cada ronda, la *grieta de realidad* inmoviliza durante un turno y la *zona de energía inestable* reduce el ataque un 30 %.
5. Al pisar una gema se recoge un **premio**. El *Fragmento de Realidad* da una mejora permanente de vida, ataque o defensa. El *Vial de Energía Temporal* da +4 de energía. La *Reliquia de Facción* enseña una segunda habilidad propia de la facción.
6. Al terminar el turno del jugador actúa la **máquina**. Cada enemigo sigue su propio comportamiento: *perseguir*, *mantener distancia* o *defender una posición*.
7. Las misiones se ganan al cumplir el **objetivo**: eliminar a todos los enemigos, sobrevivir N rondas o capturar el Núcleo. Se pierden si **caen todos los héroes**.

**Modo de juego.** Un jugador contra la máquina, en una **campaña de 3 misiones** con dificultad creciente:

| Misión | Nombre | Objetivo | Enemigos | Novedades |
|---|---|---|---|---|
| 1 | Ruinas del Primer Eón | Eliminar a todos los enemigos | 3 | Tutorial con consejos progresivos, terreno, tormenta, premios |
| 2 | Laboratorio del Futuro Roto | Capturar el Núcleo (fila 1, columna 6) durante 2 rondas | 5 | Grietas, zona inestable, primera Reliquia |
| 3 | Umbral de Oblivion | Sobrevivir 7 rondas | 6 (incluido el Heraldo) | Todos los peligros y el enemigo más fuerte |

La partida se puede **guardar y continuar** en cualquier momento. La puntuación final entra en una **tabla de clasificación** con los 10 mejores resultados.

**Público y tono.** Pensado para jugadores a partir de 12 años, tanto principiantes en la estrategia por turnos como jugadores con experiencia. Tono épico y de ciencia ficción, sin violencia explícita: las unidades "caen" y se desvanecen. La primera misión enseña las reglas con consejos que aparecen poco a poco.

---

## Requisitos del sistema

| Requisito | Valor |
|---|---|
| JDK | **Java 11 o superior** (el código se compila con `--release 11`). Probado con **Oracle JDK 21.0.11** |
| Sistema operativo | Probado en **Windows 11 Home (10.0.26300)**. Por ser Java + Swing también debería funcionar en Linux y macOS, donde hay scripts `.sh` |
| Memoria RAM | 2 GB |
| Resolución | Mínima **1280 × 800**; la ventana mide 1240 × 860 y se puede redimensionar |
| Audio | Opcional. Si no hay dispositivo de sonido, el juego sigue sin efectos y no da error |
| Dependencias externas | **Ninguna**: solo la biblioteca estándar (Swing/AWT, `javax.sound.sampled`, `java.io`/`java.nio`) |
| Espacio en disco | Menos de 5 MB (código, datos y capturas) |
| IDE (opcional) | IntelliJ IDEA, NetBeans, Eclipse o VS Code con *Extension Pack for Java*. También se puede usar solo la terminal |

---

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone [URL del repositorio]
cd ChronoConflux
```

### 2. Estructura de carpetas

```
ChronoConflux/
├── src/chronoconflux/
│   ├── app/            Main (juego) y DemoConsola (fases 1-3 por consola)
│   ├── control/        Controladores (MVC): aplicación y partida
│   ├── vista/          Interfaz Swing: ventanas, paneles, animación y sonido
│   ├── persistencia/   Lectura de catálogos/misiones, guardado, clasificación, Repositorio<T>
│   └── modelo/         Dominio, sin dependencias de la interfaz
│       ├── tablero/  unidades/  habilidades/  ia/  premios/
│       └── peligros/ objetivos/ partida/  excepciones/
├── data/               Datos del juego en texto (UTF-8, separador ';')
│   ├── heroes.txt  enemigos.txt  reliquias.txt
│   └── misiones/mision1.txt  mision2.txt  mision3.txt
├── test/chronoconflux/ Pruebas automáticas (35 casos) y generador de capturas
├── docs/
│   ├── plantuml/       Fuentes .puml de los diagramas
│   ├── diagrams/       Diagramas renderizados (PNG)
│   └── img/            Capturas de pantalla
├── compilar / ejecutar / pruebas / demo-consola  (.bat y .sh)
├── renderizar-diagramas.sh
├── LICENSE
└── README.md
```

### 3. Compilar y ejecutar

**Con los scripts** (desde la carpeta raíz del proyecto):

| Acción | Windows | Linux / macOS |
|---|---|---|
| Compilar | `compilar.bat` | `sh compilar.sh` |
| Jugar | `ejecutar.bat` | `sh ejecutar.sh` |
| Pruebas automáticas | `pruebas.bat` | `sh pruebas.sh` |
| Demostración por consola (fases 1-3) | `demo-consola.bat` | `sh demo-consola.sh` |

**A mano con `javac`/`java`:**

```bash
# Linux / macOS / Git Bash
find src -name "*.java" > fuentes.txt
javac --release 11 -encoding UTF-8 -d out @fuentes.txt
java -cp out chronoconflux.app.Main
```

```bat
:: Windows (cmd)
dir /s /b src\*.java > fuentes.txt
javac --release 11 -encoding UTF-8 -d out @fuentes.txt
java -cp out chronoconflux.app.Main
```

**Desde un IDE:** se abre la carpeta `ChronoConflux` como proyecto, se marca `src` como carpeta de fuentes (y `test` como carpeta de pruebas), se configura la codificación en UTF-8 y se ejecuta `chronoconflux.app.Main`. **El directorio de trabajo debe ser la raíz del proyecto** para que se encuentre `data/`.

### 4. Carga de datos

Al arrancar, el juego busca la carpeta `data/` en este orden:

1. la propiedad del sistema `-Dchrono.home=<ruta>`;
2. el directorio de trabajo actual;
3. la carpeta desde la que se cargaron las clases y sus carpetas padre.

Los catálogos se leen con `LectorCatalogo` y las misiones con `LectorMisiones`. Si un archivo tiene un formato incorrecto, se muestra un mensaje con el **archivo y la línea exacta** del error (`DatosInvalidosException`). Las partidas guardadas y la clasificación se escriben en `saves/`, que se crea automáticamente.

### 5. Solución de problemas

| Problema | Solución |
|---|---|
| `javac` no se reconoce | Instalar un JDK (no solo el JRE) y añadir su carpeta `bin` al `PATH` |
| Error al cargar `data/` al arrancar | Ejecutar desde la raíz del proyecto o usar `java -Dchrono.home=RUTA -cp out chronoconflux.app.Main` |
| Tildes raras en la consola (demo/pruebas) | En Windows, ejecutar `chcp 65001` antes; los scripts ya usan `-Dstdout.encoding=UTF-8` |
| No hay sonido | Comprobar el dispositivo de audio; se puede silenciar o activar desde el menú (*Sonido*) |
| `UnsupportedClassVersionError` | Se está usando un Java anterior a 11; actualizar el JDK |
| La partida guardada no carga tras cambiar el código | Las clases serializadas cambiaron: borrar `saves/partida.sav` |

Los pasos son reproducibles: no se descarga nada y no hace falta configurar nada fuera del JDK.

---

## Diseño orientado a objetos

### Arquitectura y paquetes

El proyecto sigue el patrón **Modelo-Vista-Controlador** en cinco paquetes de primer nivel:

| Paquete | Responsabilidad | Depende de |
|---|---|---|
| `modelo` | Reglas del juego: tablero, unidades, habilidades, IA, premios, peligros, objetivos, turnos, campaña, excepciones | Nadie (solo el JDK) |
| `persistencia` | Lectura de los archivos de texto, guardado y carga por serialización, tabla de clasificación, `Repositorio<T>` | `modelo` |
| `vista` | Ventanas y paneles Swing, dibujo del tablero, animaciones, sonido sintetizado | `modelo` (solo para leerlo) |
| `control` | Traduce la entrada del usuario en acciones del modelo, programa los turnos de la IA, coordina el flujo de pantallas | `modelo`, `vista`, `persistencia` |
| `app` | Puntos de entrada `Main` (juego gráfico) y `DemoConsola` | `control`, `vista`, `persistencia` |

**Por qué el modelo no depende de la vista.** Toda la lógica (validar un movimiento, calcular el daño, decidir la victoria) se puede usar y probar sin ventana. Así funcionan la `DemoConsola` y las 35 pruebas automáticas. Cuando algo cambia, el modelo **no llama a la interfaz**: emite un `EventoJuego` a los `ObservadorPartida` registrados (patrón **Observer**). El `ControladorPartida` lo recibe y decide qué animar y qué sonido reproducir. La vista tampoco conoce a los controladores: expone las interfaces `OyenteTablero` y `OyenteAcciones`, que el control implementa. Por eso se podría sustituir Swing por otra interfaz sin tocar el modelo.

### Clases principales

| Clase | Responsabilidad |
|---|---|
| `Partida` | Una misión en curso: valida y ejecuta las acciones, aplica premios y peligros, ejecuta el turno de la IA, comprueba la victoria o la derrota y notifica eventos |
| `Campana` | Secuencia de misiones, equipo reclutado, energía máxima, puntuación acumulada |
| `Tablero`, `Casilla`, `Coordenada` | Rejilla de 8 × 8, ocupación (una unidad por casilla), terreno, distancia Manhattan |
| `Unidad` (abstracta), `Heroe`, `Enemigo` | Estadísticas, PA, efectos temporales, habilidades, experiencia (héroe) o comportamiento (enemigo) |
| `Habilidad` + `TipoHabilidad` | Habilidades construidas a partir del **tipo + valores** leídos del catálogo |
| `ComportamientoIA` | Estrategia de cada enemigo |
| `GestorTurnos` | Ronda, fase (jugador o máquina), inicio y fin de turno de cada bando |
| `ControladorPartida` | Estados de la interacción (mover, atacar, apuntar habilidad), temporizador de la IA |
| `PanelTablero` + `Animador` | Dibujo del tablero, marcas de alcance y animaciones con `javax.swing.Timer` |

### Herencia y polimorfismo

* `Unidad` es **abstracta** y la heredan `Heroe` y `Enemigo`. `getAtaque()` y `getDefensa()` llaman a métodos gancho (`getMultiplicadorDano()`, `bonusDefensaExtra()`) que `Heroe` redefine para aplicar las sinergias. `regeneracionInicioTurno()` también es polimórfico.
* `HabilidadBase` (abstracta) implementa lo común de las habilidades (enfriamiento, coste, alcance, radio). Seis subclases redefinen `aplicar(usuario, objetivo)`: `DanoDirecto`, `Curacion`, `BuffDefensa`, `BuffAtaque`, `Pasiva` y `Control`. La `Partida` invoca `h.aplicar(...)` sin saber de qué tipo es la habilidad.
* `ComportamientoBase` (abstracta) da utilidades a `Perseguir`, `MantenerDistancia` y `DefenderPosicion`. El enemigo solo llama a `comportamiento.actuar(this, contexto)` (patrón **Strategy**).
* Las excepciones forman una jerarquía con `ChronoException` en la raíz. La vista atrapa `AccionInvalidaException` de forma genérica y muestra su mensaje.

```java
// Partida.usarHabilidad: polimorfismo sobre la interfaz Habilidad
for (Unidad obj : objetivos) {
    int valor = h.aplicar(u, obj);          // DanoDirecto, Curacion, Control...
    notificar(new EventoJuego(tipoEventoDe(h), describirEfecto(h, obj, valor), obj,
            u.getPosicion(), obj.getPosicion(), valor));
    if (!obj.estaViva()) {
        procesarCaida(obj, u);
    }
}
```

**Personajes sin una clase por personaje.** Los 12 héroes y 6 enemigos son instancias de `Heroe` y `Enemigo` configuradas desde `data/*.txt`. La habilidad de cada héroe se crea con el **método fábrica** `TipoHabilidad.crear(nombre, descripcion, potencia, alcance, radio, duracion, costePA, enfriamiento)`. Así, *Neon-7* y *Tahmuk* comparten la clase `DanoDirecto` con valores distintos. Para añadir un héroe basta con añadir una línea al archivo.

### Interfaces

| Interfaz | Implementaciones | Por qué interfaz y no clase abstracta |
|---|---|---|
| `Habilidad` | `HabilidadBase` y sus 6 subclases | La `Partida` y la vista solo necesitan el **contrato**. La parte común está en `HabilidadBase`, pero una habilidad futura que no siga ese esquema podría implementar la interfaz directamente |
| `ComportamientoIA` | `Perseguir`, `MantenerDistancia`, `DefenderPosicion` | Estrategia intercambiable en tiempo de ejecución. Se asigna desde el catálogo con `TipoComportamiento.crear()` |
| `Premio` | `FragmentoRealidad`, `VialEnergia`, `ReliquiaFaccion` | Los premios no comparten estado. Solo comparten la operación `aplicar(heroe, contexto)` |
| `Peligro` | `TormentaTemporal`, `GrietaRealidad`, `ZonaInestable` | Usa **métodos `default`** (`alEntrar`, `danoFinRonda`, `modificadorAtaque`): cada peligro redefine solo lo que le afecta |
| `ObjetivoMision` | `EliminarEnemigos`, `SobrevivirRondas`, `CapturarPosicion` | El tipo de objetivo de cada misión se elige desde su archivo de texto |
| `ContextoIA`, `ContextoPremio`, `ContextoObjetivo` | `Partida` | **Inversión de dependencias**: la IA, los premios y los objetivos solo ven las operaciones mínimas que necesitan, no toda la `Partida` |
| `ObservadorPartida` | `ControladorPartida` | Patrón Observer: separa el modelo de la presentación |
| `Identificable` | `Unidad` | Permite que `Repositorio<T extends Identificable>` indexe cualquier entidad por su id |
| `OyenteTablero`, `OyenteAcciones` | `ControladorPartida` | La vista avisa de los clics y las teclas sin conocer al controlador |

### Encapsulamiento

* Todos los atributos son `private`. Las modificaciones pasan por métodos que **validan**: `recibirDano` no deja la vida por debajo de 0, `curar` no supera la vida máxima y `gastarPuntosAccion` lanza `PuntosAccionInsuficientesException`.
* `Casilla.setUnidad` es de **paquete**: solo el `Tablero` puede ocupar o desocupar casillas, lo que garantiza la regla de una unidad por casilla.
* Las colecciones se exponen como `Collections.unmodifiableList(...)`. `Coordenada` y `EventoJuego` son **inmutables**.
* `Unidad.agregarHabilidad` es `protected final`: las subclases pueden usarlo, pero no redefinirlo.

### Genéricos

* `Repositorio<T extends Identificable>` es un almacén genérico que se usa para el catálogo de héroes (`Repositorio<Heroe>`) y de enemigos (`Repositorio<Enemigo>`). Tiene `agregar` (rechaza ids duplicados), `buscar` (devuelve `Optional<T>`), `filtrar(Predicate<? super T>)` y `ordenados(Comparator<? super T>)`.
* Hay un método genérico `<E extends Enum<E>> E enumerado(Class<E>, String, ...)` en los lectores, que convierte el texto a cualquier enumerado e informa de la línea si falla.
* `GestorTurnos.comenzarFase(Fase, List<? extends Unidad>)` usa un comodín para trabajar igual con `List<Heroe>` que con `List<Enemigo>`.

```java
public class Repositorio<T extends Identificable> implements Iterable<T> {
    private final Map<String, T> elementos = new LinkedHashMap<>();

    public void agregar(T elemento) {
        if (elementos.containsKey(elemento.getId())) {
            throw new IllegalArgumentException("Id duplicado: " + elemento.getId());
        }
        elementos.put(elemento.getId(), elemento);
    }

    public Optional<T> buscar(String id) {
        return Optional.ofNullable(elementos.get(id));
    }

    public List<T> ordenados(Comparator<? super T> comparador) {
        List<T> lista = new ArrayList<>(elementos.values());
        lista.sort(comparador);
        return lista;
    }
}
```

### Excepciones de dominio

```
Exception
└── ChronoException
    ├── AccionInvalidaException
    │   ├── MovimientoInvalidoException        casilla ocupada, intransitable, fuera de rango o inmovilizado
    │   ├── ObjetivoInvalidoException          fuera de alcance o atacar a un aliado
    │   ├── PuntosAccionInsuficientesException sin PA
    │   ├── HabilidadNoDisponibleException     habilidad en enfriamiento o pasiva
    │   └── DespliegueException                equipo sin energía suficiente o sin zona libre
    ├── DatosInvalidosException                archivo y línea del error de formato
    └── PersistenciaException                  error al guardar o cargar
```

Son **excepciones comprobadas** porque representan situaciones previsibles del juego que el llamador debe tratar. Cuando se lanza una, el estado no cambia: se valida todo antes de modificar nada. En la interfaz se traducen a un aviso en pantalla y un sonido de error.

### Archivos y persistencia

| Archivo | Formato | Clase |
|---|---|---|
| `data/heroes.txt`, `enemigos.txt`, `reliquias.txt` | Texto UTF-8, campos separados por `;`, comentarios con `#` | `LectorCatalogo` |
| `data/misiones/misionN.txt` | Pares `clave=valor` y un mapa de 8 × 8 símbolos | `LectorMisiones` |
| `saves/partida.sav` | **Serialización estándar** (`ObjectOutputStream`) de la `Campana` completa, con la `Partida` a medias | `GestorGuardado` |
| `saves/clasificacion.txt` | Texto `nombre;puntos;misiones;fecha` | `TablaClasificacion` |

Al guardar se escribe primero en un archivo temporal, que después se mueve sobre el definitivo. Así un fallo a mitad de la escritura no corrompe la partida guardada. Los observadores de la `Partida` son `transient` y se vuelven a enlazar al cargar. La clasificación se ordena con `Collections.sort` porque `EntradaClasificacion` implementa `Comparable`: puntos de mayor a menor, luego misiones y luego nombre. Se guardan los 10 mejores. En la selección de equipo, las tarjetas se ordenan con distintos `Comparator`: facción, rol, nombre o coste.

### Relaciones entre clases

| Relación | Tipo | Justificación (ciclo de vida) |
|---|---|---|
| `Tablero` → `Casilla` (64) | **Composición** | Las casillas se crean con el tablero y no existen fuera de él |
| `Mision` → `Tablero`, `ObjetivoMision` | **Composición** | Cada carga de misión crea su propio mapa y objetivo |
| `Partida` → `GestorTurnos` | **Composición** | El control de turnos nace y muere con la partida |
| `Unidad` → `Habilidad`, `EfectoTemporal` | **Composición** | Cada unidad tiene **copias** propias de sus habilidades (enfriamiento independiente) |
| `Campana` → `Heroe` (equipo) | **Agregación** | Los héroes reclutados sobreviven a cada partida y conservan nivel y mejoras entre misiones |
| `Partida` → `Heroe` desplegados | **Agregación** | La partida usa los héroes de la campaña, pero no es su dueña |
| `Mision` → `Enemigo` | **Agregación** | Los enemigos son copias de las plantillas del catálogo, entregadas a la misión |
| `Enemigo` → `ComportamientoIA` | **Asociación** (Strategy) | El enemigo usa su estrategia, que se le asigna desde fuera |
| `Casilla` → `Unidad` (ocupante) | **Asociación** | Relación temporal que cambia en cada movimiento |
| `ControladorPartida` → `Partida` | **Asociación** | El controlador trabaja sobre la partida activa, que cambia en cada misión |
| `Partida` ⇢ `Combate`, `EventoJuego` | **Dependencia** | Las usa dentro de sus métodos, sin guardarlas como atributo |
| `PanelTablero` ⇢ `Partida` | **Dependencia** | La lee para dibujarla en cada `paintComponent` |

### Alternativas de diseño descartadas

1. **Una clase por personaje** (`class Aria extends Heroe`, `class NeonSiete extends Heroe`…). Se descartó porque son 18 clases casi iguales, el catálogo no se podría cargar desde un archivo y los requisitos piden comportamiento por **tipos reutilizables**. Se eligió *tipo de habilidad + valores* con un método fábrica.
2. **Búsqueda de caminos (BFS/A*) para el movimiento.** Está prohibida por los requisitos y además no hace falta. Se usa la **distancia Manhattan** recorriendo las 64 casillas, y los héroes "saltan" por el tiempo hasta cualquier casilla libre dentro del rango, lo que encaja con la temática.
3. **Hilos (`Thread`) para la IA y las animaciones.** Se descartaron por los requisitos y por los problemas de concurrencia con Swing. Un `javax.swing.Timer` mueve un enemigo cada 650 ms y otro anima a 30 ms por fotograma, siempre en el hilo de eventos.
4. **Que la `Partida` llame directamente a la vista para animar.** Habría acoplado el modelo a Swing e impedido las pruebas por consola. Se sustituyó por eventos (Observer).
5. **Guardar la partida en un formato de texto propio.** Habría obligado a volver a escribir a mano todo el estado (efectos, enfriamientos, objetivo…). Se eligió la serialización estándar para la partida y el texto para la clasificación, que debe ser legible.

---

## Diagramas

Las fuentes **PlantUML** están en [`docs/plantuml/`](docs/plantuml/) y las imágenes renderizadas en [`docs/diagrams/`](docs/diagrams/). Para volver a generarlas:

```bash
sh renderizar-diagramas.sh ruta/a/plantuml.jar
# o bien: java -jar plantuml.jar -charset UTF-8 -tpng -o ../diagrams docs/plantuml/*.puml
```

Los diagramas de clases usan `!pragma layout smetana`, así que no necesitan Graphviz.

### Diagrama de paquetes
Muestra las dependencias entre los paquetes de MVC y entre los subpaquetes del modelo. Se ve que `modelo` no depende de ningún otro paquete.

![Diagrama de paquetes](docs/diagrams/01_paquetes.png)

### Diagrama de clases del dominio
Las clases del paquete `modelo` con sus jerarquías (`Unidad`, `Habilidad`, `ComportamientoIA`, `Peligro`, `Premio`, `ObjetivoMision`, excepciones) y sus relaciones de composición, agregación, asociación y dependencia.

![Diagrama de clases del dominio](docs/diagrams/02_clases_dominio.png)

### Diagrama de clases de vista, control y persistencia
Cómo se relacionan la interfaz Swing, los controladores y las clases de persistencia (incluido `Repositorio<T>`).

![Diagrama de clases de vista y control](docs/diagrams/03_clases_vista_control.png)

### Diagrama de flujo (actividad)
El flujo completo: carga de datos, menú, selección de equipo, campaña, despliegue, turnos del jugador y de la máquina, fin de misión y clasificación.

![Diagrama de flujo del juego](docs/diagrams/04_flujo_juego.png)

### Diagrama de estados
Estados de una `Partida` (turno del jugador, turno de la máquina, victoria, derrota) y de una `Unidad` (activa, agotada, inmovilizada, aturdida, caída).

![Diagrama de estados](docs/diagrams/05_estados.png)

---

## Funcionalidades implementadas

| Funcionalidad | Descripción | Estado | Clase / paquete | Fase |
|---|---|---|---|---|
| Tablero 8 × 8 con terreno | Llanura, bosque (+1 def), ruinas (+2 def), muro y agua; impresión por consola | ✅ Completa | `modelo.tablero` | 1 |
| Unidades y movimiento | Una unidad por casilla, movimiento por rango Manhattan, 2 PA por turno | ✅ Completa | `Unidad`, `Tablero`, `Partida` | 1 |
| Jerarquía de unidades | `Unidad` abstracta → `Heroe` / `Enemigo` | ✅ Completa | `modelo.unidades` | 2 |
| Combate por consola | Ataque básico con terreno y defensa, daño mínimo 1 | ✅ Completa | `Combate`, `DemoConsola` | 2 |
| Habilidades por tipos | 6 tipos reutilizables, de área o a un objetivo, con enfriamiento | ✅ Completa | `modelo.habilidades` | 2 |
| IA enemiga | Perseguir, mantener distancia, defender posición | ✅ Completa | `modelo.ia` | 2 |
| Excepciones de dominio | Jerarquía de 9 excepciones | ✅ Completa | `modelo.excepciones` | 3 |
| Repositorio genérico | `Repositorio<T extends Identificable>` | ✅ Completa | `persistencia` | 3 |
| Catálogo en texto | 12 héroes, 6 enemigos y 4 reliquias leídos al iniciar; errores con número de línea | ✅ Completa | `LectorCatalogo` | 3 |
| Guardar y cargar a mitad de partida | Serialización de la campaña (Ctrl+S, *Continuar*); autoguardado al ganar una misión | ✅ Completa | `GestorGuardado` | 3 |
| Ordenación | Clasificación (`Comparable`) y tarjetas del equipo (`Comparator`) | ✅ Completa | `TablaClasificacion`, `PanelSeleccionEquipo` | 3 |
| Interfaz gráfica | Menú, selección de equipo, despliegue, tablero, HUD, instrucciones, clasificación | ✅ Completa | `vista` | 4 |
| Control por ratón y teclado | Clic izquierdo para actuar, clic derecho o Esc para cancelar, atajos de teclado | ✅ Completa | `PanelTablero`, `PanelPartida`, `ControladorPartida` | 4 |
| HUD | Vida, PA, XP y nivel del héroe activo; ronda, turno, energía, objetivo y sinergias | ✅ Completa | `PanelInfo` | 4 |
| Animaciones | Deslizamiento, números flotantes, destellos, ondas de habilidad | ✅ Completa | `Animador` (`javax.swing.Timer`) | 4 |
| Sonido | 12 efectos sintetizados en memoria (mover, atacar, habilidad, daño, curación, nivel, premio, victoria, derrota…); se puede silenciar | ✅ Completa | `GestorSonido` (`javax.sound.sampled`) | 4 |
| Campaña de 3 misiones | Introducción progresiva con consejos y dificultad creciente | ✅ Completa | `Campana`, `data/misiones` | 5 |
| Objetivos variados | Eliminar a todos, sobrevivir N rondas, capturar posición | ✅ Completa | `modelo.objetivos` | 5 |
| Peligros | Tormenta temporal, grieta de realidad, zona inestable | ✅ Completa | `modelo.peligros` | 5 |
| Premios | Fragmento de Realidad, Vial de Energía, Reliquia de Facción | ✅ Completa | `modelo.premios` | 5 |
| Sinergias de facción | 2 o 3 héroes de la misma facción → bonificación | ✅ Completa | `Sinergias` | 5 |
| Energía temporal y refuerzos | Coste de despliegue, reserva y refuerzos durante la misión | ✅ Completa | `Campana`, `Partida`, `DialogoDespliegue` | 5 |
| Experiencia y niveles | XP por daño, bajas y habilidades; subir de nivel mejora las estadísticas | ✅ Completa | `Heroe` | 5 |
| Tabla de clasificación | Los 10 mejores, persistente en `saves/clasificacion.txt` | ✅ Completa | `TablaClasificacion`, `PanelClasificacion` | 5 |
| Música de fondo | Opcional en los requisitos | ⛔ No implementada | — | — |

---

## Pruebas

### Plan de pruebas automáticas

Las pruebas están en [`test/chronoconflux/PruebasChronoConflux.java`](test/chronoconflux/PruebasChronoConflux.java). Se ejecutan con `pruebas.bat` o `sh pruebas.sh`. Cada caso construye un escenario pequeño y comprueba el resultado. **Último resultado: 35 superados, 0 fallidos** (JDK 21.0.11, Windows 11).

| ID | Descripción | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|
| CP01 | Distancia Manhattan | (1,2)–(5,5) y (3,3)–(3,3) | 7 y 0 | 7 y 0 | ✅ |
| CP02 | Una unidad por casilla | Colocar una 2.ª unidad en una casilla ocupada | `MovimientoInvalidoException` | Excepción lanzada | ✅ |
| CP03 | Terreno intransitable | Mover a un muro | Excepción; la unidad no se mueve | Igual | ✅ |
| CP04 | Movimiento fuera de rango | Destino a distancia > movimiento | Excepción y PA intactos | Igual | ✅ |
| CP05 | Coste de PA | Mover dos veces y una tercera | 1 PA por acción; la 3.ª falla | Igual | ✅ |
| CP06 | Fórmula de daño | ATQ 10 contra DEF 2 sobre ruinas (+2) | 10 − (2 + 2) = 6 | 6 | ✅ |
| CP07 | Zona inestable | ATQ 10 contra DEF 0, atacante sobre `Z` | 10 × 0,7 = 7 | 7 | ✅ |
| CP08 | Daño mínimo | ATQ 3 contra DEF 20 | 1 | 1 | ✅ |
| CP09 | Tope de curación | Curar 50 a una unidad a la que le faltan 5 PV | Cura 5; vida = vida máxima | Igual | ✅ |
| CP10 | Control (aturdir) | Habilidad Control sobre un enemigo | El enemigo pierde su turno | Igual | ✅ |
| CP11 | Grieta de realidad | Entrar en `G` | Inmovilizado 1 turno; puede atacar | Igual | ✅ |
| CP12 | Tormenta temporal | Unidad sobre `T` al terminar la ronda | −6 PV | −6 PV | ✅ |
| CP13 | Fragmento de Realidad | Pisar la casilla con un fragmento de ataque | ATQ base +2; el premio desaparece | Igual | ✅ |
| CP14 | Vial de energía | Recoger el vial | Energía +4 | Igual | ✅ |
| CP15 | Reliquia de Facción | 1.ª y 2.ª reliquia | Aprende la habilidad; la 2.ª da +2 ATQ | Igual | ✅ |
| CP16 | Subida de nivel | 50 XP y luego 10 XP | Nivel 2 con más vida; 10 XP no bastan para el nivel 3 | Igual | ✅ |
| CP17 | Sinergia futurista | 3 futuristas con ATQ 20 | Nivel de sinergia 2; ATQ 20 × 1,15 = 23 | 23 | ✅ |
| CP18 | Catálogo | `data/heroes.txt`, `enemigos.txt` | 12 héroes (3 por facción) y 6 enemigos (2 por facción) | Igual | ✅ |
| CP19 | Archivo mal formado | Catálogo temporal con un error en la línea 2 | `DatosInvalidosException` que menciona "línea 2" | Igual | ✅ |
| CP20 | Mapas fijos | Cargar dos veces cada misión | Mapas idénticos (sin generación procedural) | Igual | ✅ |
| CP21 | Guardar y cargar | Partida a medias → `.sav` → cargar | Ronda, vida, posiciones y PA conservados | Igual | ✅ |
| CP22 | Clasificación | Más de 10 entradas desordenadas, guardar y releer | 10 entradas; la 1.ª con 1100 puntos y la última con 200 | Igual | ✅ |
| CP23 | IA Perseguir | Héroe a distancia | Se acerca y ataca si llega | Igual | ✅ |
| CP24 | IA Mantener distancia | Héroe adyacente | Retrocede | Igual | ✅ |
| CP25 | Victoria | Eliminar al último enemigo | `VICTORIA`, XP y puntos otorgados | Igual | ✅ |
| CP26 | Derrota | Cae el último héroe | `DERROTA` | Igual | ✅ |
| CP27 | Sobrevivir N rondas | Objetivo de 2 rondas | Victoria tras la 2.ª ronda | Igual | ✅ |
| CP28 | Capturar posición | Héroe en la casilla objetivo durante 1 ronda | Victoria | Igual | ✅ |
| CP29 | Enfriamiento | Usar la habilidad dos veces seguidas | `HabilidadNoDisponibleException` | Igual | ✅ |
| CP30 | Turno y aliados | Atacar a un aliado; mover a un enemigo en el turno del jugador; mover un héroe en el turno de la máquina | Excepciones | Igual | ✅ |
| CP31 | Validación del equipo | 2 héroes; héroe repetido; 4 héroes de coste 3 (12 > 10) | `DespliegueException` en los tres casos | Igual | ✅ |
| CP32 | Refuerzos | Desplegar un héroe en reserva | Gasta energía y aparece en la zona `H` | Igual | ✅ |
| CP33 | Habilidad pasiva | Héroe herido con habilidad pasiva al empezar su turno | Regenera PV | Igual | ✅ |
| CP34 | Repositorio genérico | Id duplicado, filtrar, ordenar | Excepción y resultados correctos | Igual | ✅ |
| CP35 | Habilidad de área | Radio 1 con 2 enemigos dentro | Ambos reciben daño | Igual | ✅ |

### Pruebas manuales

Lista de comprobaciones para hacer a mano antes de la entrega. Las marcadas como *verificada (automatizada)* las recorre `GeneradorCapturas` sobre la interfaz real; el resto **las debe ejecutar el equipo** y anotar el resultado.

| ID | Prueba | Resultado esperado | Estado |
|---|---|---|---|
| PM01 | Abrir menú → Instrucciones → Selección de equipo → Clasificación y volver | Cada pantalla se muestra y el botón *Volver* regresa al menú | ✅ Verificada (automatizada) |
| PM02 | Jugar la misión 1 con el ratón: seleccionar, mover, atacar, usar una habilidad de área, recoger un premio, terminar el turno | Las acciones se aplican; la IA juega su turno; la misión termina en victoria | ✅ Verificada (automatizada) |
| PM03 | Confirmar un equipo de menos de 3 héroes o que supera la energía | Aviso y no se avanza | ⏳ Pendiente |
| PM04 | Jugar solo con el teclado (M, A, 1/H, 2, R, N, Espacio, Esc, Ctrl+S) | Cada atajo hace lo mismo que su botón | ⏳ Pendiente |
| PM05 | Clic en casillas no válidas (muro, fuera de rango, aliado al atacar) | Aviso en el pie y sonido de error; el estado no cambia | ⏳ Pendiente |
| PM06 | Guardar con Ctrl+S, cerrar el juego y elegir *Continuar* | Se restaura la ronda, la vida, los enfriamientos y los premios recogidos | ⏳ Pendiente |
| PM07 | Silenciar y reactivar el sonido desde el menú | Sin sonido o con sonido según la opción | ⏳ Pendiente |
| PM08 | Perder una misión a propósito | Resumen de derrota, se pide el nombre para la clasificación y se vuelve a ella | ⏳ Pendiente |
| PM09 | Completar la campaña | Resumen final y entrada en la clasificación en su posición | ⏳ Pendiente |
| PM10 | Borrar un campo de una línea de `data/heroes.txt` y arrancar | Mensaje con archivo y línea, y el programa se cierra | ⏳ Pendiente |

### Pruebas de integración

* **`DemoConsola`** (fases 1 a 3) recorre carga del catálogo → despliegue → impresión del tablero → movimientos → **guardado y carga** en un archivo temporal → combate simulado hasta la victoria. Resultado: *VICTORIA en la ronda 7*.
* **`GeneradorCapturas`** maneja la **interfaz gráfica real**: pulsa botones con `doClick` y envía `MouseEvent` al tablero. Juega la misión 1 completa (selección de equipo, despliegue, movimientos, habilidades, premios, turno de la IA, fin de misión, despliegue de la misión 2, clasificación) y genera las capturas de `docs/img/`.
* **Simulación de equilibrio:** un jugador automático muy simple jugó la campaña completa con 4 equipos de composición distinta. Los 4 equipos superaron las 3 misiones (entre 1390 y 1725 puntos). Uno de ellos (H02, H05, H07, H10, H12) necesitó tres intentos en la misión 2: el jugador automático no sabe ir a por la casilla de captura, así que se agotaba el límite de 40 rondas de la simulación.

### Pruebas de regresión

Después de cada corrección se volvieron a ejecutar las 35 pruebas automáticas, la demo por consola y el generador de capturas, para comprobar que no se había roto nada.

### Errores encontrados y corregidos

| Error | Causa | Corrección |
|---|---|---|
| El catálogo fallaba con "22 campos" | Algunas descripciones contenían `;` | Se cambiaron por comas en los datos. `LectorCatalogo` informa del número de campos esperado |
| El equipo de la demo no se podía desplegar | Coste 11 > energía 10, detectado por `DespliegueException` | Se cambió el equipo de la demo por H04, H07 y H08 |
| Aviso de `this-escape` en `Heroe` | El constructor llamaba a un método redefinible | Las habilidades se pasan por el constructor de `Unidad` y `agregarHabilidad` es `final` |
| Los números de daño se solapaban | Varios textos flotantes en la misma casilla | Cada texto nuevo se desplaza 19 px respecto a los que siguen activos |
| El aviso del pie se cortaba | Etiqueta de ancho variable | Tamaño fijo y texto alineado |
| Hacer clic en un aliado al apuntar una habilidad ofensiva daba error | El clic se interpretaba como objetivo | Ahora selecciona a ese héroe |
| Algunos símbolos Unicode (◆, ▲, ⊘) salían como cuadros | Faltaban en la fuente del sistema | Se sustituyeron por texto y figuras dibujadas |

### Limitaciones conocidas

* No hay música de fondo (era opcional). Sí hay efectos de sonido.
* La IA es reactiva (decide en cada turno según las distancias) y no planifica a varios turnos, por las restricciones de algoritmos del enunciado.
* Una partida guardada con una versión anterior del código puede no cargar si cambian las clases serializadas.
* Solo se probó en Windows 11. Linux y macOS deberían funcionar por ser Java puro, pero no se han verificado.

### JUnit

No se usó JUnit, para cumplir la restricción de **no usar bibliotecas externas**. En su lugar se escribió un pequeño ejecutor de pruebas propio (`caso(id, descripción, lambda)` con las aserciones `igual`, `verificar` y `lanza`) que se comporta igual: ejecuta cada caso de forma aislada, informa `[OK]` o `[FALLO]` con el motivo y devuelve un código de salida distinto de 0 si algo falla. Los casos se podrían pasar a JUnit 5 directamente si el profesor lo autoriza.

---

## Organización del equipo y repositorio

> ⚠️ **Sección que debe completar el equipo** con sus datos reales. Lo que sigue es la plantilla y el reparto propuesto.

### Integrantes y roles

| Integrante | Rol principal | Responsabilidades |
|---|---|---|
| _[Integrante 1]_ | Modelo y lógica de juego | Tablero, unidades, habilidades, combate, turnos |
| _[Integrante 2]_ | Interfaz gráfica y sonido | Paneles Swing, animaciones, HUD, sonido |
| _[Integrante 3]_ | Persistencia, IA, pruebas y documentación | Lectores de datos, guardado, clasificación, IA, plan de pruebas, README |

### Reparto de tareas por fase

| Fase | Tareas | Responsable(s) |
|---|---|---|
| 1 | `Coordenada`, `Casilla`, `Tablero`, `Terreno`, impresión por consola y movimiento | _[…]_ |
| 2 | Jerarquía `Unidad`/`Heroe`/`Enemigo`, interfaces `Habilidad` y `ComportamientoIA`, combate por consola | _[…]_ |
| 3 | Excepciones, `Repositorio<T>`, lectores de texto, guardado y carga, ordenación | _[…]_ |
| 4 | Ventana, menú, selección de equipo, tablero gráfico, HUD, animaciones, sonido | _[…]_ |
| 5 | Misiones 1 a 3, peligros, premios, sinergias, clasificación, pruebas, diagramas, README | _[…]_ |

### Convención de commits

Se usan prefijos que indican el tipo de cambio:

| Prefijo | Uso | Ejemplo |
|---|---|---|
| `feat:` | Nueva funcionalidad | `feat: añadir habilidad de área a DanoDirecto` |
| `fix:` | Corrección de un error | `fix: evitar texto flotante solapado en la misma casilla` |
| `docs:` | Documentación | `docs: añadir diagrama de estados` |
| `refactor:` | Reestructuración sin cambio de comportamiento | `refactor: extraer ComportamientoBase de las IA` |
| `test:` | Pruebas | `test: caso CP21 de guardar y cargar` |

### Historial de commits

_[Insertar aquí un resumen o una captura de `git log --oneline --graph`. Cada integrante debe tener commits propios y descriptivos.]_

### Gestión de incidencias

_[Describir cómo se usaron los *Issues* y *Projects* de GitHub (o la herramienta elegida): etiquetas, asignaciones, enlace de commits con `#número`.]_

### Reflexión sobre el trabajo en equipo

_[Escribir una breve reflexión del equipo: qué funcionó, qué dificultades hubo, cómo se resolvieron y qué se mejoraría.]_

---

## Conclusiones

* Se cumplieron los requisitos funcionales del enunciado: 12 héroes y 6 enemigos cargados desde texto, habilidades por tipos reutilizables, campaña de 3 misiones con introducción progresiva, tres tipos de objetivo (eliminar, sobrevivir y capturar), peligros, premios, sinergias, energía temporal, experiencia y niveles, guardado a mitad de partida, clasificación, interfaz gráfica con ratón y teclado, animaciones y sonido.
* Se respetaron todas las restricciones: solo el JDK estándar, sin hilos manuales (`javax.swing.Timer`), sin búsqueda de caminos ni estructuras avanzadas (distancia Manhattan), sin generación procedural de mapas y sin bibliotecas externas de audio o imagen (el sonido se sintetiza y los gráficos se dibujan con Java2D).
* **Lecciones aprendidas.** Separar el modelo de la vista desde la fase 1 permitió probar toda la lógica sin interfaz y montar la interfaz gráfica de la fase 4 sin reescribir el núcleo. Las interfaces pequeñas (`ContextoIA`, `ContextoPremio`) evitaron dependencias circulares. Definir los personajes con datos (tipo + valores) en lugar de clases hizo que el equilibrado del juego consistiera en editar archivos de texto.
* **Mejoras futuras:** música de fondo, más misiones y un editor de misiones, una IA que coordine a varios enemigos, dificultad seleccionable, pasar las pruebas a JUnit y traducir el juego a otros idiomas.

---

## Referencias

1. Oracle. *Java Platform, Standard Edition 11 API Specification*. https://docs.oracle.com/en/java/javase/11/docs/api/
2. Oracle. *The Java Tutorials: Creating a GUI With Swing*. https://docs.oracle.com/javase/tutorial/uiswing/
3. Oracle. *How to Use Swing Timers*. https://docs.oracle.com/javase/tutorial/uiswing/misc/timer.html
4. Oracle. *Java Sound API: Programmer's Guide* (`javax.sound.sampled`). https://docs.oracle.com/javase/8/docs/technotes/guides/sound/programmer_guide/
5. Oracle. *Java Object Serialization Specification*. https://docs.oracle.com/en/java/javase/11/docs/specs/serialization/
6. Gamma, E., Helm, R., Johnson, R., Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley. (Strategy, Observer, Factory Method)
7. Bloch, J. (2018). *Effective Java* (3.ª ed.). Addison-Wesley.
8. PlantUML. *Guía de referencia del lenguaje*. https://plantuml.com/es/
9. Reyna Hernández, R. *Requisitos del proyecto de DPOO* y *Guía de redacción del informe*. Universidad de Matanzas.
10. *ChronoConflux: Fractures of Eternity*, documento de diseño del juego (temática, facciones, héroes, enemigos, peligros y premios).

---

## Capturas de pantalla

Todas las capturas se generaron con la aplicación real mediante `test/chronoconflux/GeneradorCapturas.java`.

**Figura 1. Menú principal.** Iniciar o continuar la campaña, seleccionar el equipo, instrucciones, clasificación, sonido y salir.
![Menú principal](docs/img/01_menu_principal.png)

**Figura 2. Instrucciones.** Explicación de los controles de ratón y teclado, las reglas, los terrenos, los peligros y los premios.
![Instrucciones](docs/img/02_instrucciones.png)

**Figura 3. Selección de equipo.** Tarjetas de los 12 héroes ordenables por facción, rol, nombre o coste, con la ficha detallada, el coste de energía y las sinergias activas.
![Selección de equipo](docs/img/03_seleccion_equipo.png)

**Figura 4. Despliegue.** Elección de los héroes que entran en la misión según la energía temporal disponible.
![Despliegue](docs/img/04_despliegue.png)

**Figura 5. Tablero y HUD.** Misión 1 con terreno, tormenta, premios y casillas de movimiento resaltadas. A la derecha, la vida, los PA, la XP, la ronda, la energía y las sinergias.
![Tablero y HUD](docs/img/05_tablero_hud.png)

**Figura 6. Premio recogido.** Diálogo que aparece al pisar un Fragmento de Realidad.
![Diálogo de premio](docs/img/06_dialogo_premio.png)

**Figura 7. Habilidad de área.** Apuntado de una habilidad con radio: se resaltan el alcance y el área afectada.
![Habilidad de área](docs/img/07_habilidad_area.png)

**Figura 8. Combate en curso.** Números de daño flotantes, unidad caída y registro de eventos.
![Combate](docs/img/08_combate_en_curso.png)

**Figura 9. Fin de misión (victoria).** Resumen con puntos, bonificación y experiencia.
![Victoria](docs/img/09_fin_de_mision.png)

**Figura 10. Despliegue de la misión 2.** Después de la victoria la energía máxima ha subido y los héroes conservan su nivel.
![Despliegue misión 2](docs/img/10_despliegue_mision2.png)

**Figura 11. Tabla de clasificación.** Las 10 mejores puntuaciones, ordenadas de mayor a menor.
![Clasificación](docs/img/11_clasificacion.png)

---

## Licencia

Este proyecto se distribuye bajo la **licencia MIT**. El texto completo está en el archivo [`LICENSE`](LICENSE).

---

### Lista de comprobación de la entrega

- [x] README con las secciones en el orden exigido
- [x] Instrucciones de compilación y ejecución reproducibles
- [x] Diseño orientado a objetos explicado (herencia, polimorfismo, interfaces, encapsulamiento, genéricos, excepciones, archivos, relaciones, alternativas)
- [x] Fuentes PlantUML en `docs/plantuml/`
- [ ] PNG de los diagramas en `docs/diagrams/` (ejecutar `renderizar-diagramas.sh`)
- [x] Capturas en `docs/img/` con pie de figura
- [x] Plan de pruebas con resultados
- [ ] Datos reales del equipo, URL del repositorio y organización (sección *Organización del equipo*)
- [ ] Historial de commits descriptivos de todos los integrantes en GitHub
- [x] Archivo `LICENSE` en la raíz
