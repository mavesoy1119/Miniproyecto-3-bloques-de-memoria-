package org.example.memoria.model;

/**
 * Error al guardar o recuperar la partida. El mensaje ya viene listo para la interfaz.
 */
public class PartidaException extends Exception {

    public PartidaException(String mensaje) {
        super(mensaje);
    }

    public PartidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
