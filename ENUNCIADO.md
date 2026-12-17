# 🧩 Simulacro Control Check 2 · #7 — Reservas de mesas del club

> Simulacro de práctica con el formato del Control Check 2 de DP1 (curso 2026/27):
> **5 ejercicios independientes de 2 puntos cada uno**. Rama del enunciado: `lote2/simulacro-7`.
> La solución está en la rama `lote2/simulacro-7-solucion` (¡no la mires hasta terminar!).

## 🧾 Enunciado

El club quiere que los jugadores puedan **reservar mesas de juego por horas**. Una mesa (`GameTable`)
tiene un código (`M1`, `T1`…), un tipo (`TableType`: `STANDARD`, `TOURNAMENT`, `VIP`) y una tarifa por
hora. Una reserva (`Booking`) guarda la mesa, el jugador, el día, la hora de inicio, el número de horas y
su estado (`BookingStatus`: `CONFIRMED`, `CANCELLED`). Una reserva que empieza a las 17 y dura 3 horas
ocupa las **franjas** 17, 18 y 19 (cada franja `h` va de `h:00` a `h+1:00`). El club abre de 9:00 a 23:00.

```text
┌────────────────────────┐ 1          0..* ┌────────────────────────────┐ 0..*      1 ┌──────────┐
│       GameTable        │◄────────────────│          Booking           │────────────►│   User   │
├────────────────────────┤      table      ├────────────────────────────┤   player    ├──────────┤
│ code: String           │                 │ bookingDate: LocalDate     │             │ username │
│ tableType: TableType   │                 │ startHour: Integer         │             └──────────┘
│ hourlyRate: Double     │                 │ hours: Integer             │
└────────────────────────┘                 │ status: BookingStatus      │
                                           └────────────────────────────┘
```

