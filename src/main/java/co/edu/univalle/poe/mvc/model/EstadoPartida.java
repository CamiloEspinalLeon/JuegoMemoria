package co.edu.univalle.poe.mvc.model;

import java.io.IOException;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Foto del estado de una partida: es lo único que se serializa.
 * (Igual que RecordJugador, pero con los datos del juego.)
 */
public class EstadoPartida implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Nivel nivel;
    private final String[] simbolos;     // símbolo de cada bloque, por posición
    private final boolean[] encontrados; // true si el bloque ya está emparejado
    private final int intentos;

    public EstadoPartida(Nivel nivel, String[] simbolos, boolean[] encontrados, int intentos) {
        this.nivel = nivel;
        this.simbolos = simbolos == null ? null : simbolos.clone();
        this.encontrados = encontrados == null ? null : encontrados.clone();
        this.intentos = intentos;
    }

    public Nivel getNivel() { return nivel; }
    public String[] getSimbolos() { return simbolos.clone(); }
    public boolean[] getEncontrados() { return encontrados.clone(); }
    public int getIntentos() { return intentos; }

    /** Comprueba que un archivo leído sea una partida coherente. */
    public void validar() throws IOException {
        if (nivel == null || simbolos == null || encontrados == null) {
            throw new IOException("El archivo está incompleto.");
        }
        int n = nivel.getBloques();
        if (simbolos.length != n || encontrados.length != n) {
            throw new IOException("El tablero no coincide con el nivel " + nivel + ".");
        }
        if (intentos < 0) {
            throw new IOException("El número de intentos no es válido.");
        }
        Map<String, Integer> conteo = new HashMap<>();
        Map<String, Integer> hallados = new HashMap<>();
        for (int i = 0; i < n; i++) {
            if (simbolos[i] == null || simbolos[i].isBlank()) {
                throw new IOException("Hay un bloque sin símbolo.");
            }
            conteo.merge(simbolos[i], 1, Integer::sum);
            if (encontrados[i]) hallados.merge(simbolos[i], 1, Integer::sum);
        }
        if (conteo.size() != nivel.getParejas()) {
            throw new IOException("La cantidad de símbolos no corresponde al nivel.");
        }
        for (Map.Entry<String, Integer> e : conteo.entrySet()) {
            if (e.getValue() != 2) {
                throw new IOException("Cada símbolo debe aparecer exactamente dos veces.");
            }
            int h = hallados.getOrDefault(e.getKey(), 0);
            if (h != 0 && h != 2) {
                throw new IOException("Hay una pareja encontrada a medias.");
            }
        }
        if (hallados.size() == nivel.getParejas()) {
            throw new IOException("La partida guardada ya estaba terminada.");
        }
    }
}
