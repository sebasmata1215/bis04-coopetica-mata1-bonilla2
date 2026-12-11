package coopetica.modelo;

/**
 * Estados posibles de un prestamo.
 *
 * @author Andres Bonilla Jimenez
 */
public enum EstadoPrestamo {
    /** El prestamo esta vigente y tiene cuotas pendientes. */
    ACTIVO,
    /** Todas las cuotas fueron pagadas. */
    PAGADO,
    /** El prestamo se anulo; sus cuotas tambien quedan anuladas. */
    ANULADO
}
