# Plantilla JavaFX + FXML · Desarrollo de Interfaces

Aplicación de inventario con la estructura de **Cursus**: login → ventana principal con menú lateral
(Productos · Estadísticas · Componentes) → formularios en ventana modal. Capas Controller → Service → DAO.

## Ejecutar

1. Abre la carpeta en IntelliJ (*Open* → la carpeta con el `pom.xml`) y espera a que cargue Maven.
2. Ejecuta **`com.examen.Main`** (no `App`). Usuario **admin**, contraseña **1234**.
   Alternativa: `mvn clean javafx:run`.

Por defecto los datos están en memoria (8 productos). Para MySQL:
`docker compose up -d` → copia `config.properties.example` a `config.properties` → en `ui/Servicios.java`
cambia `new ProductoMemoriaDAO()` por `new ProductoJdbcDAO()`.

## Qué hay en cada vista

| Vista | Qué enseña |
|---|---|
| `login.fxml` | StackPane centrado, binding para activar el botón, marcar campos con error, `Sesion` |
| `principal.fxml` | BorderPane, MenuBar con atajos, menú lateral, tema oscuro, confirmar al salir |
| `productos.fxml` | TableView con formato, colores, celda editable, filtros en vivo, doble clic, Supr, CSV, imprimir |
| `formulario-producto.fxml` | Modal, GridPane, ComboBox, Spinner, DatePicker, TextFormatter, validación, crear/editar |
| `detalle-producto.fxml` | Pasar datos a otra vista, volver, editar y borrar desde el detalle |
| `estadisticas.fxml` | PieChart y BarChart |
| `componentes.fxml` | Ejemplos del tema 2: binding, listeners, RadioButton/ToggleGroup, ChoiceBox, ListView, fechas, eventos (filtro vs manejador), Task, Timeline, ColorPicker, diálogos |

## Archivos de apoyo

- `CHULETA-JAVAFX.md`: todo para copiar, con la sección 20 para un examen que parta de InventarioApp.
- `AGENTS.md` (y `CLAUDE.md`): instrucciones para la IA del examen.
- `capturas/`: cómo se ve cada pantalla (claro y oscuro).

## Commits

Un commit por archivo, con el formato `tipo(ámbito): descripción` (*Conventional Commits*), donde el ámbito
es la clase o el archivo:

```
feat(ProductosController): borrar el producto seleccionado con confirmación
feat(productos.fxml): botón Borrar
style(estilos.css): botón de peligro en rojo
fix(FormularioProductoController): aceptar coma en el precio
refactor(Campos): leer números en un solo método
docs(LEEME): cómo ejecutar con MySQL
chore(pom): añadir mysql-connector-j
```

`git add` solo de ese archivo (nunca `git add .`). Si el enunciado pide otro formato, se usa ese.
