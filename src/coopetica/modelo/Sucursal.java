package coopetica.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Sucursal de la cooperativa. Cada asociado pertenece a exactamente una
 * sucursal (regla de negocio 1).
 *
 * <p>Relacion con {@link Asociado}: <b>agregacion</b>. La sucursal agrupa a
 * sus asociados, pero los asociados se crean fuera de ella y tienen
 * identidad propia.</p>
 *
 * @author Sebastian Mata Morales
 * @author Andres Bonilla Jimenez
 */
public class Sucursal implements Persistible {

    private final String codigo;
    private String nombre;
    private final ArrayList<Asociado> asociados;

    /**
     * Crea una sucursal sin asociados.
     *
     * @param codigo codigo unico de la sucursal (no cambia)
     * @param nombre nombre de la sucursal
     */
    public Sucursal(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.asociados = new ArrayList<>();
    }

    /**
     * Devuelve el codigo de la sucursal.
     *
     * @return el codigo
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve el nombre de la sucursal.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre de la sucursal. El codigo no se puede cambiar.
     *
     * @param nombre nuevo nombre
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Agrega un asociado a esta sucursal si todavia no estaba.
     *
     * @param asociado asociado que pertenece a la sucursal
     */
    public void agregarAsociado(Asociado asociado) {
        if (!asociados.contains(asociado)) {
            asociados.add(asociado);
        }
    }

    /**
     * Devuelve los asociados de la sucursal en una lista de solo lectura.
     *
     * @return lista no modificable de asociados
     */
    public List<Asociado> getAsociados() {
        return Collections.unmodifiableList(asociados);
    }

    /**
     * Suma el saldo de aportes de todos los asociados de la sucursal.
     * Recorre la lista con for-each.
     *
     * @return total de aportes de la sucursal
     */
    public double getTotalAportes() {
        double total = 0;
        for (Asociado asociado : asociados) {
            total += asociado.getSaldoAportes();
        }
        return total;
    }

    @Override
    public String aLineaArchivo() {
        return codigo + ";" + nombre;
    }

    /**
     * Dos sucursales son iguales si tienen el mismo codigo.
     *
     * @param otro objeto a comparar
     * @return true si es una sucursal con el mismo codigo
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Sucursal)) {
            return false;
        }
        return codigo.equalsIgnoreCase(((Sucursal) otro).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo.toUpperCase());
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
