package com.thebear.cafeteria.casosdeuso;

import com.thebear.cafeteria.bebidas.Bebida;
import com.thebear.cafeteria.bebidas.CafeAmericano;
import com.thebear.cafeteria.bebidas.Espresso;
import com.thebear.cafeteria.decoradores.ConJarabeVainilla;
import com.thebear.cafeteria.decoradores.ConLecheDeAvena;
import com.thebear.cafeteria.decoradores.ConShotExtra;
import com.thebear.cafeteria.decoradores.DescuentoHoraFeliz;
import com.thebear.cafeteria.decoradores.InspectorCapas;
import com.thebear.cafeteria.util.Moneda;

import java.util.ArrayList;
import java.util.List;

/**
 * Caso de uso <b>CU-07 · Personalizar bebidas en la barra</b> (patrón <b>Decorator</b>).
 *
 * <p>Es el <b>cliente</b>: arma cada pedido envolviendo una bebida base con los extras que pide el
 * cliente, en el orden en que los pide, y muestra la descripción, el costo y las capas resultantes.
 * Combina los mismos decoradores en distinto orden para que se vea qué cambia y qué no.</p>
 */
public class CasoUsoPersonalizarBebida implements CasoDeUso {

    /**
     * Crea el caso de uso.
     */
    public CasoUsoPersonalizarBebida() {
        // Sin estado: cada ejecución arma sus propios pedidos.
    }

    /**
     * Nombre del caso de uso.
     *
     * @return "CU-07 Personalizar bebidas en la barra"
     */
    @Override
    public String obtenerNombre() {
        return "CU-07 Personalizar bebidas en la barra";
    }

    /**
     * Patrón que pone en práctica.
     *
     * @return "Decorator"
     */
    @Override
    public String obtenerPatron() {
        return "Decorator";
    }

    /**
     * Arma los pedidos y devuelve la bitácora.
     *
     * @return bitácora de la ejecución
     */
    @Override
    public List<String> ejecutar() {
        List<String> bitacora = new ArrayList<>();

        Bebida base = new CafeAmericano();
        bitacora.add("Bebida base → " + ticket(base));

        // Mismos dos decoradores, en distinto orden.
        Bebida avenaLuegoShot = new ConShotExtra(new ConLecheDeAvena(new CafeAmericano()));
        Bebida shotLuegoAvena = new ConLecheDeAvena(new ConShotExtra(new CafeAmericano()));
        bitacora.add("Orden 1 · avena y luego shot → " + ticket(avenaLuegoShot));
        bitacora.add("   capas: " + InspectorCapas.describirCapas(avenaLuegoShot));
        bitacora.add("Orden 2 · shot y luego avena → " + ticket(shotLuegoAvena));
        bitacora.add("   capas: " + InspectorCapas.describirCapas(shotLuegoAvena));
        bitacora.add("   → cambia la descripción; el costo es el mismo porque ambos extras solo suman");

        // Con un decorador que depende de lo que envuelve, el orden cambia el costo.
        Bebida descuentoAfuera = new DescuentoHoraFeliz(new ConShotExtra(new ConLecheDeAvena(new CafeAmericano())));
        Bebida descuentoAdentro = new ConShotExtra(new ConLecheDeAvena(new DescuentoHoraFeliz(new CafeAmericano())));
        bitacora.add("Hora feliz afuera (descuenta también los extras) → " + ticket(descuentoAfuera));
        bitacora.add("   capas: " + InspectorCapas.describirCapas(descuentoAfuera));
        bitacora.add("Hora feliz adentro (solo descuenta el café) → " + ticket(descuentoAdentro));
        bitacora.add("   capas: " + InspectorCapas.describirCapas(descuentoAdentro));
        bitacora.add("   → mismos 3 decoradores, distinto orden: el costo pasa de "
                + Moneda.formatear(descuentoAfuera.calcularCosto()) + " a "
                + Moneda.formatear(descuentoAdentro.calcularCosto()));

        // Los mismos decoradores sirven para otra bebida base y se pueden repetir.
        Bebida espressoDoble = new ConJarabeVainilla(new ConShotExtra(new ConShotExtra(new Espresso())));
        bitacora.add("Otra base y decorador repetido → " + ticket(espressoDoble));
        bitacora.add("Sin subclases: 2 bebidas base + 1 decorador base + 4 decoradores = 7 clases; con herencia "
                + "harían falta 2 × 2^4 = 32 clases (una por combinación de extras, sin repetir ni ordenar)");
        return bitacora;
    }

    /**
     * Línea de ticket de una bebida.
     *
     * @param bebida bebida decorada o no
     * @return "descripción — costo"
     */
    private static String ticket(Bebida bebida) {
        return bebida.obtenerDescripcion() + " — " + Moneda.formatear(bebida.calcularCosto());
    }
}
