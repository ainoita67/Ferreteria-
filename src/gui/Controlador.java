package gui;

import base.Categoria;
import base.Producto;
import base.Proveedor;
import util.Util;

import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

//une la vista con el modelo: con el formulario crea objetos Producto y se los pasa al modelo,
//y la tabla se llena con la lista de productos que devuelve el modelo
public class Controlador implements ActionListener, ListSelectionListener, WindowListener, KeyListener {
    private Modelo modelo;
    private Vista vista;
    private ArrayList<Producto> listaProductos;
    private ArrayList<Categoria> listaCategorias;
    private ArrayList<Proveedor> listaProveedores;

    public Controlador(Modelo modelo, Vista vista) {
        this.modelo = modelo;
        this.vista = vista;
        conectarBaseDatos();
        addActionListeners(this);
        addListSelectionListeners(this);
        addWindowListeners(this);
        addKeyListeners(this);
        refrescarTodo();
        borrarCamposProductos();
    }

    // CONEXION

    //si la base de datos no existe, o no tiene exactamente las tablas de la aplicación, pregunta si se crea desde cero.
    //si no se puede conectar o se contesta que no, se cierra: sin base de datos no hay nada que mostrar
    private void conectarBaseDatos() {
        try {
            try {
                modelo.conectar();
            } catch (SQLException e) {
                //1049 es el código de error de MariaDB cuando la base de datos no existe
                if (e.getErrorCode() != 1049) {
                    throw e;
                }
                if (Util.mensajeConfirmacion("La base de datos ferreteria no existe.\n¿Quieres crearla?",
                        "Crear base de datos")) {
                    modelo.crearBaseDatos();
                } else {
                    System.exit(0);
                }
            }
            //la base de datos puede existir pero no ser la nuestra (vacía, a medias o con otras tablas)
            if (!modelo.esBaseDatosCorrecta()) {
                if (Util.mensajeConfirmacion("La base de datos ferreteria no es la que usa la aplicación.\n" +
                        "¿Quieres borrarla y crearla desde cero?", "Crear base de datos")) {
                    modelo.crearBaseDatos();
                } else {
                    System.exit(0);
                }
            }
        } catch (SQLException | IOException e) {
            Util.mensajeError("No se ha podido conectar con la base de datos.\n" +
                    "Comprueba que MariaDB está arrancado y los datos de config.properties");
            e.printStackTrace();
            System.exit(0);
        }
    }

    //desctiva los botones. Se usa cuando no hay conexion para que no se intenten hacer acciones sobre la bdd
    private void activarBotones(boolean activar) {
        vista.btnProductosAnadir.setEnabled(activar);
        vista.btnProductosModificar.setEnabled(activar);
        vista.btnProductosEliminar.setEnabled(activar);
        vista.itemCrearDatosEjemplo.setEnabled(activar);
        vista.txtBuscar.setEnabled(activar);
    }

