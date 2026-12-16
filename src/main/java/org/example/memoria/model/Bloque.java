package org.example.memoria.model;

import java.io.Serializable;

/**
 * Un bloque del tablero: su símbolo y si ya forma parte de una pareja encontrada.
 * Se guarda dentro de Partida, por eso también implementa Serializable.
 */
public class Bloque implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String simbolo;
    private boolean emparejado;

    public Bloque(String simbolo) {
        this.simbolo = simbolo;
        this.emparejado = false;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public boolean isEmparejado() {
        return emparejado;
    }

    void marcarEmparejado() {
        this.emparejado = true;
    }
}
