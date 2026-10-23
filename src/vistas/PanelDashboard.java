package vistas;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PanelDashboard extends JPanel {

    public PanelDashboard() {
        setBackground(new Color(248, 250, 252)); 
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));
        initUI();
    }

    private void initUI() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(248, 250, 252));
        
        JLabel lblTitulo = new JLabel("Visión General del Taller");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30, 41, 59));
        
        JLabel lblSubtitulo = new JLabel("Métricas de rendimiento de hoy");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(100, 116, 139));
        
        JPanel panelTitulos = new JPanel(new GridLayout(2, 1));
        panelTitulos.setBackground(new Color(248, 250, 252));
        panelTitulos.add(lblTitulo);
        panelTitulos.add(lblSubtitulo);
        
        panelHeader.add(panelTitulos, BorderLayout.WEST);

        // --- CONEXIÓN A BASE DE DATOS (NUEVO) ---
        dao.DashboardDAO dashboardDAO = new dao.DashboardDAO();
        int totalClientes = dashboardDAO.getTotalClientes();
        int vehiculosTaller = dashboardDAO.getVehiculosEnTaller();

        JPanel panelTarjetas = new JPanel(new GridLayout(1, 4, 20, 0));
        panelTarjetas.setBackground(new Color(248, 250, 252));
        panelTarjetas.setPreferredSize(new Dimension(0, 130));

        // --- TARJETAS ACTUALIZADAS (Leen de PostgreSQL) ---
        panelTarjetas.add(crearTarjetaMétrica("Clientes Activos", String.valueOf(totalClientes), "Total registrados", new Color(59, 130, 246)));
        panelTarjetas.add(crearTarjetaMétrica("Vehículos en Taller", String.valueOf(vehiculosTaller), "Pendientes de entrega", new Color(245, 158, 11)));
        
        // Estas dos se mantienen fijas por ahora
        panelTarjetas.add(crearTarjetaMétrica("Ingresos del Día", "S/ 0.00", "Se calculará en POS", new Color(16, 185, 129)));
        panelTarjetas.add(crearTarjetaMétrica("Alertas de Stock", "0", "Inventario sano", new Color(239, 68, 68)));

        JPanel panelGraficosPlaceholder = new JPanel(new BorderLayout());
        panelGraficosPlaceholder.setBackground(Color.WHITE);
        panelGraficosPlaceholder.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel lblGrafico = new JLabel("Área de Gráficos Estadísticos (Se integrará con JFreeChart)");
        lblGrafico.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblGrafico.setForeground(new Color(148, 163, 184));
        lblGrafico.setHorizontalAlignment(SwingConstants.CENTER);
        panelGraficosPlaceholder.add(lblGrafico, BorderLayout.CENTER);

        JPanel panelCentro = new JPanel(new BorderLayout(0, 20));
        panelCentro.setBackground(new Color(248, 250, 252));
        panelCentro.add(panelTarjetas, BorderLayout.NORTH);
        panelCentro.add(panelGraficosPlaceholder, BorderLayout.CENTER);

        add(panelHeader, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);
    }

    private JPanel crearTarjetaMétrica(String titulo, String valor, String subtitulo, Color colorAcento) {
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
        tarjeta.setBorder(new EmptyBorder(20, 25, 20, 15));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitulo.setForeground(new Color(100, 116, 139));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValor.setForeground(new Color(30, 41, 59));

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(colorAcento);

        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 10)));
        tarjeta.add(lblValor);
        tarjeta.add(Box.createRigidArea(new Dimension(0, 5)));
        tarjeta.add(lblSub);

        return tarjeta;
    }
}