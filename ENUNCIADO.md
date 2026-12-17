# 🧩 Simulacro Control Check 2 · #6 — Entrenamiento con puzzles

> Simulacro de práctica con el formato del Control Check 2 de DP1 (curso 2026/27):
> **5 ejercicios independientes de 2 puntos cada uno**. Rama del enunciado: `lote2/simulacro-6`.
> La solución está en la rama `lote2/simulacro-6-solucion` (¡no la mires hasta terminar!).

## 🧾 Enunciado

Vamos a añadir a la aplicación de ajedrez un **módulo de entrenamiento con puzzles** (problemas tácticos).
Un puzzle (`Puzzle`) tiene un título, un tema (`PuzzleTheme`: `MATE`, `FORK`, `PIN`, `ENDGAME`), un
rating de dificultad y la posición en notación FEN. Cada vez que un jugador intenta un puzzle se guarda
un intento (`PuzzleAttempt`) con si lo resolvió, los segundos empleados y la fecha.

```text
┌───────────────────────┐ 1          0..* ┌──────────────────────────┐ 0..*      1 ┌──────────┐
│        Puzzle         │◄────────────────│      PuzzleAttempt       │────────────►│   User   │
├───────────────────────┤     puzzle      ├──────────────────────────┤   player    ├──────────┤
│ title: String         │                 │ solved: Boolean          │             │ username │
│ theme: PuzzleTheme    │                 │ secondsSpent: Integer    │             └──────────┘
│ rating: Integer       │                 │ attemptDate: LocalDate   │
│ fen: String           │                 └──────────────────────────┘
└───────────────────────┘
```

