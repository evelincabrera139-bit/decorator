package com.thebear.cafeteria.decoradores;

import com.thebear.cafeteria.bebidas.Bebida;
import com.thebear.cafeteria.bebidas.CafeAmericano;
import com.thebear.cafeteria.bebidas.Espresso;
import com.thebear.cafeteria.util.Moneda;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.UnaryOperator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de los <b>criterios de aceptación</b> del patrón Decorator.
 *
 * <ul>
 *   <li><b>CA1</b>: el componente concreto y los decoradores comparten una interfaz común.</li>
 *   <li><b>CA2</b>: cada decorador envuelve otro componente, delega y agrega una responsabilidad.</li>
 *   <li><b>CA3</b>: el cliente combina al menos dos decoradores en distinto orden con resultado observable.</li>
 *   <li><b>CA4</b>: el README explica cómo se evitan las subclases por combinación y cuándo los
 *       envoltorios dificultan seguir el flujo.</li>
 * </ul>
 */
public class CriteriosAceptacionDecoradorTest {

    /** Decoradores concretos del proyecto. */
    private static final List<Class<? extends DecoradorBebida>> DECORADORES = List.of(
            ConLecheDeAvena.class, ConShotExtra.class, ConJarabeVainilla.class, DescuentoHoraFeliz.class);

    /**
     * Crea la clase de pruebas.
     */
    public CriteriosAceptacionDecoradorTest() {
        // Sin estado inicial que configurar.
    }

    /**
     * Bebida de prueba que cuenta cuántas veces se le delegó cada operación.
     */
    private static final class BebidaEspia implements Bebida {

        /** Veces que se pidió la descripción. */
        private int descripciones;

        /** Veces que se pidió el costo. */
        private int costos;

        /**
         * Crea la bebida espía con los contadores en cero.
         */
        BebidaEspia() {
            // Los contadores empiezan en cero.
        }

        /**
         * Descripción fija de la bebida espía.
         *
         * @return "Base"
         */
        @Override
        public String obtenerDescripcion() {
            descripciones++;
            return "Base";
        }

        /**
         * Costo fijo de la bebida espía.
         *
         * @return $100.00
         */
        @Override
        public BigDecimal calcularCosto() {
            costos++;
            return Moneda.de("100.00");
        }
    }

    // ---------------------------------------------------------------- CA1

    /** CA1: componentes concretos, decorador base y decoradores implementan {@link Bebida}. */
    @Test
    public void ca1_todosCompartenLaInterfazComun() {
        assertTrue(Bebida.class.isInterface());
        assertTrue(Bebida.class.isAssignableFrom(CafeAmericano.class));
        assertTrue(Bebida.class.isAssignableFrom(Espresso.class));
        assertTrue(Bebida.class.isAssignableFrom(DecoradorBebida.class));
        assertTrue(Modifier.isAbstract(DecoradorBebida.class.getModifiers()));
        for (Class<? extends DecoradorBebida> decorador : DECORADORES) {
            assertTrue(decorador.getSimpleName(), Bebida.class.isAssignableFrom(decorador));
        }
    }

    /** CA1: el resultado de decorar sigue siendo una {@link Bebida}, así que se puede volver a decorar. */
    @Test
    public void ca1_unaBebidaDecoradaSeTrataComoCualquierBebida() {
        Bebida bebida = new CafeAmericano();
        bebida = new ConLecheDeAvena(bebida);
        bebida = new ConShotExtra(bebida);
        assertEquals("Café americano + leche de avena + shot extra", bebida.obtenerDescripcion());
        assertEquals(Moneda.de("72.00"), bebida.calcularCosto());
    }

    // ---------------------------------------------------------------- CA2

    /**
     * CA2: cada decorador recibe en su constructor la bebida que envuelve y no acepta {@code null}.
     *
     * @throws ReflectiveOperationException si un decorador no tiene el constructor esperado
     */
    @Test
    public void ca2_cadaDecoradorEnvuelveOtraBebida() throws ReflectiveOperationException {
        for (Class<? extends DecoradorBebida> clase : DECORADORES) {
            Bebida base = new Espresso();
            DecoradorBebida decorador = clase.getConstructor(Bebida.class).newInstance(base);
            assertSame(base, decorador.obtenerEnvuelta());
            assertThrows(Exception.class, () -> clase.getConstructor(Bebida.class).newInstance((Bebida) null));
        }
    }

    /**
     * CA2: cada decorador delega exactamente una vez en la bebida envuelta por operación.
     *
     * @throws ReflectiveOperationException si un decorador no tiene el constructor esperado
     */
    @Test
    public void ca2_cadaDecoradorDelegaEnLaBebidaEnvuelta() throws ReflectiveOperationException {
        for (Class<? extends DecoradorBebida> clase : DECORADORES) {
            BebidaEspia espia = new BebidaEspia();
            Bebida decorada = clase.getConstructor(Bebida.class).newInstance(espia);
            assertTrue(decorada.obtenerDescripcion().startsWith("Base"));
            decorada.calcularCosto();
            assertEquals(clase.getSimpleName(), 1, espia.descripciones);
            assertEquals(clase.getSimpleName(), 1, espia.costos);
        }
    }

