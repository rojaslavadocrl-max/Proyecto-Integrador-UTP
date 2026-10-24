package vistas;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PanelHistorial extends JPanel {

    private JToggleButton btnVerCompletados; 
    private JTable tablaVehiculosTaller;

    private JTextArea txaDiagnostico;
    private JComboBox<String> cbEstado;
    private JComboBox<String> cbMecanico;
    
    private JPanel pnlFacturacion; 
    private JTextField txtBuscarProducto;
    private JTable tablaServicios;
    private JCheckBox chkUsarRepuesto;
    private JTable tablaRepuestos;
    private JScrollPane scrollRepuestos; 
    
    private JButton btnGestionarCatalogo; 
    private JButton btnCompletarServicio;

    public PanelHistorial() {
        setBackground(new Color(248, 250, 252));
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        initUI();
    }

    private void initUI() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(248, 250, 252));
        JLabel lblTitulo = new JLabel("Historial Taller");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(new Color(15, 23, 42));
        JLabel lblSubtitulo = new JLabel("Gestiona el diagnóstico, asigna mecánicos y registra servicios.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(100, 116, 139));
        JPanel panelTextosHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        panelTextosHeader.setBackground(new Color(248, 250, 252));
        panelTextosHeader.add(lblTitulo);
        panelTextosHeader.add(lblSubtitulo);
        panelHeader.add(panelTextosHeader, BorderLayout.WEST);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(20, 0));
        panelCentro.setBackground(new Color(248, 250, 252));

        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.setBackground(Color.WHITE);
        panelIzquierdo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)), new EmptyBorder(15, 15, 15, 15)));
        panelIzquierdo.setPreferredSize(new Dimension(380, 0));

        JLabel lblTitIzq = new JLabel("Vehículos en Taller");
        lblTitIzq.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        btnVerCompletados = new JToggleButton("Ver Terminados Hoy");
        btnVerCompletados.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVerCompletados.setFocusPainted(false);

        JPanel panelTopIzq = new JPanel(new BorderLayout(0, 10));
        panelTopIzq.setBackground(Color.WHITE);
        panelTopIzq.setBorder(new EmptyBorder(0, 0, 15, 0));
        panelTopIzq.add(lblTitIzq, BorderLayout.WEST);
        panelTopIzq.add(btnVerCompletados, BorderLayout.EAST);
        panelIzquierdo.add(panelTopIzq, BorderLayout.NORTH);

        tablaVehiculosTaller = new JTable(new DefaultTableModel(new String[]{"Placa", "Mecánico", "Estado", "Motivo"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        tablaVehiculosTaller.setRowHeight(35);
        tablaVehiculosTaller.setShowVerticalLines(false);
        tablaVehiculosTaller.setSelectionBackground(new Color(241, 245, 249));
        tablaVehiculosTaller.setSelectionForeground(new Color(15, 23, 42));
        
        tablaVehiculosTaller.getColumnModel().getColumn(3).setMinWidth(0);
        tablaVehiculosTaller.getColumnModel().getColumn(3).setMaxWidth(0);
        tablaVehiculosTaller.getColumnModel().getColumn(3).setWidth(0);
        
        JScrollPane scrollIzquierdo = new JScrollPane(tablaVehiculosTaller);
        scrollIzquierdo.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        panelIzquierdo.add(scrollIzquierdo, BorderLayout.CENTER);
        panelCentro.add(panelIzquierdo, BorderLayout.WEST);

        // --- LADO DERECHO ---
        JPanel panelDerecho = new JPanel();
        panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
        panelDerecho.setBackground(Color.WHITE);
        panelDerecho.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)), new EmptyBorder(20, 20, 20, 20)));

        JLabel lblDiag = new JLabel("Diagnóstico / Motivo de Ingreso");
        lblDiag.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panelDerecho.add(lblDiag);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 5)));
        
        txaDiagnostico = new JTextArea(3, 20); 
        txaDiagnostico.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txaDiagnostico.setLineWrap(true);
        txaDiagnostico.setWrapStyleWord(true);
        JScrollPane scrollDiag = new JScrollPane(txaDiagnostico);
        scrollDiag.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelDerecho.add(scrollDiag);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel panelCombos = new JPanel(new GridLayout(1, 2, 20, 0));
        panelCombos.setBackground(Color.WHITE);
        panelCombos.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelCombos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        JPanel pnlEstado = new JPanel(new BorderLayout(0, 5));
        pnlEstado.setBackground(Color.WHITE);
        pnlEstado.add(new JLabel("Cambiar Estado a:"), BorderLayout.NORTH);
        cbEstado = new JComboBox<>(new String[]{"En Taller", "En Pruebas", "Listo para Entrega"});
        pnlEstado.add(cbEstado, BorderLayout.CENTER);
        
        JPanel pnlMecanico = new JPanel(new BorderLayout(0, 5));
        pnlMecanico.setBackground(Color.WHITE);
        pnlMecanico.add(new JLabel("Mecánico Asignado:"), BorderLayout.NORTH);
        cbMecanico = new JComboBox<>(); 
        pnlMecanico.add(cbMecanico, BorderLayout.CENTER);
        
        panelCombos.add(pnlEstado);
        panelCombos.add(pnlMecanico);
        panelDerecho.add(panelCombos);
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 15)));

        pnlFacturacion = new JPanel();
        pnlFacturacion.setLayout(new BoxLayout(pnlFacturacion, BoxLayout.Y_AXIS));
        pnlFacturacion.setBackground(Color.WHITE);
        pnlFacturacion.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlFacturacion.setVisible(false); 

        JPanel panelServiciosTop = new JPanel(new BorderLayout());
        panelServiciosTop.setBackground(Color.WHITE);
        panelServiciosTop.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelServiciosTop.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        JLabel lblServicios = new JLabel("Seleccione los Servicios Realizados:");
        lblServicios.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        btnGestionarCatalogo = new JButton("⚙️ Administrar Precios");
        btnGestionarCatalogo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        panelServiciosTop.add(lblServicios, BorderLayout.WEST);
        panelServiciosTop.add(btnGestionarCatalogo, BorderLayout.EAST);
        pnlFacturacion.add(panelServiciosTop);
        pnlFacturacion.add(Box.createRigidArea(new Dimension(0, 5)));

        JPanel pnlBusquedaProd = new JPanel(new BorderLayout(10, 0));
        pnlBusquedaProd.setBackground(Color.WHITE);
        pnlBusquedaProd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        pnlBusquedaProd.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblBusquedaProd = new JLabel("🔍 Buscar Servicio/Repuesto: ");
        txtBuscarProducto = new JTextField();
        pnlBusquedaProd.add(lblBusquedaProd, BorderLayout.WEST);
        pnlBusquedaProd.add(txtBuscarProducto, BorderLayout.CENTER);
        pnlFacturacion.add(pnlBusquedaProd);
        pnlFacturacion.add(Box.createRigidArea(new Dimension(0, 5)));

        tablaServicios = crearTablaBase();
        JScrollPane scrollServ = new JScrollPane(tablaServicios);
        scrollServ.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollServ.setPreferredSize(new Dimension(0, 100));
        pnlFacturacion.add(scrollServ);
        pnlFacturacion.add(Box.createRigidArea(new Dimension(0, 10)));

        chkUsarRepuesto = new JCheckBox("¿Se usó un repuesto adicional?");
        chkUsarRepuesto.setFont(new Font("Segoe UI", Font.BOLD, 13));
        chkUsarRepuesto.setBackground(Color.WHITE);
        chkUsarRepuesto.setForeground(new Color(220, 38, 38)); 
        chkUsarRepuesto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkUsarRepuesto.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlFacturacion.add(chkUsarRepuesto);
        pnlFacturacion.add(Box.createRigidArea(new Dimension(0, 5)));

        tablaRepuestos = crearTablaBase();
        scrollRepuestos = new JScrollPane(tablaRepuestos);
        scrollRepuestos.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollRepuestos.setPreferredSize(new Dimension(0, 100));
        scrollRepuestos.setVisible(false); 
        pnlFacturacion.add(scrollRepuestos);
        
        panelDerecho.add(pnlFacturacion); 
        panelDerecho.add(Box.createRigidArea(new Dimension(0, 15)));

        btnCompletarServicio = new JButton("Guardar Avance / Observaciones");
        btnCompletarServicio.setBackground(new Color(59, 130, 246)); 
        btnCompletarServicio.setForeground(Color.WHITE);
        btnCompletarServicio.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnCompletarServicio.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCompletarServicio.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCompletarServicio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panelDerecho.add(btnCompletarServicio);

        panelCentro.add(panelDerecho, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);
    }

    private JTable crearTablaBase() {
        DefaultTableModel modelo = new DefaultTableModel(new Object[][]{}, new String[]{"Usado", "Descripción", "Costo (S/)", "ID"}) {
            @Override public Class<?> getColumnClass(int col) { return col == 0 ? Boolean.class : super.getColumnClass(col); }
            @Override public boolean isCellEditable(int row, int col) { return col == 0; }
        };
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(30);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        tabla.getColumnModel().getColumn(2).setMaxWidth(80);
        tabla.getColumnModel().getColumn(3).setMinWidth(0);
        tabla.getColumnModel().getColumn(3).setMaxWidth(0); 
        tabla.setSelectionBackground(new Color(241, 245, 249));
        tabla.setSelectionForeground(new Color(15, 23, 42)); 
        return tabla;
    }

    public JToggleButton getBtnVerCompletados() { return btnVerCompletados; } 
    public JTable getTablaVehiculosTaller() { return tablaVehiculosTaller; }
    public JTextArea getTxaDiagnostico() { return txaDiagnostico; }
    public JComboBox<String> getCbEstado() { return cbEstado; }
    public JComboBox<String> getCbMecanico() { return cbMecanico; }
    
    public JPanel getPnlFacturacion() { return pnlFacturacion; } 
    public JTextField getTxtBuscarProducto() { return txtBuscarProducto; } // Getter del buscador
    
    public JTable getTablaServicios() { return tablaServicios; }
    public JCheckBox getChkUsarRepuesto() { return chkUsarRepuesto; }
    public JTable getTablaRepuestos() { return tablaRepuestos; }
    public JScrollPane getScrollRepuestos() { return scrollRepuestos; }
    public JButton getBtnGestionarCatalogo() { return btnGestionarCatalogo; }
    public JButton getBtnCompletarServicio() { return btnCompletarServicio; }
}