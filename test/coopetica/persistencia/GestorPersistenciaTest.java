package coopetica.persistencia;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import coopetica.estrategia.InteresSobreSaldo;
import coopetica.excepciones.OperacionInvalidaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.Prestamo;
import coopetica.servicio.Cooperativa;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Pruebas de guardar y recuperar los datos (modulo 7).
 *
 * @author Andres Bonilla Jimenez
 */
public class GestorPersistenciaTest {

    /** Carpeta temporal que JUnit borra al terminar cada prueba. */
    @Rule
    public TemporaryFolder carpetaTemporal = new TemporaryFolder();

    private GestorPersistencia gestor;
    private File carpeta;

    /**
     * Apunta el gestor a una carpeta temporal que todavia no existe.
     *
     * @throws IOException si no se puede crear la carpeta temporal
     */
    @Before
    public void preparar() throws IOException {
        carpeta = new File(carpetaTemporal.getRoot(), "datos");
        gestor = GestorPersistencia.getInstancia();
        gestor.setCarpetaDatos(carpeta);
    }

    /**
     * Al iniciar se crean la carpeta y los cinco archivos de datos.
     *
     * @throws IOException si falla la creacion
     */
    @Test
    public void inicializarCreaCarpetaYArchivos() throws IOException {
        gestor.inicializarArchivos();
        assertTrue(carpeta.isDirectory());
        assertTrue(new File(carpeta, GestorPersistencia.ARCHIVO_SUCURSALES).exists());
        assertTrue(new File(carpeta, GestorPersistencia.ARCHIVO_CUOTAS).exists());
    }

    /**
     * Lo que se guarda se recupera igual: al cerrar y volver a abrir no se pierde nada.
     *
     * @throws Exception si falla una operacion
     */
    @Test
    public void guardarYCargarConservaLosDatos() throws Exception {
        Cooperativa original = new Cooperativa();
        original.registrarSucursal("CA", "Cartago");
        original.registrarAsociado("301230456", "Luis Vega", "A-0001", "CA");
        original.depositarAporte("301230456", 25000);
        original.abrirCuentaAhorro("301230456", 1000, 4);
        original.abrirCuentaCorriente("301230456", 0, 20000);
        original.retirarDeCuenta("CC-0001", 5000);
        Prestamo p = original.solicitarPrestamo("301230456", 60000, 6, 18, new InteresSobreSaldo());
        original.pagarCuota(p.getId(), 1);

        gestor.guardar(original);
        Cooperativa recuperada = gestor.cargar();

        assertTrue(gestor.getAdvertencias().isEmpty());
        Asociado luis = recuperada.buscarAsociadoPorCedula("301230456");
        assertNotNull(luis);
        assertEquals("CA", luis.getSucursal().getCodigo());
        assertEquals(25000, luis.getSaldoAportes(), 0.001);
        assertEquals(2, luis.getCuentas().size());
        assertEquals(-5000, recuperada.buscarCuenta("CC-0001").getSaldo(), 0.001);
        Prestamo recuperado = luis.getPrestamoActivo();
        assertNotNull(recuperado);
        assertEquals(6, recuperado.getCuotas().size());
        assertEquals(EstadoCuota.PAGADA, recuperado.buscarCuota(1).getEstado());
        assertEquals(p.getSaldoPendiente(), recuperado.getSaldoPendiente(), 0.001);
    }

    /**
     * Una linea danada no impide cargar el resto; queda como advertencia.
     *
     * @throws IOException si falla la escritura del archivo de prueba
     * @throws OperacionInvalidaException no se espera
     */
    @Test
    public void lineaDanadaSeOmiteConAdvertencia() throws IOException, OperacionInvalidaException {
        gestor.inicializarArchivos();
        try (BufferedWriter w = new BufferedWriter(new FileWriter(new File(carpeta, GestorPersistencia.ARCHIVO_SUCURSALES)))) {
            w.write("SJ;San Jose\nesto-no-tiene-separador\nHE;Heredia\n");
        }
        try (BufferedWriter w = new BufferedWriter(new FileWriter(new File(carpeta, GestorPersistencia.ARCHIVO_ASOCIADOS)))) {
            w.write("112340567;A-0001;Ana;SJ;abc\n");
        }
        Cooperativa c = gestor.cargar();
        assertEquals(2, c.getSucursales().size());
        assertEquals(0, c.getAsociados().size());
        assertEquals(2, gestor.getAdvertencias().size());
    }
}
