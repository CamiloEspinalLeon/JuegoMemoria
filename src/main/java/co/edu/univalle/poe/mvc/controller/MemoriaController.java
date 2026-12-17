package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.EstadoPartida;
import co.edu.univalle.poe.mvc.model.JuegoMemoria;
import co.edu.univalle.poe.mvc.model.Nivel;
import co.edu.univalle.poe.mvc.model.RecordSerializar;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Random;

/** Controlador de la ventana de Bloques de memoria. */
public class MemoriaController {
    @FXML
    private ComboBox<Nivel> cmbNivel;
    @FXML
    private Button btnNuevaPartida;
    @FXML
    private Button btnGuardarPartida;
    @FXML
    private Button btnContinuarPartida;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblMensaje;
    @FXML
    private GridPane gridTablero;

    private final RecordSerializar serializador = new RecordSerializar();
    private final Random azar = new Random();
    private JuegoMemoria juego;
    private Button[] botones;
    private PauseTransition pausa;

    /** Se ejecuta al abrir la ventana. */
    @FXML
    public void initialize() {
        cmbNivel.getItems().setAll(Nivel.values());
        cmbNivel.setValue(Nivel.FACIL);
        btnGuardarPartida.setDisable(true);
        lblEstado.setText("Nivel actual · —   Intentos · 0   Parejas · 0 de 0");
        lblMensaje.setText("Elige un nivel y pulsa «Nueva partida» o «Continuar partida».");
    }

    @FXML
    protected void onNuevaPartida() {
        detenerPausaSiActiva();
        Nivel nivel = cmbNivel.getValue() != null ? cmbNivel.getValue() : Nivel.FACIL;
        juego = JuegoMemoria.nueva(nivel, azar);
        construirTablero();
        actualizarVista();
        lblMensaje.setText("Selecciona el primer bloque.");
    }

    /** Guarda la partida solo si ya empezó y no hay bloque volteado ni pausa. */
    @FXML
    protected void onGuardarPartida() {
        if (juego == null || !juego.puedeGuardar()) {
            lblMensaje.setText("Solo puedes guardar cuando la partida esté en curso y lista para un nuevo intento.");
            return;
        }
        try {
            serializador.serializarObjeto(juego.aEstado());
            lblMensaje.setText("Partida guardada correctamente.");
        } catch (IOException e) {
            lblMensaje.setText("Error al guardar la partida: " + e.getMessage());
        }
    }

    /** Recupera la partida guardada desde el archivo. */
    @FXML
    protected void onContinuarPartida() {
        detenerPausaSiActiva();
        try {
            EstadoPartida estado = serializador.deserializarObjeto();
            juego = JuegoMemoria.restaurar(estado);
            cmbNivel.setValue(juego.getNivel());
            construirTablero();
            actualizarVista();
            lblMensaje.setText("Partida recuperada. Selecciona el primer bloque.");
        } catch (IOException | ClassNotFoundException e) {
            lblMensaje.setText(e.getMessage() != null && !e.getMessage().isBlank()
                    ? e.getMessage()
                    : "No se pudo cargar la partida guardada. Inicia una nueva partida.");
            if (juego == null) {
                btnGuardarPartida.setDisable(true);
            }
        }
    }

    /** Arma los botones del tablero según el nivel. */
    private void construirTablero() {
        gridTablero.getChildren().clear();
        int total = juego.getNivel().getBloques();
        int columnas = juego.getNivel().getColumnas();
        botones = new Button[total];

        for (int i = 0; i < total; i++) {
            final int indice = i;
            Button btn = new Button("?");
            btn.setPrefSize(80, 80);
            btn.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
            btn.setOnAction(e -> manejarClickBloque(indice));
            botones[i] = btn;
            gridTablero.add(btn, i % columnas, i / columnas);
        }
    }

    /** Qué pasa cuando se le da clic a un bloque. */
    private void manejarClickBloque(int indice) {
        if (juego == null) return;

        JuegoMemoria.Resultado res = juego.seleccionar(indice);
        switch (res) {
            case IGNORADO -> {
                return;
            }
            case PRIMER_BLOQUE -> {
                actualizarVista();
                lblMensaje.setText("Selecciona el segundo bloque.");
            }
            case PAREJA -> {
                actualizarVista();
                if (juego.terminada()) {
                    lblMensaje.setText("¡Felicidades! Completaste el tablero en " + juego.getIntentos() + " intentos.");
                } else {
                    lblMensaje.setText("¡Pareja encontrada! Sigue jugando.");
                }
            }
            case NO_COINCIDE -> {
                actualizarVista();
                lblMensaje.setText("No coinciden. Espera un segundo...");
                /** Pausa de 1 segundo para que se vean antes de ocultarlos. */
                pausa = new PauseTransition(Duration.seconds(1));
                pausa.setOnFinished(e -> {
                    juego.ocultarFallo();
                    actualizarVista();
                    lblMensaje.setText("Selecciona el primer bloque.");
                });
                pausa.play();
            }
        }
    }

    /** Actualiza el texto y color de cada botón y las etiquetas de arriba. */
    private void actualizarVista() {
        for (int i = 0; i < botones.length; i++) {
            Button btn = botones[i];
            if (juego.emparejado(i)) {
                btn.setText(juego.simbolo(i));
                btn.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-background-color: #e6f7ef; -fx-border-color: #2e8b57; -fx-border-radius: 6; -fx-background-radius: 6;");
            } else if (juego.visible(i)) {
                btn.setText(juego.simbolo(i));
                btn.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-background-color: #fcebf0; -fx-border-color: #8b1e3f; -fx-border-radius: 6; -fx-background-radius: 6;");
            } else {
                btn.setText("?");
                btn.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-background-color: #f4f4f6; -fx-border-color: #d0d0d5; -fx-border-radius: 6; -fx-background-radius: 6;");
            }
        }
        lblEstado.setText(String.format("Nivel actual · %s   Intentos · %d   Parejas · %d de %d",
                juego.getNivel(),
                juego.getIntentos(),
                juego.getParejasEncontradas(),
                juego.getNivel().getParejas()));

        btnGuardarPartida.setDisable(!juego.puedeGuardar());
    }

    /** Si había una pausa corriendo, la detiene. */
    private void detenerPausaSiActiva() {
        if (pausa != null) {
            pausa.stop();
            pausa = null;
        }
    }
}