    //la usan la opción Salir del menú y la X de la ventana
    private void salir() {
        if (Util.mensajeConfirmacion("Deseas cerrar la ventana", "Salir")) {
            try {
                modelo.desconectar();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.exit(0);
        }
    }



    // LISTENERS

    private void addActionListeners(ActionListener listener) {
        vista.btnProductosAnadir.addActionListener(listener);
        vista.btnProductosModificar.addActionListener(listener);
        vista.btnProductosEliminar.addActionListener(listener);
        vista.itemCrearDatosEjemplo.addActionListener(listener);
        vista.itemConectar.addActionListener(listener);
        vista.itemDesconectar.addActionListener(listener);
        vista.itemSalir.addActionListener(listener);
    }

    private void addListSelectionListeners(ListSelectionListener listener) {
        vista.productosTabla.getSelectionModel().addListSelectionListener(listener);
    }

    private void addWindowListeners(WindowListener listener) {
        vista.addWindowListener(listener);
    }

    //el buscador avisa cada vez que se suelta una tecla, para filtrar la tabla mientras se escribe
    private void addKeyListeners(KeyListener listener) {
        vista.txtBuscar.addKeyListener(listener);
    }

    // REFRESCAR TABLAS Y SELECTS

    private void refrescarTodo() {
        refrescarCombos();
        refrescarProductos();
    }

    //los combos guardan los objetos enteros; lo que se ve es su toString
    private void refrescarCombos() {
        try {
            listaCategorias = modelo.consultarCategorias();
            listaProveedores = modelo.consultarProveedores();

            vista.comboCategoria.removeAllItems();
            for (Categoria categoria : listaCategorias) {
                vista.comboCategoria.addItem(categoria);
            }

            vista.comboProveedor.removeAllItems();
            for (Proveedor proveedor : listaProveedores) {
                vista.comboProveedor.addItem(proveedor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void refrescarProductos() {
        try {
            listaProductos = modelo.consultarProductos(listaCategorias, listaProveedores, vista.txtBuscar.getText());
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        //borro todas las filas y las vuelvo a añadir desde la lista
        vista.dtmProductos.setRowCount(0);
        for (Producto producto : listaProductos) {
            String reponer = "";
            if (producto.hayQueReponer()) {
                reponer = "Sí";
            }
            String activo = "No";
            if (producto.isActivo()) {
                activo = "Sí";
            }
            Object[] fila = {
                    producto.getId(),
                    producto.getNombre(),
                    producto.getCategoria().getNombre(),
                    producto.getMarca(),
                    producto.getProveedor().getNombre(),
                    Util.formatearDecimal(producto.getPrecioVenta()) + " €",
                    producto.getOferta() + " %",
                    Util.formatearDecimal(producto.precioConOferta()) + " €",
                    producto.getStock() + " " + textoUnidad(producto.getUnidadMedida()),
                    reponer,
                    activo};
            vista.dtmProductos.addRow(fila);
        }
    }

    // FORMULARIO PRODUCTOS

    //solo mira los obligatorios: descripción, marca, contenido, material, color, medidas, peso y observaciones son opcionales
    private boolean comprobarProductoVacio() {
        return vista.txtNombre.getText().isEmpty() ||
                vista.comboCategoria.getSelectedIndex() == -1 ||
                vista.comboProveedor.getSelectedIndex() == -1 ||
                vista.comboUnidadMedida.getSelectedIndex() == -1 ||
                vista.txtPrecioCompra.getText().isEmpty() ||
                vista.txtPrecioVenta.getText().isEmpty() ||
                vista.txtOferta.getText().isEmpty() ||
                vista.txtStock.getText().isEmpty() ||
                vista.txtStockMinimo.getText().isEmpty();
    }

    //deja los valores por defecto de un producto nuevo: por unidad, sin oferta, stock mínimo 0 y activo
    private void borrarCamposProductos() {
        vista.txtNombre.setText("");
        vista.txtMarca.setText("");
        vista.comboCategoria.setSelectedIndex(-1);
        vista.comboProveedor.setSelectedIndex(-1);
        vista.txtDescripcion.setText("");
        vista.comboUnidadMedida.setSelectedIndex(0);
        vista.txtContenido.setText("");
        vista.txtMaterial.setText("");
        vista.txtColor.setText("");
        vista.txtMedidas.setText("");
        vista.txtPeso.setText("");
        vista.txtPrecioCompra.setText("");
        vista.txtPrecioVenta.setText("");
        vista.txtOferta.setText("0");
        vista.txtStock.setText("");
        vista.txtStockMinimo.setText("0");
        vista.chkActivo.setSelected(true);
        vista.txtObservaciones.setText("");
        vista.txtNombre.requestFocus();
    }

    //texto de la unidad en la columna Stock; vale para una o para varias ("1 caja/s", "12 caja/s")
    private String textoUnidad(String unidad) {
        switch (unidad) {
            case "unidad":
                return "unidad/es";
            case "caja":
                return "caja/s";
            case "paquete":
                return "paquete/s";
            case "metro":
                return "metro/s";
        }
        return unidad;
    }

    //comprueba los números que la base de datos no acepta, para dar un mensaje concreto de cada uno.
    //devuelve true si están bien; si no, enseña el error y devuelve false
    private boolean comprobarNumerosProducto(Producto producto) {
        if (producto.getPrecioCompra() < 0 || producto.getPrecioVenta() < 0) {
            Util.mensajeError("Los precios no pueden ser negativos");
            return false;
        }
        if (producto.getOferta() < 0 || producto.getOferta() > 100) {
            Util.mensajeError("La oferta tiene que estar entre 0 y 100");
            return false;
        }
        if (producto.getStock() < 0 || producto.getStockMinimo() < 0) {
            Util.mensajeError("El stock y el stock mínimo no pueden ser negativos");
            return false;
        }
        //contenido y peso pueden estar vacíos (null); solo se comprueban si se han escrito
        if (producto.getContenido() != null && producto.getContenido() <= 0) {
            Util.mensajeError("El contenido tiene que ser mayor que 0");
            return false;
        }
        if (producto.getPeso() != null && producto.getPeso() < 0) {
            Util.mensajeError("El peso no puede ser negativo");
            return false;
        }
        return true;
    }

    //el producto sale sin id, lo pone la base de datos al guardarlo.
    //lanza NumberFormatException si algún campo numérico no tiene un número
    private Producto crearProductoDelFormulario() {
        return new Producto(
                vista.txtNombre.getText(),
                vista.txtDescripcion.getText(),
                (Categoria) vista.comboCategoria.getSelectedItem(),
                (Proveedor) vista.comboProveedor.getSelectedItem(),
                vista.txtMarca.getText(),
                String.valueOf(vista.comboUnidadMedida.getSelectedItem()),
                Util.leerEnteroOpcional(vista.txtContenido),
                vista.txtMaterial.getText(),
                vista.txtColor.getText(),
                vista.txtMedidas.getText(),
                Util.leerDecimalOpcional(vista.txtPeso),
                Util.leerDecimal(vista.txtPrecioCompra),
                Util.leerDecimal(vista.txtPrecioVenta),
                Integer.parseInt(vista.txtOferta.getText()),
                Integer.parseInt(vista.txtStock.getText()),
                Integer.parseInt(vista.txtStockMinimo.getText()),
                vista.txtObservaciones.getText(),
                vista.chkActivo.isSelected());
    }

    private void mostrarProducto(Producto producto) {
        vista.txtNombre.setText(producto.getNombre());
        vista.txtMarca.setText(producto.getMarca());
        //el producto guarda el mismo objeto que está en el combo, por eso el combo lo encuentra
        vista.comboCategoria.setSelectedItem(producto.getCategoria());
        vista.comboProveedor.setSelectedItem(producto.getProveedor());
        vista.txtDescripcion.setText(producto.getDescripcion());
        vista.comboUnidadMedida.setSelectedItem(producto.getUnidadMedida());
        vista.txtContenido.setText("");
        if (producto.getContenido() != null) {
            vista.txtContenido.setText(String.valueOf(producto.getContenido()));
        }
        vista.txtMaterial.setText(producto.getMaterial());
        vista.txtColor.setText(producto.getColor());
        vista.txtMedidas.setText(producto.getMedidas());
        vista.txtPeso.setText("");
        if (producto.getPeso() != null) {
            vista.txtPeso.setText(Util.formatearDecimal(producto.getPeso()));
        }
        vista.txtPrecioCompra.setText(Util.formatearDecimal(producto.getPrecioCompra()));
        vista.txtPrecioVenta.setText(Util.formatearDecimal(producto.getPrecioVenta()));
        vista.txtOferta.setText(String.valueOf(producto.getOferta()));
        vista.txtStock.setText(String.valueOf(producto.getStock()));
        vista.txtStockMinimo.setText(String.valueOf(producto.getStockMinimo()));
        vista.chkActivo.setSelected(producto.isActivo());
        vista.txtObservaciones.setText(producto.getObservaciones());
    }

    // EVENTOS

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        switch (command) {
            case "crearDatosEjemplo":
                if (Util.mensajeConfirmacion("Se borrarán todos los datos y se cargarán los de ejemplo.\n" +
                        "¿Quieres continuar?", "Crear datos de ejemplo")) {
                    try {
                        modelo.crearDatosEjemplo();
                    } catch (SQLException | IOException ex) {
                        Util.mensajeError("No se han podido crear los datos de ejemplo");
                        ex.printStackTrace();
                        break;
                    }
                    refrescarTodo();
                    borrarCamposProductos();
                }
                break;
            case "Desconectar":
                try {
                    modelo.desconectar();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                //vacío la tabla y los combos porque sin conexión no se pueden mantener al día
                vista.dtmProductos.setRowCount(0);
                vista.comboCategoria.removeAllItems();
                vista.comboProveedor.removeAllItems();
                borrarCamposProductos();
                activarBotones(false);
                //no se puede volver a desconecar. Se activa conectar
                vista.itemConectar.setVisible(true);
                vista.itemDesconectar.setVisible(false);
                break;
            case "Conectar":
                try {
                    modelo.conectar();
                } catch (SQLException ex) {
                    Util.mensajeError("No se ha podido conectar con la base de datos.\n" +
                            "Comprueba que MariaDB está arrancado y los datos de config.properties");
                    ex.printStackTrace();
                    break;
                }
                refrescarTodo();
                activarBotones(true);
                //ahora solo tiene sentido Desconectar
                vista.itemConectar.setVisible(false);
                vista.itemDesconectar.setVisible(true);
                break;
            case "Salir":
                salir();
                break;
            case "anadirProducto":
                if (comprobarProductoVacio()) {
                    Util.mensajeError("Los siguientes campos no pueden estar vacios:\nNombre\nCategoria\nProveedor" +
                            "\nUnidad de medida\nPrecio de compra\nPrecio de venta\nOferta\nStock\nStock minimo");
                    break;
                }
                try {
                    Producto productoNuevo = crearProductoDelFormulario();
                    if (!comprobarNumerosProducto(productoNuevo)) {
                        break;
                    }
                    modelo.insertarProducto(productoNuevo);
                } catch (NumberFormatException ex) {
                    Util.mensajeError("Los precios y el peso tienen que ser numeros.\n" +
                            "Contenido, oferta y stock tienen que ser numeros enteros");
                    break;
                } catch (SQLException ex) {
                    //aquí solo llegan errores raros, los números ya se han comprobado antes
                    Util.mensajeError("No se ha podido guardar el producto");
                    ex.printStackTrace();
                    break;
                }
                borrarCamposProductos();
                refrescarProductos();
                break;
            case "modificarProducto":
                int filaModificar = vista.productosTabla.getSelectedRow();
                if (filaModificar == -1) {
                    Util.mensajeError("Selecciona en la tabla el producto que quieres modificar");
                    break;
                }
                if (comprobarProductoVacio()) {
                    Util.mensajeError("Los siguientes campos no pueden estar vacios:\nNombre\nCategoria\nProveedor" +
                            "\nUnidad de medida\nPrecio de compra\nPrecio de venta\nOferta\nStock\nStock minimo");
                    break;
                }
                try {
                    Producto productoModificado = crearProductoDelFormulario();
                    //el producto nuevo no tiene id, le pongo el del producto seleccionado para que se cambie ese
                    productoModificado.setId(listaProductos.get(filaModificar).getId());
                    if (!comprobarNumerosProducto(productoModificado)) {
                        break;
                    }
                    modelo.modificarProducto(productoModificado);
                } catch (NumberFormatException ex) {
                    Util.mensajeError("Los precios y el peso tienen que ser numeros.\n" +
                            "Contenido, oferta y stock tienen que ser numeros enteros");
                    break;
                } catch (SQLException ex) {
                    //aquí solo llegan errores raros, los números ya se han comprobado antes
                    Util.mensajeError("No se ha podido modificar el producto");
                    ex.printStackTrace();
                    break;
                }
                borrarCamposProductos();
                refrescarProductos();
                break;
            case "eliminarProducto":
                int filaEliminar = vista.productosTabla.getSelectedRow();
                if (filaEliminar == -1) {
                    Util.mensajeError("Selecciona en la tabla el producto que quieres eliminar");
                    break;
                }
                if (Util.mensajeConfirmacion("¿Seguro que quieres eliminar el producto seleccionado?", "Eliminar")) {
                    try {
                        modelo.borrarProducto(listaProductos.get(filaEliminar).getId());
                    } catch (SQLException ex) {
                        //la base de datos no deja borrar un producto que ya se ha vendido (está en detalle_compra)
                        Util.mensajeError("No se puede eliminar porque el producto aparece en alguna compra.\n" +
                                "Si ya no se vende, desmarca Activo y pulsa Modificar");
                        ex.printStackTrace();
                        break;
                    }
                    borrarCamposProductos();
                    refrescarProductos();
                }
                break;
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        int filaSeleccionada = vista.productosTabla.getSelectedRow();
        //cuando valueIsAdjusting es false la selección ya ha terminado (ratón soltado o tecla pulsada)
        if (!e.getValueIsAdjusting() && filaSeleccionada != -1) {
            mostrarProducto(listaProductos.get(filaSeleccionada));
        }
    }

    @Override
    public void windowClosing(WindowEvent e) {
        salir();
    }

    //estos métodos los obliga a tener WindowListener, pero no se usan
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

    //al soltar una tecla en el buscador se vuelve a llenar la tabla solo con los que coinciden
    @Override
    public void keyReleased(KeyEvent e) {
        refrescarProductos();
    }

    //estos métodos los obliga a tener KeyListener, pero no se usan
    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }
}
