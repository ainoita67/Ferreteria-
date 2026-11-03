package util;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

/**
 * Métodos de ayuda para mostrar mensajes y ventanas de diálogo.
 *
 * @author ainoa lopez lizana
 */
public class Util {
    /**
     * Muestra una ventana con un mensaje de error.
     *
     * @param mensaje texto que se muestra
     */
    public static void mensajeError (String mensaje) {
        JOptionPane.showMessageDialog(null,mensaje,
                "Error",JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Muestra una ventana que pide confirmación con los botones Sí y No.
     *
     * @param mensaje pregunta que se muestra
     * @param titulo título de la ventana
     * @return {@link javax.swing.JOptionPane#YES_OPTION} si se pulsa Sí, otro valor si se pulsa No o se cierra
     */
    public static int mensajeConfirmacion(String mensaje, String titulo) {
        return JOptionPane.showConfirmDialog(null,mensaje,
                titulo,JOptionPane.YES_NO_OPTION);
    }

    /**
     * Muestra las unidades disponibles y pide las vendidas.
     * <p>
     * Tiene los botones Confirmar y Cancelar. No comprueba lo que se escribe; eso lo hace el controlador.
     *
     * @param nombreHerramienta nombre de la herramienta que se vende
     * @param unidadesDisponibles stock actual de la herramienta
     * @return el texto escrito en el campo de unidades vendidas, o {@code null} si se cancela o se cierra la ventana
     */
    public static String pedirUnidadesVendidas(String nombreHerramienta, int unidadesDisponibles) {
        JTextField unidadesTxt = new JTextField(10);
        Object[] contenido = {"Herramienta: " + nombreHerramienta,
                "Unidades disponibles: " + unidadesDisponibles,
                "Unidades vendidas:", unidadesTxt};
        Object[] botones = {"Confirmar", "Cancelar"};
        int opcion = JOptionPane.showOptionDialog(null, contenido, "Vender",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, botones, botones[0]);
        if (opcion != 0) {
            return null;
        }
        return unidadesTxt.getText();
    }

    /**
     * Crea un selector de ficheros, opcionalmente filtrado por extensión.
     *
     * @param rutaDefecto carpeta en la que se abre, o {@code null} para la carpeta por defecto del sistema
     * @param tipoArchivos descripción del filtro, por ejemplo "Archivos XML"
     * @param extension extensión que se muestra, por ejemplo "xml", o {@code null} para no filtrar
     * @return el selector de ficheros ya configurado, sin mostrar
     */
    public static JFileChooser crearSelectorFichero(File rutaDefecto,
                                                    String tipoArchivos, String extension) {
        JFileChooser selectorFichero= new JFileChooser();
        if (rutaDefecto!=null) {
            selectorFichero.setCurrentDirectory(rutaDefecto);
        }
        if (extension!=null) {
            FileNameExtensionFilter filtro = new FileNameExtensionFilter(tipoArchivos,extension);
            selectorFichero.setFileFilter(filtro);
        }
        return selectorFichero;
    }

}