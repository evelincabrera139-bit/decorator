package com.thebear.cafeteria.decoradores;

import com.thebear.cafeteria.bebidas.Bebida;
import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;

/**
 * <b>Decorador concreto</b>: agrega un shot extra de espresso.
 *
 * <p>Responsabilidad que agrega: suma " + shot extra" a la descripción y $15.00 al costo de la bebida que
 * envuelve, después de delegar en ella.</p>
 */
public class ConShotExtra extends DecoradorBebida {

    /** Cargo adicional de este extra. */
    public static final BigDecimal CARGO = Moneda.de("15.00");

    /**
     * Envuelve una bebida con este extra.
     *
     * @param envuelta bebida a decorar
     */
    public ConShotExtra(Bebida envuelta) {
        super(envuelta);
    }

    /**
     * Delega la descripción y agrega el extra.
     *
     * @return descripción de la bebida envuelta + " + shot extra"
     */
    @Override
    public String obtenerDescripcion() {
        return super.obtenerDescripcion() + " + shot extra";
    }

    /**
     * Delega el costo y suma el cargo del extra.
     *
     * @return costo de la bebida envuelta + $15.00
     */
    @Override
    public BigDecimal calcularCosto() {
        return Moneda.redondear(super.calcularCosto().add(CARGO));
    }
}
