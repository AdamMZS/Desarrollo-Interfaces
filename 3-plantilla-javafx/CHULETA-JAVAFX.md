# Chuleta JavaFX + FXML · Desarrollo de Interfaces

Todo para copiar y adaptar. La plantilla tiene cada cosa funcionando; entre corchetes, dónde mirarla.
La estructura es la de **Cursus** (menú lateral + `Navegador` + `Avisos` + `Campos` + `Servicios`).
Si el examen parte de un proyecto del profe tipo **InventarioApp** (`SceneNavigator`), mira la sección 20.

---

## 1. Estructura

```text
src/main/java/com/examen/
├── Main.java                 main() → Application.launch(App.class)        ← EJECUTA ESTA
├── model/                    Producto, Categoria (POJO + enum)
├── dao/                      ProductoDAO (interfaz) · ProductoMemoriaDAO · ProductoJdbcDAO
├── service/                  ProductoService: validaciones y reglas
└── ui/
    ├── App.java              extends Application · start(Stage)
    ├── Navegador.java        cambiarEscena · mostrar · abrirDialogo · tema oscuro
    ├── Servicios.java        crea los servicios una vez (singleton)
    ├── Sesion.java           datos compartidos (usuario logueado)
    ├── Avisos.java           Alert: info / aviso / error / confirmar / pedirTexto / elegir
    ├── Campos.java           requerido · leerNumero · marcar · formatoFecha · precio · fecha
    └── *Controller.java      uno por vista
src/main/resources/com/examen/ui/      ← MISMO paquete que Navegador
    ├── *.fxml · estilos.css · oscuro.css · img/logo.png
```

**Por qué `Main` aparte:** si la clase con `main` hereda de `Application`, IntelliJ dice
*"JavaFX runtime components are missing"*. Con una clase normal que llama a `Application.launch` no pasa.

**Por qué el FXML en el mismo paquete que `Navegador`:** `Navegador.class.getResource("productos.fxml")`
busca al lado de la clase. Si devuelve `null` → `Location is not set`.

Si el proyecto tiene `module-info.java` (el de IntelliJ "New JavaFX Project" lo crea):

```java
module com.examen {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;                          // JDBC
    requires mysql.connector.j;                 // si el driver no aparece: "No suitable driver"
    opens com.examen.ui to javafx.fxml;         // SIN esto: IllegalAccessException al cargar el FXML
    opens com.examen.model to javafx.base;      // para PropertyValueFactory
    exports com.examen;
}
```

---

## 2. FXML ↔ controlador (lo que más falla)

| En el FXML | En el controlador | Si no coincide |
|---|---|---|
| `fx:controller="com.examen.ui.LoginController"` | la clase (nombre completo) | `ClassNotFoundException` |
| `fx:id="txtUsuario"` | `@FXML private TextField txtUsuario;` (mismo nombre y tipo) | `null` → `NullPointerException` |
| `onAction="#entrar"` | `@FXML private void entrar()` (o `entrar(ActionEvent e)`) | `Error resolving onAction='#entrar'` |

**Orden al cargar:** constructor → se rellenan los `@FXML` → `initialize()`. En el constructor los `@FXML`
todavía son `null`; todo lo que los use va en `initialize`.

```java
@FXML
private void initialize() { ... }          // estilo Cursus

// o, estilo del profe:
public class MainController implements Initializable {
    @Override
    public void initialize(URL location, ResourceBundle resources) { ... }
}
```

`fx:include` mete un FXML dentro de otro: `<fx:include source="cabecera.fxml"/>`.

---

## 3. Navegación [Navegador]

```java
// 1) Cambiar la escena entera (login → principal)
Navegador.cambiarEscena("principal.fxml", "Inventario");

// 2) Cambiar solo el centro del BorderPane (el menú lateral se queda)
Navegador.mostrar("productos.fxml");

// 3) Ventana modal que espera a cerrarse
FormularioProductoController f = Navegador.abrirDialogo(
        "formulario-producto.fxml", "Editar producto", c -> c.editar(seleccionado));
if (f.isGuardado()) { cargar(); }
```

Por dentro:

