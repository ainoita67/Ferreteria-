package com.ainoall.ferreteria.gui;

import com.ainoall.ferreteria.base.Herramienta;
import com.ainoall.ferreteria.base.HerramientaElectrica;
import com.ainoall.ferreteria.base.HerramientaManual;
import util.Util;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import org.xml.sax.SAXException;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.*;
import java.util.Properties;

public class FerreteriaControlador implements ActionListener, ListSelectionListener, WindowListener {
    private Ventana vista;
    private FerreteriaModelo modelo;
    private File ultimaRutaExportada;

    public FerreteriaControlador(Ventana vista, FerreteriaModelo modelo) {
        this.vista = vista;
        this.modelo = modelo;
        try {
            cargarDatosConfiguracion();
        } catch (IOException e) {
            System.out.println("No es encontro el archivo " + e.getMessage());
        }
        addActionListener(this);
        addListSelectionListener(this);
        addWindowListener(this);
        mostrarCamposSegunTipo();
    }

    private boolean hayCamposVacios() {
        if (vista.nombreTxt.getText().isEmpty() ||
                vista.codigoTxt.getText().isEmpty() ||
                vista.precioTxt.getText().isEmpty() ||
                vista.stockTxt.getText().isEmpty() ||
                vista.marcaTxt.getText().isEmpty() ||
                vista.fechaUltCompraDPicker.getDate() == null) {
            return true;
        }
        if (vista.electricaRadioButton.isSelected()) {
            if (vista.potenciaTxt.getText().isEmpty()) {
                return true;
            }
        } else {
            if (vista.materialTxt.getText().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void limpiarCampos() {
        vista.nombreTxt.setText(null);
        vista.codigoTxt.setText(null);
        vista.precioTxt.setText(null);
        vista.stockTxt.setText(null);
        vista.marcaTxt.setText(null);
        vista.fechaUltCompraDPicker.setDate(null);
        vista.potenciaTxt.setText(null);
        vista.inalambricaCheckBox.setSelected(false);
        vista.materialTxt.setText(null);
        vista.observacionesTxt.setText(null);
        vista.codigoTxt.requestFocus();
    }

    //si es electrica se ve potencia e inalambrica, si es manual solo se ve material
    private void mostrarCamposSegunTipo() {
        boolean esElectrica = vista.electricaRadioButton.isSelected();
        vista.potenciaLbl.setVisible(esElectrica);
        vista.potenciaTxt.setVisible(esElectrica);
        vista.inalambricaCheckBox.setVisible(esElectrica);
        vista.materialLbl.setVisible(!esElectrica);
        vista.materialTxt.setVisible(!esElectrica);
    }

    //devuelve el nombre del campo propio del tipo seleccionado, para el mensaje de error
    private String campoEspecifico() {
        if (vista.electricaRadioButton.isSelected()) {
            return "Potencia";
        } else {
            return "Material";
        }
    }

    public void refrescar() {
        //borro todas las filas y las vuelvo a añadir desde el array
        vista.dtmHerramientas.setRowCount(0);
        for (Herramienta unaHerramienta : modelo.obtenerHerramientas()) {
            String tipo;
            String datosEspecificos;
            if (unaHerramienta instanceof HerramientaElectrica) {
                HerramientaElectrica electrica = (HerramientaElectrica) unaHerramienta;
                tipo = "Electrica";
                datosEspecificos = electrica.getPotencia() + "W, " + electrica.cable();
            } else {
                HerramientaManual manual = (HerramientaManual) unaHerramienta;
                tipo = "Manual";
                datosEspecificos = manual.getMaterial();
            }
            Object[] fila = {tipo, unaHerramienta.getCodigo(), unaHerramienta.getNombre(),
                    unaHerramienta.getMarca(), unaHerramienta.getPrecio(), unaHerramienta.getStock(),
                    unaHerramienta.getFechaUltComprra(), datosEspecificos};
            vista.dtmHerramientas.addRow(fila);
        }
    }

    private void addActionListener(ActionListener listener) {
        vista.nuevoButton.addActionListener(listener);
        vista.modificarButton.addActionListener(listener);
        vista.eliminarButton.addActionListener(listener);
        vista.importarButton.addActionListener(listener);
        vista.exportarButton.addActionListener(listener);
        vista.electricaRadioButton.addActionListener(listener);
        vista.manualRadioButton.addActionListener(listener);
    }

    private void addListSelectionListener(ListSelectionListener listener) {
        vista.tabla.getSelectionModel().addListSelectionListener(listener);
    }

    private void addWindowListener(WindowListener listener) {
        vista.frame.addWindowListener(listener);
    }

    private void cargarDatosConfiguracion() throws IOException {
        Properties configuracion = new Properties();
        configuracion.load(new FileReader("ferreteria.conf"));
        ultimaRutaExportada = new File(configuracion.getProperty("ultimaRutaExportada"));
    }

    private void actualizarDatosConfiguracion(File ultimaRutaExportada) {
        this.ultimaRutaExportada = ultimaRutaExportada;
    }

    private void guardarDatosConfiguracion() throws IOException {
        Properties configuracion = new Properties();
        configuracion.setProperty("ultimaRutaExportada", ultimaRutaExportada.getAbsolutePath());
        configuracion.store(new PrintWriter("ferreteria.conf"), "Datos configuracion ferreteria");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String actionCommand = e.getActionCommand();

        switch (actionCommand) {
            case "Nuevo":
                if (hayCamposVacios()) {
                    Util.mensajeError("Los siguientes campos no pueden " +
                            "estar vacios: \nNombre\nCodigo\nPrecio\nStock\nMarca" +
                            "\nFecha Ultima Compra\n" + campoEspecifico());
                    break;
                }
                if (modelo.existeCodigo(vista.codigoTxt.getText())) {
                    Util.mensajeError("Ya existe una herramienta con ese codigo");
                    break;
                }
                try {
                    if (vista.electricaRadioButton.isSelected()) {
                        modelo.altaHerramientaElectrica(vista.nombreTxt.getText(), vista.codigoTxt.getText(),
                                Float.parseFloat(vista.precioTxt.getText()), Integer.parseInt(vista.stockTxt.getText()),
                                vista.marcaTxt.getText(), vista.fechaUltCompraDPicker.getDate(), vista.observacionesTxt.getText(),
                                Integer.parseInt(vista.potenciaTxt.getText()), vista.inalambricaCheckBox.isSelected());
                    } else {
                        modelo.altaHerramientaManual(vista.nombreTxt.getText(), vista.codigoTxt.getText(),
                                Float.parseFloat(vista.precioTxt.getText()), Integer.parseInt(vista.stockTxt.getText()),
                                vista.marcaTxt.getText(), vista.fechaUltCompraDPicker.getDate(), vista.observacionesTxt.getText(),
                                vista.materialTxt.getText());
                    }
                } catch (NumberFormatException ex) {
                    Util.mensajeError("Precio, stock y potencia tienen que ser numeros");
                    break;
                }
                limpiarCampos();
                refrescar();
                break;
            case "Modificar":
                int filaSeleccionada = vista.tabla.getSelectedRow();
                if (filaSeleccionada == -1) {
                    Util.mensajeError("Selecciona en la tabla la herramienta que quieres modificar");
                    break;
                }
                if (hayCamposVacios()) {
                    Util.mensajeError("Los siguientes campos no pueden " +
                            "estar vacios: \nNombre\nCodigo\nPrecio\nStock\nMarca" +
                            "\nFecha Ultima Compra\n" + campoEspecifico());
                    break;
                }
                if (modelo.existeCodigoEnOtraHerramienta(vista.codigoTxt.getText(), filaSeleccionada)) {
                    Util.mensajeError("Ya existe otra herramienta con ese codigo");
                    break;
                }
                try {
                    if (vista.electricaRadioButton.isSelected()) {
                        modelo.modificarHerramientaElectrica(filaSeleccionada, vista.nombreTxt.getText(), vista.codigoTxt.getText(),
                                Float.parseFloat(vista.precioTxt.getText()), Integer.parseInt(vista.stockTxt.getText()),
                                vista.marcaTxt.getText(), vista.fechaUltCompraDPicker.getDate(), vista.observacionesTxt.getText(),
                                Integer.parseInt(vista.potenciaTxt.getText()), vista.inalambricaCheckBox.isSelected());
                    } else {
                        modelo.modificarHerramientaManual(filaSeleccionada, vista.nombreTxt.getText(), vista.codigoTxt.getText(),
                                Float.parseFloat(vista.precioTxt.getText()), Integer.parseInt(vista.stockTxt.getText()),
                                vista.marcaTxt.getText(), vista.fechaUltCompraDPicker.getDate(), vista.observacionesTxt.getText(),
                                vista.materialTxt.getText());
                    }
                } catch (NumberFormatException ex) {
                    Util.mensajeError("Precio, stock y potencia tienen que ser numeros");
                    break;
                }
                limpiarCampos();
                refrescar();
                break;
            case "Eliminar":
                int filaEliminar = vista.tabla.getSelectedRow();
                if (filaEliminar == -1) {
                    Util.mensajeError("Selecciona en la tabla la herramienta que quieres eliminar");
                    break;
                }
                int respuesta = Util.mensajeConfirmacion("¿Seguro que quieres eliminar la herramienta seleccionada?", "Eliminar");
                if (respuesta == JOptionPane.YES_OPTION) {
                    modelo.eliminarHerramienta(filaEliminar);
                    limpiarCampos();
                    refrescar();
                }
                break;
            case "Importar":
                JFileChooser selectorFichero = Util.crearSelectorFichero(ultimaRutaExportada, "Archivos XML", "xml");
                int opt = selectorFichero.showOpenDialog(null);
                if (opt == JFileChooser.APPROVE_OPTION) {
                    try {
                        modelo.importarXML(selectorFichero.getSelectedFile());
                        actualizarDatosConfiguracion(selectorFichero.getSelectedFile());
                    } catch (ParserConfigurationException ex) {
                        ex.printStackTrace();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    } catch (SAXException ex) {
                        Util.mensajeError("El fichero no es un XML valido");
                    }
                    refrescar();
                }
                break;
            case "Exportar":
                JFileChooser selectorFichero2 = Util.crearSelectorFichero(ultimaRutaExportada, "Archivos XML", "xml");
                int opt2 = selectorFichero2.showSaveDialog(null);
                if (opt2 == JFileChooser.APPROVE_OPTION) {
                    try {
                        modelo.exportarXML(selectorFichero2.getSelectedFile());
                        actualizarDatosConfiguracion(selectorFichero2.getSelectedFile());
                    } catch (ParserConfigurationException ex) {
                        ex.printStackTrace();
                    } catch (TransformerException ex) {
                        ex.printStackTrace();
                    }
                }
                break;
            case "Manual":
            case "Electrica":
                mostrarCamposSegunTipo();
                break;
        }

    }


    @Override
    public void windowClosing(WindowEvent e) {
        int resp = Util.mensajeConfirmacion("Deseas cerrar la ventana", "Salir");
        if (resp == JOptionPane.OK_OPTION) {
            try {
                guardarDatosConfiguracion();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            System.exit(0);
        }
    }


    @Override
    public void valueChanged(ListSelectionEvent e) {
        int filaSeleccionada = vista.tabla.getSelectedRow();
        if (e.getValueIsAdjusting() && filaSeleccionada != -1) {
            //las filas de la tabla estan en el mismo orden que el array
            Herramienta herramientaSeleccionada = modelo.obtenerHerramientas().get(filaSeleccionada);
            vista.nombreTxt.setText(herramientaSeleccionada.getNombre());
            vista.codigoTxt.setText(herramientaSeleccionada.getCodigo());
            vista.precioTxt.setText(String.valueOf(herramientaSeleccionada.getPrecio()));
            vista.stockTxt.setText(String.valueOf(herramientaSeleccionada.getStock()));
            vista.marcaTxt.setText(herramientaSeleccionada.getMarca());
            vista.fechaUltCompraDPicker.setDate(herramientaSeleccionada.getFechaUltComprra());
            vista.observacionesTxt.setText(herramientaSeleccionada.getObservaciones());
            if (herramientaSeleccionada instanceof HerramientaElectrica) {
                vista.electricaRadioButton.doClick();
                vista.potenciaTxt.setText(String.valueOf(((HerramientaElectrica) herramientaSeleccionada).getPotencia()));
                vista.inalambricaCheckBox.setSelected(((HerramientaElectrica) herramientaSeleccionada).isInalambrica());
            } else {
                vista.manualRadioButton.doClick();
                vista.materialTxt.setText(((HerramientaManual) herramientaSeleccionada).getMaterial());
            }
        }
    }

    //no los uso
    @Override
    public void windowOpened(WindowEvent e) {

    }

    @Override
    public void windowIconified(WindowEvent e) {

    }

    @Override
    public void windowDeiconified(WindowEvent e) {

    }

    @Override
    public void windowActivated(WindowEvent e) {

    }

    @Override
    public void windowDeactivated(WindowEvent e) {

    }

    @Override
    public void windowClosed(WindowEvent e) {

    }



}