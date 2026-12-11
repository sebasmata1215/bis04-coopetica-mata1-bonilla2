package coopetica.vista;

import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.modelo.Prestamo;
import coopetica.modelo.Sucursal;
import coopetica.servicio.Cooperativa;
import coopetica.util.Formato;
import coopetica.util.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Pestania de los modulos 2 y 3: registrar, consultar, listar y buscar
 * asociados por cedula, y depositar o retirar aportes.
 *
 * @author Andres Bonilla Jimenez
 */
public class PanelAsociados extends PanelBase {

    private static final long serialVersionUID = 1L;
    private static final int COL_CEDULA = 1;

    private final JTextField txtCedula = new JTextField(14);
    private final JTextField txtNombre = new JTextField(22);
    private final JTextField txtNumero = new JTextField(10);
    private final JComboBox<Sucursal> cmbSucursal = new JComboBox<>();
    private final JTextField txtBuscar = new JTextField(14);
    private final JTextField txtMontoAporte = new JTextField(10);
    private final JTextArea txtDetalle = new JTextArea(8, 30);
    private final ModeloTablaSoloLectura modelo = new ModeloTablaSoloLectura(
            "Numero", "Cedula", "Nombre", "Sucursal", "Saldo aportes", "Cuentas", "Prestamo activo");
    private final JTable tabla = new JTable(modelo);

    /**
     * Crea la pestania de asociados y aportes.
     *
     * @param cooperativa logica de negocio
     * @param ventana ventana principal
     */
    public PanelAsociados(Cooperativa cooperativa, VentanaPrincipal ventana) {
        super(cooperativa, ventana);
        construir();
        refrescar();
    }

    private void construir() {
        // --- Registro
        JPanel registro = crearFormulario("Nuevo asociado");
        agregarCampo(registro, 0, "Cedula:", txtCedula);
        agregarCampo(registro, 1, "Nombre completo:", txtNombre);
        agregarCampo(registro, 2, "Numero de asociado:", txtNumero);
        agregarCampo(registro, 3, "Sucursal:", cmbSucursal);
        JButton btnRegistrar = new JButton("Registrar asociado");
        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filaBotones.add(btnRegistrar);
        agregarFilaCompleta(registro, 4, filaBotones);
        btnRegistrar.addActionListener(e -> registrar());

        // --- Busqueda
        JPanel busqueda = crearFormulario("Buscar por cedula");
        JButton btnBuscar = new JButton("Buscar");
        agregarCampo(busqueda, 0, "Cedula:", txtBuscar);
        agregarFilaCompleta(busqueda, 1, btnBuscar);
        btnBuscar.addActionListener(e -> buscar());
        txtBuscar.addActionListener(e -> buscar());

        // --- Aportes
        JPanel aportes = crearFormulario("Aportes del asociado seleccionado");
        JButton btnDepositar = new JButton("Depositar aporte");
        JButton btnRetirar = new JButton("Retirar aporte");
        agregarCampo(aportes, 0, "Monto:", txtMontoAporte);
        JPanel botonesAporte = new JPanel(new GridLayout(1, 2, 6, 0));
        botonesAporte.add(btnDepositar);
        botonesAporte.add(btnRetirar);
        agregarFilaCompleta(aportes, 1, botonesAporte);
        btnDepositar.addActionListener(e -> moverAporte(true));
        btnRetirar.addActionListener(e -> moverAporte(false));

        JPanel derecha = new JPanel(new GridLayout(2, 1, 0, 8));
        derecha.add(busqueda);
        derecha.add(aportes);

        JPanel norte = new JPanel(new BorderLayout(10, 0));
        norte.add(registro, BorderLayout.CENTER);
        norte.add(derecha, BorderLayout.EAST);
        add(norte, BorderLayout.NORTH);

        // --- Tabla y detalle
        txtDetalle.setEditable(false);
        txtDetalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollDetalle = new JScrollPane(txtDetalle);
        scrollDetalle.setBorder(BorderFactory.createTitledBorder("Consulta del asociado"));
        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                envolverTabla(tabla, "Asociados registrados"), scrollDetalle);
        division.setResizeWeight(0.65);
        add(division, BorderLayout.CENTER);

