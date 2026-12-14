package com.examen.ui;

import com.examen.model.Categoria;
import com.examen.model.Producto;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

import java.time.LocalDate;

/**
 * Formulario para crear o editar un producto, en ventana modal.
 * Quien lo abre llama a nuevo() o editar(p) y, al cerrarse, mira isGuardado() para recargar.
 */
public class FormularioProductoController {

    private static final int MAX_DESCRIPCION = 255;

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtNombre;
    @FXML
    private ComboBox<Categoria> cbCategoria;
    @FXML
    private TextField txtPrecio;
    @FXML
    private Spinner<Integer> spStock;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private CheckBox chkDisponible;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private Label lblContador;
    @FXML
    private Label lblError;

    private Producto producto;
    private boolean guardado;

    @FXML
    private void initialize() {
        cbCategoria.getItems().setAll(Categoria.values());
        spStock.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9999, 0));
        Campos.formatoFecha(dpFecha);
        Campos.soloDecimales(txtPrecio);

        // Diseño defensivo: no deja escribir más de 255 caracteres, y el contador se actualiza solo (binding)
        txtDescripcion.setTextFormatter(new TextFormatter<String>(cambio ->
                cambio.getControlNewText().length() <= MAX_DESCRIPCION ? cambio : null));
        lblContador.textProperty().bind(txtDescripcion.lengthProperty().asString("%d/" + MAX_DESCRIPCION));

        // Sin stock no puede estar disponible: se desmarca y se desactiva la casilla
        spStock.valueProperty().addListener((observable, antes, ahora) -> {
            if (ahora != null && ahora == 0) {
                chkDisponible.setSelected(false);
            }
        });
        chkDisponible.disableProperty().bind(spStock.valueProperty().isEqualTo(0));
    }

    /** Preparar el formulario vacío. */
    public void nuevo() {
        producto = new Producto();
        lblTitulo.setText("Nuevo producto");
        spStock.getValueFactory().setValue(1);
        dpFecha.setValue(LocalDate.now());
        chkDisponible.setSelected(true);
    }

    /** Preparar el formulario con los datos de un producto. Se edita una copia: si se cancela, no cambia nada. */
    public void editar(Producto original) {
        producto = original.copia();
        lblTitulo.setText("Editar producto #" + producto.getId());
        txtNombre.setText(producto.getNombre());
        cbCategoria.setValue(producto.getCategoria());
        txtPrecio.setText(producto.getPrecio() == null ? "" : String.format("%.2f", producto.getPrecio()));
        spStock.getValueFactory().setValue(producto.getStock());
        dpFecha.setValue(producto.getFechaAlta());
        chkDisponible.setSelected(producto.isDisponible());
        txtDescripcion.setText(producto.getDescripcion());
    }

    @FXML
    private void guardar() {
        // & (no &&) para que se comprueben y marquen TODOS los campos, no solo hasta el primero que falle
        boolean completo = Campos.requerido(txtNombre) & Campos.requerido(cbCategoria) & Campos.requerido(txtPrecio);
        if (!completo) {
            lblError.setText("Rellena los campos marcados en rojo.");
            return;
        }
        try {
            producto.setNombre(txtNombre.getText());
            producto.setCategoria(cbCategoria.getValue());
            producto.setPrecio(Campos.leerNumero(txtPrecio, "precio"));
            producto.setStock(spStock.getValue());
            producto.setFechaAlta(dpFecha.getValue());
            producto.setDisponible(chkDisponible.isSelected());
            producto.setDescripcion(txtDescripcion.getText());
            Servicios.productos().guardar(producto);     // aquí se valida (precio > 0, fecha no futura…)
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        } catch (RuntimeException e) {
            Avisos.errorDatos(e);
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    public boolean isGuardado() {
        return guardado;
    }

    /** La ventana se saca de cualquier nodo: nodo.getScene().getWindow() */
    private void cerrar() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }
}
