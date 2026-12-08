package com.thebear.cafeteria.bebidas;

import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;

/**
 * <b>Componente concreto</b>: espresso sencillo de la casa.
 *
 * <p>Existe para mostrar que los mismos decoradores sirven para <b>cualquier</b> bebida: no hace
 * falta una familia de subclases por cada bebida base.</p>
 */
public final class Espresso implements Bebida {

    /** Precio del espresso sin extras. */
    public static final BigDecimal PRECIO = Moneda.de("38.00");

    /**
     * Crea un espresso.
     */
    public Espresso() {
        // Sin configuración: la receta base es fija.
    }

    /**
     * Descripción de la bebida base.
     *
     * @return "Espresso"
     */
    @Override
    public String obtenerDescripcion() {
        return "Espresso";
    }

    /**
     * Costo de la bebida base.
     *
     * @return $38.00
     */
    @Override
    public BigDecimal calcularCosto() {
        return PRECIO;
    }
}
