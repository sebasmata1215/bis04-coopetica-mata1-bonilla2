package coopetica.modelo;

import coopetica.util.Formato;
import java.time.LocalDate;

/**
 * Cuenta corriente: no gana intereses, pero permite sobregiro hasta un
 * limite. El saldo puede quedar negativo dentro de ese limite.
 *
 * @author Sebastian Mata Morales
 * @author Andres Bonilla Jimenez
 */
public class CuentaCorriente extends Cuenta {

    /** Prefijo que llevan los numeros de las cuentas corrientes. */
    public static final String PREFIJO = "CC";

    private double limiteSobregiro;

    /**
     * Crea una cuenta corriente.
     *
     * @param numero numero unico de la cuenta
     * @param titular asociado duenio de la cuenta
     * @param saldo saldo inicial
     * @param fechaApertura fecha de apertura
     * @param limiteSobregiro cuanto puede quedar el saldo por debajo de cero
     */
    public CuentaCorriente(String numero, Asociado titular, double saldo, LocalDate fechaApertura,
            double limiteSobregiro) {
        super(numero, titular, saldo, fechaApertura);
        this.limiteSobregiro = limiteSobregiro;
    }

    /**
     * Devuelve el limite de sobregiro.
     *
     * @return el limite de sobregiro
     */
    public double getLimiteSobregiro() {
        return limiteSobregiro;
    }

    /**
     * Cambia el limite de sobregiro autorizado.
     *
     * @param limiteSobregiro nuevo limite
     */
    public void setLimiteSobregiro(double limiteSobregiro) {
        this.limiteSobregiro = limiteSobregiro;
    }

    /**
     * En una cuenta corriente se puede retirar hasta el saldo mas el limite
     * de sobregiro.
     *
     * @param monto monto que se desea retirar
     * @return true si el monto no supera saldo + sobregiro
     */
    @Override
    protected boolean puedeRetirar(double monto) {
        return monto <= getSaldo() + limiteSobregiro;
    }

    @Override
    public double getDisponible() {
        return getSaldo() + limiteSobregiro;
    }

    /**
     * La cuenta corriente no genera intereses.
     *
     * @return siempre 0
     */
    @Override
    public double calcularInteresMensual() {
        return 0;
    }

    @Override
    public String getTipo() {
        return "Corriente";
    }

    @Override
    public String aLineaArchivo() {
        return PREFIJO + ";" + getNumero() + ";" + getTitular().getCedula() + ";" + getSaldo() + ";"
                + getFechaApertura() + ";" + limiteSobregiro;
    }

    @Override
    public String toString() {
        return super.toString() + " | sobregiro hasta " + Formato.colones(limiteSobregiro);
    }
}
