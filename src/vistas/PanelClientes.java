package vistas;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PanelClientes extends JPanel {

    private JTextField txtDni;
    private JTextField txtNombres;
    private JTextField txtTelefono;
    private JTextField txtCorreo;
    private JTextField txtBuscarDni;
    private JButton btnRegistrar;
    private JButton btnLimpiar;
    private JButton btnEliminar;
    private JButton btnEditar;
    private JButton btnDiagnosticar;
    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;

    public PanelClientes() {
        setBackground(new Color(248, 250, 252));
        setLayout(new BorderLayout(25, 25));
        setBorder(new EmptyBorder(30, 35, 30, 35));
        initUI();
    }

    private void initUI() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(248, 250, 252));
        
        JLabel lblTitulo = new JLabel("Gestión de Clientes");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(new Color(15, 23, 42));
        
        JLabel lblSubtitulo = new JLabel("Administra la información y el historial de tus clientes.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(100, 116, 139));
        
        JPanel panelTextosHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        panelTextosHeader.setBackground(new Color(248, 250, 252));
        panelTextosHeader.add(lblTitulo);
        panelTextosHeader.add(lblSubtitulo);
        
        panelHeader.add(panelTextosHeader, BorderLayout.WEST);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(25, 0));
        panelCentro.setBackground(new Color(248, 250, 252));

        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(new BoxLayout(panelFormulario, BoxLayout.Y_AXIS));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)), 
                new EmptyBorder(25, 25, 25, 25)
        ));
        panelFormulario.setPreferredSize(new Dimension(320, 0));

        JLabel lblSubtituloForm = new JLabel("Datos del Cliente");
        lblSubtituloForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSubtituloForm.setForeground(new Color(30, 41, 59));
        lblSubtituloForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelFormulario.add(lblSubtituloForm);
        panelFormulario.add(Box.createRigidArea(new Dimension(0, 25)));

        txtDni = agregarCampoFormulario("DNI (8 dígitos):", panelFormulario);
        txtNombres = agregarCampoFormulario("Nombres Completos:", panelFormulario);
        txtTelefono = agregarCampoFormulario("Teléfono Móvil:", panelFormulario);
        txtCorreo = agregarCampoFormulario("Correo Electrónico:", panelFormulario);

        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelBotones.setMaximumSize(new Dimension(300, 100));

        btnLimpiar = crearBoton("Limpiar", new Color(241, 245, 249), new Color(71, 85, 105));
        btnRegistrar = crearBoton("Guardar", new Color(59, 130, 246), Color.WHITE);
        btnEliminar = crearBoton("Borrar", new Color(254, 226, 226), new Color(220, 38, 38));
        btnEditar = crearBoton("Editar", new Color(245, 158, 11), Color.WHITE);

        panelBotones.add(btnLimpiar);
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnEditar);
        
        panelFormulario.add(Box.createVerticalGlue());
        panelFormulario.add(panelBotones);
        panelCentro.add(panelFormulario, BorderLayout.WEST);

        JPanel panelTablaContenedor = new JPanel(new BorderLayout());
        panelTablaContenedor.setBackground(Color.WHITE);
        panelTablaContenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)), 
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel panelAccionesTabla = new JPanel(new BorderLayout());
        panelAccionesTabla.setBackground(Color.WHITE);
        panelAccionesTabla.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelBuscar.setBackground(Color.WHITE);
        
        JLabel lblBuscar = new JLabel("Buscar DNI:"); 
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBuscar.setForeground(new Color(100, 116, 139));
        
        txtBuscarDni = new JTextField(15);
        txtBuscarDni.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBuscarDni.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(8, 10, 8, 10)
        ));
        panelBuscar.add(lblBuscar);
        panelBuscar.add(txtBuscarDni);

        btnDiagnosticar = crearBoton("Diagnosticar Cliente", new Color(16, 185, 129), Color.WHITE); 
        
        panelAccionesTabla.add(panelBuscar, BorderLayout.WEST);
        panelAccionesTabla.add(btnDiagnosticar, BorderLayout.EAST);

        panelTablaContenedor.add(panelAccionesTabla, BorderLayout.NORTH);

        String[] columnas = {"DNI", "Nombres", "Teléfono", "Correo"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaClientes = new JTable(modeloTabla);
        
        tablaClientes.setRowHeight(40);
        tablaClientes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tablaClientes.setForeground(new Color(51, 65, 85));
        tablaClientes.setShowVerticalLines(false);
        tablaClientes.setGridColor(new Color(241, 245, 249));
        tablaClientes.setSelectionBackground(new Color(241, 245, 249));
        tablaClientes.setSelectionForeground(new Color(15, 23, 42));
        tablaClientes.setIntercellSpacing(new Dimension(0, 0));
        
        tablaClientes.getTableHeader().setBackground(Color.WHITE);
        tablaClientes.getTableHeader().setForeground(new Color(100, 116, 139));
        tablaClientes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaClientes.getTableHeader().setPreferredSize(new Dimension(0, 45));
        tablaClientes.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        ((DefaultTableCellRenderer) tablaClientes.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        JScrollPane scrollTabla = new JScrollPane(tablaClientes);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        scrollTabla.getViewport().setBackground(Color.WHITE);
        
        panelTablaContenedor.add(scrollTabla, BorderLayout.CENTER);
        panelCentro.add(panelTablaContenedor, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);
    }

    private JTextField agregarCampoFormulario(String etiqueta, JPanel contenedor) {
        JPanel panelCampo = new JPanel(new BorderLayout(0, 5));
        panelCampo.setBackground(Color.WHITE);
        panelCampo.setMaximumSize(new Dimension(300, 60));
        panelCampo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));
        
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        
        panelCampo.add(lbl, BorderLayout.NORTH);
        panelCampo.add(txt, BorderLayout.CENTER);
        
        contenedor.add(panelCampo);
        contenedor.add(Box.createRigidArea(new Dimension(0, 15)));
        
        return txt;
    }

    private JButton crearBoton(String texto, Color fondo, Color textoColor) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(textoColor);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        return btn;
    }

    public JTextField getTxtDni() { return txtDni; }
    public JTextField getTxtNombres() { return txtNombres; }
    public JTextField getTxtTelefono() { return txtTelefono; }
    public JTextField getTxtCorreo() { return txtCorreo; }
    public JTextField getTxtBuscarDni() { return txtBuscarDni; }
    public JButton getBtnRegistrar() { return btnRegistrar; }
    public JButton getBtnLimpiar() { return btnLimpiar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnEditar() { return btnEditar; } // GETTER DEL BOTON
    public JButton getBtnDiagnosticar() { return btnDiagnosticar; }
    public JTable getTablaClientes() { return tablaClientes; }
}