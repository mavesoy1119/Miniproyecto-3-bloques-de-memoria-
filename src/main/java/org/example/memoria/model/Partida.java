package org.example.memoria.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Estado completo de una partida. Es la clase que se serializa en partida.dat.
 *
 * Datos guardados:
 *  - nivel (enum Nivel)
 *  - bloques: lista en orden de posición (fila por fila); cada Bloque guarda su símbolo
 *    y si ya está emparejado. Con esto se reconstruye la misma distribución.
 *  - intentos y parejasEncontradas.
 *  - primero / segundo / enPausa: selección en curso. Solo se permite guardar cuando
 *    no hay selección pendiente, así que en el archivo siempre valen -1, -1 y false.
 *
 * Esta clase no conoce JavaFX: la pausa de un segundo la hace el controlador, que luego
 * llama a ocultarNoPareja().
 */
public class Partida implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 12 símbolos: alcanza para el nivel avanzado (12 parejas). */
    public static final String[] SIMBOLOS = {
            "★", "◆", "●", "▲", "■", "♥", "♣", "♠", "☀", "☂", "♪", "✿"
    };

    private final Nivel nivel;
    private final List<Bloque> bloques;
    private int intentos;
    private int parejasEncontradas;

    private int primero = -1;
    private int segundo = -1;
    private boolean enPausa = false;

    private Partida(Nivel nivel, List<String> simbolos) {
        this.nivel = nivel;
        this.bloques = new ArrayList<>();
        for (String simbolo : simbolos) {
            bloques.add(new Bloque(simbolo));
        }
        this.intentos = 0;
        this.parejasEncontradas = 0;
    }

    /** Crea una partida nueva: dos bloques por símbolo, mezclados. */
    public static Partida nueva(Nivel nivel, Random random) {
        List<String> simbolos = new ArrayList<>();
        for (int i = 0; i < nivel.getParejas(); i++) {
            simbolos.add(SIMBOLOS[i]);
            simbolos.add(SIMBOLOS[i]);
        }
        Collections.shuffle(simbolos, random);
        return new Partida(nivel, simbolos);
    }

    public static Partida nueva(Nivel nivel) {
        return nueva(nivel, new Random());
    }

    /**
     * Crea una partida con una distribución conocida (para las pruebas).
     *
     * @throws IllegalArgumentException si la distribución no es válida para el nivel.
     */
    public static Partida conDistribucion(Nivel nivel, List<String> simbolos) {
        Partida partida = new Partida(nivel, simbolos);
        String error = partida.validar();
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        return partida;
    }

    /**
     * Procesa la selección del bloque en la posición indicada.
     */
    public ResultadoSeleccion seleccionar(int posicion) {
        if (enPausa || estaTerminada() || posicion < 0 || posicion >= bloques.size()) {
            return ResultadoSeleccion.IGNORADA;
        }
        Bloque bloque = bloques.get(posicion);
        if (bloque.isEmparejado() || posicion == primero) {
            return ResultadoSeleccion.IGNORADA;
        }

        if (primero == -1) {
            primero = posicion;
            return ResultadoSeleccion.PRIMER_BLOQUE;
        }

        // Segundo bloque: aquí se completa un intento.
        segundo = posicion;
        intentos++;

        Bloque bloquePrimero = bloques.get(primero);
        if (bloquePrimero.getSimbolo().equals(bloque.getSimbolo())) {
            bloquePrimero.marcarEmparejado();
            bloque.marcarEmparejado();
            parejasEncontradas++;
            primero = -1;
            segundo = -1;
            return estaTerminada() ? ResultadoSeleccion.PARTIDA_COMPLETA : ResultadoSeleccion.PAREJA;
        }

        enPausa = true;
        return ResultadoSeleccion.NO_PAREJA;
    }

    /** Se llama al terminar la pausa: oculta los dos bloques distintos y deja listo el siguiente intento. */
    public void ocultarNoPareja() {
        primero = -1;
        segundo = -1;
        enPausa = false;
    }

    /** Un bloque se ve si está emparejado o si es parte del intento actual. */
    public boolean estaVisible(int posicion) {
        return bloques.get(posicion).isEmparejado() || posicion == primero || posicion == segundo;
    }

    public boolean estaEmparejado(int posicion) {
        return bloques.get(posicion).isEmparejado();
    }

    public String getSimbolo(int posicion) {
        return bloques.get(posicion).getSimbolo();
    }

    public boolean estaTerminada() {
        return parejasEncontradas == nivel.getParejas();
    }

    /** Solo se puede guardar con la partida en curso y sin selección pendiente ni pausa. */
    public boolean puedeGuardar() {
        return !estaTerminada() && primero == -1 && !enPausa;
    }

    public boolean hayPrimerBloque() {
        return primero != -1 && !enPausa;
    }

    public boolean estaEnPausa() {
        return enPausa;
    }

    public Nivel getNivel() {
        return nivel;
    }

    public int getIntentos() {
        return intentos;
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }

    public int getTotalParejas() {
        return nivel.getParejas();
    }

    public int getCantidadBloques() {
        return bloques.size();
    }

    /**
     * Comprueba que el estado sea coherente. Se usa al recuperar una partida del archivo.
     *
     * @return null si es válido, o la descripción del problema.
     */
    public String validar() {
        if (nivel == null || bloques == null) {
            return "faltan el nivel o los bloques.";
        }
        if (bloques.size() != nivel.getBloques()) {
            return "el nivel " + nivel.getNombre() + " debe tener " + nivel.getBloques()
                    + " bloques y hay " + bloques.size() + ".";
        }

        Map<String, Integer> cuenta = new HashMap<>();
        Map<String, Integer> emparejados = new HashMap<>();
        for (Bloque bloque : bloques) {
            if (bloque == null || bloque.getSimbolo() == null) {
                return "hay un bloque sin símbolo.";
            }
            cuenta.merge(bloque.getSimbolo(), 1, Integer::sum);
            if (bloque.isEmparejado()) {
                emparejados.merge(bloque.getSimbolo(), 1, Integer::sum);
            }
        }
        for (Map.Entry<String, Integer> entrada : cuenta.entrySet()) {
            if (entrada.getValue() != 2) {
                return "el símbolo " + entrada.getKey() + " aparece " + entrada.getValue() + " veces.";
            }
        }
        for (Map.Entry<String, Integer> entrada : emparejados.entrySet()) {
            if (entrada.getValue() != 2) {
                return "el símbolo " + entrada.getKey() + " está emparejado en un solo bloque.";
            }
        }
        if (emparejados.size() != parejasEncontradas) {
            return "las parejas encontradas no coinciden con los bloques emparejados.";
        }
        if (intentos < parejasEncontradas) {
            return "hay menos intentos que parejas encontradas.";
        }
        if (primero != -1 || segundo != -1 || enPausa) {
            return "la partida quedó con una selección pendiente.";
        }
        return null;
    }
}
