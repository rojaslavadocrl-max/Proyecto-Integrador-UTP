package vistas;

import dao.DashboardDAO;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PanelDashboard extends JPanel {

    private static final Color FONDO = new Color(248, 250, 252);

    private TarjetaMetrica tarjClientes;
    private TarjetaMetrica tarjCola;
    private TarjetaMetrica tarjIngresos;
    private TarjetaMetrica tarjAlertas;
    private GraficoVentas grafico;
    private JLabel lblActualizado;

    public PanelDashboard() {
        setBackground(FONDO);
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));
        initUI();
        cargarDatos();

        // Cada vez que se vuelve a mostrar el Inicio, se refrescan las cifras
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarDatos();
            }
        });
    }

    private void initUI() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(FONDO);

        JLabel lblTitulo = new JLabel("Visión General del Taller");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30, 41, 59));

        JLabel lblSubtitulo = new JLabel("Métricas de rendimiento de hoy");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(100, 116, 139));

        JPanel panelTitulos = new JPanel(new GridLayout(2, 1));
        panelTitulos.setBackground(FONDO);
        panelTitulos.add(lblTitulo);
        panelTitulos.add(lblSubtitulo);

        lblActualizado = new JLabel(" ");
        lblActualizado.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblActualizado.setForeground(new Color(148, 163, 184));

        panelHeader.add(panelTitulos, BorderLayout.WEST);
        panelHeader.add(lblActualizado, BorderLayout.EAST);

        tarjClientes = new TarjetaMetrica("Clientes Registrados", new Color(59, 130, 246));
        tarjCola = new TarjetaMetrica("Vehículos en Cola", new Color(245, 158, 11));
        tarjIngresos = new TarjetaMetrica("Ingresos del Día", new Color(16, 185, 129));
        tarjAlertas = new TarjetaMetrica("Alertas de Stock", new Color(239, 68, 68));

        JPanel panelTarjetas = new JPanel(new GridLayout(1, 4, 20, 0));
        panelTarjetas.setBackground(FONDO);
        panelTarjetas.setPreferredSize(new Dimension(0, 130));
        panelTarjetas.add(tarjClientes);
        panelTarjetas.add(tarjCola);
        panelTarjetas.add(tarjIngresos);
        panelTarjetas.add(tarjAlertas);

        grafico = new GraficoVentas();

        JPanel panelCentro = new JPanel(new BorderLayout(0, 20));
        panelCentro.setBackground(FONDO);
        panelCentro.add(panelTarjetas, BorderLayout.NORTH);
        panelCentro.add(grafico, BorderLayout.CENTER);

        add(panelHeader, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);
    }

    /** Resultado de las consultas, para pasarlo del hilo de fondo a la pantalla. */
    private static class Datos {
        int clientes;
        int cola;
        int taller;
        int alertas;
        double ingresos;
        Map<LocalDate, Double> ventas = new LinkedHashMap<>();
    }

    /**
     * Consulta la base de datos en un hilo aparte (SwingWorker) para que la
     * pantalla no se congele, y actualiza las tarjetas y el gráfico al terminar.
     */
    private void cargarDatos() {
        new SwingWorker<Datos, Void>() {
            @Override
            protected Datos doInBackground() {
                DashboardDAO dao = new DashboardDAO();
                Datos d = new Datos();
                d.clientes = dao.getTotalClientes();
                d.cola = dao.getVehiculosEnCola();
                d.taller = dao.getVehiculosEnTaller();
                d.alertas = dao.getAlertasStock();
                d.ingresos = dao.getIngresosHoy();
                d.ventas = dao.getVentasUltimos7Dias();
                return d;
            }

            @Override
            protected void done() {
                try {
                    aplicar(get());
                } catch (Exception e) {
                    System.out.println("Error cargando dashboard: " + e.getMessage());
                }
            }
        }.execute();
    }

    private void aplicar(Datos d) {
        tarjClientes.setDatos(String.valueOf(d.clientes), "Total en el sistema");
        tarjCola.setDatos(String.valueOf(d.cola), d.taller + " en taller ahora");
        tarjIngresos.setDatos(String.format("S/ %,.2f", d.ingresos), "Taller + mostrador de hoy");
        tarjAlertas.setDatos(String.valueOf(d.alertas),
                d.alertas == 0 ? "Inventario sano" : "Productos con stock bajo");
        grafico.setDatos(d.ventas);
        lblActualizado.setText("Actualizado " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /** Tarjeta con título, valor grande y subtítulo; el valor se puede actualizar. */
    static class TarjetaMetrica extends JPanel {

        private final Color colorAcento;
        private final JLabel lblValor = new JLabel("-");
        private final JLabel lblSub = new JLabel(" ");

        TarjetaMetrica(String titulo, Color colorAcento) {
            this.colorAcento = colorAcento;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setBorder(new EmptyBorder(20, 25, 20, 15));

            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblTitulo.setForeground(new Color(100, 116, 139));

            lblValor.setFont(new Font("Segoe UI", Font.BOLD, 28));
            lblValor.setForeground(new Color(30, 41, 59));

            lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblSub.setForeground(colorAcento);

            add(lblTitulo);
            add(Box.createRigidArea(new Dimension(0, 10)));
            add(lblValor);
            add(Box.createRigidArea(new Dimension(0, 5)));
            add(lblSub);
        }

        void setDatos(String valor, String subtitulo) {
            lblValor.setText(valor);
            lblSub.setText(subtitulo);
        }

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
            super.paintComponent(g);
        }
    }

    /** Gráfico de barras dibujado con Java 2D: ventas de los últimos 7 días. */
    static class GraficoVentas extends JPanel {

        private Map<LocalDate, Double> datos = new LinkedHashMap<>();
        private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM");

        GraficoVentas() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        }

        void setDatos(Map<LocalDate, Double> datos) {
            this.datos = datos;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.setColor(new Color(30, 41, 59));
            g2.drawString("Ventas de los últimos 7 días", 24, 30);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(100, 116, 139));
            g2.drawString("Taller y mostrador, en soles (S/)", 24, 48);

            double max = 0;
            for (double v : datos.values()) {
                max = Math.max(max, v);
            }

            if (datos.isEmpty() || max <= 0) {
                String msg = "Aún no hay ventas registradas en los últimos 7 días";
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                g2.setColor(new Color(148, 163, 184));
                int mw = g2.getFontMetrics().stringWidth(msg);
                g2.drawString(msg, (w - mw) / 2, h / 2);
                g2.dispose();
                return;
            }

            int izq = 70, der = 30, arriba = 70, abajo = 45;
            int areaW = w - izq - der;
            int areaH = h - arriba - abajo;
            double tope = max * 1.15;

            // Líneas guía y valores del eje vertical
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            for (int i = 0; i <= 4; i++) {
                int y = arriba + areaH - (int) (areaH * i / 4.0);
                g2.setColor(new Color(241, 245, 249));
                g2.drawLine(izq, y, izq + areaW, y);
                g2.setColor(new Color(148, 163, 184));
                String etiqueta = String.format("%,.0f", tope * i / 4.0);
                int ew = g2.getFontMetrics().stringWidth(etiqueta);
                g2.drawString(etiqueta, izq - ew - 10, y + 4);
            }

            // Barras
            int n = datos.size();
            double ranura = (double) areaW / n;
            int anchoBarra = (int) (ranura * 0.5);
            int i = 0;
            for (Map.Entry<LocalDate, Double> e : datos.entrySet()) {
                double valor = e.getValue();
                int alto = valor > 0 ? Math.max(3, (int) (valor / tope * areaH)) : 0;
                int x = izq + (int) (i * ranura + (ranura - anchoBarra) / 2);
                int y = arriba + areaH - alto;
                boolean hoy = i == n - 1;

                if (alto > 0) {
                    g2.setColor(hoy ? new Color(16, 185, 129) : new Color(59, 130, 246));
                    g2.fillRoundRect(x, y, anchoBarra, alto, 8, 8);
                    g2.fillRect(x, y + Math.min(alto, 8) / 2, anchoBarra, Math.max(0, alto - Math.min(alto, 8) / 2));

                    String txt = String.format("%,.0f", valor);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                    g2.setColor(new Color(30, 41, 59));
                    int tw = g2.getFontMetrics().stringWidth(txt);
                    g2.drawString(txt, x + (anchoBarra - tw) / 2, y - 6);
                }

                String dia = hoy ? "Hoy" : e.getKey().format(FORMATO_DIA);
                g2.setFont(new Font("Segoe UI", hoy ? Font.BOLD : Font.PLAIN, 12));
                g2.setColor(new Color(71, 85, 105));
                int dw = g2.getFontMetrics().stringWidth(dia);
                g2.drawString(dia, x + (anchoBarra - dw) / 2, arriba + areaH + 22);
                i++;
            }

            g2.setColor(new Color(203, 213, 225));
            g2.drawLine(izq, arriba + areaH, izq + areaW, arriba + areaH);
            g2.dispose();
        }
    }
}