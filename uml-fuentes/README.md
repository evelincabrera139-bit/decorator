# Fuentes editables de los diagramas UML · Patrón Decorator

Por requisito de la actividad, **`docs/uml/` contiene únicamente los diagramas en formato SVG**:

| Diagrama | Tipo UML | Entregable (SVG) | Fuente editable |
|----------|----------|------------------|-----------------|
| Roles del patrón Decorator | **Clases** | [`docs/uml/diagrama-clases.svg`](../docs/uml/diagrama-clases.svg) | [`diagrama-clases.puml`](diagrama-clases.puml) |
| CU-07 Personalizar bebidas en la barra | **Secuencia** | [`docs/uml/diagrama-secuencia.svg`](../docs/uml/diagrama-secuencia.svg) | [`diagrama-secuencia.puml`](diagrama-secuencia.puml) |

Las fuentes viven aquí, en `uml-fuentes/`, para que los diagramas se puedan **editar** sin mezclar otros
formatos con los entregables.

## Cómo editar y regenerar

```bash
./scripts/generar-diagramas.sh        # escribe solo los .svg en docs/uml/
```

- **Con PlantUML instalado** (comando `plantuml`, o `PLANTUML_JAR=/ruta/plantuml.jar`), el script exporta a SVG
  directamente desde los `.puml`.
- **Sin PlantUML**, usa las fuentes equivalentes de [`exportacion/`](exportacion/): Graphviz (`.dot`) para el
  diagrama de clases y un script de Python para el de secuencia. Así se generaron los SVG incluidos, porque en
  el entorno donde se construyó el proyecto no se pudo ejecutar PlantUML. El contenido (clases, roles,
  relaciones y mensajes) es el mismo que el de los `.puml`.
- En **VS Code**, con la extensión *PlantUML* (jebbs.plantuml): abrir el `.puml` → `Alt+D` para la vista
  previa → *Export Current Diagram* → **SVG**, y guardarlo en `docs/uml/`.

## Roles del patrón en el diagrama de clases

| Estereotipo | Elemento | Rol |
|-------------|----------|-----|
| `«Componente · interfaz común»` | `Bebida` | Interfaz que comparten bebidas y decoradores |
| `«Componente concreto»` | `CafeAmericano`, `Espresso` | Bebidas base, `final` |
| `«Decorador base»` | `DecoradorBebida` | Implementa `Bebida` y **envuelve** una `Bebida` (flecha roja con rombo); delega por defecto |
| `«Decorador concreto»` | `ConLecheDeAvena`, `ConShotExtra`, `ConJarabeVainilla`, `DescuentoHoraFeliz` | Cada uno agrega una responsabilidad |
| `«Cliente»` | `CasoUsoPersonalizarBebida` | Combina las capas |
| `«Depuración»` | `InspectorCapas` | Recorre `obtenerEnvuelta()` para mostrar las capas |

La flecha «envuelve 1» que sale del decorador y vuelve a `Bebida` es la clave del patrón: como lo envuelto es
una `Bebida`, puede ser otro decorador.

## Diagrama de secuencia

Muestra cómo el cliente apila tres capas sobre el americano y cómo una sola llamada a `calcularCosto()` viaja
de la capa externa hasta el café (delegación) y regresa sumando $12 y $15 y aplicando × 0.80 (resultado
$57.60). Una nota compara con el orden en que el descuento queda por dentro ($63.00).
