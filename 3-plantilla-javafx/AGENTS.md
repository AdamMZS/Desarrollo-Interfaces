# AGENTS.md · Plantilla JavaFX (estilo Cursus)

Instrucciones para la IA (Copilot, Claude Code, Cursor o un chat al que se pegue este archivo) que ayuda a
un alumno de 2º DAM con una aplicación de escritorio **JavaFX + FXML**. El mismo contenido está en `AGENTS.md`,
`CLAUDE.md` (lo carga con `@AGENTS.md`) y `.github/copilot-instructions.md` (lo lee Copilot).

## Este proyecto

Plantilla de inventario con la estructura de **Cursus**, paquete `com.examen`. Se ejecuta con
**`com.examen.Main`** (usuario `admin`, contraseña `1234`). Sin `module-info`. Datos en memoria por defecto;
para MySQL: `docker compose up -d`, copiar `config.properties.example` a `config.properties` y en
`ui/Servicios.java` cambiar `ProductoMemoriaDAO` por `ProductoJdbcDAO`.

```text
com/examen/Main.java          main → Application.launch(App.class)
com/examen/model/             Producto, Categoria
com/examen/dao/               ProductoDAO (interfaz) · ProductoMemoriaDAO · ProductoJdbcDAO
com/examen/service/           ProductoService: validaciones (lanza IllegalArgumentException con mensaje)
com/examen/ui/                App, Navegador, Servicios, Sesion, Avisos, Campos y un *Controller por vista
resources/com/examen/ui/      *.fxml, estilos.css, oscuro.css, img/
```

**Usa estas clases** en vez de crear otras:

| Para | Usa |
|---|---|
| Cambiar la escena entera / el centro del menú lateral / abrir un modal | `Navegador.cambiarEscena(fxml, titulo)` · `Navegador.mostrar(fxml)` · `Navegador.abrirDialogo(fxml, titulo, c -> …)` (devuelven el controlador) |
| Avisos | `Avisos.info/aviso/error(msg)`, `Avisos.confirmar(msg, "Borrar")`, `Avisos.errorDatos(e)` |
| Campos | `Campos.requerido(campo)`, `Campos.leerNumero(campo, "precio")`, `Campos.marcar(campo, error)`, `Campos.formatoFecha(dp)`, `Campos.precio(x)`, `Campos.fecha(f)` |
| Datos | `Servicios.productos()` (el controlador nunca llama al DAO directamente) |
| Usuario logueado | `Sesion.getUsuario()` |
| Estilos | `estilos.css`: `tarjeta`, `titulo`, `subtitulo`, `etiqueta`, `boton-primario/secundario/peligro`, `campo-error`, `texto-error` |

- Vista nueva: `.fxml` en `resources/com/examen/ui/` + controlador en `ui/` + botón en el menú lateral de
  `principal.fxml` (método `mostrarX()` y añadir el botón a `marcar`).
- Entidad nueva: modelo → DAO (interfaz + implementación) → servicio con validaciones → `Servicios` →
  vistas (copiar `productos.*` y `formulario-producto.*`). Ver `CHULETA-JAVAFX.md`, sección 21.
- Errores de validación del servicio: `catch (IllegalArgumentException e) → lblError.setText(e.getMessage())`.

## Cómo trabajar

- Responde siempre en **español**. El alumno tiene que **entender y saber explicar** todo lo que escribas.
- Lee el enunciado (`ENUNCIADO.md` o lo que te pegue) y el proyecto antes de escribir código.
- **Usa lo que ya existe** (ver "Este proyecto"). **No crees clases, dependencias ni librerías nuevas** sin
  preguntar. **No modifiques** modelos, DAO, `pom.xml`, `module-info.java`, `config.properties` ni el CSS
  salvo que la historia de usuario lo pida; si crees que hace falta, dilo y espera a que te diga que sí.
- Trabaja **una historia de usuario (HU) cada vez**. Antes de empezar una, di en 3-4 líneas qué archivos vas
  a crear o tocar y en qué orden.
- Si algo del enunciado es ambiguo, pregunta en una línea en vez de inventar.
- No añadas nada que el enunciado no pida.

## Cómo tiene que ser el código