```java
FXMLLoader loader = new FXMLLoader(Navegador.class.getResource(fxml));
Parent vista = loader.load();
raiz.setCenter(vista);                         // o stage.setScene(new Scene(vista))
return loader.getController();                 // para pasarle datos

Stage dialogo = new Stage();
dialogo.initOwner(ventana);                    // va encima de la principal
dialogo.initModality(Modality.WINDOW_MODAL);   // APPLICATION_MODAL bloquea todas
dialogo.setScene(new Scene(vista));
dialogo.showAndWait();                         // show() no espera; showAndWait() sí
```

**Pasar datos entre vistas (las 2 formas del tema 2):**
1. Con el controlador: `DetalleProductoController d = Navegador.mostrar("detalle-producto.fxml"); d.mostrar(id);`
2. Con una clase estática compartida: `Sesion.setUsuario("admin")` → `Sesion.getUsuario()` en otra vista.

**Cerrar la ventana actual:** `((Stage) cualquierNodo.getScene().getWindow()).close();`

**Vista nueva = 3 pasos:** `.fxml` en `resources/com/examen/ui/` → controlador en `ui/` → botón del menú
lateral (+ `marcar(boton)`) o llamada a `Navegador.mostrar(...)`.

---

## 4. Capas: Controller → Service → DAO

```java
// Controlador: solo interfaz. Nunca llama al DAO.
try {
    Servicios.productos().guardar(producto);
} catch (IllegalArgumentException e) {      // validación → mensaje en el formulario
    lblError.setText(e.getMessage());
} catch (RuntimeException e) {              // BD caída, fichero... → aviso y la app sigue
    Avisos.errorDatos(e);
}

// Servicio: reglas y validaciones
if (p.getPrecio() == null || p.getPrecio() <= 0) {
    throw new IllegalArgumentException("El precio debe ser mayor que 0.");
}
dao.guardar(p);

// Servicios: crea todo una vez y lo comparte
productos = new ProductoService(new ProductoMemoriaDAO());   // ← cambia a new ProductoJdbcDAO()
```

**Por qué:** si cambias la BD (memoria → MySQL → Hibernate) solo cambia una línea de `Servicios`; los
controladores no se enteran. El DAO entra por el constructor del servicio (inyección), así se puede probar.

---

## 5. Layouts

| Contenedor | Coloca | Clave |
|---|---|---|
| `BorderPane` | `top`, `left`, `center`, `right`, `bottom` | `center` ocupa lo que sobra. Ventana principal |
| `VBox` / `HBox` | en columna / en fila | `spacing`, `alignment`, `VBox.vgrow="ALWAYS"`, `HBox.hgrow="ALWAYS"` |
| `GridPane` | filas y columnas | `GridPane.rowIndex/columnIndex/columnSpan`, `hgap`, `vgap`, `ColumnConstraints` → formularios |
| `FlowPane` | en fila y salta de línea si no cabe | barra de filtros |
| `TilePane` | rejilla de celdas iguales | galerías, botones iguales |
| `StackPane` | uno encima de otro, centrado | centrar la tarjeta del login |
| `AnchorPane` | pegado a los bordes | `AnchorPane.topAnchor="10"` (Scene Builder lo usa mucho) |
| `SplitPane` | dos zonas con divisor movible | lista + detalle |
| `ScrollPane` | con scroll | `fitToWidth="true"` |
| `TabPane` | pestañas | `<Tab text="...">` |

- Margen interior: `<padding><Insets top="24" right="32" bottom="24" left="32"/></padding>`.
- Empujar a la derecha: `<Region HBox.hgrow="ALWAYS"/>` en medio del `HBox`.
- Que NO se estire: `maxWidth="-Infinity"` (= `USE_PREF_SIZE`). Que se estire: `maxWidth="Infinity"`.

---

## 6. Controles [ComponentesController]

