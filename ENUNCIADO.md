# 🧩 Simulacro Control Check 2 · #4 — Liga de clubes

> Simulacro de práctica con el formato del Control Check 2 de DP1 (curso 2026/27):
> **5 ejercicios independientes de 2 puntos cada uno**. Rama del enunciado: `lote2/simulacro-4`.
> La solución está en la rama `lote2/simulacro-4-solucion` (¡no la mires hasta terminar!).

## 🧾 Enunciado

Vamos a añadir a la aplicación de ajedrez una **liga por equipos entre clubes**. Un club (`Club`) tiene
nombre, ciudad y año de fundación. Los clubes se enfrentan en encuentros de liga (`LeagueMatch`) que se
juegan a **4 tableros**: cada tablero reparte 1 punto (`1-0`, `0-1` o `½-½`), así que en un encuentro
jugado `homeBoardPoints + awayBoardPoints = 4`. Gana el encuentro el club que suma más puntos de tablero.
Cada encuentro pertenece a una jornada (`round`) y tiene un estado (`MatchStatus`: `SCHEDULED`,
`PLAYED`, `POSTPONED`).

```text
┌──────────────────────┐ 1      homeClub      0..* ┌───────────────────────────┐
│         Club         │◄─────────────────────────│        LeagueMatch        │
├──────────────────────┤ 1      awayClub      0..* ├───────────────────────────┤
│ name: String         │◄─────────────────────────│ round: Integer            │
│ city: String         │                           │ matchDate: LocalDate      │
│ foundedYear: Integer │                           │ homeBoardPoints: Double   │
└──────────────────────┘                           │ awayBoardPoints: Double   │
                                                   │ status: MatchStatus       │
                                                   └───────────────────────────┘
```

