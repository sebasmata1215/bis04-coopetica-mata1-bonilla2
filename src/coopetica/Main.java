package coopetica;

import coopetica.persistencia.GestorPersistencia;
import coopetica.servicio.Cooperativa;
import coopetica.vista.VentanaPrincipal;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/**
 * Punto de entrada del sistema CoopeTica. Prepara la carpeta de datos,
 * carga la informacion guardada y abre la ventana principal.
 *
 * @author Andres Bonilla Jimenez
 * @author Sebastian Mata Morales
 */
public final class Main {

    private Main() {
        // Solo contiene el metodo main.
    }

    /**
     * Arranca la aplicacion.
     *
     * @param args argumentos de linea de comandos; si se pasa uno, se usa como carpeta de datos
     */
    public static void main(String[] args) {
        if (args.length > 0) {
            GestorPersistencia.getInstancia().setCarpetaDatos(new File(args[0]));
        }
        aplicarAspecto();
        SwingUtilities.invokeLater(Main::iniciar);
    }

    private static void iniciar() {
        GestorPersistencia gestor = GestorPersistencia.getInstancia();
        Cooperativa cooperativa;
        try {
            gestor.inicializarArchivos();
            cooperativa = gestor.cargar();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "No se pudieron leer los datos:\n" + e.getMessage()
                    + "\n\nSe iniciara con el sistema vacio.", "Error de datos", JOptionPane.ERROR_MESSAGE);
            cooperativa = new Cooperativa();
        }
        VentanaPrincipal ventana = new VentanaPrincipal(cooperativa);
        ventana.setVisible(true);

        List<String> advertencias = gestor.getAdvertencias();
        if (!advertencias.isEmpty()) {
            JOptionPane.showMessageDialog(ventana, "Algunas lineas de los archivos de datos se omitieron:\n- "
                    + String.join("\n- ", advertencias), "Advertencias de carga", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Usa el aspecto Nimbus si esta disponible; si no, deja el de Java. */
    private static void aplicarAspecto() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                | UnsupportedLookAndFeelException e) {
            System.err.println("No se pudo aplicar el aspecto Nimbus: " + e.getMessage());
        }
    }
}