```java
// Texto
txtNombre.getText();  txtNombre.setText("…");  txtNombre.clear();  txtNombre.setPromptText("Nombre");

// ComboBox / ChoiceBox de un enum (se ve el toString())
cbCategoria.getItems().setAll(Categoria.values());
Categoria c = cbCategoria.getValue();             // null si no ha elegido
cbCategoria.setValue(null);                        // ComboBox vuelve a mostrar el promptText

// ChoiceBox con las opciones en el FXML
<ChoiceBox fx:id="chColor" value="Azul">
    <items><FXCollections fx:factory="observableArrayList">
        <String fx:value="Azul"/><String fx:value="Rojo"/>
    </FXCollections></items>
</ChoiceBox>
// imports: <?import javafx.collections.FXCollections?> <?import java.lang.String?>

// RadioButton: todos en el mismo ToggleGroup
<fx:define><ToggleGroup fx:id="grupoTalla"/></fx:define>
<RadioButton text="Mediana" toggleGroup="$grupoTalla" userData="M" selected="true"/>
RadioButton elegido = (RadioButton) grupoTalla.getSelectedToggle();   // null si ninguno
String valor = grupoTalla.getSelectedToggle().getUserData().toString();

// CheckBox
chkDisponible.isSelected();  chkDisponible.setSelected(true);

// Spinner de enteros (min, max, inicial)
spStock.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9999, 0));
int stock = spStock.getValue();
// editable="true" + letras → NumberFormatException. Déjalo no editable o pon un TextFormatter al editor.

// DatePicker
dpFecha.setValue(LocalDate.now());  LocalDate fecha = dpFecha.getValue();
Campos.formatoFecha(dpFecha);                      // muestra y lee dd/MM/yyyy

// LocalDate ↔ java.util.Date (siempre por la zona horaria)
Date d = Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
LocalDate f = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

// ListView (selección múltiple)
lista.getItems().setAll(Categoria.values());
lista.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
List<Categoria> elegidas = lista.getSelectionModel().getSelectedItems();

// Slider · ColorPicker · ToggleButton · Hyperlink · ProgressBar
sldTamano.getValue();  selectorColor.getValue();  tglNegrita.isSelected();  barra.setProgress(0.5);

// ImageView (imagen en resources/com/examen/ui/img/logo.png)
<ImageView fitHeight="34" fitWidth="34" preserveRatio="true"><image><Image url="@img/logo.png"/></image></ImageView>
img.setImage(new Image(getClass().getResource("img/logo.png").toExternalForm()));

// Icono en un botón
<Button text="Añadir"><graphic><ImageView fitHeight="16" fitWidth="16"><image><Image url="@img/plus.png"/></image></ImageView></graphic></Button>
```

---

## 7. Propiedades y binding [ComponentesController.ejemploBinding]

Una **propiedad** es un valor que avisa cuando cambia (`textProperty()`, `valueProperty()`, `selectedProperty()`…).

```java
// Propiedad propia en un modelo (si el enunciado pide propiedades JavaFX)
private final StringProperty nombre = new SimpleStringProperty();
public String getNombre() { return nombre.get(); }
public void setNombre(String v) { nombre.set(v); }
public StringProperty nombreProperty() { return nombre; }
// Tipos: SimpleStringProperty, SimpleIntegerProperty, SimpleDoubleProperty, SimpleBooleanProperty, SimpleObjectProperty<T>

// ChangeListener: código que se ejecuta en cada cambio
txtBuscar.textProperty().addListener((observable, antes, ahora) -> filtrar());

// bind: A sigue a B siempre (A ya no se puede cambiar a mano: unbind() para soltarlo)
lblTamano.textProperty().bind(sldTamano.valueProperty().asString("%.0f px"));

// bindBidirectional: los dos se copian entre sí
txtCopia.textProperty().bindBidirectional(txtOrigen.textProperty());

// Bindings útiles
lblSaludo.textProperty().bind(Bindings.concat("Hola, ", txtNombre.textProperty()));
lblEstado.textProperty().bind(Bindings.when(chk.selectedProperty()).then("Activado").otherwise("Desactivado"));
lblTotal.textProperty().bind(Bindings.size(filtrados).asString("%d productos"));

// Activar/desactivar botones (lo más usado en examen)
btnBorrar.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull());
btnEntrar.disableProperty().bind(txtUsuario.textProperty().isEmpty().or(txtPassword.textProperty().isEmpty()));
```

**Listener vs bind:** listener = "cuando cambie, haz esto"; bind = "este valor es siempre igual a aquel".

---

## 8. Eventos [ComponentesController.ejemploEventos]

