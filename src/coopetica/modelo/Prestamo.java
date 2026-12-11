package coopetica.modelo;

import coopetica.estrategia.PoliticaInteres;
import coopetica.excepciones.OperacionInvalidaException;
import coopetica.util.Formato;
import coopetica.util.Validador;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Prestamo otorgado a un asociado.
 *
 * <p>Relaciones:</p>
 * <ul>
 *   <li><b>Composicion</b> con {@link Cuota}: el prestamo crea sus cuotas y
 *   es el unico que las modifica. Si el prestamo se anula, sus cuotas se
 *   anulan (regla 3).</li>
 *   <li><b>Dependencia</b> con {@link PoliticaInteres}: la politica se
 *   recibe como parametro solo para generar las cuotas (patron Estrategia).</li>
 *   <li><b>Asociacion</b> con {@link Asociado}: el deudor.</li>
 * </ul>
 *
 * @author Andres Bonilla Jimenez
 */
public class Prestamo implements Persistible {

    /** Plazo maximo permitido en meses (10 anios). */
    public static final int PLAZO_MAXIMO = 120;

    private final String id;
    private final Asociado asociado;
    private final double monto;
    private final int plazoMeses;
    private final double tasaAnual;
    private final String nombrePolitica;
    private final LocalDate fechaSolicitud;
    private EstadoPrestamo estado;
    private final ArrayList<Cuota> cuotas;

    /**
     * Crea un prestamo nuevo y genera automaticamente una cuota por mes
     * usando la politica de interes indicada.
     *
     * @param id identificador unico (por ejemplo P-0001)
     * @param asociado deudor
     * @param monto monto prestado
     * @param plazoMeses plazo en meses
     * @param tasaAnual tasa anual en porcentaje
     * @param politica estrategia de calculo de interes
     * @param fechaSolicitud fecha de solicitud; la cuota 1 vence un mes despues
     * @throws OperacionInvalidaException si el monto, el plazo o la tasa no son validos
     */
    public Prestamo(String id, Asociado asociado, double monto, int plazoMeses, double tasaAnual,
            PoliticaInteres politica, LocalDate fechaSolicitud) throws OperacionInvalidaException {
        Validador.validarMontoPositivo(monto);
        if (plazoMeses < 1 || plazoMeses > PLAZO_MAXIMO) {
            throw new OperacionInvalidaException("El plazo debe estar entre 1 y " + PLAZO_MAXIMO + " meses.");
        }
        Validador.validarNoNegativo(tasaAnual, "Tasa anual");
        this.id = id;
        this.asociado = asociado;
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.tasaAnual = tasaAnual;
        this.nombrePolitica = politica.getNombre();
        this.fechaSolicitud = fechaSolicitud;
        this.estado = EstadoPrestamo.ACTIVO;
        this.cuotas = new ArrayList<>();
        generarCuotas(politica);
    }

    /**
     * Reconstruye un prestamo guardado en archivo, sin generar cuotas. Las
     * cuotas se agregan despues con {@link #restaurarCuota}.
     *
     * @param id identificador
     * @param asociado deudor
     * @param monto monto prestado
     * @param plazoMeses plazo en meses
     * @param tasaAnual tasa anual en porcentaje
     * @param nombrePolitica nombre de la politica usada
     * @param fechaSolicitud fecha de solicitud
     * @param estado estado guardado
     */
    public Prestamo(String id, Asociado asociado, double monto, int plazoMeses, double tasaAnual,
            String nombrePolitica, LocalDate fechaSolicitud, EstadoPrestamo estado) {
        this.id = id;
        this.asociado = asociado;
        this.monto = monto;
        this.plazoMeses = plazoMeses;
        this.tasaAnual = tasaAnual;
        this.nombrePolitica = nombrePolitica;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = estado;
        this.cuotas = new ArrayList<>();
    }

    /**
     * Genera una cuota por mes con numero, monto y fecha de vencimiento.
     *
     * @param politica estrategia que calcula el monto de cada cuota
     */
    private void generarCuotas(PoliticaInteres politica) {
        List<Double> montos = politica.calcularCuotas(monto, plazoMeses, tasaAnual);
        for (int i = 0; i < montos.size(); i++) {
            int numero = i + 1;
            cuotas.add(new Cuota(this, numero, montos.get(i), fechaSolicitud.plusMonths(numero),
                    EstadoCuota.PENDIENTE));
        }
    }

    /**
     * Agrega una cuota leida desde archivo.
     *
     * @param numero numero de cuota
     * @param montoCuota monto de la cuota
     * @param fechaVencimiento fecha de vencimiento
     * @param estadoCuota estado guardado
     */
    public void restaurarCuota(int numero, double montoCuota, LocalDate fechaVencimiento, EstadoCuota estadoCuota) {
        cuotas.add(new Cuota(this, numero, montoCuota, fechaVencimiento, estadoCuota));
    }

