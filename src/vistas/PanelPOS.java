package vistas;

import dao.ClienteDAO;
import dao.InventarioDAO;
import dao.POSDAO;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import modelo.ResumenCliente;

public class PanelPOS extends JPanel {

    private static final Color AZUL = new Color(59, 130, 246);
    private static final Color VERDE = new Color(16, 185, 129);
    private static final Color ROJO = new Color(220, 38, 38);

    private JTabbedPane pestañasPOS;

    private JTable tablaProductos, tablaCarrito;
    private JTextField txtBuscarProd, txtEfectivo, txtDniCliente;
    private JLabel lblNombreClienteF;
    private JLabel lblSubtotal;
    private JLabel lblDescuento;
    private JLabel lblTotalPagar;
    private DefaultTableModel modeloCarrito;

    private JTable tablaVehiculosTaller;

    private POSDAO dao;
    private InventarioDAO invDao;
    private ClienteDAO clienteDao;

    private ResumenCliente resumenCliente;

    public PanelPOS() {
        dao = new POSDAO();
        invDao = new InventarioDAO();
        clienteDao = new ClienteDAO();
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

        pestañasPOS.addTab("Cobro de Mantenimientos Taller", crearPanelCobroTaller());
        pestañasPOS.addTab("Venta de Repuestos / Mostrador", crearPanelVentaMostrador());

        pestañasPOS.addChangeListener(e -> {
            if (pestañasPOS.getSelectedIndex() == 0) {
                cargarVehiculosPorCobrar(); // Recarga los autos del taller
            } else if (pestañasPOS.getSelectedIndex() == 1) {
                cargarInventarioMostrador(""); // Recarga el inventario de mostrador
            }
        });

        add(pestañasPOS, BorderLayout.CENTER);
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static double descuentoPara(ResumenCliente r, double subtotal) {
        if (r != null && r.tieneDescuento()) {
            return redondear(subtotal * ResumenCliente.PORCENTAJE_DESCUENTO / 100.0);
        }
        return 0.0;
    }

    private ResumenCliente resumenDe(String dni) {
        if (dni == null || dni.isEmpty()) {
            return ResumenCliente.vacio();
        }
        return clienteDao.obtenerResumenes().getOrDefault(dni, ResumenCliente.vacio());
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
            new String[]{"Placa", "Mecánico", "Detalle de Servicios", "Total a Pagar (S/)", "DNI Cliente"}
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        });
        tablaVehiculosTaller.setRowHeight(32);
        tablaVehiculosTaller.getColumnModel().getColumn(0).setPreferredWidth(90);
        tablaVehiculosTaller.getColumnModel().getColumn(1).setPreferredWidth(130);
        tablaVehiculosTaller.getColumnModel().getColumn(2).setPreferredWidth(420);
        tablaVehiculosTaller.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaVehiculosTaller.getColumnModel().getColumn(4).setPreferredWidth(100);

        JButton btnCobrarTaller = new JButton("Procesar Pago, Emitir Boleta y Sumar Puntos CRM");
        btnCobrarTaller.setBackground(VERDE);
        btnCobrarTaller.setForeground(Color.WHITE);
        btnCobrarTaller.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCobrarTaller.setFocusPainted(false);
        btnCobrarTaller.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCobrarTaller.addActionListener(e -> cobrarVehiculoTaller());

