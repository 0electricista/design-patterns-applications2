# ✅ Solución comentada · Simulacro #6 (Entrenamiento con puzzles)

## Ejercicio 1 – JPQL
```sql
SELECT p FROM PuzzleAttempt a JOIN a.puzzle p
GROUP BY p
HAVING COUNT(a) >= ?1
   AND SUM(CASE WHEN a.solved = true THEN 1.0 ELSE 0.0 END) / COUNT(a) <= ?2
ORDER BY p.rating DESC
```
- Partimos de `PuzzleAttempt`: los puzzles sin intentos desaparecen solos (no hay filas que agrupar).
- `CASE WHEN` convierte cada intento en 1 (resuelto) o 0 (fallado); su `SUM` son los aciertos del grupo.
- Usamos `1.0`/`0.0` para que la división sea **decimal**: con `1`/`0` sería entera y 2/4 daría 0.
- Ambas condiciones dependen del grupo → van en `HAVING`, no en `WHERE`.

## Ejercicio 2 – Patrones
| Requisito | Pista en el enunciado | Patrón | Roles |
|---|---|---|---|
| A. Planes | "bloques que **contienen puzzles u otros bloques**", "tratar **igual** un puzzle que un bloque", árbol | **Composite** | `TrainingItem` = Component · `SinglePuzzle` = Leaf · `TrainingBlock` = Composite |
| B. Tablero | acciones que se **lanzan a través** de un objeto que permite **deshacer/rehacer** | **Command** | `BoardCommand` = Command · `MoveCommand/HintCommand` = ConcreteCommand · `MoveHistory` = Invoker · `TrainingBoard` = Receiver |

```text
Composite: el bloque NO pregunta "¿eres hoja o bloque?", solo delega:
  Semana 1.getTotalPuzzles() = Tactica.getTotalPuzzles() + FinalDeTorres.getTotalPuzzles()
                             = (1 + 1 + Mates(1 + 1)) + 1 = 5

Command con deshacer/rehacer: dos pilas
  run(c)     → c.execute(); done.push(c); undone.clear()
  undoLast() → c = done.pop();   c.undo();    undone.push(c)
  redoLast() → c = undone.pop(); c.execute(); done.push(c)
```
- `MoveCommand` guarda **la pieza capturada** al ejecutar (es el estado necesario para deshacer).
- Hay que anotar también `TrainingBoard` (Receiver) aunque ya estuviera implementada.

## Ejercicio 3 – Pruebas
| Implementación | Test que la detecta | Idea |
|---|---|---|
| HarderPuzzleInclusive | `sameRatingGivesNoDifficultyBonus` | **valor límite** (`>` vs `>=`) |
| FastBonusStrict | `exactlyThirtySecondsGetsFastBonus` | **valor límite** (`<=` vs `<`) |
| FailureIgnored | `failureSubtractsEight` | rama "no resuelto" |
| NoFloor | `ratingNeverGoesBelow400` (405 → 400, no 397) | **valor límite** del suelo |
| NegativeSecondsAllowed | `negativeSecondsAreRejected` | caso de error |

## Ejercicio 4 – REST
- `@DeleteMapping("/{id}")` que devuelve `ResponseEntity<Void>`: `noContent()` (204) o `status(CONFLICT)` (409).
- 404 con `ResourceNotFoundException`; el 409 con `ResponseEntity` (el `ExceptionHandlerController` del seed
  convierte otras excepciones en 500). Se comprueba con `countByPuzzleId` **antes** de borrar.
- Seguridad: `.requestMatchers(HttpMethod.DELETE, "/api/v1/puzzles/*").hasAuthority(ADMIN)`.

## Ejercicio 5 – React
- Lista filtrada, número de páginas y página visible son **valores derivados** (se calculan en cada render).
- `slice((page - 1) * 3, page * 3)` da la página; `Math.ceil(n / 3)` el total.
- Al cambiar el filtro hay que hacer `setPage(1)`; si no, podrías quedarte en una página que ya no existe.
