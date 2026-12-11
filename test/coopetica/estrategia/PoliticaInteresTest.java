package coopetica.estrategia;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Test;

/**
 * Pruebas de las dos estrategias de calculo de interes.
 *
 * @author Andres Bonilla Jimenez
 */
public class PoliticaInteresTest {

    private static double sumar(List<Double> valores) {
        double total = 0;
        for (double v : valores) {
            total += v;
        }
        return total;
    }

    /** Interes simple: 100 000 al 12 % por 12 meses da 12 cuotas que suman 112 000. */
    @Test
    public void interesSimpleSumaCapitalMasInteres() {
        List<Double> cuotas = new InteresSimple().calcularCuotas(100000, 12, 12);
        assertEquals(12, cuotas.size());
        assertEquals(112000, sumar(cuotas), 0.001);
        assertEquals(9333.33, cuotas.get(0), 0.001);
    }

    /** Interes sobre saldo: las cuotas bajan y pagan menos interes que el simple. */
    @Test
    public void interesSobreSaldoEsDecreciente() {
        List<Double> cuotas = new InteresSobreSaldo().calcularCuotas(120000, 12, 12);
        assertEquals(12, cuotas.size());
        assertEquals(11200, cuotas.get(0), 0.001);
        assertEquals(10100, cuotas.get(11), 0.001);
        for (int i = 1; i < cuotas.size(); i++) {
            assertTrue(cuotas.get(i) < cuotas.get(i - 1));
        }
        double interesSobreSaldo = sumar(cuotas) - 120000;
        double interesSimple = sumar(new InteresSimple().calcularCuotas(120000, 12, 12)) - 120000;
        assertTrue(interesSobreSaldo < interesSimple);
    }

    /** El catalogo recupera cada politica por el nombre guardado en archivo. */
    @Test
    public void catalogoRecuperaPorNombre() {
        assertTrue(CatalogoPoliticas.porNombre("SIMPLE") instanceof InteresSimple);
        assertTrue(CatalogoPoliticas.porNombre("SOBRE_SALDO") instanceof InteresSobreSaldo);
    }
}
