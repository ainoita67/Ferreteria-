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

/**
 * Controlador de la aplicación: une la vista con el modelo.
 * <p>
 * Añade Listeners a los botones y los radiobuttons de la ventana, la selección de filas de la tabla y el cierre de la ventana.
 * Comprueba los datos del formulario antes de pasarlos al modelo y refresca la tabla después de cada cambio.
 *
 * @author ainoa lopez lizana
 */
public class FerreteriaControlador implements ActionListener, ListSelectionListener, WindowListener {
    /**
     * Ventana con el formulario y la tabla. Esta es una instancia de la clase creada en Ventana.java
     */
    private Ventana vista;
    /**
     * Modelo con la lista de herramientas.
     */
    private FerreteriaModelo modelo;

    /**
     *
     * Constructor del controlador, registra los listeners en la vista y muestra los campos del tipo seleccionado.
     *
     * @param vista ventana de la aplicación
     * @param modelo modelo con las herramientas
     */
    public FerreteriaControlador(Ventana vista, FerreteriaModelo modelo) {
        this.vista = vista;
        this.modelo = modelo;
        addActionListener(this);
        addListSelectionListener(this);
        addWindowListener(this);
        mostrarCamposSegunTipo();
    }

    /**
     * Comprueba si falta algún dato obligatorio: los comunes y los del tipo de herramienta seleccionado.
     * Las observaciones son opcionales.
     * Se llama al crear o editar principalmente
     *
     * @return {@code true} si hay algún campo obligatorio vacío
     */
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

    /**
     * Vacía todos los campos del formulario y pone el cursor en el código.
     */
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

    /**
     * Muestra solo los campos del tipo de herramienta seleccionado:
     * <ul>
     * <li>Eléctrica: potencia, voltaje e inalámbrica.</li>
     * <li>Manual: material y peso.</li>
     * <li>Neumática: presión de trabajo, consumo de aire e inalámbrica.</li>
     * </ul>
     */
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

    /**
     * Devuelve el nombre de los campos que deberia tener del tipo seleccionado.
     * Se usa en el mensaje de error cuando faltan campos por rellenar.
     *
     * @return los nombres de los campos, uno por línea
     */
    private String campoEspecifico() {
        if (vista.electricaRadioButton.isSelected()) {
            return "Potencia\nVoltaje";
        } else if (vista.manualRadioButton.isSelected()) {
            return "Material\nPeso";
        } else {
            return "Presion de trabajo\nConsumo de aire";
        }
    }

    /**
     * Vuelve a llenar la tabla con las herramientas del modelo, en el mismo orden que la lista.
     */
    public void refrescar() {
        //borro todas las filas y las vuelvo a añadir desde el array
        vista.dtmHerramientas.setRowCount(0);
        for (Herramienta herramienta : modelo.obtenerHerramientas()) {
            String tipo;
            String datosEspecificos;
            if (herramienta instanceof HerramientaElectrica) {
                HerramientaElectrica electrica = (HerramientaElectrica) herramienta;
                tipo = "Electrica";
                datosEspecificos = electrica.getPotencia() + "W, " + electrica.getVoltaje() + "V, " + electrica.cable();
            } else if (herramienta instanceof HerramientaManual) {
                HerramientaManual manual = (HerramientaManual) herramienta;
                tipo = "Manual";
                datosEspecificos = manual.getMaterial() + ", " + manual.getPeso() + "kg";
            } else {
                HerramientaNeumatica neumatica = (HerramientaNeumatica) herramienta;
                tipo = "Neumatica";
                datosEspecificos = neumatica.getPresionTrabajo() + "bar, " + neumatica.getConsumoAire() + "l/min, " + neumatica.cable();
            }
            Object[] fila = {tipo, herramienta.getCodigo(), herramienta.getNombre(),
                    herramienta.getMarca(), herramienta.getPrecio(), herramienta.getStock(),
                    herramienta.getFechaUltComprra(), datosEspecificos};
            vista.dtmHerramientas.addRow(fila);
        }
    }

    /**
     * Registra el listener en los botones y en los radiobuttons de tipo para ñhacerlo de golpe y no uno por uno.
     *
     * @param listener el que atiende las pulsaciones
     */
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

    /**
     * Registra el listener de selección de filas de la tabla.
     *
     * @param listener el que atiende los cambios de selección
     */
    private void addListSelectionListener(ListSelectionListener listener) {
        vista.tabla.getSelectionModel().addListSelectionListener(listener);
    }

    /**
     * Registra el listener de eventos de la ventana.
     *
     * @param listener el que atiende el cierre de la ventana
     */
    private void addWindowListener(WindowListener listener) {
        vista.frame.addWindowListener(listener);
    }

    /**
     * Gestiona la pulsación de los botones y de los radiobuttons, según su texto:
     * <ul>
     * <li><b>Nuevo</b>: comprueba los datos y añade la herramienta.</li>
     * <li><b>Modificar</b>: cambia la herramienta seleccionada en la tabla.</li>
     * <li><b>Eliminar</b>: borra la herramienta seleccionada después de pedir confirmación.</li>
     * <li><b>Vender</b>: pide las unidades vendidas, comprueba el stock y lo descuenta.</li>
     * <li><b>Importar</b> / <b>Exportar</b>: carga o guarda las herramientas en un fichero XML.</li>
     * <li><b>Electrica</b> / <b>Manual</b> / <b>Neumatica</b>: muestra los campos de ese tipo.</li>
     * </ul>
     *
     * @param e evento con el texto del botón pulsado
     */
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


    /**
     * Pide confirmación antes de cerrar la aplicación.
     *
     * @param e evento de cierre de la ventana
     */
    @Override
    public void windowClosing(WindowEvent e) {
        int resp = Util.mensajeConfirmacion("Deseas cerrar la ventana", "Salir");
        if (resp == JOptionPane.OK_OPTION) {
            System.exit(0);
        }
    }


    /**
     * Al pulsar una fila de la tabla rellena el formulario con los datos de esa herramienta
     * y marca el radiobutton de su tipo.
     *
     * @param e evento de cambio de selección
     */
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

    /**
     * No se usa.
     *
     * @param e evento de la ventana
     */
    @Override
    public void windowOpened(WindowEvent e) {

    }

    /**
     * No se usa.
     *
     * @param e evento de la ventana
     */
    @Override
    public void windowIconified(WindowEvent e) {

    }

    /**
     * No se usa.
     *
     * @param e evento de la ventana
     */
    @Override
    public void windowDeiconified(WindowEvent e) {

    }

    /**
     * No se usa.
     *
     * @param e evento de la ventana
     */
    @Override
    public void windowActivated(WindowEvent e) {

    }

    /**
     * No se usa.
     *
     * @param e evento de la ventana
     */
    @Override
    public void windowDeactivated(WindowEvent e) {

    }

    /**
     * No se usa.
     *
     * @param e evento de la ventana
     */
    @Override
    public void windowClosed(WindowEvent e) {

    }



}