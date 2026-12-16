package gui;

import base.Categoria;
import base.Cliente;
import base.Compra;
import base.DetalleCompra;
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
import java.time.LocalDate;
import java.util.ArrayList;

//une la vista con el modelo: con el formulario crea objetos Producto y se los pasa al modelo,
//y la tabla se llena con la lista de productos que devuelve el modelo
public class Controlador implements ActionListener, ListSelectionListener, WindowListener, KeyListener {
    private Modelo modelo;
    private Vista vista;
    private ArrayList<Producto> listaProductos;
    private ArrayList<Categoria> listaCategorias;
    private ArrayList<Proveedor> listaProveedores;
    private ArrayList<Cliente> listaClientes;
    private ArrayList<Producto> listaProductosVenta;
    private Compra ventaActual;

    public Controlador(Modelo modelo, Vista vista) {
        this.modelo = modelo;
        this.vista = vista;
        conectarBaseDatos();
        addActionListeners(this);
        addListSelectionListeners(this);
        addWindowListeners(this);
        addKeyListeners(this);
        //la venta tiene que existir antes de llenar el combo de clientes, porque al llenarlo avisa al controlador
        borrarCamposVenta();
        refrescarTodo();
        borrarCamposProductos();
        borrarCamposClientes();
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
        vista.chkSoloActivos.setEnabled(activar);
        vista.btnClientesAnadir.setEnabled(activar);
        vista.btnClientesModificar.setEnabled(activar);
        vista.btnClientesEliminar.setEnabled(activar);
        vista.txtBuscarCliente.setEnabled(activar);
        vista.chkSoloActivosCliente.setEnabled(activar);
        vista.txtBuscarVenta.setEnabled(activar);
        vista.btnCambiarCantidad.setEnabled(activar);
        vista.btnQuitarLinea.setEnabled(activar);
        vista.btnGuardarVenta.setEnabled(activar);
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
        vista.chkSoloActivos.addActionListener(listener);
        vista.btnClientesAnadir.addActionListener(listener);
        vista.btnClientesModificar.addActionListener(listener);
        vista.btnClientesEliminar.addActionListener(listener);
        vista.chkSoloActivosCliente.addActionListener(listener);
        vista.btnCambiarCantidad.addActionListener(listener);
        vista.btnQuitarLinea.addActionListener(listener);
        vista.btnGuardarVenta.addActionListener(listener);
        vista.comboClienteVenta.addActionListener(listener);
        vista.itemCrearDatosEjemplo.addActionListener(listener);
        vista.itemConectar.addActionListener(listener);
        vista.itemDesconectar.addActionListener(listener);
        vista.itemSalir.addActionListener(listener);
    }

    private void addListSelectionListeners(ListSelectionListener listener) {
        vista.productosTabla.getSelectionModel().addListSelectionListener(listener);
        vista.clientesTabla.getSelectionModel().addListSelectionListener(listener);
        vista.ventaProductosTabla.getSelectionModel().addListSelectionListener(listener);
        vista.lineasVentaTabla.getSelectionModel().addListSelectionListener(listener);
    }

    private void addWindowListeners(WindowListener listener) {
        vista.addWindowListener(listener);
    }

    //el buscador avisa cada vez que se suelta una tecla, para filtrar la tabla mientras se escribe
    private void addKeyListeners(KeyListener listener) {
        vista.txtBuscar.addKeyListener(listener);
        vista.txtBuscarCliente.addKeyListener(listener);
        vista.txtBuscarVenta.addKeyListener(listener);
    }

    // REFRESCAR TABLAS Y SELECTS

