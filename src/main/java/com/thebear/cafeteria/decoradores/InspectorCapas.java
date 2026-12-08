package com.thebear.cafeteria.decoradores;

import com.thebear.cafeteria.bebidas.Bebida;

import java.util.ArrayList;
import java.util.List;

/**
 * Herramienta de depuración: recorre las capas de una bebida decorada, de afuera hacia adentro.
 *
 * <p>Existe porque con varios envoltorios <b>el flujo deja de verse en el código</b>: una llamada a
 * {@code calcularCosto()} atraviesa todas las capas. Este inspector las hace visibles, por ejemplo
 * {@code DescuentoHoraFeliz → ConShotExtra → ConLecheDeAvena → CafeAmericano}.</p>
 */
public final class InspectorCapas {

    /** Clase utilitaria: no se instancia. */
    private InspectorCapas() {
        throw new AssertionError("Clase utilitaria");
    }

    /**
     * Nombres de las clases de cada capa, desde la más externa hasta el componente concreto.
     *
     * @param bebida bebida, decorada o no
     * @return lista de nombres simples de clase
     */
    public static List<String> listarCapas(Bebida bebida) {
        List<String> capas = new ArrayList<>();
        Bebida actual = bebida;
        while (actual instanceof DecoradorBebida decorador) {
            capas.add(decorador.getClass().getSimpleName());
            actual = decorador.obtenerEnvuelta();
        }
        capas.add(actual.getClass().getSimpleName());
        return capas;
    }

    /**
     * Las capas unidas con flechas, listas para imprimir.
     *
     * @param bebida bebida, decorada o no
     * @return por ejemplo "ConShotExtra → ConLecheDeAvena → CafeAmericano"
     */
    public static String describirCapas(Bebida bebida) {
        return String.join(" → ", listarCapas(bebida));
    }
}
