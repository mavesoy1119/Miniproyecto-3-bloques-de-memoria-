package org.example.memoria.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guardado y recuperación con serialización, en una carpeta temporal.
 */
class ArchivoPartidaTest {

    @TempDir
    Path carpeta;

    @Test
    void recuperaNivelPosicionesParejasEIntentos() throws Exception {
        Partida original = Partida.nueva(Nivel.INTERMEDIO, new Random(3));
        // Una pareja encontrada y un intento fallido.
        int a = -1, b = -1;
        for (int j = 1; j < original.getCantidadBloques(); j++) {
            if (original.getSimbolo(0).equals(original.getSimbolo(j))) {
                b = j;
            } else if (a == -1) {
                a = j;
            }
        }
        original.seleccionar(0);
        original.seleccionar(a); // distintos
        original.ocultarNoPareja();
        original.seleccionar(0);
        original.seleccionar(b); // pareja

        ArchivoPartida archivo = new ArchivoPartida(carpeta.resolve("partida.dat"));
        archivo.guardar(original);

        // Simula cerrar y reabrir: un objeto ArchivoPartida nuevo lee desde el disco.
        Partida recuperada = new ArchivoPartida(carpeta.resolve("partida.dat")).cargar();

        assertEquals(Nivel.INTERMEDIO, recuperada.getNivel());
        assertEquals(2, recuperada.getIntentos());
        assertEquals(1, recuperada.getParejasEncontradas());
        for (int i = 0; i < original.getCantidadBloques(); i++) {
            assertEquals(original.getSimbolo(i), recuperada.getSimbolo(i), "posición " + i);
            assertEquals(original.estaEmparejado(i), recuperada.estaVisible(i), "visible " + i);
        }
        assertTrue(recuperada.puedeGuardar());

        // La partida recuperada se puede completar.
        PartidaTest.completar(recuperada);
        assertTrue(recuperada.estaTerminada());
    }

    @Test
    void cadaGuardadoReemplazaAlAnterior() throws Exception {
        ArchivoPartida archivo = new ArchivoPartida(carpeta.resolve("partida.dat"));
        archivo.guardar(Partida.nueva(Nivel.FACIL, new Random(1)));
        archivo.guardar(Partida.nueva(Nivel.AVANZADO, new Random(1)));

        assertEquals(Nivel.AVANZADO, archivo.cargar().getNivel());
        assertFalse(Files.exists(carpeta.resolve("partida.dat.tmp")));
    }

    @Test
    void sinArchivoIndicaQueNoHayPartida() {
        ArchivoPartida archivo = new ArchivoPartida(carpeta.resolve("partida.dat"));
        PartidaException e = assertThrows(PartidaException.class, archivo::cargar);
        assertEquals("No hay una partida guardada.", e.getMessage());
    }

    @Test
    void archivoConBytesInvalidos() throws Exception {
        Path ruta = carpeta.resolve("partida.dat");
        Files.writeString(ruta, "esto no es una partida");

        PartidaException e = assertThrows(PartidaException.class, new ArchivoPartida(ruta)::cargar);
        assertTrue(e.getMessage().contains("dañado"));
    }

    @Test
    void archivoConOtroTipoDeObjeto() throws Exception {
        Path ruta = carpeta.resolve("partida.dat");
        try (OutputStream archivo = Files.newOutputStream(ruta);
             ObjectOutputStream salida = new ObjectOutputStream(archivo)) {
            salida.writeObject("un String serializado");
        }

        PartidaException e = assertThrows(PartidaException.class, new ArchivoPartida(ruta)::cargar);
        assertTrue(e.getMessage().contains("no contiene una partida"));
    }

    @Test
    void partidaConEstadoIncoherenteNoSeAcepta() throws Exception {
        // Se altera a propósito el número de parejas para que no coincida con los bloques.
        Partida partida = Partida.nueva(Nivel.FACIL, new Random(1));
        java.lang.reflect.Field campo = Partida.class.getDeclaredField("parejasEncontradas");
        campo.setAccessible(true);
        campo.setInt(partida, 3);

        Path ruta = carpeta.resolve("partida.dat");
        try (OutputStream archivo = Files.newOutputStream(ruta);
             ObjectOutputStream salida = new ObjectOutputStream(archivo)) {
            salida.writeObject(partida);
        }

        PartidaException e = assertThrows(PartidaException.class, new ArchivoPartida(ruta)::cargar);
        assertTrue(e.getMessage().contains("no es válida"));
    }

    @Test
    void noGuardaConSeleccionPendiente() {
        Partida partida = Partida.nueva(Nivel.FACIL, new Random(1));
        partida.seleccionar(0);

        ArchivoPartida archivo = new ArchivoPartida(carpeta.resolve("partida.dat"));
        assertThrows(PartidaException.class, () -> archivo.guardar(partida));
        assertFalse(archivo.existe());
    }

    @Test
    void falloAlGuardarConservaLaPartidaAnterior() throws Exception {
        Path ruta = carpeta.resolve("partida.dat");
        ArchivoPartida archivo = new ArchivoPartida(ruta);
        archivo.guardar(Partida.nueva(Nivel.FACIL, new Random(1)));

        // Una carpeta con el nombre del temporal impide escribirlo: simula un fallo de escritura.
        Files.createDirectory(carpeta.resolve("partida.dat.tmp"));
        PartidaException e = assertThrows(PartidaException.class,
                () -> archivo.guardar(Partida.nueva(Nivel.AVANZADO, new Random(1))));
        assertTrue(e.getMessage().contains("No se pudo guardar"));

        assertEquals(Nivel.FACIL, archivo.cargar().getNivel());
    }
}
