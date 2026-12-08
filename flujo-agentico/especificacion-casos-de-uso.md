# Especificación del caso de uso — Cafetería The Bear · Decorator

> **Entregable del agente:** Analista de dominio · **Entrada del flujo agéntico**
> Este documento es lo primero que se escribe; todos los demás agentes trabajan a partir de él.

## 1. Contexto del negocio

**Cafetería The Bear** es una cafetería de especialidad con barra de café, cocina de sándwiches
y panadería propia. En la barra, cada cliente personaliza su bebida con extras que se combinan libremente.
El sistema modela la operación diaria para poner en práctica el patrón estructural **Decorator** (GoF).

### Actores

| Actor | Descripción |
|-------|-------------|
| Barista | Prepara la bebida y agrega los extras que pide el cliente. |
| Cliente de la barra | Elige la bebida base y sus extras. |

## 2. Caso de uso

### CU-07 · Personalizar bebidas en la barra — **Decorator**
- **Problema:** con 2 bebidas base y 4 extras combinables, la herencia exigiría 32 subclases, sin poder expresar el orden ni las repeticiones.
- **Flujo principal:** 1) El barista toma la bebida base. 2) Por cada extra pedido, la envuelve con su decorador, en el orden pedido. 3) El ticket muestra la descripción y el costo resultantes.
- **Variantes:** A) avena→shot y shot→avena (cambia la descripción, no el costo); B) hora feliz por fuera o por dentro de los extras (cambia el costo); C) espresso con doble shot y vainilla.
- **Reglas de negocio:** americano $45, espresso $38; leche de avena +$12, shot extra +$15, jarabe de vainilla +$10; hora feliz −20 % sobre lo que envuelve.
- **Resultado esperado:** $72.00 en ambos órdenes de avena y shot; $57.60 con el descuento por fuera y $63.00 por dentro; espresso doble con vainilla $78.00.
- **Criterios de aceptación:** (CA1) el componente concreto y los decoradores comparten una interfaz común; (CA2) cada decorador envuelve otro componente, delega su operación y agrega una responsabilidad definida; (CA3) el cliente combina al menos dos decoradores en distinto orden y muestra un resultado observable; (CA4) el README explica cómo se evitan las subclases por combinación y cuándo los envoltorios dificultan seguir el flujo.

## 3. Requisitos no funcionales

1. Java 17 o superior, sin dependencias de producción (solo JUnit 4 para pruebas).
2. Todos los identificadores, textos y comentarios **en español**.
3. Cada clase, método y atributo con comentario Javadoc (verificado con `-Xdoclint:all`).
4. Compilación sin advertencias (`-Xlint:all -Werror`).
5. UML entregado **únicamente en SVG** dentro de `docs/uml/`.
