package gui;

import base.enums.UnidadesMedida;
import com.jgoodies.forms.layout.CellConstraints;
import com.jgoodies.forms.layout.FormLayout;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

//los componentes no son privados para que el controlador, que está en el mismo paquete, pueda usarlos
public class Vista extends JFrame {
    private final static String TITULO_FRAME = "FerreteriaMVC";
    JPanel panel1;
    JTabbedPane tabbedPane1;

    //productos
    JPanel JPanelProductos;
    JTextField txtNombre;
    JTextField txtMarca;
    JComboBox comboCategoria;
    JComboBox comboProveedor;
    JTextField txtDescripcion;
    JComboBox comboUnidadMedida;
    JTextField txtContenido;
    JTextField txtMaterial;
    JTextField txtColor;
    JTextField txtMedidas;
    JTextField txtPeso;
    JTextField txtPrecioCompra;
    JTextField txtPrecioVenta;
    JTextField txtOferta;
    JCheckBox chkActivo;
    JTextField txtStock;
    JTextField txtStockMinimo;
    JTextArea txtObservaciones;
    JButton btnProductosAnadir;
    JButton btnProductosModificar;
    JButton btnProductosEliminar;
    JTable productosTabla;
    JTextField txtBuscar;
    private JLabel titulo;
    private JPanel cabeceraPanel;
    private JPanel datosPanel;
    private JPanel caracteristicasPanel;
    private JPanel precioStockPanel;
    private JPanel observacionesPanel;
    private JPanel botoneraPanel;
    private JPanel tablaPanel;

    //clientes
    JPanel JPanelClientes;

    //ventas
    JPanel JPanelVentas;

    //default table model
    DefaultTableModel dtmProductos;

    //menubar
    JMenuItem itemCrearDatosEjemplo;
    JMenuItem itemConectar;
    JMenuItem itemDesconectar;
    JMenuItem itemSalir;

    public Vista() {
        super(TITULO_FRAME);
        initFrame();
    }

