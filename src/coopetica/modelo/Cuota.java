package coopetica.modelo;

import coopetica.util.Formato;
import java.time.LocalDate;

/**
 * Cuota mensual de un prestamo.
 *
 * <p>Relacion con {@link Prestamo}: <b>composicion</b>. Una cuota no existe
 * fuera de su prestamo (regla 3): el constructor y los metodos que cambian
 * el estado no son publicos, solo el {@link Prestamo} (mismo paquete) puede
 * crear cuotas, pagarlas o anularlas.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public class Cuota implements Persistible {

    private final Prestamo prestamo;
    private final int numero;
    private final double monto;
    private final LocalDate fechaVencimiento;
    private EstadoCuota estado;

    /**
     * Crea una cuota. Solo lo puede llamar {@link Prestamo}.
     *
     * @param prestamo prestamo al que pertenece
     * @param numero numero de cuota (1, 2, 3...)
     * @param monto monto a pagar
     * @param fechaVencimiento fecha limite de pago
     * @param estado estado inicial
     */
    Cuota(Prestamo prestamo, int numero, double monto, LocalDate fechaVencimiento, EstadoCuota estado) {
        this.prestamo = prestamo;
        this.numero = numero;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
    }

    /**
     * Devuelve el prestamo al que pertenece la cuota.
     *
     * @return el prestamo
     */
    public Prestamo getPrestamo() {
        return prestamo;
    }

    /**
     * Devuelve el numero de la cuota.
     *
     * @return el numero
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Devuelve el monto de la cuota.
     *
     * @return el monto
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Devuelve la fecha de vencimiento.
     *
     * @return la fecha de vencimiento
     */
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    /**
     * Devuelve el estado de la cuota.
     *
     * @return el estado
     */
    public EstadoCuota getEstado() {
        return estado;
    }

    /**
     * Indica si la cuota ya fue pagada.
     *
     * @return true si esta pagada
     */
    public boolean estaPagada() {
        return estado == EstadoCuota.PAGADA;
    }

    /**
     * Indica si la cuota esta pendiente y ya paso su fecha de vencimiento.
     *
     * @param hoy fecha contra la que se compara
     * @return true si esta vencida
     */
    public boolean estaVencida(LocalDate hoy) {
        return estado == EstadoCuota.PENDIENTE && fechaVencimiento.isBefore(hoy);
    }

    /** Marca la cuota como pagada. Solo lo llama {@link Prestamo}. */
    void marcarPagada() {
        estado = EstadoCuota.PAGADA;
    }

    /** Anula la cuota. Solo lo llama {@link Prestamo} al anularse. */
    void anular() {
        if (estado == EstadoCuota.PENDIENTE) {
            estado = EstadoCuota.ANULADA;
        }
    }

    @Override
    public String aLineaArchivo() {
        return prestamo.getId() + ";" + numero + ";" + monto + ";" + fechaVencimiento + ";" + estado.name();
    }

    @Override
    public String toString() {
        return "Cuota " + numero + " - " + Formato.colones(monto) + " vence " + Formato.fecha(fechaVencimiento)
                + " (" + estado + ")";
    }
}
