# D04 — POO y Modelado de Errores

**Fecha:** 12 de Marzo  
**Profesor:** Gonzalo Lavandera  
**Formato:** 3 sesiones + trabajo autónomo entre sesiones y tras la última sesión

---

## Objetivo del día

Los estudiantes llegan con base de POO de DAM/DAW. El objetivo no es enseñar qué es una clase: es corregir los hábitos que trae la academia y elevar el nivel hacia lo que se espera en producción. Al final del día deben entender que el modelado de errores no es un tema separado, sino POO aplicada al contrato entre capas.

---

## Sesión 1 — 9:30 a 10:30 | Buenas Prácticas de POO

### Composición sobre herencia

La herencia profunda crea acoplamiento rígido. Cuando una clase hereda de otra, asume su implementación completa, no solo su contrato. La composición permite construir comportamiento combinando objetos con responsabilidades acotadas.

```java
// ❌ Herencia que acopla
class PremiumUserService extends UserService {
    @Override
    public void notifyUser(User user) {
        // cambia comportamiento base silenciosamente
    }
}

// ✅ Composición explícita
class PremiumUserService {
    private final UserService userService;
    private final NotificationStrategy notificationStrategy;

    public PremiumUserService(UserService userService, NotificationStrategy notificationStrategy) {
        this.userService = userService;
        this.notificationStrategy = notificationStrategy;
    }
}
```

### Encapsulación real — *Tell, don't ask*

Tener getters y setters en todos los campos no es encapsulación, es una clase de datos con burocracia. Encapsular significa que el objeto protege su estado y expone comportamiento, no datos.

```java
// ❌ Preguntar el estado para decidir fuera
if (order.getStatus() == Status.PENDING && order.getItems().size() > 0) {
    order.setStatus(Status.CONFIRMED);
}

// ✅ Decirle al objeto qué hacer
order.confirm(); // el objeto valida y transiciona internamente
```

### Inmutabilidad por defecto

Un objeto inmutable no puede ser modificado tras su construcción. Elimina una clase entera de bugs relacionados con estado compartido y efectos laterales inesperados. En Java moderno, los `record` son inmutables por diseño.

```java
// ✅ Record inmutable — Java 16+
public record Money(BigDecimal amount, Currency currency) {
    public Money {
        Objects.requireNonNull(amount);
        Objects.requireNonNull(currency);
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot add different currencies");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }
}
```

### Law of Demeter

Un objeto solo debería hablar con sus vecinos directos. Las cadenas de llamadas son síntoma de que el código está accediendo a la estructura interna de objetos que no le corresponden.

```java
// ❌ Cadena de dependencias expuesta
String city = order.getCustomer().getAddress().getCity();

// ✅ El dominio encapsula la navegación
String city = order.getShippingCity();
```

### Cohesión de clase

Una clase con alta cohesión tiene todos sus métodos trabajando sobre los mismos datos. Cuando una clase empieza a tener grupos de métodos que no se tocan entre sí, es señal de que hay dos clases esperando ser separadas. Esta idea conecta directamente con el SRP del día anterior.

---

### 🔨 Trabajo entre Sesión 1 y Sesión 2 (10:30 — 12:00)

Se entrega la siguiente clase con múltiples problemas de diseño:

```java
public class OrderService extends BaseService {

    public String process(Order order) {
        // Cadena de llamadas
        String city = order.getCustomer().getAddress().getCity();

        // Lógica de dominio fuera del objeto
        if (order.getStatus() == "PENDING" && order.getItems().size() > 0) {
            order.setStatus("CONFIRMED");
            order.setUpdatedAt(LocalDateTime.now());
        }

        // Herencia sin justificación
        super.logAction("order_confirmed", order.getId());

        return city;
    }

    public double calculateTotal(Order order) {
        double total = 0;
        for (Item item : order.getItems()) {
            total += item.getPrice() * item.getQuantity();
        }
        // Aplica descuento accediendo a estructura interna del cliente
        if (order.getCustomer().getMembershipLevel() == 1) {
            total = total * 0.9;
        }
        return total;
    }
}
```

**Tareas:**

1. Identifica todas las violaciones de buenas prácticas que encuentras. Nómbralas por su concepto (Law of Demeter, encapsulación, etc.).
2. Refactoriza al menos **dos** de ellas. Para cada cambio, escribe una línea justificando la decisión.
3. Opcional: ¿hay algún candidato a `record` en este código o en el dominio que representa?

---

## Sesión 2 — 12:00 a 13:00 | Modelado de Errores

### Errores vs. Excepciones — la distinción que importa

En Java, `Error` y `Exception` heredan ambos de `Throwable`, pero tienen semánticas completamente distintas.

