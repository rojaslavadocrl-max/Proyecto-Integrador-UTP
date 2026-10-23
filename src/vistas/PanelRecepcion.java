/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vistas;

/**
 *
 * @author Cristhofer Rojas
 */
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PanelRecepcion extends JPanel {

    private JTextField txtPlaca;
    private JTextField txtMarca;
    private JTextField txtModelo;
    private JTextField txtDniCliente;
    private JTextField txtNombreCliente;
    private JTextArea txaMotivo;
    private JTextField txtBuscarPlaca;

    private JButton btnRegistrar;
    private JButton btnLimpiar;
    private JButton btnEliminar;
    private JButton btnAtender;

    private JLabel lblTotalEspera;
    private JLabel lblTiempoPromedio;

    private JTable tablaVehiculos;
    private DefaultTableModel modeloTabla;

    public PanelRecepcion() {
        setBackground(new Color(248, 250, 252));
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));
        initUI();
    }

    private void initUI() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(248, 250, 252));

        JLabel lblTitulo = new JLabel("Cola de Espera");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitulo.setForeground(new Color(15, 23, 42));

        JLabel lblSubtitulo = new JLabel("Flujo de atención ordenado por prioridad (FIFO)");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(100, 116, 139));

        JPanel panelTextosHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        panelTextosHeader.setBackground(new Color(248, 250, 252));
        panelTextosHeader.add(lblTitulo);
        panelTextosHeader.add(lblSubtitulo);
        panelHeader.add(panelTextosHeader, BorderLayout.WEST);

        JPanel panelKPIs = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 10));
        panelKPIs.setBackground(new Color(248, 250, 252));
        panelKPIs.setBorder(new EmptyBorder(10, 0, 0, 0));

        lblTotalEspera = new JLabel("<html><div style='border-left: 3px solid #dc2626; padding-left: 10px;'><span style='font-size: 20px; font-weight: bold; color: #1e293b;'>0</span><br><span style='font-size: 11px; color: #94a3b8;'>Vehículos en cola</span></div></html>");
        lblTiempoPromedio = new JLabel("<html><div style='border-left: 3px solid #dc2626; padding-left: 10px;'><span style='font-size: 20px; font-weight: bold; color: #1e293b;'>0 min</span><br><span style='font-size: 11px; color: #94a3b8;'>Espera promedio</span></div></html>");
        JLabel lblAlta = new JLabel("<html><div style='border-left: 3px solid #dc2626; padding-left: 10px;'><span style='font-size: 20px; font-weight: bold; color: #1e293b;'>Activa</span><br><span style='font-size: 11px; color: #94a3b8;'>Recepción</span></div></html>");

        panelKPIs.add(lblTotalEspera);
        panelKPIs.add(lblTiempoPromedio);
        panelKPIs.add(lblAlta);
        panelHeader.add(panelKPIs, BorderLayout.SOUTH);

        add(panelHeader, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(25, 0));
        panelCentro.setBackground(new Color(248, 250, 252));

        JPanel panelFormulario = new JPanel();
        panelFormulario.setLayout(new BoxLayout(panelFormulario, BoxLayout.Y_AXIS));
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(20, 20, 20, 20)
        ));
        panelFormulario.setPreferredSize(new Dimension(320, 0));

        JLabel lblSubtituloForm = new JLabel("Registro de Ingreso");
        lblSubtituloForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSubtituloForm.setForeground(new Color(30, 41, 59));
        lblSubtituloForm.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelFormulario.add(lblSubtituloForm);
        panelFormulario.add(Box.createRigidArea(new Dimension(0, 10)));

        txtDniCliente = agregarCampoFormulario("DNI Cliente (Presione Enter):", panelFormulario);

        txtNombreCliente = agregarCampoFormulario("Cliente:", panelFormulario);
        txtNombreCliente.setEditable(false);
        txtNombreCliente.setBackground(new Color(241, 245, 249));
        txtNombreCliente.setForeground(new Color(15, 23, 42));
        txtNombreCliente.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtPlaca = agregarCampoFormulario("Placa (Ej: ABC-123):", panelFormulario);

        JPanel panelMarcaModelo = new JPanel(new GridLayout(1, 2, 10, 0));
        panelMarcaModelo.setBackground(Color.WHITE);
        panelMarcaModelo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelMarcaModelo.setMaximumSize(new Dimension(300, 55));
        txtMarca = agregarSubCampo("Marca:", panelMarcaModelo);
        txtModelo = agregarSubCampo("Modelo:", panelMarcaModelo);
        panelFormulario.add(panelMarcaModelo);
        panelFormulario.add(Box.createRigidArea(new Dimension(0, 8)));

        JLabel lblMotivo = new JLabel("Falla a revisar:");
        lblMotivo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMotivo.setForeground(new Color(71, 85, 105));
        lblMotivo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelFormulario.add(lblMotivo);
        panelFormulario.add(Box.createRigidArea(new Dimension(0, 5)));

        txaMotivo = new JTextArea();
        txaMotivo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txaMotivo.setLineWrap(true);
        txaMotivo.setWrapStyleWord(true);
        JScrollPane scrollMotivo = new JScrollPane(txaMotivo);
        scrollMotivo.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollMotivo.setMaximumSize(new Dimension(300, 50));
        scrollMotivo.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        panelFormulario.add(scrollMotivo);
        panelFormulario.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelBotones.setMaximumSize(new Dimension(300, 90));

        btnLimpiar = crearBoton("Limpiar", new Color(241, 245, 249), new Color(71, 85, 105));
        btnRegistrar = crearBoton("Encolar", new Color(59, 130, 246), Color.WHITE);
        btnEliminar = crearBoton("Cancelar", new Color(254, 226, 226), new Color(220, 38, 38));
        btnAtender = crearBoton("Diagnosticar", new Color(245, 158, 11), Color.WHITE);

        panelBotones.add(btnLimpiar);
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnAtender);

        panelFormulario.add(Box.createVerticalGlue());
        panelFormulario.add(panelBotones);
        panelCentro.add(panelFormulario, BorderLayout.WEST);

        JPanel panelTablaContenedor = new JPanel(new BorderLayout());
        panelTablaContenedor.setBackground(Color.WHITE);
        panelTablaContenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel panelAccionesTabla = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelAccionesTabla.setBackground(Color.WHITE);
        panelAccionesTabla.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel lblBuscar = new JLabel("Buscar Placa:");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBuscar.setForeground(new Color(100, 116, 139));

        txtBuscarPlaca = new JTextField(15);
        txtBuscarPlaca.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBuscarPlaca.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(8, 10, 8, 10)
        ));
        panelAccionesTabla.add(lblBuscar);
        panelAccionesTabla.add(txtBuscarPlaca);
        panelTablaContenedor.add(panelAccionesTabla, BorderLayout.NORTH);

        String[] columnas = {"PLACA / MOTO", "CLIENTE (DNI)", "FALLA A REVISAR", "ESTADO", "INGRESO"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaVehiculos = new JTable(modeloTabla);

        tablaVehiculos.setRowHeight(60);
        tablaVehiculos.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tablaVehiculos.setForeground(new Color(15, 23, 42));
        tablaVehiculos.setShowGrid(false);
        tablaVehiculos.setIntercellSpacing(new Dimension(0, 0));
        tablaVehiculos.setSelectionBackground(new Color(241, 245, 249));
        tablaVehiculos.setSelectionForeground(new Color(15, 23, 42));

        tablaVehiculos.getTableHeader().setBackground(Color.WHITE);
        tablaVehiculos.getTableHeader().setForeground(new Color(148, 163, 184));
        tablaVehiculos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tablaVehiculos.getTableHeader().setPreferredSize(new Dimension(0, 40));
        tablaVehiculos.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));
        ((DefaultTableCellRenderer) tablaVehiculos.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        JScrollPane scrollTabla = new JScrollPane(tablaVehiculos);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        scrollTabla.getViewport().setBackground(Color.WHITE);

        panelTablaContenedor.add(scrollTabla, BorderLayout.CENTER);
        panelCentro.add(panelTablaContenedor, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);
    }

    private JTextField agregarCampoFormulario(String etiqueta, JPanel contenedor) {
        JPanel panelCampo = new JPanel(new BorderLayout(0, 5));
        panelCampo.setBackground(Color.WHITE);
        panelCampo.setMaximumSize(new Dimension(300, 55));
        panelCampo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));

        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(6, 10, 6, 10)
        ));

        panelCampo.add(lbl, BorderLayout.NORTH);
        panelCampo.add(txt, BorderLayout.CENTER);
        contenedor.add(panelCampo);
        contenedor.add(Box.createRigidArea(new Dimension(0, 8)));
        return txt;
    }

    private JTextField agregarSubCampo(String etiqueta, JPanel contenedor) {
        JPanel panelCampo = new JPanel(new BorderLayout(0, 5));
        panelCampo.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                new EmptyBorder(6, 10, 6, 10)
        ));
        panelCampo.add(lbl, BorderLayout.NORTH);
        panelCampo.add(txt, BorderLayout.CENTER);
        contenedor.add(panelCampo);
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

    public JTextField getTxtPlaca() {
        return txtPlaca;
    }

    public JTextField getTxtMarca() {
        return txtMarca;
    }

    public JTextField getTxtModelo() {
        return txtModelo;
    }

    public JTextField getTxtDniCliente() {
        return txtDniCliente;
    }

    public JTextField getTxtNombreCliente() {
        return txtNombreCliente;
    }

    public JTextArea getTxaMotivo() {
        return txaMotivo;
    }

    public JTextField getTxtBuscarPlaca() {
        return txtBuscarPlaca;
    }

    public JButton getBtnRegistrar() {
        return btnRegistrar;
    }

    public JButton getBtnLimpiar() {
        return btnLimpiar;
    }

    public JButton getBtnEliminar() {
        return btnEliminar;
    }

    public JButton getBtnAtender() {
        return btnAtender;
    }

    public JLabel getLblTotalEspera() {
        return lblTotalEspera;
    }

    public JTable getTablaVehiculos() {
        return tablaVehiculos;
    }

    public JLabel getLblTiempoPromedio() {
        return lblTiempoPromedio;
    }
}
