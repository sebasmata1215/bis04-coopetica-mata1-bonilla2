package coopetica.util;

import coopetica.excepciones.OperacionInvalidaException;

/**
 * Reune las validaciones de entrada que usa todo el sistema. Toda entrada
 * de datos que viene de la interfaz pasa por aqui antes de usarse.
 *
 * <p>Es una clase de utilidad: solo tiene metodos estaticos y no se puede
 * instanciar.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public final class Validador {

    /** Separador de campos en los archivos de datos; no se permite dentro de un texto. */
    public static final String SEPARADOR = ";";

    private Validador() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * Verifica que un texto no este vacio ni contenga el separador de archivos.
     *
     * @param valor texto ingresado
     * @param campo nombre del campo, para el mensaje de error
     * @return el texto sin espacios al inicio ni al final
     * @throws OperacionInvalidaException si el texto esta vacio o contiene ";"
     */
    public static String requerirTexto(String valor, String campo) throws OperacionInvalidaException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new OperacionInvalidaException("El campo \"" + campo + "\" es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.contains(SEPARADOR)) {
            throw new OperacionInvalidaException("El campo \"" + campo + "\" no puede contener el caracter ';'.");
        }
        return limpio;
    }

    /**
     * Valida y normaliza una cedula costarricense. Se eliminan guiones y
     * espacios y se exige que queden entre 9 y 12 digitos (cedula fisica,
     * juridica o DIMEX).
     *
     * @param cedula cedula tal como la escribio la persona usuaria
     * @return la cedula solo con digitos
     * @throws OperacionInvalidaException si la cedula no tiene un formato valido
     */
    public static String validarCedula(String cedula) throws OperacionInvalidaException {
        String limpia = requerirTexto(cedula, "Cedula").replace("-", "").replace(" ", "");
        if (!limpia.matches("\\d{9,12}")) {
            throw new OperacionInvalidaException("La cedula debe tener entre 9 y 12 digitos (sin letras).");
        }
        return limpia;
    }

    /**
     * Convierte un texto en un monto decimal. Acepta coma o punto como
     * separador decimal.
     *
     * @param texto texto ingresado
     * @param campo nombre del campo, para el mensaje de error
     * @return el monto convertido
     * @throws OperacionInvalidaException si el texto no es un numero valido
     */
    public static double parsearDecimal(String texto, String campo) throws OperacionInvalidaException {
        String limpio = requerirTexto(texto, campo).replace(",", ".");
        try {
            double valor = Double.parseDouble(limpio);
            if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                throw new OperacionInvalidaException("El campo \"" + campo + "\" debe ser un numero valido.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new OperacionInvalidaException("El campo \"" + campo + "\" debe ser un numero (ejemplo: 15000.50).", e);
        }
    }

    /**
     * Convierte un texto en un numero entero.
     *
     * @param texto texto ingresado
     * @param campo nombre del campo, para el mensaje de error
     * @return el entero convertido
     * @throws OperacionInvalidaException si el texto no es un entero valido
     */
    public static int parsearEntero(String texto, String campo) throws OperacionInvalidaException {
        String limpio = requerirTexto(texto, campo);
        try {
            return Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new OperacionInvalidaException("El campo \"" + campo + "\" debe ser un numero entero.", e);
        }
    }

    /**
     * Aplica la regla de negocio 4: no se permiten depositos ni retiros de
     * monto cero o negativo.
     *
     * @param monto monto de la operacion
     * @throws OperacionInvalidaException si el monto es cero o negativo
     */
    public static void validarMontoPositivo(double monto) throws OperacionInvalidaException {
        if (monto <= 0) {
            throw new OperacionInvalidaException("El monto debe ser mayor que cero.");
        }
    }

    /**
     * Verifica que un valor no sea negativo (por ejemplo un saldo inicial o una tasa).
     *
     * @param valor valor a revisar
     * @param campo nombre del campo, para el mensaje de error
     * @throws OperacionInvalidaException si el valor es negativo
     */
    public static void validarNoNegativo(double valor, String campo) throws OperacionInvalidaException {
        if (valor < 0) {
            throw new OperacionInvalidaException("El campo \"" + campo + "\" no puede ser negativo.");
        }
    }

    /**
     * Redondea un monto a dos decimales (colones y centimos).
     *
     * @param monto monto a redondear
     * @return el monto con dos decimales
     */
    public static double redondear(double monto) {
        return Math.round(monto * 100.0) / 100.0;
    }
}