Las entidades ya están mapeadas y `data.sql` ya contiene los datos (sección *Simulacro CC2 #4*).
Todo el código está en el paquete `es.us.dp1.teachers.chess.league`.

### Datos de prueba (resumen)

| id | Jornada | Local | Visitante | Resultado | Estado |
|---|---|---|---|---|---|
| 1 | 1 | Club Ajedrez Sevilla | Ajedrez Triana | 3 – 1 | PLAYED |
| 2 | 1 | Alfil Cordobes | Torre de Malaga | 2 – 2 | PLAYED |
| 3 | 1 | Caballo Gaditano | Dama Onubense | 2,5 – 1,5 | PLAYED |
| 4 | 2 | Ajedrez Triana | Alfil Cordobes | 3,5 – 0,5 | PLAYED |
| 5 | 2 | Torre de Malaga | Caballo Gaditano | 1 – 3 | PLAYED |
| 6 | 2 | Dama Onubense | Club Ajedrez Sevilla | 1,5 – 2,5 | PLAYED |
| 7 | 3 | Club Ajedrez Sevilla | Alfil Cordobes | 2,5 – 1,5 | PLAYED |
| 8 | 3 | Ajedrez Triana | Caballo Gaditano | 4 – 0 | PLAYED |
| 9 | 3 | Torre de Malaga | Dama Onubense | — | POSTPONED |
| 10 | 4 | Alfil Cordobes | Caballo Gaditano | — | SCHEDULED |
| 11 | 4 | Caballo Gaditano | Club Ajedrez Sevilla | — | SCHEDULED |
| 12 | 4 | Dama Onubense | Ajedrez Triana | — | SCHEDULED |

## 🧪 Instrucciones

Cada ejercicio se corrige con pruebas automáticas. Tu nota en cada ejercicio es proporcional al
porcentaje de pruebas que pasan.

| Ejercicio | Qué se pide | Pruebas que lo corrigen |
|---|---|---|
| 1 | Consulta JPQL | `src/test/java/.../Test1.java` |
| 2 | Patrones de diseño + jpatterns | `src/test/java/.../Test2.java` |
| 3 | Pruebas unitarias | `src/test/java/.../Test3.java` (ejecuta **tus** pruebas) |
| 4 | Endpoint REST | `src/test/java/.../Test4.java` |
| 5 | Componente React | `frontend/src/league/LeagueStandings.test.jsx` |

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

Modifica la consulta del método `findClubsWithHomeWins` de `ClubRepository`:

```java
List<Club> findClubsWithHomeWins(Long minWins);
```

Debe devolver los clubes que han ganado **como local** al menos `minWins` encuentros. Solo cuentan los
encuentros en estado **`PLAYED`** en los que `homeBoardPoints > awayBoardPoints` (un empate no es una
victoria). El resultado se ordena por **número de victorias como local descendente** y, a igualdad de
victorias, por **nombre ascendente**.

```text
Victorias como local:  Club Ajedrez Sevilla → 2 (encuentros 1 y 7)
                       Ajedrez Triana       → 2 (encuentros 4 y 8)
                       Caballo Gaditano     → 1 (encuentro 3)
                       Alfil Cordobes       → 0 (el 2 es un empate)
minWins = 1 → [Ajedrez Triana, Club Ajedrez Sevilla, Caballo Gaditano]
               └──── empatan a 2: desempate por nombre ────┘
```

> 💡 Para comparar con un valor de un enum en JPQL usa su nombre completo
> (`es.us.dp1.teachers.chess.league.MatchStatus.PLAYED`).

Además, crea en `LeagueService` el método `getClubsWithHomeWins(Long minWins)` que delegue en el repositorio.

## 🧩 Ejercicio 2 – Patrones de diseño (2 puntos)

Completa las clases de los paquetes `...league.state`, `...league.lineup` y `...league.report`. Para cada
requisito, **elige el patrón de diseño visto en clase más adecuado**, impleméntalo y **anota cada
clase/interfaz con el rol que desempeña** usando las anotaciones de
[jpatterns](https://github.com/jexp/jpatterns/tree/master/src/test/java/org/jpatterns/gof).

**Requisito A – Acta del encuentro.** Un acta (`MatchSheet`) reacciona de forma distinta a las mismas
operaciones (`start()`, `recordResult(home, away)`, `postpone()`) según la situación en la que esté.
No queremos un `switch` gigante en `MatchSheet`: cada situación debe ser una clase que implemente
`SheetState`, y el acta **delega** en la situación actual (que puede cambiarse con `setState`).

```text
                 start()                    recordResult(h, a)
  PROGRAMADO ───────────────► EN JUEGO ───────────────────────► FINALIZADO
      │                          ▲
      │ postpone()               │ start()
      ▼                          │
   APLAZADO ─────────────────────┘
```

- Un acta nueva está en `PROGRAMADO`. `getStateName()` devuelve el nombre del estado actual.
- Cualquier operación que **no aparezca como flecha** en el diagrama lanza `IllegalStateException`
  (p. ej., aplazar un acta ya aplazada o registrar el resultado de un encuentro sin empezar).
- `recordResult` en `EN JUEGO` lanza `IllegalArgumentException` (y el acta sigue `EN JUEGO`) si algún
  valor es negativo o si la suma no es 4. Si es correcto, guarda los puntos (`setResult`) y pasa a `FINALIZADO`.

**Requisito B – Alineaciones plantilla.** Los capitanes suelen repetir casi la misma alineación cada
jornada. Queremos **crear nuevas alineaciones copiando una existente** en lugar de construirlas desde
cero. `Lineup.copy()` debe devolver una alineación **nueva e independiente**: cambiar un tablero o el
capitán de la copia no puede afectar al original. `LineupRegistry` guarda alineaciones por clave
(`register`) y `create(key)` devuelve **siempre una copia** de la registrada (clave desconocida →
`IllegalArgumentException`).

```text
original.boards ──► [player3, player2, player5, player6]
copia.boards    ──► [player3, player2, player5, player6]   ← ¡otra lista, no la misma!
copia.setBoard(4, "player10")  → el original sigue con player6
```

**Requisito C – Acta final.** El acta final (`MatchReport`) es **inmutable** y tiene muchos datos que
llegan poco a poco (jornada, árbitro y el resultado de cada tablero). Solo puede crearse **paso a paso**
con `MatchReportBuilder` (métodos encadenables `round`, `arbiter`, `board`) y su `build()`. `MatchReport`
**no debe tener constructores públicos**. Basta con un único builder (no hace falta interfaz ni director).

- `board(result)` acepta `"1-0"`, `"0-1"` o `"1/2-1/2"`; cualquier otro valor → `IllegalArgumentException`.
- `build()` lanza `IllegalStateException` si falta la jornada, falta el árbitro o no hay **exactamente** 4 tableros.
- `getHomePoints()` / `getAwayPoints()` se calculan a partir de los tableros; `getBoardResults()` no se puede modificar.

```java
new MatchReportBuilder("Club Ajedrez Sevilla", "Alfil Cordobes")
        .round(3).arbiter("Arbitro Garcia")
        .board("1-0").board("1/2-1/2").board("0-1").board("1-0")
        .build();                                     // local 2.5 – visitante 1.5
```

## 🧩 Ejercicio 3 – Pruebas unitarias (2 puntos)

La interfaz `LineupValidator` (paquete `...league.validation`) valida la alineación de un club. Recibe
los ELO de los jugadores **en orden de tablero** (posición 0 = tablero 1):

```java
void validate(List<Integer> boardElos) throws InvalidLineupException;
```

Debe lanzar `InvalidLineupException` si se cumple **alguna** de estas condiciones, y no lanzar nada en
cualquier otro caso:
1. La alineación **no** tiene exactamente 4 jugadores.
2. Algún jugador tiene ELO **menor que 1000** (1000 sí está permitido).
3. Los tableros no están ordenados de mayor a menor ELO: cada tablero debe tener un ELO **mayor o igual**
   que el siguiente (dos jugadores con el mismo ELO están permitidos).

Se proporcionan **seis implementaciones**: una correcta y cinco con errores. Completa `LineupValidatorTest`
(en `src/test/java/.../league/validation`). `Test3` ejecutará tus pruebas contra cada implementación: con
la correcta **todas deben pasar** y con cada implementación defectuosa **al menos una debe fallar**.

Usa el atributo `validator` como sujeto bajo prueba y el método `lineup(...)` para crear listas.
**No uses mocks, ni anotaciones de Spring, ni tests parametrizados**; los métodos `@Test` no deben tener parámetros.

> 💡 Valores límite: ¿5 jugadores? ¿ELO exactamente 1000? ¿Dos tableros con el mismo ELO?

## 🧩 Ejercicio 4 – Endpoint REST (2 puntos)

Implementa en `LeagueMatchController` un endpoint `PUT` en:

```
/api/v1/league/matches/{id}/result
```

que reciba en el cuerpo `{"homeBoardPoints": 2.5, "awayBoardPoints": 1.5}`, guarde el resultado, ponga
el encuentro en estado `PLAYED` y devuelva `200` con este JSON (ejemplo para el encuentro 10):

```json
{ "id": 10, "homeClub": "Alfil Cordobes", "awayClub": "Caballo Gaditano", "round": 4,
  "homeBoardPoints": 2.5, "awayBoardPoints": 1.5, "status": "PLAYED" }
```

Requisitos (usa `LeagueService`):

| Situación | Código |
|---|---|
| El encuentro no existe | `404` |
| El encuentro ya está `PLAYED` | `409 (CONFLICT)` (y no cambia nada) |
| Algún valor negativo o la suma no es 4 | `400` (y no cambia nada) |
| Usuario sin autoridad `ADMIN` (p. ej. `PLAYER`) | `403` |

Un encuentro `POSTPONED` o `SCHEDULED` sí admite resultado.

> ⚠️ Revisa cómo trata `ExceptionHandlerController` las excepciones antes de decidir cómo devolver cada código.

## 🧩 Ejercicio 5 – Componente React (2 puntos)

Implementa `frontend/src/league/LeagueStandings.jsx` (sin propiedades). Hace un `GET` a
`/api/v1/league/standings` con `fetch`, que devuelve **sin ordenar** una lista de objetos
`{ club, played, won, drawn, lost, points }`. Debe mostrar:

- Un título `<h2>Clasificación</h2>`.
- Un párrafo `Líder: <club>` con el primer clasificado.
- Un campo de texto `<input aria-label="search">` que **filtra** los clubes cuyo nombre contiene el texto,
  **sin distinguir mayúsculas/minúsculas** (filtrado en el cliente).
- Una tabla `<table aria-label="standings">` con cabeceras `Pos`, `Club`, `PJ` (`played`) y `Puntos`,
  ordenada por **puntos descendente** y, a igualdad, por **nombre ascendente**. `Pos` es la posición en
  la clasificación **completa** (no cambia al filtrar).
- Si el filtro no deja ningún club: el texto `Ningún club coincide con la búsqueda` en lugar de la tabla.
- Si la respuesta no es correcta: **solo** un `<div role="alert">` con `No se pudo cargar la clasificación`.

```text
Clasificación
Líder: Club Ajedrez Sevilla
[ torre            ]
┌─────┬─────────────────┬────┬────────┐
│ Pos │ Club            │ PJ │ Puntos │
├─────┼─────────────────┼────┼────────┤
│ 5   │ Torre de Malaga │ 2  │ 1      │   ← sigue siendo el 5º aunque sea la única fila
└─────┴─────────────────┴────┴────────┘
```

---
<div align="center"><b>Diseño y Pruebas I · Simulacro del Control Check 2</b></div>