| Evento | Cuándo | En FXML | En Java |
|---|---|---|---|
| `ActionEvent` | botón, Intro en un campo, opción de menú, CheckBox | `onAction="#guardar"` | `btn.setOnAction(e -> …)` |
| `MouseEvent` | clic, doble clic, pasar por encima | `onMouseClicked="#…"` | `nodo.setOnMouseClicked(e -> e.getClickCount())` |
| `KeyEvent` | teclas | `onKeyPressed="#…"` | `nodo.setOnKeyPressed(e -> e.getCode() == KeyCode.DELETE)` |
| `WindowEvent` | cerrar la ventana | — | `stage.setOnCloseRequest(e -> e.consume())` |

**El viaje de un evento:** 1) **captura** de fuera hacia dentro (`addEventFilter`) → 2) el nodo destino →
3) **burbuja** de dentro hacia fuera (`addEventHandler`, `setOnX`). `evento.consume()` lo para ahí.

```java
contenedor.addEventFilter(ActionEvent.ACTION, e -> …);     // se entera ANTES que el botón
contenedor.addEventHandler(ActionEvent.ACTION, e -> …);    // se entera DESPUÉS
// Filtro típico: solo dejar escribir números
txt.addEventFilter(KeyEvent.KEY_TYPED, e -> { if (!e.getCharacter().matches("\\d")) e.consume(); });
// Pedir confirmación al pulsar la X [App]
ventana.setOnCloseRequest(e -> { if (!Avisos.confirmar("¿Salir?", "Salir")) e.consume(); });
```

`setOnAction` solo guarda UN manejador (el último sustituye al anterior); `addEventHandler` puede añadir varios.

---

## 9. TableView [ProductosController]

```java
@FXML private TableView<Producto> tabla;
@FXML private TableColumn<Producto, String> colNombre;
@FXML private TableColumn<Producto, Double> colPrecio;

// QUÉ dato va en la columna
colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));      // llama a getNombre()
colDisponible.setCellValueFactory(fila ->                                   // lambda: valor calculado
        new SimpleStringProperty(fila.getValue().isDisponible() ? "Sí" : "No"));

// CÓMO se pinta (formato, colores). Siempre super.updateItem y comprobar vacía
colPrecio.setCellFactory(columna -> new TableCell<>() {
    @Override
    protected void updateItem(Double precio, boolean vacia) {
        super.updateItem(precio, vacia);
        setText(vacia ? null : Campos.precio(precio));
        getStyleClass().remove("stock-bajo");           // las celdas se reutilizan al hacer scroll
        if (!vacia && precio != null && precio > 500) getStyleClass().add("stock-bajo");
    }
});

// Datos y selección
tabla.getItems().setAll(Servicios.productos().listar());
Producto sel = tabla.getSelectionModel().getSelectedItem();   // null si no hay
tabla.refresh();                                               // si cambiaste un objeto ya mostrado

// Filtrar en vivo sin perder el orden por columnas
FilteredList<Producto> filtrados = new FilteredList<>(datos, p -> true);
SortedList<Producto> ordenados = new SortedList<>(filtrados);
ordenados.comparatorProperty().bind(tabla.comparatorProperty());
tabla.setItems(ordenados);
filtrados.setPredicate(p -> p.getNombre().toLowerCase().contains(texto));
// ojo: a partir de aquí se añade/quita en "datos", no en tabla.getItems()

// Doble clic en una fila
tabla.setRowFactory(t -> {
    TableRow<Producto> fila = new TableRow<>();
    fila.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !fila.isEmpty()) ver(); });
    return fila;
});

// Celda editable con un ComboBox (doble clic)
tabla.setEditable(true);
colCategoria.setCellFactory(ComboBoxTableCell.forTableColumn(Categoria.values()));
colCategoria.setOnEditCommit(e -> cambiarCategoria(e.getRowValue(), e.getNewValue()));
```

FXML: `<columnResizePolicy><TableView fx:constant="CONSTRAINED_RESIZE_POLICY"/></columnResizePolicy>` reparte
el ancho; `<placeholder><Label text="No hay datos"/></placeholder>` cuando está vacía.

---

## 10. Formularios y validación [FormularioProductoController, Campos]