    /**
     * Marca como pagada la cuota indicada. Si con esto quedan todas pagadas,
     * el prestamo pasa a estado PAGADO.
     *
     * @param numero numero de la cuota
     * @throws OperacionInvalidaException si el prestamo no esta activo, la cuota no existe o ya estaba pagada
     */
    public void pagarCuota(int numero) throws OperacionInvalidaException {
        if (estado != EstadoPrestamo.ACTIVO) {
            throw new OperacionInvalidaException("El prestamo " + id + " no esta activo (" + estado + ").");
        }
        Cuota cuota = buscarCuota(numero);
        if (cuota == null) {
            throw new OperacionInvalidaException("El prestamo " + id + " no tiene la cuota " + numero + ".");
        }
        if (cuota.estaPagada()) {
            throw new OperacionInvalidaException("La cuota " + numero + " ya estaba pagada.");
        }
        cuota.marcarPagada();
        if (getCuotasPendientes() == 0) {
            estado = EstadoPrestamo.PAGADO;
        }
    }

    /**
     * Anula el prestamo y todas sus cuotas pendientes (regla 3). Recorre las
     * cuotas con un {@link Iterator}.
     *
     * @throws OperacionInvalidaException si el prestamo no esta activo
     */
    public void anular() throws OperacionInvalidaException {
        if (estado != EstadoPrestamo.ACTIVO) {
            throw new OperacionInvalidaException("Solo se puede anular un prestamo activo.");
        }
        estado = EstadoPrestamo.ANULADO;
        Iterator<Cuota> it = cuotas.iterator();
        while (it.hasNext()) {
            it.next().anular();
        }
    }

    /**
     * Busca una cuota por su numero.
     *
     * @param numero numero de cuota
     * @return la cuota, o null si no existe
     */
    public Cuota buscarCuota(int numero) {
        for (Cuota cuota : cuotas) {
            if (cuota.getNumero() == numero) {
                return cuota;
            }
        }
        return null;
    }

    /**
     * Cuenta las cuotas que siguen pendientes.
     *
     * @return cantidad de cuotas pendientes
     */
    public int getCuotasPendientes() {
        int pendientes = 0;
        for (Cuota cuota : cuotas) {
            if (cuota.getEstado() == EstadoCuota.PENDIENTE) {
                pendientes++;
            }
        }
        return pendientes;
    }

    /**
     * Cuenta las cuotas pagadas.
     *
     * @return cantidad de cuotas pagadas
     */
    public int getCuotasPagadas() {
        int pagadas = 0;
        for (Cuota cuota : cuotas) {
            if (cuota.estaPagada()) {
                pagadas++;
            }
        }
        return pagadas;
    }

    /**
     * Suma lo que falta por pagar (cuotas pendientes).
     *
     * @return saldo pendiente
     */
    public double getSaldoPendiente() {
        double saldo = 0;
        for (Cuota cuota : cuotas) {
            if (cuota.getEstado() == EstadoCuota.PENDIENTE) {
                saldo += cuota.getMonto();
            }
        }
        return Validador.redondear(saldo);
    }

    /**
     * Suma el monto de todas las cuotas (capital mas intereses).
     *
     * @return total a pagar
     */
    public double getTotalAPagar() {
        double total = 0;
        for (Cuota cuota : cuotas) {
            total += cuota.getMonto();
        }
        return Validador.redondear(total);
    }

    /**
     * Indica si el prestamo esta activo.
     *
     * @return true si el estado es ACTIVO
     */
    public boolean estaActivo() {
        return estado == EstadoPrestamo.ACTIVO;
    }

    /**
     * Devuelve el identificador.
     *
     * @return el id
     */
    public String getId() {
        return id;
    }

    /**
     * Devuelve el deudor.
     *
     * @return el asociado
     */
    public Asociado getAsociado() {
        return asociado;
    }

    /**
     * Devuelve el monto prestado.
     *
     * @return el monto
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Devuelve el plazo en meses.
     *
     * @return el plazo
     */
    public int getPlazoMeses() {
        return plazoMeses;
    }

    /**
     * Devuelve la tasa anual en porcentaje.
     *
     * @return la tasa
     */
    public double getTasaAnual() {
        return tasaAnual;
    }

    /**
     * Devuelve el nombre de la politica de interes usada.
     *
     * @return el nombre de la politica
     */
    public String getNombrePolitica() {
        return nombrePolitica;
    }

    /**
     * Devuelve la fecha de solicitud.
     *
     * @return la fecha
     */
    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    /**
     * Devuelve el estado actual.
     *
     * @return el estado
     */
    public EstadoPrestamo getEstado() {
        return estado;
    }

    /**
     * Devuelve las cuotas en una lista de solo lectura: desde afuera se
     * pueden ver, pero no agregar ni quitar (composicion).
     *
     * @return lista no modificable de cuotas
     */
    public List<Cuota> getCuotas() {
        return Collections.unmodifiableList(cuotas);
    }

    @Override
    public String aLineaArchivo() {
        return id + ";" + asociado.getCedula() + ";" + monto + ";" + plazoMeses + ";" + tasaAnual + ";"
                + nombrePolitica + ";" + fechaSolicitud + ";" + estado.name();
    }

    @Override
    public String toString() {
        return id + " - " + asociado.getNombre() + " - " + Formato.colones(monto) + " a " + plazoMeses
                + " meses (" + estado + ")";
    }
}
