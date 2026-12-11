package coopetica.reportes;

import coopetica.modelo.Asociado;
import coopetica.modelo.Sucursal;
import coopetica.servicio.Cooperativa;
import coopetica.util.Formato;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Reporte de asociados agrupados por sucursal, con el saldo de aportes de
 * cada uno y el total por sucursal.
 *
 * <p>Relacion con {@link Cooperativa}: <b>dependencia</b>, solo la usa como
 * parametro para leer los datos.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public class ReporteAsociadosPorSucursal implements Reporte {

    /** Crea el reporte de asociados por sucursal. */
    public ReporteAsociadosPorSucursal() {
        // Sin estado propio.
    }

    @Override
    public String getTitulo() {
        return "Asociados por sucursal con saldo de aportes";
    }

    @Override
    public String getNombreArchivoSugerido() {
        return "reporte-asociados-por-sucursal.txt";
    }

    @Override
    public String generar(Cooperativa cooperativa) {
        StringBuilder sb = new StringBuilder();
        sb.append("COOPETICA R.L. - ").append(getTitulo().toUpperCase()).append('\n');
        sb.append("Generado: ")
                .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .append("\n\n");

        double granTotal = 0;
        int totalAsociados = 0;
        for (Sucursal sucursal : cooperativa.getSucursales()) {
            sb.append("Sucursal ").append(sucursal).append('\n');
            sb.append(String.format("  %-12s %-14s %-32s %18s%n", "Numero", "Cedula", "Nombre", "Saldo aportes"));
            if (sucursal.getAsociados().isEmpty()) {
                sb.append("  (sin asociados)\n");
            }
            for (Asociado asociado : sucursal.getAsociados()) {
                sb.append(String.format("  %-12s %-14s %-32s %18s%n", asociado.getNumeroAsociado(),
                        asociado.getCedula(), recortar(asociado.getNombre(), 32),
                        Formato.colones(asociado.getSaldoAportes())));
            }
            sb.append(String.format("  Total sucursal (%d asociados): %s%n%n", sucursal.getAsociados().size(),
                    Formato.colones(sucursal.getTotalAportes())));
            granTotal += sucursal.getTotalAportes();
            totalAsociados += sucursal.getAsociados().size();
        }
        sb.append(String.format("TOTAL GENERAL: %d asociados, aportes %s%n", totalAsociados,
                Formato.colones(granTotal)));
        return sb.toString();
    }

    private static String recortar(String texto, int maximo) {
        return texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + ".";
    }

    @Override
    public String toString() {
        return getTitulo();
    }
}
