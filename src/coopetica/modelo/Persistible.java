package coopetica.modelo;

/**
 * Interfaz propia del sistema que implementan todas las clases del modelo
 * que se guardan en archivos de texto (Sucursal, Asociado, Cuenta y sus
 * hijas, Prestamo y Cuota).
 *
 * <p>Gracias a esta interfaz el gestor de persistencia puede escribir
 * cualquier lista de objetos con el mismo metodo, sin saber de que clase es
 * cada uno: eso es polimorfismo.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public interface Persistible {

    /**
     * Convierte el objeto en una linea de texto con sus campos separados por
     * punto y coma, lista para escribirse en un archivo.
     *
     * @return la linea que representa al objeto
     */
    String aLineaArchivo();
}