    private void refrescarTodo() {
        refrescarCombos();
        refrescarProductos();
        refrescarClientes();
        refrescarProductosVenta();
        refrescarClientesVenta();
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
            listaProductos = modelo.consultarProductos(listaCategorias, listaProveedores, vista.txtBuscar.getText(),
                    vista.chkSoloActivos.isSelected());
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

    private void refrescarClientes() {
        try {
            listaClientes = modelo.consultarClientes(vista.txtBuscarCliente.getText(),
                    vista.chkSoloActivosCliente.isSelected());
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        //borro todas las filas y las vuelvo a añadir desde la lista
        vista.dtmClientes.setRowCount(0);
        for (Cliente cliente : listaClientes) {
            String socio = "No";
            if (cliente.isSocio()) {
                socio = "Sí";
            }
            String activo = "No";
            if (cliente.isActivo()) {
                activo = "Sí";
            }
            Object[] fila = {
                    cliente.getId(),
                    cliente.getNif(),
                    cliente.getNombre(),
                    cliente.getApellidos(),
                    cliente.getTelefono(),
                    cliente.getEmail(),
                    socio,
                    Util.formatearFecha(cliente.getFechaAlta()),
                    activo};
            vista.dtmClientes.addRow(fila);
        }
    }

    //en ventas solo salen los productos activos: los dados de baja ya no se venden
    private void refrescarProductosVenta() {
        try {
            listaProductosVenta = modelo.consultarProductos(listaCategorias, listaProveedores,
                    vista.txtBuscarVenta.getText(), true);
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        vista.dtmProductosVenta.setRowCount(0);
        for (Producto producto : listaProductosVenta) {
            Object[] fila = {
                    producto.getNombre(),
                    Util.formatearDecimal(producto.getPrecioVenta()) + " €",
                    producto.getOferta() + " %",
                    Util.formatearDecimal(producto.precioConOferta()) + " €",
                    producto.getStock() + " " + textoUnidad(producto.getUnidadMedida())};
            vista.dtmProductosVenta.addRow(fila);
        }
    }

    //en el combo solo salen los clientes activos; empieza sin ninguno elegido porque el cliente es opcional
    private void refrescarClientesVenta() {
        vista.comboClienteVenta.removeAllItems();
        try {
            for (Cliente cliente : modelo.consultarClientes("", true)) {
                vista.comboClienteVenta.addItem(cliente);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        vista.comboClienteVenta.setSelectedIndex(-1);
    }

    //la tabla de la venta se llena con las líneas de ventaActual y se actualiza el total
    private void refrescarLineasVenta() {
        vista.dtmLineasVenta.setRowCount(0);
        for (DetalleCompra linea : ventaActual.getLineas()) {
            Object[] fila = {
                    linea.getProducto().getNombre(),
                    Util.formatearDecimal(linea.getPrecioUnitario()) + " €",
                    linea.getCantidad(),
                    linea.getOferta() + " %",
                    Util.formatearDecimal(linea.subtotal()) + " €"};
            vista.dtmLineasVenta.addRow(fila);
        }
        vista.lblTotalSinOfertas.setText(Util.formatearDecimal(ventaActual.totalSinOfertas()) + " €");
        vista.lblTotalOfertas.setText(Util.formatearDecimal(ventaActual.totalConOfertas()) + " €");
        vista.lblTotalVenta.setText(Util.formatearDecimal(ventaActual.total()) + " €");
        //el aviso de socio solo se ve si el cliente elegido lo es
        vista.lblSocioVenta.setVisible(ventaActual.tieneDescuentoSocio());
        vista.txtCantidadLinea.setText("");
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

    // FORMULARIO CLIENTES

    //solo mira los obligatorios: NIF, apellidos, email y dirección son opcionales
    private boolean comprobarClienteVacio() {
        return vista.txtNombreCliente.getText().isEmpty() ||
                vista.txtTelefonoCliente.getText().isEmpty() ||
                vista.fechaAltaCliente.getDate() == null;
    }

    //deja los valores por defecto de un cliente nuevo: no es socio, está activo y se da de alta hoy
    private void borrarCamposClientes() {
        vista.txtNifCliente.setText("");
        vista.txtNombreCliente.setText("");
        vista.txtApellidosCliente.setText("");
        vista.txtTelefonoCliente.setText("");
        vista.txtEmailCliente.setText("");
        vista.txtDireccionCliente.setText("");
        vista.fechaAltaCliente.setDate(LocalDate.now());
        vista.chkSocioCliente.setSelected(false);
        vista.chkActivoCliente.setSelected(true);
    }

    //comprueba lo que la base de datos no acepta, para dar un mensaje concreto.
    //devuelve true si está bien; si no, enseña el error y devuelve false
    private boolean comprobarDatosCliente(Cliente cliente) {
        if (cliente.getNif() != null && cliente.getNif().length() != 9) {
            Util.mensajeError("El NIF tiene que tener 9 caracteres, por ejemplo 12345678Z");
            return false;
        }
        return true;
    }

    //el cliente sale sin id, lo pone la base de datos al guardarlo
    private Cliente crearClienteDelFormulario() {
        //el NIF vacío se guarda como NULL: la columna no deja repetir NIF y dos textos vacíos serían iguales
        String nif = vista.txtNifCliente.getText();
        if (nif.isEmpty()) {
            nif = null;
        }
        return new Cliente(
                nif,
                vista.txtNombreCliente.getText(),
                vista.txtApellidosCliente.getText(),
                vista.txtTelefonoCliente.getText(),
                vista.txtEmailCliente.getText(),
                vista.txtDireccionCliente.getText(),
                vista.chkSocioCliente.isSelected(),
                vista.fechaAltaCliente.getDate(),
                vista.chkActivoCliente.isSelected());
    }

    private void mostrarCliente(Cliente cliente) {
        vista.txtNifCliente.setText(cliente.getNif());
        vista.txtNombreCliente.setText(cliente.getNombre());
        vista.txtApellidosCliente.setText(cliente.getApellidos());
        vista.txtTelefonoCliente.setText(cliente.getTelefono());
        vista.txtEmailCliente.setText(cliente.getEmail());
        vista.txtDireccionCliente.setText(cliente.getDireccion());
        vista.fechaAltaCliente.setDate(cliente.getFechaAlta());
        vista.chkSocioCliente.setSelected(cliente.isSocio());
        vista.chkActivoCliente.setSelected(cliente.isActivo());
    }

    // VENTA

    //empieza una venta vacía: sin cliente y sin método de pago (hay que elegirlo)
    private void borrarCamposVenta() {
        ventaActual = new Compra(null, null, new ArrayList<>());
        vista.comboClienteVenta.setSelectedIndex(-1);
        vista.comboMetodoPago.setSelectedIndex(-1);
        refrescarLineasVenta();
    }

    //si el producto ya está en la venta se suma 1 a su cantidad, porque la base de datos
    //no deja repetir el mismo producto en una compra; si no, se añade una línea nueva con cantidad 1
    private void anadirProductoVenta(Producto producto) {
        for (DetalleCompra linea : ventaActual.getLineas()) {
            //se compara el id porque la lista de productos se vuelve a leer y los objetos cambian
            if (linea.getProducto().getId() == producto.getId()) {
                if (linea.getCantidad() + 1 > producto.getStock()) {
                    Util.mensajeError("No hay más stock de " + producto.getNombre());
                    return;
                }
                linea.setCantidad(linea.getCantidad() + 1);
                refrescarLineasVenta();
                return;
            }
        }
        if (producto.getStock() < 1) {
            Util.mensajeError("No queda stock de " + producto.getNombre());
            return;
        }
        //el precio y la oferta se copian ahora, así la venta guarda los de hoy aunque luego cambien
        ventaActual.getLineas().add(new DetalleCompra(producto, 1, producto.getPrecioVenta(), producto.getOferta()));
        refrescarLineasVenta();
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
                    //los productos de la venta a medias ya no existen
                    borrarCamposVenta();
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
                vista.dtmClientes.setRowCount(0);
                vista.dtmProductosVenta.setRowCount(0);
                vista.comboClienteVenta.removeAllItems();
                vista.comboCategoria.removeAllItems();
                vista.comboProveedor.removeAllItems();
                borrarCamposProductos();
                borrarCamposClientes();
                borrarCamposVenta();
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
                refrescarProductosVenta();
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
                refrescarProductosVenta();
                break;
            case "eliminarProducto":
                int filaEliminar = vista.productosTabla.getSelectedRow();
                if (filaEliminar == -1) {
                    Util.mensajeError("Selecciona en la tabla el producto que quieres eliminar");
                    break;
                }
                if (!listaProductos.get(filaEliminar).isActivo()) {
                    Util.mensajeError("Ese producto ya está dado de baja");
                    break;
                }
                //no se borra: se da de baja para que las compras antiguas sigan sabiendo qué se vendió
                if (Util.mensajeConfirmacion("¿Seguro que quieres dar de baja el producto seleccionado?\n" +
                        "Esta acción puede ser revertida", "Eliminar")) {
                    try {
                        modelo.darDeBajaProducto(listaProductos.get(filaEliminar).getId());
                    } catch (SQLException ex) {
                        Util.mensajeError("No se ha podido dar de baja el producto");
                        ex.printStackTrace();
                        break;
                    }
                    borrarCamposProductos();
                    refrescarProductos();
                    refrescarProductosVenta();
                }
                break;
            case "filtrarProductos":
                //al marcar o desmarcar "Solo activos" se vuelve a llenar la tabla
                refrescarProductos();
                break;
            case "filtrarClientes":
                //al marcar o desmarcar "Solo activos" se vuelve a llenar la tabla
                refrescarClientes();
                break;
            case "elegirClienteVenta":
                //el combo guarda los objetos Cliente enteros; sin cliente elegido devuelve null.
                //se recalculan los totales porque puede cambiar el descuento de socio
                ventaActual.setCliente((Cliente) vista.comboClienteVenta.getSelectedItem());
                refrescarLineasVenta();
                break;
            case "cambiarCantidad":
                int filaCantidad = vista.lineasVentaTabla.getSelectedRow();
                if (filaCantidad == -1) {
                    Util.mensajeError("Selecciona en la venta el producto al que quieres cambiar la cantidad");
                    break;
                }
                DetalleCompra lineaCambiar = ventaActual.getLineas().get(filaCantidad);
                int cantidadNueva;
                try {
                    cantidadNueva = Integer.parseInt(vista.txtCantidadLinea.getText());
                } catch (NumberFormatException ex) {
                    Util.mensajeError("La cantidad tiene que ser un número entero");
                    break;
                }
                if (cantidadNueva < 1) {
                    Util.mensajeError("La cantidad tiene que ser al menos 1. Para quitarlo pulsa Quitar producto");
                    break;
                }
                if (cantidadNueva > lineaCambiar.getProducto().getStock()) {
                    Util.mensajeError("Solo quedan " + lineaCambiar.getProducto().getStock() + " de " +
                            lineaCambiar.getProducto().getNombre());
                    break;
                }
                lineaCambiar.setCantidad(cantidadNueva);
                refrescarLineasVenta();
                break;
            case "quitarLinea":
                int filaQuitar = vista.lineasVentaTabla.getSelectedRow();
                if (filaQuitar == -1) {
                    Util.mensajeError("Selecciona en la venta el producto que quieres quitar");
                    break;
                }
                ventaActual.getLineas().remove(filaQuitar);
                refrescarLineasVenta();
                break;
            case "guardarVenta":
                if (ventaActual.getLineas().isEmpty()) {
                    Util.mensajeError("Añade algún producto a la venta");
                    break;
                }
                if (vista.comboMetodoPago.getSelectedIndex() == -1) {
                    Util.mensajeError("Elige el método de pago");
                    break;
                }
                ventaActual.setMetodoPago((String) vista.comboMetodoPago.getSelectedItem());
                if (Util.mensajeConfirmacion("¿Guardar la venta por " + Util.formatearDecimal(ventaActual.total()) +
                        " €?", "Guardar venta")) {
                    try {
                        modelo.guardarCompra(ventaActual);
                    } catch (SQLException ex) {
                        //por ejemplo si mientras tanto se ha cambiado el stock y ya no hay suficiente
                        Util.mensajeError("No se ha podido guardar la venta. Comprueba que sigue habiendo stock");
                        ex.printStackTrace();
                        break;
                    }
                    borrarCamposVenta();
                    //el stock ha bajado, así que las dos tablas de productos cambian
                    refrescarProductos();
                    refrescarProductosVenta();
                }
                break;
            case "anadirCliente":
                if (comprobarClienteVacio()) {
                    Util.mensajeError("Los siguientes campos no pueden estar vacios:\nNombre\nTelefono\nFecha de alta");
                    break;
                }
                try {
                    Cliente clienteNuevo = crearClienteDelFormulario();
                    if (!comprobarDatosCliente(clienteNuevo)) {
                        break;
                    }
                    modelo.insertarCliente(clienteNuevo);
                } catch (SQLException ex) {
                    //1062 es el código de error de MariaDB cuando se repite un valor que tiene que ser único
                    if (ex.getErrorCode() == 1062) {
                        Util.mensajeError("Ya hay un cliente con ese NIF");
                    } else {
                        Util.mensajeError("No se ha podido guardar el cliente");
                    }
                    ex.printStackTrace();
                    break;
                }
                borrarCamposClientes();
                refrescarClientes();
                refrescarClientesVenta();
                break;
            case "modificarCliente":
                int filaModificarCliente = vista.clientesTabla.getSelectedRow();
                if (filaModificarCliente == -1) {
                    Util.mensajeError("Selecciona en la tabla el cliente que quieres modificar");
                    break;
                }
                if (comprobarClienteVacio()) {
                    Util.mensajeError("Los siguientes campos no pueden estar vacios:\nNombre\nTelefono\nFecha de alta");
                    break;
                }
                try {
                    Cliente clienteModificado = crearClienteDelFormulario();
                    //el cliente nuevo no tiene id, le pongo el del cliente seleccionado para que se cambie ese
                    clienteModificado.setId(listaClientes.get(filaModificarCliente).getId());
                    if (!comprobarDatosCliente(clienteModificado)) {
                        break;
                    }
                    modelo.modificarCliente(clienteModificado);
                } catch (SQLException ex) {
                    if (ex.getErrorCode() == 1062) {
                        Util.mensajeError("Ya hay un cliente con ese NIF");
                    } else {
                        Util.mensajeError("No se ha podido modificar el cliente");
                    }
                    ex.printStackTrace();
                    break;
                }
                borrarCamposClientes();
                refrescarClientes();
                refrescarClientesVenta();
                break;
            case "eliminarCliente":
                int filaEliminarCliente = vista.clientesTabla.getSelectedRow();
                if (filaEliminarCliente == -1) {
                    Util.mensajeError("Selecciona en la tabla el cliente que quieres eliminar");
                    break;
                }
                if (!listaClientes.get(filaEliminarCliente).isActivo()) {
                    Util.mensajeError("Ese cliente ya está dado de baja");
                    break;
                }
                //no se borra: se da de baja para que sus compras sigan sabiendo de quién son
                if (Util.mensajeConfirmacion("¿Seguro que quieres dar de baja el cliente seleccionado?\n" +
                        "Esta acción puede ser revertida", "Eliminar")) {
                    try {
                        modelo.darDeBajaCliente(listaClientes.get(filaEliminarCliente).getId());
                    } catch (SQLException ex) {
                        Util.mensajeError("No se ha podido dar de baja el cliente");
                        ex.printStackTrace();
                        break;
                    }
                    borrarCamposClientes();
                    refrescarClientes();
                    refrescarClientesVenta();
                }
                break;
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        //cuando valueIsAdjusting es true la selección todavía no ha terminado (ratón sin soltar)
        if (e.getValueIsAdjusting()) {
            return;
        }
        //e.getSource() dice de qué tabla viene el aviso
        if (e.getSource().equals(vista.productosTabla.getSelectionModel())) {
            int filaSeleccionada = vista.productosTabla.getSelectedRow();
            if (filaSeleccionada != -1) {
                mostrarProducto(listaProductos.get(filaSeleccionada));
            }
        } else if (e.getSource().equals(vista.clientesTabla.getSelectionModel())) {
            int filaSeleccionada = vista.clientesTabla.getSelectedRow();
            if (filaSeleccionada != -1) {
                mostrarCliente(listaClientes.get(filaSeleccionada));
            }
        } else if (e.getSource().equals(vista.ventaProductosTabla.getSelectionModel())) {
            int filaSeleccionada = vista.ventaProductosTabla.getSelectedRow();
            if (filaSeleccionada != -1) {
                anadirProductoVenta(listaProductosVenta.get(filaSeleccionada));
                //se quita la selección para que al pulsar otra vez el mismo producto se vuelva a añadir
                vista.ventaProductosTabla.clearSelection();
            }
        } else if (e.getSource().equals(vista.lineasVentaTabla.getSelectionModel())) {
            int filaSeleccionada = vista.lineasVentaTabla.getSelectedRow();
            if (filaSeleccionada != -1) {
                vista.txtCantidadLinea.setText(String.valueOf(ventaActual.getLineas().get(filaSeleccionada).getCantidad()));
            }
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
        //e.getSource() dice en qué buscador se ha escrito
        if (e.getSource().equals(vista.txtBuscar)) {
            refrescarProductos();
        } else if (e.getSource().equals(vista.txtBuscarCliente)) {
            refrescarClientes();
        } else if (e.getSource().equals(vista.txtBuscarVenta)) {
            refrescarProductosVenta();
        }
    }

    //estos métodos los obliga a tener KeyListener, pero no se usan
    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }
}
