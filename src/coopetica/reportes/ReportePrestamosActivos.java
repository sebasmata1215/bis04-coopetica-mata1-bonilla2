package coopetica.reportes;

import coopetica.estrategia.CatalogoPoliticas;
import coopetica.modelo.Cuota;
import coopetica.modelo.Prestamo;
import coopetica.servicio.Cooperativa;
import coopetica.util.Formato;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Reporte del estado de los prestamos activos: cuotas pagadas, pendientes,
 * vencidas y saldo por pagar.
 *
 * @author Andres Bonilla Jimenez
 */
public class ReportePrestamosActivos implements Reporte {

    /** Crea el reporte de prestamos activos. */
    public ReportePrestamosActivos() {
        // Sin estado propio.
    }

    @Override
    public String getTitulo() {
        return "Estado de los prestamos activos";
    }

    @Override
    public String getNombreArchivoSugerido() {
        return "reporte-prestamos-activos.txt";
    }

    @Override
    public String generar(Cooperativa cooperativa) {
        LocalDate hoy = LocalDate.now();
        List<Prestamo> activos = cooperativa.getPrestamosActivos();
        StringBuilder sb = new StringBuilder();
        sb.append("COOPETICA R.L. - ").append(getTitulo().toUpperCase()).append('\n');
        sb.append("Generado: ")
                .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))
                .append("\n\n");

        if (activos.isEmpty()) {
            sb.append("No hay prestamos activos.\n");
            return sb.toString();
        }

        double totalPendiente = 0;
        for (Prestamo p : activos) {
            int vencidas = 0;
            Cuota proxima = null;
            for (Cuota cuota : p.getCuotas()) {
                if (cuota.estaVencida(hoy)) {
                    vencidas++;
                }
                if (proxima == null && !cuota.estaPagada()) {
                    proxima = cuota;
                }
            }
            sb.append(p.getId()).append(" | ").append(p.getAsociado().getNombre())
                    .append(" (").append(p.getAsociado().getCedula()).append(")\n");
            sb.append("   Monto: ").append(Formato.colones(p.getMonto()))
                    .append(" | Plazo: ").append(p.getPlazoMeses()).append(" meses")
                    .append(" | Tasa: ").append(p.getTasaAnual()).append("% ")
                    .append(CatalogoPoliticas.porNombre(p.getNombrePolitica()).getDescripcion()).append('\n');
            sb.append("   Cuotas pagadas: ").append(p.getCuotasPagadas()).append('/').append(p.getPlazoMeses())
                    .append(" | Vencidas: ").append(vencidas)
                    .append(" | Saldo pendiente: ").append(Formato.colones(p.getSaldoPendiente())).append('\n');
            if (proxima != null) {
                sb.append("   Proxima cuota: #").append(proxima.getNumero()).append(" por ")
                        .append(Formato.colones(proxima.getMonto())).append(" vence ")
                        .append(Formato.fecha(proxima.getFechaVencimiento())).append('\n');
            }
            sb.append('\n');
            totalPendiente += p.getSaldoPendiente();
        }
        sb.append(String.format("TOTAL: %d prestamos activos, saldo pendiente %s%n", activos.size(),
                Formato.colones(totalPendiente)));
        return sb.toString();
    }

    @Override
    public String toString() {
        return getTitulo();
    }
}
