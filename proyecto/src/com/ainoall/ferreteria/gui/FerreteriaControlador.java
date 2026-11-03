package com.ainoall.ferreteria.gui;

import com.ainoall.ferreteria.base.Herramienta;
import com.ainoall.ferreteria.base.HerramientaElectrica;
import com.ainoall.ferreteria.base.HerramientaManual;
import com.ainoall.ferreteria.base.HerramientaNeumatica;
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
import java.io.IOException;

public class FerreteriaControlador implements ActionListener, ListSelectionListener, WindowListener {
    private Ventana vista;
    private FerreteriaModelo modelo;

    public FerreteriaControlador(Ventana vista, FerreteriaModelo modelo) {
        this.vista = vista;
        this.modelo = modelo;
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
            if (vista.potenciaTxt.getText().isEmpty() || vista.voltajeTxt.getText().isEmpty()) {
                return true;
            }
        } else if (vista.manualRadioButton.isSelected()) {
            if (vista.materialTxt.getText().isEmpty() || vista.pesoTxt.getText().isEmpty()) {
                return true;
            }
        } else {
            if (vista.presionTrabajoTxt.getText().isEmpty() || vista.consumoAireTxt.getText().isEmpty()) {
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
        vista.voltajeTxt.setText(null);
        vista.inalambricaCheckBox.setSelected(false);
        vista.materialTxt.setText(null);
        vista.pesoTxt.setText(null);
        vista.presionTrabajoTxt.setText(null);
        vista.consumoAireTxt.setText(null);
        vista.observacionesTxt.setText(null);
        vista.codigoTxt.requestFocus();
    }

    //electrica -> potencia y voltaje, manual -> material y peso, neumatica -> presion de trabajo y consumo de aire
    //inalambrica solo se ve en electrica y neumatica
    private void mostrarCamposSegunTipo() {
        boolean esElectrica = vista.electricaRadioButton.isSelected();
        boolean esManual = vista.manualRadioButton.isSelected();
        boolean esNeumatica = vista.neumaticaRadioButton.isSelected();
        vista.potenciaLbl.setVisible(esElectrica);
        vista.potenciaTxt.setVisible(esElectrica);
        vista.voltajeLbl.setVisible(esElectrica);
        vista.voltajeTxt.setVisible(esElectrica);
        vista.materialLbl.setVisible(esManual);
        vista.materialTxt.setVisible(esManual);
        vista.pesoLbl.setVisible(esManual);
        vista.pesoTxt.setVisible(esManual);
        vista.presionTrabajoLbl.setVisible(esNeumatica);
        vista.presionTrabajoTxt.setVisible(esNeumatica);
        vista.consumoAireLbl.setVisible(esNeumatica);
        vista.consumoAireTxt.setVisible(esNeumatica);
        vista.inalambricaCheckBox.setVisible(esElectrica || esNeumatica);
    }

    //devuelve el nombre de los campos propios del tipo seleccionado, para el mensaje de error
    private String campoEspecifico() {
        if (vista.electricaRadioButton.isSelected()) {
            return "Potencia\nVoltaje";
        } else if (vista.manualRadioButton.isSelected()) {
            return "Material\nPeso";
        } else {
            return "Presion de trabajo\nConsumo de aire";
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
                datosEspecificos = electrica.getPotencia() + "W, " + electrica.getVoltaje() + "V, " + electrica.cable();
            } else if (unaHerramienta instanceof HerramientaManual) {
                HerramientaManual manual = (HerramientaManual) unaHerramienta;
                tipo = "Manual";
                datosEspecificos = manual.getMaterial() + ", " + manual.getPeso() + "kg";
            } else {
                HerramientaNeumatica neumatica = (HerramientaNeumatica) unaHerramienta;
                tipo = "Neumatica";
                datosEspecificos = neumatica.getPresionTrabajo() + "bar, " + neumatica.getConsumoAire() + "l/min, " + neumatica.cable();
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
        vista.venderButton.addActionListener(listener);
        vista.electricaRadioButton.addActionListener(listener);
        vista.manualRadioButton.addActionListener(listener);
        vista.neumaticaRadioButton.addActionListener(listener);
    }

    private void addListSelectionListener(ListSelectionListener listener) {
        vista.tabla.getSelectionModel().addListSelectionListener(listener);
    }

    private void addWindowListener(WindowListener listener) {
        vista.frame.addWindowListener(listener);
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
                                Integer.parseInt(vista.potenciaTxt.getText()), Integer.parseInt(vista.voltajeTxt.getText()), vista.inalambricaCheckBox.isSelected());
                    } else if (vista.manualRadioButton.isSelected()) {
                        modelo.altaHerramientaManual(vista.nombreTxt.getText(), vista.codigoTxt.getText(),
                                Float.parseFloat(vista.precioTxt.getText()), Integer.parseInt(vista.stockTxt.getText()),
                                vista.marcaTxt.getText(), vista.fechaUltCompraDPicker.getDate(), vista.observacionesTxt.getText(),
                                vista.materialTxt.getText(), Float.parseFloat(vista.pesoTxt.getText()));
                    } else {
                        modelo.altaHerramientaNeumatica(vista.nombreTxt.getText(), vista.codigoTxt.getText(),
                                Float.parseFloat(vista.precioTxt.getText()), Integer.parseInt(vista.stockTxt.getText()),
                                vista.marcaTxt.getText(), vista.fechaUltCompraDPicker.getDate(), vista.observacionesTxt.getText(),
                                Float.parseFloat(vista.presionTrabajoTxt.getText()), Float.parseFloat(vista.consumoAireTxt.getText()), vista.inalambricaCheckBox.isSelected());
                    }
                } catch (NumberFormatException ex) {
                    Util.mensajeError("Precio, stock y los datos especificos (menos el material) tienen que ser numeros");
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
                                Integer.parseInt(vista.potenciaTxt.getText()), Integer.parseInt(vista.voltajeTxt.getText()), vista.inalambricaCheckBox.isSelected());
                    } else if (vista.manualRadioButton.isSelected()) {
                        modelo.modificarHerramientaManual(filaSeleccionada, vista.nombreTxt.getText(), vista.codigoTxt.getText(),
                                Float.parseFloat(vista.precioTxt.getText()), Integer.parseInt(vista.stockTxt.getText()),
                                vista.marcaTxt.getText(), vista.fechaUltCompraDPicker.getDate(), vista.observacionesTxt.getText(),
                                vista.materialTxt.getText(), Float.parseFloat(vista.pesoTxt.getText()));
                    } else {
                        modelo.modificarHerramientaNeumatica(filaSeleccionada, vista.nombreTxt.getText(), vista.codigoTxt.getText(),
                                Float.parseFloat(vista.precioTxt.getText()), Integer.parseInt(vista.stockTxt.getText()),
                                vista.marcaTxt.getText(), vista.fechaUltCompraDPicker.getDate(), vista.observacionesTxt.getText(),
                                Float.parseFloat(vista.presionTrabajoTxt.getText()), Float.parseFloat(vista.consumoAireTxt.getText()), vista.inalambricaCheckBox.isSelected());
                    }
                } catch (NumberFormatException ex) {
                    Util.mensajeError("Precio, stock y los datos especificos (menos el material) tienen que ser numeros");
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
            case "Vender":
                int filaVender = vista.tabla.getSelectedRow();
                if (filaVender == -1) {
                    Util.mensajeError("Selecciona en la tabla la herramienta que quieres vender");
                    break;
                }
                Herramienta herramientaVender = modelo.obtenerHerramientas().get(filaVender);
                String textoUnidades = Util.pedirUnidadesVendidas(herramientaVender.getNombre(), herramientaVender.getStock());
                //si le da a cancelar o cierra la ventana no hago nada
                if (textoUnidades == null) {
                    break;
                }
                int unidadesVendidas;
                try {
                    unidadesVendidas = Integer.parseInt(textoUnidades.trim());
                } catch (NumberFormatException ex) {
                    Util.mensajeError("Las unidades vendidas tienen que ser un numero entero");
                    break;
                }
                if (unidadesVendidas <= 0) {
                    Util.mensajeError("Las unidades vendidas tienen que ser mayor que 0");
                    break;
                }
                if (!modelo.venderHerramienta(filaVender, unidadesVendidas)) {
                    Util.mensajeError("No hay suficiente stock. Solo quedan " + herramientaVender.getStock() + " unidades");
                    break;
                }
                limpiarCampos();
                refrescar();
                break;
            case "Importar":
                JFileChooser selectorFichero = Util.crearSelectorFichero(null, "Archivos XML", "xml");
                int opt = selectorFichero.showOpenDialog(null);
                if (opt == JFileChooser.APPROVE_OPTION) {
                    try {
                        modelo.importarXML(selectorFichero.getSelectedFile());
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
                JFileChooser selectorFichero2 = Util.crearSelectorFichero(null, "Archivos XML", "xml");
                int opt2 = selectorFichero2.showSaveDialog(null);
                if (opt2 == JFileChooser.APPROVE_OPTION) {
                    try {
                        modelo.exportarXML(selectorFichero2.getSelectedFile());
                    } catch (ParserConfigurationException ex) {
                        ex.printStackTrace();
                    } catch (TransformerException ex) {
                        ex.printStackTrace();
                    }
                }
                break;
            case "Electrica":
            case "Manual":
            case "Neumatica":
                mostrarCamposSegunTipo();
                break;
        }

    }


    @Override
    public void windowClosing(WindowEvent e) {
        int resp = Util.mensajeConfirmacion("Deseas cerrar la ventana", "Salir");
        if (resp == JOptionPane.OK_OPTION) {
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
                vista.voltajeTxt.setText(String.valueOf(((HerramientaElectrica) herramientaSeleccionada).getVoltaje()));
                vista.inalambricaCheckBox.setSelected(((HerramientaElectrica) herramientaSeleccionada).isInalambrica());
            } else if (herramientaSeleccionada instanceof HerramientaManual) {
                vista.manualRadioButton.doClick();
                vista.materialTxt.setText(((HerramientaManual) herramientaSeleccionada).getMaterial());
                vista.pesoTxt.setText(String.valueOf(((HerramientaManual) herramientaSeleccionada).getPeso()));
            } else {
                vista.neumaticaRadioButton.doClick();
                vista.presionTrabajoTxt.setText(String.valueOf(((HerramientaNeumatica) herramientaSeleccionada).getPresionTrabajo()));
                vista.consumoAireTxt.setText(String.valueOf(((HerramientaNeumatica) herramientaSeleccionada).getConsumoAire()));
                vista.inalambricaCheckBox.setSelected(((HerramientaNeumatica) herramientaSeleccionada).isInalambrica());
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