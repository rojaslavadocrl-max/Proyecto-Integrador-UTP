package vistas;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class DashboardView extends JFrame {

    private JPanel panelContenedor;
    private JPanel sidebar;
    private JLabel lblLogoHeader;
    private CardLayout cardLayout;
    private boolean sidebarVisible = true;
    private JButton botonSeleccionado;
    private Timer animadorSidebar;
    private final int ANCHO_MAX = 260;
    private int anchoActual = 260;

    private JLabel lblRutaActual;
    private JLabel lblTituloPagina;
    private JLabel lblSubtituloPagina;

    private String nombreReal;
    private String username;

    public DashboardView(String nombreReal, String username) {
        this.nombreReal = nombreReal;
        this.username = username;
        setTitle("MotorCorp - Panel de Control");
        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initLayout();
        util.MonitorRecursos.iniciar();
    }

    private void initLayout() {
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 90));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 25));
        headerLeft.setBackground(Color.WHITE);

        JButton btnMenuToggle = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(51, 65, 85));
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int w = getWidth();
                int h = getHeight();
                int x = 12;
                int anchoLinea = w - 24;
                g2.drawLine(x, h / 2 - 5, x + anchoLinea, h / 2 - 5);
                g2.drawLine(x, h / 2, x + anchoLinea, h / 2);
                g2.drawLine(x, h / 2 + 5, x + anchoLinea, h / 2 + 5);
                g2.dispose();
            }
        };
        btnMenuToggle.setPreferredSize(new Dimension(40, 40));
        btnMenuToggle.setBackground(Color.WHITE);
        btnMenuToggle.setContentAreaFilled(false);
        btnMenuToggle.setBorderPainted(false);
        btnMenuToggle.setFocusPainted(false);
        btnMenuToggle.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblLogoHeader = new JLabel("MOTORCORP");
        lblLogoHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogoHeader.setForeground(new Color(214, 43, 40));
        lblLogoHeader.setVisible(false);

        headerLeft.add(btnMenuToggle);
        headerLeft.add(lblLogoHeader);

        JPanel headerCenter = new JPanel();
        headerCenter.setLayout(new BoxLayout(headerCenter, BoxLayout.Y_AXIS));
        headerCenter.setBackground(Color.WHITE);
        headerCenter.setBorder(BorderFactory.createEmptyBorder(15, 10, 0, 0));

        lblRutaActual = new JLabel("MOTORCORP / INICIO");
        lblRutaActual.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblRutaActual.setForeground(new Color(148, 163, 184));

        lblTituloPagina = new JLabel("Bienvenido, " + nombreReal);
        lblTituloPagina.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTituloPagina.setForeground(new Color(30, 41, 59));

        lblSubtituloPagina = new JLabel("Resumen general del sistema");
        lblSubtituloPagina.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtituloPagina.setForeground(new Color(100, 116, 139));

        headerCenter.add(lblRutaActual);
        headerCenter.add(Box.createRigidArea(new Dimension(0, 2)));
        headerCenter.add(lblTituloPagina);
        headerCenter.add(Box.createRigidArea(new Dimension(0, 2)));
        headerCenter.add(lblSubtituloPagina);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20));
        headerRight.setBackground(Color.WHITE);

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd MMM, yyyy", new java.util.Locale("es", "ES"));
        String fechaActual = sdf.format(new java.util.Date());
        JLabel lblFechaInfo = new JLabel("<html><div style='text-align: right;'><span style='color: #94a3b8; font-size: 10px;'>Hoy</span><br/><span style='color: #1e293b; font-weight: bold; font-size: 13px;'>" + fechaActual + "</span></div></html>");

        headerRight.add(lblFechaInfo);
        header.add(headerLeft, BorderLayout.WEST);
        header.add(headerCenter, BorderLayout.CENTER);
        header.add(headerRight, BorderLayout.EAST);

        sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(ANCHO_MAX, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(226, 232, 240)));

        JPanel panelLogoSidebar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 25));
        panelLogoSidebar.setBackground(Color.WHITE);
        panelLogoSidebar.setMaximumSize(new Dimension(ANCHO_MAX, 90));

        JLabel lblLogoSidebar = new JLabel("<html><div style='margin-left: 10px;'><span style='color: #1e293b; font-weight: 800; font-size: 22px; letter-spacing: 1px;'>MOTORCORP</span><br><span style='color: #94a3b8; font-size: 10px; font-weight: 500; letter-spacing: 0.5px;'>TALLER & SERVICIO</span></div></html>");
        panelLogoSidebar.add(lblLogoSidebar);

        JPanel menuItems = new JPanel();
        menuItems.setLayout(new GridLayout(7, 1, 0, 8));
        menuItems.setBackground(Color.WHITE);
        menuItems.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        menuItems.setMaximumSize(new Dimension(ANCHO_MAX, 400));

        JButton btnInicio = crearBotonMenu("Inicio");
        JButton btnClientes = crearBotonMenu("Registrar Cliente");
        JButton btnRecepción = crearBotonMenu("Cola de Espera");
        JButton btnInventario = crearBotonMenu("Inventario Avanzado");
        JButton btnReportes = crearBotonMenu("Módulo de Reportes");
        JButton btnPOS = crearBotonMenu("Punto de Venta");
        JButton btnHistorial = crearBotonMenu("Historial Taller");

        menuItems.add(btnInicio);
        menuItems.add(btnClientes);
        menuItems.add(btnRecepción);
        menuItems.add(btnInventario);
        menuItems.add(btnReportes);
        menuItems.add(btnPOS);
        menuItems.add(btnHistorial);

        JPanel panelPerfil = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelPerfil.setBackground(Color.WHITE);
        panelPerfil.setMaximumSize(new Dimension(ANCHO_MAX, 70));

        String inicial = nombreReal.length() > 0 ? nombreReal.substring(0, 1).toUpperCase() : "U";
        JLabel lblAvatar = new JLabel("<html><div style='background-color:#1e293b; color:white; padding:8px; border-radius:50%; width:20px; text-align:center;'>" + inicial + "</div></html>");
        JLabel lblInfoUser = new JLabel("<html><span style='color: #1e293b; font-weight: bold; font-size: 13px;'>" + nombreReal + "</span><br/><span style='color: #94a3b8; font-size: 11px;'>" + username + "@motorcorp.pe</span></html>");

        panelPerfil.add(lblAvatar);
        panelPerfil.add(lblInfoUser);

        JButton btnCerrar = new JButton("Cerrar Sesión");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCerrar.setBackground(Color.WHITE);
        btnCerrar.setForeground(new Color(214, 43, 40));
        btnCerrar.setHorizontalAlignment(SwingConstants.LEFT);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        btnCerrar.setContentAreaFilled(false);

        btnCerrar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnCerrar.setForeground(new Color(185, 28, 28));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btnCerrar.setForeground(new Color(214, 43, 40));
            }
        });

        JPanel panelBottom = new JPanel();
        panelBottom.setLayout(new BoxLayout(panelBottom, BoxLayout.Y_AXIS));
        panelBottom.setBackground(Color.WHITE);
        panelBottom.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        panelBottom.setMaximumSize(new Dimension(ANCHO_MAX, 130));
        panelBottom.add(panelPerfil);
        panelBottom.add(btnCerrar);

        sidebar.add(panelLogoSidebar);
        sidebar.add(menuItems);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(panelBottom);

        marcarActivo(btnInicio);

        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);
        panelContenedor.setBackground(new Color(248, 250, 252));

        modelo.Vehiculo modeloVehiculo = new modelo.Vehiculo();
        dao.VehiculoDAO vehiculoDAO = new dao.VehiculoDAO();
        vistas.PanelRecepcion panelRecep = new vistas.PanelRecepcion();
        new controlador.RecepcionController(modeloVehiculo, vehiculoDAO, panelRecep);

        panelContenedor.add(new PanelDashboard(), "INICIO");
        panelContenedor.add(new PanelClientes(), "CLIENTES");
        panelContenedor.add(panelRecep, "RECEPCION");
        
        PanelInventario panelInv = new PanelInventario();
        dao.InventarioDAO daoInv = new dao.InventarioDAO();
        new controlador.InventarioController(panelInv, daoInv);
        panelContenedor.add(panelInv, "INVENTARIO");

        panelContenedor.add(new PanelReportes(), "REPORTES");
        panelContenedor.add(new PanelPOS(), "POS");
        
        PanelHistorial panelHis = new PanelHistorial();
        dao.HistorialDAO daoHis = new dao.HistorialDAO();
        new controlador.HistorialController(panelHis, daoHis);
        panelContenedor.add(panelHis, "HISTORIAL");

        btnInicio.addActionListener(e -> {
            cardLayout.show(panelContenedor, "INICIO");
            marcarActivo(btnInicio);
            actualizarTitulos("INICIO", "Bienvenido, " + nombreReal, "Resumen general del sistema");
        });

        btnClientes.addActionListener(e -> {
            CardLayout cl = (CardLayout) panelContenedor.getLayout();
            PanelClientes panelC = new PanelClientes();
            dao.ClienteDAO daoC = new dao.ClienteDAO();
            new controlador.ClienteController(panelC, daoC);

            panelContenedor.add(panelC, "CLIENTES");
            cl.show(panelContenedor, "CLIENTES");

            marcarActivo(btnClientes);
            actualizarTitulos("CLIENTES", "Gestión de Clientes", "Administra la información y el historial de tus clientes");
        });

        btnRecepción.addActionListener(e -> {
            cardLayout.show(panelContenedor, "RECEPCION");
            marcarActivo(btnRecepción);
            actualizarTitulos("COLA DE ESPERA", "Cola de Espera", "Flujo de atención ordenado por prioridad");
        });

        btnInventario.addActionListener(e -> {
            CardLayout cl = (CardLayout) panelContenedor.getLayout();
            PanelInventario panelInventarioDinamico = new PanelInventario();
            dao.InventarioDAO daoInventarioDinamico = new dao.InventarioDAO();
            new controlador.InventarioController(panelInventarioDinamico, daoInventarioDinamico);

            panelContenedor.add(panelInventarioDinamico, "INVENTARIO");
            cl.show(panelContenedor, "INVENTARIO");

            marcarActivo(btnInventario);
            actualizarTitulos("INVENTARIO", "Inventario Avanzado", "Gestión de repuestos y accesorios");
        });

        btnReportes.addActionListener(e -> {
            CardLayout cl = (CardLayout) panelContenedor.getLayout();
            
            PanelReportes panelReportesDinamico = new PanelReportes();
            panelContenedor.add(panelReportesDinamico, "REPORTES");
            cl.show(panelContenedor, "REPORTES");

            marcarActivo(btnReportes);
            actualizarTitulos("REPORTES", "Módulo de Reportes", "Análisis y exportación de datos financieros");
        });

        btnPOS.addActionListener(e -> {
            cardLayout.show(panelContenedor, "POS");
            marcarActivo(btnPOS);
            actualizarTitulos("PUNTO DE VENTA", "Punto de Venta", "Registra productos y servicios rápidamente");
        });

        btnHistorial.addActionListener(e -> {
            cardLayout.show(panelContenedor, "HISTORIAL");
            marcarActivo(btnHistorial);
            actualizarTitulos("HISTORIAL TALLER", "Historial Taller", "Gestiona el diagnóstico y avance del servicio");
        });

        btnCerrar.addActionListener(e -> {
            vistas.LoginView vistaLogin = new vistas.LoginView();
            dao.UsuarioDAO daoUsuario = new dao.UsuarioDAO();
            new controlador.LoginController(vistaLogin, daoUsuario);
            vistaLogin.setVisible(true);
            this.dispose();
        });

        btnMenuToggle.addActionListener(e -> toggleSidebarAnimado());

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(panelContenedor, BorderLayout.CENTER);
    }

    private void actualizarTitulos(String ruta, String titulo, String subtitulo) {
        util.MonitorRecursos.setModulo(ruta);
        lblRutaActual.setText("MOTORCORP / " + ruta);
        lblTituloPagina.setText(titulo);
        lblSubtituloPagina.setText(subtitulo);
    }

    private void toggleSidebarAnimado() {
        if (animadorSidebar != null && animadorSidebar.isRunning()) {
            return;
        }
        final int targetWidth = sidebarVisible ? 0 : ANCHO_MAX;
        final int step = sidebarVisible ? -20 : 20;

        if (!sidebarVisible) {
            lblLogoHeader.setVisible(false);
            sidebar.setVisible(true);
        }

        animadorSidebar = new Timer(10, e -> {
            anchoActual += step;
            if ((step < 0 && anchoActual <= targetWidth) || (step > 0 && anchoActual >= targetWidth)) {
                anchoActual = targetWidth;
                sidebar.setPreferredSize(new Dimension(anchoActual, 0));
                sidebar.setVisible(anchoActual > 0);
                sidebarVisible = !sidebarVisible;
                if (!sidebarVisible) {
                    lblLogoHeader.setVisible(true);
                }
                animadorSidebar.stop();
            } else {
                sidebar.setPreferredSize(new Dimension(anchoActual, 0));
            }
            sidebar.revalidate();
            sidebar.repaint();
            panelContenedor.revalidate();
            panelContenedor.repaint();
        });
        animadorSidebar.start();
    }

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setForeground(new Color(71, 85, 105));
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 20));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != botonSeleccionado) {
                    btn.setBackground(new Color(248, 250, 252));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != botonSeleccionado) {
                    btn.setBackground(Color.WHITE);
                }
            }
        });
        return btn;
    }

    private void marcarActivo(JButton btn) {
        if (botonSeleccionado != null) {
            botonSeleccionado.setBackground(Color.WHITE);
            botonSeleccionado.setForeground(new Color(71, 85, 105));
            botonSeleccionado.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        }
        botonSeleccionado = btn;
        botonSeleccionado.setBackground(new Color(254, 242, 242));
        botonSeleccionado.setForeground(new Color(214, 43, 40));
        botonSeleccionado.setFont(new Font("Segoe UI", Font.BOLD, 15));
    }
}