```java
// & (no &&) para comprobar y marcar TODOS los campos, no solo hasta el primero que falla
boolean completo = Campos.requerido(txtNombre) & Campos.requerido(cbCategoria) & Campos.requerido(txtPrecio);
if (!completo) { lblError.setText("Rellena los campos marcados en rojo."); return; }
try {
    producto.setPrecio(Campos.leerNumero(txtPrecio, "precio"));   // acepta 12,5 y 12.5
    Servicios.productos().guardar(producto);
    guardado = true;
    cerrar();
} catch (IllegalArgumentException e) {
    lblError.setText(e.getMessage());
}

// Marcar en rojo: añadir/quitar la clase CSS
campo.getStyleClass().remove("campo-error");
if (error) campo.getStyleClass().add("campo-error");

// Diseño defensivo: no dejar escribir lo que no vale
txtPrecio.setTextFormatter(new TextFormatter<String>(cambio ->
        cambio.getControlNewText().matches("\\d{0,7}([.,]\\d{0,2})?") ? cambio : null));
// solo enteros: "\\d*"   ·   máximo 255 caracteres: cambio.getControlNewText().length() <= 255
```

**Crear y editar con el mismo formulario:** `nuevo()` deja los campos vacíos; `editar(p)` los rellena con una
**copia** (si cancela, el original no cambia). Quien lo abre mira `isGuardado()` para recargar.

---

## 11. Diálogos [Avisos]

```java
Avisos.info("Producto guardado.");
Avisos.error("No se ha podido guardar.");
if (Avisos.confirmar("¿Borrar «" + p.getNombre() + "»?", "Borrar")) { … }
Avisos.pedirTexto("¿Cómo te llamas?", "").ifPresent(nombre -> …);
Avisos.elegir("Elige una categoría:", List.of(Categoria.values())).ifPresent(c -> …);
```

A mano:

```java
Alert alert = new Alert(Alert.AlertType.INFORMATION);   // WARNING, ERROR, CONFIRMATION
alert.setTitle("Guardado");
alert.setHeaderText(null);                              // sin cabecera grande
alert.setContentText("Producto creado");
alert.showAndWait();

// Confirmación con botones propios
ButtonType borrar = new ButtonType("Borrar", ButtonBar.ButtonData.OK_DONE);
ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
Alert a = new Alert(Alert.AlertType.CONFIRMATION, "¿Seguro?", cancelar, borrar);
boolean si = a.showAndWait().orElse(cancelar) == borrar;

// Ficheros
FileChooser fc = new FileChooser();
fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV (*.csv)", "*.csv"));
File f = fc.showSaveDialog(ventana);        // showOpenDialog para abrir · null si cancela
// carpeta: new DirectoryChooser().showDialog(ventana)
```

---

## 12. CSS [estilos.css, oscuro.css]

**3 formas (tema 2):** hoja externa (`stylesheets="@estilos.css"` en el FXML raíz, o
`scene.getStylesheets().add(...)`), en línea (`style="-fx-font-size: 20px;"` / `nodo.setStyle(...)`), y el
estilo por defecto de JavaFX (Modena, *User Agent*).

| Selector | En el FXML / Java |
|---|---|
| `.boton-primario { }` | `styleClass="boton-primario"` · `nodo.getStyleClass().add("boton-primario")` |
| `#txtNombre { }` | `fx:id="txtNombre"` |
| `.button`, `.label`, `.text-field`, `.table-view`, `.table-row-cell` | todos los de ese tipo |
| `:hover`, `:focused`, `:disabled`, `:pressed`, `:selected`, `:odd` | pseudoclases |
| `.root { }` | toda la escena: fuente y colores base |

```css
.root { -fx-font-family: "Segoe UI"; -fx-font-size: 13px; -fx-background-color: #eef3f3; }
.boton-primario {
    -fx-background-color: #1e3a6e; -fx-text-fill: white; -fx-font-weight: bold;
    -fx-background-radius: 6; -fx-padding: 7 16 7 16; -fx-cursor: hand;
}
.boton-primario:hover { -fx-background-color: #2a4d8f; }
.tarjeta { -fx-background-color: white; -fx-background-radius: 10; -fx-padding: 14 16;
           -fx-effect: dropshadow(gaussian, rgba(20,33,61,0.08), 8, 0, 0, 2); }
.campo-error { -fx-border-color: #b3261e; }
.table-row-cell:odd { -fx-background-color: #f6f8fa; }
```

