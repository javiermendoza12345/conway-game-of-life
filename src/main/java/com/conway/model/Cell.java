package com.conway.model;

/**
 * Estado inmutable de una celda individual.
 *
 * Guardamos la "edad" (generaciones consecutivas vivas) para
 * poder aplicar colores dinámicos según qué tan vieja es la célula.
 */
public final class Cell {

    /** true = célula viva, false = muerta */
    private boolean alive;

    /**
     * Número de generaciones consecutivas que lleva viva.
     * Se resetea a 0 cuando muere.
     * Usado para gradiente de color: joven → vieja.
     */
    private int age;

    public Cell(boolean alive) {
        this.alive = alive;
        this.age   = alive ? 1 : 0;
    }

    public Cell(boolean alive, int age) {
        this.alive = alive;
        this.age   = age;
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public boolean isAlive() { return alive; }
    public int     getAge()  { return age;   }

    // ── Fábrica ──────────────────────────────────────────────────────────────

    public static Cell dead()        { return new Cell(false, 0); }
    public static Cell alive()       { return new Cell(true,  1); }
    public static Cell alive(int age){ return new Cell(true, Math.max(1, age)); }

    // ── Lógica de ciclo de vida ───────────────────────────────────────────────

    /**
     * Calcula la siguiente generación de esta celda dado el número de vecinos vivos.
     * Aplica las reglas clásicas de Conway:
     *   - Viva con 2 o 3 vecinos → sobrevive
     *   - Muerta con exactamente 3 vecinos → nace
     *   - En cualquier otro caso → muere / permanece muerta
     */
    public Cell nextGeneration(int liveNeighbors) {
        if (alive) {
            // Sobrevive con 2 o 3 vecinos
            return (liveNeighbors == 2 || liveNeighbors == 3)
                ? new Cell(true, age + 1)   // envejece
                : Cell.dead();
        } else {
            // Nace con exactamente 3 vecinos
            return (liveNeighbors == 3)
                ? Cell.alive()
                : Cell.dead();
        }
    }

    @Override
    public String toString() {
        return alive ? ("O[" + age + "]") : ".";
    }
}
