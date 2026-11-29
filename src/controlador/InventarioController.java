/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
import dao.InventarioDAO;
import modelo.Producto;
import vistas.PanelInventario;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.JComboBox;

public class InventarioController implements ActionListener {

    private PanelInventario vista;
    private InventarioDAO dao;

    public InventarioController(PanelInventario vista, InventarioDAO dao) {
        this.vista = vista;
        this.dao = dao;

        this.vista.getBtnNuevo().addActionListener(this);
        this.vista.getBtnEditar().addActionListener(this);
        this.vista.getBtnEliminar().addActionListener(this);
        this.vista.getBtnAjusteStock().addActionListener(this);

        this.vista.getTxtBuscar().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filtrarTabla();
            }
        });

        this.vista.getCbFiltroCategoria().addActionListener(e -> filtrarTabla());

        listarInventario();
    }

    private void listarInventario() {
        DefaultTableModel modelo = (DefaultTableModel) vista.getTablaInventario().getModel();
        modelo.setRowCount(0);
        List<Producto> lista = dao.listarProductos();

        for (Producto p : lista) {
            String stockVisual = p.getStock() <= p.getStockMinimo()
                    ? "<html><font color='#dc2626'><b>" + p.getStock() + " (Alerta)</b></font></html>"
                    : String.valueOf(p.getStock());

            modelo.addRow(new Object[]{
                p.getId(), p.getCodigo(), p.getNombre(), p.getCategoria(), stockVisual, p.getPrecioVenta()
            });
        }
    }

    private void filtrarTabla() {
        String texto = vista.getTxtBuscar().getText();
        String categoria = vista.getCbFiltroCategoria().getSelectedItem().toString();

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>((DefaultTableModel) vista.getTablaInventario().getModel());
        vista.getTablaInventario().setRowSorter(sorter);

        RowFilter<DefaultTableModel, Object> filtroTexto = RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(texto), 1, 2);

        if (categoria.equals("Todas las Categorías")) {
            sorter.setRowFilter(filtroTexto);
        } else {
            RowFilter<DefaultTableModel, Object> filtroCat = RowFilter.regexFilter(categoria, 3);
            List<RowFilter<DefaultTableModel, Object>> filtros = java.util.Arrays.asList(filtroTexto, filtroCat);
            sorter.setRowFilter(RowFilter.andFilter(filtros));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnNuevo()) {
            mostrarFormulario(null);
        } else if (e.getSource() == vista.getBtnEditar()) {
            int fila = vista.getTablaInventario().getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(vista, "Seleccione un producto de la tabla.");
                return;
            }
            int id = Integer.parseInt(vista.getTablaInventario().getModel().getValueAt(fila, 0).toString());

            Producto p = dao.listarProductos().stream().filter(x -> x.getId() == id).findFirst().orElse(null);
            mostrarFormulario(p);
        } else if (e.getSource() == vista.getBtnEliminar()) {
            int fila = vista.getTablaInventario().getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(vista, "Seleccione un producto.");
                return;
            }
            int id = Integer.parseInt(vista.getTablaInventario().getModel().getValueAt(fila, 0).toString());

            if (JOptionPane.showConfirmDialog(vista, "¿Eliminar este producto permanentemente?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.eliminarProducto(id);
                listarInventario();
            }
        } else if (e.getSource() == vista.getBtnAjusteStock()) {
            ajustarStock();
        }
    }

    private void mostrarFormulario(Producto p) {
        javax.swing.JTextField txtCodigo = new javax.swing.JTextField(p != null ? p.getCodigo() : "");
        javax.swing.JTextField txtNombre = new javax.swing.JTextField(p != null ? p.getNombre() : "");
        JComboBox<String> cbCategoria = new JComboBox<>(new String[]{"Repuestos", "Lubricantes", "Accesorios", "Herramientas"});
        if (p != null) {
            cbCategoria.setSelectedItem(p.getCategoria());
        }

        javax.swing.JSpinner spnStock = new javax.swing.JSpinner(new javax.swing.SpinnerNumberModel(p != null ? p.getStock() : 0, 0, 10000, 1));
        javax.swing.JSpinner spnMin = new javax.swing.JSpinner(new javax.swing.SpinnerNumberModel(p != null ? p.getStockMinimo() : 5, 1, 1000, 1));
        javax.swing.JTextField txtCompra = new javax.swing.JTextField(p != null ? String.valueOf(p.getPrecioCompra()) : "0.0");
        javax.swing.JTextField txtVenta = new javax.swing.JTextField(p != null ? String.valueOf(p.getPrecioVenta()) : "0.0");

        Object[] msg = {
            "Código (SKU):", txtCodigo,
            "Nombre del Producto:", txtNombre,
            "Categoría:", cbCategoria,
            "Stock Inicial:", spnStock,
            "Stock Mínimo (Lanza Alerta):", spnMin,
            "Precio de Compra (S/):", txtCompra,
            "Precio de Venta (S/):", txtVenta
        };

        int opcion = JOptionPane.showConfirmDialog(vista, msg, p == null ? "Registrar Nuevo Producto" : "Editar Producto", JOptionPane.OK_CANCEL_OPTION);

        if (opcion == JOptionPane.OK_OPTION) {
            try {
                if (txtCodigo.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(vista, "El código y el nombre no pueden estar vacíos.", "Atención", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                double precioCompra = Double.parseDouble(txtCompra.getText());
                double precioVenta = Double.parseDouble(txtVenta.getText());
                if (precioCompra < 0 || precioVenta < 0) {
                    JOptionPane.showMessageDialog(vista, "Los precios no pueden ser negativos.", "Atención", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Producto prod = new Producto(
                        p == null ? 0 : p.getId(),
                        txtCodigo.getText(),
                        txtNombre.getText(),
                        cbCategoria.getSelectedItem().toString(),
                        (int) spnStock.getValue(),
                        (int) spnMin.getValue(),
                        Double.parseDouble(txtCompra.getText()),
                        Double.parseDouble(txtVenta.getText()),
                        "Genérico"
                );

                boolean exito;
                if (p == null) {
                    exito = dao.registrarProducto(prod);
                } else {
                    exito = dao.actualizarProducto(prod);
                }

                if (exito) {
                    JOptionPane.showMessageDialog(vista, "¡Operación realizada con éxito!");
                    listarInventario();
                } else {
                    JOptionPane.showMessageDialog(vista, "Error al guardar en la base de datos. Revisa la consola.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(vista, "Error: Verifique que los precios sean números válidos (use punto para decimales).", "Formato Inválido", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void ajustarStock() {
        int fila = vista.getTablaInventario().getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione un producto para ajustar su stock.");
            return;
        }
        int id = Integer.parseInt(vista.getTablaInventario().getModel().getValueAt(fila, 0).toString());
        String nombre = vista.getTablaInventario().getModel().getValueAt(fila, 2).toString();

        javax.swing.JSpinner spnCant = new javax.swing.JSpinner(new javax.swing.SpinnerNumberModel(1, -1000, 1000, 1));
        Object[] msg = {
            "Ajustando stock para: " + nombre,
            "<html><i>Use números positivos para <b>Ingresar</b> mercancía.</i><br><i>Use números negativos para <b>Retirar</b> mercancía.</i></html>",
            spnCant
        };

        if (JOptionPane.showConfirmDialog(vista, msg, "Ajuste Rápido de Stock", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            boolean ok = dao.actualizarStock(id, (int) spnCant.getValue());
            if (!ok) {
                JOptionPane.showMessageDialog(vista, "Stock insuficiente: no puede quedar en negativo.");
            }
            listarInventario();
        }
    }
}
