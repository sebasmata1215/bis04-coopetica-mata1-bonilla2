package coopetica.vista;

import coopetica.persistencia.GestorPersistencia;
import coopetica.reportes.Reporte;
import coopetica.reportes.ReporteAsociadosPorSucursal;
import coopetica.reportes.ReportePrestamosActivos;
import coopetica.servicio.Cooperativa;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Pestania del modulo 8: generar reportes, guardarlos en un archivo elegido
 * con {@link JFileChooser} y abrir reportes guardados anteriormente.
 *
 * @author Andres Bonilla Jimenez
 */
public class PanelReportes extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Reporte> cmbReporte = new JComboBox<>();
    private final JTextArea txtReporte = new JTextArea();
    private final JLabel lblOrigen = new JLabel(" ");
    private Reporte reporteActual;

    /**
     * Crea la pestania de reportes.
     *
     * @param cooperativa logica de negocio
     * @param ventana ventana principal
     */
    public PanelReportes(Cooperativa cooperativa, VentanaPrincipal ventana) {
        super(cooperativa, ventana);
        construir();
    }

    private void construir() {
        cmbReporte.addItem(new ReporteAsociadosPorSucursal());
        cmbReporte.addItem(new ReportePrestamosActivos());

        JButton btnGenerar = new JButton("Generar");
        JButton btnGuardar = new JButton("Guardar en archivo...");
        JButton btnAbrir = new JButton("Abrir reporte guardado...");
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Reporte:"));
        barra.add(cmbReporte);
        barra.add(btnGenerar);
        barra.add(btnGuardar);
        barra.add(btnAbrir);
        add(barra, BorderLayout.NORTH);

        txtReporte.setEditable(false);
        txtReporte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(txtReporte);
        scroll.setBorder(BorderFactory.createTitledBorder("Vista del reporte"));
        add(scroll, BorderLayout.CENTER);
        add(lblOrigen, BorderLayout.SOUTH);

        btnGenerar.addActionListener(e -> generar());
        cmbReporte.addActionListener(e -> generar());
        btnGuardar.addActionListener(e -> guardar());
        btnAbrir.addActionListener(e -> abrir());
    }

    private void generar() {
        reporteActual = (Reporte) cmbReporte.getSelectedItem();
        if (reporteActual == null) {
            return;
        }
        // Llamada polimorfica: cada reporte genera un contenido distinto.
        txtReporte.setText(reporteActual.generar(getCooperativa()));
        txtReporte.setCaretPosition(0);
        lblOrigen.setText("Reporte generado con los datos actuales.");
    }

    private void guardar() {
        if (reporteActual == null || txtReporte.getText().isEmpty()) {
            generar();
        }
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        selector.setSelectedFile(new File(reporteActual.getNombreArchivoSugerido()));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".txt")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".txt");
        }
        if (destino.exists() && !confirmar("El archivo " + destino.getName() + " ya existe. Desea reemplazarlo?")) {
            return;
        }
        try {
            GestorPersistencia.getInstancia().guardarTexto(destino, txtReporte.getText());
            lblOrigen.setText("Guardado en " + destino.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Reporte guardado en:\n" + destino.getAbsolutePath(),
                    "Listo", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            mostrarError("No se pudo guardar el reporte: " + ex.getMessage());
        }
    }

    private void abrir() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Abrir reporte guardado");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File origen = selector.getSelectedFile();
        StringBuilder contenido = new StringBuilder();
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(origen), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                contenido.append(linea).append('\n');
            }
            txtReporte.setText(contenido.toString());
            txtReporte.setCaretPosition(0);
            lblOrigen.setText("Mostrando archivo: " + origen.getAbsolutePath());
        } catch (IOException ex) {
            mostrarError("No se pudo leer el archivo: " + ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        if (reporteActual != null && lblOrigen.getText().startsWith("Reporte generado")) {
            generar();
        }
    }

    @Override
    public String getTitulo() {
        return "Reportes";
    }
}
