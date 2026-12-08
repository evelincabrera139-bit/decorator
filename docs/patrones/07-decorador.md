# Decorator (Decorador)

> Patrón estructural · Caso de uso: **CU-07 Personalizar bebidas en la barra** · Paquetes: `com.thebear.cafeteria.bebidas`, `com.thebear.cafeteria.decoradores`

![Barista preparando un latte.](../infografia/fotos/decorador-barista.jpg)
*Cada extra es una capa sobre la misma bebida. Foto: Burst (StockSnap, CC0), ver [créditos](../infografia/fotos/CREDITOS.md).*

📊 **Infografía (imagen):** [`../infografia_patron.png`](../infografia_patron.png)

## 1. Definición conceptual

**Agrega responsabilidades a un objeto de forma dinámica.** Los decoradores ofrecen una alternativa flexible
a la herencia para extender la funcionalidad (GoF).

## 2. Problema en la Cafetería The Bear

Los clientes combinan extras (leche de avena, shot extra, vainilla, hora feliz) en cualquier orden y
cantidad. Con herencia haría falta una subclase por combinación: 32 solo para 2 bebidas y 4 extras, sin
poder expresar el orden ni las repeticiones.

## 3. Solución aplicada

Cada extra es un decorador que implementa `Bebida`, envuelve otra `Bebida`, delega en ella y agrega su
responsabilidad. Las capas se apilan en ejecución.

## 4. Participantes

| Rol en el patrón | Clase | Responsabilidad |
|---|---|---|
| Componente | `Bebida` | Interfaz común. |
| Componente concreto | `CafeAmericano`, `Espresso` | Bebidas base (`final`). |
| Decorador base | `DecoradorBebida` | Envuelve otra `Bebida` y delega. |
| Decoradores concretos | `ConLecheDeAvena`, `ConShotExtra`, `ConJarabeVainilla`, `DescuentoHoraFeliz` | Agregan una responsabilidad cada uno. |
| Cliente | `CasoUsoPersonalizarBebida` | Combina las capas según el pedido. |

## 5. Diagramas UML

![Diagrama de clases de Decorator](../uml/diagrama-clases.svg)

Diagrama de secuencia del caso de uso: [`../uml/diagrama-secuencia.svg`](../uml/diagrama-secuencia.svg)

Fuente editable: [`uml-fuentes/diagrama-clases.puml`](../../uml-fuentes/diagrama-clases.puml)

## 6. Fragmento clave del código

```java
Bebida avenaLuegoShot = new ConShotExtra(new ConLecheDeAvena(new CafeAmericano()));   // $72.00
Bebida descuentoAfuera = new DescuentoHoraFeliz(avenaLuegoShot);                       // $57.60
Bebida descuentoAdentro = new ConShotExtra(new ConLecheDeAvena(
        new DescuentoHoraFeliz(new CafeAmericano())));                                 // $63.00
System.out.println(InspectorCapas.describirCapas(descuentoAfuera));
// DescuentoHoraFeliz → ConShotExtra → ConLecheDeAvena → CafeAmericano
```

## 7. Ventajas

- Una clase por extra en lugar de una por combinación.
- Combinaciones en ejecución, en cualquier orden y cantidad.
- La clase base no se modifica.

## 8. Limitaciones

- Con muchas capas el flujo es difícil de seguir.
- El orden puede cambiar el resultado.
- Muchos objetos pequeños; el decorado no tiene la identidad del original.

## 9. ¿Cuándo usarlo?

Cuando necesitas agregar responsabilidades a objetos individuales en ejecución y la herencia produciría una
subclase por combinación.

## 10. Cómo comprobarlo

```bash
./scripts/compilar.sh && ./scripts/ejecutar.sh
```

Pruebas: [`src/test/java/com/thebear/cafeteria/decoradores/CriteriosAceptacionDecoradorTest.java`](../../src/test/java/com/thebear/cafeteria/decoradores/CriteriosAceptacionDecoradorTest.java)

Subclases evitadas y seguimiento del flujo: [README, secciones 3 y 4](../../README.md#3-cómo-se-evita-una-subclase-por-cada-combinación).

## 11. Infografía

![Infografía del patrón Decorator](../infografia_patron.png)

---
[← Volver al README](../../README.md)
