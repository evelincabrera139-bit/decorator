# ☕ Cafetería The Bear — Patrón Decorator

Caso de uso del proyecto personal **Cafetería The Bear** que aplica **Decorator** en Java: en la barra, cada
cliente personaliza su bebida (leche de avena, shot extra, jarabe de vainilla, descuento de hora feliz). Los
extras se agregan **en tiempo de ejecución** envolviendo la bebida, **sin modificar su clase** y **sin crear
una subclase por cada combinación**.

![Infografía del patrón](docs/infografia_patron.png)

## Contenido

1. [Problema y caso de uso](#1-problema-y-caso-de-uso)
2. [Patrón aplicado](#2-patrón-aplicado)
3. [Cómo se evita una subclase por cada combinación](#3-cómo-se-evita-una-subclase-por-cada-combinación)
4. [Cuándo los envoltorios dificultan seguir el flujo](#4-cuándo-los-envoltorios-dificultan-seguir-el-flujo)
5. [Demostración en ejecución](#5-demostración-en-ejecución)
6. [¿Cuándo conviene? Ventajas y limitaciones](#6-cuándo-conviene-ventajas-y-limitaciones)
7. [Estructura de carpetas](#7-estructura-de-carpetas)
8. [Requisitos](#8-requisitos)
9. [Instrucciones para ejecutar](#9-instrucciones-para-ejecutar)
10. [Pruebas](#10-pruebas)
11. [UML, infografía y flujo agéntico](#11-uml-infografía-y-flujo-agéntico)

## 1. Problema y caso de uso

**Problema.** La barra vende un **café americano** ($45) y un **espresso** ($38), y el cliente puede pedir
extras: **leche de avena** (+$12), **shot extra** (+$15), **jarabe de vainilla** (+$10) y, de 4 a 6 de la
tarde, **descuento de hora feliz** (−20 %). Los extras se combinan libremente, en cualquier orden, e incluso
se repiten (doble shot). Si cada combinación fuera una subclase (`AmericanoConAvena`,
`AmericanoConAvenaYShot`, `EspressoConShotYVainilla`…), el número de clases crecería sin control y no habría
forma de representar repeticiones ni el orden.

**Caso de uso CU-07 · Personalizar bebidas en la barra.**

| | |
|---|---|
| **Actor** | Barista |
| **Flujo principal** | 1. El barista toma la bebida base. 2. Por cada extra que pide el cliente, la envuelve con el decorador correspondiente, en el orden pedido. 3. El ticket muestra la descripción y el costo que resultan de todas las capas. |
| **Variantes** | A. Mismos dos extras en distinto orden (avena→shot / shot→avena). B. Hora feliz aplicada **después** de los extras (los descuenta) o **antes** (solo descuenta el café). C. Otra bebida base con un extra repetido. |
| **Postcondición** | Cada pedido tiene su descripción y costo correctos; las clases `CafeAmericano` y `Espresso` no cambiaron |

## 2. Patrón aplicado

**Decorator** (estructural, GoF): **agrega responsabilidades a un objeto de forma dinámica**, como alternativa
flexible a la herencia.

| Rol | Elemento | Responsabilidad |
|-----|----------|-----------------|
| Componente (interfaz común) | [`Bebida`](src/main/java/com/thebear/cafeteria/bebidas/Bebida.java) | `obtenerDescripcion()` y `calcularCosto()` |
| Componentes concretos | [`CafeAmericano`](src/main/java/com/thebear/cafeteria/bebidas/CafeAmericano.java), [`Espresso`](src/main/java/com/thebear/cafeteria/bebidas/Espresso.java) | Bebidas base; son `final` |
| Decorador base | [`DecoradorBebida`](src/main/java/com/thebear/cafeteria/decoradores/DecoradorBebida.java) | Implementa `Bebida`, **envuelve** otra `Bebida` y **delega** en ella |
| Decorador concreto | [`ConLecheDeAvena`](src/main/java/com/thebear/cafeteria/decoradores/ConLecheDeAvena.java) | Delega y agrega **+ leche de avena / +$12** |
| Decorador concreto | [`ConShotExtra`](src/main/java/com/thebear/cafeteria/decoradores/ConShotExtra.java) | Delega y agrega **+ shot extra / +$15** |
| Decorador concreto | [`ConJarabeVainilla`](src/main/java/com/thebear/cafeteria/decoradores/ConJarabeVainilla.java) | Delega y agrega **+ jarabe de vainilla / +$10** |
| Decorador concreto | [`DescuentoHoraFeliz`](src/main/java/com/thebear/cafeteria/decoradores/DescuentoHoraFeliz.java) | Delega y aplica **× 0.80** a lo que envuelve |
| Cliente | [`CasoUsoPersonalizarBebida`](src/main/java/com/thebear/cafeteria/casosdeuso/CasoUsoPersonalizarBebida.java) | Combina las capas según el pedido |
| Apoyo de depuración | [`InspectorCapas`](src/main/java/com/thebear/cafeteria/decoradores/InspectorCapas.java) | Lista las capas de una bebida decorada |

```java
public abstract class DecoradorBebida implements Bebida {        // misma interfaz que la bebida
    private final Bebida envuelta;                                // envuelve otra bebida (o decorador)

    @Override
    public BigDecimal calcularCosto() {
        return envuelta.calcularCosto();                          // delega
    }
}

public class ConShotExtra extends DecoradorBebida {
    @Override
    public BigDecimal calcularCosto() {
        return Moneda.redondear(super.calcularCosto().add(CARGO));   // delega y agrega su responsabilidad
    }
}

// El cliente combina en ejecución, en el orden que pide el cliente:
Bebida pedido = new ConShotExtra(new ConLecheDeAvena(new CafeAmericano()));   // $72.00
```

## 3. Cómo se evita una subclase por cada combinación

Con **herencia**, cada combinación de extras es una clase nueva. Con 2 bebidas base y 4 extras que se
pueden poner o no, hay 2 × 2⁴ = **32** combinaciones, es decir 32 clases, y eso sin contar el **orden** ni
las **repeticiones** (doble shot), que la herencia no puede expresar. Agregar un quinto extra duplicaría la
cantidad (64).

Con **Decorator**:

1. **Una clase por responsabilidad, no por combinación.** Cada extra es un decorador independiente: 2
   bebidas + 1 decorador base + 4 decoradores = **7 clases** cubren todas las combinaciones. Un extra nuevo
   es **una** clase más.
2. **Composición en lugar de herencia.** El decorador no hereda de `CafeAmericano`; **contiene** una
   `Bebida` (`private final Bebida envuelta`). Por eso las bebidas base pueden ser `final` y nunca cambian.
3. **Interfaz común.** Como el decorador también *es* una `Bebida`, puede envolver a otro decorador. Las
   combinaciones se arman **en ejecución** apilando capas: `new ConShotExtra(new ConShotExtra(new Espresso()))`
   es un doble shot sin ninguna clase `EspressoDobleShot`.
4. **Funciona con cualquier base.** Los mismos cuatro decoradores sirven para el americano, el espresso y
   cualquier bebida futura que implemente `Bebida`.

## 4. Cuándo los envoltorios dificultan seguir el flujo

Cada capa intercepta la llamada, delega hacia adentro y modifica el resultado al volver. Es flexible, pero
tiene costos al leer y depurar:

- **La llamada atraviesa todas las capas.** `pedido.calcularCosto()` en el código parece una sola llamada,
  pero en ejecución recorre `DescuentoHoraFeliz → ConShotExtra → ConLecheDeAvena → CafeAmericano` y regresa
  (ver el [diagrama de secuencia](docs/uml/diagrama-secuencia.svg)). En el depurador aparece una pila de
  llamadas casi idénticas.
- **El orden cambia el resultado y no se ve en el tipo.** Con los mismos tres decoradores, el descuento por
  fuera cobra **$57.60** y por dentro **$63.00**. Ambas variables son de tipo `Bebida`; para saber qué hay
  dentro hay que mirar cómo se construyó.
- **La composición puede estar lejos del uso.** Si una parte del sistema arma la bebida y otra la cobra,
  quien lee el cobro no ve las capas.
- **Identidad.** El objeto decorado no es el original: `pedido != americano`, y `instanceof CafeAmericano`
  falla sobre la bebida decorada.
- **Muchas capas pequeñas.** Con decenas de envoltorios (como en filtros web o flujos de E/S), entender quién
  agregó qué se vuelve difícil.

**Mitigación en este proyecto:** [`InspectorCapas`](src/main/java/com/thebear/cafeteria/decoradores/InspectorCapas.java)
recorre `obtenerEnvuelta()` e imprime las capas de afuera hacia adentro. La demostración lo usa en cada
pedido, y cada decorador anota en la descripción lo que agregó, así que el ticket deja ver la secuencia.

## 5. Demostración en ejecución

`./scripts/ejecutar.sh` (o **Run** en VS Code):

```text
==============================================
   CAFETERÍA THE BEAR · Patrón Decorator
==============================================

▶ CU-07 Personalizar bebidas en la barra  [Decorator]
----------------------------------------------
  Bebida base → Café americano — $45.00 MXN
  Orden 1 · avena y luego shot → Café americano + leche de avena + shot extra — $72.00 MXN
     capas: ConShotExtra → ConLecheDeAvena → CafeAmericano
  Orden 2 · shot y luego avena → Café americano + shot extra + leche de avena — $72.00 MXN
     capas: ConLecheDeAvena → ConShotExtra → CafeAmericano
     → cambia la descripción; el costo es el mismo porque ambos extras solo suman
  Hora feliz afuera (descuenta también los extras) → Café americano + leche de avena + shot extra (hora feliz -20%) — $57.60 MXN
     capas: DescuentoHoraFeliz → ConShotExtra → ConLecheDeAvena → CafeAmericano
  Hora feliz adentro (solo descuenta el café) → Café americano (hora feliz -20%) + leche de avena + shot extra — $63.00 MXN
     capas: ConShotExtra → ConLecheDeAvena → DescuentoHoraFeliz → CafeAmericano
     → mismos 3 decoradores, distinto orden: el costo pasa de $57.60 MXN a $63.00 MXN
  Otra base y decorador repetido → Espresso + shot extra + shot extra + jarabe de vainilla — $78.00 MXN
  Sin subclases: 2 bebidas base + 1 decorador base + 4 decoradores = 7 clases; con herencia harían falta 2 × 2^4 = 32 clases (una por combinación de extras, sin repetir ni ordenar)
```

| Pedido | Cálculo | Qué demuestra |
|--------|---------|---------------|
| Orden 1 y Orden 2 | 45 + 12 + 15 = **$72.00** | Dos decoradores en distinto orden: cambia la descripción, no el costo (ambos suman) |
| Hora feliz afuera | (45 + 12 + 15) × 0.80 = **$57.60** | El descuento envuelve los extras y también los descuenta |
| Hora feliz adentro | 45 × 0.80 + 12 + 15 = **$63.00** | Mismos decoradores en otro orden: **cambia el costo** |
| Espresso doble con vainilla | 38 + 15 + 15 + 10 = **$78.00** | Otra base y un decorador repetido, sin clases nuevas |

## 6. ¿Cuándo conviene? Ventajas y limitaciones

**Conviene cuando** necesitas agregar o quitar responsabilidades a objetos individuales en tiempo de
ejecución, y la herencia daría una subclase por combinación (o la clase base es `final`). En Java aparece en
`new BufferedInputStream(new FileInputStream(...))` y en `Collections.unmodifiableList(...)`.

**Ventajas:** evita la explosión de subclases; las combinaciones se arman en ejecución, en cualquier orden y
cantidad; la clase base no se modifica; cada decorador tiene una sola responsabilidad y se prueba aparte.

**Limitaciones:** el flujo es más difícil de seguir ([sección 4](#4-cuándo-los-envoltorios-dificultan-seguir-el-flujo));
el orden puede cambiar el resultado; muchos objetos pequeños; el objeto decorado no tiene la misma identidad
que el original.

## 7. Estructura de carpetas

```text
de-the-bear/
├── README.md                          ← este documento
├── pom.xml                            ← compilación opcional con Maven
├── lib/                               ← JUnit 4.13.2 y Hamcrest 1.3 (sin internet)
├── scripts/
│   ├── compilar.sh                    ← compila código y pruebas
│   ├── probar.sh                      ← ejecuta las pruebas JUnit
│   ├── ejecutar.sh                    ← ejecuta la demostración
│   ├── generar-diagramas.sh           ← exporta los UML a SVG en docs/uml/
│   └── comun.sh                       ← rutas compartidas por los scripts
├── src/
│   ├── main/java/com/thebear/cafeteria/
│   │   ├── AplicacionCafeteria.java   ← punto de entrada de la demostración
│   │   ├── casosdeuso/
│   │   │   ├── CasoDeUso.java
│   │   │   └── CasoUsoPersonalizarBebida.java     ← CU-07 (cliente)
│   │   ├── bebidas/
│   │   │   ├── Bebida.java                        ← componente (interfaz común)
│   │   │   ├── CafeAmericano.java                 ← componente concreto
│   │   │   └── Espresso.java                      ← componente concreto
│   │   ├── decoradores/
│   │   │   ├── DecoradorBebida.java               ← decorador base (envuelve y delega)
│   │   │   ├── ConLecheDeAvena.java               ← decorador concreto
│   │   │   ├── ConShotExtra.java                  ← decorador concreto
│   │   │   ├── ConJarabeVainilla.java             ← decorador concreto
│   │   │   ├── DescuentoHoraFeliz.java            ← decorador concreto
│   │   │   └── InspectorCapas.java                ← depuración: lista las capas
│   │   └── util/Moneda.java                       ← montos con BigDecimal
│   └── test/java/com/thebear/cafeteria/
│       ├── casosdeuso/CasosDeUsoTest.java
│       └── decoradores/CriteriosAceptacionDecoradorTest.java   ← criterios CA1 a CA4
├── docs/
│   ├── flujo_agentico.md              ← flujo de trabajo asistido y validación humana
│   ├── infografia_patron.png          ← infografía del patrón
│   ├── infografia/                    ← fotos, créditos y generador de la infografía
│   ├── patrones/07-decorador.md       ← guía del patrón
│   └── uml/                           ← ÚNICAMENTE SVG
│       ├── diagrama-clases.svg        ← roles del patrón
│       └── diagrama-secuencia.svg     ← CU-07
├── uml-fuentes/                       ← fuentes editables de los diagramas (.puml) y su README
└── flujo-agentico/
    ├── agentes/                       ← los 6 agentes del flujo
    ├── especificacion-casos-de-uso.md
    ├── orquestador.sh                 ← ejecuta las 7 compuertas de calidad
    └── reportes/reporte-ejecucion.md
```

## 8. Requisitos

- **JDK 17 o superior** (probado con OpenJDK 21). Comprobar con `java -version`.
- **Visual Studio Code** con la extensión *Extension Pack for Java* (Microsoft), o cualquier IDE Java.
- Opcional: **Maven 3.8+**. JUnit y Hamcrest ya vienen en `lib/`, así que los scripts no necesitan internet.
- Opcional, para editar y regenerar diagramas: **PlantUML** (o la extensión *PlantUML* de VS Code), o Graphviz + Python 3.
- Opcional, para regenerar la infografía: Python 3 con Pillow y Google Chrome o Chromium.

## 9. Instrucciones para ejecutar

### En Visual Studio Code

1. **File → Open Folder…** y elegir esta carpeta (la que contiene `pom.xml`). Esperar a que abajo diga *Java: Ready*.
2. Abrir `src/main/java/com/thebear/cafeteria/AplicacionCafeteria.java` y presionar **Run** (o **F5**).

### Con los scripts (Linux, macOS o Git Bash en Windows)

```bash
./scripts/compilar.sh
./scripts/ejecutar.sh
```

### En Windows con PowerShell

```powershell
mkdir build\clases
javac -encoding UTF-8 -d build\clases (Get-ChildItem -Recurse src\main\java\*.java).FullName
java -cp build\clases com.thebear.cafeteria.AplicacionCafeteria
```

### Con Maven

```bash
mvn -q compile exec:java
```

La salida esperada está en la [sección 5](#5-demostración-en-ejecución).

## 10. Pruebas

```bash
./scripts/compilar.sh && ./scripts/probar.sh     # o: mvn test   ·   en VS Code: 🧪 Testing → ▶ Run Tests
```

```text
=== Ejecutando pruebas JUnit ===
JUnit version 4.13.2
.............
Time: 0.05

OK (13 tests)
```

Las 11 pruebas de [`CriteriosAceptacionDecoradorTest`](src/test/java/com/thebear/cafeteria/decoradores/CriteriosAceptacionDecoradorTest.java)
cubren los criterios:

| Criterio | Pruebas |
|----------|---------|
| **CA1** · Componente concreto y decoradores comparten una interfaz común | `ca1_todosCompartenLaInterfazComun`, `ca1_unaBebidaDecoradaSeTrataComoCualquierBebida` |
| **CA2** · Cada decorador envuelve, delega y agrega una responsabilidad | `ca2_cadaDecoradorEnvuelveOtraBebida`, `ca2_cadaDecoradorDelegaEnLaBebidaEnvuelta` (con una bebida espía que cuenta las delegaciones), `ca2_cadaDecoradorAgregaSuResponsabilidad`, `ca2_laClaseBaseNoSeModificaNiSeHereda` |
| **CA3** · Dos o más decoradores en distinto orden con resultado observable | `ca3_dosDecoradoresEnDistintoOrden`, `ca3_elOrdenCambiaElCostoConElDescuento`, `ca3_cualquierParDeDecoradoresSeCombina` (las 12 parejas ordenadas), `ca3_decoradorRepetidoYOtraBase` |
| **CA4** · README sobre subclases y seguimiento del flujo | `ca4_elReadmeExplicaSubclasesYSeguimientoDelFlujo` |

Además: [`CasosDeUsoTest`](src/test/java/com/thebear/cafeteria/casosdeuso/CasosDeUsoTest.java) (2 pruebas que
verifican la salida de la demostración). El flujo completo se comprueba con `./flujo-agentico/orquestador.sh`
([reporte](flujo-agentico/reportes/reporte-ejecucion.md)).

## 11. UML, infografía y flujo agéntico

- **UML** ([`docs/uml/`](docs/uml/)): **únicamente SVG**, como pide la actividad.

  | Diagrama de clases (roles del patrón) | Diagrama de secuencia (CU-07) |
  |---|---|
  | ![Clases](docs/uml/diagrama-clases.svg) | ![Secuencia](docs/uml/diagrama-secuencia.svg) |

  Las fuentes editables (`.puml`) están en [`uml-fuentes/`](uml-fuentes/), fuera de `docs/uml/`; ahí se explica
  cómo modificarlas y volver a exportar a SVG.
- **Infografía** ([`docs/infografia_patron.png`](docs/infografia_patron.png)): definición, funcionamiento,
  combinaciones en distinto orden, cuándo usarlo, ventajas y limitaciones, con fotografías reales.
- **Flujo agéntico** ([`docs/flujo_agentico.md`](docs/flujo_agentico.md)): objetivo, entradas, pasos, agentes y
  herramientas, archivos generados y validación humana.
- **Guía del patrón**: [`docs/patrones/07-decorador.md`](docs/patrones/07-decorador.md).

---

<sub>Proyecto académico. "The Bear" es el nombre de la cafetería del proyecto personal; las fotografías
son reales, de licencia libre y se acreditan en `docs/infografia/fotos/CREDITOS.md`.</sub>
