package util;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Util {
    public static void mensajeError (String mensaje) {
        JOptionPane.showMessageDialog(null,mensaje,
                "Error",JOptionPane.ERROR_MESSAGE);
    }

    //true si se pulsa Sí; con No o cerrando la ventana devuelve false
    public static boolean mensajeConfirmacion(String mensaje, String titulo) {
        return JOptionPane.showConfirmDialog(null, mensaje, titulo, JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    //no comprueba lo que se escribe; eso lo hace el controlador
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

    //siempre con dos decimales, por ejemplo 4.5 se escribe "4,50"
    public static String formatearDecimal(float numero) {
        return String.format("%.2f", numero);
    }

    //acepta coma o punto, porque Float.parseFloat solo entiende el punto
    public static float leerDecimal(JTextField campo) {
        return Float.parseFloat(campo.getText().replace(',', '.'));
    }

    //si está vacío devuelve null para que en la base de datos se guarde NULL y no un 0
    public static Float leerDecimalOpcional(JTextField campo) {
        if (campo.getText().isEmpty()) {
            return null;
        }
        return leerDecimal(campo);
    }

    //si está vacío devuelve null para que en la base de datos se guarde NULL y no un 0
    public static Integer leerEnteroOpcional(JTextField campo) {
        if (campo.getText().isEmpty()) {
            return null;
        }
        return Integer.parseInt(campo.getText());
    }

    //fecha con el formato de España, por ejemplo 15/12/2026
    public static String formatearFecha(LocalDate fecha) {
        return fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