        panel.add(lblInfo, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaVehiculosTaller), BorderLayout.CENTER);
        panel.add(btnCobrarTaller, BorderLayout.SOUTH);

        return panel;
    }

    private void cobrarVehiculoTaller() {
        int fila = tablaVehiculosTaller.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un vehículo de la lista para cobrar.");
            return;
        }
        String placa = tablaVehiculosTaller.getValueAt(fila, 0).toString();
        String mecanico = tablaVehiculosTaller.getValueAt(fila, 1).toString();
        String detalleServicios = tablaVehiculosTaller.getValueAt(fila, 2).toString();
        String dni = tablaVehiculosTaller.getValueAt(fila, 4).toString();

        double subtotal;
        try {
            subtotal = Double.parseDouble(tablaVehiculosTaller.getValueAt(fila, 3).toString());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El monto del vehículo no es válido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ResumenCliente rc = resumenDe(dni);
        double descuento = descuentoPara(rc, subtotal);
        double total = redondear(subtotal - descuento);

        String resumen = "<html>¿Confirmar el cobro del vehículo <b>" + placa + "</b>?<br><br>"
                + "Subtotal: S/ " + String.format("%,.2f", subtotal) + "<br>"
                + (descuento > 0
                        ? "Descuento cliente frecuente (" + ResumenCliente.PORCENTAJE_DESCUENTO + "%): - S/ " + String.format("%,.2f", descuento) + "<br>"
                        : "")
                + "<b>Total a cobrar: S/ " + String.format("%,.2f", total) + "</b></html>";

        int confirm = JOptionPane.showConfirmDialog(this, resumen, "Caja Taller", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String nota = descuento > 0
                ? "<br>Descuento cliente frecuente " + ResumenCliente.PORCENTAJE_DESCUENTO
                  + "% (-S/" + String.format("%.2f", descuento) + ")"
                : "";

        if (!dao.cobrarVehiculoTaller(placa, total, nota)) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo registrar el pago. Es posible que el vehículo ya haya sido cobrado o que haya un problema con la base de datos.",
                    "Pago no registrado", JOptionPane.ERROR_MESSAGE);
            cargarVehiculosPorCobrar();
            return;
        }

        String boletaHtml = "<html><div style='width: 280px; font-family: monospace;'>"
                + "<h2 style='text-align: center; margin-bottom: 0;'>MOTORCORP S.A.C.</h2>"
                + "<p style='text-align: center; font-size: 11px;'>RUC: 20601234567</p><hr>"
                + "<b>BOLETA DE VENTA TALLER</b><br>"
                + "<b>Placa:</b> " + placa + "<br><b>Mecánico:</b> " + mecanico + "<br><hr>"
                + detalleServicios.replace(" | ", "<br>") + "<br><hr>"
                + "Subtotal: S/ " + String.format("%,.2f", subtotal) + "<br>"
                + (descuento > 0
                        ? "Descuento " + ResumenCliente.PORCENTAJE_DESCUENTO + "%: - S/ " + String.format("%,.2f", descuento) + "<br>"
                        : "")
                + "<h3 style='text-align: right; color: #10b981;'>TOTAL: S/ " + String.format("%,.2f", total) + "</h3>"
                + "<p style='text-align: center; font-size: 10px;'>¡Gracias por su preferencia!</p></div></html>";

        JOptionPane.showMessageDialog(this, boletaHtml, "Comprobante Taller", JOptionPane.INFORMATION_MESSAGE);
        cargarVehiculosPorCobrar();
    }

    private JPanel crearPanelVentaMostrador() {
        JPanel panel = new JPanel(new BorderLayout(20, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel pnlIzq = new JPanel(new BorderLayout(0, 10));
        pnlIzq.setBackground(Color.WHITE);

        JPanel pnlBusquedaSuperior = new JPanel(new BorderLayout(5, 5));
        pnlBusquedaSuperior.setBackground(Color.WHITE);
        pnlBusquedaSuperior.add(new JLabel("Buscar Repuesto / Herramienta / Lubricante:"), BorderLayout.NORTH);
        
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

        JButton btnAgregar = new JButton("+ AGREGAR 1 UNIDAD AL CARRITO");
        btnAgregar.setBackground(AZUL);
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
        // Si se cambia el DNI, el cliente identificado (y su descuento) deja de valer
        txtDniCliente.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { resetearCliente(); }
            @Override public void removeUpdate(DocumentEvent e) { resetearCliente(); }
            @Override public void changedUpdate(DocumentEvent e) { resetearCliente(); }
        });

        lblNombreClienteF = new JLabel("Ingrese DNI y presione Enter");
        lblNombreClienteF.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNombreClienteF.setForeground(AZUL);

        pnlCliente.add(new JLabel("DNI Cliente (Obligatorio):"));
        pnlCliente.add(txtDniCliente);
        pnlCliente.add(new JLabel("Cliente Identificado:"));
        pnlCliente.add(lblNombreClienteF);

        modeloCarrito = new DefaultTableModel(new Object[][]{}, new String[]{"ID", "Producto", "Precio (S/)", "Cant", "Subtotal"});
        tablaCarrito = new JTable(modeloCarrito);
        tablaCarrito.setRowHeight(28);
        tablaCarrito.getColumnModel().getColumn(0).setPreferredWidth(35);
        tablaCarrito.getColumnModel().getColumn(1).setPreferredWidth(170);
        tablaCarrito.getColumnModel().getColumn(2).setPreferredWidth(70);
        tablaCarrito.getColumnModel().getColumn(3).setPreferredWidth(40);
        tablaCarrito.getColumnModel().getColumn(4).setPreferredWidth(75);

        JPanel pnlCalculadora = new JPanel(new GridLayout(5, 2, 5, 8));
        pnlCalculadora.setBackground(new Color(248, 250, 252));

        lblSubtotal = new JLabel("S/ 0.00");
        lblSubtotal.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        lblDescuento = new JLabel("S/ 0.00");
        lblDescuento.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblDescuento.setForeground(new Color(100, 116, 139));

        lblTotalPagar = new JLabel("S/ 0.00");
        lblTotalPagar.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalPagar.setForeground(VERDE);

        txtEfectivo = new JTextField("0.0");
        
        JButton btnQuitarItem = new JButton("Quitar Ítem");
        btnQuitarItem.setBackground(new Color(239, 68, 68));
        btnQuitarItem.setForeground(Color.WHITE);
        btnQuitarItem.setFocusPainted(false);
        btnQuitarItem.addActionListener(e -> quitarDelCarrito());

        JButton btnCobrarMostrador = new JButton("COBRAR VENTA");
        btnCobrarMostrador.setBackground(VERDE);
        btnCobrarMostrador.setForeground(Color.WHITE);
        btnCobrarMostrador.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCobrarMostrador.setFocusPainted(false);
        btnCobrarMostrador.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCobrarMostrador.addActionListener(e -> finalizarVentaMostrador());

        pnlCalculadora.add(new JLabel("Subtotal:"));
        pnlCalculadora.add(lblSubtotal);
        pnlCalculadora.add(new JLabel("Descuento cliente frecuente:"));
        pnlCalculadora.add(lblDescuento);
        pnlCalculadora.add(new JLabel("TOTAL A PAGAR:"));
        pnlCalculadora.add(lblTotalPagar);
        pnlCalculadora.add(new JLabel("Efectivo Recibido (S/):"));
        pnlCalculadora.add(txtEfectivo);
        pnlCalculadora.add(btnQuitarItem);
        pnlCalculadora.add(btnCobrarMostrador);

        pnlDer.add(pnlCliente, BorderLayout.NORTH);
        pnlDer.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        pnlDer.add(pnlCalculadora, BorderLayout.SOUTH);

        panel.add(pnlIzq, BorderLayout.CENTER);
        panel.add(pnlDer, BorderLayout.EAST);
        pnlDer.setPreferredSize(new Dimension(440, 0));

        return panel;
    }

    private void cargarVehiculosPorCobrar() {
        DefaultTableModel modelo = (DefaultTableModel) tablaVehiculosTaller.getModel();
        modelo.setRowCount(0);
        List<String[]> lista = dao.listarVehiculosPorCobrar();
        for (String[] r : lista) {
            modelo.addRow(new Object[]{r[0], r[1], r[2].replace("<br>", " | "), r[3], r[4]});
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
            resumenCliente = resumenDe(dni);
            lblNombreClienteF.setText(nombreCliente);
            lblNombreClienteF.setForeground(VERDE);
        } else {
            resumenCliente = null;
            lblNombreClienteF.setText("Cliente no registrado");
            lblNombreClienteF.setForeground(ROJO);
        }
        recalcularTotalCarrito();
    }

    private void resetearCliente() {
        resumenCliente = null;
        if (lblNombreClienteF != null) {
            lblNombreClienteF.setText("Ingrese DNI y presione Enter");
            lblNombreClienteF.setForeground(AZUL);
            recalcularTotalCarrito();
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

    private double subtotalCarrito() {
        double total = 0.0;
        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
            total += Double.parseDouble(modeloCarrito.getValueAt(i, 4).toString());
        }
        return redondear(total);
    }

    private void recalcularTotalCarrito() {
        double subtotal = subtotalCarrito();
        double descuento = descuentoPara(resumenCliente, subtotal);

        lblSubtotal.setText(String.format("S/ %,.2f", subtotal));
        if (descuento > 0) {
            lblDescuento.setText(String.format("- S/ %,.2f  (%d%%)", descuento, ResumenCliente.PORCENTAJE_DESCUENTO));
            lblDescuento.setForeground(new Color(4, 120, 87));
        } else {
            lblDescuento.setText("S/ 0.00");
            lblDescuento.setForeground(new Color(100, 116, 139));
        }
        lblTotalPagar.setText(String.format("S/ %,.2f", redondear(subtotal - descuento)));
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

        double efectivo;
        try {
            efectivo = Double.parseDouble(txtEfectivo.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Verifique que el monto en efectivo sea correcto.");
            return;
        }

        resumenCliente = resumenDe(dni);
        recalcularTotalCarrito();

        double subtotal = subtotalCarrito();
        double descuento = descuentoPara(resumenCliente, subtotal);
        double total = redondear(subtotal - descuento);

        if (efectivo < total) {
            JOptionPane.showMessageDialog(this, "El efectivo recibido es menor al total a pagar (S/ " + String.format("%,.2f", total) + ").", "Fondos Insuficientes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder detalle = new StringBuilder();
        List<POSDAO.ItemVenta> items = new ArrayList<>();
        for (int i = 0; i < modeloCarrito.getRowCount(); i++) {
            int idProd = Integer.parseInt(modeloCarrito.getValueAt(i, 0).toString());
            String nom = modeloCarrito.getValueAt(i, 1).toString();
            int cant = Integer.parseInt(modeloCarrito.getValueAt(i, 3).toString());
            double sub = Double.parseDouble(modeloCarrito.getValueAt(i, 4).toString());

            items.add(new POSDAO.ItemVenta(idProd, cant, nom));
            detalle.append(nom).append(" (x").append(cant).append(") - S/").append(sub).append("<br>");
        }
        if (descuento > 0) {
            detalle.append("Descuento cliente frecuente ").append(ResumenCliente.PORCENTAJE_DESCUENTO)
                    .append("% (-S/").append(String.format("%.2f", descuento)).append(")<br>");
        }

        String error = dao.procesarVentaMostrador(dni, total, detalle.toString(), items);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Venta no registrada", JOptionPane.ERROR_MESSAGE);
            cargarInventarioMostrador(txtBuscarProd.getText());
            return;
        }

        double vuelto = efectivo - total;
        JOptionPane.showMessageDialog(this, "<html><h3>¡Venta Registrada Exitosamente!</h3>"
                + "<p><b>Cliente:</b> " + nombreCli + "<br>"
                + "<b>Subtotal:</b> S/ " + String.format("%,.2f", subtotal) + "<br>"
                + (descuento > 0
                        ? "<font color='#047857'><b>Descuento " + ResumenCliente.PORCENTAJE_DESCUENTO + "%:</b> - S/ " + String.format("%,.2f", descuento) + "</font><br>"
                        : "")
                + "<b>Total Cobrado:</b> S/ " + String.format("%,.2f", total) + "<br>"
                + "<font color='#10b981'><b>Vuelto:</b> S/ " + String.format("%.2f", vuelto) + "</font><br>"
                + "<br><i>Compra sumada al historial CRM del cliente.</i></p></html>");

        modeloCarrito.setRowCount(0);
        txtEfectivo.setText("0.0");
        txtDniCliente.setText("");
        recalcularTotalCarrito();
        cargarInventarioMostrador("");
    }
}