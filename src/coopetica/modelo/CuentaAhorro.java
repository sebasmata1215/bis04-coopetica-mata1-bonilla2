package coopetica.modelo;

import coopetica.util.Formato;
import coopetica.util.Validador;
import java.time.LocalDate;

/**
 * Cuenta de ahorro: gana intereses y no permite sobregiro, es decir, nunca
 * se puede retirar mas de lo que hay.
 *
 * @author Sebastian Mata Morales
 * @author Andres Bonilla Jimenez
 */
public class CuentaAhorro extends Cuenta {

    /** Prefijo que llevan los numeros de las cuentas de ahorro. */
    public static final String PREFIJO = "AH";

    private double tasaInteresAnual;

    /**
     * Crea una cuenta de ahorro.
     *
     * @param numero numero unico de la cuenta
     * @param titular asociado duenio de la cuenta
     * @param saldo saldo inicial
     * @param fechaApertura fecha de apertura
     * @param tasaInteresAnual tasa de interes anual en porcentaje (por ejemplo 4.5)
     */
    public CuentaAhorro(String numero, Asociado titular, double saldo, LocalDate fechaApertura,
            double tasaInteresAnual) {
        super(numero, titular, saldo, fechaApertura);
        this.tasaInteresAnual = tasaInteresAnual;
    }

    /**
     * Devuelve la tasa de interes anual en porcentaje.
     *
     * @return la tasa anual
     */
    public double getTasaInteresAnual() {
        return tasaInteresAnual;
    }

    /**
     * Cambia la tasa de interes anual (la cooperativa puede ajustarla).
     *
     * @param tasaInteresAnual nueva tasa en porcentaje
     */
    public void setTasaInteresAnual(double tasaInteresAnual) {
        this.tasaInteresAnual = tasaInteresAnual;
    }

    /**
     * En una cuenta de ahorro solo se puede retirar hasta el saldo.
     *
     * @param monto monto que se desea retirar
     * @return true si el monto no supera el saldo
     */
    @Override
    protected boolean puedeRetirar(double monto) {
        return monto <= getSaldo();
    }

    @Override
    public double getDisponible() {
        return getSaldo();
    }

    /**
     * Interes simple de un mes: saldo por tasa anual entre 12.
     *
     * @return interes ganado en un mes
     */
    @Override
    public double calcularInteresMensual() {
        return Validador.redondear(getSaldo() * (tasaInteresAnual / 100.0) / 12.0);
    }

    @Override
    public String getTipo() {
        return "Ahorro";
    }

    @Override
    public String aLineaArchivo() {
        return PREFIJO + ";" + getNumero() + ";" + getTitular().getCedula() + ";" + getSaldo() + ";"
                + getFechaApertura() + ";" + tasaInteresAnual;
    }

    @Override
    public String toString() {
        return super.toString() + " | tasa " + tasaInteresAnual + "% | interes mensual "
                + Formato.colones(calcularInteresMensual());
    }
}