|             | `Error`                                  | `Exception`                               |
|-------------|------------------------------------------|-------------------------------------------|
| Origen      | JVM / sistema                            | Código de aplicación                      |
| Recuperable | No                                       | Sí (en general)                           |
| Ejemplos    | `OutOfMemoryError`, `StackOverflowError` | `IOException`, `IllegalArgumentException` |
| ¿Capturar?  | Nunca                                    | Según el caso                             |

**Regla práctica:** nunca captures `Error` ni `Throwable`. Si tu aplicación llega a ese punto, lo que necesita es reiniciarse, no continuar.

### Checked vs. Unchecked — por qué el ecosistema moderno prefiere Unchecked

Las checked exceptions son un contrato explícito en la firma del método: obligan al caller a gestionarlas. En teoría suenan bien. En práctica, contaminan el stack de llamadas y empujan a los desarrolladores a suprimirlas con bloques vacíos.

```java
// ❌ Checked exception que se suprime
try {
    userRepository.findById(id);
} catch (UserNotFoundException e) {
    // TODO: gestionar esto
}

// ✅ Unchecked exception — falla en el momento correcto, visible en el stack
public User findById(UserId id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException(id));
}
```

Spring, Hibernate, y la mayoría del ecosistema Java moderno usan unchecked exceptions por este motivo.

### No usar excepciones para flujo de control

Las excepciones son para condiciones excepcionales, no para bifurcar lógica normal. Usarlas como `if/else` costoso tiene impacto en rendimiento y, sobre todo, hace el código mucho más difícil de seguir.

```java
// ❌ Excepción como control de flujo
try {
    int value = Integer.parseInt(input);
    process(value);
} catch (NumberFormatException e) {
    processAsString(input); // esto es lógica normal, no un error
}

// ✅ Validación explícita
if (isNumeric(input)) {
    process(Integer.parseInt(input));
} else {
    processAsString(input);
}
```

### Excepciones de dominio con nombre — documentación viva

Una excepción genérica (`RuntimeException("error")`) no dice nada. Una excepción con nombre de dominio documenta qué puede salir mal y dónde.

```java
// ❌ Sin información
throw new RuntimeException("error al procesar el pedido");

// ✅ Excepción de dominio
public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(OrderId orderId) {
        super("Order not found: " + orderId.value());
    }
}

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(ProductId productId, int requested, int available) {
        super(String.format("Insufficient stock for product %s: requested %d, available %d",
            productId.value(), requested, available));
    }
}
```

**Jerarquía recomendada para aplicaciones de dominio:**

```
RuntimeException
└── DomainException              ← base de todas las excepciones de dominio
    ├── NotFoundException        ← recurso no encontrado
    │   ├── UserNotFoundException
    │   └── OrderNotFoundException
    └── BusinessRuleException    ← regla de negocio violada
        └── InsufficientStockException
```

### El problema del `null` — y `Optional` como alternativa explícita

Retornar `null` es un error silencioso que se propaga. El caller no sabe si puede recibir `null` sin leer la implementación. `Optional<T>` hace el contrato explícito en la firma.

```java
// ❌ null silencioso — el caller no sabe qué puede recibir
public User findByEmail(String email) {
    return userRepository.findByEmail(email); // puede ser null
}

// ✅ Optional — contrato explícito
public Optional<User> findByEmail(String email) {
    return userRepository.findByEmail(email);
}

// En el caller, el manejo es obligatorio y explícito
userService.findByEmail(email)
    .ifPresentOrElse(
        user -> process(user),
        () -> { throw new UserNotFoundException(email); }
    );
```

**Regla:** usa `Optional` como tipo de retorno cuando la ausencia es un resultado válido y esperado. No lo uses como parámetro de método ni como campo de clase.

---

### 🔨 Trabajo entre Sesión 2 y Sesión 3 (13:00 — 15:30)

Se entrega el siguiente servicio con múltiples problemas de gestión de errores:

```java
public class PaymentService {

    public Object processPayment(String userId, double amount) {
        try {
            User user = userRepository.findByIdRaw(userId);
            if (user == null) {
                return null;
            }

            if (amount <= 0) {
                throw new RuntimeException("error");
            }

            Account account = user.getAccount();
            if (account.getBalance() < amount) {
                throw new Exception("saldo insuficiente");
            }

            account.setBalance(account.getBalance() - amount);
            return new Payment(userId, amount);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
}
```

**Tareas:**

1. Diseña una jerarquía de excepciones de dominio apropiada para este servicio. Dibújala como árbol de herencia.
2. Refactoriza el método completo eliminando: el `null` como retorno, el `catch (Exception)` genérico, y las `RuntimeException` sin nombre.
3. Escribe un comentario breve (3-5 líneas) describiendo qué habría pasado si este código llegara a producción: qué información perdería el equipo de operaciones, qué bugs silenciosos podría generar.

