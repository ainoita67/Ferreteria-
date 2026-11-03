package com.ainoall.ferreteria;

import com.ainoall.ferreteria.base.Herramienta;
import  com.ainoall.ferreteria.base.HerramientaElectrica;
import  com.ainoall.ferreteria.base.HerramientaManual;
import com.ainoall.ferreteria.gui.FerreteriaControlador;
import com.ainoall.ferreteria.gui.FerreteriaModelo;
import  com.ainoall.ferreteria.gui.Ventana;

import javax.swing.*;

public class Principal {
    public static void main(String[] args) {
        //quita la negrita que el aspecto por defecto de swing pone a todos los textos
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        Ventana vista = new Ventana();
        FerreteriaModelo modelo = new FerreteriaModelo();
        FerreteriaControlador controlador = new FerreteriaControlador(vista,modelo);
    }
}
