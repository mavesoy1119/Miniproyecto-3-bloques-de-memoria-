package org.example.memoria.controller;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.example.memoria.model.ArchivoPartida;
import org.example.memoria.model.Nivel;
import org.example.memoria.model.Partida;
import org.example.memoria.model.PartidaException;
import org.example.memoria.model.ResultadoSeleccion;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador: atiende los botones y los clics en los bloques, le pide al modelo que
 * procese cada selección y actualiza la vista con el estado del modelo.
 */
public class MemoriaController {

    @FXML
    private VBox raiz;

    @FXML
    private ComboBox<Nivel> cmbNivel;

    @FXML
    private Button btnNuevaPartida;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnContinuar;

    @FXML
    private Label lblEstado;

    @FXML
    private Label lblMensaje;

    @FXML
    private GridPane gridTablero;

    private final ArchivoPartida archivoPartida = new ArchivoPartida();

    /** Partida actual; null si todavía no se ha iniciado ni recuperado ninguna. */
    private Partida partida;

    /** Un Button por bloque, en el mismo orden que los bloques del modelo. */
    private final List<Button> botones = new ArrayList<>();

    /** Pausa de un segundo antes de ocultar dos bloques distintos. */
    private PauseTransition pausa;

    @FXML
    public void initialize() {
        cmbNivel.getItems().setAll(Nivel.values());
        cmbNivel.getSelectionModel().select(Nivel.FACIL);
        btnGuardar.setDisable(true);
        lblEstado.setText("Elige un nivel y pulsa Nueva partida, o Continuar partida para retomar la guardada.");
        mostrarMensaje("");
    }

    @FXML
    private void onNuevaPartida() {
        detenerPausa();
        Nivel nivel = cmbNivel.getValue();
        iniciarTablero(Partida.nueva(nivel));
        mostrarMensaje("Selecciona el primer bloque.");
    }

    @FXML
    private void onGuardarPartida() {
        if (partida == null) {
            return;
        }
        try {
            archivoPartida.guardar(partida);
            // Solo se confirma cuando el guardado terminó sin errores.
            mostrarMensaje("Partida guardada. Puedes cerrar el juego y continuarla después.");
        } catch (PartidaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onContinuarPartida() {
        Partida recuperada;
        try {
            recuperada = archivoPartida.cargar();
        } catch (PartidaException e) {
            // La partida que estuviera en pantalla no se toca; el jugador puede seguir o iniciar una nueva.
            mostrarError(e.getMessage() + " Puedes iniciar una partida nueva.");
            return;
        }
        detenerPausa();
        cmbNivel.getSelectionModel().select(recuperada.getNivel());
        iniciarTablero(recuperada);
        mostrarMensaje("Partida recuperada. Selecciona el primer bloque.");
    }

    /** Crea un Button por bloque en el GridPane según las filas y columnas del nivel. */
    private void iniciarTablero(Partida nuevaPartida) {
        partida = nuevaPartida;
        botones.clear();
        gridTablero.getChildren().clear();

        int columnas = partida.getNivel().getColumnas();
        for (int i = 0; i < partida.getCantidadBloques(); i++) {
            Button boton = new Button();
            boton.getStyleClass().add("bloque");
            final int posicion = i;
            boton.setOnAction(evento -> onBloqueSeleccionado(posicion));
            botones.add(boton);
            gridTablero.add(boton, i % columnas, i / columnas);
        }
        actualizarVista();
        ajustarVentana();
    }

    /**
     * La ventana toma su tamaño al abrirse, con el tablero vacío. Intermedio y Avanzado tienen
     * cuatro filas, así que la ventana se ajusta al nuevo tablero para que los bloques no queden
     * encima de las etiquetas ni se corte la última fila.
     */
    private void ajustarVentana() {
        if (raiz.getScene() != null && raiz.getScene().getWindow() != null) {
            raiz.getScene().getWindow().sizeToScene();
        }
    }

    /** Clic en un bloque. */
    private void onBloqueSeleccionado(int posicion) {
        if (partida == null || partida.estaEnPausa()) {
            return; // durante la pausa el tablero ignora las selecciones
        }

        ResultadoSeleccion resultado = partida.seleccionar(posicion);
        switch (resultado) {
            case IGNORADA -> {
                if (!partida.estaTerminada()) {
                    mostrarMensaje("Ese bloque ya está volteado o emparejado: no cuenta como jugada.");
                }
            }
            case PRIMER_BLOQUE -> mostrarMensaje("Selecciona el segundo bloque.");
            case PAREJA -> mostrarMensaje("¡Pareja encontrada! Selecciona el primer bloque.");
            case NO_PAREJA -> {
                mostrarMensaje("No coinciden.");
                iniciarPausa();
            }
            case PARTIDA_COMPLETA -> mostrarLogro();
        }
        actualizarVista();
    }

    private void iniciarPausa() {
        pausa = new PauseTransition(Duration.seconds(1));
        pausa.setOnFinished(evento -> {
            partida.ocultarNoPareja();
            mostrarMensaje("Selecciona el primer bloque.");
            actualizarVista();
        });
        pausa.play();
    }

    /** Si se inicia o recupera otra partida durante la pausa, la pausa vieja no debe tocar la nueva. */
    private void detenerPausa() {
        if (pausa != null) {
            pausa.stop();
            pausa = null;
        }
    }

    private void mostrarLogro() {
        lblMensaje.getStyleClass().removeAll("mensaje-error");
        if (!lblMensaje.getStyleClass().contains("mensaje-logro")) {
            lblMensaje.getStyleClass().add("mensaje-logro");
        }
        lblMensaje.setText("¡Lo lograste! Encontraste las " + partida.getTotalParejas()
                + " parejas en " + partida.getIntentos() + " intentos.");
    }

    /** Copia el estado del modelo a la vista. */
    private void actualizarVista() {
        for (int i = 0; i < botones.size(); i++) {
            Button boton = botones.get(i);
            boton.getStyleClass().removeAll("bloque-oculto", "bloque-volteado", "bloque-emparejado");
            boton.setGraphic(null);

            if (partida.estaEmparejado(i)) {
                boton.setText(partida.getSimbolo(i));
                boton.getStyleClass().add("bloque-emparejado");
                Label marca = new Label("✓");
                marca.setStyle("-fx-font-size: 11px; -fx-text-fill: #1e8449;");
                boton.setGraphic(marca);
                boton.setContentDisplay(ContentDisplay.RIGHT);
            } else if (partida.estaVisible(i)) {
                boton.setText(partida.getSimbolo(i));
                boton.getStyleClass().add("bloque-volteado");
            } else {
                boton.setText("?");
                boton.getStyleClass().add("bloque-oculto");
            }
        }

        lblEstado.setText("Nivel actual · " + partida.getNivel().getNombre()
                + "     Intentos · " + partida.getIntentos()
                + "     Parejas · " + partida.getParejasEncontradas() + " de " + partida.getTotalParejas());

        // Guardar solo entre intentos: ni con un bloque pendiente, ni en pausa, ni con la partida terminada.
        btnGuardar.setDisable(!partida.puedeGuardar());
    }

    private void mostrarMensaje(String texto) {
        lblMensaje.getStyleClass().removeAll("mensaje-error", "mensaje-logro");
        lblMensaje.setText(texto);
    }

    private void mostrarError(String texto) {
        lblMensaje.getStyleClass().removeAll("mensaje-logro");
        if (!lblMensaje.getStyleClass().contains("mensaje-error")) {
            lblMensaje.getStyleClass().add("mensaje-error");
        }
        lblMensaje.setText(texto);
    }
}
