package org.example.memoria.model;

/** Lo que ocurrió al seleccionar un bloque. El controlador decide el mensaje según este valor. */
public enum ResultadoSeleccion {
    /** No cuenta como jugada: mismo bloque, bloque emparejado, pausa en curso o partida terminada. */
    IGNORADA,
    /** Se volteó el primer bloque del intento. */
    PRIMER_BLOQUE,
    /** El segundo bloque coincide: la pareja queda visible. */
    PAREJA,
    /** El segundo bloque no coincide: se espera un segundo y luego se ocultan. */
    NO_PAREJA,
    /** Se encontró la última pareja. */
    PARTIDA_COMPLETA
}