    public void initFrame() {
        this.setContentPane(panel1);
        //no se cierra sola, el controlador pregunta antes de cerrar
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMenu();
        setEnumComboBox();
        setTableModels();
        //1280x720 cabe en las pantallas de portátil más pequeñas (1366x768) y es justo lo que ocupa el formulario con la tabla de 14 filas
        this.setSize(1280, 720);
        //no se puede cambiar de tamaño, así la tabla enseña siempre las mismas filas
        this.setResizable(false);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    //el actionCommand de cada opción es lo que mira el controlador
    private void setMenu() {
        JMenuBar barra = new JMenuBar();
        JMenu menu = new JMenu("Archivo");
        itemCrearDatosEjemplo = new JMenuItem("Crear datos de ejemplo");
        itemCrearDatosEjemplo.setActionCommand("crearDatosEjemplo");
        //Conectar y Desconectar nunca se ven a la vez: el controlador enseña solo la que se puede usar.
        //al arrancar ya está conectado, por eso Conectar empieza oculta
        itemConectar = new JMenuItem("Conectar");
        itemConectar.setActionCommand("Conectar");
        itemConectar.setVisible(false);
        itemDesconectar = new JMenuItem("Desconectar");
        itemDesconectar.setActionCommand("Desconectar");
        itemSalir = new JMenuItem("Salir");
        itemSalir.setActionCommand("Salir");
        menu.add(itemCrearDatosEjemplo);
        menu.add(itemConectar);
        menu.add(itemDesconectar);
        //línea de separación antes de Salir
        menu.addSeparator();
        menu.add(itemSalir);
        barra.add(menu);
        this.setJMenuBar(barra);
    }

    //las unidades son fijas, por eso salen del enumerado y no de la base de datos
    private void setEnumComboBox() {
        for (UnidadesMedida constant : UnidadesMedida.values()) {
            comboUnidadMedida.addItem(constant.getValor());
        }
    }

    private void setTableModels() {
        //sobreescribo isCellEditable para que no se pueda escribir en las celdas
        this.dtmProductos = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        dtmProductos.addColumn("ID");
        dtmProductos.addColumn("Nombre");
        dtmProductos.addColumn("Categoría");
        dtmProductos.addColumn("Marca");
        dtmProductos.addColumn("Proveedor");
        dtmProductos.addColumn("Precio");
        dtmProductos.addColumn("Oferta");
        dtmProductos.addColumn("Precio final");
        dtmProductos.addColumn("Stock");
        dtmProductos.addColumn("Reponer");
        dtmProductos.addColumn("Activo");
        this.productosTabla.setModel(dtmProductos);
        this.productosTabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        //ancho de cada columna: las cortas estrechas y más sitio para los textos largos
        int[] anchos = {40, 230, 160, 110, 200, 75, 55, 85, 100, 65, 55};
        for (int i = 0; i < anchos.length; i++) {
            this.productosTabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        //la tabla enseña siempre 14 filas; si hay más productos aparece la barra para bajar
        this.productosTabla.setPreferredScrollableViewportSize(
                new Dimension(this.productosTabla.getPreferredScrollableViewportSize().width,
                        this.productosTabla.getRowHeight() * 14));
    }

    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        panel1 = new JPanel();
        panel1.setLayout(new FormLayout("fill:d:grow", "fill:d:grow"));
        panel1.setBackground(new Color(-329999));
        tabbedPane1 = new JTabbedPane();
        Font tabbedPane1Font = this.$$$getFont$$$(null, Font.BOLD, -1, tabbedPane1.getFont());
        if (tabbedPane1Font != null) tabbedPane1.setFont(tabbedPane1Font);
        CellConstraints cc = new CellConstraints();
        panel1.add(tabbedPane1, cc.xy(1, 1));
        JPanelProductos = new JPanel();
        JPanelProductos.setLayout(new FormLayout("fill:d:grow,left:8dlu:noGrow,fill:d:grow,left:8dlu:noGrow,fill:d:grow,left:8dlu:noGrow,fill:d:noGrow", "center:d:noGrow,top:6dlu:noGrow,fill:d:noGrow,top:6dlu:noGrow,fill:d:noGrow,top:6dlu:noGrow,fill:d:noGrow"));
        JPanelProductos.setBackground(new Color(-329999));
        tabbedPane1.addTab("Productos", JPanelProductos);
        JPanelProductos.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16), null));
        cabeceraPanel = new JPanel();
        cabeceraPanel.setLayout(new FormLayout("fill:d:grow", "center:d:noGrow,top:2dlu:noGrow,center:d:noGrow"));
        cabeceraPanel.setBackground(new Color(-2008039));
        JPanelProductos.add(cabeceraPanel, cc.xyw(1, 1, 7));
        cabeceraPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20), null));
        titulo = new JLabel();
        Font tituloFont = this.$$$getFont$$$(null, Font.BOLD, 24, titulo.getFont());
        if (tituloFont != null) titulo.setFont(tituloFont);
        titulo.setForeground(new Color(-1));
        titulo.setText("Productos de la ferretería");
        cabeceraPanel.add(titulo, cc.xy(1, 1));
        final JLabel label1 = new JLabel();
        label1.setForeground(new Color(-136739));
        label1.setText("Gestión de productos, precios, ofertas y stock");
        cabeceraPanel.add(label1, cc.xy(1, 3));
        datosPanel = new JPanel();
        datosPanel.setLayout(new FormLayout("fill:d:noGrow,left:6dlu:noGrow,fill:140px:grow", "center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow"));
        datosPanel.setBackground(new Color(-1));
        JPanelProductos.add(datosPanel, cc.xy(1, 3));
        datosPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Datos generales", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, datosPanel.getFont()), new Color(-4700401)));
        final JLabel label2 = new JLabel();
        Font label2Font = this.$$$getFont$$$(null, Font.BOLD, -1, label2.getFont());
        if (label2Font != null) label2.setFont(label2Font);
        label2.setForeground(new Color(-9542048));
        label2.setText("Nombre");
        datosPanel.add(label2, cc.xy(1, 1));
        txtNombre = new JTextField();
        txtNombre.setColumns(10);
        datosPanel.add(txtNombre, cc.xy(3, 1));
        final JLabel label3 = new JLabel();
        Font label3Font = this.$$$getFont$$$(null, Font.BOLD, -1, label3.getFont());
        if (label3Font != null) label3.setFont(label3Font);
        label3.setForeground(new Color(-9542048));
        label3.setText("Marca");
        datosPanel.add(label3, cc.xy(1, 3));
        txtMarca = new JTextField();
        txtMarca.setColumns(10);
        datosPanel.add(txtMarca, cc.xy(3, 3));
        final JLabel label4 = new JLabel();
        Font label4Font = this.$$$getFont$$$(null, Font.BOLD, -1, label4.getFont());
        if (label4Font != null) label4.setFont(label4Font);
        label4.setForeground(new Color(-9542048));
        label4.setText("Categoría");
        datosPanel.add(label4, cc.xy(1, 5));
        comboCategoria = new JComboBox();
        comboCategoria.setBackground(new Color(-1));
        datosPanel.add(comboCategoria, cc.xy(3, 5));
        final JLabel label5 = new JLabel();
        Font label5Font = this.$$$getFont$$$(null, Font.BOLD, -1, label5.getFont());
        if (label5Font != null) label5.setFont(label5Font);
        label5.setForeground(new Color(-9542048));
        label5.setText("Proveedor");
        datosPanel.add(label5, cc.xy(1, 7));
        comboProveedor = new JComboBox();
        comboProveedor.setBackground(new Color(-1));
        datosPanel.add(comboProveedor, cc.xy(3, 7));
        final JLabel label6 = new JLabel();
        Font label6Font = this.$$$getFont$$$(null, Font.BOLD, -1, label6.getFont());
        if (label6Font != null) label6.setFont(label6Font);
        label6.setForeground(new Color(-9542048));
        label6.setText("Descripción");
        datosPanel.add(label6, cc.xy(1, 9));
        txtDescripcion = new JTextField();
        txtDescripcion.setColumns(10);
        datosPanel.add(txtDescripcion, cc.xy(3, 9));
        caracteristicasPanel = new JPanel();
        caracteristicasPanel.setLayout(new FormLayout("fill:d:noGrow,left:6dlu:noGrow,fill:140px:grow", "center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow"));
        caracteristicasPanel.setBackground(new Color(-1));
        JPanelProductos.add(caracteristicasPanel, cc.xy(3, 3));
        caracteristicasPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Características", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, caracteristicasPanel.getFont()), new Color(-4700401)));
        final JLabel label7 = new JLabel();
        Font label7Font = this.$$$getFont$$$(null, Font.BOLD, -1, label7.getFont());
        if (label7Font != null) label7.setFont(label7Font);
        label7.setForeground(new Color(-9542048));
        label7.setText("Unidad de medida");
        caracteristicasPanel.add(label7, cc.xy(1, 1));
        comboUnidadMedida = new JComboBox();
        comboUnidadMedida.setBackground(new Color(-1));
        caracteristicasPanel.add(comboUnidadMedida, cc.xy(3, 1));
        final JLabel label8 = new JLabel();
        Font label8Font = this.$$$getFont$$$(null, Font.BOLD, -1, label8.getFont());
        if (label8Font != null) label8.setFont(label8Font);
        label8.setForeground(new Color(-9542048));
        label8.setText("Contenido (piezas)");
        caracteristicasPanel.add(label8, cc.xy(1, 3));
        txtContenido = new JTextField();
        txtContenido.setColumns(10);
        caracteristicasPanel.add(txtContenido, cc.xy(3, 3));
        final JLabel label9 = new JLabel();
        Font label9Font = this.$$$getFont$$$(null, Font.BOLD, -1, label9.getFont());
        if (label9Font != null) label9.setFont(label9Font);
        label9.setForeground(new Color(-9542048));
        label9.setText("Material");
        caracteristicasPanel.add(label9, cc.xy(1, 5));
        txtMaterial = new JTextField();
        txtMaterial.setColumns(10);
        caracteristicasPanel.add(txtMaterial, cc.xy(3, 5));
        final JLabel label10 = new JLabel();
        Font label10Font = this.$$$getFont$$$(null, Font.BOLD, -1, label10.getFont());
        if (label10Font != null) label10.setFont(label10Font);
        label10.setForeground(new Color(-9542048));
        label10.setText("Color");
        caracteristicasPanel.add(label10, cc.xy(1, 7));
        txtColor = new JTextField();
        txtColor.setColumns(10);
        caracteristicasPanel.add(txtColor, cc.xy(3, 7));
        final JLabel label11 = new JLabel();
        Font label11Font = this.$$$getFont$$$(null, Font.BOLD, -1, label11.getFont());
        if (label11Font != null) label11.setFont(label11Font);
        label11.setForeground(new Color(-9542048));
        label11.setText("Medidas");
        caracteristicasPanel.add(label11, cc.xy(1, 9));
        txtMedidas = new JTextField();
        txtMedidas.setColumns(10);
        caracteristicasPanel.add(txtMedidas, cc.xy(3, 9));
        final JLabel label12 = new JLabel();
        Font label12Font = this.$$$getFont$$$(null, Font.BOLD, -1, label12.getFont());
        if (label12Font != null) label12.setFont(label12Font);
        label12.setForeground(new Color(-9542048));
        label12.setText("Peso (kg)");
        caracteristicasPanel.add(label12, cc.xy(1, 11));
        txtPeso = new JTextField();
        txtPeso.setColumns(10);
        caracteristicasPanel.add(txtPeso, cc.xy(3, 11));
        precioStockPanel = new JPanel();
        precioStockPanel.setLayout(new FormLayout("fill:d:noGrow,left:6dlu:noGrow,fill:140px:grow", "center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow,top:4dlu:noGrow,center:d:noGrow"));
        precioStockPanel.setBackground(new Color(-1));
        JPanelProductos.add(precioStockPanel, cc.xy(5, 3));
        precioStockPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Precio y stock", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, precioStockPanel.getFont()), new Color(-4700401)));
        final JLabel label13 = new JLabel();
        Font label13Font = this.$$$getFont$$$(null, Font.BOLD, -1, label13.getFont());
        if (label13Font != null) label13.setFont(label13Font);
        label13.setForeground(new Color(-9542048));
        label13.setText("Precio de compra");
        precioStockPanel.add(label13, cc.xy(1, 1));
        txtPrecioCompra = new JTextField();
        txtPrecioCompra.setColumns(10);
        precioStockPanel.add(txtPrecioCompra, cc.xy(3, 1));
        final JLabel label14 = new JLabel();
        Font label14Font = this.$$$getFont$$$(null, Font.BOLD, -1, label14.getFont());
        if (label14Font != null) label14.setFont(label14Font);
        label14.setForeground(new Color(-9542048));
        label14.setText("Precio de venta");
        precioStockPanel.add(label14, cc.xy(1, 3));
        txtPrecioVenta = new JTextField();
        txtPrecioVenta.setColumns(10);
        precioStockPanel.add(txtPrecioVenta, cc.xy(3, 3));
        final JLabel label15 = new JLabel();
        Font label15Font = this.$$$getFont$$$(null, Font.BOLD, -1, label15.getFont());
        if (label15Font != null) label15.setFont(label15Font);
        label15.setForeground(new Color(-9542048));
        label15.setText("Oferta (%)");
        precioStockPanel.add(label15, cc.xy(1, 5));
        txtOferta = new JTextField();
        txtOferta.setColumns(10);
        precioStockPanel.add(txtOferta, cc.xy(3, 5));
        chkActivo = new JCheckBox();
        chkActivo.setBackground(new Color(-1));
        chkActivo.setForeground(new Color(-13949148));
        chkActivo.setText("Activo");
        precioStockPanel.add(chkActivo, cc.xy(3, 7));
        final JLabel label16 = new JLabel();
        Font label16Font = this.$$$getFont$$$(null, Font.BOLD, -1, label16.getFont());
        if (label16Font != null) label16.setFont(label16Font);
        label16.setForeground(new Color(-9542048));
        label16.setText("Stock");
        precioStockPanel.add(label16, cc.xy(1, 9));
        txtStock = new JTextField();
        txtStock.setColumns(10);
        precioStockPanel.add(txtStock, cc.xy(3, 9));
        final JLabel label17 = new JLabel();
        Font label17Font = this.$$$getFont$$$(null, Font.BOLD, -1, label17.getFont());
        if (label17Font != null) label17.setFont(label17Font);
        label17.setForeground(new Color(-9542048));
        label17.setText("Stock mínimo");
        precioStockPanel.add(label17, cc.xy(1, 11));
        txtStockMinimo = new JTextField();
        txtStockMinimo.setColumns(10);
        precioStockPanel.add(txtStockMinimo, cc.xy(3, 11));
        observacionesPanel = new JPanel();
        observacionesPanel.setLayout(new FormLayout("fill:d:grow", "fill:d:grow"));
        observacionesPanel.setBackground(new Color(-1));
        JPanelProductos.add(observacionesPanel, cc.xyw(1, 5, 5));
        observacionesPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Observaciones", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, observacionesPanel.getFont()), new Color(-4700401)));
        final JScrollPane scrollPane1 = new JScrollPane();
        observacionesPanel.add(scrollPane1, cc.xy(1, 1));
        scrollPane1.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(-2239543)), null));
        txtObservaciones = new JTextArea();
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setRows(2);
        txtObservaciones.setWrapStyleWord(true);
        scrollPane1.setViewportView(txtObservaciones);
        botoneraPanel = new JPanel();
        botoneraPanel.setLayout(new FormLayout("fill:max(d;120px):noGrow", "center:d:noGrow,top:5dlu:noGrow,center:d:noGrow,top:5dlu:noGrow,center:d:noGrow"));
        botoneraPanel.setBackground(new Color(-1));
        JPanelProductos.add(botoneraPanel, cc.xywh(7, 3, 1, 3));
        botoneraPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Acciones", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, botoneraPanel.getFont()), new Color(-4700401)));
        btnProductosAnadir = new JButton();
        btnProductosAnadir.setActionCommand("anadirProducto");
        btnProductosAnadir.setBackground(new Color(-2008039));
        Font btnProductosAnadirFont = this.$$$getFont$$$(null, Font.BOLD, -1, btnProductosAnadir.getFont());
        if (btnProductosAnadirFont != null) btnProductosAnadir.setFont(btnProductosAnadirFont);
        btnProductosAnadir.setForeground(new Color(-1));
        btnProductosAnadir.setText("Nuevo");
        botoneraPanel.add(btnProductosAnadir, cc.xy(1, 1));
        btnProductosModificar = new JButton();
        btnProductosModificar.setActionCommand("modificarProducto");
        btnProductosModificar.setBackground(new Color(-2008039));
        Font btnProductosModificarFont = this.$$$getFont$$$(null, Font.BOLD, -1, btnProductosModificar.getFont());
        if (btnProductosModificarFont != null) btnProductosModificar.setFont(btnProductosModificarFont);
        btnProductosModificar.setForeground(new Color(-1));
        btnProductosModificar.setText("Modificar");
        botoneraPanel.add(btnProductosModificar, cc.xy(1, 3));
        btnProductosEliminar = new JButton();
        btnProductosEliminar.setActionCommand("eliminarProducto");
        btnProductosEliminar.setBackground(new Color(-4179669));
        Font btnProductosEliminarFont = this.$$$getFont$$$(null, Font.BOLD, -1, btnProductosEliminar.getFont());
        if (btnProductosEliminarFont != null) btnProductosEliminar.setFont(btnProductosEliminarFont);
        btnProductosEliminar.setForeground(new Color(-1));
        btnProductosEliminar.setText("Eliminar");
        botoneraPanel.add(btnProductosEliminar, cc.xy(1, 5));
        tablaPanel = new JPanel();
        tablaPanel.setLayout(new FormLayout("fill:d:noGrow,left:6dlu:noGrow,fill:220px:noGrow,left:d:grow", "center:d:noGrow,top:4dlu:noGrow,fill:d:grow"));
        tablaPanel.setBackground(new Color(-1));
        JPanelProductos.add(tablaPanel, cc.xyw(1, 7, 7));
        tablaPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Productos", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, tablaPanel.getFont()), new Color(-4700401)));
        final JLabel label18 = new JLabel();
        Font label18Font = this.$$$getFont$$$(null, Font.BOLD, -1, label18.getFont());
        if (label18Font != null) label18.setFont(label18Font);
        label18.setForeground(new Color(-9542048));
        label18.setText("Buscar por nombre");
        tablaPanel.add(label18, cc.xy(1, 1));
        txtBuscar = new JTextField();
        txtBuscar.setColumns(10);
        tablaPanel.add(txtBuscar, cc.xy(3, 1));
        final JScrollPane scrollPane2 = new JScrollPane();
        tablaPanel.add(scrollPane2, cc.xyw(1, 3, 4));
        scrollPane2.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(-2239543)), null));
        productosTabla = new JTable();
        scrollPane2.setViewportView(productosTabla);
        JPanelClientes = new JPanel();
        JPanelClientes.setLayout(new FormLayout("fill:d:grow", "fill:d:grow"));
        JPanelClientes.setBackground(new Color(-329999));
        tabbedPane1.addTab("Clientes", JPanelClientes);
        JPanelClientes.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20), null));
        JPanelVentas = new JPanel();
        JPanelVentas.setLayout(new FormLayout("fill:d:grow", "fill:d:grow"));
        JPanelVentas.setBackground(new Color(-329999));
        tabbedPane1.addTab("Ventas", JPanelVentas);
        JPanelVentas.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20), null));
    }

    /**
     * @noinspection ALL
     */
    private Font $$$getFont$$$(String fontName, int style, int size, Font currentFont) {
        if (currentFont == null) return null;
        String resultName;
        if (fontName == null) {
            resultName = currentFont.getName();
        } else {
            Font testFont = new Font(fontName, Font.PLAIN, 10);
            if (testFont.canDisplay('a') && testFont.canDisplay('1')) {
                resultName = fontName;
            } else {
                resultName = currentFont.getName();
            }
        }
        return new Font(resultName, style >= 0 ? style : currentFont.getStyle(), size >= 0 ? size : currentFont.getSize());
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return panel1;
    }

}