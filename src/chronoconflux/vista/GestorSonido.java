package chronoconflux.vista;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import java.io.ByteArrayOutputStream;
import java.util.EnumMap;
import java.util.Map;

/**
 * Efectos de sonido sintetizados con {@code javax.sound.sampled} (solo JDK estándar).
 * Cada efecto se genera una vez como muestras PCM y se carga en un {@link Clip}; el propio
 * sistema de audio del JDK lo reproduce, sin hilos creados por el juego. Si el equipo no
 * tiene dispositivo de audio, el juego sigue funcionando en silencio.
 */
public class GestorSonido {

    /** Efectos disponibles. */
    public enum Efecto {
        MOVER, ATAQUE, HABILIDAD, DANO, CURACION, NIVEL, PREMIO, VICTORIA, DERROTA, CLIC, ERROR, TURNO
    }

    private static final float FRECUENCIA_MUESTREO = 22050f;
    private static final AudioFormat FORMATO = new AudioFormat(FRECUENCIA_MUESTREO, 16, 1, true, false);

    /** Formas de onda del sintetizador. */
    private enum Onda { SENO, CUADRADA, TRIANGULO, RUIDO }

    private final Map<Efecto, Clip> clips = new EnumMap<>(Efecto.class);
    private boolean activo = true;
    private boolean disponible = true;
    private long semillaRuido = 12345L;

    public GestorSonido() {
        try {
            for (Efecto e : Efecto.values()) {
                byte[] pcm = sintetizar(e);
                Clip clip = AudioSystem.getClip();
                clip.open(FORMATO, pcm, 0, pcm.length);
                clips.put(e, clip);
            }
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            disponible = false;
        }
    }

    public void reproducir(Efecto efecto) {
        if (!activo || !disponible) {
            return;
        }
        Clip c = clips.get(efecto);
        if (c != null) {
            c.stop();
            c.setFramePosition(0);
            c.start();
        }
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isDisponible() {
        return disponible;
    }

    // ------------------------------------------------------------------ síntesis

    private byte[] sintetizar(Efecto e) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        switch (e) {
            case MOVER:
                tono(out, 520, 780, 70, Onda.TRIANGULO, 0.35);
                break;
            case ATAQUE:
                tono(out, 900, 200, 60, Onda.RUIDO, 0.40);
                tono(out, 180, 90, 90, Onda.CUADRADA, 0.30);
                break;
            case HABILIDAD:
                tono(out, 400, 1200, 180, Onda.SENO, 0.40);
                tono(out, 1200, 900, 90, Onda.TRIANGULO, 0.30);
                break;
            case DANO:
                tono(out, 220, 110, 120, Onda.CUADRADA, 0.30);
                break;
            case CURACION:
                tono(out, 660, 660, 80, Onda.SENO, 0.35);
                tono(out, 880, 880, 80, Onda.SENO, 0.35);
                tono(out, 1100, 1100, 120, Onda.SENO, 0.30);
                break;
            case NIVEL:
                for (double f : new double[]{523, 659, 784, 1047}) {
                    tono(out, f, f, 90, Onda.TRIANGULO, 0.40);
                }
                break;
            case PREMIO:
                tono(out, 988, 988, 70, Onda.SENO, 0.40);
                tono(out, 1319, 1319, 160, Onda.SENO, 0.40);
                break;
            case VICTORIA:
                for (double f : new double[]{523, 659, 784, 1047, 784, 1047}) {
                    tono(out, f, f, 130, Onda.CUADRADA, 0.22);
                }
                break;
            case DERROTA:
                for (double f : new double[]{392, 349, 311, 262}) {
                    tono(out, f, f * 0.97, 220, Onda.TRIANGULO, 0.40);
                }
                break;
            case CLIC:
                tono(out, 1500, 1500, 25, Onda.SENO, 0.25);
                break;
            case ERROR:
                tono(out, 160, 150, 140, Onda.CUADRADA, 0.22);
                break;
            case TURNO:
                tono(out, 440, 440, 80, Onda.SENO, 0.30);
                tono(out, 587, 587, 120, Onda.SENO, 0.30);
                break;
            default:
                tono(out, 440, 440, 50, Onda.SENO, 0.2);
        }
        return out.toByteArray();
    }

    /** Añade un tono con barrido de frecuencia y envolvente de ataque/caída. */
    private void tono(ByteArrayOutputStream out, double fIni, double fFin, int ms, Onda onda, double volumen) {
        int n = (int) (FRECUENCIA_MUESTREO * ms / 1000.0);
        double fase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double f = fIni + (fFin - fIni) * t;
            fase += 2 * Math.PI * f / FRECUENCIA_MUESTREO;
            double v;
            switch (onda) {
                case CUADRADA:
                    v = Math.sin(fase) >= 0 ? 0.6 : -0.6;
                    break;
                case TRIANGULO:
                    v = 2 / Math.PI * Math.asin(Math.sin(fase));
                    break;
                case RUIDO:
                    semillaRuido = semillaRuido * 6364136223846793005L + 1442695040888963407L;
                    v = ((semillaRuido >>> 33) / (double) (1L << 31)) - 0.5;
                    break;
                case SENO:
                default:
                    v = Math.sin(fase);
            }
            double envolvente = Math.min(1.0, t * 20) * Math.pow(1 - t, 1.6);
            short muestra = (short) (v * envolvente * volumen * Short.MAX_VALUE);
            out.write(muestra & 0xff);
            out.write((muestra >> 8) & 0xff);
        }
    }
}
