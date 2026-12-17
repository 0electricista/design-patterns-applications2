# ✅ Solución comentada · Simulacro #7 (Reservas de mesas del club)

## Ejercicio 1 – JPQL
```sql
SELECT t FROM Booking b JOIN b.table t
WHERE b.status = es.us.dp1.teachers.chess.booking.BookingStatus.CONFIRMED
  AND b.bookingDate BETWEEN ?1 AND ?2
GROUP BY t
HAVING SUM(b.hours) >= ?3
ORDER BY SUM(b.hours) DESC
```
- Aquí se pide **`SUM(b.hours)`** (horas), no `COUNT(b)` (número de reservas): V1 tiene 3 reservas y 7 horas.
- `BETWEEN` es **inclusivo** en los dos extremos (el test incluye reservas del día 1 y del día 5).
- Estado y fechas filtran filas → `WHERE`; el mínimo de horas filtra grupos → `HAVING`.

## Ejercicio 2 – Patrones
| Requisito | Pista en el enunciado | Patrón | Roles |
|---|---|---|---|
| A. Recepción | operaciones que **se lanzan a través de** un objeto que guarda historial y permite **deshacer** | **Command** | `AgendaCommand` = Command · `BookSlot/FreeSlotCommand` = ConcreteCommand · `ReceptionDesk` = Invoker · `ClubAgenda` = Receiver |
| B. Tarifas | tarifa que se **cambia en tiempo de ejecución** sin modificar la calculadora | **Strategy** | `PricingPolicy` = Strategy · `Regular/HappyHour/MemberPricing` = ConcreteStrategy · `BookingPriceCalculator` = Context |

```text
BookSlotCommand
  execute(): changed = agenda.book(table, hour)   ← true solo si de verdad ocupó la franja
  undo():    if (changed) agenda.free(table, hour) ← si no cambió nada, no toca la agenda
```
- La trampa del requisito A: un comando debe guardar **lo justo para deshacer exactamente lo que hizo**.
  Sin el `changed`, deshacer "ocupar V1@20" liberaría una franja que reservó otra persona.
- Hay que anotar también `ClubAgenda` (Receiver) aunque ya estuviera implementada.

## Ejercicio 3 – Pruebas
| Implementación | Test que la detecta | Idea |
|---|---|---|
| NeverReject | cualquier `...IsRejected` | casos de error |
| EarlyStartAllowed | `startingAt8IsRejected` | **límite inferior** de la hora |
| FourHoursAllowed | `fourHoursAreRejected` (10, 4, 0) | **límite** de duración con lo demás válido |
| LateEndAllowed | `endingAfter23IsRejected` (21, 3, 0) | cierre: 21 y 3 son válidos **por separado** |
| StrictDailyLimit | `reachingExactlyFourHoursIsAccepted` (2 + 2 = 4) | **valor límite** del máximo diario |

Fíjate en `fourHoursAreRejected`: con `(21, 4, 0)` también fallaría la condición 3 y el test no
demostraría nada sobre la condición 2. Aísla cada condición.

## Ejercicio 4 – REST
- `@RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate date`: si el parámetro fuera
  obligatorio, Spring lanzaría `MissingServletRequestParameterException` y el `ExceptionHandlerController`
  del seed (que captura `Exception`) devolvería **500**. Comprobamos `date == null` y devolvemos `400` con `ResponseEntity`.
- Franjas libres: se marcan como ocupadas `startHour … startHour + hours - 1` de cada reserva confirmada y
  se recorren las franjas 9…22.
- Seguridad: `.requestMatchers(HttpMethod.GET, "/api/v1/tables/*/availability").hasAnyAuthority(ADMIN, PLAYER)`.

## Ejercicio 5 – React
- El `value` de un `<select>` es siempre un **string**: guardamos `tableId` como string y lo convertimos con
  `Number(...)` al enviarlo (el test espera `{ tableId: 3, hours: 2 }` con números).
- El precio y si el botón está habilitado son **valores derivados** del estado (no necesitan `useState`).
