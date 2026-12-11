package coopetica.servicio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import coopetica.estrategia.InteresSimple;
import coopetica.excepciones.OperacionInvalidaException;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.EstadoPrestamo;
import coopetica.modelo.Prestamo;
import org.junit.Before;
import org.junit.Test;

/**
 * Pruebas de las reglas de negocio aplicadas por {@link Cooperativa}.
 *
 * @author Andres Bonilla Jimenez
 */
public class CooperativaTest {

    private Cooperativa cooperativa;

    /**
     * Prepara una cooperativa con una sucursal y un asociado.
     *
     * @throws OperacionInvalidaException si los datos de prueba no son validos
     */
    @Before
    public void preparar() throws OperacionInvalidaException {
        cooperativa = new Cooperativa();
        cooperativa.registrarSucursal("SJ", "San Jose");
        cooperativa.registrarAsociado("1-1234-0567", "Ana Mora", "A-0001", "SJ");
    }

    /** Regla 5: no se permiten dos asociados con la misma cedula. */
    @Test
    public void noPermiteCedulaDuplicada() {
        try {
            cooperativa.registrarAsociado("112340567", "Otra Persona", "A-0002", "SJ");
            fail("Debio rechazar la cedula repetida");
        } catch (OperacionInvalidaException esperada) {
            assertEquals(1, cooperativa.getAsociados().size());
        }
    }

    /**
     * La busqueda por cedula acepta la cedula con o sin guiones.
     */
    @Test
    public void buscaAsociadoPorCedula() {
        assertNotNull(cooperativa.buscarAsociadoPorCedula("112340567"));
        assertSame(cooperativa.buscarAsociadoPorCedula("112340567"),
                cooperativa.buscarAsociadoPorCedula("1-1234-0567"));
    }

    /**
     * Regla 2: un asociado solo puede tener un prestamo activo a la vez.
     * Cuando el primero se anula, puede pedir otro.
     *
     * @throws OperacionInvalidaException si una operacion valida falla
     */
    @Test
    public void soloUnPrestamoActivoALaVez() throws OperacionInvalidaException {
        Prestamo primero = cooperativa.solicitarPrestamo("112340567", 100000, 6, 12, new InteresSimple());
        try {
            cooperativa.solicitarPrestamo("112340567", 50000, 3, 12, new InteresSimple());
            fail("Debio rechazar un segundo prestamo activo");
        } catch (OperacionInvalidaException esperada) {
            assertEquals(1, cooperativa.getPrestamos().size());
        }
        cooperativa.anularPrestamo(primero.getId());
        Prestamo segundo = cooperativa.solicitarPrestamo("112340567", 50000, 3, 12, new InteresSimple());
        assertEquals(EstadoPrestamo.ACTIVO, segundo.getEstado());
    }

    /**
     * El prestamo genera una cuota por mes con fecha de vencimiento mensual,
     * y regla 3: al anularlo, sus cuotas pendientes quedan anuladas.
     *
     * @throws OperacionInvalidaException si una operacion valida falla
     */
    @Test
    public void generaCuotasYAlAnularSeAnulanLasCuotas() throws OperacionInvalidaException {
        Prestamo prestamo = cooperativa.solicitarPrestamo("112340567", 120000, 12, 12, new InteresSimple());
        assertEquals(12, prestamo.getCuotas().size());
        assertEquals(prestamo.getFechaSolicitud().plusMonths(1), prestamo.getCuotas().get(0).getFechaVencimiento());
        assertEquals(prestamo.getFechaSolicitud().plusMonths(12), prestamo.getCuotas().get(11).getFechaVencimiento());

        cooperativa.pagarCuota(prestamo.getId(), 1);
        cooperativa.anularPrestamo(prestamo.getId());

        assertEquals(EstadoCuota.PAGADA, prestamo.buscarCuota(1).getEstado());
        for (Cuota cuota : prestamo.getCuotas()) {
            if (cuota.getNumero() > 1) {
                assertEquals(EstadoCuota.ANULADA, cuota.getEstado());
            }
        }
        assertFalse(cooperativa.buscarAsociadoPorCedula("112340567").tienePrestamoActivo());
    }

    /**
     * Al pagar todas las cuotas el prestamo pasa a PAGADO y no se puede pagar dos veces una cuota.
     *
     * @throws OperacionInvalidaException si una operacion valida falla
     */
    @Test
    public void pagarTodasLasCuotasCierraElPrestamo() throws OperacionInvalidaException {
        Prestamo prestamo = cooperativa.solicitarPrestamo("112340567", 30000, 3, 0, new InteresSimple());
        cooperativa.pagarCuota(prestamo.getId(), 1);
        try {
            cooperativa.pagarCuota(prestamo.getId(), 1);
            fail("No se debe pagar dos veces la misma cuota");
        } catch (OperacionInvalidaException esperada) {
            // correcto
        }
        cooperativa.pagarCuota(prestamo.getId(), 2);
        cooperativa.pagarCuota(prestamo.getId(), 3);
        assertEquals(EstadoPrestamo.PAGADO, prestamo.getEstado());
        assertEquals(0, prestamo.getSaldoPendiente(), 0.001);
    }
}
