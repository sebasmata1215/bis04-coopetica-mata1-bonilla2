package coopetica.servicio;

import coopetica.estrategia.PoliticaInteres;
import coopetica.excepciones.OperacionInvalidaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import coopetica.util.Validador;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * Punto central de la logica de negocio. Guarda las listas de sucursales,
 * asociados y prestamos y expone una operacion por cada accion que permite
 * el sistema. La interfaz grafica solo habla con esta clase.
 *
 * <p>Todas las validaciones de reglas de negocio pasan por aqui o por el
 * modelo, nunca por la interfaz.</p>
 *
 * @author Andres Bonilla Jimenez
 * @author Sebastian Mata Morales
 */
public class Cooperativa {

    private final ArrayList<Sucursal> sucursales;
    private final ArrayList<Asociado> asociados;
    private final ArrayList<Prestamo> prestamos;

    /** Crea una cooperativa sin datos. */
    public Cooperativa() {
        sucursales = new ArrayList<>();
        asociados = new ArrayList<>();
        prestamos = new ArrayList<>();
    }

    // ------------------------------------------------------------------ Sucursales

    /**
     * Registra una sucursal nueva.
     *
     * @param codigo codigo unico
     * @param nombre nombre de la sucursal
     * @return la sucursal creada
     * @throws OperacionInvalidaException si falta un dato o el codigo ya existe
     */
    public Sucursal registrarSucursal(String codigo, String nombre) throws OperacionInvalidaException {
        String codigoLimpio = Validador.requerirTexto(codigo, "Codigo").toUpperCase();
        String nombreLimpio = Validador.requerirTexto(nombre, "Nombre");
        if (buscarSucursal(codigoLimpio) != null) {
            throw new OperacionInvalidaException("Ya existe una sucursal con el codigo " + codigoLimpio + ".");
        }
        Sucursal sucursal = new Sucursal(codigoLimpio, nombreLimpio);
        sucursales.add(sucursal);
        return sucursal;
    }

    /**
     * Busca una sucursal por codigo (sin distinguir mayusculas).
     *
     * @param codigo codigo a buscar
     * @return la sucursal, o null si no existe
     */
    public Sucursal buscarSucursal(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (Sucursal sucursal : sucursales) {
            if (sucursal.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return sucursal;
            }
        }
        return null;
    }

    /**
     * Devuelve todas las sucursales.
     *
     * @return lista no modificable de sucursales
     */
    public List<Sucursal> getSucursales() {
        return Collections.unmodifiableList(sucursales);
    }

    // ------------------------------------------------------------------ Asociados

    /**
     * Registra un asociado nuevo en una sucursal.
     *
     * @param cedula cedula (unica, regla 5)
     * @param nombre nombre completo
     * @param numeroAsociado numero de asociado (unico)
     * @param codigoSucursal codigo de la sucursal a la que pertenece (regla 1)
     * @return el asociado creado
     * @throws OperacionInvalidaException si un dato no es valido o esta repetido
     */
    public Asociado registrarAsociado(String cedula, String nombre, String numeroAsociado, String codigoSucursal)
            throws OperacionInvalidaException {
        String cedulaLimpia = Validador.validarCedula(cedula);
        String nombreLimpio = Validador.requerirTexto(nombre, "Nombre");
        String numeroLimpio = Validador.requerirTexto(numeroAsociado, "Numero de asociado").toUpperCase();
        Sucursal sucursal = buscarSucursal(codigoSucursal);
        if (sucursal == null) {
            throw new OperacionInvalidaException("Debe seleccionar una sucursal existente.");
        }
        if (buscarAsociadoPorCedula(cedulaLimpia) != null) {
            throw new OperacionInvalidaException("Ya existe un asociado con la cedula " + cedulaLimpia + ".");
        }
        if (buscarAsociadoPorNumero(numeroLimpio) != null) {
            throw new OperacionInvalidaException("Ya existe un asociado con el numero " + numeroLimpio + ".");
        }
        Asociado asociado = new Asociado(cedulaLimpia, numeroLimpio, nombreLimpio, sucursal);
        asociados.add(asociado);
        sucursal.agregarAsociado(asociado);
        return asociado;
    }

