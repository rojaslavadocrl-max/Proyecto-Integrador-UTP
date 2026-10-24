package vistas;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PanelInventario extends JPanel {

    private JTextField txtBuscar;
    private JComboBox<String> cbFiltroCategoria;
    private JTable tablaInventario;
    
    private JButton btnNuevo;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnAjusteStock; 

    public PanelInventario() {
        setBackground(new Color(248, 250, 252));
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        initUI();
    }

    private void initUI() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(248, 250, 252));
        
        JLabel lblTitulo = new JLabel("Inventario Avanzado");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(new Color(15, 23, 42));
        
        JLabel lblSubtitulo = new JLabel("Gestiona el stock de repuestos, lubricantes y accesorios del taller.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(100, 116, 139));
        
        JPanel panelTextosHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        panelTextosHeader.setBackground(new Color(248, 250, 252));
        panelTextosHeader.add(lblTitulo);
        panelTextosHeader.add(lblSubtitulo);
        panelHeader.add(panelTextosHeader, BorderLayout.WEST);
        
        JPanel panelHerramientas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelHerramientas.setBackground(new Color(248, 250, 252));
        panelHerramientas.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel lblBuscar = new JLabel("🔍 Buscar:");
        txtBuscar = new JTextField(15);
        
        cbFiltroCategoria = new JComboBox<>(new String[]{"Todas las Categorías", "Repuestos", "Lubricantes", "Accesorios", "Herramientas"});
        
        btnAjusteStock = new JButton("Ingreso/Salida de Stock");
        btnAjusteStock.setBackground(new Color(245, 158, 11)); 
        btnAjusteStock.setForeground(Color.WHITE);
        btnAjusteStock.setFocusPainted(false);
        btnAjusteStock.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnNuevo = new JButton("+ Nuevo Producto");
        btnNuevo.setBackground(new Color(16, 185, 129)); 
        btnNuevo.setForeground(Color.WHITE);
        btnNuevo.setFocusPainted(false);
        btnNuevo.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelHerramientas.add(lblBuscar);
        panelHerramientas.add(txtBuscar);
        panelHerramientas.add(cbFiltroCategoria);
        panelHerramientas.add(btnAjusteStock);
        panelHerramientas.add(btnNuevo);

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(new Color(248, 250, 252));
        panelTop.add(panelHeader, BorderLayout.NORTH);
        panelTop.add(panelHerramientas, BorderLayout.SOUTH);
        add(panelTop, BorderLayout.NORTH);

        tablaInventario = new JTable(new DefaultTableModel(
            new Object[][]{}, 
            new String[]{"ID", "Código", "Nombre del Producto", "Categoría", "Stock", "Precio Venta (S/)"}
        ) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        
        tablaInventario.setRowHeight(35);
        tablaInventario.setShowVerticalLines(false);
        tablaInventario.setSelectionBackground(new Color(241, 245, 249));
        tablaInventario.setSelectionForeground(new Color(15, 23, 42));
        
        tablaInventario.getColumnModel().getColumn(0).setMinWidth(0);
        tablaInventario.getColumnModel().getColumn(0).setMaxWidth(0);
        tablaInventario.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollTabla = new JScrollPane(tablaInventario);
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        add(scrollTabla, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        panelInferior.setBackground(new Color(248, 250, 252));
        
        btnEditar = new JButton("Editar Producto");
        btnEditar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnEliminar = new JButton("Eliminar");
        btnEliminar.setBackground(new Color(239, 68, 68)); 
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panelInferior.add(btnEditar);
        panelInferior.add(btnEliminar);
        add(panelInferior, BorderLayout.SOUTH);
    }

    public JTextField getTxtBuscar() { return txtBuscar; }
    public JComboBox<String> getCbFiltroCategoria() { return cbFiltroCategoria; }
    public JTable getTablaInventario() { return tablaInventario; }
    public JButton getBtnNuevo() { return btnNuevo; }
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnAjusteStock() { return btnAjusteStock; }
}