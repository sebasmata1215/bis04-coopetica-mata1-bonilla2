package coopetica.estrategia;

import coopetica.util.Validador;
import java.util.ArrayList;
import java.util.List;

/**
 * Politica de interes simple con cuota fija.
 *
 * <p>Formula: {@code interesTotal = monto x (tasaAnual / 100) x (plazo / 12)}
 * y {@code cuota = (monto + interesTotal) / plazo}. Todas las cuotas son
 * iguales; la ultima absorbe la diferencia de redondeo para que la suma sea
 * exacta.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public class InteresSimple implements PoliticaInteres {

    /** Nombre con el que se guarda esta politica en archivo. */
    public static final String NOMBRE = "SIMPLE";

    /** Crea la politica de interes simple. */
    public InteresSimple() {
        // Sin estado propio.
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public String getDescripcion() {
        return "Interes simple, cuota fija";
    }

    @Override
    public List<Double> calcularCuotas(double monto, int plazoMeses, double tasaAnual) {
        double interesTotal = monto * (tasaAnual / 100.0) * (plazoMeses / 12.0);
        double total = Validador.redondear(monto + interesTotal);
        double cuota = Validador.redondear(total / plazoMeses);
        List<Double> cuotas = new ArrayList<>();
        double acumulado = 0;
        for (int i = 1; i <= plazoMeses; i++) {
            double valor = (i == plazoMeses) ? Validador.redondear(total - acumulado) : cuota;
            cuotas.add(valor);
            acumulado += valor;
        }
        return cuotas;
    }

    @Override
    public String toString() {
        return getDescripcion();
    }
}