Las entidades ya están mapeadas y `data.sql` ya contiene los datos (sección *Simulacro CC2 #7*).
Todo el código está en el paquete `es.us.dp1.teachers.chess.booking`.

### Datos de prueba (resumen)

| id | Mesa | Jugador | Día | Inicio | Horas | Franjas | Estado |
|---|---|---|---|---|---|---|---|
| 1 | M1 | player1 | 2026-12-01 | 10 | 2 | 10, 11 | CONFIRMED |
| 2 | M1 | player2 | 2026-12-01 | 17 | 3 | 17, 18, 19 | CONFIRMED |
| 3 | M1 | player3 | 2026-12-10 | 18 | 2 | 18, 19 | **CANCELLED** |
| 4 | M2 | player3 | 2026-12-02 | 19 | 1 | 19 | CONFIRMED |
| 5 | T1 | player4 | 2026-12-05 | 16 | 3 | 16, 17, 18 | CONFIRMED |
| 6 | T1 | player1 | 2026-12-06 | 16 | 3 | 16, 17, 18 | CONFIRMED |
| 7 | V1 | player5 | 2026-12-12 | 20 | 2 | 20, 21 | CONFIRMED |
| 8 | V1 | player2 | 2026-12-20 | 10 | 3 | 10, 11, 12 | CONFIRMED |
| 9 | V1 | player3 | 2026-12-20 | 18 | 2 | 18, 19 | CONFIRMED |
| 10 | M2 | player4 | **2026-11-20** | 12 | 3 | 12, 13, 14 | CONFIRMED |

Mesas: `M1`, `M2`, `M3` (STANDARD, 4 €/h), `T1` (TOURNAMENT, 6 €/h), `V1` (VIP, 10 €/h). `M3` no tiene reservas.

## 🧪 Instrucciones

Cada ejercicio se corrige con pruebas automáticas. Tu nota en cada ejercicio es proporcional al
porcentaje de pruebas que pasan.

| Ejercicio | Qué se pide | Pruebas que lo corrigen |
|---|---|---|
| 1 | Consulta JPQL | `src/test/java/.../Test1.java` |
| 2 | Patrones de diseño + jpatterns | `src/test/java/.../Test2.java` |
| 3 | Pruebas unitarias | `src/test/java/.../Test3.java` (ejecuta **tus** pruebas) |
| 4 | Endpoint REST | `src/test/java/.../Test4.java` |
| 5 | Componente React | `frontend/src/booking/TableBooking.test.jsx` |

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

Modifica la consulta del método `findBusyTables` de `GameTableRepository`:

```java
List<GameTable> findBusyTables(LocalDate from, LocalDate to, Long minHours);
```

Debe devolver las mesas cuya **suma de horas reservadas** en reservas **`CONFIRMED`** con día entre
`from` y `to` (**ambos incluidos**) es **mayor o igual** que `minHours`, ordenadas por esa **suma de
horas descendente**. Las mesas sin reservas en el rango no aparecen.

```text
from = 2026-12-01, to = 2026-12-31
  V1 → 2 + 3 + 2 = 7 h     T1 → 3 + 3 = 6 h     M1 → 2 + 3 = 5 h (la 3 está cancelada)
  M2 → 1 h (la 10 es de noviembre)
minHours = 3 → [V1, T1, M1]
```

Además, crea en `BookingService` el método `getBusyTables(LocalDate from, LocalDate to, Long minHours)`
que delegue en el repositorio.

## 🧩 Ejercicio 2 – Patrones de diseño (2 puntos)

Completa las clases de los paquetes `...booking.agenda` y `...booking.pricing`. Para cada requisito,
**elige el patrón de diseño visto en clase más adecuado**, impleméntalo y **anota cada clase/interfaz con
el rol que desempeña** usando las anotaciones de
[jpatterns](https://github.com/jexp/jpatterns/tree/master/src/test/java/org/jpatterns/gof).

**Requisito A – Recepción con deshacer.** El recepcionista ocupa y libera franjas en la `ClubAgenda`
(**ya implementada**) mediante operaciones `BookSlotCommand(agenda, table, hour)` y
`FreeSlotCommand(agenda, table, hour)`. Las operaciones no se lanzan directamente, sino a través de
`ReceptionDesk.run(...)`, que guarda el historial y permite **deshacer la última** (`undoLast()`), en
orden inverso. `getHistorySize()` dice cuántas operaciones se pueden deshacer.

```text
run(Book M1@18)  run(Book M1@19)  run(Free M1@18)    ocupadas: {M1@19}
undoLast()  → ocupadas: {M1@18, M1@19}
undoLast()  → ocupadas: {M1@18}
undoLast()  → ocupadas: {}
```

⚠️ `ClubAgenda.book` y `free` devuelven `false` si no cambiaron nada. Deshacer una operación que **no
cambió nada** (ocupar una franja ya ocupada, o liberar una ya libre) **no debe tocar la agenda**.
Deshacer sin historial no debe lanzar errores.

**Requisito B – Tarifas.** El precio de una reserva depende de la tarifa vigente, que el club **cambia en
tiempo de ejecución** (horas valle, socios…) **sin modificar `BookingPriceCalculator`**, que la recibe en
el constructor o con `setPolicy(...)`. `total(rate, hours)` = precio según la tarifa **+ 1 €** de gestión.

| Tarifa | `price(10, 3)` |
|---|---|
| `RegularPricing` | `30` (tarifa × horas) |
| `HappyHourPricing` | `21` (30 % de descuento) |
| `MemberPricing` | `20` (**la primera hora es gratis**; con 1 hora → `0`) |

## 🧩 Ejercicio 3 – Pruebas unitarias (2 puntos)

La interfaz `BookingValidator` (paquete `...booking.validation`) valida una reserva nueva:

```java
void validate(int startHour, int hours, int hoursAlreadyBookedToday) throws InvalidBookingException;
```

Debe lanzar `InvalidBookingException` si se cumple **alguna** de estas condiciones, y nada en otro caso:
1. `startHour` no está entre **9 y 21** (ambos incluidos).
2. `hours` no está entre **1 y 3** (ambos incluidos).
3. La reserva termina después del cierre: `startHour + hours > 23`.
4. El jugador supera **4 horas** ese día: `hoursAlreadyBookedToday + hours > 4` (4 justas sí vale).

Se proporcionan **seis implementaciones**: una correcta y cinco con errores. Completa
`BookingValidatorTest` (en `src/test/java/.../booking/validation`). `Test3` ejecutará tus pruebas contra
cada implementación: con la correcta **todas deben pasar** y con cada implementación defectuosa **al
menos una debe fallar**.

Usa el atributo `validator` como sujeto bajo prueba. **No uses mocks, ni anotaciones de Spring, ni tests
parametrizados**; los métodos `@Test` no deben tener parámetros.

> 💡 Ojo: para probar la condición 3 necesitas un caso que **cumpla** las condiciones 1 y 2 (si no, no
> sabes qué condición ha hecho saltar la excepción).

## 🧩 Ejercicio 4 – Endpoint REST (2 puntos)

Implementa en `GameTableController` un endpoint `GET` en:

```
/api/v1/tables/{id}/availability?date=2026-12-20
```

que devuelva las **franjas libres** (de 9 a 22) de la mesa ese día, teniendo en cuenta solo las reservas
`CONFIRMED` (usa `BookingService.findConfirmedBookings`). Ejemplo para la mesa 4 (`V1`):

```json
{ "table": "V1", "date": "2026-12-20", "freeHours": [9, 13, 14, 15, 16, 17, 20, 21, 22] }
```

Requisitos:
- Accesible para usuarios `ADMIN` o `PLAYER`; un usuario no autenticado recibe `401`.
- La mesa no existe → `404`.
- Falta el parámetro `date` → `400`.

> ⚠️ Revisa cómo trata `ExceptionHandlerController` las excepciones: ¿qué código devolvería Spring si el
> parámetro obligatorio no llega?

## 🧩 Ejercicio 5 – Componente React (2 puntos)

Implementa `frontend/src/booking/TableBooking.jsx` (sin propiedades). Hace un `GET` a `/api/v1/tables`
con `fetch` (lista de `{ id, code, tableType, hourlyRate }`) y muestra un formulario de reserva:

- Un `<select aria-label="table">` con una opción por mesa: valor = `id`, texto = `CODE (TIPO)`
  (p. ej. `M1 (STANDARD)`). Seleccionada por defecto la primera.
- Un `<input type="number" aria-label="hours">` con valor inicial `1`.
- Un párrafo `Precio: <tarifa × horas con 2 decimales> €` que se actualiza al cambiar mesa u horas.
- Un botón `Reservar`, **deshabilitado** si las horas no están entre 1 y 3.
- Al pulsar `Reservar`: `POST` a `/api/v1/bookings` con `{ "tableId": <número>, "hours": <número> }`.
  - `201`: el texto `Reserva confirmada (id <id devuelto>)`.
  - Otro código: `<div role="alert">No se pudo reservar</div>`.

```text
Mesa:  [ V1 (VIP) ▾ ]
Horas: [ 3 ]
Precio: 31.50 €
[ Reservar ]
```

---
<div align="center"><b>Diseño y Pruebas I · Simulacro del Control Check 2</b></div>
