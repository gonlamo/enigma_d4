# D04 — POO y Modelado de Errores

**Fecha:** 12 de Marzo
**Profesor:** Gonzalo Lavandera
**Formato:** 3 sesiones + trabajo autonomo entre sesiones y tras la ultima sesion

---

## Objetivo del dia

Corregir habitos de POO que trae la academia y elevar el nivel hacia lo que se espera en produccion. El modelado de errores no es un tema separado: es POO aplicada al contrato entre capas.

---

## Estructura del proyecto

```
src/
├── ejercicio1/          # Buenas Practicas POO
│   ├── OrderService.java     (codigo con problemas)
│   ├── BaseService.java
│   ├── Order.java
│   ├── Customer.java
│   ├── Address.java
│   └── Item.java
│
├── ejercicio2/          # Modelado de Errores
│   ├── PaymentService.java   (codigo con problemas)
│   ├── User.java
│   ├── Account.java
│   ├── Payment.java
│   └── UserRepository.java
│
└── ejercicio3/          # Ejercicio Integrador
    ├── ReservationService.java  (codigo con problemas)
    ├── AbstractService.java
    ├── Guest.java
    ├── Room.java
    ├── Hotel.java
    └── GuestRepository.java
```

---

## Ejercicio 1 — Buenas Practicas de POO

**Trabajo entre Sesion 1 y Sesion 2 (10:30 - 12:00)**

Se entrega `OrderService.java` con multiples problemas de diseno.

**Tareas:**

1. Identifica todas las violaciones de buenas practicas que encuentras. Nombralas por su concepto (Law of Demeter, encapsulacion, etc.).
2. Refactoriza al menos **dos** de ellas. Para cada cambio, escribe una linea justificando la decision.
3. Opcional: hay algun candidato a `record` en este codigo o en el dominio que representa?

**Conceptos clave:** composicion sobre herencia, encapsulacion real (Tell don't ask), inmutabilidad por defecto, Law of Demeter, cohesion de clase.

---

## Ejercicio 2 — Modelado de Errores

**Trabajo entre Sesion 2 y Sesion 3 (13:00 - 15:30)**

Se entrega `PaymentService.java` con multiples problemas de gestion de errores.

**Tareas:**

1. Disena una jerarquia de excepciones de dominio apropiada para este servicio. Dibujala como arbol de herencia.
2. Refactoriza el metodo completo eliminando: el `null` como retorno, el `catch (Exception)` generico, y las `RuntimeException` sin nombre.
3. Escribe un comentario breve (3-5 lineas) describiendo que habria pasado si este codigo llegara a produccion: que informacion perderia el equipo de operaciones, que bugs silenciosos podria generar.

**Conceptos clave:** checked vs unchecked, excepciones de dominio con nombre, no usar excepciones para flujo de control, Optional como alternativa a null.

---

## Ejercicio 3 — Ejercicio Integrador

**Trabajo tras Sesion 3 (16:30 - 18:00)**

Se entrega `ReservationService.java`, un mini-dominio de gestion de reservas que combina los problemas de los dos ejercicios anteriores.

**Tareas:**

1. **Modelado de objetos:** identifica candidatos a `record` inmutable en este dominio. Disena al menos uno completo con validaciones en el constructor.
2. **Jerarquia de excepciones:** disena la jerarquia de excepciones de dominio completa para este servicio.
3. **Refactorizacion completa:** reescribe `createReservation` aplicando todo lo trabajado durante el dia.
4. **Reflexion escrita (5-10 lineas):** describe como ha cambiado la legibilidad y el contrato del metodo entre la version original y la refactorizada.

Este ejercicio se revisara al inicio del D05 como punto de partida para conectar con TDD.

---

## Compilar

```bash
javac -d out src/ejercicio1/*.java src/ejercicio2/*.java src/ejercicio3/*.java
```