    /**
     * Busca un asociado por cedula recorriendo la lista con un {@link Iterator}.
     * Acepta la cedula con o sin guiones.
     *
     * @param cedula cedula a buscar
     * @return el asociado, o null si no existe
     */
    public Asociado buscarAsociadoPorCedula(String cedula) {
        if (cedula == null) {
            return null;
        }
        String buscada = cedula.replace("-", "").replace(" ", "").trim();
        Iterator<Asociado> it = asociados.iterator();
        while (it.hasNext()) {
            Asociado asociado = it.next();
            if (asociado.getCedula().equals(buscada)) {
                return asociado;
            }
        }
        return null;
    }

    /**
     * Busca un asociado por su numero de asociado.
     *
     * @param numero numero de asociado
     * @return el asociado, o null si no existe
     */
    public Asociado buscarAsociadoPorNumero(String numero) {
        for (Asociado asociado : asociados) {
            if (asociado.getNumeroAsociado().equalsIgnoreCase(numero)) {
                return asociado;
            }
        }
        return null;
    }

    /**
     * Devuelve todos los asociados.
     *
     * @return lista no modificable de asociados
     */
    public List<Asociado> getAsociados() {
        return Collections.unmodifiableList(asociados);
    }

    /**
     * Sugiere el siguiente numero de asociado libre con formato A-0001.
     *
     * @return el siguiente numero sugerido
     */
    public String siguienteNumeroAsociado() {
        int n = asociados.size() + 1;
        String candidato;
        do {
            candidato = String.format("A-%04d", n++);
        } while (buscarAsociadoPorNumero(candidato) != null);
        return candidato;
    }

    /**
     * Busca un asociado y lanza excepcion si no existe.
     *
     * @param cedula cedula a buscar
     * @return el asociado encontrado
     * @throws OperacionInvalidaException si no existe
     */
    private Asociado requerirAsociado(String cedula) throws OperacionInvalidaException {
        Asociado asociado = buscarAsociadoPorCedula(cedula);
        if (asociado == null) {
            throw new OperacionInvalidaException("No existe un asociado con la cedula " + cedula + ".");
        }
        return asociado;
    }

    // ------------------------------------------------------------------ Aportes

    /**
     * Deposita un aporte a un asociado.
     *
     * @param cedula cedula del asociado
     * @param monto monto a depositar
     * @throws OperacionInvalidaException si el asociado no existe o el monto no es valido
     */
    public void depositarAporte(String cedula, double monto) throws OperacionInvalidaException {
        requerirAsociado(cedula).depositarAporte(monto);
    }

    /**
     * Retira aportes de un asociado sin dejar el saldo negativo.
     *
     * @param cedula cedula del asociado
     * @param monto monto a retirar
     * @throws OperacionInvalidaException si el asociado no existe, el monto no es valido o no alcanza
     */
    public void retirarAporte(String cedula, double monto) throws OperacionInvalidaException {
        requerirAsociado(cedula).retirarAporte(monto);
    }

    // ------------------------------------------------------------------ Cuentas

    /**
     * Abre una cuenta de ahorro a un asociado.
     *
     * @param cedula cedula del titular
     * @param saldoInicial saldo con el que se abre (cero o mas)
     * @param tasaAnual tasa de interes anual en porcentaje
     * @return la cuenta creada
     * @throws OperacionInvalidaException si el asociado no existe o un dato es negativo
     */
    public CuentaAhorro abrirCuentaAhorro(String cedula, double saldoInicial, double tasaAnual)
            throws OperacionInvalidaException {
        Asociado titular = requerirAsociado(cedula);
        Validador.validarNoNegativo(saldoInicial, "Saldo inicial");
        Validador.validarNoNegativo(tasaAnual, "Tasa anual");
        CuentaAhorro cuenta = new CuentaAhorro(siguienteNumeroCuenta(CuentaAhorro.PREFIJO), titular,
                Validador.redondear(saldoInicial), LocalDate.now(), tasaAnual);
        titular.agregarCuenta(cuenta);
        return cuenta;
    }

