package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.AplicacionCafeteria;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de integración del caso de uso CU-07 (Decorator): se ejecuta de principio a fin.
 */
public class CasosDeUsoTest {

    /**
     * Crea una instancia de {@code CasosDeUsoTest}.
     */
    public CasosDeUsoTest() {
        // Sin estado inicial que configurar.
    }

    /** El catálogo contiene el caso de uso del patrón. */
    @Test
    public void elCatalogoContieneElCasoDeUso() {
        List<CasoDeUso> casos = AplicacionCafeteria.catalogoCasosDeUso();
        assertEquals(1, casos.size());
        assertEquals("Decorator", casos.get(0).obtenerPatron());
        assertEquals("CU-07 Personalizar bebidas en la barra", casos.get(0).obtenerNombre());
    }

    /** La demostración muestra las combinaciones en distinto orden con su descripción y costo. */
    @Test
    public void laDemostracionMuestraLasCombinaciones() {
        String bitacora = String.join("\n", new CasoUsoPersonalizarBebida().ejecutar());
        assertTrue(bitacora.contains("Orden 1 · avena y luego shot → Café americano + leche de avena + shot extra — $72.00 MXN"));
        assertTrue(bitacora.contains("Orden 2 · shot y luego avena → Café americano + shot extra + leche de avena — $72.00 MXN"));
        assertTrue(bitacora.contains("— $57.60 MXN"));
        assertTrue(bitacora.contains("Café americano (hora feliz -20%) + leche de avena + shot extra — $63.00 MXN"));
        assertTrue(bitacora.contains("capas: DescuentoHoraFeliz → ConShotExtra → ConLecheDeAvena → CafeAmericano"));
        assertTrue(bitacora.contains("Espresso + shot extra + shot extra + jarabe de vainilla — $78.00 MXN"));
    }
}