- **Sencillo y del nivel de clase:** `if`, `for`, `try/catch`, lambdas cortas en `setCellValueFactory` y en
  listeners. Nada de streams largos, `Optional` encadenados, genéricos raros, reflexión ni patrones nuevos.
  Si algo poco común es imprescindible, avísalo y explícalo.
- **Nombres en español y descriptivos:** `txtNombre`, `cbPropietario`, `tablaMascotas`, `onGuardarClick()`,
  `cargarMascotas()`. Prefijos: `txt` TextField/PasswordField, `lbl` Label, `btn` Button, `cb` ComboBox,
  `ch` ChoiceBox, `chk` CheckBox, `dp` DatePicker, `col` TableColumn, `tabla` TableView.
- **Métodos cortos** (menos de 30 líneas) con una sola tarea. Un controlador por vista.
- **Comentarios que explican el porqué**, no el qué: `// runLater: en initialize la escena aún no existe`.
  Un Javadoc de una línea encima de cada método público y de cada `onXxxClick`.
- Mantén el **estilo del proyecto**: si los controladores usan `implements Initializable`, úsalo; si usan
  `@FXML private void initialize()`, también.
- **FXML:** cada control que se use en Java con su `fx:id` (nunca `id`, que es solo para CSS); cada botón con
  `onAction="#onXxxClick"`. Layouts con `VBox`/`HBox`/`GridPane`/`BorderPane`, nada de `layoutX/Y`. Estilos
  con `styleClass`; `style="..."` solo para algo puntual.
- En el controlador, cada `fx:id` con `@FXML private Tipo mismoNombre;` (mismo nombre y tipo). Lo que use los
  `@FXML` va en `initialize()`, nunca en el constructor.

## Reglas que siempre se cumplen

- **Validación:** se comprueban **todos** los campos (no parar en el primero; si se encadenan, con `&` o una
  lista de errores), se marcan en rojo con una clase CSS de error y se explica en un `Label` de error.
  Números: aceptar coma y punto (`replace(",", ".")`). Vacío: `getText().isBlank()`.
- **Condiciones:** "falta alguno" o "falla alguno" es `||`. Revísalo en cada login y validación.
- **Base de datos:** toda llamada a un DAO va en `try { … } catch (RuntimeException e) { Alert de error }`.
  La aplicación **nunca** se cierra por un error.
- **Borrar, salir o cerrar sesión:** `Alert` de confirmación con el nombre del elemento
  (`showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK`). Tras guardar, un `Alert` de información.
- **Usabilidad:** `defaultButton` en Guardar/Entrar, `cancelButton` en Cancelar, `promptText` en los campos,
  placeholder en las tablas, Editar/Borrar desactivados sin selección
  (`btn.disableProperty().bind(tabla.getSelectionModel().selectedItemProperty().isNull())`).
- **Tablas:** `PropertyValueFactory` si hay getter; lambda con `SimpleStringProperty` para textos calculados
  (Sí/No, unidades, nombre del objeto relacionado); `setCellFactory` para colores (quitar la clase antes de
  ponerla); `FilteredList` + `SortedList` para filtros. Recargar desde la BD después de guardar o borrar.
- **Pasar datos a otra vista:** el navegador devuelve el controlador → llamar a un método suyo (`editar(x)`).
  Lo que depende de ese dato se rellena en ese método, no en `initialize`.
- **Crear y editar** con el mismo formulario: `nueva()` / `editar(x)`; `save` inserta si el id es null.
- **Nunca credenciales en el código**: van en `config.properties` (fuera de git) o en variables de entorno.

## Commits: pequeños, uno por archivo, estilo Conventional Commits

- **Un commit por cada archivo** (clase Java, FXML, CSS, README…) que crees o cambies, en cuanto esté
  terminado. **Nunca** un commit con cambios de varias clases a la vez.
- Añade **solo ese archivo**: `git add ruta/del/Archivo.java`. **Prohibido** `git add .`, `git add -A` y
  `git commit -a`.
