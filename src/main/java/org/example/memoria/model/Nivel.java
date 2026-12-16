package org.example.memoria.model;

/**
 * Niveles de dificultad. Un enum es Serializable por defecto:
 * al guardar la partida se escribe solo el nombre de la constante.
 */
public enum Nivel {
    FACIL("Fácil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);

    private final String nombre;
    private final int filas;
    private final int columnas;

    Nivel(String nombre, int filas, int columnas) {
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
    }

    public String getNombre() {
        return nombre;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getBloques() {
        return filas * columnas;
    }

    public int getParejas() {
        return getBloques() / 2;
    }

    /** Lo que muestra el ComboBox. */
    @Override
    public String toString() {
        return nombre;
    }
}
