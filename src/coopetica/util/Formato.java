package coopetica.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Da formato uniforme a montos y fechas para mostrarlos en pantalla y en
 * los reportes. Usa clases de la API de Java como {@link NumberFormat},
 * {@link Locale} y {@link DateTimeFormatter}.
 *
 * @author Andres Bonilla Jimenez
 */
public final class Formato {

    /** Formato de fecha que ve la persona usuaria: dia/mes/anio. */
    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Locale COSTA_RICA = Locale.forLanguageTag("es-CR");

    private Formato() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * Da formato de colones a un monto, por ejemplo "₡15 000,50".
     *
     * @param monto monto a formatear
     * @return el monto como texto con simbolo de colon y dos decimales
     */
    public static String colones(double monto) {
        NumberFormat formato = NumberFormat.getNumberInstance(COSTA_RICA);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(2);
        // Java usa espacios "duros" como separador de miles en es-CR; se cambian
        // por espacios normales para que los reportes en texto se lean bien.
        String texto = formato.format(Math.abs(monto)).replace('\u00A0', ' ').replace('\u202F', ' ');
        return (monto < 0 ? "-" : "") + "\u20A1" + texto;
    }

    /**
     * Da formato dd/MM/yyyy a una fecha.
     *
     * @param fecha fecha a formatear
     * @return la fecha como texto, o cadena vacia si es nula
     */
    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : fecha.format(FECHA);
    }
}
