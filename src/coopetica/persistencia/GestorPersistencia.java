package coopetica.persistencia;

import coopetica.excepciones.OperacionInvalidaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.CuentaAhorro;
import coopetica.modelo.CuentaCorriente;
import coopetica.modelo.Cuota;
import coopetica.modelo.EstadoCuota;
import coopetica.modelo.EstadoPrestamo;
import coopetica.modelo.Persistible;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import coopetica.servicio.Cooperativa;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda y recupera toda la informacion del sistema en archivos de texto
 * (modulo 7).
 *
 * <p>Aplica el <b>patron Singleton</b>: solo existe una instancia, que se
 * obtiene con {@link #getInstancia()}. Tiene sentido porque los archivos de
 * datos son un recurso unico; si hubiera dos gestores escribiendo a la vez
 * podrian sobrescribirse los cambios.</p>
 *
 * <p>Usa {@link File} para verificar y crear la carpeta y los archivos al
 * arrancar, y {@link BufferedReader} / {@link BufferedWriter} con
 * try-with-resources para leer y escribir.</p>
 *
 * <p>Formato de los archivos (un registro por linea, campos separados por ";"):</p>
 * <ul>
 *   <li>sucursales.txt: codigo;nombre</li>
 *   <li>asociados.txt: cedula;numero;nombre;codigoSucursal;saldoAportes</li>
 *   <li>cuentas.txt: tipo(AH|CC);numero;cedula;saldo;fechaApertura;tasaOLimite</li>
 *   <li>prestamos.txt: id;cedula;monto;plazo;tasa;politica;fecha;estado</li>
 *   <li>cuotas.txt: idPrestamo;numero;monto;fechaVencimiento;estado</li>
 * </ul>
 *
 * @author Andres Bonilla Jimenez
 */
public final class GestorPersistencia {

    /** Carpeta de datos por defecto, relativa a la carpeta del proyecto. */
    public static final String CARPETA_POR_DEFECTO = "datos";

    static final String ARCHIVO_SUCURSALES = "sucursales.txt";
    static final String ARCHIVO_ASOCIADOS = "asociados.txt";
    static final String ARCHIVO_CUENTAS = "cuentas.txt";
    static final String ARCHIVO_PRESTAMOS = "prestamos.txt";
    static final String ARCHIVO_CUOTAS = "cuotas.txt";

    private static final String[] ARCHIVOS = {
        ARCHIVO_SUCURSALES, ARCHIVO_ASOCIADOS, ARCHIVO_CUENTAS, ARCHIVO_PRESTAMOS, ARCHIVO_CUOTAS
    };

    private static GestorPersistencia instancia;

    private File carpetaDatos;
    private final List<String> advertencias;

    /** Constructor privado: nadie fuera de esta clase puede crear instancias. */
    private GestorPersistencia() {
        carpetaDatos = new File(CARPETA_POR_DEFECTO);
        advertencias = new ArrayList<>();
    }

    /**
     * Devuelve la unica instancia del gestor, creandola la primera vez.
     *
     * @return la instancia del gestor
     */
    public static synchronized GestorPersistencia getInstancia() {
        if (instancia == null) {
            instancia = new GestorPersistencia();
        }
        return instancia;
    }

    /**
     * Cambia la carpeta donde se guardan los datos (lo usan las pruebas).
     *
     * @param carpeta nueva carpeta de datos
     */
    public void setCarpetaDatos(File carpeta) {
        this.carpetaDatos = carpeta;
    }

    /**
     * Devuelve la carpeta de datos actual.
     *
     * @return la carpeta de datos
     */
    public File getCarpetaDatos() {
        return carpetaDatos;
    }

    /**
     * Devuelve los problemas encontrados en la ultima carga (lineas danadas
     * que se saltaron).
     *
     * @return lista de advertencias
     */
    public List<String> getAdvertencias() {
        return new ArrayList<>(advertencias);
    }

    /**
     * Verifica que existan la carpeta y los archivos de datos y los crea si
     * faltan. Se llama al arrancar el programa.
     *
     * @throws IOException si no se puede crear la carpeta o algun archivo
     */
    public void inicializarArchivos() throws IOException {
        if (!carpetaDatos.exists() && !carpetaDatos.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta de datos: " + carpetaDatos.getAbsolutePath());
        }
        if (!carpetaDatos.isDirectory()) {
            throw new IOException(carpetaDatos.getAbsolutePath() + " existe pero no es una carpeta.");
        }
        for (String nombre : ARCHIVOS) {
            File archivo = new File(carpetaDatos, nombre);
            if (!archivo.exists() && !archivo.createNewFile()) {
                throw new IOException("No se pudo crear el archivo " + archivo.getAbsolutePath());
            }
        }
    }

    // ------------------------------------------------------------------ Guardar

    /**
     * Guarda toda la informacion de la cooperativa en los archivos.
     *
     * @param cooperativa cooperativa con los datos a guardar
     * @throws IOException si ocurre un error de escritura
     */
    public void guardar(Cooperativa cooperativa) throws IOException {
        inicializarArchivos();
        List<Cuota> cuotas = new ArrayList<>();
        for (Prestamo prestamo : cooperativa.getPrestamos()) {
            cuotas.addAll(prestamo.getCuotas());
        }
        escribirRegistros(ARCHIVO_SUCURSALES, cooperativa.getSucursales());
        escribirRegistros(ARCHIVO_ASOCIADOS, cooperativa.getAsociados());
        escribirRegistros(ARCHIVO_CUENTAS, cooperativa.getCuentas());
        escribirRegistros(ARCHIVO_PRESTAMOS, cooperativa.getPrestamos());
        escribirRegistros(ARCHIVO_CUOTAS, cuotas);
    }

    /**
     * Escribe una lista de objetos persistibles, uno por linea. Gracias a la
     * interfaz {@link Persistible} sirve para cualquier clase del modelo.
     *
     * @param nombreArchivo archivo dentro de la carpeta de datos
     * @param registros objetos a escribir
     * @throws IOException si ocurre un error de escritura
     */
    private void escribirRegistros(String nombreArchivo, List<? extends Persistible> registros) throws IOException {
        File archivo = new File(carpetaDatos, nombreArchivo);
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {
            for (Persistible registro : registros) {
                escritor.write(registro.aLineaArchivo());
                escritor.newLine();
            }
        }
    }

    /**
     * Guarda el texto de un reporte en el archivo que eligio la persona usuaria.
     *
     * @param destino archivo destino
     * @param contenido texto del reporte
     * @throws IOException si ocurre un error de escritura
     */
    public void guardarTexto(File destino, String contenido) throws IOException {
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            escritor.write(contenido);
        }
    }

    // ------------------------------------------------------------------ Cargar

    /**
     * Lee todos los archivos y reconstruye la cooperativa con sus relaciones.
     * Las lineas danadas se saltan y se anotan en {@link #getAdvertencias()}.
     *
     * @return la cooperativa con los datos recuperados
     * @throws IOException si ocurre un error de lectura
     */
    public Cooperativa cargar() throws IOException {
        inicializarArchivos();
        advertencias.clear();

        Map<String, Sucursal> sucursales = new HashMap<>();
        List<Sucursal> listaSucursales = new ArrayList<>();
        for (String[] campos : leerRegistros(ARCHIVO_SUCURSALES, 2)) {
            Sucursal sucursal = new Sucursal(campos[0], campos[1]);
            sucursales.put(sucursal.getCodigo().toUpperCase(), sucursal);
            listaSucursales.add(sucursal);
        }

        Map<String, Asociado> asociados = new HashMap<>();
        List<Asociado> listaAsociados = new ArrayList<>();
        for (String[] campos : leerRegistros(ARCHIVO_ASOCIADOS, 5)) {
            Sucursal sucursal = sucursales.get(campos[3].toUpperCase());
            Double saldo = convertirDecimal(campos[4]);
            if (sucursal == null || saldo == null || asociados.containsKey(campos[0])) {
                advertencias.add(ARCHIVO_ASOCIADOS + ": se omitio el asociado " + campos[0]
                        + " (sucursal inexistente, saldo invalido o cedula repetida).");
                continue;
            }
            Asociado asociado = new Asociado(campos[0], campos[1], campos[2], sucursal, saldo);
            sucursal.agregarAsociado(asociado);
            asociados.put(asociado.getCedula(), asociado);
            listaAsociados.add(asociado);
        }

        for (String[] campos : leerRegistros(ARCHIVO_CUENTAS, 6)) {
            Cuenta cuenta = crearCuenta(campos, asociados);
            if (cuenta != null) {
                cuenta.getTitular().agregarCuenta(cuenta);
            }
        }

        Map<String, Prestamo> prestamos = new HashMap<>();
        List<Prestamo> listaPrestamos = new ArrayList<>();
        for (String[] campos : leerRegistros(ARCHIVO_PRESTAMOS, 8)) {
            Prestamo prestamo = crearPrestamo(campos, asociados);
            if (prestamo == null) {
                continue;
            }
            try {
                prestamo.getAsociado().agregarPrestamo(prestamo);
                prestamos.put(prestamo.getId().toUpperCase(), prestamo);
                listaPrestamos.add(prestamo);
            } catch (OperacionInvalidaException e) {
                advertencias.add(ARCHIVO_PRESTAMOS + ": " + e.getMessage());
            }
        }

        for (String[] campos : leerRegistros(ARCHIVO_CUOTAS, 5)) {
            Prestamo prestamo = prestamos.get(campos[0].toUpperCase());
            if (prestamo == null) {
                advertencias.add(ARCHIVO_CUOTAS + ": cuota de un prestamo inexistente (" + campos[0] + ").");
                continue;
            }
            try {
                prestamo.restaurarCuota(Integer.parseInt(campos[1]), Double.parseDouble(campos[2]),
                        LocalDate.parse(campos[3]), EstadoCuota.valueOf(campos[4]));
            } catch (NumberFormatException | DateTimeParseException e) {
                advertencias.add(ARCHIVO_CUOTAS + ": linea invalida (" + String.join(";", campos) + ").");
            } catch (IllegalArgumentException e) {
                advertencias.add(ARCHIVO_CUOTAS + ": estado de cuota desconocido (" + campos[4] + ").");
            }
        }

        Cooperativa cooperativa = new Cooperativa();
        cooperativa.cargarDatos(listaSucursales, listaAsociados, listaPrestamos);
        return cooperativa;
    }

    /**
     * Lee un archivo linea por linea y separa los campos. Las lineas vacias
     * se ignoran y las que no tienen la cantidad de campos esperada se anotan
     * como advertencia.
     *
     * @param nombreArchivo archivo dentro de la carpeta de datos
     * @param camposEsperados cantidad de campos que debe tener cada linea
     * @return lista de registros, cada uno como arreglo de campos
     * @throws IOException si ocurre un error de lectura
     */
    private List<String[]> leerRegistros(String nombreArchivo, int camposEsperados) throws IOException {
        List<String[]> registros = new ArrayList<>();
        File archivo = new File(carpetaDatos, nombreArchivo);
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            int numeroLinea = 0;
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (linea.trim().isEmpty()) {
                    continue;
                }
                String[] campos = linea.split(";", -1);
                if (campos.length != camposEsperados) {
                    advertencias.add(nombreArchivo + " linea " + numeroLinea + ": se esperaban "
                            + camposEsperados + " campos y hay " + campos.length + ".");
                    continue;
                }
                for (int i = 0; i < campos.length; i++) {
                    campos[i] = campos[i].trim();
                }
                registros.add(campos);
            }
        }
        return registros;
    }

    private Cuenta crearCuenta(String[] campos, Map<String, Asociado> asociados) {
        Asociado titular = asociados.get(campos[2]);
        if (titular == null) {
            advertencias.add(ARCHIVO_CUENTAS + ": la cuenta " + campos[1] + " tiene un titular inexistente.");
            return null;
        }
        try {
            double saldo = Double.parseDouble(campos[3]);
            LocalDate fecha = LocalDate.parse(campos[4]);
            double extra = Double.parseDouble(campos[5]);
            if (CuentaAhorro.PREFIJO.equals(campos[0])) {
                return new CuentaAhorro(campos[1], titular, saldo, fecha, extra);
            } else if (CuentaCorriente.PREFIJO.equals(campos[0])) {
                return new CuentaCorriente(campos[1], titular, saldo, fecha, extra);
            }
            advertencias.add(ARCHIVO_CUENTAS + ": tipo de cuenta desconocido (" + campos[0] + ").");
        } catch (NumberFormatException | DateTimeParseException e) {
            advertencias.add(ARCHIVO_CUENTAS + ": datos invalidos en la cuenta " + campos[1] + ".");
        }
        return null;
    }

    private Prestamo crearPrestamo(String[] campos, Map<String, Asociado> asociados) {
        Asociado asociado = asociados.get(campos[1]);
        if (asociado == null) {
            advertencias.add(ARCHIVO_PRESTAMOS + ": el prestamo " + campos[0] + " tiene un asociado inexistente.");
            return null;
        }
        try {
            return new Prestamo(campos[0], asociado, Double.parseDouble(campos[2]), Integer.parseInt(campos[3]),
                    Double.parseDouble(campos[4]), campos[5], LocalDate.parse(campos[6]),
                    EstadoPrestamo.valueOf(campos[7]));
        } catch (NumberFormatException | DateTimeParseException e) {
            advertencias.add(ARCHIVO_PRESTAMOS + ": datos invalidos en el prestamo " + campos[0] + ".");
        } catch (IllegalArgumentException e) {
            advertencias.add(ARCHIVO_PRESTAMOS + ": estado desconocido en el prestamo " + campos[0] + ".");
        }
        return null;
    }

    /**
     * Convierte un texto en numero sin lanzar excepcion.
     *
     * @param texto texto leido del archivo
     * @return el numero, o null si el texto no es un numero valido
     */
    private static Double convertirDecimal(String texto) {
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