    /** CA2: cada decorador agrega una responsabilidad definida sobre lo que devuelve la envuelta. */
    @Test
    public void ca2_cadaDecoradorAgregaSuResponsabilidad() {
        Bebida base = new BebidaEspia();
        assertEquals("Base + leche de avena", new ConLecheDeAvena(base).obtenerDescripcion());
        assertEquals(Moneda.de("112.00"), new ConLecheDeAvena(base).calcularCosto());
        assertEquals("Base + shot extra", new ConShotExtra(base).obtenerDescripcion());
        assertEquals(Moneda.de("115.00"), new ConShotExtra(base).calcularCosto());
        assertEquals("Base + jarabe de vainilla", new ConJarabeVainilla(base).obtenerDescripcion());
        assertEquals(Moneda.de("110.00"), new ConJarabeVainilla(base).calcularCosto());
        assertEquals("Base (hora feliz -20%)", new DescuentoHoraFeliz(base).obtenerDescripcion());
        assertEquals(Moneda.de("80.00"), new DescuentoHoraFeliz(base).calcularCosto());
    }

    /** CA2: la clase base no cambia ni tiene subclases: es {@code final} y se decora desde afuera. */
    @Test
    public void ca2_laClaseBaseNoSeModificaNiSeHereda() {
        assertTrue(Modifier.isFinal(CafeAmericano.class.getModifiers()));
        assertTrue(Modifier.isFinal(Espresso.class.getModifiers()));
        new ConShotExtra(new CafeAmericano()).calcularCosto();
        assertEquals(Moneda.de("45.00"), new CafeAmericano().calcularCosto());
        for (Class<? extends DecoradorBebida> clase : DECORADORES) {
            assertEquals(DecoradorBebida.class, clase.getSuperclass());
        }
    }

    // ---------------------------------------------------------------- CA3

    /** CA3: dos decoradores en distinto orden: cambia la descripción, el costo aditivo se mantiene. */
    @Test
    public void ca3_dosDecoradoresEnDistintoOrden() {
        Bebida avenaLuegoShot = new ConShotExtra(new ConLecheDeAvena(new CafeAmericano()));
        Bebida shotLuegoAvena = new ConLecheDeAvena(new ConShotExtra(new CafeAmericano()));
        assertEquals("Café americano + leche de avena + shot extra", avenaLuegoShot.obtenerDescripcion());
        assertEquals("Café americano + shot extra + leche de avena", shotLuegoAvena.obtenerDescripcion());
        assertEquals(avenaLuegoShot.calcularCosto(), shotLuegoAvena.calcularCosto());
        assertEquals(List.of("ConShotExtra", "ConLecheDeAvena", "CafeAmericano"),
                InspectorCapas.listarCapas(avenaLuegoShot));
    }

    /** CA3: con el descuento, el orden también cambia el costo observable. */
    @Test
    public void ca3_elOrdenCambiaElCostoConElDescuento() {
        Bebida afuera = new DescuentoHoraFeliz(new ConShotExtra(new ConLecheDeAvena(new CafeAmericano())));
        Bebida adentro = new ConShotExtra(new ConLecheDeAvena(new DescuentoHoraFeliz(new CafeAmericano())));
        assertEquals(Moneda.de("57.60"), afuera.calcularCosto());
        assertEquals(Moneda.de("63.00"), adentro.calcularCosto());
        assertNotEquals(afuera.obtenerDescripcion(), adentro.obtenerDescripcion());
    }

    /** CA3: todas las combinaciones de dos decoradores distintos, en ambos órdenes, funcionan. */
    @Test
    public void ca3_cualquierParDeDecoradoresSeCombina() {
        List<UnaryOperator<Bebida>> extras = List.of(ConLecheDeAvena::new, ConShotExtra::new,
                ConJarabeVainilla::new, DescuentoHoraFeliz::new);
        int combinaciones = 0;
        for (UnaryOperator<Bebida> primero : extras) {
            for (UnaryOperator<Bebida> segundo : extras) {
                if (primero == segundo) {
                    continue;
                }
                Bebida bebida = segundo.apply(primero.apply(new Espresso()));
                assertEquals(3, InspectorCapas.listarCapas(bebida).size());
                assertTrue(bebida.obtenerDescripcion().startsWith("Espresso"));
                combinaciones++;
            }
        }
        assertEquals(12, combinaciones);
    }

    /** CA3: un decorador se puede repetir y los mismos decoradores sirven para otra bebida base. */
    @Test
    public void ca3_decoradorRepetidoYOtraBase() {
        Bebida doble = new ConJarabeVainilla(new ConShotExtra(new ConShotExtra(new Espresso())));
        assertEquals("Espresso + shot extra + shot extra + jarabe de vainilla", doble.obtenerDescripcion());
        assertEquals(Moneda.de("78.00"), doble.calcularCosto());
        assertEquals("ConJarabeVainilla → ConShotExtra → ConShotExtra → Espresso", InspectorCapas.describirCapas(doble));
    }

    // ---------------------------------------------------------------- CA4

    /**
     * CA4: el README explica cómo se evitan las subclases y cuándo los envoltorios dificultan el flujo.
     *
     * @throws IOException si no se puede leer el README
     */
    @Test
    public void ca4_elReadmeExplicaSubclasesYSeguimientoDelFlujo() throws IOException {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertTrue(readme.contains("## 3. Cómo se evita una subclase por cada combinación"));
        assertTrue(readme.contains("## 4. Cuándo los envoltorios dificultan seguir el flujo"));
        assertTrue(readme.contains("InspectorCapas"));
    }
}