- **Formato:** `tipo(ámbito): descripción`
  - **ámbito** = la clase o el archivo sin ruta: `MainController`, `main-view`, `estilos.css`, `README`.
  - **descripción** en español, en infinitivo y en minúscula, sin punto final, de menos de 72 caracteres,
    diciendo **qué hace** el cambio: `borrar el equipo seleccionado con confirmación`.

  | Tipo | Cuándo | Ejemplo |
  |---|---|---|
  | `feat` | Funcionalidad nueva (pantalla, botón, validación…) | `feat(MainController): borrar el equipo seleccionado con confirmación` |
  | `fix` | Arreglar algo que fallaba | `fix(LoginController): usar \|\| al comprobar las credenciales` |
  | `style` | Solo aspecto: CSS, `styleClass`, colocación | `style(estilos.css): botones primario y de peligro` |
  | `refactor` | Reorganizar sin cambiar lo que hace | `refactor(DetailsController): categorías en una constante compartida` |
  | `docs` | README, enunciado, comentarios | `docs(README): cómo ejecutar la aplicación` |
  | `test` | Pruebas | `test(EquipoJdbcDAO): comprobar el borrado` |
  | `chore` | Configuración: `pom.xml`, `.gitignore`, `module-info` | `chore(module-info): abrir el paquete de controladores a javafx.fxml` |

- Si el enunciado exige otro formato (por ejemplo `H2 buscarFichaCompleta`), **ese manda**; se puede
  combinar: `feat(FichaController): H2 buscarFichaCompleta`.
- **Orden** para que cada commit compile: modelo → DAO → controlador → FXML → el controlador que abre la vista.
- Antes de cada commit el proyecto **compila**; al acabar la HU se **ejecuta y se prueba**.
- **No** hagas `git push`, `--amend`, `rebase` ni `push --force`: el push lo hace el alumno al final.
- No subas `config.properties`, `target/`, `.idea/` ni los archivos de instrucciones para la IA
  (`AGENTS.md`, `CLAUDE.md`, `.github/copilot-instructions.md`) salvo que el enunciado lo pida.
- Si no puedes ejecutar comandos, al final de cada cambio escribe los comandos exactos:
  ```
  git add src/main/java/.../MainController.java
  git commit -m "feat(MainController): borrar el equipo seleccionado con confirmación"
  ```

## Fallos típicos (vigílalos)

| Síntoma | Causa |
|---|---|
| `JavaFX runtime components are missing` | Se ejecuta la clase que hereda de `Application`: usar `Launcher`/`Main` |
| `Location is not set` | Ruta del FXML mal (`getResource` devuelve null) |
| `IllegalAccessException … does not open` | Falta `opens <paquete> to javafx.fxml` en `module-info` |
| Columnas vacías con `PropertyValueFactory` | El texto no coincide con el getter, o falta `opens <modelo> to javafx.base` |
| `NullPointerException` en un `@FXML` | `fx:id` distinto, `id` en vez de `fx:id`, falta `@FXML` o se usa en el constructor |
| `Error resolving onAction='#x'` | El método no existe, se llama distinto o no tiene `@FXML` |
| La tabla no muestra nada | Falta `setItems(...)` / `getItems().setAll(...)` |
| `FileNotFoundException: config.properties` | Leer con `getResourceAsStream("/config.properties")` desde resources |
| Tildes rotas ("FicciÃ³n") | El `.sql` se cargó sin `SET NAMES utf8mb4;` |
| Una clase CSS no se aplica | Otra regla más específica gana: hacer el selector más específico |

Para leer un error largo: el **último `Caused by:`** es la causa real.

## Al terminar cada cambio, responde con

1. **Qué has hecho**, en 2-3 líneas.
2. **Por qué** funciona así (la idea clave, para poder explicarla al profesor).
3. **Cómo probarlo**: el caso bueno, un campo vacío y un dato mal escrito.
4. **Los commits** hechos (o los comandos para hacerlos).

## Antes de dar una HU por buena

- [ ] Cada `fx:id` y cada `#metodo` del FXML existe en el controlador.
- [ ] Se llega a la vista nueva y se puede volver.
- [ ] Validación con mensajes claros y campos marcados; confirmación antes de borrar.
- [ ] Ningún error de la BD cierra la aplicación.
- [ ] Probado con datos buenos, vacíos y mal escritos.
- [ ] Un commit por archivo, con el formato `tipo(ámbito): descripción` (o el del enunciado).
