package coopetica.estrategia;

import java.util.List;

/**
 * Interfaz del <b>patron Estrategia</b> para el calculo de interes de un
 * prestamo. Cada politica calcula las cuotas de una forma distinta y el
 * {@link coopetica.modelo.Prestamo} las usa sin saber cual es: se pueden
 * intercambiar sin tocar el codigo del prestamo.
 *
 * @author Andres Bonilla Jimenez
 */
public interface PoliticaInteres {

    /**
     * Nombre corto de la politica, que se guarda en el archivo de prestamos.
     *
     * @return el nombre de la politica
     */
    String getNombre();

    /**
     * Descripcion de la formula, para mostrarla en pantalla y en el manual.
     *
     * @return la descripcion de la formula
     */
    String getDescripcion();

    /**
     * Calcula el monto de cada cuota mensual.
     *
     * @param monto monto prestado
     * @param plazoMeses cantidad de meses (una cuota por mes)
     * @param tasaAnual tasa de interes anual en porcentaje (por ejemplo 12 para 12 %)
     * @return lista con el monto de cada cuota, en orden; su tamanio es igual al plazo
     */
    List<Double> calcularCuotas(double monto, int plazoMeses, double tasaAnual);
}
