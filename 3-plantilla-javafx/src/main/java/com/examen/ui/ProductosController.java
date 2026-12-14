package com.examen.ui;

import com.examen.model.Categoria;
import com.examen.model.Producto;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Listado de productos (como OfertasController de Cursus): tabla, filtros en vivo,
 * cambio de categoría con doble clic, y botones para ver, crear, editar, borrar, exportar e imprimir.
 */
public class ProductosController {

    @FXML
    private Label lblTotal;
    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<Categoria> cbCategoria;
    @FXML
    private CheckBox chkDisponibles;
    @FXML
    private TableView<Producto> tabla;
    @FXML
    private TableColumn<Producto, Integer> colId;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, Categoria> colCategoria;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Integer> colStock;
    @FXML
    private TableColumn<Producto, LocalDate> colFecha;
    @FXML
    private TableColumn<Producto, String> colDisponible;
    @FXML
    private Button btnVer;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnBorrar;
    @FXML
    private MenuItem menuVer;
    @FXML
    private MenuItem menuEditar;
    @FXML
    private MenuItem menuBorrar;

    /** Todos los productos. La tabla no muestra esta lista, sino la filtrada y ordenada que la envuelve. */
    private final ObservableList<Producto> datos = FXCollections.observableArrayList();
    private FilteredList<Producto> filtrados;

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFiltros();
        configurarSeleccion();
        cargar();
    }

    private void configurarColumnas() {
        // PropertyValueFactory("nombre") llama a getNombre(). Si el texto no coincide con un getter, la columna sale vacía.
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaAlta"));
        // Con lambda, para un valor calculado (no hay getter que devuelva "Sí"/"No"):
        colDisponible.setCellValueFactory(fila ->
                new SimpleStringProperty(fila.getValue().isDisponible() ? "Sí" : "No"));

        // setCellFactory = CÓMO se pinta la celda. Siempre: super.updateItem y comprobar "vacia".
        colPrecio.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Double precio, boolean vacia) {
                super.updateItem(precio, vacia);
                setText(vacia ? null : Campos.precio(precio));
            }
        });
        colFecha.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia ? null : Campos.fecha(fecha));
            }
        });
        colStock.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Integer stock, boolean vacia) {
                super.updateItem(stock, vacia);
                setText(vacia || stock == null ? null : String.valueOf(stock));
                // Las celdas se REUTILIZAN al hacer scroll: hay que quitar la clase antes de ponerla.
                getStyleClass().remove("stock-bajo");
                if (!vacia && stock != null && stock < 5) {
                    getStyleClass().add("stock-bajo");
                }
            }
        });

        // Categoría editable con doble clic (ComboBoxTableCell), con un color por categoría.
        tabla.setEditable(true);
        colCategoria.setEditable(true);
        colCategoria.setCellFactory(columna -> {
            ComboBoxTableCell<Producto, Categoria> celda = new ComboBoxTableCell<>(Categoria.values()) {
                @Override
                public void updateItem(Categoria categoria, boolean vacia) {
                    super.updateItem(categoria, vacia);
                    getStyleClass().removeIf(clase -> clase.startsWith("categoria-"));
                    if (!vacia && categoria != null && !isEditing()) {
                        getStyleClass().add("categoria-" + categoria.name());
                    }
                }
            };
            celda.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !celda.isEmpty() && !celda.isEditing()) {
                    celda.getTableView().edit(celda.getIndex(), colCategoria);
                }
                evento.consume();   // para que el doble clic de la fila (abrir detalle) no salte también
            });
            return celda;
        });
        colCategoria.setOnEditCommit(evento -> cambiarCategoria(evento.getRowValue(), evento.getNewValue()));

        // Doble clic en una fila → detalle
        tabla.setRowFactory(t -> {
            TableRow<Producto> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getButton() == MouseButton.PRIMARY && evento.getClickCount() == 2 && !fila.isEmpty()) {
                    ver();
                }
            });
            return fila;
        });

        // Tecla Supr → borrar (KeyEvent)
        tabla.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.DELETE && tabla.getSelectionModel().getSelectedItem() != null) {
                borrar();
            }
        });
    }

    /**
     * Filtrado en vivo: FilteredList se queda con los que cumplen el predicado,
     * SortedList permite seguir ordenando con clic en la cabecera.
     */
    private void configurarFiltros() {
        cbCategoria.getItems().setAll(Categoria.values());

        filtrados = new FilteredList<>(datos, p -> true);
        SortedList<Producto> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        // Binding: el contador cambia solo cuando cambia la lista filtrada
        lblTotal.textProperty().bind(Bindings.size(filtrados).asString("%d productos"));

        // Listeners: cada vez que cambia un filtro, se vuelve a filtrar
        txtBuscar.textProperty().addListener((observable, antes, ahora) -> filtrar());
        cbCategoria.valueProperty().addListener((observable, antes, ahora) -> filtrar());
        chkDisponibles.selectedProperty().addListener((observable, antes, ahora) -> filtrar());
    }

    private void filtrar() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        Categoria categoria = cbCategoria.getValue();
        boolean soloDisponibles = chkDisponibles.isSelected();
        filtrados.setPredicate(p ->
                p.getNombre().toLowerCase().contains(texto)
                        && (categoria == null || p.getCategoria() == categoria)
                        && (!soloDisponibles || p.isDisponible()));
    }

    @FXML
    private void limpiarFiltros() {
        txtBuscar.clear();
        cbCategoria.setValue(null);
        chkDisponibles.setSelected(false);
    }

    /** Sin fila seleccionada, los botones y opciones del menú contextual están desactivados. */
    private void configurarSeleccion() {
        BooleanBinding sinSeleccion = tabla.getSelectionModel().selectedItemProperty().isNull();
        btnVer.disableProperty().bind(sinSeleccion);
        btnEditar.disableProperty().bind(sinSeleccion);
        btnBorrar.disableProperty().bind(sinSeleccion);
        menuVer.disableProperty().bind(sinSeleccion);
        menuEditar.disableProperty().bind(sinSeleccion);
        menuBorrar.disableProperty().bind(sinSeleccion);
    }

    /** Vuelve a pedir los datos al servicio (después de crear, editar o borrar). */
    private void cargar() {
        try {
            datos.setAll(Servicios.productos().listar());
        } catch (RuntimeException e) {
            Avisos.errorDatos(e);
        }
    }

    @FXML
    private void ver() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        // Pasar datos a otra vista: se carga, se obtiene su controlador y se llama a un método suyo
        DetalleProductoController detalle = Navegador.mostrar("detalle-producto.fxml");
        detalle.mostrar(seleccionado.getId());
    }

    @FXML
    private void nuevo() {
        FormularioProductoController formulario = Navegador.abrirDialogo(
                "formulario-producto.fxml", "Nuevo producto", FormularioProductoController::nuevo);
        if (formulario.isGuardado()) {
            cargar();
        }
    }

    @FXML
    private void editar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        FormularioProductoController formulario = Navegador.abrirDialogo(
                "formulario-producto.fxml", "Editar producto", f -> f.editar(seleccionado));
        if (formulario.isGuardado()) {
            cargar();
        }
    }

    @FXML
    private void borrar() {
        Producto seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        if (!Avisos.confirmar("¿Borrar «" + seleccionado.getNombre() + "»?\nNo se puede deshacer.", "Borrar")) {
            return;
        }
        try {
            Servicios.productos().borrar(seleccionado.getId());
            cargar();
        } catch (IllegalArgumentException e) {
            Avisos.error(e.getMessage());
        } catch (RuntimeException e) {
            Avisos.errorDatos(e);
        }
    }

    private void cambiarCategoria(Producto producto, Categoria categoria) {
        try {
            Servicios.productos().cambiarCategoria(producto, categoria);
        } catch (RuntimeException e) {
            Avisos.errorDatos(e);
        }
        cargar();
    }

    /** Guarda en CSV lo que se ve ahora en la tabla (con filtros y orden). */
    @FXML
    private void exportarCsv() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Exportar a CSV");
        selector.setInitialFileName("productos.csv");
        selector.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
        File archivo = selector.showSaveDialog(tabla.getScene().getWindow());
        if (archivo == null) {
            return;                                  // ha cancelado
        }
        try (PrintWriter salida = new PrintWriter(archivo, StandardCharsets.UTF_8)) {
            salida.println("id;nombre;categoria;precio;stock;fechaAlta;disponible");
            for (Producto p : tabla.getItems()) {
                salida.printf("%d;%s;%s;%.2f;%d;%s;%s%n", p.getId(), p.getNombre(), p.getCategoria().name(),
                        p.getPrecio(), p.getStock(), Campos.fecha(p.getFechaAlta()), p.isDisponible() ? "sí" : "no");
            }
            Avisos.info("Se han exportado " + tabla.getItems().size() + " productos a\n" + archivo.getName());
        } catch (IOException e) {
            Avisos.error("No se ha podido guardar el archivo.\n\n" + e.getMessage());
        }
    }

    /** Informe sencillo: imprime la tabla tal como se ve (o la guarda como PDF con la impresora de PDF). */
    @FXML
    private void imprimir() {
        PrinterJob trabajo = PrinterJob.createPrinterJob();
        if (trabajo == null) {
            Avisos.aviso("No hay ninguna impresora configurada.");
            return;
        }
        if (trabajo.showPrintDialog(tabla.getScene().getWindow()) && trabajo.printPage(tabla)) {
            trabajo.endJob();
        }
    }
}
