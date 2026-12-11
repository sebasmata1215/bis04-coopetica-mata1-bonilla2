package coopetica.modelo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import coopetica.excepciones.OperacionInvalidaException;
import java.time.LocalDate;
import org.junit.Test;

/**
 * Pruebas del comportamiento polimorfico de las cuentas.
 *
 * @author Andres Bonilla Jimenez
 */
public class CuentaTest {

    private final Asociado titular = new Asociado("112340567", "A-0001", "Ana", new Sucursal("SJ", "San Jose"));

    /** La cuenta de ahorro no permite retirar mas que el saldo. */
    @Test
    public void cuentaAhorroNoPermiteSobregiro() {
        Cuenta cuenta = new CuentaAhorro("AH-0001", titular, 10000, LocalDate.now(), 4);
        try {
            cuenta.retirar(10000.5);
            fail("La cuenta de ahorro no debe permitir sobregiro");
        } catch (OperacionInvalidaException esperada) {
            assertEquals(10000, cuenta.getSaldo(), 0.001);
        }
    }

    /**
     * La misma llamada retirar() en una cuenta corriente si permite quedar en
     * negativo hasta el limite de sobregiro.
     *
     * @throws OperacionInvalidaException si el retiro dentro del limite falla
     */
    @Test
    public void cuentaCorrientePermiteSobregiroHastaElLimite() throws OperacionInvalidaException {
        Cuenta cuenta = new CuentaCorriente("CC-0001", titular, 10000, LocalDate.now(), 5000);
        cuenta.retirar(15000);
        assertEquals(-5000, cuenta.getSaldo(), 0.001);
        try {
            cuenta.retirar(1);
            fail("No debe pasar del limite de sobregiro");
        } catch (OperacionInvalidaException esperada) {
            assertEquals(-5000, cuenta.getSaldo(), 0.001);
        }
    }

    /** El interes mensual depende del tipo de cuenta. */
    @Test
    public void interesMensualPolimorfico() {
        Cuenta ahorro = new CuentaAhorro("AH-0001", titular, 120000, LocalDate.now(), 6);
        Cuenta corriente = new CuentaCorriente("CC-0001", titular, 120000, LocalDate.now(), 0);
        assertEquals(600, ahorro.calcularInteresMensual(), 0.001);
        assertEquals(0, corriente.calcularInteresMensual(), 0.001);
    }
}
