package com.examen.ui;

import com.examen.model.Categoria;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Ejemplos del tema 2, uno por tarjeta. No usan el servicio: son para copiar el trozo que haga falta.
 */
public class ComponentesController {

    private static final Locale ESPANA = Locale.forLanguageTag("es-ES");

    @FXML
    private ScrollPane raizVista;

    // 1 · binding
    @FXML
    private Slider sldTamano;
    @FXML
    private Label lblTamano;
    @FXML
    private Label lblMuestra;
    @FXML
    private TextField txtOrigen;
    @FXML
    private TextField txtCopia;
    @FXML
    private Label lblSaludo;
    @FXML
    private CheckBox chkActivo;
    @FXML
    private Label lblActivo;

    // 2 · selección
    @FXML
    private ToggleGroup grupoTalla;
    @FXML
    private ChoiceBox<String> chColor;
    @FXML
    private ListView<Categoria> lstCategorias;
    @FXML
    private Label lblSeleccion;

    // 3 · fechas
    @FXML
    private DatePicker dpFecha;
    @FXML
    private Spinner<Integer> spDias;
    @FXML
    private Label lblFechaInfo;
    @FXML
    private Label lblFechaDate;

    // 4 · eventos
    @FXML
    private VBox zonaEventos;
    @FXML
    private Button btnEvento;
    @FXML
    private CheckBox chkConsumir;
    @FXML
    private TextField txtSoloNumeros;
    @FXML
    private ListView<String> lstRegistro;

    // 5 · hilos
    @FXML
    private Label lblReloj;
    @FXML
    private Button btnTarea;
    @FXML
    private ProgressBar barraTarea;
    @FXML
    private Label lblTarea;

    // 6 · más controles
    @FXML
    private ColorPicker selectorColor;
    @FXML
    private Rectangle rectangulo;
    @FXML
    private ToggleButton tglNegrita;
    @FXML
    private Label lblNegrita;

    private Timeline reloj;

    /** Orden: constructor → se rellenan los @FXML → initialize(). Por eso todo se configura aquí. */
    @FXML
    private void initialize() {
        ejemploBinding();
        ejemploSeleccion();
        ejemploFechas();
        ejemploEventos();
        ejemploReloj();
        ejemploOtros();
    }

    // ===================== 1 · Propiedades y binding =====================

    private void ejemploBinding() {
        // bind: lblTamano SIEMPRE muestra el valor del slider (y ya no se puede hacer setText a mano)
        lblTamano.textProperty().bind(sldTamano.valueProperty().asString("%.0f px"));

        // ChangeListener: (observable, valorAnterior, valorNuevo) → se ejecuta en cada cambio
        sldTamano.valueProperty().addListener((observable, antes, ahora) ->
                lblMuestra.setStyle("-fx-font-size: " + ahora.intValue() + "px;"));   // estilo en línea

        // bindBidirectional: los dos campos se copian entre sí
        txtCopia.textProperty().bindBidirectional(txtOrigen.textProperty());

        // Bindings.concat: texto formado por varias partes; cambia solo
        lblSaludo.textProperty().bind(Bindings.concat("Hola, ", txtOrigen.textProperty(), "!"));

        // Bindings.when(condición).then(valor).otherwise(otro): el "if" de los bindings
        lblActivo.textProperty().bind(
                Bindings.when(chkActivo.selectedProperty()).then("✔ Activado").otherwise("✘ Desactivado"));
    }

    // ===================== 2 · Selección =====================

    private void ejemploSeleccion() {
        lstCategorias.getItems().setAll(Categoria.values());
        lstCategorias.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lstCategorias.getSelectionModel().select(0);

        // Un mismo método para los tres: cualquier cambio vuelve a escribir el resumen
        grupoTalla.selectedToggleProperty().addListener((o, antes, ahora) -> resumirSeleccion());
        chColor.valueProperty().addListener((o, antes, ahora) -> resumirSeleccion());
        lstCategorias.getSelectionModel().selectedItemProperty().addListener((o, antes, ahora) -> resumirSeleccion());
        resumirSeleccion();
    }

    private void resumirSeleccion() {
        // getSelectedToggle() devuelve un Toggle; userData es el valor que pusimos en el FXML
        String talla = grupoTalla.getSelectedToggle() == null
                ? "—" : grupoTalla.getSelectedToggle().getUserData().toString();
        List<Categoria> categorias = lstCategorias.getSelectionModel().getSelectedItems();
        lblSeleccion.setText("Talla: " + talla + " · Color: " + chColor.getValue() + " · Categorías: " + categorias);
    }

    // ===================== 3 · Fechas =====================

