# Prompts y forma de trabajar con Copilot en el examen

## 0. Preparación (5 minutos, antes de pedir nada)

1. Abre el proyecto del examen, **ejecútalo tal cual** y mira qué hay hecho (modelos, DAO, navegador, CSS).
2. Copia en la raíz del proyecto (al lado del `pom.xml`) los archivos de **`2-para-el-examen/`**:
   `AGENTS.md`, `CLAUDE.md` y la carpeta **`.github/`** (con `copilot-instructions.md` dentro).
   - Copilot lee solo `.github/copilot-instructions.md`; Claude Code lee `CLAUDE.md` (que carga `AGENTS.md`).
     Así no hay que repetirle las reglas en cada mensaje.
   - Comprueba que lo ha leído: "¿qué instrucciones del proyecto tienes?". Si no las menciona, pega
     `AGENTS.md` como primer mensaje del chat.
   - Esos archivos **no se suben**: añade al `.gitignore` estas tres líneas y haz ese commit tú primero:
     ```
     AGENTS.md
     CLAUDE.md
     .github/copilot-instructions.md
     ```
3. Usa el chat en modo **Agent** si quieres que cree archivos y haga los commits él; en modo **Ask/Edit** te
   dará el código y los comandos `git` para que los ejecutes tú.
4. Pega el enunciado en `ENUNCIADO.md` (o en el chat) para que lo tenga siempre a mano.
5. Para practicar con los proyectos de ejemplo (carpetas 3 a 7), cada uno ya trae su propio `AGENTS.md`.

## 1. Primer mensaje

> Lee ENUNCIADO.md y el proyecto. Sin escribir código todavía, dime:
> 1. Qué hay ya hecho y qué tengo que hacer yo.
> 2. Para cada HU: qué archivos hay que crear o cambiar, en orden.
> 3. Qué formato de commit pide el enunciado.
> Sigue las reglas de AGENTS.md (.github/copilot-instructions.md).

Revisa el plan. Si propone tocar modelos, DAO o el `pom.xml` sin que lo pida el enunciado, dile que no.

## 2. Una historia de usuario cada vez

**Empezar una HU:**

> Vamos con la HU2: [pegar la HU]. Hazla archivo por archivo, en el orden que dijiste, y haz un commit por
> archivo con el formato "tipo(Archivo): qué hace", por ejemplo "feat(MainController): borrar equipo con
> confirmación". Usa lo que ya hay en el proyecto (navegador, DAO, estilos).
> Código sencillo y comentado. Al terminar: qué has hecho, por qué funciona y cómo lo pruebo.

**Si el mensaje no sigue el formato:**

> Los commits tienen que ser "tipo(ámbito): descripción": feat, fix, style, refactor, docs, test o chore;
> el ámbito es la clase o el archivo; la descripción en español, en minúscula y sin punto. Rehaz el último
> con `git reset --soft HEAD~1` y un commit nuevo (sin --amend).

**Si lo hace todo de golpe o mezcla clases en un commit:**

> Para. Un commit por archivo, añadiendo solo ese archivo con git add. Deshaz el último commit con
> `git reset --soft HEAD~1` y vuelve a hacerlo separado.

**Si el código es demasiado "listo":**

> Esto no lo entiendo / no lo hemos dado. Reescríbelo más sencillo, con if y for, y explícame cada línea.

**Para entender lo que ha hecho (hazlo en cada HU):**

> Explícame en 4 frases cómo funciona [onGuardarClick / el filtro / el paso de datos al formulario],
> como si me lo preguntara el profesor.

## 3. Prompts por tipo de tarea

**Login**

> HU1: login con usuario y contraseña (PasswordField). Si falta algún campo o son incorrectos: mensaje en
> la pantalla y campos en rojo (campo-error); la contraseña se vacía. Intro pulsa Entrar. Si es correcto,
> navegar a [vista].

**Tabla desde la BD**

> HU2: tabla con las columnas [lista]. Los datos de DAOFactory.x().findAll(). Booleanos como Sí/No,
> [campo] con su unidad. Placeholder si está vacía. Si falla la BD, Alert de error y la app sigue.

**Formulario de alta (y edición con el mismo)**

> HU3: formulario de alta con [campos y tipo de control]. Validación de todos los campos a la vez
> ([reglas]). Guardar con el DAO, Alert de confirmación y volver a la tabla. Cancelar (Esc) vuelve sin
> guardar. Prepáralo para que luego sirva también para editar: métodos nueva() y editar(objeto).

> HU5: reutiliza el formulario para editar. El botón Editar (y el doble clic en la fila) abre el formulario
> con los datos puestos; navigateTo devuelve el controlador y le paso el objeto con editar(x).

**Borrar**

> HU4: botón Borrar desactivado sin selección. Confirmación con el nombre del elemento. Borrar con el DAO
> y recargar la tabla.

**Filtros**

> HU6: filtro en vivo por [campo] (TextField) y por [campo] (ComboBox con "Todas"), combinados, con
> FilteredList y SortedList. Debajo: "Mostrando X elementos" con un binding.

**Estilo y usabilidad**

> HU8: aplica las clases de estilos.css a todas las vistas (no cambies el CSS): tarjeta, titulo,
> boton-primario, boton-peligro… Añade promptText, Tooltips y el atajo Ctrl+N para Nuevo.

**Un error**

> Me sale este error al [hacer X]. Te pego desde el último "Caused by": [pegar]. ¿Qué es, por qué pasa y
> qué cambio? Solo el cambio mínimo.

**Algo no se ve bien**

> En [vista] pasa esto: [describir]. Arréglalo cambiando solo el FXML o el controlador de esa vista.

## 4. Después de cada HU (tú, no Copilot)

- [ ] Ejecutar y probar: el caso bueno, un campo vacío y un dato mal escrito (letras en un número, fecha futura…).
- [ ] La app **no se cierra** con ningún error. Para MySQL y prueba la pantalla: tiene que salir un Alert.
- [ ] Cada `fx:id` y `#metodo` del FXML existe en el controlador.
- [ ] Sé explicar lo que hace, en voz alta y en 3 frases.
- [ ] `git log --oneline`: un commit por archivo, con el formato `tipo(ámbito): descripción`
      (`feat`, `fix`, `style`, `refactor`, `docs`, `chore`…) y ninguno con `config.properties`.

## 5. Al final del examen

> Revisa todo el proyecto contra ENUNCIADO.md: dime qué HU están completas, qué falta o está a medias, y
> si hay algún fallo de validación, algún Alert que falte o algún fx:id sin usar. No cambies nada todavía.

Luego:

1. Arregla lo que falte (con su commit).
2. `git status`: no tiene que quedar nada sin commitear (salvo `config.properties` y `.github/`).
3. `git log --oneline`: repasa los mensajes.
4. `git push` y comprueba en GitHub que están todos los commits.

## 6. Cosas que tienes que saber explicar aunque lo haya escrito Copilot

- Por qué hay FXML y controlador separados, y cómo se conectan (`fx:controller`, `fx:id`, `onAction`).
- Por qué los `@FXML` se usan en `initialize()` y no en el constructor.
- Qué hacen `setCellValueFactory` (qué dato) y `setCellFactory` (cómo se pinta).
- Cómo llega un objeto de la tabla al formulario de edición.
- Para qué sirven `FilteredList` y el `bind` del botón desactivado.
- Por qué el controlador usa un DAO detrás de una interfaz (y que se pueda cambiar de JDBC a Hibernate).
- Qué hace `showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK`.
