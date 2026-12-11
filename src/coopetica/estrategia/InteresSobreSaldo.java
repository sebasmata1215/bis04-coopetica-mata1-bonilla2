package coopetica.estrategia;

import coopetica.util.Validador;
import java.util.ArrayList;
import java.util.List;

/**
 * Politica de interes sobre saldo, con cuota decreciente.
 *
 * <p>Formula: cada mes se amortiza {@code monto / plazo} y se paga el
 * interes del saldo que todavia se debe:
 * {@code cuota_k = monto / plazo + saldo_k x (tasaAnual / 100 / 12)}.
 * Como el saldo baja, las cuotas van bajando.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public class InteresSobreSaldo implements PoliticaInteres {

    /** Nombre con el que se guarda esta politica en archivo. */
    public static final String NOMBRE = "SOBRE_SALDO";

    /** Crea la politica de interes sobre saldo. */
    public InteresSobreSaldo() {
        // Sin estado propio.
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public String getDescripcion() {
        return "Interes sobre saldo, cuota decreciente";
    }

    @Override
    public List<Double> calcularCuotas(double monto, int plazoMeses, double tasaAnual) {
        double amortizacion = monto / plazoMeses;
        double tasaMensual = tasaAnual / 100.0 / 12.0;
        List<Double> cuotas = new ArrayList<>();
        double saldo = monto;
        for (int i = 1; i <= plazoMeses; i++) {
            double interes = saldo * tasaMensual;
            cuotas.add(Validador.redondear(amortizacion + interes));
            saldo -= amortizacion;
        }
        return cuotas;
    }

    @Override
    public String toString() {
        return getDescripcion();
    }
}
