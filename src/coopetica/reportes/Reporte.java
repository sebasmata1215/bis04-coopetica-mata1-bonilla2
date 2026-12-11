package coopetica.reportes;

import coopetica.servicio.Cooperativa;

/**
 * Interfaz propia para los reportes del sistema (modulo 8). La implementan
 * {@link ReporteAsociadosPorSucursal} y {@link ReportePrestamosActivos}.
 *
 * <p><b>Polimorfismo:</b> la ventana de reportes llama a
 * {@code reporte.generar(cooperativa)} sin saber que reporte es; cada clase
 * produce un texto distinto.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public interface Reporte {

    /**
     * Titulo del reporte, para mostrarlo en la lista de reportes.
     *
     * @return el titulo
     */
    String getTitulo();

    /**
     * Nombre de archivo sugerido al guardar el reporte.
     *
     * @return nombre de archivo con extension .txt
     */
    String getNombreArchivoSugerido();

    /**
     * Genera el contenido del reporte a partir de los datos actuales.
     *
     * @param cooperativa fuente de los datos
     * @return el reporte como texto listo para mostrar o guardar
     */
    String generar(Cooperativa cooperativa);
}
