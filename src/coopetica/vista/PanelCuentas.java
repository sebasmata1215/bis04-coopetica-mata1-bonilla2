package coopetica.vista;

import coopetica.modelo.Asociado;
import coopetica.modelo.Cuenta;
import coopetica.servicio.Cooperativa;
import coopetica.util.Formato;
import coopetica.util.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Pestania del modulo 4: abrir cuentas de ahorro y corrientes, consultar
 * saldo, depositar y retirar.
 *
 * @author Andres Bonilla Jimenez
 */
public class PanelCuentas extends PanelBase {

    private static final long serialVersionUID = 1L;
    private static final int COL_NUMERO = 0;

    private final JComboBox<Asociado> cmbAsociado = new JComboBox<>();
    private final JRadioButton rbAhorro = new JRadioButton("Ahorro", true);
    private final JRadioButton rbCorriente = new JRadioButton("Corriente");
    private final JTextField txtSaldoInicial = new JTextField("0", 10);
    private final JLabel lblExtra = new JLabel("Tasa anual (%):");
    private final JTextField txtExtra = new JTextField("4", 10);
    private final JTextField txtMonto = new JTextField(10);
    private final JLabel lblSaldo = new JLabel("Seleccione una cuenta en la tabla.");
    private final ModeloTablaSoloLectura modelo = new ModeloTablaSoloLectura(
            "Numero", "Tipo", "Titular", "Cedula", "Saldo", "Disponible", "Interes mensual", "Apertura");
    private final JTable tabla = new JTable(modelo);

    /**
     * Crea la pestania de cuentas.
     *
     * @param cooperativa logica de negocio
     * @param ventana ventana principal
     */
    public PanelCuentas(Cooperativa cooperativa, VentanaPrincipal ventana) {
        super(cooperativa, ventana);
        construir();
        refrescar();
    }

    private void construir() {
        // --- Apertura
        JPanel apertura = crearFormulario("Abrir cuenta");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbAhorro);
        grupo.add(rbCorriente);
        JPanel tipos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tipos.add(rbAhorro);
        tipos.add(rbCorriente);
        agregarCampo(apertura, 0, "Asociado:", cmbAsociado);
        agregarCampo(apertura, 1, "Tipo de cuenta:", tipos);
        agregarCampo(apertura, 2, "Saldo inicial:", txtSaldoInicial);
        // Esta etiqueta cambia segun el tipo de cuenta elegido.
        agregarCampo(apertura, 3, lblExtra, txtExtra);
        JButton btnAbrir = new JButton("Abrir cuenta");
        JPanel filaAbrir = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filaAbrir.add(btnAbrir);
        agregarFilaCompleta(apertura, 4, filaAbrir);

        // Al cambiar el tipo cambia la etiqueta y el valor sugerido.
        rbAhorro.addActionListener(e -> cambiarTipo());
        rbCorriente.addActionListener(e -> cambiarTipo());
        btnAbrir.addActionListener(e -> abrirCuenta());

        // --- Movimientos
        JPanel movimientos = crearFormulario("Movimientos de la cuenta seleccionada");
        lblSaldo.setFont(lblSaldo.getFont().deriveFont(Font.BOLD, 14f));
        agregarFilaCompleta(movimientos, 0, lblSaldo);
        agregarCampo(movimientos, 1, "Monto:", txtMonto);
        JButton btnDepositar = new JButton("Depositar");
        JButton btnRetirar = new JButton("Retirar");
        JPanel botones = new JPanel(new GridLayout(1, 2, 6, 0));
        botones.add(btnDepositar);
        botones.add(btnRetirar);
        agregarFilaCompleta(movimientos, 2, botones);
        btnDepositar.addActionListener(e -> mover(true));
        btnRetirar.addActionListener(e -> mover(false));

