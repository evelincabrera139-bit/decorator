package com.thebear.cafeteria.decoradores;

import com.thebear.cafeteria.bebidas.Bebida;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * <b>Decorador base</b>: implementa la misma interfaz {@link Bebida} y <b>envuelve</b> otra bebida.
 *
 * <p>Por defecto solo <b>delega</b> en la bebida envuelta. Cada decorador concreto sobrescribe las
 * operaciones para agregar <b>una</b> responsabilidad antes o después de delegar. Como la bebida
 * envuelta puede ser a su vez un decorador, las capas se combinan en cualquier orden y cantidad.</p>
 */
public abstract class DecoradorBebida implements Bebida {

    /** Bebida envuelta: un componente concreto u otro decorador. */
    private final Bebida envuelta;

    /**
     * Envuelve una bebida.
     *
     * @param envuelta bebida a decorar; no puede ser {@code null}
     */
    protected DecoradorBebida(Bebida envuelta) {
        this.envuelta = Objects.requireNonNull(envuelta, "El decorador necesita una bebida que envolver");
    }

    /**
     * Bebida que este decorador envuelve (la siguiente capa hacia adentro).
     *
     * @return bebida envuelta
     */
    public Bebida obtenerEnvuelta() {
        return envuelta;
    }

    /**
     * Delega la descripción en la bebida envuelta.
     *
     * @return descripción de la bebida envuelta
     */
    @Override
    public String obtenerDescripcion() {
        return envuelta.obtenerDescripcion();
    }

    /**
     * Delega el costo en la bebida envuelta.
     *
     * @return costo de la bebida envuelta
     */
    @Override
    public BigDecimal calcularCosto() {
        return envuelta.calcularCosto();
    }
}
