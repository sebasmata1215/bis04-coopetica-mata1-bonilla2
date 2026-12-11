package coopetica.vista;

import javax.swing.table.DefaultTableModel;

/**
 * Modelo de tabla cuyas celdas no se pueden editar con doble clic. Todas
 * las modificaciones se hacen con los formularios para que pasen por las
 * validaciones.
 *
 * @author Andres Bonilla Jimenez
 */
public class ModeloTablaSoloLectura extends DefaultTableModel {

    private static final long serialVersionUID = 1L;

    /**
     * Crea un modelo vacio con los encabezados indicados.
     *
     * @param columnas nombres de las columnas
     */
    public ModeloTablaSoloLectura(String... columnas) {
        super(columnas, 0);
    }

    /**
     * Ninguna celda es editable.
     *
     * @param fila fila de la celda
     * @param columna columna de la celda
     * @return siempre false
     */
    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }

    /** Elimina todas las filas. */
    public void limpiar() {
        setRowCount(0);
    }

    @Override
    public String toString() {
        return "ModeloTablaSoloLectura[" + getColumnCount() + " columnas, " + getRowCount() + " filas]";
    }
}
