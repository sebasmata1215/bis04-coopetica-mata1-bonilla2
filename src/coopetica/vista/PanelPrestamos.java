package coopetica.vista;

import coopetica.estrategia.CatalogoPoliticas;
import coopetica.estrategia.PoliticaInteres;
import coopetica.excepciones.OperacionInvalidaException;
import coopetica.modelo.Asociado;
import coopetica.modelo.Cuota;
import coopetica.modelo.Prestamo;
import coopetica.servicio.Cooperativa;
import coopetica.util.Formato;
import coopetica.util.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 * Pestania de los modulos 5 y 6: solicitar prestamos (con generacion
 * automatica de cuotas), listar cuotas, marcar una cuota como pagada y
 * anular prestamos.
 *
 * @author Andres Bonilla Jimenez
 */
public class PanelPrestamos extends PanelBase {

    private static final long serialVersionUID = 1L;
    private static final int COL_ID = 0;
    private static final int COL_NUMERO_CUOTA = 0;

    private final JComboBox<Asociado> cmbAsociado = new JComboBox<>();
    private final JTextField txtMonto = new JTextField(12);
    private final JTextField txtPlazo = new JTextField("12", 6);
    private final JTextField txtTasa = new JTextField("12", 6);
    private final JComboBox<PoliticaInteres> cmbPolitica = new JComboBox<>();
    private final ModeloTablaSoloLectura modeloPrestamos = new ModeloTablaSoloLectura(
            "Id", "Asociado", "Monto", "Plazo", "Tasa %", "Politica", "Estado", "Pagadas", "Saldo pendiente");
    private final JTable tablaPrestamos = new JTable(modeloPrestamos);
    private final ModeloTablaSoloLectura modeloCuotas =
            new ModeloTablaSoloLectura("Cuota", "Monto", "Vencimiento", "Estado");
    private final JTable tablaCuotas = new JTable(modeloCuotas);

    /**
     * Crea la pestania de prestamos y cuotas.
     *
     * @param cooperativa logica de negocio
     * @param ventana ventana principal
     */
    public PanelPrestamos(Cooperativa cooperativa, VentanaPrincipal ventana) {
        super(cooperativa, ventana);
        construir();
        refrescar();
    }

    private void construir() {
        for (PoliticaInteres politica : CatalogoPoliticas.disponibles()) {
            cmbPolitica.addItem(politica);
        }

        JPanel solicitud = crearFormulario("Solicitar prestamo");
        agregarCampo(solicitud, 0, "Asociado:", cmbAsociado);
        agregarCampo(solicitud, 1, "Monto:", txtMonto);
        agregarCampo(solicitud, 2, "Plazo (meses):", txtPlazo);
        agregarCampo(solicitud, 3, "Tasa anual (%):", txtTasa);
        agregarCampo(solicitud, 4, "Politica de interes:", cmbPolitica);
        JButton btnVistaPrevia = new JButton("Vista previa de cuotas");
        JButton btnSolicitar = new JButton("Solicitar prestamo");
        JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filaBotones.add(btnVistaPrevia);
        filaBotones.add(btnSolicitar);
        agregarFilaCompleta(solicitud, 5, filaBotones);
        btnVistaPrevia.addActionListener(e -> vistaPrevia());
        btnSolicitar.addActionListener(e -> solicitar());

        JPanel acciones = crearFormulario("Acciones");
        JButton btnPagar = new JButton("Marcar cuota seleccionada como pagada");
        JButton btnPagarSiguiente = new JButton("Pagar siguiente cuota pendiente");
        JButton btnAnular = new JButton("Anular prestamo seleccionado");
        JPanel columnaAcciones = new JPanel(new GridLayout(3, 1, 0, 6));
        columnaAcciones.add(btnPagar);
        columnaAcciones.add(btnPagarSiguiente);
        columnaAcciones.add(btnAnular);
        agregarFilaCompleta(acciones, 0, columnaAcciones);
        btnPagar.addActionListener(e -> pagarSeleccionada());
        btnPagarSiguiente.addActionListener(e -> pagarSiguiente());
        btnAnular.addActionListener(e -> anular());

        JPanel norte = new JPanel(new BorderLayout(10, 0));
        norte.add(solicitud, BorderLayout.CENTER);
        norte.add(acciones, BorderLayout.EAST);
        add(norte, BorderLayout.NORTH);

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                envolverTabla(tablaPrestamos, "Prestamos"),
                envolverTabla(tablaCuotas, "Cuotas del prestamo seleccionado"));
        division.setResizeWeight(0.7);
        add(division, BorderLayout.CENTER);

