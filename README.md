# Gestor de Tareas

**Autor:** Nick Constante (nickmaverick07072007@gmail.com) · GitHub: [NickKF17](https://github.com/NickKF17)
**Asignatura:** 2 DAM – AED 2026 · Proyecto: Gestor de Tareas

Aplicación de consola para gestionar proyectos y tareas. El objetivo del proyecto es
**evolucionar la aplicación sin caer en la obsesión por los tipos primitivos**: el código
habla el lenguaje del negocio (`Task`, `Project`, `TaskId`, `Day`...) y no `String`, `int` o `List`.

## Cómo se ejecuta

* **Tests:** en IntelliJ, clic derecho sobre `src/test/java` → *Run 'All Tests'* (o `mvn test`).
* **Aplicación:** ejecutar el `main` de `TaskList` (o `./run`).

## Comandos

| Comando | Qué hace |
|---|---|
| `add project <nombre>` | Crea un proyecto |
| `add task <proyecto> <descripción>` | Crea una tarea con id numérico automático (1, 2, 3...) |
| `add task <proyecto> --id <ID> <descripción>` | Crea una tarea con un id personalizado (solo letras y números) |
| `check <ID>` / `uncheck <ID>` | Marca / desmarca una tarea como hecha |
| `deadline <ID> <fecha>` | Asigna fecha límite. Formato `yyyy-MM-dd` (ej. `2026-12-05`) |
| `today` | Tareas **pendientes** con fecha límite igual a hoy |
| `delete <ID>` | Elimina la tarea |
| `view by project` | Tareas agrupadas por proyecto (sustituye al antiguo `show`) |
| `view by date` | Tareas agrupadas por su fecha de creación |
| `view by deadline` | Tareas agrupadas por fecha límite; las que no tienen, al final |
| `help` / `quit` | Ayuda / salir |

## Arquitectura

```
com.codurance.training.tasks            ← INFRAESTRUCTURA (consola): aquí sí hay Strings
├── TaskList.java                         lee comandos, crea objetos del dominio, imprime errores
└── ReportPrinter.java                    imprime un Report por pantalla

com.codurance.training.tasks.domain     ← DOMINIO: no sabe nada de la consola
├── Objetos de valor:  TaskId, Description, ProjectName, Day
├── Entidades:         Task, Project
├── Colección:         Projects            (puerta de entrada al dominio)
├── Vistas:            Grouping (interfaz) → ByProject, ByCreationDate, ByDeadline, DueToday
├── DTOs:              Report, ReportSection, TaskRecord
└── Errores:           DomainException y sus hijas
```

### Cómo se ha aislado la infraestructura

* `TaskList` es el **único** sitio que maneja `String`: separa el texto del comando, convierte cada
  trozo en un objeto de valor (`new TaskId("1")`, `new ProjectName("work")`, `new Day(LocalDate...)`)
  y llama al dominio.
* El dominio **nunca recibe ni devuelve primitivos ni colecciones**: sus métodos reciben y devuelven
  objetos (`check(TaskId)`, `assignDeadline(TaskId, Day)`, `view(Grouping)` → `Report`).
* Para sacar datos hacia la consola el dominio usa **DTOs** (`Report`, `ReportSection`, `TaskRecord`):
  solo tienen getters, sin lógica. Es el único sitio donde aparecen `String`/`boolean`/`List`.
* Los errores son excepciones del dominio (`TaskNotFoundException`...) y `TaskList` solo imprime su mensaje.

### Objetos de valor y entidades principales

| Clase | Qué representa | Comportamiento que se ha movido dentro |
|---|---|---|
| `TaskId` | Identificador de tarea | Valida que sea alfanumérico (sin espacios ni caracteres especiales) |
| `Description` | Texto de una tarea | – |
| `ProjectName` | Nombre de proyecto | – |
| `Day` | Un día (fecha límite o de creación) | Ordenarse, compararse, calcular "hoy" con un `Clock` |
| `Task` | Entidad | `check`, `uncheck`, `assignDeadline`, `pendingDueOn(Day)` |
| `Project` | Entidad | Guardar, buscar y eliminar sus tareas |
| `Projects` | Colección | Generar ids, evitar ids repetidos, buscar tareas en todos los proyectos |

`Task` y `Project` ocultan su estado: no tienen getters que devuelvan primitivos.

### Decisiones de diseño

* **CQS:** los comandos (`check`, `delete`, `assignDeadline`, `addTask`...) no devuelven nada y las
  consultas (`view`, `find`, `createdOn`...) no cambian el estado.
* **Abierto/Cerrado:** una vista nueva es una clase nueva que implementa `Grouping`; no hay que tocar `Projects`.
* **Inversión de dependencias:** el dominio no depende de la consola; es la consola la que depende del dominio.
* **Reloj inyectable:** `Projects`/`TaskList` reciben un `java.time.Clock`, así los tests fijan la fecha
  (`today`, `view by date`) sin depender del día real.
* **Ids personalizados:** se escribe con `--id` para no confundir el id con la primera palabra de la descripción.
  Si el id ya existe se rechaza, y los ids automáticos se saltan los que ya están ocupados.
* `toString()` de los objetos de valor se usa solo para volcar el valor a un DTO.
* **Compatibilidad:** el código es compatible con Java 8 (igual que el `pom.xml` original).

## Pruebas

* `ApplicationTest`: pruebas de **sistema** (se escriben comandos y se comprueba la salida de consola).
  Se escribieron primero para fijar el comportamiento original antes de refactorizar.
* `domain/*Test`: pruebas **unitarias** rápidas y aisladas de cada clase del dominio
  (`TaskIdTest`, `TaskTest`, `ProjectsTest`, `DueTodayTest`, `GroupingTest`).

## Historial de commits

Se siguió el ciclo *pruebas → refactorización → nueva funcionalidad*:
primero los tests de sistema, luego el refactor al modelo de dominio y después cada funcionalidad
(`deadline`, `today`, ids personalizados, `delete`, vistas) con sus tests.
