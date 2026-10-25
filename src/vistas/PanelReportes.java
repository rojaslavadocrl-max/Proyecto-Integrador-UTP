package vistas;

import dao.ReportesDAO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PanelReportes extends JPanel {

    private JTable tablaReporte;
    private JLabel lblIngresosVal;
    private JLabel lblServiciosVal;
    private JComboBox<String> cbFiltroTiempo;
    private ReportesDAO dao;

    public PanelReportes() {
        dao = new ReportesDAO();
        setBackground(new Color(248, 250, 252));
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));
        initUI();
        cargarDatosReporte();
    }

    private void initUI() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(248, 250, 252));

        JLabel lblTitulo = new JLabel("Módulo de Reportes Financieros y Operativos");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(15, 23, 42));

        JLabel lblSubtitulo = new JLabel("Resumen de ingresos del taller y ventas de mostrador.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(100, 116, 139));

        JPanel panelTitulos = new JPanel(new GridLayout(2, 1, 0, 5));
        panelTitulos.setBackground(new Color(248, 250, 252));
        panelTitulos.add(lblTitulo);
        panelTitulos.add(lblSubtitulo);
        panelHeader.add(panelTitulos, BorderLayout.WEST);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelFiltros.setBackground(new Color(248, 250, 252));

        JLabel lblFiltro = new JLabel("📅 Filtrar por:");
        cbFiltroTiempo = new JComboBox<>(new String[]{"Historial Completo", "Hoy", "Esta Semana", "Este Mes"});
        cbFiltroTiempo.addActionListener(e -> cargarDatosReporte());

        JButton btnActualizar = new JButton("🔄 Actualizar");
        btnActualizar.setBackground(new Color(59, 130, 246));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnActualizar.addActionListener(e -> cargarDatosReporte());

        panelFiltros.add(lblFiltro);
        panelFiltros.add(cbFiltroTiempo);
        panelFiltros.add(btnActualizar);
        panelHeader.add(panelFiltros, BorderLayout.EAST);

        add(panelHeader, BorderLayout.NORTH);

        JPanel panelTarjetas = new JPanel(new GridLayout(1, 2, 25, 0));
        panelTarjetas.setBackground(new Color(248, 250, 252));
        panelTarjetas.setPreferredSize(new Dimension(0, 110));

        lblIngresosVal = new JLabel("S/ 0.00");
        lblServiciosVal = new JLabel("0");

        panelTarjetas.add(crearTarjeta("Ingresos Totales (Taller + Mostrador)", lblIngresosVal, new Color(16, 185, 129)));
        panelTarjetas.add(crearTarjeta("Total Transacciones / Órdenes", lblServiciosVal, new Color(59, 130, 246)));

        tablaReporte = new JTable(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Tipo / Placa Operación", "Responsable / Caja", "Detalle de Servicios y Productos", "Costo Total", "Fecha de Registro", "ObsOculta"}
        ) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });

        tablaReporte.setRowHeight(35);
        tablaReporte.setShowVerticalLines(false);
        tablaReporte.setSelectionBackground(new Color(241, 245, 249));
        tablaReporte.setSelectionForeground(new Color(15, 23, 42));

        tablaReporte.getColumnModel().getColumn(5).setMinWidth(0);
        tablaReporte.getColumnModel().getColumn(5).setMaxWidth(0);
        tablaReporte.getColumnModel().getColumn(5).setWidth(0);

        tablaReporte.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = tablaReporte.getSelectedRow();
                if (fila != -1) {
                    mostrarEspecificacionesReporte(fila);
                }
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tablaReporte);
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JPanel panelCentro = new JPanel(new BorderLayout(0, 20));
        panelCentro.setBackground(new Color(248, 250, 252));
        panelCentro.add(panelTarjetas, BorderLayout.NORTH);
        panelCentro.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentro, BorderLayout.CENTER);
    }

    private JPanel crearTarjeta(String titulo, JLabel lblValorDataset, Color colorAcento) {
        JPanel tarjeta = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2.setColor(new Color(226, 232, 240));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                
                g2.setColor(colorAcento);
                g2.fillRoundRect(0, 0, 5, getHeight() - 1, 15, 15);
                g2.fillRect(3, 0, 5, getHeight() - 1);
                g2.dispose();
            }
        };
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setOpaque(false);
        tarjeta.setBorder(new EmptyBorder(15, 25, 15, 15));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(new Color(100, 116, 139));

        lblValorDataset.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValorDataset.setForeground(new Color(30, 41, 59));

        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 8)));
        tarjeta.add(lblValorDataset);

        return tarjeta;
    }

    private void cargarDatosReporte() {
        String seleccionFiltro = cbFiltroTiempo.getSelectedItem().toString();
        String parametroDb = "Todo";
        if (seleccionFiltro.equals("Hoy")) parametroDb = "Hoy";
        else if (seleccionFiltro.equals("Esta Semana")) parametroDb = "Semana";
        else if (seleccionFiltro.equals("Este Mes")) parametroDb = "Mes";

        double ingresos = dao.getTotalIngresos(parametroDb);
        int servicios = dao.getTotalServiciosRealizados(parametroDb);

        lblIngresosVal.setText(String.format("S/ %,.2f", ingresos));
        lblServiciosVal.setText(String.valueOf(servicios));

        DefaultTableModel modelo = (DefaultTableModel) tablaReporte.getModel();
        modelo.setRowCount(0);
        
        List<String[]> lista = dao.listarReporteTrabajos(parametroDb);
        for (String[] r : lista) {
            modelo.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5]});
        }
    }

    private void mostrarEspecificacionesReporte(int fila) {
        String operacion = tablaReporte.getValueAt(fila, 0).toString();
        String responsable = tablaReporte.getValueAt(fila, 1).toString();
        String detalle = tablaReporte.getValueAt(fila, 2).toString();
        String costo = tablaReporte.getValueAt(fila, 3).toString();
        String fecha = tablaReporte.getValueAt(fila, 4).toString();
        String obs = tablaReporte.getValueAt(fila, 5).toString();

        String html = "<html><h2 style='color:#0f172a;'>Detalle de Transacción</h2><hr>"
                + "<b>Operación:</b> " + operacion + "<br>"
                + "<b>Atendido por:</b> " + responsable + "<br>"
                + "<b>Fecha y Hora:</b> " + fecha + "<br><br>"
                + "<b style='color:#3b82f6;'>Descripción / Ítems Aplicados:</b><br>" + detalle + "<br><br>"
                + "<b style='color:#64748b;'>Observaciones / Auditoría:</b><br>" + obs + "<br><hr>"
                + "<h3 style='color:#10b981;'><b>Total Cobrado: " + costo + "</b></h3></html>";

        JOptionPane.showMessageDialog(this, html, "Especificaciones del Reporte", JOptionPane.INFORMATION_MESSAGE);
    }
}