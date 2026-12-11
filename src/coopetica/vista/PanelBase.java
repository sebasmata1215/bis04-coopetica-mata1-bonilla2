package coopetica.vista;

import coopetica.excepciones.OperacionInvalidaException;
import coopetica.servicio.Cooperativa;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/**
 * Clase <b>abstracta</b> base de todas las pestanias de la ventana principal.
 * Reune lo que todas comparten: acceso a la cooperativa, manejo de errores,
 * mensajes y ayudas para armar formularios.
 *
 * <p><b>Polimorfismo:</b> la ventana principal guarda todas las pestanias como
 * {@code PanelBase} y llama a {@link #refrescar()}; cada pestania actualiza
 * sus propias tablas.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public abstract class PanelBase extends JPanel {

    private static final long serialVersionUID = 1L;

    private final transient Cooperativa cooperativa;
    private final VentanaPrincipal ventana;

    /**
     * Constructor que usan las pestanias hijas.
     *
     * @param cooperativa logica de negocio
     * @param ventana ventana principal, para guardar los cambios
     */
    protected PanelBase(Cooperativa cooperativa, VentanaPrincipal ventana) {
        super(new BorderLayout(10, 10));
        this.cooperativa = cooperativa;
        this.ventana = ventana;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /**
     * Devuelve la cooperativa con la que trabaja el panel.
     *
     * @return la cooperativa
     */
    protected Cooperativa getCooperativa() {
        return cooperativa;
    }

    /** Vuelve a cargar las tablas y listas del panel con los datos actuales. */
    public abstract void refrescar();

    /**
     * Titulo de la pestania.
     *
     * @return el titulo
     */
    public abstract String getTitulo();

    /**
     * Ejecuta una accion de negocio: si sale bien guarda en archivo, refresca
     * todas las pestanias y muestra el mensaje de exito; si falla muestra el
     * error sin cerrar el programa.
     *
     * @param accion accion a ejecutar
     * @param mensajeExito mensaje a mostrar si todo sale bien (null para no mostrar)
     * @return true si la accion se completo
     */
    protected boolean ejecutar(AccionNegocio accion, String mensajeExito) {
        try {
            accion.ejecutar();
            ventana.guardarCambios();
            ventana.refrescarTodo();
            if (mensajeExito != null) {
                ventana.mostrarEstado(mensajeExito);
                JOptionPane.showMessageDialog(this, mensajeExito, "Listo", JOptionPane.INFORMATION_MESSAGE);
            }
            return true;
        } catch (OperacionInvalidaException e) {
            mostrarError(e.getMessage());
            return false;
        }
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param mensaje texto del error
     */
    protected void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Pide confirmacion con botones Si / No.
     *
     * @param pregunta pregunta a mostrar
     * @return true si la persona eligio Si
     */
    protected boolean confirmar(String pregunta) {
        return JOptionPane.showConfirmDialog(this, pregunta, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Crea un panel vacio con GridBagLayout y un borde con titulo, para formularios.
     *
     * @param titulo titulo del recuadro
     * @return el panel de formulario
     */
    protected static JPanel crearFormulario(String titulo) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(titulo));
        return panel;
    }

    /**
     * Agrega una fila "etiqueta: campo" a un formulario.
     *
     * @param formulario panel creado con {@link #crearFormulario(String)}
     * @param fila numero de fila (0, 1, 2...)
     * @param etiqueta texto de la etiqueta
     * @param campo componente del campo
     */
    protected static void agregarCampo(JPanel formulario, int fila, String etiqueta, JComponent campo) {
        agregarCampo(formulario, fila, new JLabel(etiqueta), campo);
    }

    /**
     * Agrega una fila "etiqueta: campo" usando una etiqueta ya creada, para
     * poder cambiar su texto despues.
     *
     * @param formulario panel creado con {@link #crearFormulario(String)}
     * @param fila numero de fila (0, 1, 2...)
     * @param etiqueta etiqueta ya creada
     * @param campo componente del campo
     */
    protected static void agregarCampo(JPanel formulario, int fila, JLabel etiqueta, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.gridy = fila;
        c.gridx = 0;
        c.anchor = GridBagConstraints.LINE_END;
        formulario.add(etiqueta, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.LINE_START;
        formulario.add(campo, c);
    }

    /**
     * Agrega un componente que ocupa las dos columnas de un formulario (por
     * ejemplo una fila de botones).
     *
     * @param formulario panel de formulario
     * @param fila numero de fila
     * @param componente componente a agregar
     */
    protected static void agregarFilaCompleta(JPanel formulario, int fila, JComponent componente) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 6, 4, 6);
        c.gridy = fila;
        c.gridx = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(componente, c);
    }

    /**
     * Crea una tabla de solo lectura con seleccion de una sola fila, dentro de un scroll.
     *
     * @param tabla tabla ya creada con su modelo
     * @param titulo titulo del recuadro
     * @return el scroll que contiene la tabla
     */
    protected static JScrollPane envolverTabla(JTable tabla, String titulo) {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.setRowHeight(22);
        tabla.getTableHeader().setFont(tabla.getTableHeader().getFont().deriveFont(Font.BOLD));
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder(titulo));
        return scroll;
    }

    /**
     * Devuelve el valor de una columna de la fila seleccionada, considerando
     * que la tabla puede estar ordenada.
     *
     * @param tabla tabla a consultar
     * @param columnaModelo indice de columna en el modelo
     * @return el valor como texto, o null si no hay fila seleccionada
     */
    protected static String valorSeleccionado(JTable tabla, int columnaModelo) {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return null;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        Object valor = tabla.getModel().getValueAt(filaModelo, columnaModelo);
        return valor == null ? null : valor.toString();
    }

    /**
     * Selecciona la fila cuya columna indicada tenga el valor buscado.
     *
     * @param tabla tabla donde buscar
     * @param columnaModelo indice de columna en el modelo
     * @param valor valor a buscar
     * @return true si se encontro y selecciono la fila
     */
    protected static boolean seleccionarFila(JTable tabla, int columnaModelo, String valor) {
        for (int fila = 0; fila < tabla.getModel().getRowCount(); fila++) {
            if (String.valueOf(tabla.getModel().getValueAt(fila, columnaModelo)).equalsIgnoreCase(valor)) {
                int filaVista = tabla.convertRowIndexToView(fila);
                tabla.setRowSelectionInterval(filaVista, filaVista);
                tabla.scrollRectToVisible(tabla.getCellRect(filaVista, 0, true));
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return getTitulo();
    }
}
