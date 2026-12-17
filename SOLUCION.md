# ✅ Solución comentada · Simulacro #5 (Retransmisiones en directo)

## Ejercicio 1 – JPQL
```sql
SELECT DISTINCT m.broadcast FROM ChatMessage m
WHERE m.author.username = ?1 AND m.broadcast.platform IN ?2
ORDER BY m.broadcast.scheduledAt DESC
```
- Partimos de `ChatMessage`: la relación "ha escrito" está en el mensaje, no en la retransmisión.
- **`DISTINCT`** es imprescindible: player3 tiene 2 mensajes en la retransmisión 1 y sin él aparecería dos veces.
- `IN ?2` acepta directamente un parámetro `List<Platform>`.
- El comentarista (`commentator`) no interviene: por eso player1 no devuelve nada.

## Ejercicio 2 – Patrones
| Requisito | Pista en el enunciado | Patrón | Roles |
|---|---|---|---|
| A. Insignias | "miles de mensajes", "**no crear un objeto por mensaje**", datos **siempre iguales** + dato variable por parámetro | **Flyweight** | `Badge` = Flyweight · `ChatBadge` = ConcreteFlyweight · `BadgeFactory` = FlyweightFactory |
| B. Formato | "se **acumulan en cualquier orden y combinación** sin una subclase por combinación" | **Decorator** | `ChatText` = Component · `PlainText` = ConcreteComponent · `TextDecorator` = Decorator · `Bold/Shout/TimestampText` = ConcreteDecorator |
| C. Comisión | "puede cambiar **en tiempo de ejecución** sin modificar `DonationProcessor`" | **Strategy** | `CommissionPolicy` = Strategy · `No/Flat/PercentageCommission` = ConcreteStrategy · `DonationProcessor` = Context |

```text
Flyweight
  estado INTRÍNSECO (compartido, dentro del objeto): icono, etiqueta, color
  estado EXTRÍNSECO (cambia, viene de fuera):       username → render(username)
  BadgeFactory: Map<String, Badge> pool → crea la 1ª vez, reutiliza después
```
- `getCreatedBadges()` = `pool.size()`: cada factoría tiene su propio pool (por eso dos factorías no comparten instancias).
- Diferencia **Flyweight vs Singleton**: Singleton = una única instancia de una clase; Flyweight = un objeto compartido **por cada valor distinto** del estado intrínseco.

## Ejercicio 3 – Pruebas
| Implementación | Test que la detecta | Idea |
|---|---|---|
| ZeroMonthsAllowed | `zeroMonthsAreRejected` | **límite inferior** inválido |
| ThirteenMonthsAllowed | `thirteenMonthsAreRejected` | **límite superior** inválido |
| DiscountFromSevenMonths | `sixMonthsHaveTwentyPercentDiscount` | **valor límite** del descuento |
| NoStudentDiscount | `studentGetsHalfPrice` | condición 4 |
| AdditiveDiscounts | `discountsAreChained` (6 meses + estudiante: 12 € y no 9 €) | combinación de reglas |

## Ejercicio 4 – REST
- `@PostMapping("/{id}/messages")` + `@RequestBody NewMessageDTO` (record) y respuesta `ChatMessageDTO` con `201`.
- Autor: `userService.findCurrentUser()` (usa el usuario del `SecurityContext`, también con `@WithMockUser`).
- 404 con `ResourceNotFoundException`; **409 y 400 con `ResponseEntity`** (el `ExceptionHandlerController` del seed
  convierte otras excepciones en 500). Ojo al orden: `text == null` antes de `isBlank()`.
- Seguridad: `.requestMatchers(HttpMethod.POST, "/api/v1/broadcasts/*/messages").hasAnyAuthority(ADMIN, PLAYER)`.

## Ejercicio 5 – React
- Botón: `disabled={text.trim().length === 0 || text.length > 200}`.
- Tras el `201` se añade con `setMessages(prev => [...prev, created])` (sin volver a hacer el `GET`).
- La lista y el aviso "Todavía no hay mensajes" dependen de `messages.length`, así que al enviar el primero la lista aparece sola.