- Todo lleva **`-fx-`**. Color de texto: `-fx-text-fill` (en `Text`/formas: `-fx-fill`).
- **Prioridad:** en línea > hoja del nodo (`stylesheets` del FXML) > hoja de la `Scene` > Modena. Por eso el
  tema oscuro se añade al **nodo raíz** detrás de `estilos.css`, no a la escena (si no, no se ve).
- Tema oscuro: `oscuro.css` redefine `-fx-base`, `-fx-background`, `-fx-control-inner-background` y los colores
  de cada clase.

---

## 13. Teclado, menús y usabilidad

```xml
<Button text="Guardar" defaultButton="true" onAction="#guardar"/>     <!-- Intro -->
<Button text="Cancelar" cancelButton="true" onAction="#cancelar"/>    <!-- Esc -->
<Menu text="_Archivo">                                                <!-- Alt+A -->
    <MenuItem text="Salir" onAction="#salir">
        <accelerator>
            <KeyCodeCombination alt="UP" code="Q" control="UP" meta="UP" shift="UP" shortcut="DOWN"/>
        </accelerator>                                                <!-- Ctrl+Q -->
    </MenuItem>
    <CheckMenuItem fx:id="menuOscuro" text="Tema oscuro" onAction="#cambiarTema"/>
</Menu>
<Button text="Borrar"><tooltip><Tooltip text="También con Supr"/></tooltip></Button>
```

```java
menuSalir.setAccelerator(new KeyCodeCombination(KeyCode.Q, KeyCombination.SHORTCUT_DOWN));
Platform.runLater(() -> txtUsuario.requestFocus());      // foco inicial
```

Mnemónico en un botón: `text="_Guardar" mnemonicParsing="true"` → Alt+G. Menú contextual: `<contextMenu><ContextMenu>…`.

---

## 14. Gráficos [EstadisticasController]

```xml
<PieChart fx:id="grafico" title="Por categoría"/>
<BarChart fx:id="barras" title="Stock" legendVisible="false">
    <xAxis><CategoryAxis side="BOTTOM"/></xAxis>
    <yAxis><NumberAxis side="LEFT" label="Unidades"/></yAxis>
</BarChart>
```

```java
grafico.getData().add(new PieChart.Data("Hogar (3)", 3));

XYChart.Series<String, Number> serie = new XYChart.Series<>();
serie.setName("Stock");
serie.getData().add(new XYChart.Data<>("Hogar", 12));
barras.getData().add(serie);
// LineChart igual. Si los nombres de la X son largos, no caben: agrupa (por categoría, por mes…)
```

---

## 15. Exportar e imprimir [ProductosController]

```java
try (PrintWriter out = new PrintWriter(archivo, StandardCharsets.UTF_8)) {
    out.println("id;nombre;precio");
    for (Producto p : tabla.getItems()) out.printf("%d;%s;%.2f%n", p.getId(), p.getNombre(), p.getPrecio());
}

PrinterJob job = PrinterJob.createPrinterJob();            // null si no hay impresora
if (job != null && job.showPrintDialog(ventana) && job.printPage(tabla)) job.endJob();
// con "Microsoft Print to PDF" sale un PDF: informe rápido
```

---

## 16. Hilos: Task, Timeline y runLater [ComponentesController]

La interfaz solo se toca desde el **hilo de JavaFX**. Algo lento en ese hilo congela la ventana.

