package coopetica.modelo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.fail;

import coopetica.excepciones.OperacionInvalidaException;
import org.junit.Before;
import org.junit.Test;

/**
 * Pruebas de las reglas de aportes y de equals en {@link Asociado}.
 *
 * @author Andres Bonilla Jimenez
 */
public class AsociadoTest {

    private Asociado asociado;

    /** Crea un asociado limpio antes de cada prueba. */
    @Before
    public void preparar() {
        asociado = new Asociado("112340567", "A-0001", "Ana Mora", new Sucursal("SJ", "San Jose"));
    }

    /**
     * Regla 4: depositar un monto cero o negativo debe fallar y no cambiar el saldo.
     *
     * @throws OperacionInvalidaException si el deposito valido falla
     */
    @Test
    public void depositoDeMontoCeroONegativoSeRechaza() throws OperacionInvalidaException {
        asociado.depositarAporte(1000);
        try {
            asociado.depositarAporte(0);
            fail("Debio rechazar un deposito de 0");
        } catch (OperacionInvalidaException esperada) {
            // correcto
        }
        try {
            asociado.depositarAporte(-500);
            fail("Debio rechazar un deposito negativo");
        } catch (OperacionInvalidaException esperada) {
            // correcto
        }
        assertEquals(1000, asociado.getSaldoAportes(), 0.001);
    }

    /**
     * Un retiro no puede dejar el saldo de aportes en negativo.
     *
     * @throws OperacionInvalidaException si el deposito falla
     */
    @Test
    public void retiroMayorAlSaldoSeRechaza() throws OperacionInvalidaException {
        asociado.depositarAporte(5000);
        try {
            asociado.retirarAporte(5000.01);
            fail("Debio rechazar un retiro mayor al saldo");
        } catch (OperacionInvalidaException esperada) {
            assertEquals(5000, asociado.getSaldoAportes(), 0.001);
        }
        asociado.retirarAporte(5000);
        assertEquals(0, asociado.getSaldoAportes(), 0.001);
    }

    /** equals compara por cedula, no por nombre. */
    @Test
    public void equalsComparaPorCedula() {
        Sucursal otra = new Sucursal("CA", "Cartago");
        Asociado mismaCedula = new Asociado("112340567", "A-0099", "Otro nombre", otra);
        Asociado otraCedula = new Asociado("301230456", "A-0001", "Ana Mora", otra);
        assertEquals(asociado, mismaCedula);
        assertEquals(asociado.hashCode(), mismaCedula.hashCode());
        assertNotEquals(asociado, otraCedula);
    }
}
