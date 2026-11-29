package vistas;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.ResumenCliente;

public class PanelClientes extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

    // Pestañas y pestaña CRM
    private JTabbedPane pestanas;
    private JLabel lblCrmNombre;
    private JLabel lblCrmEstado;
    private JLabel lblCrmCompras;
    private JLabel lblCrmTotal;
    private JLabel lblCrmUltima;
    private JLabel lblCrmUltimaSub;
    private JLabel lblCrmDescuento;
    private JPanel pnlCrmDescuento;
    private JTable tablaCompras;
    private DefaultTableModel modeloCompras;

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
        panelTablaContenedor.setBorder(new EmptyBorder(20, 20, 20, 20));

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

        String[] columnas = {"DNI", "Nombres", "Teléfono", "Correo", "Compras", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaClientes = new JTable(modeloTabla);
        estilizarTabla(tablaClientes);
        tablaClientes.getColumnModel().getColumn(0).setPreferredWidth(90);
        tablaClientes.getColumnModel().getColumn(1).setPreferredWidth(220);
        tablaClientes.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaClientes.getColumnModel().getColumn(3).setPreferredWidth(200);
        tablaClientes.getColumnModel().getColumn(4).setPreferredWidth(80);
        tablaClientes.getColumnModel().getColumn(5).setPreferredWidth(110);

        JScrollPane scrollTabla = new JScrollPane(tablaClientes);
        scrollTabla.setBorder(BorderFactory.createEmptyBorder());
        scrollTabla.getViewport().setBackground(Color.WHITE);
        
        panelTablaContenedor.add(scrollTabla, BorderLayout.CENTER);

        pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pestanas.addTab("Lista de Clientes", panelTablaContenedor);
        pestanas.addTab("Historial y CRM", crearPanelHistorialCrm());

        panelCentro.add(pestanas, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);
    }

    private JPanel crearPanelHistorialCrm() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        lblCrmNombre = new JLabel("Seleccione un cliente y presione \"Diagnosticar Cliente\"");
        lblCrmNombre.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCrmNombre.setForeground(new Color(15, 23, 42));

        lblCrmEstado = new JLabel(" ");
        lblCrmEstado.setOpaque(true);
        lblCrmEstado.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCrmEstado.setBorder(new EmptyBorder(6, 14, 6, 14));
        lblCrmEstado.setVisible(false);

        JPanel fila1 = new JPanel(new BorderLayout());
        fila1.setBackground(Color.WHITE);
        fila1.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila1.add(lblCrmNombre, BorderLayout.WEST);
        fila1.add(lblCrmEstado, BorderLayout.EAST);

        lblCrmCompras = new JLabel("-");
        lblCrmTotal = new JLabel("-");
        lblCrmUltima = new JLabel("-");
        lblCrmUltimaSub = new JLabel(" ");

        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 0));
        stats.setBackground(Color.WHITE);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        stats.add(crearTileCrm("Compras realizadas", lblCrmCompras, new JLabel("Taller y mostrador")));
        stats.add(crearTileCrm("Total gastado", lblCrmTotal, new JLabel("Acumulado")));
        stats.add(crearTileCrm("Última compra", lblCrmUltima, lblCrmUltimaSub));

        lblCrmDescuento = new JLabel(" ");
        lblCrmDescuento.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlCrmDescuento = new JPanel(new BorderLayout());
        pnlCrmDescuento.setBackground(new Color(241, 245, 249));
        pnlCrmDescuento.setBorder(new EmptyBorder(12, 16, 12, 16));
        pnlCrmDescuento.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlCrmDescuento.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pnlCrmDescuento.add(lblCrmDescuento, BorderLayout.CENTER);

        JPanel norte = new JPanel();
        norte.setLayout(new BoxLayout(norte, BoxLayout.Y_AXIS));
        norte.setBackground(Color.WHITE);
        norte.add(fila1);
        norte.add(Box.createRigidArea(new Dimension(0, 15)));
        norte.add(stats);
        norte.add(Box.createRigidArea(new Dimension(0, 12)));
        norte.add(pnlCrmDescuento);

        modeloCompras = new DefaultTableModel(new String[]{"Fecha", "Tipo", "Detalle", "Monto"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaCompras = new JTable(modeloCompras) {
            @Override
            public String getToolTipText(MouseEvent e) {
                int fila = rowAtPoint(e.getPoint());
                int col = columnAtPoint(e.getPoint());
                if (fila > -1 && col > -1) {
                    Object v = getValueAt(fila, col);
                    return v != null ? v.toString() : null;
                }
                return null;
            }
        };
        estilizarTabla(tablaCompras);
        tablaCompras.getColumnModel().getColumn(0).setPreferredWidth(130);
        tablaCompras.getColumnModel().getColumn(1).setPreferredWidth(90);
        tablaCompras.getColumnModel().getColumn(2).setPreferredWidth(380);
        tablaCompras.getColumnModel().getColumn(3).setPreferredWidth(100);
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        tablaCompras.getColumnModel().getColumn(3).setCellRenderer(derecha);

        JScrollPane scroll = new JScrollPane(tablaCompras);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scroll.getViewport().setBackground(Color.WHITE);

        JLabel lblNota = new JLabel("Activo = compró en los últimos " + ResumenCliente.DIAS_INACTIVIDAD
                + " días. Descuento del " + ResumenCliente.PORCENTAJE_DESCUENTO
                + "% desde " + ResumenCliente.COMPRAS_PARA_DESCUENTO + " compras. Pase el mouse sobre un detalle largo para leerlo completo.");
        lblNota.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblNota.setForeground(new Color(148, 163, 184));

        panel.add(norte, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(lblNota, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearTileCrm(String titulo, JLabel valor, JLabel subtitulo) {
        JPanel tile = new JPanel();
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setBackground(Color.WHITE);
        tile.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(12, 16, 12, 16)));

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(100, 116, 139));
        valor.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valor.setForeground(new Color(15, 23, 42));
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitulo.setForeground(new Color(148, 163, 184));

        tile.add(lbl);
        tile.add(Box.createRigidArea(new Dimension(0, 4)));
        tile.add(valor);
        tile.add(subtitulo);
        return tile;
    }

    public void mostrarResumen(String nombre, String dni, ResumenCliente r, List<Object[]> compras) {
        lblCrmNombre.setText(nombre + "  -  DNI " + dni);

        lblCrmEstado.setVisible(true);
        if (r.isActivo()) {
            lblCrmEstado.setText("ACTIVO");
            lblCrmEstado.setBackground(new Color(209, 250, 229));
            lblCrmEstado.setForeground(new Color(4, 120, 87));
        } else {
            lblCrmEstado.setText(r.getCompras() == 0 ? "INACTIVO (sin compras)" : "INACTIVO");
            lblCrmEstado.setBackground(new Color(254, 226, 226));
            lblCrmEstado.setForeground(new Color(185, 28, 28));
        }

        lblCrmCompras.setText(String.valueOf(r.getCompras()));
        lblCrmTotal.setText(String.format("S/ %,.2f", r.getTotalGastado()));
        if (r.getUltimaCompra() != null) {
            long dias = ChronoUnit.DAYS.between(r.getUltimaCompra(), LocalDateTime.now());
            lblCrmUltima.setText(r.getUltimaCompra().format(FORMATO_FECHA));
            lblCrmUltimaSub.setText(dias <= 0 ? "Hoy" : "Hace " + dias + (dias == 1 ? " día" : " días"));
        } else {
            lblCrmUltima.setText("Sin compras");
            lblCrmUltimaSub.setText(" ");
        }

        if (r.tieneDescuento()) {
            pnlCrmDescuento.setBackground(new Color(209, 250, 229));
            lblCrmDescuento.setForeground(new Color(4, 120, 87));
            lblCrmDescuento.setText("Cliente frecuente: su próxima compra tiene "
                    + ResumenCliente.PORCENTAJE_DESCUENTO + "% de descuento.");
        } else {
            pnlCrmDescuento.setBackground(new Color(241, 245, 249));
            lblCrmDescuento.setForeground(new Color(71, 85, 105));
            int faltan = r.comprasFaltantes();
            lblCrmDescuento.setText("Le " + (faltan == 1 ? "falta 1 compra" : "faltan " + faltan + " compras")
                    + " para obtener " + ResumenCliente.PORCENTAJE_DESCUENTO + "% de descuento.");
        }

        modeloCompras.setRowCount(0);
        for (Object[] c : compras) {
            LocalDateTime fecha = (LocalDateTime) c[0];
            modeloCompras.addRow(new Object[]{
                fecha != null ? fecha.format(FORMATO_FECHA_HORA) : "-",
                c[1],
                c[2],
                String.format("S/ %,.2f", (Double) c[3])
            });
        }
    }

    public void limpiarHistorial() {
        lblCrmNombre.setText("Seleccione un cliente y presione \"Diagnosticar Cliente\"");
        lblCrmEstado.setVisible(false);
        lblCrmCompras.setText("-");
        lblCrmTotal.setText("-");
        lblCrmUltima.setText("-");
        lblCrmUltimaSub.setText(" ");
        pnlCrmDescuento.setBackground(new Color(241, 245, 249));
        lblCrmDescuento.setText(" ");
        modeloCompras.setRowCount(0);
    }

    private void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(40);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setForeground(new Color(51, 65, 85));
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(241, 245, 249));
        tabla.setSelectionBackground(new Color(241, 245, 249));
        tabla.setSelectionForeground(new Color(15, 23, 42));
        tabla.setIntercellSpacing(new Dimension(0, 0));

        tabla.getTableHeader().setBackground(Color.WHITE);
        tabla.getTableHeader().setForeground(new Color(100, 116, 139));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 45));
        tabla.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        ((DefaultTableCellRenderer) tabla.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);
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
    public JButton getBtnEditar() { return btnEditar; }
    public JButton getBtnDiagnosticar() { return btnDiagnosticar; }
    public JTable getTablaClientes() { return tablaClientes; }
    public JTabbedPane getPestanas() { return pestanas; }
}