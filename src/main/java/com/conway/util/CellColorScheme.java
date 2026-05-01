package com.conway.util;

import com.conway.model.Cell;
import javafx.scene.paint.Color;

/**
 * Esquema de colores dinámico para las células.
 *
 * Las células jóvenes son brillantes/cálidas.
 * Las células viejas se vuelven más frías/saturadas.
 * Las células muertas reciben un color de "fade" opcional.
 *
 * Estrategia: interpolamos en el espacio HSB entre dos colores extremos
 * usando la edad normalizada (clamped a MAX_AGE generaciones).
 */
public final class CellColorScheme {

    /** Edad máxima para la interpolación de color (más allá = color "maduro") */
    private static final int MAX_AGE = 60;

    // ── Temas de color ────────────────────────────────────────────────────────

    public enum Theme {
        CLASSIC,    // Verde sobre negro (original)
        PLASMA,     // Amarillo→naranja→rojo→violeta
        OCEAN,      // Cyan→azul profundo
        FIRE,       // Amarillo→naranja→rojo
        NEON,       // Verde lima→cyan neón
        MONO        // Blanco→gris sobre negro
    }

    private Theme theme = Theme.PLASMA;

    // Colores de fondo
    private Color bgColor      = Color.rgb(8, 8, 18);
    private Color bgDeadColor  = Color.rgb(12, 12, 25);  // suave para célula muerta reciente

    // ── API pública ───────────────────────────────────────────────────────────

    public void setTheme(Theme t) {
        this.theme = t;
        // Ajustar fondo según tema
        bgColor = switch (t) {
            case CLASSIC -> Color.rgb(0, 0, 0);
            case MONO    -> Color.rgb(10, 10, 10);
            default      -> Color.rgb(8, 8, 18);
        };
    }

    public Theme getTheme() { return theme; }

    /** Color de fondo del canvas */
    public Color background() { return bgColor; }

    /**
     * Color para una célula dado su estado y edad.
     *
     * @param cell  Estado de la célula
     * @return      Color JavaFX para rellenar el rectángulo
     */
    public Color colorFor(Cell cell) {
        if (!cell.isAlive()) return bgDeadColor;
        double t = Math.min(cell.getAge(), MAX_AGE) / (double) MAX_AGE;
        return switch (theme) {
            case CLASSIC -> classicColor(t);
            case PLASMA  -> plasmaColor(t);
            case OCEAN   -> oceanColor(t);
            case FIRE    -> fireColor(t);
            case NEON    -> neonColor(t);
            case MONO    -> monoColor(t);
        };
    }

    // ── Paletas ───────────────────────────────────────────────────────────────

    /** Verde brillante (joven) → verde oscuro (viejo) */
    private Color classicColor(double t) {
        double brightness = 0.9 - t * 0.5;
        double saturation = 0.7 + t * 0.3;
        return Color.hsb(120, saturation, brightness);
    }

    /**
     * Plasma: Amarillo caliente (joven) → Magenta frío (viejo).
     * Hue va de 60° (amarillo) hacia 300° (magenta).
     */
    private Color plasmaColor(double t) {
        double hue = 60 + t * 240;  // 60 → 300
        double sat = 1.0;
        double bri = 1.0 - t * 0.2;
        return Color.hsb(hue, sat, bri);
    }

    /** Cyan brillante (joven) → Azul profundo (viejo) */
    private Color oceanColor(double t) {
        double hue = 180 + t * 60;   // 180° → 240°
        double sat = 0.6 + t * 0.4;
        double bri = 0.95 - t * 0.35;
        return Color.hsb(hue, sat, bri);
    }

    /** Blanco-amarillo (joven) → Rojo oscuro (viejo) */
    private Color fireColor(double t) {
        // t=0: blanco-amarillo, t=1: rojo oscuro
        Color young = Color.rgb(255, 255, 180);
        Color old   = Color.rgb(180, 20, 0);
        return young.interpolate(old, t);
    }

    /** Verde lima neón (joven) → Cyan frío (viejo) */
    private Color neonColor(double t) {
        double hue = 90 + t * 90;   // 90° verde-lima → 180° cyan
        double sat = 1.0;
        double bri = 0.9 + t * 0.1;
        // Añadir efecto de "glow" bajando un poco la saturación al envejecer
        return Color.hsb(hue, sat - t * 0.2, bri);
    }

    /** Blanco puro (joven) → Gris oscuro (viejo) */
    private Color monoColor(double t) {
        double bri = 0.95 - t * 0.55;
        return Color.gray(bri);
    }

    // ── Grid line color ───────────────────────────────────────────────────────

    /** Color de las líneas de la cuadrícula (semi-transparente) */
    public Color gridLine() {
        return Color.rgb(40, 40, 60, 0.4);
    }
}
