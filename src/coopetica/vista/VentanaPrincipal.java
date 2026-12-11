package coopetica.vista;

import coopetica.persistencia.GestorPersistencia;
import coopetica.servicio.Cooperativa;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

/**
 * Ventana principal del sistema. Contiene una pestania por cada grupo de
 * modulos, una barra de menu y una barra de estado.
 *
 * <p>Despues de cada operacion exitosa guarda todo en archivos, de modo que
 * al cerrar y volver a abrir no se pierde nada.</p>
 *
 * @author Andres Bonilla Jimenez
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient Cooperativa cooperativa;
    private final List<PanelBase> paneles = new ArrayList<>();
    private final JTabbedPane pestanias = new JTabbedPane();
    private final JLabel lblEstado = new JLabel(" ");

    /**
     * Crea la ventana principal.
     *
     * @param cooperativa logica de negocio con los datos ya cargados
     */
    public VentanaPrincipal(Cooperativa cooperativa) {
        super("CoopeTica R.L. - Sistema de asociados, cuentas y prestamos");
        this.cooperativa = cooperativa;
        construir();
    }

    private void construir() {
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 640));
        setSize(1200, 760);
        setLocationRelativeTo(null);

        paneles.add(new PanelSucursales(cooperativa, this));
        paneles.add(new PanelAsociados(cooperativa, this));
        paneles.add(new PanelCuentas(cooperativa, this));
        paneles.add(new PanelPrestamos(cooperativa, this));
        paneles.add(new PanelReportes(cooperativa, this));
        for (PanelBase panel : paneles) {
            pestanias.addTab(panel.getTitulo(), panel);
        }
        // Al cambiar de pestania se actualizan sus datos.
        pestanias.addChangeListener(e -> {
            PanelBase actual = (PanelBase) pestanias.getSelectedComponent();
            if (actual != null) {
                actual.refrescar();
            }
        });

        setJMenuBar(crearMenu());
        lblEstado.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        add(pestanias, BorderLayout.CENTER);
        add(lblEstado, BorderLayout.SOUTH);
        mostrarEstado("Datos cargados desde " + GestorPersistencia.getInstancia().getCarpetaDatos().getAbsolutePath());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();
        JMenu archivo = new JMenu("Archivo");
        JMenuItem guardar = new JMenuItem("Guardar ahora");
        guardar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        guardar.addActionListener(e -> {
            guardarCambios();
            JOptionPane.showMessageDialog(this, "Datos guardados.", "Listo", JOptionPane.INFORMATION_MESSAGE);
        });
        JMenuItem salir = new JMenuItem("Salir");
        salir.addActionListener(e -> salir());
        archivo.add(guardar);
        archivo.addSeparator();
        archivo.add(salir);

        JMenu ayuda = new JMenu("Ayuda");
        JMenuItem acerca = new JMenuItem("Acerca de");
        acerca.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "CoopeTica R.L.\nProyecto Programado - BIS04 Programacion II\nUniversidad Latina de Costa Rica\n\n"
                + "Sebastian Mata Morales\nAndres Bonilla Jimenez",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE));
        ayuda.add(acerca);

        barra.add(archivo);
        barra.add(ayuda);
        return barra;
    }

    /**
     * Guarda todos los datos en archivos. Si falla, avisa a la persona usuaria.
     *
     * @return true si se guardo correctamente
     */
    public boolean guardarCambios() {
        try {
            GestorPersistencia.getInstancia().guardar(cooperativa);
            mostrarEstado("Cambios guardados a las "
                    + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudieron guardar los datos:\n" + e.getMessage(),
                    "Error al guardar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Actualiza todas las pestanias (llamada polimorfica a refrescar()). */
    public void refrescarTodo() {
        for (PanelBase panel : paneles) {
            panel.refrescar();
        }
    }

    /**
     * Muestra un mensaje en la barra de estado.
     *
     * @param mensaje texto a mostrar
     */
    public void mostrarEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void salir() {
        if (guardarCambios()) {
            dispose();
            System.exit(0);
        } else if (JOptionPane.showConfirmDialog(this, "No se pudo guardar. Desea salir de todos modos?",
                "Salir", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(1);
        }
    }

    @Override
    public String toString() {
        return "VentanaPrincipal[" + paneles.size() + " pestanias]";
    }
}
