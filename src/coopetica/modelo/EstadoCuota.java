package coopetica.modelo;

/**
 * Estados posibles de una cuota de prestamo.
 *
 * @author Andres Bonilla Jimenez
 */
public enum EstadoCuota {
    /** La cuota todavia no se ha pagado. */
    PENDIENTE,
    /** La cuota ya fue pagada. */
    PAGADA,
    /** La cuota se anulo junto con su prestamo. */
    ANULADA
}
