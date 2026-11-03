package com.ainoall.ferreteria;

import com.ainoall.ferreteria.base.Herramienta;
import  com.ainoall.ferreteria.base.HerramientaElectrica;
import  com.ainoall.ferreteria.base.HerramientaManual;
import com.ainoall.ferreteria.gui.FerreteriaControlador;
import com.ainoall.ferreteria.gui.FerreteriaModelo;
import  com.ainoall.ferreteria.gui.Ventana;

import javax.swing.*;

/**
 * Punto de entrada de la aplicación de gestión de la ferretería.
 * <p>
 * La aplicación sigue el patrón Modelo-Vista-Controlador: {@link com.ainoall.ferreteria.gui.Ventana} es la vista,
 * {@link com.ainoall.ferreteria.gui.FerreteriaModelo} el modelo y
 * {@link com.ainoall.ferreteria.gui.FerreteriaControlador} el controlador que los une.
 *
 * @author ainoa lopez lizana
 */
public class Principal {
    /**
     * Crea la vista, el modelo y el controlador y arranca la aplicación.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        //quita la negrita que el aspecto por defecto de swing pone a todos los textos
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        Ventana vista = new Ventana();
        FerreteriaModelo modelo = new FerreteriaModelo();
        FerreteriaControlador controlador = new FerreteriaControlador(vista,modelo);
    }
}
