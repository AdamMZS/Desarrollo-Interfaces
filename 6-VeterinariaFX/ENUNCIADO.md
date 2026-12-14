# Simulacro · VeterinariaFX (Desarrollo de Interfaces)

**Tiempo orientativo:** 3 h 30 min · **Entrega:** un commit por archivo con el formato de *Conventional
Commits* `tipo(ámbito): descripción` (ámbito = la clase o el archivo), por ejemplo
`feat(LoginController): comprobar usuario y contraseña`, `feat(login-view): formulario de acceso`,
`style(principal-view): clases de estilo en la barra superior`.

Una clínica veterinaria quiere una aplicación de escritorio para gestionar las mascotas de sus clientes.

## Lo que ya tienes hecho (no hace falta tocarlo)

| Qué | Dónde |
|---|---|
| Modelos `Mascota` y `Propietario` | `models/` |
| DAO con **JDBC** y con **Hibernate** (los dos implementan `DAO<T>`) | `data/jdbc/`, `data/hibernate/` |
| `DAOFactory.mascotas()` y `DAOFactory.propietarios()`: devuelven uno u otro según `persistencia` en `config.properties` | `data/` |
| Navegación: `SceneNavigator.navigateTo("x-view.fxml", "Título")` (devuelve el controlador) | raíz |
| Hoja de estilos con las clases a usar (lista al principio del archivo) | `resources/.../estilos.css` |
| Base de datos con 4 propietarios y 7 mascotas | `sql/veterinaria.sql` + `docker-compose.yml` |

Los métodos del DAO: `findAll()`, `findById(id)`, `save(entidad)` (inserta si el id es `null`, si no actualiza)
y `delete(entidad)`. Si falla la BD lanzan `RuntimeException` con un mensaje listo para un `Alert`.

**Tu trabajo:** las vistas (FXML) y sus controladores (`controllers/`).

## Arrancar

1. `docker compose up -d` (MySQL en el puerto **3310**, BD `veterinaria`, usuario `root` / `root`).
2. `src/main/resources/config.properties` ya está creado con esos datos.
3. Recarga Maven y ejecuta **`Launcher`**. Tiene que salir "Si ves esto, el proyecto arranca".

---

## HU1 · Login

Como recepcionista, quiero identificarme para que solo el personal use la aplicación.

- Usuario y contraseña (`PasswordField`). Credenciales válidas: `vet` / `vet`.
- Si falta algún campo o son incorrectas: mensaje en la propia pantalla (`texto-error`) y los campos
  en rojo (`campo-error`). La contraseña se vacía si es incorrecta.
- Intro pulsa **Entrar**.
- Si es correcto, va a la pantalla principal.

## HU2 · Listado de mascotas

Como veterinario, quiero ver todas las mascotas para consultar sus datos de un vistazo.

- Tabla con: **Nombre, Especie, Raza, Edad** (`getEdad()` + " años"), **Peso** ("12.4 kg"),
  **Vacunada** (Sí/No) y **Propietario** (su nombre).
- Los datos vienen de `DAOFactory.mascotas().findAll()`.
- Si la tabla está vacía: "No hay mascotas registradas".
- Si falla la BD: `Alert` de error, y la aplicación no se cierra.
- Barra superior con el título y un botón **Cerrar sesión** que pide confirmación y vuelve al login.

## HU3 · Alta de mascota

Como recepcionista, quiero registrar una mascota nueva para tenerla en el sistema.

- Botón **Nueva mascota** en la principal, que abre el formulario (otra vista).
- Campos: nombre (`TextField`), especie (`ChoiceBox` con `Mascota.ESPECIES`), raza (`TextField`),
  fecha de nacimiento (`DatePicker`), peso (`TextField`), vacunada (`CheckBox`) y propietario
  (`ComboBox<Propietario>` con `DAOFactory.propietarios().findAll()`).
- Validación, con todos los campos erróneos marcados a la vez y un mensaje:
  - obligatorios: nombre, especie, peso y propietario;
  - el peso tiene que ser un número mayor que 0 (acepta `4,5` y `4.5`);
  - la fecha de nacimiento no puede ser futura.
- **Guardar** guarda con el DAO, muestra un `Alert` de confirmación y vuelve a la tabla, donde aparece.
- **Cancelar** (y la tecla Esc) vuelve sin guardar.

## HU4 · Borrar mascota

Como recepcionista, quiero dar de baja una mascota para que no aparezca más.

- Botón **Borrar** (`boton-peligro`), desactivado si no hay ninguna fila seleccionada.
- Pide confirmación con el nombre de la mascota: "¿Dar de baja a Toby?".
- Al confirmar, la borra de la BD y la tabla se actualiza.

## HU5 · Editar mascota

Como recepcionista, quiero corregir los datos de una mascota.

- Botón **Editar** (desactivado sin selección) y también doble clic en una fila.
- Se abre **el mismo formulario** de la HU3 con los datos ya puestos y el título "Editar mascota".
- Al guardar se actualiza (es el mismo `save`, porque la mascota ya tiene id) y vuelve a la tabla.

*Pista:* `navigateTo` devuelve el controlador del formulario: llámale a un método `cargar(mascota)`.
Para el `ComboBox` de propietarios, `setValue(mascota.getPropietario())` funciona porque `Propietario`
tiene `equals` por id.

## HU6 · Buscar

Como veterinario, quiero filtrar la lista para encontrar rápido una mascota.

- Un `TextField` que filtra por nombre mientras escribes (sin botón).
- Un `ChoiceBox` (o `ComboBox`) de especie con la opción "Todas".
- Los dos filtros se combinan. Debajo de la tabla: "Mostrando X mascotas".

*Pista:* `FilteredList` + `setPredicate` (chuleta, sección 9).

## HU7 · Propietarios

Como recepcionista, quiero dar de alta propietarios para poder asignarles mascotas.

- Botón **Propietarios** en la principal → vista con la tabla de propietarios (nombre, teléfono) y, al
  lado, un mini formulario (nombre y teléfono) con **Añadir**.
- Validación: los dos obligatorios; el teléfono, 9 dígitos (`matches("\\d{9}")`).
- **Volver** a la principal. El propietario nuevo ya sale en el `ComboBox` del formulario de mascotas.

## HU8 · Estilo y usabilidad

Como usuario, quiero una interfaz cuidada y cómoda.

- Usa las clases de `estilos.css` en todas las vistas: `fondo`/`tarjeta`, `titulo`, botones…
- La columna **Vacunada** en verde o rojo (`celda-si` / `celda-no` con un `setCellFactory`).
- `promptText` en los campos, `Tooltip` en los botones de la principal y atajo `Ctrl+N` para **Nueva mascota**.

## HU9 · Cambiar de persistencia (rápida)

- Pon `persistencia=hibernate` en `config.properties` y comprueba que todo sigue funcionando sin tocar
  ningún controlador. Explica en el `README` (commit `docs(README): …`) por qué no ha hecho falta
  cambiar la interfaz.

---

## Si te sobra tiempo

- Un `PieChart` con cuántas mascotas hay de cada especie.
- Ventana modal para el formulario en vez de cambiar de escena (chuleta, sección 3).
