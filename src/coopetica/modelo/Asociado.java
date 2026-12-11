package coopetica.modelo;

import coopetica.excepciones.OperacionInvalidaException;
import coopetica.util.Formato;
import coopetica.util.Validador;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Asociado (socio) de la cooperativa.
 *
 * <p>Relaciones:</p>
 * <ul>
 *   <li><b>Asociacion</b> con {@link Sucursal}: cada asociado conoce la unica
 *   sucursal a la que pertenece (multiplicidad 1).</li>
 *   <li><b>Agregacion</b> con {@link Cuenta}: puede tener 0..* cuentas.</li>
 *   <li><b>Asociacion</b> con {@link Prestamo}: guarda su historial, pero
 *   solo puede tener 0..1 prestamo activo a la vez (regla 2).</li>
 * </ul>
 *
 * <p>La cedula y el numero de asociado son {@code final} y no tienen setter
 * porque no cambian una vez creado el registro (regla 6).</p>
 *
 * @author Sebastian Mata Morales
 * @author Andres Bonilla Jimenez
 */
public class Asociado implements Persistible {

    private final String cedula;
    private final String numeroAsociado;
    private String nombre;
    private final Sucursal sucursal;
    private double saldoAportes;
    private final ArrayList<Cuenta> cuentas;
    private final ArrayList<Prestamo> prestamos;

    /**
     * Crea un asociado nuevo con saldo de aportes en cero.
     *
     * @param cedula cedula (no cambia)
     * @param numeroAsociado numero de asociado (no cambia)
     * @param nombre nombre completo
     * @param sucursal sucursal a la que pertenece
     */
    public Asociado(String cedula, String numeroAsociado, String nombre, Sucursal sucursal) {
        this(cedula, numeroAsociado, nombre, sucursal, 0);
    }

    /**
     * Crea un asociado con un saldo de aportes conocido. Se usa al cargar los
     * datos desde archivo.
     *
     * @param cedula cedula (no cambia)
     * @param numeroAsociado numero de asociado (no cambia)
     * @param nombre nombre completo
     * @param sucursal sucursal a la que pertenece
     * @param saldoAportes saldo de aportes acumulado
     */
    public Asociado(String cedula, String numeroAsociado, String nombre, Sucursal sucursal, double saldoAportes) {
        this.cedula = cedula;
        this.numeroAsociado = numeroAsociado;
        this.nombre = nombre;
        this.sucursal = sucursal;
        this.saldoAportes = saldoAportes;
        this.cuentas = new ArrayList<>();
        this.prestamos = new ArrayList<>();
    }

    /**
     * Devuelve la cedula.
     *
     * @return la cedula
     */
    public String getCedula() {
        return cedula;
    }

    /**
     * Devuelve el numero de asociado.
     *
     * @return el numero de asociado
     */
    public String getNumeroAsociado() {
        return numeroAsociado;
    }

    /**
     * Devuelve el nombre completo.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre (por ejemplo para corregir un error de digitacion).
     *
     * @param nombre nuevo nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Devuelve la sucursal del asociado.
     *
     * @return la sucursal
     */
    public Sucursal getSucursal() {
        return sucursal;
    }

    /**
     * Devuelve el saldo de aportes. No hay setter: el saldo solo cambia con
     * {@link #depositarAporte(double)} y {@link #retirarAporte(double)}.
     *
     * @return el saldo de aportes
     */
    public double getSaldoAportes() {
        return saldoAportes;
    }

    /**
     * Deposita un aporte. El monto debe ser positivo (regla 4).
     *
     * @param monto monto a depositar
     * @throws OperacionInvalidaException si el monto es cero o negativo
     */
    public void depositarAporte(double monto) throws OperacionInvalidaException {
        Validador.validarMontoPositivo(monto);
        saldoAportes = Validador.redondear(saldoAportes + monto);
    }

    /**
     * Retira aportes. El monto debe ser positivo y no puede dejar el saldo
     * en negativo.
     *
     * @param monto monto a retirar
     * @throws OperacionInvalidaException si el monto no es positivo o supera el saldo
     */
    public void retirarAporte(double monto) throws OperacionInvalidaException {
        Validador.validarMontoPositivo(monto);
        if (monto > saldoAportes) {
            throw new OperacionInvalidaException("Saldo de aportes insuficiente. Saldo actual: "
                    + Formato.colones(saldoAportes));
        }
        saldoAportes = Validador.redondear(saldoAportes - monto);
    }

    /**
     * Agrega una cuenta al asociado.
     *
     * @param cuenta cuenta cuyo titular es este asociado
     */
    public void agregarCuenta(Cuenta cuenta) {
        cuentas.add(cuenta);
    }

    /**
     * Devuelve las cuentas en una lista de solo lectura.
     *
     * @return lista no modificable de cuentas
     */
    public List<Cuenta> getCuentas() {
        return Collections.unmodifiableList(cuentas);
    }

    /**
     * Agrega un prestamo al historial del asociado. Hace cumplir la
     * multiplicidad 0..1 de prestamo activo (regla 2).
     *
     * @param prestamo prestamo a agregar
     * @throws OperacionInvalidaException si el prestamo esta activo y el asociado ya tiene otro activo
     */
    public void agregarPrestamo(Prestamo prestamo) throws OperacionInvalidaException {
        if (prestamo.estaActivo() && tienePrestamoActivo()) {
            throw new OperacionInvalidaException("El asociado " + nombre
                    + " ya tiene un prestamo activo (" + getPrestamoActivo().getId() + ").");
        }
        prestamos.add(prestamo);
    }

    /**
     * Busca el prestamo activo del asociado recorriendo la lista con un
     * {@link Iterator}.
     *
     * @return el prestamo activo, o null si no tiene
     */
    public Prestamo getPrestamoActivo() {
        Iterator<Prestamo> it = prestamos.iterator();
        while (it.hasNext()) {
            Prestamo p = it.next();
            if (p.estaActivo()) {
                return p;
            }
        }
        return null;
    }

    /**
     * Indica si el asociado tiene un prestamo activo.
     *
     * @return true si tiene un prestamo activo
     */
    public boolean tienePrestamoActivo() {
        return getPrestamoActivo() != null;
    }

    /**
     * Devuelve todo el historial de prestamos en una lista de solo lectura.
     *
     * @return lista no modificable de prestamos
     */
    public List<Prestamo> getPrestamos() {
        return Collections.unmodifiableList(prestamos);
    }

    @Override
    public String aLineaArchivo() {
        return cedula + ";" + numeroAsociado + ";" + nombre + ";" + sucursal.getCodigo() + ";" + saldoAportes;
    }

    /**
     * Dos asociados son iguales si tienen la misma cedula. Se eligio la
     * cedula porque es el dato que identifica a una persona en Costa Rica y
     * porque la regla 5 prohibe dos asociados con la misma cedula; asi
     * {@code lista.contains(asociado)} sirve para detectar duplicados.
     *
     * @param otro objeto a comparar
     * @return true si es un asociado con la misma cedula
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        return cedula.equals(((Asociado) otro).cedula);
    }

    /**
     * Calcula el hash a partir de la cedula, consistente con {@link #equals(Object)}.
     *
     * @return el codigo hash
     */
    @Override
    public int hashCode() {
        return Objects.hash(cedula);
    }

    @Override
    public String toString() {
        return numeroAsociado + " - " + nombre + " (" + cedula + ")";
    }
}
