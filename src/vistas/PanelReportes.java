package vistas;

import dao.ReportesDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PanelReportes extends JPanel {

    private JTable tablaReporte;
    private JLabel lblIngresosVal;
    private JLabel lblServiciosVal;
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

        JLabel lblSubtitulo = new JLabel("Resumen de ingresos, servicios facturados y auditoría del taller.");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitulo.setForeground(new Color(100, 116, 139));

        JPanel panelTitulos = new JPanel(new GridLayout(2, 1, 0, 5));
        panelTitulos.setBackground(new Color(248, 250, 252));
        panelTitulos.add(lblTitulo);
        panelTitulos.add(lblSubtitulo);
        panelHeader.add(panelTitulos, BorderLayout.WEST);

        JButton btnActualizar = new JButton("🔄 Actualizar Datos");
        btnActualizar.setBackground(new Color(59, 130, 246));
        btnActualizar.setForeground(Color.WHITE);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnActualizar.addActionListener(e -> cargarDatosReporte());
        
        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBtn.setBackground(new Color(248, 250, 252));
        panelBtn.add(btnActualizar);
        panelHeader.add(panelBtn, BorderLayout.EAST);

        add(panelHeader, BorderLayout.NORTH);

        JPanel panelTarjetas = new JPanel(new GridLayout(1, 2, 25, 0));
        panelTarjetas.setBackground(new Color(248, 250, 252));
        panelTarjetas.setPreferredSize(new Dimension(0, 110));

        lblIngresosVal = new JLabel("S/ 0.00");
        lblServiciosVal = new JLabel("0");

        panelTarjetas.add(crearTarjeta("Ingresos Totales Facturados", lblIngresosVal, new Color(16, 185, 129)));
        panelTarjetas.add(crearTarjeta("Total Órdenes Completadas", lblServiciosVal, new Color(59, 130, 246)));

        tablaReporte = new JTable(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Placa Vehículo", "Mecánico Asignado", "Detalle de Servicios y Repuestos", "Costo Total", "Fecha de Salida"}
        ) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });

        tablaReporte.setRowHeight(35);
        tablaReporte.setShowVerticalLines(false);
        tablaReporte.setSelectionBackground(new Color(241, 245, 249));
        tablaReporte.setSelectionForeground(new Color(15, 23, 42));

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
        double ingresos = dao.getTotalIngresos();
        int servicios = dao.getTotalServiciosRealizados();

        lblIngresosVal.setText(String.format("S/ %,.2f", ingresos));
        lblServiciosVal.setText(String.valueOf(servicios));

        DefaultTableModel modelo = (DefaultTableModel) tablaReporte.getModel();
        modelo.setRowCount(0);
        
        List<String[]> lista = dao.listarReporteTrabajos();
        for (String[] r : lista) {
            modelo.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4]});
        }
    }
}