```java
Task<Integer> tarea = new Task<>() {
    @Override
    protected Integer call() throws Exception {          // OTRO hilo: aquí NO se toca la interfaz
        for (int i = 1; i <= 30; i++) {
            Thread.sleep(100);
            updateProgress(i, 30);
            updateMessage("Procesando " + i);
        }
        return 30;
    }
};
barra.progressProperty().bind(tarea.progressProperty());
lbl.textProperty().bind(tarea.messageProperty());
btn.disableProperty().bind(tarea.runningProperty());
tarea.setOnSucceeded(e -> …tarea.getValue()…);           // ya en el hilo de JavaFX
tarea.setOnFailed(e -> Avisos.error(tarea.getException().getMessage()));
Thread hilo = new Thread(tarea);
hilo.setDaemon(true);                                     // no impide cerrar la app
hilo.start();

// Repetir algo cada segundo EN el hilo de JavaFX (reloj, contador)
Timeline reloj = new Timeline(new KeyFrame(Duration.seconds(1), e -> lbl.setText(LocalTime.now().toString())));
reloj.setCycleCount(Animation.INDEFINITE);
reloj.play();                                             // reloj.stop() al salir de la vista

// Desde otro hilo (Thread, java.util.Timer): pasar al hilo de JavaFX
Platform.runLater(() -> lbl.setText("Hecho"));
```

Error si no: `IllegalStateException: Not on FX application thread`.

---

## 17. Multimedia y WebView (tema 2, no está en la plantilla)

Necesitan dependencia en el `pom.xml` (`javafx-media` / `javafx-web`) y `requires javafx.media;` /
`requires javafx.web;` si hay `module-info`.

```java
// Audio o vídeo
Media media = new Media(getClass().getResource("video.mp4").toExternalForm());
MediaPlayer player = new MediaPlayer(media);
mediaView.setMediaPlayer(player);            // <MediaView fx:id="mediaView"/> para vídeo (audio no lo necesita)
player.play();  player.pause();  player.stop();  player.setVolume(0.5);

// Navegador web
WebEngine motor = webView.getEngine();       // <WebView fx:id="webView"/>
motor.load("https://www.cesurformacion.com");
motor.loadContent("<h1>Hola</h1>");
```

**Script en el FXML** (`<?language javascript?>` + `<fx:script>`): existe, pero en Java 15+ ya no hay motor
JavaScript incluido. En la práctica: la lógica va en el controlador.

---

## 18. Errores típicos

| Error | Causa | Solución |
|---|---|---|
| `JavaFX runtime components are missing` | Ejecutas la clase que hereda de `Application` | Ejecuta `Main` (o `Launcher`) |
| `Location is not set` | `getResource("x.fxml")` devuelve `null` | FXML en el mismo paquete (en `resources`) y nombre exacto |
| `LoadException … ClassNotFoundException` | `fx:controller` con el paquete mal | Nombre completo de la clase |
| `IllegalAccessException … does not open` | Falta `opens … to javafx.fxml` | Añadirlo en `module-info` |
| `NullPointerException` en un `@FXML` | `fx:id` distinto, falta `@FXML`, o usado en el constructor | Mismo nombre y tipo; usarlo en `initialize` |
| `Error resolving onAction='#guardar'` | El método no existe o no tiene `@FXML` | `@FXML private void guardar()` |
| La tabla sale vacía | Sin `cellValueFactory`, o el texto de `PropertyValueFactory` no coincide con el getter | `"nombre"` ↔ `getNombre()` |
| La tabla no cambia al editar | Los POJO no avisan | `tabla.refresh()` o recargar la lista |
| `Not on FX application thread` | Tocas la interfaz desde otro hilo | `Platform.runLater` o `Task.setOnSucceeded` |
| El CSS no se aplica | Ruta mal, sin `-fx-`, o la hoja de la escena pierde contra la del nodo | `@estilos.css` junto al FXML; ver sección 12 |
| `No suitable driver` | Falta el conector MySQL o el `requires mysql.connector.j` | Dependencia en el `pom` + `requires` |
| `Communications link failure` | MySQL no arrancado o puerto mal | `docker compose up -d`, mirar el puerto |

---

## 19. Scene Builder

- *Botón derecho sobre el `.fxml` → Open in SceneBuilder* (ruta en *Settings → Languages & Frameworks → JavaFX*).
- Panel *Controller* (abajo izquierda): `Controller class` = `fx:controller`.
- Panel *Code* (derecha): `fx:id` y `On Action` de cada control.
- Crear los `@FXML` que faltan: en IntelliJ, `Alt+Intro` sobre el `fx:id` o el `#metodo` en rojo → *Create field /
  Create method*. O en Scene Builder: *View → Show Sample Controller Skeleton*.