        tablaPrestamos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarCuotas();
            }
        });
    }

    private void vistaPrevia() {
        try {
            double monto = Validador.parsearDecimal(txtMonto.getText(), "Monto");
            int plazo = Validador.parsearEntero(txtPlazo.getText(), "Plazo");
            double tasa = Validador.parsearDecimal(txtTasa.getText(), "Tasa anual");
            Validador.validarMontoPositivo(monto);
            if (plazo < 1 || plazo > Prestamo.PLAZO_MAXIMO) {
                throw new OperacionInvalidaException("El plazo debe estar entre 1 y " + Prestamo.PLAZO_MAXIMO + " meses.");
            }
            PoliticaInteres politica = (PoliticaInteres) cmbPolitica.getSelectedItem();
            // Llamada polimorfica: cada politica calcula distinto.
            List<Double> cuotas = politica.calcularCuotas(monto, plazo, tasa);
            StringBuilder sb = new StringBuilder(politica.getDescripcion()).append("\n\n");
            double total = 0;
            LocalDate hoy = LocalDate.now();
            for (int i = 0; i < cuotas.size(); i++) {
                if (i < 6 || i == cuotas.size() - 1) {
                    sb.append(String.format("Cuota %3d  %s  vence %s%n", i + 1, Formato.colones(cuotas.get(i)),
                            Formato.fecha(hoy.plusMonths(i + 1))));
                } else if (i == 6) {
                    sb.append("   ...\n");
                }
                total += cuotas.get(i);
            }
            sb.append("\nTotal a pagar: ").append(Formato.colones(total));
            sb.append("\nIntereses: ").append(Formato.colones(total - monto));
            JOptionPane.showMessageDialog(this, sb.toString(), "Vista previa", JOptionPane.INFORMATION_MESSAGE);
        } catch (OperacionInvalidaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void solicitar() {
        Asociado asociado = (Asociado) cmbAsociado.getSelectedItem();
        if (asociado == null) {
            mostrarError("Primero registre un asociado.");
            return;
        }
        final String cedula = asociado.getCedula();
        final String textoMonto = txtMonto.getText();
        final String textoPlazo = txtPlazo.getText();
        final String textoTasa = txtTasa.getText();
        final PoliticaInteres politica = (PoliticaInteres) cmbPolitica.getSelectedItem();
        final String[] idCreado = new String[1];
        boolean ok = ejecutar(() -> {
            double monto = Validador.parsearDecimal(textoMonto, "Monto");
            int plazo = Validador.parsearEntero(textoPlazo, "Plazo");
            double tasa = Validador.parsearDecimal(textoTasa, "Tasa anual");
            idCreado[0] = getCooperativa().solicitarPrestamo(cedula, monto, plazo, tasa, politica).getId();
        }, null);
        if (ok) {
            txtMonto.setText("");
            seleccionarFila(tablaPrestamos, COL_ID, idCreado[0]);
            Prestamo p = getCooperativa().buscarPrestamo(idCreado[0]);
            JOptionPane.showMessageDialog(this, "Prestamo " + p.getId() + " aprobado.\nSe generaron "
                    + p.getCuotas().size() + " cuotas. Total a pagar: " + Formato.colones(p.getTotalAPagar()),
                    "Listo", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void pagarSeleccionada() {
        final String id = valorSeleccionado(tablaPrestamos, COL_ID);
        final String numero = valorSeleccionado(tablaCuotas, COL_NUMERO_CUOTA);
        if (id == null || numero == null) {
            mostrarError("Seleccione un prestamo y luego una cuota.");
            return;
        }
        pagar(id, Integer.parseInt(numero));
    }

    private void pagarSiguiente() {
        final String id = valorSeleccionado(tablaPrestamos, COL_ID);
        if (id == null) {
            mostrarError("Seleccione un prestamo.");
            return;
        }
        Prestamo prestamo = getCooperativa().buscarPrestamo(id);
        for (Cuota cuota : prestamo.getCuotas()) {
            if (!cuota.estaPagada()) {
                pagar(id, cuota.getNumero());
                return;
            }
        }
        mostrarError("El prestamo no tiene cuotas pendientes.");
    }

    private void pagar(String id, int numero) {
        if (ejecutar(() -> getCooperativa().pagarCuota(id, numero), "Cuota " + numero + " de " + id + " pagada.")) {
            seleccionarFila(tablaPrestamos, COL_ID, id);
        }
    }

    private void anular() {
        final String id = valorSeleccionado(tablaPrestamos, COL_ID);
        if (id == null) {
            mostrarError("Seleccione un prestamo.");
            return;
        }
        if (!confirmar("Se anulara el prestamo " + id + " y todas sus cuotas pendientes.\n"
                + "Esta accion no se puede deshacer. Desea continuar?")) {
            return;
        }
        if (ejecutar(() -> getCooperativa().anularPrestamo(id), "Prestamo " + id + " anulado.")) {
            seleccionarFila(tablaPrestamos, COL_ID, id);
        }
    }

    private void cargarCuotas() {
        modeloCuotas.limpiar();
        String id = valorSeleccionado(tablaPrestamos, COL_ID);
        Prestamo prestamo = id == null ? null : getCooperativa().buscarPrestamo(id);
        if (prestamo == null) {
            return;
        }
        LocalDate hoy = LocalDate.now();
        for (Cuota cuota : prestamo.getCuotas()) {
            String estado = cuota.estaVencida(hoy) ? "VENCIDA" : cuota.getEstado().name();
            modeloCuotas.addRow(new Object[]{
                cuota.getNumero(), Formato.colones(cuota.getMonto()),
                Formato.fecha(cuota.getFechaVencimiento()), estado
            });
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

        String idSeleccionado = valorSeleccionado(tablaPrestamos, COL_ID);
        modeloPrestamos.limpiar();
        for (Prestamo p : getCooperativa().getPrestamos()) {
            modeloPrestamos.addRow(new Object[]{
                p.getId(), p.getAsociado().getNombre(), Formato.colones(p.getMonto()), p.getPlazoMeses(),
                p.getTasaAnual(), CatalogoPoliticas.porNombre(p.getNombrePolitica()).getDescripcion(),
                p.getEstado(), p.getCuotasPagadas() + "/" + p.getCuotas().size(),
                Formato.colones(p.getSaldoPendiente())
            });
        }
        if (idSeleccionado != null) {
            seleccionarFila(tablaPrestamos, COL_ID, idSeleccionado);
        }
        cargarCuotas();
    }

    @Override
    public String getTitulo() {
        return "Prestamos y cuotas";
    }
}
