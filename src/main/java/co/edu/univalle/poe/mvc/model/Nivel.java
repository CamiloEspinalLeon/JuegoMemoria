package co.edu.univalle.poe.mvc.model;

/** Niveles de dificultad: define el tamaño del tablero. */
public enum Nivel {
    FACIL("Fácil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);

    private final String etiqueta;
    private final int filas;
    private final int columnas;

    Nivel(String etiqueta, int filas, int columnas) {
        this.etiqueta = etiqueta;
        this.filas = filas;
        this.columnas = columnas;
    }

    public int getFilas() { return filas; }
    public int getColumnas() { return columnas; }
    public int getBloques() { return filas * columnas; }
    public int getParejas() { return getBloques() / 2; }

    @Override
    public String toString() { return etiqueta; }
}