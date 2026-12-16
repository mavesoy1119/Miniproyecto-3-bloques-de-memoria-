package org.example.memoria.model;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Reglas del juego, sin interfaz.
 * Tablero fijo de nivel Fácil (2 x 4) para que las pruebas sean predecibles:
 *   0:★  1:◆  2:●  3:▲
 *   4:★  5:◆  6:●  7:▲
 */
class PartidaTest {

    private static final List<String> FACIL_FIJO =
            List.of("★", "◆", "●", "▲", "★", "◆", "●", "▲");

    private Partida facilFijo() {
        return Partida.conDistribucion(Nivel.FACIL, FACIL_FIJO);
    }

    @Test
    void cadaSimboloApareceDosVecesEnLosTresNiveles() {
        for (Nivel nivel : Nivel.values()) {
            Partida partida = Partida.nueva(nivel, new Random(7));
            assertEquals(nivel.getBloques(), partida.getCantidadBloques(), nivel.getNombre());

            Map<String, Integer> cuenta = new HashMap<>();
            for (int i = 0; i < partida.getCantidadBloques(); i++) {
                cuenta.merge(partida.getSimbolo(i), 1, Integer::sum);
            }
            assertEquals(nivel.getParejas(), cuenta.size(), nivel.getNombre());
            for (int veces : cuenta.values()) {
                assertEquals(2, veces, nivel.getNombre());
            }
            assertNull(partida.validar());
        }
    }

    @Test
    void tamanosDeLosNiveles() {
        assertEquals(8, Nivel.FACIL.getBloques());
        assertEquals(4, Nivel.FACIL.getParejas());
        assertEquals(16, Nivel.INTERMEDIO.getBloques());
        assertEquals(8, Nivel.INTERMEDIO.getParejas());
        assertEquals(24, Nivel.AVANZADO.getBloques());
        assertEquals(12, Nivel.AVANZADO.getParejas());
    }

    @Test
    void sePuedeCompletarCadaTablero() {
        for (Nivel nivel : Nivel.values()) {
            Partida partida = Partida.nueva(nivel, new Random(42));
            completar(partida);
            assertTrue(partida.estaTerminada(), nivel.getNombre());
            assertEquals(nivel.getParejas(), partida.getParejasEncontradas());
            assertEquals(nivel.getParejas(), partida.getIntentos()); // sin errores: un intento por pareja
        }
    }

    @Test
    void dosSimbolosIgualesQuedanVisibles() {
        Partida partida = facilFijo();
        assertEquals(ResultadoSeleccion.PRIMER_BLOQUE, partida.seleccionar(0));
        assertEquals(ResultadoSeleccion.PAREJA, partida.seleccionar(4));
        assertEquals(1, partida.getIntentos());
        assertEquals(1, partida.getParejasEncontradas());
        assertTrue(partida.estaEmparejado(0));
        assertTrue(partida.estaVisible(4));
        assertTrue(partida.puedeGuardar());
    }

    @Test
    void dosSimbolosDistintosSeOcultanDespuesDeLaPausa() {
        Partida partida = facilFijo();
        partida.seleccionar(0);
        assertEquals(ResultadoSeleccion.NO_PAREJA, partida.seleccionar(1));
        assertEquals(1, partida.getIntentos());
        assertTrue(partida.estaEnPausa());
        assertTrue(partida.estaVisible(0));
        assertTrue(partida.estaVisible(1));

        partida.ocultarNoPareja();
        assertFalse(partida.estaVisible(0));
        assertFalse(partida.estaVisible(1));
        assertEquals(0, partida.getParejasEncontradas());
    }

    @Test
    void clicRepetidoSobreElMismoBloqueNoCuenta() {
        Partida partida = facilFijo();
        partida.seleccionar(0);
        assertEquals(ResultadoSeleccion.IGNORADA, partida.seleccionar(0));
        assertEquals(0, partida.getIntentos());
        assertTrue(partida.hayPrimerBloque());
    }

    @Test
    void bloqueYaEmparejadoNoCuenta() {
        Partida partida = facilFijo();
        partida.seleccionar(0);
        partida.seleccionar(4);
        assertEquals(ResultadoSeleccion.IGNORADA, partida.seleccionar(0));
        assertEquals(1, partida.getIntentos());
        assertFalse(partida.hayPrimerBloque());
    }

    @Test
    void tercerClicDuranteLaPausaSeIgnora() {
        Partida partida = facilFijo();
        partida.seleccionar(0);
        partida.seleccionar(1); // no coinciden: pausa
        assertEquals(ResultadoSeleccion.IGNORADA, partida.seleccionar(2));
        assertEquals(1, partida.getIntentos());
        assertFalse(partida.estaVisible(2));
    }

    @Test
    void noSePuedeGuardarConSeleccionPendientePausaOTerminada() {
        Partida partida = facilFijo();
        assertTrue(partida.puedeGuardar());
        partida.seleccionar(0);
        assertFalse(partida.puedeGuardar()); // selección pendiente
        partida.seleccionar(1);
        assertFalse(partida.puedeGuardar()); // pausa
        partida.ocultarNoPareja();
        assertTrue(partida.puedeGuardar());

        completar(partida);
        assertFalse(partida.puedeGuardar()); // terminada
    }

    @Test
    void mensajeDeLogroUsaElTotalDeIntentos() {
        Partida partida = facilFijo();
        partida.seleccionar(0);
        partida.seleccionar(1); // error
        partida.ocultarNoPareja();
        partida.seleccionar(0);
        partida.seleccionar(4);
        partida.seleccionar(1);
        partida.seleccionar(5);
        partida.seleccionar(2);
        partida.seleccionar(6);
        partida.seleccionar(3);
        assertEquals(ResultadoSeleccion.PARTIDA_COMPLETA, partida.seleccionar(7));
        assertEquals(5, partida.getIntentos());
        assertEquals(ResultadoSeleccion.IGNORADA, partida.seleccionar(3));
    }

    /** Completa la partida eligiendo siempre las dos posiciones de un mismo símbolo. */
    static void completar(Partida partida) {
        for (int i = 0; i < partida.getCantidadBloques(); i++) {
            if (partida.estaEmparejado(i)) {
                continue;
            }
            for (int j = i + 1; j < partida.getCantidadBloques(); j++) {
                if (partida.getSimbolo(i).equals(partida.getSimbolo(j))) {
                    partida.seleccionar(i);
                    partida.seleccionar(j);
                    break;
                }
            }
        }
    }
}