        JPanel norte = new JPanel(new GridLayout(1, 2, 10, 0));
        norte.add(apertura);
        norte.add(movimientos);
        add(norte, BorderLayout.NORTH);
        add(envolverTabla(tabla, "Cuentas"), BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarSaldo();
            }
        });
    }

    private void cambiarTipo() {
        if (rbAhorro.isSelected()) {
            lblExtra.setText("Tasa anual (%):");
            txtExtra.setText("4");
        } else {
            lblExtra.setText("Limite de sobregiro:");
            txtExtra.setText("50000");
        }
    }

    private void abrirCuenta() {
        Asociado asociado = (Asociado) cmbAsociado.getSelectedItem();
        if (asociado == null) {
            mostrarError("Primero registre un asociado.");
            return;
        }
        final String cedula = asociado.getCedula();
        final String textoSaldo = txtSaldoInicial.getText();
        final String textoExtra = txtExtra.getText();
        final boolean ahorro = rbAhorro.isSelected();
        final String[] numeroCreado = new String[1];
        boolean ok = ejecutar(() -> {
            double saldo = Validador.parsearDecimal(textoSaldo, "Saldo inicial");
            double extra = Validador.parsearDecimal(textoExtra, lblExtra.getText().replace(":", ""));
            Cuenta cuenta = ahorro
                    ? getCooperativa().abrirCuentaAhorro(cedula, saldo, extra)
                    : getCooperativa().abrirCuentaCorriente(cedula, saldo, extra);
            numeroCreado[0] = cuenta.getNumero();
        }, null);
        if (ok) {
            seleccionarFila(tabla, COL_NUMERO, numeroCreado[0]);
            mostrarMensajeExito("Cuenta " + numeroCreado[0] + " abierta.");
            txtSaldoInicial.setText("0");
        }
    }

    private void mostrarMensajeExito(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Listo", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mover(boolean depositar) {
        final String numero = valorSeleccionado(tabla, COL_NUMERO);
        if (numero == null) {
            mostrarError("Seleccione una cuenta en la tabla.");
            return;
        }
        final String texto = txtMonto.getText();
        boolean ok = ejecutar(() -> {
            double monto = Validador.parsearDecimal(texto, "Monto");
            if (depositar) {
                getCooperativa().depositarEnCuenta(numero, monto);
            } else {
                getCooperativa().retirarDeCuenta(numero, monto);
            }
        }, depositar ? "Deposito realizado." : "Retiro realizado.");
        if (ok) {
            txtMonto.setText("");
            seleccionarFila(tabla, COL_NUMERO, numero);
        }
    }

    private void mostrarSaldo() {
        String numero = valorSeleccionado(tabla, COL_NUMERO);
        Cuenta cuenta = numero == null ? null : getCooperativa().buscarCuenta(numero);
        if (cuenta == null) {
            lblSaldo.setText("Seleccione una cuenta en la tabla.");
        } else {
            lblSaldo.setText(cuenta.getNumero() + " | Saldo: " + Formato.colones(cuenta.getSaldo())
                    + " | Disponible: " + Formato.colones(cuenta.getDisponible()));
        }
    }

    @Override
    public void refrescar() {
        Object seleccion = cmbAsociado.getSelectedItem();
        DefaultComboBoxModel<Asociado> modeloCombo = new DefaultComboBoxModel<>();
        for (Asociado a : getCooperativa().getAsociados()) {
            modeloCombo.addElement(a);
        }
        cmbAsociado.setModel(modeloCombo);
        if (seleccion != null) {
            cmbAsociado.setSelectedItem(seleccion);
        }

        String numeroSeleccionado = valorSeleccionado(tabla, COL_NUMERO);
        modelo.limpiar();
        for (Cuenta c : getCooperativa().getCuentas()) {
            // Llamadas polimorficas: cada tipo de cuenta responde distinto.
            modelo.addRow(new Object[]{
                c.getNumero(), c.getTipo(), c.getTitular().getNombre(), c.getTitular().getCedula(),
                Formato.colones(c.getSaldo()), Formato.colones(c.getDisponible()),
                Formato.colones(c.calcularInteresMensual()), Formato.fecha(c.getFechaApertura())
            });
        }
        if (numeroSeleccionado != null) {
            seleccionarFila(tabla, COL_NUMERO, numeroSeleccionado);
        }
        mostrarSaldo();
    }

    @Override
    public String getTitulo() {
        return "Cuentas";
    }
}
