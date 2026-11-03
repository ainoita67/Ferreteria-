package util;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

public class Util {
    public static void mensajeError (String mensaje) {
        JOptionPane.showMessageDialog(null,mensaje,
                "Error",JOptionPane.ERROR_MESSAGE);
    }

    public static int mensajeConfirmacion(String mensaje, String titulo) {
        return JOptionPane.showConfirmDialog(null,mensaje,
                titulo,JOptionPane.YES_NO_OPTION);
    }

    //ventana para la venta: muestra las unidades disponibles y pide las vendidas
    //devuelve lo que se ha escrito, o null si se cancela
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