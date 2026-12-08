package com.thebear.cafeteria.decoradores;

import com.thebear.cafeteria.bebidas.Bebida;
import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;

/**
 * <b>Decorador concreto</b>: agrega jarabe de vainilla.
 *
 * <p>Responsabilidad que agrega: suma " + jarabe de vainilla" a la descripción y $10.00 al costo de la bebida que
 * envuelve, después de delegar en ella.</p>
 */
public class ConJarabeVainilla extends DecoradorBebida {

    /** Cargo adicional de este extra. */
    public static final BigDecimal CARGO = Moneda.de("10.00");

    /**
     * Envuelve una bebida con este extra.
     *
     * @param envuelta bebida a decorar
     */
    public ConJarabeVainilla(Bebida envuelta) {
        super(envuelta);
    }

    /**
     * Delega la descripción y agrega el extra.
     *
     * @return descripción de la bebida envuelta + " + jarabe de vainilla"
     */
    @Override
    public String obtenerDescripcion() {
        return super.obtenerDescripcion() + " + jarabe de vainilla";
    }

    /**
     * Delega el costo y suma el cargo del extra.
     *
     * @return costo de la bebida envuelta + $10.00
     */
    @Override
    public BigDecimal calcularCosto() {
        return Moneda.redondear(super.calcularCosto().add(CARGO));
    }
}