    private void ejemploFechas() {
        Campos.formatoFecha(dpFecha);
        dpFecha.setValue(LocalDate.now());
        spDias.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 365, 30));

        dpFecha.valueProperty().addListener((o, antes, ahora) -> describirFecha());
        spDias.valueProperty().addListener((o, antes, ahora) -> describirFecha());
        describirFecha();
    }

    private void describirFecha() {
        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) {
            lblFechaInfo.setText("Escribe una fecha válida (dd/mm/aaaa).");
            lblFechaDate.setText("");
            return;
        }
        LocalDate despues = fecha.plusDays(spDias.getValue());
        String dia = fecha.getDayOfWeek().getDisplayName(TextStyle.FULL, ESPANA);
        lblFechaInfo.setText(dia + " " + Campos.fecha(fecha) + "  +" + spDias.getValue() + " días → " + Campos.fecha(despues));

        // LocalDate ↔ java.util.Date (por si el modelo o la BD usan Date): siempre pasando por la zona horaria
        Date comoDate = Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalDate deVuelta = comoDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        lblFechaDate.setText("Como java.util.Date: " + comoDate + "  ·  de vuelta: " + deVuelta);
    }

    // ===================== 4 · Eventos =====================

    /**
     * Un evento viaja así: 1) CAPTURA de fuera a dentro (filtros, addEventFilter) → 2) el nodo destino →
     * 3) BURBUJA de dentro a fuera (manejadores, addEventHandler). consume() corta el viaje.
     * setOnAction(...) / onAction="#metodo" es un manejador más.
     */
    private void ejemploEventos() {
        zonaEventos.addEventFilter(ActionEvent.ACTION, evento -> {
            if (evento.getTarget() != btnEvento) {
                return;                                     // el CheckBox también lanza ActionEvent: lo ignoramos
            }
            registrar("1. FILTRO del contenedor (captura)");
            if (chkConsumir.isSelected()) {
                registrar("   consume() → el botón ya no se entera");
                evento.consume();
            }
        });
        btnEvento.addEventHandler(ActionEvent.ACTION, evento -> registrar("2. MANEJADOR del botón (destino)"));
        zonaEventos.addEventHandler(ActionEvent.ACTION, evento -> {
            if (evento.getTarget() == btnEvento) {
                registrar("3. MANEJADOR del contenedor (burbuja)");
            }
        });

        // Filtro de teclado: si el carácter no es un dígito, se consume y no llega al campo
        txtSoloNumeros.addEventFilter(KeyEvent.KEY_TYPED, evento -> {
            if (!evento.getCharacter().matches("\\d")) {
                evento.consume();
            }
        });
    }

    private void registrar(String linea) {
        lstRegistro.getItems().add(linea);
        lstRegistro.scrollTo(lstRegistro.getItems().size() - 1);
    }

    @FXML
    private void limpiarRegistro() {
        lstRegistro.getItems().clear();
    }

    // ===================== 5 · Hilos =====================

    /** Timeline: repite algo cada X tiempo EN el hilo de JavaFX (se puede tocar la interfaz sin runLater). */
    private void ejemploReloj() {
        DateTimeFormatter hora = DateTimeFormatter.ofPattern("HH:mm:ss");
        reloj = new Timeline(new KeyFrame(Duration.seconds(1), evento -> lblReloj.setText(LocalTime.now().format(hora))));
        reloj.setCycleCount(Animation.INDEFINITE);
        reloj.play();
        lblReloj.setText(LocalTime.now().format(hora));

        // Al cambiar de vista, esta deja de estar en la escena: se para el reloj para que no siga en marcha
        raizVista.sceneProperty().addListener((o, antes, ahora) -> {
            if (ahora == null) {
                reloj.stop();
            }
        });
    }

    /**
     * Task: trabajo largo en OTRO hilo para que la ventana no se congele.
     * Desde call() NO se toca la interfaz: se usa updateProgress/updateMessage (o Platform.runLater).
     */
    @FXML
    private void lanzarTarea() {
        Task<Integer> tarea = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                int pasos = 30;
                for (int i = 1; i <= pasos; i++) {
                    Thread.sleep(100);                      // simula algo lento (BD, fichero, red…)
                    updateProgress(i, pasos);
                    updateMessage("Procesando " + i + " de " + pasos + "…");
                }
                return pasos;
            }
        };
        barraTarea.progressProperty().bind(tarea.progressProperty());
        lblTarea.textProperty().bind(tarea.messageProperty());
        btnTarea.disableProperty().bind(tarea.runningProperty());

        // setOnSucceeded se ejecuta ya en el hilo de JavaFX
        tarea.setOnSucceeded(evento -> {
            lblTarea.textProperty().unbind();
            lblTarea.setText("Terminada: " + tarea.getValue() + " elementos procesados.");
        });
        tarea.setOnFailed(evento -> {
            lblTarea.textProperty().unbind();
            lblTarea.setText("Error: " + tarea.getException().getMessage());
        });

        Thread hilo = new Thread(tarea);
        hilo.setDaemon(true);                               // no impide cerrar la aplicación
        hilo.start();
    }

    // ===================== 6 · Más controles =====================

    private void ejemploOtros() {
        selectorColor.setValue(Color.web("#1e3a6e"));
        rectangulo.fillProperty().bind(selectorColor.valueProperty());

        lblNegrita.styleProperty().bind(
                Bindings.when(tglNegrita.selectedProperty()).then("-fx-font-weight: bold;").otherwise(""));
    }

    @FXML
    private void mostrarAviso() {
        Avisos.aviso("Esto es un Alert de tipo WARNING.");
    }

    @FXML
    private void pedirTexto() {
        Avisos.pedirTexto("¿Cómo te llamas?", "").ifPresent(nombre -> Avisos.info("Hola, " + nombre + "."));
    }

    @FXML
    private void elegirOpcion() {
        Avisos.elegir("Elige una categoría:", List.of(Categoria.values()))
                .ifPresent(categoria -> Avisos.info("Has elegido " + categoria + "."));
    }

    @FXML
    private void mostrarError() {
        Avisos.error("Esto es un Alert de tipo ERROR.");
    }
}