- Scene Builder no ejecuta el controlador: lo de `initialize` (rellenar combos, tablas) solo se ve al ejecutar.
- Lo que genera suele ser `AnchorPane` con `layoutX/Y`: para que se adapte al tamaño, mejor `VBox`/`GridPane`.

---

## 20. Si el examen parte de InventarioApp (proyecto del profe)

El ejercicio de clase: *"3 escenas: login, main y create · navegación adecuada · la tabla de main muestra
datos de la BD · create guarda en la BD si todo está bien · crea un controlador de navegación · reutiliza el DAO"*.
Está resuelto en `InventarioAppG1-resuelto/` (un commit por punto). Lo que cambia respecto a la plantilla:

| Plantilla (Cursus) | InventarioApp |
|---|---|
| `Main` | `Launcher` |
| `Navegador.cambiarEscena(fxml, titulo)` | `SceneNavigator.navigateTo(fxml, titulo)` (FXML en `views/`) |
| `@FXML private void initialize()` | `implements Initializable` → `initialize(URL, ResourceBundle)` |
| `Servicios.productos().listar()` | `new EquipoJdbcDAO(DataSourceFactory.getDataSource()).findAll()` |
| `Avisos.info(...)` | `new Alert(Alert.AlertType.INFORMATION)` … `showAndWait()` |
| POJO con getters | `@Data` de Lombok (genera getters/setters/toString) |

```java
// SceneNavigator que devuelve el controlador (para pasar datos)
public static <T> T navigateTo(String fxml, String title) {
    FXMLLoader fxmlLoader = new FXMLLoader(AppG1.class.getResource("views/" + fxml));
    try {
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle(title);
        stage.setScene(scene);
        return fxmlLoader.getController();
    } catch (IOException e) {
        throw new RuntimeException("No se puede cargar la vista " + fxml, e);
    }
}

// Login
if (user.isEmpty() || password.isEmpty()) { lblError.setText("Escribe el usuario y la contraseña."); return; }
SceneNavigator.navigateTo("main-view.fxml", "Inventario de equipos");

// Main: tabla desde la BD (si falla, Alert y la app sigue)
try {
    var dao = new EquipoJdbcDAO(DataSourceFactory.getDataSource());
    table.getItems().setAll(dao.findAll());
} catch (RuntimeException e) { /* Alert ERROR con e.getMessage() */ }

// Create: validar → guardar → volver (main se recarga en su initialize)
Equipo equipo = new Equipo();
equipo.setNombre(txtName.getText().trim());
equipo.setCategoria(choiceCategory.getValue());
equipo.setDisponible(chkAvailable.isSelected());
new EquipoJdbcDAO(DataSourceFactory.getDataSource()).save(equipo);   // rellena el id generado
SceneNavigator.navigateTo("main-view.fxml", "Inventario de equipos");
```

`DataSourceFactory` lee las variables de entorno **`USER`** y **`PASSWORD`**: ponlas en
*Run → Edit Configurations → Environment variables* (`USER=root;PASSWORD=...`). En Windows `USER` no existe
por defecto. La tabla se llama `Equipo` (con mayúscula): en MySQL de Docker importa.

---

## 21. Añadir una entidad nueva a la plantilla (checklist)

1. `model/Socio.java` (+ enum si hay valores fijos) con `copia()` y `toString()`.
2. `dao/SocioDAO.java` (interfaz) + `SocioMemoriaDAO` o `SocioJdbcDAO` (+ tabla en `sql/schema.sql`).
3. `service/SocioService.java` con las validaciones (`IllegalArgumentException` con mensaje claro).
4. `Servicios`: `socios = new SocioService(new SocioMemoriaDAO());` + `public static SocioService socios()`.
5. `socios.fxml` + `SociosController` (copiar `productos.*` y renombrar).
6. `formulario-socio.fxml` + `FormularioSocioController` (copiar el de producto).
7. Botón en el menú lateral de `principal.fxml` + método `mostrarSocios()` + añadirlo a la lista de `marcar`.
8. Probar: crear, editar, borrar, filtrar, validar con datos malos. Un commit por archivo:
   `feat(SocioController): …`, `feat(socios-view): …`, `style(estilos.css): …`, `docs(README): …`.
