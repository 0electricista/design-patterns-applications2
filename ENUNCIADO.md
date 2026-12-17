# 🧩 Simulacro Control Check 2 · #5 — Retransmisiones en directo

> Simulacro de práctica con el formato del Control Check 2 de DP1 (curso 2026/27):
> **5 ejercicios independientes de 2 puntos cada uno**. Rama del enunciado: `lote2/simulacro-5`.
> La solución está en la rama `lote2/simulacro-5-solucion` (¡no la mires hasta terminar!).

## 🧾 Enunciado

Vamos a añadir a la aplicación de ajedrez **retransmisiones en directo con chat**. Una retransmisión
(`Broadcast`) tiene un título (`name`), un comentarista (`User`), una fecha y hora programada
(`scheduledAt`), una plataforma (`Platform`: `TWITCH`, `YOUTUBE`, `KICK`) y un pico de espectadores.
Durante la retransmisión los usuarios escriben mensajes de chat (`ChatMessage`) con un texto de
**como máximo 200 caracteres** y la fecha y hora de envío.

```text
┌──────────┐ 1  commentator  0..* ┌──────────────────────────┐ 1       0..* ┌────────────────────────┐
│   User   │◄────────────────────│        Broadcast         │◄─────────────│      ChatMessage       │
├──────────┤                     ├──────────────────────────┤  broadcast   ├────────────────────────┤
│ username │◄──────────────────────────────────────────────────────────────│ text: String (≤ 200)   │
└──────────┘ 1                  │ name: String             │      0..*    │ sentAt: LocalDateTime  │
             author              │ scheduledAt: LocalDateTime│              └────────────────────────┘
                                 │ platform: Platform       │
                                 │ peakViewers: Integer     │
                                 └──────────────────────────┘
```