    /**
     * Abre una cuenta corriente a un asociado.
     *
     * @param cedula cedula del titular
     * @param saldoInicial saldo con el que se abre (cero o mas)
     * @param limiteSobregiro limite de sobregiro autorizado
     * @return la cuenta creada
     * @throws OperacionInvalidaException si el asociado no existe o un dato es negativo
     */
    public CuentaCorriente abrirCuentaCorriente(String cedula, double saldoInicial, double limiteSobregiro)
            throws OperacionInvalidaException {
        Asociado titular = requerirAsociado(cedula);
        Validador.validarNoNegativo(saldoInicial, "Saldo inicial");
        Validador.validarNoNegativo(limiteSobregiro, "Limite de sobregiro");
        CuentaCorriente cuenta = new CuentaCorriente(siguienteNumeroCuenta(CuentaCorriente.PREFIJO), titular,
                Validador.redondear(saldoInicial), LocalDate.now(), limiteSobregiro);
        titular.agregarCuenta(cuenta);
        return cuenta;
    }

    /**
     * Devuelve todas las cuentas de todos los asociados.
     *
     * @return lista nueva con todas las cuentas
     */
    public List<Cuenta> getCuentas() {
        List<Cuenta> todas = new ArrayList<>();
        for (Asociado asociado : asociados) {
            todas.addAll(asociado.getCuentas());
        }
        return todas;
    }

    /**
     * Busca una cuenta por numero.
     *
     * @param numero numero de cuenta
     * @return la cuenta, o null si no existe
     */
    public Cuenta buscarCuenta(String numero) {
        for (Cuenta cuenta : getCuentas()) {
            if (cuenta.getNumero().equalsIgnoreCase(numero)) {
                return cuenta;
            }
        }
        return null;
    }

    /**
     * Deposita en una cuenta.
     *
     * @param numeroCuenta numero de cuenta
     * @param monto monto a depositar
     * @throws OperacionInvalidaException si la cuenta no existe o el monto no es valido
     */
    public void depositarEnCuenta(String numeroCuenta, double monto) throws OperacionInvalidaException {
        requerirCuenta(numeroCuenta).depositar(monto);
    }

    /**
     * Retira de una cuenta. Cada tipo de cuenta decide si hay fondos (polimorfismo).
     *
     * @param numeroCuenta numero de cuenta
     * @param monto monto a retirar
     * @throws OperacionInvalidaException si la cuenta no existe, el monto no es valido o no hay fondos
     */
    public void retirarDeCuenta(String numeroCuenta, double monto) throws OperacionInvalidaException {
        requerirCuenta(numeroCuenta).retirar(monto);
    }

    private Cuenta requerirCuenta(String numero) throws OperacionInvalidaException {
        Cuenta cuenta = buscarCuenta(numero);
        if (cuenta == null) {
            throw new OperacionInvalidaException("No existe la cuenta " + numero + ".");
        }
        return cuenta;
    }

    private String siguienteNumeroCuenta(String prefijo) {
        int mayor = 0;
        for (Cuenta cuenta : getCuentas()) {
            mayor = Math.max(mayor, extraerConsecutivo(cuenta.getNumero(), prefijo));
        }
        return String.format("%s-%04d", prefijo, mayor + 1);
    }

    // ------------------------------------------------------------------ Prestamos y cuotas

    /**
     * Solicita un prestamo. Genera automaticamente una cuota por mes.
     *
     * @param cedula cedula del asociado
     * @param monto monto solicitado
     * @param plazoMeses plazo en meses
     * @param tasaAnual tasa anual en porcentaje
     * @param politica estrategia de calculo de interes
     * @return el prestamo creado
     * @throws OperacionInvalidaException si el asociado no existe, ya tiene un prestamo activo o un dato no es valido
     */
    public Prestamo solicitarPrestamo(String cedula, double monto, int plazoMeses, double tasaAnual,
            PoliticaInteres politica) throws OperacionInvalidaException {
        Asociado asociado = requerirAsociado(cedula);
        if (asociado.tienePrestamoActivo()) {
            throw new OperacionInvalidaException("El asociado ya tiene un prestamo activo ("
                    + asociado.getPrestamoActivo().getId() + "). Solo se permite uno a la vez.");
        }
        Prestamo prestamo = new Prestamo(siguienteIdPrestamo(), asociado, monto, plazoMeses, tasaAnual,
                politica, LocalDate.now());
        asociado.agregarPrestamo(prestamo);
        prestamos.add(prestamo);
        return prestamo;
    }

