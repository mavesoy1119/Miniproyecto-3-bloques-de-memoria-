package org.example.memoria.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Guarda y recupera la partida en un archivo binario mediante serialización.
 *
 * Se conserva una sola partida: cada guardado exitoso reemplaza al anterior.
 * Para no perder la partida anterior si el guardado falla a la mitad, primero se escribe
 * un archivo temporal y, solo cuando terminó bien, se reemplaza partida.dat.
 */
public class ArchivoPartida {

    private final Path ruta;

    /** Usa partida.dat en la carpeta desde donde se ejecuta el juego (la raíz del proyecto). */
    public ArchivoPartida() {
        this(Paths.get("partida.dat"));
    }

    public ArchivoPartida(Path ruta) {
        this.ruta = ruta;
    }

    public boolean existe() {
        return Files.isRegularFile(ruta);
    }

    /**
     * Serializa la partida con ObjectOutputStream.
     *
     * @throws PartidaException si la partida no se puede guardar en este momento o si falla la escritura.
     */
    public void guardar(Partida partida) throws PartidaException {
        if (!partida.puedeGuardar()) {
            throw new PartidaException("Solo se puede guardar entre intentos, con la partida en curso.");
        }

        Path temporal = ruta.resolveSibling(ruta.getFileName() + ".tmp");
        // try con recursos: los flujos se cierran solos, aunque ocurra una excepción.
        try (OutputStream archivo = Files.newOutputStream(temporal);
             ObjectOutputStream salida = new ObjectOutputStream(archivo)) {
            salida.writeObject(partida);
        } catch (IOException e) {
            borrarSinError(temporal);
            throw new PartidaException("No se pudo guardar la partida: " + e.getMessage(), e);
        }

        try {
            Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            borrarSinError(temporal);
            throw new PartidaException("No se pudo guardar la partida: " + e.getMessage(), e);
        }
    }

    /**
     * Deserializa la partida con ObjectInputStream, comprueba su tipo y valida su estado.
     *
     * @throws PartidaException si no hay partida guardada, si el archivo no se puede leer
     *                          o si su contenido no es una partida válida.
     */
    public Partida cargar() throws PartidaException {
        if (!existe()) {
            throw new PartidaException("No hay una partida guardada.");
        }

        Object objeto;
        try (InputStream archivo = Files.newInputStream(ruta);
             ObjectInputStream entrada = new ObjectInputStream(archivo)) {
            objeto = entrada.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new PartidaException("El archivo de la partida guardada está dañado o no es válido.", e);
        }

        // Comprobar el tipo antes de usarlo.
        if (!(objeto instanceof Partida partida)) {
            throw new PartidaException("El archivo guardado no contiene una partida de Bloques de memoria.");
        }

        String error = partida.validar();
        if (error != null) {
            throw new PartidaException("La partida guardada no es válida: " + error);
        }
        return partida;
    }

    private void borrarSinError(Path archivo) {
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException ignorada) {
            // Si no se puede borrar el temporal no afecta la partida guardada.
        }
    }
}
