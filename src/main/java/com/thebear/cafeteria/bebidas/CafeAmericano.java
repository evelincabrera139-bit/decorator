package com.thebear.cafeteria.bebidas;

import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;

/**
 * <b>Componente concreto</b>: el café americano de la casa, sin personalizar.
 *
 * <p>Es {@code final}: las personalizaciones <b>no</b> se agregan creando subclases
 * ({@code AmericanoConLeche}, {@code AmericanoConLecheYShot}…), sino envolviéndolo en decoradores.</p>
 */
public final class CafeAmericano implements Bebida {

    /** Precio del americano sin extras. */
    public static final BigDecimal PRECIO = Moneda.de("45.00");

    /**
     * Crea un café americano.
     */
    public CafeAmericano() {
        // Sin configuración: la receta base es fija.
    }

    /**
     * Descripción de la bebida base.
     *
     * @return "Café americano"
     */
    @Override
    public String obtenerDescripcion() {
        return "Café americano";
    }

    /**
     * Costo de la bebida base.
     *
     * @return $45.00
     */
    @Override
    public BigDecimal calcularCosto() {
        return PRECIO;
    }
}
