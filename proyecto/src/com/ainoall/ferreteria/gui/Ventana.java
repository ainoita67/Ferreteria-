package com.ainoall.ferreteria.gui;

import com.github.lgooddatepicker.components.DatePicker;
import com.jgoodies.forms.layout.CellConstraints;
import com.jgoodies.forms.layout.FormLayout;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Ventana {
    private JPanel panel1;
    public JRadioButton electricaRadioButton;
    public JRadioButton manualRadioButton;
    public JRadioButton neumaticaRadioButton;
    public JTextField nombreTxt;
    public JTextField codigoTxt;
    public JTextField precioTxt;
    public JTextField stockTxt;
    public JTextField marcaTxt;
    public DatePicker fechaUltCompraDPicker;
    public JLabel potenciaLbl;
    public JTextField potenciaTxt;
    public JLabel voltajeLbl;
    public JTextField voltajeTxt;
    public JLabel materialLbl;
    public JTextField materialTxt;
    public JLabel pesoLbl;
    public JTextField pesoTxt;
    public JLabel presionTrabajoLbl;
    public JTextField presionTrabajoTxt;
    public JLabel consumoAireLbl;
    public JTextField consumoAireTxt;
    public JCheckBox inalambricaCheckBox;
    public JTextArea observacionesTxt;
    public JButton nuevoButton;
    public JButton modificarButton;
    public JButton eliminarButton;
    public JButton exportarButton;
    public JButton venderButton;
    public JButton importarButton;
    public JTable tabla;
    private JLabel titulo;
    private JPanel cabeceraPanel;
    private JPanel datosPanel;
    private JPanel especificosPanel;
    private JPanel observacionesPanel;
    private JPanel botoneraPanel;
    private JPanel tablaPanel;

    //colores que uso desde el codigo (los demas estan puestos en el formulario)
    private static final Color NARANJA = new Color(0xE15C19);
    private static final Color NARANJA_CLARO = new Color(0xFBE3D5);
    private static final Color BORDE = new Color(0xDDD3C9);
    private static final Color TEXTO = new Color(0x2B2724);
    private static final Color FILA_ALTERNA = new Color(0xFCF8F4);
    private static final Color CABECERA_TABLA = new Color(0x3A3430);

    public JFrame frame;
    public DefaultTableModel dtmHerramientas;

    public Ventana() {
        frame = new JFrame("FerreteriaMVC");
        frame.setContentPane(panel1);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        initComponents();
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public void initComponents() {
        //modelo de la tabla, sobreescribo isCellEditable para que no se pueda escribir en las celdas
        dtmHerramientas = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        dtmHerramientas.addColumn("Tipo");
        dtmHerramientas.addColumn("Codigo");
        dtmHerramientas.addColumn("Nombre");
        dtmHerramientas.addColumn("Marca");
        dtmHerramientas.addColumn("Precio");
        dtmHerramientas.addColumn("Stock");
        dtmHerramientas.addColumn("Fecha ult. compra");
        dtmHerramientas.addColumn("Datos especificos");
        tabla.setModel(dtmHerramientas);
        //solo se puede seleccionar una fila a la vez
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        //al empezar dejo marcada la opcion de electrica
        electricaRadioButton.setSelected(true);
        darEstilo();
    }

    //lo que el diseñador de formularios no deja hacer: botones redondeados, bordes de los campos y la tabla
    private void darEstilo() {
        //las tarjetas llevan una linea fina alrededor del titulo y el margen que vienen del formulario
        JPanel[] tarjetas = {datosPanel, especificosPanel, observacionesPanel, botoneraPanel, tablaPanel};
        for (JPanel tarjeta : tarjetas) {
            tarjeta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDE, 1, true), tarjeta.getBorder()));
        }

        JTextField[] campos = {nombreTxt, codigoTxt, precioTxt, stockTxt, marcaTxt, potenciaTxt, voltajeTxt,
                materialTxt, pesoTxt, presionTrabajoTxt, consumoAireTxt,
                fechaUltCompraDPicker.getComponentDateTextField()};
        for (JTextField campo : campos) {
            estiloCampo(campo, campo);
        }
        observacionesTxt.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        estiloCampo(observacionesTxt, (JComponent) SwingUtilities.getAncestorOfClass(JScrollPane.class, observacionesTxt));

        JButton[] botones = {nuevoButton, modificarButton, eliminarButton, venderButton, importarButton, exportarButton};
        for (JButton boton : botones) {
            estiloBoton(boton);
        }
        JButton botonCalendario = fechaUltCompraDPicker.getComponentToggleCalendarButton();
        botonCalendario.setBackground(NARANJA);
        botonCalendario.setForeground(Color.WHITE);
        estiloBoton(botonCalendario);
        botonCalendario.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        AbstractButton[] opciones = {electricaRadioButton, manualRadioButton, neumaticaRadioButton, inalambricaCheckBox};
        for (AbstractButton opcion : opciones) {
            opcion.setFocusPainted(false);
            opcion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        estiloTabla();
    }

    //borde suave con margen interior que se pone naranja mientras se escribe
    private void estiloCampo(JComponent campo, JComponent conBorde) {
        Border normal = BorderFactory.createLineBorder(BORDE, 1, true);
        Border activo = BorderFactory.createLineBorder(NARANJA, 1, true);
        if (campo == conBorde) {
            Border margen = BorderFactory.createEmptyBorder(5, 8, 5, 8);
            normal = BorderFactory.createCompoundBorder(normal, margen);
            activo = BorderFactory.createCompoundBorder(activo, margen);
        }
        final Border bordeNormal = normal;
        final Border bordeActivo = activo;
        conBorde.setBorder(bordeNormal);
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                conBorde.setBorder(bordeActivo);
            }

            @Override
            public void focusLost(FocusEvent e) {
                conBorde.setBorder(bordeNormal);
            }
        });
    }

    //boton plano y redondeado con el color que tiene en el formulario, mas oscuro al pasar el raton
    private void estiloBoton(JButton boton) {
        Color color = boton.getBackground();
        boolean blanco = color.equals(Color.WHITE);
        Color colorEncima = blanco ? NARANJA_CLARO : color.darker();
        boton.setUI(new BasicButtonUI() {
            @Override
            public void update(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
                if (blanco) {
                    g2.setColor(NARANJA);
                    g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                }
                g2.dispose();
                paint(g, c);
            }
        });
        boton.setOpaque(false);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                boton.setBackground(colorEncima);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                boton.setBackground(color);
            }
        });
    }

    private void estiloTabla() {
        tabla.setRowHeight(30);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(0xEFE7DF));
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setSelectionBackground(NARANJA_CLARO);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setPreferredScrollableViewportSize(new Dimension(800, 240));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                                                           boolean foco, int fila, int columna) {
                super.getTableCellRendererComponent(t, valor, seleccionada, foco, fila, columna);
                setFont(getFont().deriveFont(Font.BOLD));
                setForeground(Color.WHITE);
                setBackground(CABECERA_TABLA);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
        tabla.setDefaultRenderer(Object.class, new RenderCelda());
        tabla.getParent().setBackground(Color.WHITE);

        int[] anchos = {90, 70, 170, 130, 100, 60, 130, 230};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    //como se ve cada celda: filas alternas, precio en euros, fecha dd/mm/aaaa,
    //el tipo con su color y el stock en rojo cuando quedan pocas unidades.
    //solo cambia lo que se ve, los datos de la tabla son los mismos
    private static class RenderCelda extends DefaultTableCellRenderer {
        private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean seleccionada,
                                                       boolean foco, int fila, int columna) {
            Object texto = valor;
            if (valor instanceof Float) {
                texto = String.format("%.2f €", (Float) valor);
            } else if (valor instanceof LocalDate) {
                texto = ((LocalDate) valor).format(FORMATO_FECHA);
            }
            super.getTableCellRendererComponent(t, texto, seleccionada, false, fila, columna);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(t.getFont());
            setForeground(TEXTO);
            if (!seleccionada) {
                setBackground(fila % 2 == 0 ? Color.WHITE : FILA_ALTERNA);
            }
            setHorizontalAlignment(valor instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);

            String columnaNombre = t.getColumnName(columna);
            if (columnaNombre.equals("Tipo") && valor != null) {
                setFont(t.getFont().deriveFont(Font.BOLD));
                switch (valor.toString()) {
                    case "Electrica":
                        setForeground(new Color(0x2D6CDF));
                        break;
                    case "Manual":
                        setForeground(new Color(0x8A5A2B));
                        break;
                    case "Neumatica":
                        setForeground(new Color(0x16867A));
                        break;
                }
            } else if (columnaNombre.equals("Stock") && valor instanceof Integer) {
                int stock = (Integer) valor;
                if (stock == 0) {
                    setFont(t.getFont().deriveFont(Font.BOLD));
                    setForeground(new Color(0xC0392B));
                } else if (stock <= 3) {
                    setForeground(new Color(0xB8470F));
                }
            }
            return this;
        }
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
        panel1.setLayout(new FormLayout("fill:d:grow,left:10dlu:noGrow,fill:d:noGrow", "center:d:noGrow,top:8dlu:noGrow,fill:d:noGrow,top:6dlu:noGrow,fill:d:noGrow,top:6dlu:noGrow,fill:d:noGrow,top:8dlu:noGrow,fill:d:grow"));
        panel1.setBackground(new Color(-329999));
        panel1.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20), null));
        cabeceraPanel = new JPanel();
        cabeceraPanel.setLayout(new FormLayout("fill:d:grow", "center:d:noGrow,top:2dlu:noGrow,center:d:noGrow"));
        cabeceraPanel.setBackground(new Color(-2008039));
        CellConstraints cc = new CellConstraints();
        panel1.add(cabeceraPanel, cc.xyw(1, 1, 3));
        cabeceraPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20), null));
        titulo = new JLabel();
        Font tituloFont = this.$$$getFont$$$(null, Font.BOLD, 24, titulo.getFont());
        if (tituloFont != null) titulo.setFont(tituloFont);
        titulo.setForeground(new Color(-1));
        titulo.setText("Herramientas de la ferretería");
        cabeceraPanel.add(titulo, cc.xy(1, 1));
        final JLabel label1 = new JLabel();
        label1.setForeground(new Color(-136739));
        label1.setText("Gestión de inventario y ventas");
        cabeceraPanel.add(label1, cc.xy(1, 3));
        datosPanel = new JPanel();
        datosPanel.setLayout(new FormLayout("fill:max(d;150px):noGrow,left:6dlu:noGrow,fill:170px:grow,left:14dlu:noGrow,fill:max(d;160px):noGrow,left:6dlu:noGrow,fill:170px:grow", "center:d:noGrow,top:6dlu:noGrow,center:d:noGrow,top:6dlu:noGrow,center:d:noGrow,top:6dlu:noGrow,center:d:noGrow"));
        datosPanel.setBackground(new Color(-1));
        panel1.add(datosPanel, cc.xy(1, 3));
        datosPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Datos generales", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, datosPanel.getFont()), new Color(-4700401)));
        final JLabel label2 = new JLabel();
        Font label2Font = this.$$$getFont$$$(null, Font.BOLD, -1, label2.getFont());
        if (label2Font != null) label2.setFont(label2Font);
        label2.setForeground(new Color(-9542048));
        label2.setText("Tipo de herramienta");
        datosPanel.add(label2, cc.xy(1, 1));
        electricaRadioButton = new JRadioButton();
        electricaRadioButton.setBackground(new Color(-1));
        electricaRadioButton.setForeground(new Color(-13949148));
        electricaRadioButton.setText("Electrica");
        datosPanel.add(electricaRadioButton, cc.xy(3, 1));
        manualRadioButton = new JRadioButton();
        manualRadioButton.setBackground(new Color(-1));
        manualRadioButton.setForeground(new Color(-13949148));
        manualRadioButton.setText("Manual");
        datosPanel.add(manualRadioButton, cc.xy(5, 1));
        neumaticaRadioButton = new JRadioButton();
        neumaticaRadioButton.setBackground(new Color(-1));
        neumaticaRadioButton.setForeground(new Color(-13949148));
        neumaticaRadioButton.setText("Neumatica");
        datosPanel.add(neumaticaRadioButton, cc.xy(7, 1));
        final JLabel label3 = new JLabel();
        Font label3Font = this.$$$getFont$$$(null, Font.BOLD, -1, label3.getFont());
        if (label3Font != null) label3.setFont(label3Font);
        label3.setForeground(new Color(-9542048));
        label3.setText("Nombre");
        datosPanel.add(label3, cc.xy(1, 3));
        nombreTxt = new JTextField();
        nombreTxt.setColumns(10);
        datosPanel.add(nombreTxt, cc.xy(3, 3));
        final JLabel label4 = new JLabel();
        Font label4Font = this.$$$getFont$$$(null, Font.BOLD, -1, label4.getFont());
        if (label4Font != null) label4.setFont(label4Font);
        label4.setForeground(new Color(-9542048));
        label4.setText("Código");
        datosPanel.add(label4, cc.xy(5, 3));
        codigoTxt = new JTextField();
        codigoTxt.setColumns(10);
        datosPanel.add(codigoTxt, cc.xy(7, 3));
        final JLabel label5 = new JLabel();
        Font label5Font = this.$$$getFont$$$(null, Font.BOLD, -1, label5.getFont());
        if (label5Font != null) label5.setFont(label5Font);
        label5.setForeground(new Color(-9542048));
        label5.setText("Precio");
        datosPanel.add(label5, cc.xy(1, 5));
        precioTxt = new JTextField();
        precioTxt.setColumns(10);
        datosPanel.add(precioTxt, cc.xy(3, 5));
        final JLabel label6 = new JLabel();
        Font label6Font = this.$$$getFont$$$(null, Font.BOLD, -1, label6.getFont());
        if (label6Font != null) label6.setFont(label6Font);
        label6.setForeground(new Color(-9542048));
        label6.setText("Stock");
        datosPanel.add(label6, cc.xy(5, 5));
        stockTxt = new JTextField();
        stockTxt.setColumns(10);
        datosPanel.add(stockTxt, cc.xy(7, 5));
        final JLabel label7 = new JLabel();
        Font label7Font = this.$$$getFont$$$(null, Font.BOLD, -1, label7.getFont());
        if (label7Font != null) label7.setFont(label7Font);
        label7.setForeground(new Color(-9542048));
        label7.setText("Marca");
        datosPanel.add(label7, cc.xy(1, 7));
        marcaTxt = new JTextField();
        marcaTxt.setColumns(10);
        datosPanel.add(marcaTxt, cc.xy(3, 7));
        final JLabel label8 = new JLabel();
        Font label8Font = this.$$$getFont$$$(null, Font.BOLD, -1, label8.getFont());
        if (label8Font != null) label8.setFont(label8Font);
        label8.setForeground(new Color(-9542048));
        label8.setText("Fecha última compra");
        datosPanel.add(label8, cc.xy(5, 7));
        fechaUltCompraDPicker = new DatePicker();
        fechaUltCompraDPicker.setBackground(new Color(-1));
        datosPanel.add(fechaUltCompraDPicker, cc.xy(7, 7));
        especificosPanel = new JPanel();
        especificosPanel.setLayout(new FormLayout("fill:max(d;150px):noGrow,left:6dlu:noGrow,fill:170px:grow,left:14dlu:noGrow,fill:max(d;160px):noGrow,left:6dlu:noGrow,fill:170px:grow", "center:d:noGrow,center:d:noGrow,center:d:noGrow,top:6dlu:noGrow,center:d:noGrow"));
        especificosPanel.setBackground(new Color(-1));
        panel1.add(especificosPanel, cc.xy(1, 5));
        especificosPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Datos específicos", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, especificosPanel.getFont()), new Color(-4700401)));
        potenciaLbl = new JLabel();
        Font potenciaLblFont = this.$$$getFont$$$(null, Font.BOLD, -1, potenciaLbl.getFont());
        if (potenciaLblFont != null) potenciaLbl.setFont(potenciaLblFont);
        potenciaLbl.setForeground(new Color(-9542048));
        potenciaLbl.setText("Potencia (W)");
        especificosPanel.add(potenciaLbl, cc.xy(1, 1));
        potenciaTxt = new JTextField();
        potenciaTxt.setColumns(10);
        especificosPanel.add(potenciaTxt, cc.xy(3, 1));
        voltajeLbl = new JLabel();
        Font voltajeLblFont = this.$$$getFont$$$(null, Font.BOLD, -1, voltajeLbl.getFont());
        if (voltajeLblFont != null) voltajeLbl.setFont(voltajeLblFont);
        voltajeLbl.setForeground(new Color(-9542048));
        voltajeLbl.setText("Voltaje (V)");
        especificosPanel.add(voltajeLbl, cc.xy(5, 1));
        voltajeTxt = new JTextField();
        voltajeTxt.setColumns(10);
        especificosPanel.add(voltajeTxt, cc.xy(7, 1));
        materialLbl = new JLabel();
        Font materialLblFont = this.$$$getFont$$$(null, Font.BOLD, -1, materialLbl.getFont());
        if (materialLblFont != null) materialLbl.setFont(materialLblFont);
        materialLbl.setForeground(new Color(-9542048));
        materialLbl.setText("Material");
        especificosPanel.add(materialLbl, cc.xy(1, 2));
        materialTxt = new JTextField();
        materialTxt.setColumns(10);
        especificosPanel.add(materialTxt, cc.xy(3, 2));
        pesoLbl = new JLabel();
        Font pesoLblFont = this.$$$getFont$$$(null, Font.BOLD, -1, pesoLbl.getFont());
        if (pesoLblFont != null) pesoLbl.setFont(pesoLblFont);
        pesoLbl.setForeground(new Color(-9542048));
        pesoLbl.setText("Peso (kg)");
        especificosPanel.add(pesoLbl, cc.xy(5, 2));
        pesoTxt = new JTextField();
        pesoTxt.setColumns(10);
        especificosPanel.add(pesoTxt, cc.xy(7, 2));
        presionTrabajoLbl = new JLabel();
        Font presionTrabajoLblFont = this.$$$getFont$$$(null, Font.BOLD, -1, presionTrabajoLbl.getFont());
        if (presionTrabajoLblFont != null) presionTrabajoLbl.setFont(presionTrabajoLblFont);
        presionTrabajoLbl.setForeground(new Color(-9542048));
        presionTrabajoLbl.setText("Presión de trabajo (bar)");
        especificosPanel.add(presionTrabajoLbl, cc.xy(1, 3));
        presionTrabajoTxt = new JTextField();
        presionTrabajoTxt.setColumns(10);
        especificosPanel.add(presionTrabajoTxt, cc.xy(3, 3));
        consumoAireLbl = new JLabel();
        Font consumoAireLblFont = this.$$$getFont$$$(null, Font.BOLD, -1, consumoAireLbl.getFont());
        if (consumoAireLblFont != null) consumoAireLbl.setFont(consumoAireLblFont);
        consumoAireLbl.setForeground(new Color(-9542048));
        consumoAireLbl.setText("Consumo de aire (l/min)");
        especificosPanel.add(consumoAireLbl, cc.xy(5, 3));
        consumoAireTxt = new JTextField();
        consumoAireTxt.setColumns(10);
        especificosPanel.add(consumoAireTxt, cc.xy(7, 3));
        inalambricaCheckBox = new JCheckBox();
        inalambricaCheckBox.setBackground(new Color(-1));
        inalambricaCheckBox.setForeground(new Color(-13949148));
        inalambricaCheckBox.setText("Inalámbrica");
        especificosPanel.add(inalambricaCheckBox, cc.xy(3, 5));
        observacionesPanel = new JPanel();
        observacionesPanel.setLayout(new FormLayout("fill:d:grow", "fill:d:grow"));
        observacionesPanel.setBackground(new Color(-1));
        panel1.add(observacionesPanel, cc.xy(1, 7));
        observacionesPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Observaciones", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, observacionesPanel.getFont()), new Color(-4700401)));
        final JScrollPane scrollPane1 = new JScrollPane();
        observacionesPanel.add(scrollPane1, cc.xy(1, 1));
        scrollPane1.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(-2239543)), null));
        observacionesTxt = new JTextArea();
        observacionesTxt.setLineWrap(true);
        observacionesTxt.setRows(3);
        observacionesTxt.setWrapStyleWord(true);
        scrollPane1.setViewportView(observacionesTxt);
        botoneraPanel = new JPanel();
        botoneraPanel.setLayout(new FormLayout("fill:max(d;120px):noGrow", "center:d:noGrow,top:5dlu:noGrow,center:d:noGrow,top:5dlu:noGrow,center:d:noGrow,top:14dlu:noGrow,center:d:noGrow,top:14dlu:noGrow,center:d:noGrow,top:5dlu:noGrow,center:d:noGrow"));
        botoneraPanel.setBackground(new Color(-1));
        panel1.add(botoneraPanel, cc.xywh(3, 3, 1, 5));
        botoneraPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Acciones", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, botoneraPanel.getFont()), new Color(-4700401)));
        nuevoButton = new JButton();
        nuevoButton.setBackground(new Color(-2008039));
        Font nuevoButtonFont = this.$$$getFont$$$(null, Font.BOLD, -1, nuevoButton.getFont());
        if (nuevoButtonFont != null) nuevoButton.setFont(nuevoButtonFont);
        nuevoButton.setForeground(new Color(-1));
        nuevoButton.setText("Nuevo");
        botoneraPanel.add(nuevoButton, cc.xy(1, 1));
        modificarButton = new JButton();
        modificarButton.setBackground(new Color(-2008039));
        Font modificarButtonFont = this.$$$getFont$$$(null, Font.BOLD, -1, modificarButton.getFont());
        if (modificarButtonFont != null) modificarButton.setFont(modificarButtonFont);
        modificarButton.setForeground(new Color(-1));
        modificarButton.setText("Modificar");
        botoneraPanel.add(modificarButton, cc.xy(1, 3));
        eliminarButton = new JButton();
        eliminarButton.setBackground(new Color(-4179669));
        Font eliminarButtonFont = this.$$$getFont$$$(null, Font.BOLD, -1, eliminarButton.getFont());
        if (eliminarButtonFont != null) eliminarButton.setFont(eliminarButtonFont);
        eliminarButton.setForeground(new Color(-1));
        eliminarButton.setText("Eliminar");
        botoneraPanel.add(eliminarButton, cc.xy(1, 5));
        venderButton = new JButton();
        venderButton.setBackground(new Color(-13726889));
        Font venderButtonFont = this.$$$getFont$$$(null, Font.BOLD, -1, venderButton.getFont());
        if (venderButtonFont != null) venderButton.setFont(venderButtonFont);
        venderButton.setForeground(new Color(-1));
        venderButton.setText("Vender");
        botoneraPanel.add(venderButton, cc.xy(1, 7));
        importarButton = new JButton();
        importarButton.setBackground(new Color(-1));
        Font importarButtonFont = this.$$$getFont$$$(null, Font.BOLD, -1, importarButton.getFont());
        if (importarButtonFont != null) importarButton.setFont(importarButtonFont);
        importarButton.setForeground(new Color(-4700401));
        importarButton.setText("Importar");
        botoneraPanel.add(importarButton, cc.xy(1, 9));
        exportarButton = new JButton();
        exportarButton.setBackground(new Color(-1));
        Font exportarButtonFont = this.$$$getFont$$$(null, Font.BOLD, -1, exportarButton.getFont());
        if (exportarButtonFont != null) exportarButton.setFont(exportarButtonFont);
        exportarButton.setForeground(new Color(-4700401));
        exportarButton.setText("Exportar");
        botoneraPanel.add(exportarButton, cc.xy(1, 11));
        tablaPanel = new JPanel();
        tablaPanel.setLayout(new FormLayout("fill:d:grow", "fill:d:grow"));
        tablaPanel.setBackground(new Color(-1));
        panel1.add(tablaPanel, cc.xyw(1, 9, 3));
        tablaPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(4, 14, 14, 14), "Inventario", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, this.$$$getFont$$$(null, Font.BOLD, 14, tablaPanel.getFont()), new Color(-4700401)));
        final JScrollPane scrollPane2 = new JScrollPane();
        tablaPanel.add(scrollPane2, cc.xy(1, 1));
        scrollPane2.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(-2239543)), null));
        tabla = new JTable();
        scrollPane2.setViewportView(tabla);
        ButtonGroup buttonGroup;
        buttonGroup = new ButtonGroup();
        buttonGroup.add(electricaRadioButton);
        buttonGroup.add(manualRadioButton);
        buttonGroup.add(neumaticaRadioButton);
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