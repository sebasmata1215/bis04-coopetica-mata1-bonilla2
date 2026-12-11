package coopetica.modelo;

import coopetica.excepciones.OperacionInvalidaException;
import coopetica.util.Formato;
import coopetica.util.Validador;
import java.time.LocalDate;

/**
 * Clase <b>abstracta</b> que representa una cuenta de un asociado. No se
 * pueden crear objetos {@code Cuenta} directamente: solo
 * {@link CuentaAhorro} o {@link CuentaCorriente} (<b>generalizacion</b>).
 *
 * <p><b>Polimorfismo:</b> {@link #retirar(double)} es el mismo metodo para
 * todas las cuentas, pero llama a {@link #puedeRetirar(double)}, que cada
 * hija implementa distinto: la de ahorro no permite sobregiro y la
 * corriente si, hasta un limite.</p>
 *
 * @author Sebastian Mata Morales
 * @author Andres Bonilla Jimenez
 */
public abstract class Cuenta implements Persistible {

    private final String numero;
    private final Asociado titular;
    private final LocalDate fechaApertura;
    private double saldo;

    /**
     * Constructor que usan las clases hijas mediante {@code super(...)}.
     *
     * @param numero numero unico de la cuenta
     * @param titular asociado duenio de la cuenta
     * @param saldo saldo inicial
     * @param fechaApertura fecha en que se abrio
     */
    protected Cuenta(String numero, Asociado titular, double saldo, LocalDate fechaApertura) {
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldo;
        this.fechaApertura = fechaApertura;
    }

    /**
     * Devuelve el numero de cuenta.
     *
     * @return el numero
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Devuelve el asociado titular.
     *
     * @return el titular
     */
    public Asociado getTitular() {
        return titular;
    }

    /**
     * Devuelve la fecha de apertura.
     *
     * @return la fecha de apertura
     */
    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    /**
     * Devuelve el saldo actual. No hay setter publico: el saldo solo cambia
     * con depositos y retiros.
     *
     * @return el saldo
     */
    public double getSaldo() {
        return saldo;
    }

    /**
     * Deposita dinero en la cuenta (regla 4: monto positivo).
     *
     * @param monto monto a depositar
     * @throws OperacionInvalidaException si el monto es cero o negativo
     */
    public void depositar(double monto) throws OperacionInvalidaException {
        Validador.validarMontoPositivo(monto);
        saldo = Validador.redondear(saldo + monto);
    }

    /**
     * Retira dinero de la cuenta. El monto debe ser positivo y la clase hija
     * decide si hay fondos suficientes.
     *
     * @param monto monto a retirar
     * @throws OperacionInvalidaException si el monto no es positivo o no hay fondos
     */
    public void retirar(double monto) throws OperacionInvalidaException {
        Validador.validarMontoPositivo(monto);
        if (!puedeRetirar(monto)) {
            throw new OperacionInvalidaException("Fondos insuficientes en la cuenta " + numero
                    + ". Disponible: " + Formato.colones(getDisponible()));
        }
        saldo = Validador.redondear(saldo - monto);
    }

    /**
     * Indica si se puede retirar el monto indicado. Cada tipo de cuenta lo
     * implementa a su manera.
     *
     * @param monto monto que se desea retirar
     * @return true si el retiro esta permitido
     */
    protected abstract boolean puedeRetirar(double monto);

    /**
     * Devuelve cuanto dinero se puede retirar en este momento.
     *
     * @return monto disponible para retiro
     */
    public abstract double getDisponible();

    /**
     * Calcula el interes que gana (o paga) la cuenta en un mes.
     *
     * @return interes mensual en colones
     */
    public abstract double calcularInteresMensual();

    /**
     * Devuelve el nombre del tipo de cuenta para mostrar en pantalla.
     *
     * @return "Ahorro" o "Corriente"
     */
    public abstract String getTipo();

    @Override
    public String toString() {
        return numero + " [" + getTipo() + "] saldo " + Formato.colones(saldo);
    }
}