        // Al seleccionar una fila se muestra el detalle del asociado.
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalle();
            }
        });
    }

    private void registrar() {
        final String cedula = txtCedula.getText();
        final String nombre = txtNombre.getText();
        final String numero = txtNumero.getText();
        Sucursal sucursal = (Sucursal) cmbSucursal.getSelectedItem();
        final String codigo = sucursal == null ? null : sucursal.getCodigo();
        if (ejecutar(() -> getCooperativa().registrarAsociado(cedula, nombre, numero, codigo),
                "Asociado registrado.")) {
            txtCedula.setText("");
            txtNombre.setText("");
            txtNumero.setText(getCooperativa().siguienteNumeroAsociado());
        }
    }

    private void buscar() {
        String cedula = txtBuscar.getText().replace("-", "").trim();
        if (cedula.isEmpty()) {
            mostrarError("Escriba la cedula a buscar.");
            return;
        }
        Asociado asociado = getCooperativa().buscarAsociadoPorCedula(cedula);
        if (asociado == null) {
            mostrarError("No hay ningun asociado con la cedula " + cedula + ".");
            return;
        }
        tabla.getRowSorter().setSortKeys(null);
        seleccionarFila(tabla, COL_CEDULA, asociado.getCedula());
    }

    private void moverAporte(boolean depositar) {
        final String cedula = valorSeleccionado(tabla, COL_CEDULA);
        if (cedula == null) {
            mostrarError("Seleccione un asociado en la tabla.");
            return;
        }
        final String texto = txtMontoAporte.getText();
        boolean ok = ejecutar(() -> {
            double monto = Validador.parsearDecimal(texto, "Monto");
            if (depositar) {
                getCooperativa().depositarAporte(cedula, monto);
            } else {
                getCooperativa().retirarAporte(cedula, monto);
            }
        }, depositar ? "Aporte depositado." : "Aporte retirado.");
        if (ok) {
            txtMontoAporte.setText("");
            seleccionarFila(tabla, COL_CEDULA, cedula);
        }
    }

    private void mostrarDetalle() {
        String cedula = valorSeleccionado(tabla, COL_CEDULA);
        Asociado a = cedula == null ? null : getCooperativa().buscarAsociadoPorCedula(cedula);
        if (a == null) {
            txtDetalle.setText("Seleccione un asociado para ver su informacion.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Nombre:        ").append(a.getNombre()).append('\n');
        sb.append("Cedula:        ").append(a.getCedula()).append('\n');
        sb.append("No. asociado:  ").append(a.getNumeroAsociado()).append('\n');
        sb.append("Sucursal:      ").append(a.getSucursal()).append('\n');
        sb.append("Aportes:       ").append(Formato.colones(a.getSaldoAportes())).append("\n\n");
        sb.append("Cuentas (").append(a.getCuentas().size()).append("):\n");
        for (Cuenta cuenta : a.getCuentas()) {
            sb.append("  ").append(cuenta.getNumero()).append("  ").append(cuenta.getTipo())
                    .append("  ").append(Formato.colones(cuenta.getSaldo())).append('\n');
        }
        Prestamo activo = a.getPrestamoActivo();
        sb.append("\nPrestamo activo: ");
        sb.append(activo == null ? "ninguno" : activo.getId() + " - saldo "
                + Formato.colones(activo.getSaldoPendiente()));
        txtDetalle.setText(sb.toString());
        txtDetalle.setCaretPosition(0);
    }

    @Override
    public void refrescar() {
        Object seleccion = cmbSucursal.getSelectedItem();
        DefaultComboBoxModel<Sucursal> modeloCombo = new DefaultComboBoxModel<>();
        for (Sucursal s : getCooperativa().getSucursales()) {
            modeloCombo.addElement(s);
        }
        cmbSucursal.setModel(modeloCombo);
        if (seleccion != null) {
            cmbSucursal.setSelectedItem(seleccion);
        }
        if (txtNumero.getText().trim().isEmpty()
                || getCooperativa().buscarAsociadoPorNumero(txtNumero.getText().trim()) != null) {
            txtNumero.setText(getCooperativa().siguienteNumeroAsociado());
        }

        String cedulaSeleccionada = valorSeleccionado(tabla, COL_CEDULA);
        modelo.limpiar();
        for (Asociado a : getCooperativa().getAsociados()) {
            Prestamo activo = a.getPrestamoActivo();
            modelo.addRow(new Object[]{
                a.getNumeroAsociado(), a.getCedula(), a.getNombre(), a.getSucursal().getNombre(),
                Formato.colones(a.getSaldoAportes()), a.getCuentas().size(),
                activo == null ? "-" : activo.getId()
            });
        }
        if (cedulaSeleccionada != null) {
            seleccionarFila(tabla, COL_CEDULA, cedulaSeleccionada);
        }
        mostrarDetalle();
    }

    @Override
    public String getTitulo() {
        return "Asociados y aportes";
    }
}
