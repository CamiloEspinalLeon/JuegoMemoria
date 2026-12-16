package co.edu.univalle.poe.mvc.model;

import java.io.Serializable;

public class RecordJugador implements Serializable {
    private static final long seriaVersionUID = 1L;
    String nombre;
    int puntaje;
    public RecordJugador(String nombre, int puntaje ){
        this.nombre=nombre;
        this.puntaje=puntaje;
    }
    public String getNombre(){
        return nombre;
    }
    public int getPuntaje(){
        return puntaje;
    }
}
