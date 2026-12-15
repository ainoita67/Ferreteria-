package main;

import gui.Controlador;
import gui.Modelo;
import gui.Vista;

import javax.swing.*;

public class Principal {
    public static void main(String[] args) {
        //quita la negrita que el aspecto por defecto de swing pone a todos los textos
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        Modelo modelo = new Modelo();
        Vista vista = new Vista();
        Controlador controlador = new Controlador(modelo, vista);
    }
}