---

## Sesión 3 — 15:30 a 16:30 | Revisión y Conexión

### Estructura

**20 min — Revisión del ejercicio de POO**

Puesta en común de las refactorizaciones. El profesor guía la discusión con preguntas:
- ¿Qué violaciones encontraste? ¿Alguna que no habías visto antes?
- ¿Cómo justificaste cada cambio? ¿Hay decisiones en las que dudaste?
- ¿La refactorización que propones introduce algún trade-off nuevo?

El profesor señala los patrones más comunes de error y acierto observados en el grupo.

**20 min — Revisión del ejercicio de errores**

Revisión de las jerarquías de excepciones diseñadas. El profesor plantea:
- ¿Son demasiado genéricas? ¿Demasiado granulares?
- ¿El comentario de producción refleja un entendimiento real del impacto?
- ¿Qué haría un sistema de observabilidad con una excepción genérica vs. una de dominio?

**20 min — Conexión entre ambos temas**

Cierre conceptual del día: el modelado de errores **es** diseño orientado a objetos.

- Una excepción de dominio bien nombrada es una clase con responsabilidad única (SRP).
- Un método que retorna `null` está violando encapsulación: esconde al caller una decisión que le importa.
- Una jerarquía de excepciones bien diseñada es un modelo del dominio: refleja qué puede salir mal en términos de negocio, no en términos técnicos.
- La ley de Demeter y el modelado de errores comparten raíz: ambos tratan de hacer explícitos los contratos entre objetos.

---

### 🔨 Trabajo tras Sesión 3 (16:30 — 18:00)

Ejercicio integrador que combina los dos temas del día. Se entrega un mini-dominio de gestión de reservas con varios objetos mal diseñados:

```java
public class ReservationService extends AbstractService {

    public String createReservation(String guestId, String roomId, String checkIn, String checkOut) {
        Guest guest = guestRepository.getGuest(guestId);
        if (guest == null) return null;

        Room room = guest.getHotel().getRoomList().stream()
            .filter(r -> r.getId().equals(roomId))
            .findFirst()
            .orElse(null);

        if (room == null) return null;

        if (room.getStatus().equals("OCCUPIED")) {
            throw new RuntimeException("no disponible");
        }

        if (Integer.parseInt(checkOut) <= Integer.parseInt(checkIn)) {
            throw new Exception("fechas incorrectas");
        }

        room.setStatus("OCCUPIED");
        guest.setReservationCount(guest.getReservationCount() + 1);

        return "OK";
    }
}
```

**Tareas:**

1. **Modelado de objetos:** identifica qué candidatos a `record` inmutable hay en este dominio (`Guest`, `Room`, fechas…). Diseña al menos uno completo con sus validaciones en el constructor.
2. **Jerarquía de excepciones:** diseña la jerarquía de excepciones de dominio completa para este servicio. Debe cubrir todos los casos de error presentes y los que consideres que el dominio debería contemplar aunque no aparezcan en el código.
3. **Refactorización completa:** reescribe `createReservation` aplicando todo lo trabajado durante el día: elimina la herencia injustificada, las cadenas de llamadas, los `null` como retorno, las excepciones genéricas y el estado mutable innecesario.
4. **Reflexión escrita (5-10 líneas):** describe cómo ha cambiado la legibilidad y el contrato del método entre la versión original y la refactorizada. ¿Qué información tiene ahora el caller que antes no tenía?

Este ejercicio se revisará al inicio del D05 como punto de partida para conectar con TDD: un dominio bien modelado con excepciones explícitas es la base sobre la que se escriben tests que realmente aportan valor.

---

## Hilo conductor del día

> Los estudiantes entran pensando que ya saben POO porque han hecho clases y herencia. Salen entendiendo que saber POO es saber dónde poner la responsabilidad, qué exponer, qué ocultar, y qué decirle al caller cuando algo sale mal.

---

## Conexión con días anteriores y siguientes

| Día                                 | Conexión                                                                                                                                                                                                                        |
|-------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **D03 — SOLID y Clean Code**        | SRP motiva la alta cohesión. ISP y encapsulación van de la mano. Los code smells de ayer son síntomas de lo que hoy formalizamos.                                                                                               |
| **D05 — XP y TDD**                  | Un dominio bien modelado, con excepciones explícitas y objetos inmutables, es mucho más fácil de testear. Las excepciones de dominio son aserciones testables. El ejercicio integrador de hoy es el punto de partida de mañana. |
| **D09 — Value Objects y Agregados** | `Money` como `record` inmutable es el primer Value Object. La jerarquía de excepciones de dominio encaja directamente en los Agregados.                                                                                         |