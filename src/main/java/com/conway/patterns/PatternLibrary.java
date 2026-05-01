package com.conway.patterns;

import com.conway.model.GameGrid;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Biblioteca de patrones clásicos del Juego de la Vida.
 *
 * Cada patrón se define como una matriz booleana compacta.
 * La función place() los centra en el tablero o los sitúa en la posición dada.
 *
 * Patrones incluidos:
 *   Still lifes : Block, Beehive, Loaf
 *   Oscillators : Blinker, Toad, Beacon, Pulsar, Pentadecathlon
 *   Spaceships  : Glider, LWSS, MWSS
 *   Guns        : Gosper Glider Gun
 *   Methuselahs : R-pentomino, Acorn, Diehard
 */
public class PatternLibrary {

    // ── Definiciones de patrones ──────────────────────────────────────────────

    // Cada int[] representa una fila; 1=viva, 0=muerta
    private static final Map<String, int[][]> PATTERNS = new LinkedHashMap<>();

    static {
        // ── Still lifes ──────────────────────────────────────────────────────
        PATTERNS.put("Block", new int[][] {
            {1,1},
            {1,1}
        });

        PATTERNS.put("Beehive", new int[][] {
            {0,1,1,0},
            {1,0,0,1},
            {0,1,1,0}
        });

        PATTERNS.put("Loaf", new int[][] {
            {0,1,1,0},
            {1,0,0,1},
            {0,1,0,1},
            {0,0,1,0}
        });

        // ── Oscillators ──────────────────────────────────────────────────────
        PATTERNS.put("Blinker", new int[][] {
            {1,1,1}
        });

        PATTERNS.put("Toad", new int[][] {
            {0,1,1,1},
            {1,1,1,0}
        });

        PATTERNS.put("Beacon", new int[][] {
            {1,1,0,0},
            {1,1,0,0},
            {0,0,1,1},
            {0,0,1,1}
        });

        PATTERNS.put("Pulsar", new int[][] {
            {0,0,1,1,1,0,0,0,1,1,1,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0},
            {1,0,0,0,0,1,0,1,0,0,0,0,1},
            {1,0,0,0,0,1,0,1,0,0,0,0,1},
            {1,0,0,0,0,1,0,1,0,0,0,0,1},
            {0,0,1,1,1,0,0,0,1,1,1,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,1,1,1,0,0,0,1,1,1,0,0},
            {1,0,0,0,0,1,0,1,0,0,0,0,1},
            {1,0,0,0,0,1,0,1,0,0,0,0,1},
            {1,0,0,0,0,1,0,1,0,0,0,0,1},
            {0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,1,1,1,0,0,0,1,1,1,0,0}
        });

        PATTERNS.put("Pentadecathlon", new int[][] {
            {0,0,1,0,0,0,0,1,0,0},
            {1,1,0,1,1,1,1,0,1,1},
            {0,0,1,0,0,0,0,1,0,0}
        });

        // ── Spaceships ────────────────────────────────────────────────────────
        PATTERNS.put("Glider", new int[][] {
            {0,1,0},
            {0,0,1},
            {1,1,1}
        });

        PATTERNS.put("LWSS", new int[][] {
            {1,0,0,1,0},
            {0,0,0,0,1},
            {1,0,0,0,1},
            {0,1,1,1,1}
        });

        PATTERNS.put("MWSS", new int[][] {
            {0,1,0,0,0,0},
            {0,0,0,0,1,0},
            {1,0,0,0,0,0},
            {0,0,0,0,0,1},
            {1,0,0,0,0,1},
            {0,1,1,1,1,1}
        });

        // ── Guns ──────────────────────────────────────────────────────────────
        PATTERNS.put("Gosper Glider Gun", new int[][] {
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,1,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,1,1,0,0,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,1,1},
            {0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,1,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,1,1},
            {1,1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,1,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {1,1,0,0,0,0,0,0,0,0,1,0,0,0,1,0,1,1,0,0,0,0,1,0,1,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,1,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}
        });

        // ── Methuselahs ───────────────────────────────────────────────────────
        PATTERNS.put("R-pentomino", new int[][] {
            {0,1,1},
            {1,1,0},
            {0,1,0}
        });

        PATTERNS.put("Acorn", new int[][] {
            {0,1,0,0,0,0,0},
            {0,0,0,1,0,0,0},
            {1,1,0,0,1,1,1}
        });

        PATTERNS.put("Diehard", new int[][] {
            {0,0,0,0,0,0,1,0},
            {1,1,0,0,0,0,0,0},
            {0,1,0,0,0,1,1,1}
        });

        // ── Infinite growth ───────────────────────────────────────────────────
        PATTERNS.put("Simkin Glider Gun", new int[][] {
            {1,1,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {1,1,0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,1,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,0,1,0,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,1,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0},
            {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,1,0,1,0,0,0,0,0,0,0}
        });
    }

    // ── API pública ───────────────────────────────────────────────────────────

    /** Lista de nombres de patrones disponibles (en orden de inserción) */
    public static String[] getPatternNames() {
        return PATTERNS.keySet().toArray(new String[0]);
    }

    /**
     * Coloca el patrón dado en el tablero, centrado por defecto.
     *
     * @param grid    Tablero destino
     * @param name    Nombre del patrón (ver getPatternNames())
     * @param centerRow Fila central donde colocar (−1 = centrar en grid)
     * @param centerCol Columna central (−1 = centrar en grid)
     * @param append  Si false limpia el tablero antes de colocar
     */
    public static void place(GameGrid grid, String name,
                             int centerRow, int centerCol,
                             boolean append) {

        int[][] pattern = PATTERNS.get(name);
        if (pattern == null) return;

        if (!append) grid.clear();

        int ph = pattern.length;
        int pw = pattern[0].length;

        // Centro automático si se pasa −1
        int startRow = (centerRow < 0) ? (grid.getRows() - ph) / 2 : centerRow - ph / 2;
        int startCol = (centerCol < 0) ? (grid.getCols() - pw) / 2 : centerCol - pw / 2;

        for (int r = 0; r < ph; r++)
            for (int c = 0; c < pw; c++)
                if (pattern[r][c] == 1)
                    grid.setCell(startRow + r, startCol + c, true);
    }

    /** Coloca el patrón centrado en el tablero, limpiando previamente */
    public static void placeCenter(GameGrid grid, String name) {
        place(grid, name, -1, -1, false);
    }

    /**
     * Calcula el tamaño (filas, cols) de un patrón dado.
     * @return int[]{rows, cols} o null si no existe el patrón.
     */
    public static int[] patternSize(String name) {
        int[][] p = PATTERNS.get(name);
        if (p == null) return null;
        return new int[]{ p.length, p[0].length };
    }
}
