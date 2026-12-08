package com.thebear.cafeteria.decoradores;

import com.thebear.cafeteria.bebidas.Bebida;
import com.thebear.cafeteria.util.Moneda;

import java.math.BigDecimal;

/**
 * <b>Decorador concreto</b>: descuento de la hora feliz (de 4 a 6 de la tarde).
 *
 * <p>Responsabilidad que agrega: aplica <b>20 % de descuento sobre lo que envuelve</b> y lo anota
 * en la descripción. Como el porcentaje se calcula sobre la bebida envuelta, <b>el orden importa</b>:
 * si envuelve los extras, también los descuenta; si los extras se agregan después, se cobran
 * completos.</p>
 */
public class DescuentoHoraFeliz extends DecoradorBebida {

    /** Factor que se cobra: 80 % del costo envuelto. */
    public static final BigDecimal FACTOR = new BigDecimal("0.80");

    /**
     * Envuelve una bebida con el descuento.
     *
     * @param envuelta bebida a decorar
     */
    public DescuentoHoraFeliz(Bebida envuelta) {
        super(envuelta);
    }

    /**
     * Delega la descripción y anota el descuento.
     *
     * @return descripción de la bebida envuelta + " (hora feliz -20%)"
     */
    @Override
    public String obtenerDescripcion() {
        return super.obtenerDescripcion() + " (hora feliz -20%)";
    }

    /**
     * Delega el costo y aplica el descuento sobre él.
     *
     * @return 80 % del costo de la bebida envuelta
     */
    @Override
    public BigDecimal calcularCosto() {
        return Moneda.redondear(super.calcularCosto().multiply(FACTOR));
    }
}
