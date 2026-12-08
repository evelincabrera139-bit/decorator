package com.thebear.cafeteria.decoradores;

import com.thebear.cafeteria.bebidas.Bebida;
import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;

/**
 * <b>Decorador concreto</b>: cambia la leche por leche de avena.
 *
 * <p>Responsabilidad que agrega: suma " + leche de avena" a la descripción y $12.00 al costo de la bebida que
 * envuelve, después de delegar en ella.</p>
 */
public class ConLecheDeAvena extends DecoradorBebida {

    /** Cargo adicional de este extra. */
    public static final BigDecimal CARGO = Moneda.de("12.00");

    /**
     * Envuelve una bebida con este extra.
     *
     * @param envuelta bebida a decorar
     */
    public ConLecheDeAvena(Bebida envuelta) {
        super(envuelta);
    }

    /**
     * Delega la descripción y agrega el extra.
     *
     * @return descripción de la bebida envuelta + " + leche de avena"
     */
    @Override
    public String obtenerDescripcion() {
        return super.obtenerDescripcion() + " + leche de avena";
    }

    /**
     * Delega el costo y suma el cargo del extra.
     *
     * @return costo de la bebida envuelta + $12.00
     */
    @Override
    public BigDecimal calcularCosto() {
        return Moneda.redondear(super.calcularCosto().add(CARGO));
    }
}
