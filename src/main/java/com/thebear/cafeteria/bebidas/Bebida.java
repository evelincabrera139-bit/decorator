package com.thebear.cafeteria.bebidas;

import java.math.BigDecimal;

/**
 * <b>Componente (interfaz común)</b> del patrón Decorator: toda bebida de la barra, simple o
 * personalizada, se describe y se cobra igual.
 *
 * <p>La implementan tanto los componentes concretos ({@link CafeAmericano}, {@link Espresso}) como
 * todos los decoradores. Por eso el cliente puede envolver una bebida tantas veces como quiera y
 * seguir tratándola como una {@code Bebida}.</p>
 */
public interface Bebida {

    /**
     * Descripción de la bebida tal como aparece en el ticket.
     *
     * @return por ejemplo "Café americano + leche de avena"
     */
    String obtenerDescripcion();

    /**
     * Costo de la bebida, con dos decimales.
     *
     * @return costo en pesos mexicanos
     */
    BigDecimal calcularCosto();
}
