package coopetica.vista;

import coopetica.excepciones.OperacionInvalidaException;

/**
 * Representa una accion de negocio que se dispara desde un boton y que
 * puede fallar con {@link OperacionInvalidaException}. Permite que
 * {@link PanelBase#ejecutar(AccionNegocio, String)} maneje los errores en
 * un solo lugar.
 *
 * @author Andres Bonilla Jimenez
 */
@FunctionalInterface
public interface AccionNegocio {

    /**
     * Ejecuta la accion.
     *
     * @throws OperacionInvalidaException si la accion viola una regla de negocio
     */
    void ejecutar() throws OperacionInvalidaException;
}