Las entidades ya están mapeadas y `data.sql` ya contiene los datos (sección *Simulacro CC2 #5*).
Todo el código está en el paquete `es.us.dp1.teachers.chess.broadcast`.

### Datos de prueba (resumen)

| id | Título | Comentarista | Fecha | Plataforma | Mensajes (autor) |
|---|---|---|---|---|---|
| 1 | Final Sevilla Open en directo | player1 | 2026-03-15 18:00 | TWITCH | player3 ×2, player4, player5 |
| 2 | Analisis Memorial Capablanca | player2 | 2026-09-21 20:00 | YOUTUBE | player3, player6 |
| 3 | Blitz nocturno | player1 | 2026-11-30 23:00 | TWITCH | player3, player4 |
| 4 | Clase abierta de finales | player3 | 2026-12-01 19:00 | KICK | player4 |
| 5 | Previa Gran Prix Andalucia | player2 | **2030-02-09** 18:00 | YOUTUBE | — (aún no ha empezado) |

## 🧪 Instrucciones

Cada ejercicio se corrige con pruebas automáticas. Tu nota en cada ejercicio es proporcional al
porcentaje de pruebas que pasan.

| Ejercicio | Qué se pide | Pruebas que lo corrigen |
|---|---|---|
| 1 | Consulta JPQL | `src/test/java/.../Test1.java` |
| 2 | Patrones de diseño + jpatterns | `src/test/java/.../Test2.java` |
| 3 | Pruebas unitarias | `src/test/java/.../Test3.java` (ejecuta **tus** pruebas) |
| 4 | Endpoint REST | `src/test/java/.../Test4.java` |
| 5 | Componente React | `frontend/src/broadcast/BroadcastChat.test.jsx` |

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

Modifica la consulta del método `findBroadcastsWhereUserWrote` de `BroadcastRepository`:

```java
List<Broadcast> findBroadcastsWhereUserWrote(String username, List<Platform> platforms);
```

Debe devolver las retransmisiones en cuyo chat ha escrito **al menos un mensaje** el usuario con ese
`username`, cuya plataforma **está en la lista** `platforms`, **sin repetidos** y ordenadas por
**fecha programada descendente** (la más reciente primero). Ser el comentarista no cuenta: solo los mensajes.

```text
username = player3, platforms = [TWITCH, YOUTUBE, KICK]
  mensajes de player3: 1, 1, 2, 3     ← ¡dos en la retransmisión 1!
  Resultado: [Blitz nocturno (3), Analisis Memorial Capablanca (2), Final Sevilla Open en directo (1)]
username = player3, platforms = [TWITCH]  →  [Blitz nocturno, Final Sevilla Open en directo]
```

Además, crea en `BroadcastService` el método `getBroadcastsWhereUserWrote(String username, List<Platform> platforms)`
que delegue en el repositorio.

## 🧩 Ejercicio 2 – Patrones de diseño (2 puntos)

Completa las clases de los paquetes `...broadcast.badges`, `...broadcast.format` y `...broadcast.donations`.
Para cada requisito, **elige el patrón de diseño visto en clase más adecuado**, impleméntalo y **anota
cada clase/interfaz con el rol que desempeña** usando las anotaciones de
[jpatterns](https://github.com/jexp/jpatterns/tree/master/src/test/java/org/jpatterns/gof).

**Requisito A – Insignias del chat.** Cada mensaje del chat se pinta con la insignia de su autor. En una
retransmisión con miles de mensajes **no queremos crear un objeto insignia por mensaje**: solo existen
tres tipos de insignia y sus datos (icono, etiqueta y color) son siempre los mismos; lo único que cambia
es el usuario junto al que se pintan, que se pasa como parámetro a `render(username)`.

| Tipo | Icono | Etiqueta | Color | `render("player3")` |
|---|---|---|---|---|
| `"SUBSCRIBER"` | `★` | `Suscriptor` | `gold` | `[★ Suscriptor] player3` |
| `"MODERATOR"` | `⚔` | `Moderador` | `green` | `[⚔ Moderador] player3` |
| `"VIP"` | `♦` | `VIP` | `purple` | `[♦ VIP] player3` |

`BadgeFactory.getBadge(type)` devuelve **siempre la misma instancia** para el mismo tipo, creándola la
primera vez que se pide (tipo desconocido → `IllegalArgumentException`). `getCreatedBadges()` indica
cuántas insignias ha creado esa factoría.

```text
1000 mensajes ──► getBadge("SUBSCRIBER") ┐
                  getBadge("MODERATOR")  ├──► solo 3 objetos ChatBadge en memoria
                  getBadge("VIP")        ┘
```

**Requisito B – Formato de los mensajes.** Un mensaje (`ChatText`) se puede **enriquecer con formatos
que se acumulan en cualquier orden y combinación**, sin una subclase por combinación. Todos los formatos
heredan de la clase abstracta `TextDecorator`:

| Clase | `render()` |
|---|---|
| `PlainText(text)` | el texto tal cual |
| `BoldText(t)` | `"**" + t.render() + "**"` |
| `ShoutText(t)` | `t.render()` en mayúsculas + `"!"` |
| `TimestampText(t, time)` | `"[HH:mm] " + t.render()` (p. ej. `[09:05] hola`) |

```text
new TimestampText(new BoldText(new PlainText("jaque")), 18:30)  →  "[18:30] **jaque**"
new BoldText(new TimestampText(new PlainText("jaque"), 18:30))  →  "**[18:30] jaque**"
```

**Requisito C – Comisión de las donaciones.** Los espectadores donan dinero al comentarista y la
plataforma se queda una comisión que **puede cambiar en tiempo de ejecución** (promociones, cambio de
plataforma…) **sin modificar `DonationProcessor`**, que la recibe en el constructor o con `setPolicy(...)`.

| Política | `netAmount(10)` |
|---|---|
| `NoCommission` | `10` |
| `FlatCommission(0.5)` | `9.5` (nunca menos de `0`: `netAmount(0.3)` → `0`) |
| `PercentageCommission(15)` | `8.5` |

`DonationProcessor.process(donations)` devuelve la **suma de los importes netos** de la lista.

## 🧩 Ejercicio 3 – Pruebas unitarias (2 puntos)

La interfaz `SubscriptionPriceCalculator` (paquete `...broadcast.subscription`) calcula el precio de una
suscripción a un canal:

```java
double calculate(int months, boolean student);
```

1. `months` debe estar entre **1 y 12** (ambos incluidos); si no, lanza `IllegalArgumentException`.
2. Precio base: `months × 5.0 €`.
3. Si `months` es **6 o más**, se aplica un **20 %** de descuento.
4. Si `student` es `true`, se aplica **además** un **50 %** de descuento **sobre el precio ya rebajado**
   (los descuentos se **encadenan**, no se suman).

```text
(1, false) → 5.0     (6, false) → 30 × 0.8 = 24.0     (6, true) → 30 × 0.8 × 0.5 = 12.0
```

Se proporcionan **seis implementaciones**: una correcta y cinco con errores. Completa
`SubscriptionPriceCalculatorTest` (en `src/test/java/.../broadcast/subscription`). `Test3` ejecutará tus
pruebas contra cada implementación: con la correcta **todas deben pasar** y con cada implementación
defectuosa **al menos una debe fallar**.

Usa el atributo `calculator` como sujeto bajo prueba. **No uses mocks, ni anotaciones de Spring, ni tests
parametrizados**; los métodos `@Test` no deben tener parámetros.

> 💡 Hay cuatro límites que probar (0, 13, 6 y la combinación estudiante + 6 meses). Compara `double` con
> `assertEquals(esperado, real, 0.001)`.

## 🧩 Ejercicio 4 – Endpoint REST (2 puntos)

Implementa en `ChatMessageController` un endpoint `POST` en:

```
/api/v1/broadcasts/{id}/messages
```

que reciba `{"text": "Buen final"}`, cree el mensaje con **el usuario autenticado como autor** y
`sentAt` = **ahora**, y devuelva `201 (CREATED)` con:

```json
{ "id": 100, "broadcastId": 3, "author": "player5", "text": "Buen final" }
```

Requisitos (usa `BroadcastService` y, para el autor, `UserService`):

| Situación | Código |
|---|---|
| La retransmisión no existe | `404` |
| La retransmisión **todavía no ha empezado** (`scheduledAt` posterior a ahora) | `409 (CONFLICT)` |
| `text` ausente, vacío/solo espacios o de **más de 200** caracteres | `400` (200 justos sí vale) |
| Usuario no autenticado | `401` (cualquier `ADMIN` o `PLAYER` puede escribir) |

> ⚠️ Revisa cómo trata `ExceptionHandlerController` las excepciones antes de decidir cómo devolver cada código.

## 🧩 Ejercicio 5 – Componente React (2 puntos)

Implementa `frontend/src/broadcast/BroadcastChat.jsx`. Recibe la propiedad `broadcastId`, hace un `GET`
a `/api/v1/broadcasts/{broadcastId}/messages` con `fetch` (lista de `{ id, author, text }`) y muestra:

- Una lista `<ul aria-label="messages">` con un `<li>` por mensaje con el texto `autor: texto`.
  Si no hay mensajes, en su lugar el texto `Todavía no hay mensajes`.
- Un `<textarea aria-label="new-message">` y un contador `<span aria-label="char-count">` con el texto
  `<n>/200` (caracteres escritos).
- Un botón `Enviar`, **deshabilitado** si el texto (sin espacios a los lados) está vacío o si supera 200 caracteres.
- Al pulsar `Enviar`: `POST` a la misma URL con el cuerpo `{ "text": ... }`.
  - `201`: añade el mensaje devuelto al final de la lista (**sin recargar**) y vacía el `textarea`.
  - `400`: `<div role="alert">Mensaje no válido</div>` (el texto escrito se conserva).
  - `409`: `<div role="alert">La retransmisión todavía no ha empezado</div>`.

```text
• player3: Bandera!
• player4: Increible el final de alfiles
┌──────────────────────────────┐
│ Buen final                   │   10/200   [ Enviar ]
└──────────────────────────────┘
```

---
<div align="center"><b>Diseño y Pruebas I · Simulacro del Control Check 2</b></div>