Las entidades ya están mapeadas y `data.sql` ya contiene los datos (sección *Simulacro CC2 #6*).
Todo el código está en el paquete `es.us.dp1.teachers.chess.puzzle`.

### Datos de prueba (resumen)

| id | Puzzle | Tema | Rating | Intentos | Resueltos | Tasa de acierto |
|---|---|---|---|---|---|---|
| 1 | Mate del pasillo | MATE | 1200 | 3 | 3 | 1,00 |
| 2 | Horquilla de caballo | FORK | 1450 | 4 | 2 | 0,50 |
| 3 | Clavada absoluta | PIN | 1600 | 2 | 0 | 0,00 |
| 4 | Final de torres | ENDGAME | 1900 | 3 | 1 | 0,33 |
| 5 | Mate de Anastasia | MATE | 2100 | 1 | 0 | 0,00 |
| 6 | Doble ataque de dama | FORK | 1750 | 0 | 0 | — |

## 🧪 Instrucciones

Cada ejercicio se corrige con pruebas automáticas. Tu nota en cada ejercicio es proporcional al
porcentaje de pruebas que pasan.

| Ejercicio | Qué se pide | Pruebas que lo corrigen |
|---|---|---|
| 1 | Consulta JPQL | `src/test/java/.../Test1.java` |
| 2 | Patrones de diseño + jpatterns | `src/test/java/.../Test2.java` |
| 3 | Pruebas unitarias | `src/test/java/.../Test3.java` (ejecuta **tus** pruebas) |
| 4 | Endpoint REST | `src/test/java/.../Test4.java` |
| 5 | Componente React | `frontend/src/puzzle/PuzzleList.test.jsx` |

```bash
./mvnw test -Dtest='Test*'                       # backend (ejercicios 1-4)
cd frontend && npm install && npm test           # frontend (ejercicio 5)
```

### ⚠️ Notas importantes
1. **No cambies** nombres de clases, métodos, tipos de retorno ni parámetros que aparecen en el enunciado.
2. **No modifiques** las pruebas `Test1`…`Test4` ni el test del frontend.
3. Un proyecto que **no compila o no arranca Spring** obtiene un 0.
4. Para practicar de verdad: intenta decidir los patrones del ejercicio 2 **sin mirar `Test2.java`**.

---

## 🧩 Ejercicio 1 – Consulta JPQL (2 puntos)

Modifica la consulta del método `findHardPuzzles` de `PuzzleRepository`:

```java
List<Puzzle> findHardPuzzles(Long minAttempts, Double maxSuccessRate);
```

Debe devolver los puzzles con **al menos `minAttempts` intentos** cuya **tasa de acierto**
(intentos resueltos / intentos totales) es **menor o igual** que `maxSuccessRate`, ordenados por
**rating descendente**. Los puzzles sin intentos no deben aparecer.

```text
minAttempts = 2, maxSuccessRate = 0.5
  Final de torres      3 intentos, 1/3 = 0,33 ✅
  Clavada absoluta     2 intentos, 0/2 = 0,00 ✅
  Horquilla de caballo 4 intentos, 2/4 = 0,50 ✅  (límite incluido)
  Mate de Anastasia    1 intento  ❌ (pocos intentos)
  Mate del pasillo     3/3 = 1,00 ❌
Resultado: [Final de torres (1900), Clavada absoluta (1600), Horquilla de caballo (1450)]
```

> 💡 Para contar solo los intentos resueltos dentro de un grupo puedes usar
> `SUM(CASE WHEN ... THEN 1.0 ELSE 0.0 END)`. ¡Cuidado con la división entera!

Además, crea en `PuzzleService` el método `getHardPuzzles(Long minAttempts, Double maxSuccessRate)` que
delegue en el repositorio.

## 🧩 Ejercicio 2 – Patrones de diseño (2 puntos)

Completa las clases de los paquetes `...puzzle.plan` y `...puzzle.board`. Para cada requisito, **elige el
patrón de diseño visto en clase más adecuado**, impleméntalo y **anota cada clase/interfaz con el rol
que desempeña** usando las anotaciones de
[jpatterns](https://github.com/jexp/jpatterns/tree/master/src/test/java/org/jpatterns/gof).

**Requisito A – Planes de entrenamiento.** Un plan de entrenamiento se organiza en **bloques que pueden
contener puzzles sueltos u otros bloques**, con cualquier nivel de anidamiento. Queremos tratar **igual**
un puzzle suelto (`SinglePuzzle`) que un bloque entero (`TrainingBlock`) mediante la interfaz `TrainingItem`:

| Método | `SinglePuzzle(name, minutes)` | `TrainingBlock(name)` |
|---|---|---|
| `getTotalPuzzles()` | `1` | suma de sus hijos |
| `getEstimatedMinutes()` | `minutes` | suma de sus hijos |
| `getPuzzleNames()` | `[name]` | nombres de todos los puzzles de sus hijos, **en orden** |

`TrainingBlock` permite `add(item)`, `remove(item)` y `getChildren()`.

```text
Semana 1                              → 5 puzzles, 25 min
├── Tactica                           → 4 puzzles, 15 min
│   ├── Horquilla de caballo (3 min)
│   ├── Clavada absoluta (4 min)
│   └── Mates                         → 2 puzzles, 8 min
│       ├── Mate del pasillo (2 min)
│       └── Mate de Anastasia (6 min)
└── Final de torres (10 min)
```

**Requisito B – Tablero de entrenamiento con deshacer y rehacer.** Mientras resuelve un puzzle, el
jugador realiza acciones sobre un `TrainingBoard` (**ya implementado**): mover una pieza
(`MoveCommand(board, from, to)`) o marcar una casilla como pista (`HintCommand(board, square)`). Las
acciones se lanzan a través de `MoveHistory`, que permite **deshacer** (`undoLast()`) y **rehacer**
(`redoLast()`) acciones en orden, y saber cuántas se pueden deshacer (`getUndoableCount()`).

```text
run(Hint c7)  run(Move d5→c7)          c7: caballo blanco (capturó el peón)   pistas: {c7}
undoLast()                             d5: caballo   c7: peón negro (¡vuelve!) pistas: {c7}
redoLast()                             c7: caballo blanco otra vez
run(otra acción) ⇒ se pierde lo que había para rehacer
```

- Al deshacer un movimiento con captura, **la pieza capturada debe volver** a su casilla; sin captura, el destino queda vacío.
- Deshacer o rehacer cuando no hay nada no debe lanzar errores.

## 🧩 Ejercicio 3 – Pruebas unitarias (2 puntos)

La interfaz `PuzzleRatingUpdater` (paquete `...puzzle.rating`) calcula el nuevo rating de un jugador
tras intentar un puzzle:

```java
int newRating(int playerRating, int puzzleRating, boolean solved, int secondsSpent);
```

1. Si `secondsSpent` es **negativo** → `IllegalArgumentException`.
2. Si lo **resuelve**: **+10**, y además **+5** si el rating del puzzle es **estrictamente mayor** que el del
   jugador, y **+5** si tardó **30 segundos o menos**.
3. Si **no** lo resuelve: **−8**, pero el rating **nunca baja de 400**.

```text
(1500, 1600, true, 20) → 1520     (1500, 1500, true, 31) → 1510     (405, 1200, false, 50) → 400
```

Se proporcionan **seis implementaciones**: una correcta y cinco con errores. Completa
`PuzzleRatingUpdaterTest` (en `src/test/java/.../puzzle/rating`). `Test3` ejecutará tus pruebas contra
cada implementación: con la correcta **todas deben pasar** y con cada implementación defectuosa **al
menos una debe fallar**.

Usa el atributo `updater` como sujeto bajo prueba. **No uses mocks, ni anotaciones de Spring, ni tests
parametrizados**; los métodos `@Test` no deben tener parámetros.

## 🧩 Ejercicio 4 – Endpoint REST (2 puntos)

Implementa en `PuzzleController` un endpoint `DELETE` en:

```
/api/v1/puzzles/{id}
```

que borre el puzzle y devuelva `204 (NO_CONTENT)` sin cuerpo. Requisitos (usa `PuzzleService`):

| Situación | Código |
|---|---|
| El puzzle no existe | `404` |
| El puzzle **tiene intentos** registrados | `409 (CONFLICT)` (y no se borra) |
| Usuario sin autoridad `ADMIN` (p. ej. `PLAYER`) | `403` |
| Usuario no autenticado | `401` |

> ⚠️ Revisa cómo trata `ExceptionHandlerController` las excepciones antes de decidir cómo devolver cada código.

## 🧩 Ejercicio 5 – Componente React (2 puntos)

Implementa `frontend/src/puzzle/PuzzleList.jsx` (sin propiedades). Hace un `GET` a `/api/v1/puzzles` con
`fetch` (lista de `{ id, title, theme, rating }`) y muestra los puzzles **paginados de 3 en 3**:

- Un desplegable `<select aria-label="theme-filter">` con las opciones de valor `ALL`, `MATE`, `FORK`,
  `PIN` y `ENDGAME` (en ese orden). Por defecto `ALL`. **Al cambiar el filtro se vuelve a la página 1.**
- Una tabla `<table aria-label="puzzles">` con cabeceras `Título`, `Tema`, `Rating` y como máximo
  **3 filas** (las de la página actual, en el orden recibido).
- El texto `Página <actual> de <total>` y los botones `Anterior` y `Siguiente`, **deshabilitados** en la
  primera y en la última página respectivamente.
- Si no hay puzzles del tema elegido: el texto `No hay puzzles` (sin tabla ni botones).
- Si la respuesta no es correcta: **solo** un `<div role="alert">` con `No se pudieron cargar los puzzles`.

```text
[ ALL ▾ ]
┌──────────────────────┬──────┬────────┐
│ Título               │ Tema │ Rating │
├──────────────────────┼──────┼────────┤
│ Mate del pasillo     │ MATE │ 1200   │
│ Horquilla de caballo │ FORK │ 1450   │
│ Clavada absoluta     │ PIN  │ 1600   │
└──────────────────────┴──────┴────────┘
[ Anterior ]  Página 1 de 3  [ Siguiente ]
```

---
<div align="center"><b>Diseño y Pruebas I · Simulacro del Control Check 2</b></div>
