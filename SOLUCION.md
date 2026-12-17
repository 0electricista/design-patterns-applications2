# ✅ Solución comentada · Simulacro #4 (Liga de clubes)

## Ejercicio 1 – JPQL
```sql
SELECT c FROM LeagueMatch m JOIN m.homeClub c
WHERE m.status = es.us.dp1.teachers.chess.league.MatchStatus.PLAYED
  AND m.homeBoardPoints > m.awayBoardPoints
GROUP BY c
HAVING COUNT(m) >= ?1
ORDER BY COUNT(m) DESC, c.name ASC
```
- Partimos de `LeagueMatch` porque lo que contamos son **encuentros**; el `JOIN m.homeClub` fija el rol (local).
- El estado y la condición de victoria van en `WHERE` (filtran filas); el mínimo de victorias en `HAVING` (filtra grupos).
- **Dos claves de orden**: sin `c.name ASC`, Triana y Sevilla (2 victorias cada uno) salen en orden de id y falla el test.
- Trampa del test `test1UnplayedMatchesAreIgnored`: un encuentro `POSTPONED` con puntos no debe contar → hace falta el filtro de estado.

## Ejercicio 2 – Patrones
| Requisito | Pista en el enunciado | Patrón | Roles |
|---|---|---|---|
| A. Acta del encuentro | "reacciona **de forma distinta** a las mismas operaciones **según la situación**", "sin `switch`", diagrama de transiciones | **State** | `SheetState` = State · `Scheduled/InProgress/Postponed/FinishedState` = ConcreteState · `MatchSheet` = Context |
| B. Alineaciones plantilla | "crear nuevas alineaciones **copiando una existente**" | **Prototype** | `LineupTemplate` = Prototype · `Lineup` = ConcretePrototype (`LineupRegistry` es el registro de prototipos) |
| C. Acta final | "**inmutable**", "muchos datos que llegan poco a poco", "**paso a paso**", métodos encadenables | **Builder** | `MatchReport` = Product · `MatchReportBuilder` = (Concrete)Builder |

```text
State: el propio objeto cambia de estado      Strategy: el cliente elige el algoritmo desde fuera
 sheet.start()  → ScheduledState.start(sheet) → sheet.setState(new InProgressState())
```
- **Prototype y la copia profunda**: `copy()` debe crear una **lista nueva**. Si devolvieras
  `new Lineup(...)` pasando la misma lista sin que el constructor la copie, original y copia compartirían
  tableros (copia superficial). Aquí el constructor ya hace `new ArrayList<>(boards)`.
- `LineupRegistry.register` guarda también una copia: así nadie puede modificar la plantilla desde fuera.
- **Builder**: el constructor de `MatchReport` es de paquete y `build()` valida antes de crear; `List.copyOf` hace la lista inmodificable.

## Ejercicio 3 – Pruebas
| Implementación | Test que la detecta | Idea |
|---|---|---|
| AlwaysReject | `orderedLineupIsAccepted` | caso feliz |
| MoreBoardsAllowed | `fivePlayersAreRejected` | condición 1 por **arriba** (no basta con probar 3 jugadores) |
| MinEloOffByOne | `eloOfExactly1000IsAccepted` | **valor límite** 1000 |
| RejectEqualElos | `equalElosAreAccepted` | **valor límite** de la ordenación (iguales) |
| IgnoreOrder | `unorderedLineupIsRejected` | condición 3 |

## Ejercicio 4 – REST
- `@PutMapping("/{id}/result")` + `@RequestBody MatchResultDTO` (record) y respuesta `LeagueMatchDTO`.
- 404 con `ResourceNotFoundException`; **400 y 409 con `ResponseEntity`** porque el `ExceptionHandlerController`
  del seed convierte otras excepciones (incluida `ResponseStatusException`) en 500.
- Comprobar 409 **antes** de modificar nada; la suma se compara con tolerancia (`Math.abs(... - 4) > 1e-9`).
- Seguridad: `.requestMatchers(HttpMethod.PUT, "/api/v1/league/matches/*/result").hasAuthority(ADMIN)`.

## Ejercicio 5 – React
- Ordenar con `b.points - a.points || a.club.localeCompare(b.club)` (el `||` aplica el desempate cuando la resta es 0).
- La posición se calcula **antes** de filtrar (`pos: i + 1`), por eso "Torre de Malaga" sigue siendo la 5ª.
- El filtrado es un valor derivado: no hace falta otro `useState` para la lista filtrada.
