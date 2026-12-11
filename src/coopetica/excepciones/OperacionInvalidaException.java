package coopetica.excepciones;

/**
 * Excepcion propia del sistema que se lanza cuando una operacion viola una
 * regla de negocio de CoopeTica o cuando un dato ingresado no es valido
 * (monto negativo, cedula repetida, saldo insuficiente, etc.).
 *
 * <p>Es una excepcion verificada (hereda de {@link Exception}) para obligar
 * a quien llama a decidir que hacer con el error, normalmente mostrarlo en
 * pantalla.</p>
 *
 * @author Andres Bonilla Jimenez
 * @author Sebastian Mata Morales
 */
public class OperacionInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepcion con un mensaje que se le puede mostrar a la persona usuaria.
     *
     * @param mensaje explicacion del problema en lenguaje sencillo
     */
    public OperacionInvalidaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea la excepcion con un mensaje y la causa original que la provoco,
     * por ejemplo un {@link NumberFormatException}.
     *
     * @param mensaje explicacion del problema en lenguaje sencillo
     * @param causa excepcion original
     */
    public OperacionInvalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
