package vistas;

import dao.POSDAO;
import dao.InventarioDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PanelPOS extends JPanel {

    private JTabbedPane pestañasPOS;
    
    private JTable tablaProductos, tablaCarrito;
    private JTextField txtBuscarProd, txtEfectivo, txtDniCliente;
    private JLabel lblNombreClienteF;
    private JLabel lblTotalPagar;
    private DefaultTableModel modeloCarrito;
    
    private JTable tablaVehiculosTaller;
    
    private POSDAO dao;
    private InventarioDAO invDao;

    public PanelPOS() {
        dao = new POSDAO();
        invDao = new InventarioDAO();
        setBackground(new Color(248, 250, 252));
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        
        initUI();
        cargarVehiculosPorCobrar();
        cargarInventarioMostrador("");
    }

    private void initUI() {
        JLabel lblTitulo = new JLabel("Punto de Venta (POS) & Caja");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(15, 23, 42));
        add(lblTitulo, BorderLayout.NORTH);

        pestañasPOS = new JTabbedPane();
        pestañasPOS.setFont(new Font("Segoe UI", Font.BOLD, 13));

        pestañasPOS.addTab("🚗 Cobro de Mantenimientos Taller", crearPanelCobroTaller());
        pestañasPOS.addTab("🛒 Venta de Repuestos / Mostrador", crearPanelVentaMostrador());

        pestañasPOS.addChangeListener(e -> {
            if (pestañasPOS.getSelectedIndex() == 0) {
                cargarVehiculosPorCobrar(); // Recarga los autos del taller
            } else if (pestañasPOS.getSelectedIndex() == 1) {
                cargarInventarioMostrador(""); // Recarga el inventario de mostrador
            }
        });

        add(pestañasPOS, BorderLayout.CENTER);
    }

    private JPanel crearPanelCobroTaller() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblInfo = new JLabel("Vehículos listos para entrega pendientes de pago:");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblInfo.setForeground(new Color(71, 85, 105));

        tablaVehiculosTaller = new JTable(new DefaultTableModel(
            new Object[][]{},
            new String[]{"Placa", "Mecánico", "Detalle de Servicios", "Total a Pagar (S/)"}
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        tablaVehiculosTaller.setRowHeight(32);

        JButton btnCobrarTaller = new JButton("💳 Procesar Pago, Emitir Boleta y Sumar Puntos CRM");
        btnCobrarTaller.setBackground(new Color(16, 185, 129));
        btnCobrarTaller.setForeground(Color.WHITE);
        btnCobrarTaller.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCobrarTaller.setFocusPainted(false);
        btnCobrarTaller.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnCobrarTaller.addActionListener(e -> {
            int fila = tablaVehiculosTaller.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(this, "Seleccione un vehículo de la lista para cobrar.");
                return;
            }
            String placa = tablaVehiculosTaller.getValueAt(fila, 0).toString();
            String mecanico = tablaVehiculosTaller.getValueAt(fila, 1).toString();
            String detalleServicios = tablaVehiculosTaller.getValueAt(fila, 2).toString();
            String total = tablaVehiculosTaller.getValueAt(fila, 3).toString();

            int confirm = JOptionPane.showConfirmDialog(this, "¿Confirmar pago de S/ " + total + " para el vehículo " + placa + "?", "Caja Taller", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                dao.marcarVehiculoComoPagado(placa);

                String boletaHtml = "<html><div style='width: 280px; font-family: monospace;'>"
                        + "<h2 style='text-align: center; margin-bottom: 0;'>MOTORCORP S.A.C.</h2>"
                        + "<p style='text-align: center; font-size: 11px;'>RUC: 20601234567</p><hr>"
                        + "<b>BOLETA DE VENTA TALLER</b><br>"
                        + "<b>Placa:</b> " + placa + "<br><b>Mecánico:</b> " + mecanico + "<br><hr>"
                        + detalleServicios.replace(" | ", "<br>") + "<br><hr>"
                        + "<h3 style='text-align: right; color: #10b981;'>TOTAL: S/ " + total + "</h3>"
                        + "<p style='text-align: center; font-size: 10px;'>¡Gracias por su preferencia!</p></div></html>";

                JOptionPane.showMessageDialog(this, boletaHtml, "Comprobante Taller", JOptionPane.INFORMATION_MESSAGE);
                cargarVehiculosPorCobrar();
            }
        });

        panel.add(lblInfo, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaVehiculosTaller), BorderLayout.CENTER);
        panel.add(btnCobrarTaller, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelVentaMostrador() {
        JPanel panel = new JPanel(new BorderLayout(20, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel pnlIzq = new JPanel(new BorderLayout(0, 10));
        pnlIzq.setBackground(Color.WHITE);

        JPanel pnlBusquedaSuperior = new JPanel(new BorderLayout(5, 5));
        pnlBusquedaSuperior.setBackground(Color.WHITE);
        pnlBusquedaSuperior.add(new JLabel("🔍 Buscar Repuesto / Herramienta / Lubricante:"), BorderLayout.NORTH);
        
        txtBuscarProd = new JTextField();
        txtBuscarProd.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBuscarProd.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                cargarInventarioMostrador(txtBuscarProd.getText());
            }
        });
        pnlBusquedaSuperior.add(txtBuscarProd, BorderLayout.CENTER);

        tablaProductos = new JTable(new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "Código", "Producto", "Precio (S/)", "Stock"}
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        tablaProductos.setRowHeight(30);

        JButton btnAgregar = new JButton("➕ AGREGAR 1 UNIDAD AL CARRITO");
        btnAgregar.setBackground(new Color(59, 130, 246));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnAgregar.setFocusPainted(false);
        btnAgregar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAgregar.addActionListener(e -> agregarAlCarrito());

        pnlIzq.add(pnlBusquedaSuperior, BorderLayout.NORTH);
        pnlIzq.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        pnlIzq.add(btnAgregar, BorderLayout.SOUTH);

        JPanel pnlDer = new JPanel(new BorderLayout(0, 10));
        pnlDer.setBackground(new Color(248, 250, 252));
        pnlDer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel pnlCliente = new JPanel(new GridLayout(2, 2, 8, 8));
        pnlCliente.setBackground(new Color(248, 250, 252));
        
        txtDniCliente = new JTextField();
        txtDniCliente.addActionListener(e -> buscarClientePorDni());

        lblNombreClienteF = new JLabel("Ingrese DNI y presione Enter");
        lblNombreClienteF.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNombreClienteF.setForeground(new Color(59, 130, 246));

        pnlCliente.add(new JLabel("DNI Cliente (Obligatorio):"));
        pnlCliente.add(txtDniCliente);
        pnlCliente.add(new JLabel("Cliente Identificado:"));
        pnlCliente.add(lblNombreClienteF);

        modeloCarrito = new DefaultTableModel(new Object[][]{}, new String[]{"ID", "Producto", "Precio (S/)", "Cant", "Subtotal"});
        tablaCarrito = new JTable(modeloCarrito);
        tablaCarrito.setRowHeight(28);

        JPanel pnlCalculadora = new JPanel(new GridLayout(4, 2, 5, 8));
        pnlCalculadora.setBackground(new Color(248, 250, 252));

        lblTotalPagar = new JLabel("S/ 0.00");
        lblTotalPagar.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalPagar.setForeground(new Color(16, 185, 129));

        txtEfectivo = new JTextField("0.0");
        
        JButton btnQuitarItem = new JButton("❌ Quitar Ítem");
        btnQuitarItem.setBackground(new Color(239, 68, 68));
        btnQuitarItem.setForeground(Color.WHITE);
        btnQuitarItem.setFocusPainted(false);
        btnQuitarItem.addActionListener(e -> quitarDelCarrito());

        JButton btnCobrarMostrador = new JButton("💵 COBRAR Y EMITIR BOLETA");
        btnCobrarMostrador.setBackground(new Color(16, 185, 129));
        btnCobrarMostrador.setForeground(Color.WHITE);
        btnCobrarMostrador.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCobrarMostrador.setFocusPainted(false);
        btnCobrarMostrador.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCobrarMostrador.addActionListener(e -> finalizarVentaMostrador());

        pnlCalculadora.add(new JLabel("TOTAL A PAGAR:"));
        pnlCalculadora.add(lblTotalPagar);
        pnlCalculadora.add(new JLabel("Efectivo Recibido (S/):"));
        pnlCalculadora.add(txtEfectivo);
        pnlCalculadora.add(btnQuitarItem);
        pnlCalculadora.add(new JLabel(""));
        pnlCalculadora.add(new JLabel(""));
        pnlCalculadora.add(btnCobrarMostrador);

        pnlDer.add(pnlCliente, BorderLayout.NORTH);
        pnlDer.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        pnlDer.add(pnlCalculadora, BorderLayout.SOUTH);

        panel.add(pnlIzq, BorderLayout.CENTER);
        panel.add(pnlDer, BorderLayout.EAST);
        pnlDer.setPreferredSize(new Dimension(420, 0));

        return panel;
    }

    private void cargarVehiculosPorCobrar() {
        DefaultTableModel modelo = (DefaultTableModel) tablaVehiculosTaller.getModel();
        modelo.setRowCount(0);
        List<String[]> lista = dao.listarVehiculosPorCobrar();
        for (String[] r : lista) {
            modelo.addRow(new Object[]{r[0], r[1], r[2].replace("<br>", " | "), r[3]});
        }
    }

    private void cargarInventarioMostrador(String filtro) {
        DefaultTableModel modelo = (DefaultTableModel) tablaProductos.getModel();
        modelo.setRowCount(0);
        
        List<modelo.Producto> lista = invDao.listarProductos();
        for (modelo.Producto p : lista) {
            if (filtro.isEmpty() || p.getNombre().toLowerCase().contains(filtro.toLowerCase()) || p.getCodigo().toLowerCase().contains(filtro.toLowerCase())) {
                modelo.addRow(new Object[]{p.getId(), p.getCodigo(), p.getNombre(), p.getPrecioVenta(), p.getStock()});
            }
        }
    }

    private void buscarClientePorDni() {
        String dni = txtDniCliente.getText().trim();
        if (dni.isEmpty()) return;

        String nombreCliente = dao.obtenerNombreClientePorDni(dni);
        if (nombreCliente != null) {
            lblNombreClienteF.setText("✅ " + nombreCliente);
        } else {
            lblNombreClienteF.setText("⚠️ Cliente no registrado en base de datos");
        }
    }

    private void agregarAlCarrito() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla izquierda primero.");
            return;
        }

        String id = tablaProductos.getValueAt(fila, 0).toString();
        String nombre = tablaProductos.getValueAt(fila, 2).toString();
        double precio = Double.parseDouble(tablaProductos.getValueAt(fila, 3).toString());
        int stockDisp = Integer.parseInt(tablaProductos.getValueAt(fila, 4).toString());

        boolean encontrado = false;
        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
            String idActual = modeloCarrito.getValueAt(i, 0).toString();
            if (idActual.equals(id)) {
                int cantActual = Integer.parseInt(modeloCarrito.getValueAt(i, 3).toString());
                if (cantActual + 1 > stockDisp) {
                    JOptionPane.showMessageDialog(this, "Stock insuficiente. Stock máximo: " + stockDisp);
                    return;
                }
                int nuevaCant = cantActual + 1;
                double nuevoSubtotal = nuevaCant * precio;
                
                modeloCarrito.setValueAt(nuevaCant, i, 3);
                modeloCarrito.setValueAt(nuevoSubtotal, i, 4);
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            if (stockDisp < 1) {
                JOptionPane.showMessageDialog(this, "Producto sin stock disponible.");
                return;
            }
            modeloCarrito.addRow(new Object[]{id, nombre, precio, 1, precio});
        }

        recalcularTotalCarrito();
    }

    private void quitarDelCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila != -1) {
            modeloCarrito.removeRow(fila);
            recalcularTotalCarrito();
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un ítem del carrito para quitar.");
        }
    }

    private void recalcularTotalCarrito() {
        double total = 0.0;
        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
            total += Double.parseDouble(modeloCarrito.getValueAt(i, 4).toString());
        }
        lblTotalPagar.setText(String.format("S/ %,.2f", total));
    }

    private void finalizarVentaMostrador() {
        if (modeloCarrito.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "El carrito de compras está vacío.");
            return;
        }

        String dni = txtDniCliente.getText().trim();
        if (dni.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por control CRM, es obligatorio ingresar el DNI del cliente antes de cobrar.", "DNI Requerido", JOptionPane.WARNING_MESSAGE);
            txtDniCliente.requestFocus();
            return;
        }

        String nombreCli = dao.obtenerNombreClientePorDni(dni);
        if (nombreCli == null) {
            JOptionPane.showMessageDialog(this, "El DNI ingresado no existe en el módulo de Clientes. Regístrelo primero.", "Cliente No Encontrado", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double total = 0.0;
            StringBuilder detalle = new StringBuilder();
            for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
                String nom = modeloCarrito.getValueAt(i, 1).toString();
                double sub = Double.parseDouble(modeloCarrito.getValueAt(i, 4).toString());
                int cant = Integer.parseInt(modeloCarrito.getValueAt(i, 3).toString());
                int idProd = Integer.parseInt(modeloCarrito.getValueAt(i, 0).toString());

                total += sub;
                detalle.append("📦 ").append(nom).append(" (x").append(cant).append(") - S/").append(sub).append("<br>");
                invDao.actualizarStock(idProd, -cant);
            }

            double efectivo = Double.parseDouble(txtEfectivo.getText());
            if (efectivo < total) {
                JOptionPane.showMessageDialog(this, "El efectivo recibido es menor al total a pagar.", "Fondos Insuficientes", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double vuelto = efectivo - total;

            dao.registrarVentaMostrador(dni, total, detalle.toString());

            JOptionPane.showMessageDialog(this, "<html><h3>¡Venta Registrada Exitosamente!</h3>"
                    + "<p><b>Cliente:</b> " + nombreCli + "<br><b>Total Cobrado:</b> S/ " + total + "<br>"
                    + "<font color='#10b981'><b>Vuelto:</b> S/ " + String.format("%.2f", vuelto) + "</font><br>"
                    + "<br><i>¡Compra sumada al historial CRM del cliente!</i></p></html>");

            modeloCarrito.setRowCount(0);
            lblTotalPagar.setText("S/ 0.00");
            txtEfectivo.setText("0.0");
            txtDniCliente.setText("");
            lblNombreClienteF.setText("Ingrese DNI y presione Enter");
            cargarInventarioMostrador("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Verifique que el monto en efectivo sea correcto.");
        }
    }
}