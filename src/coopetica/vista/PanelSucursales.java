package coopetica.vista;

import coopetica.modelo.Sucursal;
import coopetica.servicio.Cooperativa;
import coopetica.util.Formato;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Pestania del modulo 1: registrar y listar sucursales.
 *
 * @author Andres Bonilla Jimenez
 */
public class PanelSucursales extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JTextField txtCodigo = new JTextField(10);
    private final JTextField txtNombre = new JTextField(20);
    private final ModeloTablaSoloLectura modelo =
            new ModeloTablaSoloLectura("Codigo", "Nombre", "Asociados", "Total aportes");
    private final JTable tabla = new JTable(modelo);

    /**
     * Crea la pestania de sucursales.
     *
     * @param cooperativa logica de negocio
     * @param ventana ventana principal
     */
    public PanelSucursales(Cooperativa cooperativa, VentanaPrincipal ventana) {
        super(cooperativa, ventana);
        construir();
        refrescar();
    }

    private void construir() {
        JPanel formulario = crearFormulario("Nueva sucursal");
        agregarCampo(formulario, 0, "Codigo:", txtCodigo);
        agregarCampo(formulario, 1, "Nombre:", txtNombre);

        JButton btnRegistrar = new JButton("Registrar sucursal");
        JButton btnLimpiar = new JButton("Limpiar");
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnLimpiar);
        botones.add(btnRegistrar);
        agregarFilaCompleta(formulario, 2, botones);

        // Evento con clase anonima que implementa ActionListener.
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                registrar();
            }
        });
        // Evento con expresion lambda.
        btnLimpiar.addActionListener(e -> limpiar());
        // Presionar Enter en el nombre tambien registra.
        txtNombre.addActionListener(e -> registrar());

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(formulario, BorderLayout.WEST);
        add(norte, BorderLayout.NORTH);
        add(envolverTabla(tabla, "Sucursales registradas"), BorderLayout.CENTER);
    }

    private void registrar() {
        final String codigo = txtCodigo.getText();
        final String nombre = txtNombre.getText();
        if (ejecutar(() -> getCooperativa().registrarSucursal(codigo, nombre), "Sucursal registrada.")) {
            limpiar();
        }
    }

    private void limpiar() {
        txtCodigo.setText("");
        txtNombre.setText("");
        txtCodigo.requestFocusInWindow();
    }

    @Override
    public void refrescar() {
        modelo.limpiar();
        for (Sucursal s : getCooperativa().getSucursales()) {
            modelo.addRow(new Object[]{
                s.getCodigo(), s.getNombre(), s.getAsociados().size(), Formato.colones(s.getTotalAportes())
            });
        }
    }

    @Override
    public String getTitulo() {
        return "Sucursales";
    }
}
