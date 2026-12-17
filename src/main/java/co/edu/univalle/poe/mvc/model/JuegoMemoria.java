package co.edu.univalle.poe.mvc.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Lógica pura del juego (sin JavaFX). */
public class JuegoMemoria {
    public enum Resultado { IGNORADO, PRIMER_BLOQUE, PAREJA, NO_COINCIDE }

    private static final List<String> SIMBOLOS = List.of(
            "★", "◆", "●", "▲", "♥", "♣", "♠", "☀", "☾", "✿", "♫", "✈");

    private final Nivel nivel;
    private final String[] simbolos;
    private final boolean[] encontrados;
    private int intentos;
    private int primero = -1;   // bloque volteado esperando al segundo
    private int segundo = -1;   // segundo bloque de un intento fallido (pausa)

    private JuegoMemoria(Nivel nivel, String[] simbolos, boolean[] encontrados, int intentos) {
        this.nivel = nivel;
        this.simbolos = simbolos;
        this.encontrados = encontrados;
        this.intentos = intentos;
    }

    /** Partida nueva: dos bloques por símbolo, mezclados. */
    public static JuegoMemoria nueva(Nivel nivel, Random azar) {
        List<String> pool = new ArrayList<>(SIMBOLOS);
        Collections.shuffle(pool, azar);
        List<String> bloques = new ArrayList<>();
        for (String s : pool.subList(0, nivel.getParejas())) {
            bloques.add(s);
            bloques.add(s);
        }
        Collections.shuffle(bloques, azar);
        return new JuegoMemoria(nivel, bloques.toArray(new String[0]), new boolean[nivel.getBloques()], 0);
    }

    /** Reconstruye la misma partida a partir de lo deserializado. */
    public static JuegoMemoria restaurar(EstadoPartida e) throws IOException {
        e.validar();
        return new JuegoMemoria(e.getNivel(), e.getSimbolos(), e.getEncontrados(), e.getIntentos());
    }

    public Resultado seleccionar(int i) {
        if (terminada() || enPausa() || i < 0 || i >= simbolos.length || encontrados[i]) {
            return Resultado.IGNORADO;
        }
        if (primero == -1) {
            primero = i;
            return Resultado.PRIMER_BLOQUE;
        }
        if (i == primero) return Resultado.IGNORADO;

        intentos++;
        if (simbolos[i].equals(simbolos[primero])) {
            encontrados[i] = true;
            encontrados[primero] = true;
            primero = -1;
            return Resultado.PAREJA;
        }
        segundo = i;
        return Resultado.NO_COINCIDE;
    }

    /** Se llama al terminar la pausa de un segundo. */
    public void ocultarFallo() {
        primero = -1;
        segundo = -1;
    }

    public boolean enPausa() {
        return segundo != -1;
    }
    public boolean haySeleccionPendiente() {
        return primero != -1;
    }
    public boolean visible(int i) {
        return encontrados[i] || i == primero || i == segundo;
    }
    public boolean emparejado(int i) {
        return encontrados[i];
    }
    public String simbolo(int i) {
        return simbolos[i];
    }
    public Nivel getNivel() {
        return nivel;
    }
    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        int c = 0;
        for (boolean b : encontrados) if (b) c++;
        return c / 2;
    }

    public boolean terminada() { return getParejasEncontradas() == nivel.getParejas();
    }

    /** Guardar solo con la partida en curso y el tablero listo para un nuevo intento. */
    public boolean puedeGuardar() { return

            !terminada() && !haySeleccionPendiente() && !enPausa();
    }

    public EstadoPartida aEstado() {

        return new EstadoPartida(nivel, simbolos, encontrados, intentos);
    }
}