    /**
     * Busca un prestamo por id.
     *
     * @param id identificador
     * @return el prestamo, o null si no existe
     */
    public Prestamo buscarPrestamo(String id) {
        for (Prestamo prestamo : prestamos) {
            if (prestamo.getId().equalsIgnoreCase(id)) {
                return prestamo;
            }
        }
        return null;
    }

    /**
     * Devuelve todos los prestamos.
     *
     * @return lista no modificable de prestamos
     */
    public List<Prestamo> getPrestamos() {
        return Collections.unmodifiableList(prestamos);
    }

    /**
     * Devuelve solo los prestamos activos, ordenados por id.
     *
     * @return lista nueva con los prestamos activos
     */
    public List<Prestamo> getPrestamosActivos() {
        List<Prestamo> activos = new ArrayList<>();
        for (Prestamo prestamo : prestamos) {
            if (prestamo.estaActivo()) {
                activos.add(prestamo);
            }
        }
        activos.sort(Comparator.comparing(Prestamo::getId));
        return activos;
    }

    /**
     * Marca una cuota como pagada.
     *
     * @param idPrestamo id del prestamo
     * @param numeroCuota numero de la cuota
     * @throws OperacionInvalidaException si el prestamo o la cuota no existen o no se pueden pagar
     */
    public void pagarCuota(String idPrestamo, int numeroCuota) throws OperacionInvalidaException {
        requerirPrestamo(idPrestamo).pagarCuota(numeroCuota);
    }

    /**
     * Anula un prestamo y, con el, todas sus cuotas pendientes (regla 3).
     *
     * @param idPrestamo id del prestamo
     * @throws OperacionInvalidaException si el prestamo no existe o no esta activo
     */
    public void anularPrestamo(String idPrestamo) throws OperacionInvalidaException {
        requerirPrestamo(idPrestamo).anular();
    }

    private Prestamo requerirPrestamo(String id) throws OperacionInvalidaException {
        Prestamo prestamo = buscarPrestamo(id);
        if (prestamo == null) {
            throw new OperacionInvalidaException("No existe el prestamo " + id + ".");
        }
        return prestamo;
    }

    private String siguienteIdPrestamo() {
        int mayor = 0;
        for (Prestamo prestamo : prestamos) {
            mayor = Math.max(mayor, extraerConsecutivo(prestamo.getId(), "P"));
        }
        return String.format("P-%04d", mayor + 1);
    }

    // ------------------------------------------------------------------ Carga desde archivo

    /**
     * Reemplaza todos los datos con los leidos desde archivo. Lo usa el
     * gestor de persistencia al arrancar el programa.
     *
     * @param nuevasSucursales sucursales leidas
     * @param nuevosAsociados asociados leidos (ya enlazados a su sucursal y cuentas)
     * @param nuevosPrestamos prestamos leidos (ya con sus cuotas)
     */
    public void cargarDatos(List<Sucursal> nuevasSucursales, List<Asociado> nuevosAsociados,
            List<Prestamo> nuevosPrestamos) {
        sucursales.clear();
        asociados.clear();
        prestamos.clear();
        sucursales.addAll(nuevasSucursales);
        asociados.addAll(nuevosAsociados);
        prestamos.addAll(nuevosPrestamos);
    }

    /**
     * Extrae el numero de un identificador con formato PREFIJO-0001.
     *
     * @param id identificador completo
     * @param prefijo prefijo esperado
     * @return el consecutivo, o 0 si el formato no coincide
     */
    private static int extraerConsecutivo(String id, String prefijo) {
        String inicio = prefijo + "-";
        if (id == null || !id.toUpperCase().startsWith(inicio)) {
            return 0;
        }
        try {
            return Integer.parseInt(id.substring(inicio.length()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
