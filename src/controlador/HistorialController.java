/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
import dao.HistorialDAO;
import dao.POSDAO;
import modelo.Mecanico;
import modelo.Servicio;
import modelo.Vehiculo;
import vistas.PanelHistorial;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.JTable;

public class HistorialController implements ActionListener {

    private PanelHistorial vista;
    private HistorialDAO dao;

    public HistorialController(PanelHistorial vista, HistorialDAO dao) {
        this.vista = vista;
        this.dao = dao;

        this.vista.getBtnCompletarServicio().addActionListener(this);
        this.vista.getBtnGestionarCatalogo().addActionListener(this);
        this.vista.getBtnVerCompletados().addActionListener(this);
        this.vista.getCbEstado().addActionListener(e -> adaptarInterfazPorEstado());

        this.vista.getChkUsarRepuesto().addActionListener(e -> {
            boolean seleccionado = vista.getChkUsarRepuesto().isSelected();
            vista.getScrollRepuestos().setVisible(seleccionado);
            vista.revalidate();
            vista.repaint();
        });

        this.vista.getTablaVehiculosTaller().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                manejarClicTablaIzquierda();
            }
        });

        this.vista.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (vista.getBtnVerCompletados().isSelected()) {
                    vista.getBtnVerCompletados().setSelected(false);
                    vista.getBtnVerCompletados().setText("Ver Terminados Hoy");
                    vista.getBtnVerCompletados().setBackground(new java.awt.Color(241, 245, 249));
                }
                cargarVehiculosEnTaller();
            }
        });

        this.vista.getTxtBuscarProducto().addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                filtrarProductos();
            }
        });

        cargarMecanicos();
        cargarCatalogosSeparados();
        cargarVehiculosEnTaller();
        adaptarInterfazPorEstado();
    }

    private void manejarClicTablaIzquierda() {
        int fila = vista.getTablaVehiculosTaller().getSelectedRow();
        if (fila == -1) {
            return;
        }

        if (vista.getBtnVerCompletados().isSelected()) {
            mostrarTicketCompletado(fila);
        } else {
            cargarDatosVehiculoSeleccionado(fila);
        }
    }

    private void mostrarTicketCompletado(int fila) {
        String placa = vista.getTablaVehiculosTaller().getValueAt(fila, 0).toString();
        List<String[]> completados = dao.listarCompletadosHoy();

        for (String[] c : completados) {
            if (c[0].equals(placa)) {
                String dni = (c[6] != null && !c[6].isEmpty()) ? c[6] : "No registrado";
                String html = "<html><h2 style='color:#0f172a;'>Ticket de Servicio Finalizado</h2>"
                        + "<b>Placa:</b> " + c[0] + "&nbsp;&nbsp;|&nbsp;&nbsp;<b>DNI Cliente:</b> " + dni + "<br>"
                        + "<b>Mecánico:</b> " + c[1] + "&nbsp;&nbsp;|&nbsp;&nbsp;<b>Hora de Salida:</b> " + c[5] + "<br><hr>"
                        + "<b style='color:#3b82f6;'>Motivo de Ingreso / Observaciones:</b><br>" + c[2] + "<br><hr>"
                        + "<b style='color:#10b981;'>Servicios y Repuestos Utilizados:</b><br>" + c[3] + "<hr>"
                        + "<h3 style='color:#dc2626;'><b>TOTAL FACTURADO: S/ " + c[4] + "</b></h3></html>";

                JOptionPane.showMessageDialog(vista, html, "Detalle del Trabajo", JOptionPane.INFORMATION_MESSAGE);
                vista.getTablaVehiculosTaller().clearSelection();
                break;
            }
        }
    }

    private void cargarVehiculosEnTaller() {
        DefaultTableModel modelo = (DefaultTableModel) vista.getTablaVehiculosTaller().getModel();
        modelo.setRowCount(0);
        List<Vehiculo> lista = dao.listarVehiculosTaller();

        for (Vehiculo v : lista) {
            if (v.getEstado().equals("Completado")) {
                continue;
            }

            String bolita = v.getEstado().equals("En Taller") ? "<html><font color='#dc2626'>●</font> En Taller</html>"
                    : (v.getEstado().equals("En Pruebas") ? "<html><font color='#f59e0b'>●</font> En Pruebas</html>"
                    : "<html><font color='#10b981'>●</font> Listo</html>");

            modelo.addRow(new Object[]{v.getPlaca(), v.getMarca() != null ? v.getMarca() : "Sin Asignar", bolita, v.getMotivoIngreso()});
        }
    }

    private void cargarVehiculosCompletados() {
        DefaultTableModel modelo = (DefaultTableModel) vista.getTablaVehiculosTaller().getModel();
        modelo.setRowCount(0);
        List<String[]> lista = dao.listarCompletadosHoy();
        
        for (String[] c : lista) {
            modelo.addRow(new Object[]{ c[0], c[1], "<html><font color='#3b82f6'>✔</font> Terminado</html>", c[2] });
        }
    }

    private void cargarDatosVehiculoSeleccionado(int fila) {
        DefaultTableModel modelo = (DefaultTableModel) vista.getTablaVehiculosTaller().getModel();
        String estadoBolita = modelo.getValueAt(fila, 2).toString();
        String mecanico = modelo.getValueAt(fila, 1).toString();

        String estadoReal = estadoBolita.contains("Pruebas") ? "En Pruebas" : (estadoBolita.contains("Listo") ? "Listo para Entrega" : "En Taller");

        vista.getCbEstado().setSelectedItem(estadoReal);

        if (mecanico.equals("Sin Asignar") || mecanico.isEmpty()) {
            vista.getCbMecanico().setSelectedItem("-- Seleccione Mecánico --");
        } else {
            vista.getCbMecanico().setSelectedItem(mecanico);
        }

        if (modelo.getColumnCount() > 3 && modelo.getValueAt(fila, 3) != null) {
            vista.getTxaDiagnostico().setText(modelo.getValueAt(fila, 3).toString());
        }
    }

    private void adaptarInterfazPorEstado() {
        if (vista.getCbEstado().getSelectedItem() == null) {
            return;
        }
        boolean esListo = vista.getCbEstado().getSelectedItem().toString().equals("Listo para Entrega");

        vista.getPnlFacturacion().setVisible(esListo);

        vista.getBtnCompletarServicio().setText(esListo ? "Cerrar Orden y Facturar" : "Guardar Avance / Observaciones");
        vista.getBtnCompletarServicio().setBackground(esListo ? new java.awt.Color(16, 185, 129) : new java.awt.Color(59, 130, 246));

        vista.revalidate();
        vista.repaint();
    }

    private void cargarMecanicos() {
        vista.getCbMecanico().removeAllItems();
        vista.getCbMecanico().addItem("-- Seleccione Mecánico --");
        for (Mecanico m : dao.listarMecanicos()) {
            vista.getCbMecanico().addItem(m.getNombres());
        }
    }

    private void cargarCatalogosSeparados() {
        DefaultTableModel modServ = (DefaultTableModel) vista.getTablaServicios().getModel();
        DefaultTableModel modRep = (DefaultTableModel) vista.getTablaRepuestos().getModel();
        modServ.setRowCount(0);
        modRep.setRowCount(0);

        for (Servicio s : dao.listarServicios()) {
            if (s.getTipo().equalsIgnoreCase("Servicio")) {
                modServ.addRow(new Object[]{false, s.getDescripcion(), s.getCosto(), s.getId()});
            }
        }

        List<String[]> repuestosInv = dao.listarRepuestosInventario();
        for (String[] r : repuestosInv) {
            modRep.addRow(new Object[]{false, r[1], Double.parseDouble(r[2]), Integer.parseInt(r[0])});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnCompletarServicio()) {
            guardarAvanceOCompletar();
        } else if (e.getSource() == vista.getBtnGestionarCatalogo()) {
            gestionarCatalogo();
        } else if (e.getSource() == vista.getBtnVerCompletados()) {
            if (vista.getBtnVerCompletados().isSelected()) {
                vista.getBtnVerCompletados().setText("Volver al Taller");
                vista.getBtnVerCompletados().setBackground(new java.awt.Color(219, 234, 254));
                cargarVehiculosCompletados();
            } else {
                vista.getBtnVerCompletados().setText("Ver Terminados Hoy");
                vista.getBtnVerCompletados().setBackground(new java.awt.Color(241, 245, 249));
                cargarVehiculosEnTaller();
            }
        }
    }

    private void gestionarCatalogo() {
        String[] opciones = {"Agregar Servicio", "Editar Seleccionado", "Eliminar Seleccionado", "Cancelar"};
        int seleccion = JOptionPane.showOptionDialog(vista, "¿Qué desea hacer con el catálogo de servicios?", "Administrar Servicios", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

        if (seleccion == 0) {
            javax.swing.JTextField txtDesc = new javax.swing.JTextField();
            javax.swing.JTextField txtCosto = new javax.swing.JTextField();
            Object[] form = {"Descripción del Servicio:", txtDesc, "Costo (S/):", txtCosto};

            if (JOptionPane.showConfirmDialog(vista, form, "Agregar Servicio", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    dao.registrarServicio(new Servicio(0, "Servicio", txtDesc.getText(), Double.parseDouble(txtCosto.getText())));
                    cargarCatalogosSeparados();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(vista, "Costo inválido.");
                }
            }
            return;
        }

        if (seleccion == 1 || seleccion == 2) {
            int fila = vista.getTablaServicios().getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(vista, "Para Editar o Eliminar, primero haga clic en un servicio de la tabla.");
                return;
            }

            int id = Integer.parseInt(vista.getTablaServicios().getValueAt(fila, 3).toString());
            String desc = vista.getTablaServicios().getValueAt(fila, 1).toString();
            String costo = vista.getTablaServicios().getValueAt(fila, 2).toString();

            if (seleccion == 1) {
                javax.swing.JTextField txtDesc = new javax.swing.JTextField(desc);
                javax.swing.JTextField txtCosto = new javax.swing.JTextField(costo);
                Object[] form = {"Descripción:", txtDesc, "Costo (S/):", txtCosto};
                if (JOptionPane.showConfirmDialog(vista, form, "Editar Servicio", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    try {
                        dao.actualizarServicio(new Servicio(id, "Servicio", txtDesc.getText(), Double.parseDouble(txtCosto.getText())));
                        cargarCatalogosSeparados();
                    } catch (Exception ex) {}
                }
            } else {
                if (JOptionPane.showConfirmDialog(vista, "¿Eliminar este servicio?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dao.eliminarServicio(id);
                    cargarCatalogosSeparados();
                }
            }
            vista.getTablaServicios().clearSelection();
        }
    }

    private void guardarAvanceOCompletar() {
        int filaSel = vista.getTablaVehiculosTaller().getSelectedRow();
        if (filaSel == -1) {
            JOptionPane.showMessageDialog(vista, "Seleccione un vehículo primero.");
            return;
        }

        String placa = vista.getTablaVehiculosTaller().getValueAt(filaSel, 0).toString();
        String estado = vista.getCbEstado().getSelectedItem().toString();
        String mecanico = vista.getCbMecanico().getSelectedItem().toString();
        String obs = vista.getTxaDiagnostico().getText();

        if (mecanico.equals("-- Seleccione Mecánico --")) {
            JOptionPane.showMessageDialog(vista, "¡Alto ahí! Debes asignar un mecánico real antes de guardar avances o facturar.", "Asignar Mecánico", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (estado.equals("Listo para Entrega")) {
            double total = 0.0;
            StringBuilder detalle = new StringBuilder();
            List<POSDAO.ItemVenta> repuestos = new ArrayList<>();
            int marcados = 0;

            DefaultTableModel mServ = (DefaultTableModel) vista.getTablaServicios().getModel();
            for (int i = 0; i < mServ.getRowCount(); i++) {
                if ((boolean) mServ.getValueAt(i, 0)) {
                    total += Double.parseDouble(mServ.getValueAt(i, 2).toString());
                    detalle.append(mServ.getValueAt(i, 1)).append(" (S/").append(mServ.getValueAt(i, 2)).append(")<br>");
                    marcados++;
                }
            }

            if (vista.getChkUsarRepuesto().isSelected()) {
                DefaultTableModel mRep = (DefaultTableModel) vista.getTablaRepuestos().getModel();
                for (int i = 0; i < mRep.getRowCount(); i++) {
                    Boolean seleccionado = (Boolean) mRep.getValueAt(i, 0);
                    if (seleccionado != null && seleccionado) {
                        total += Double.parseDouble(mRep.getValueAt(i, 2).toString());
                        detalle.append(mRep.getValueAt(i, 1)).append(" (S/").append(mRep.getValueAt(i, 2)).append(")<br>");
                        marcados++;

                        int idProducto = Integer.parseInt(mRep.getValueAt(i, 3).toString());
                        repuestos.add(new POSDAO.ItemVenta(idProducto, 1, mRep.getValueAt(i, 1).toString()));
                    }
                }
            }

            if (marcados == 0) {
                JOptionPane.showMessageDialog(vista, "Seleccione al menos un servicio o repuesto.");
                return;
            }

            String error = dao.facturarVehiculoConStock(placa, mecanico, obs, detalle.toString(), total, repuestos);
            if (error != null) {
                JOptionPane.showMessageDialog(vista, error, "No se pudo cerrar la orden", JOptionPane.ERROR_MESSAGE);
                cargarVehiculosEnTaller();
                return;
            }
            JOptionPane.showMessageDialog(vista, "<html><h3>¡Vehículo Completado!</h3><p>Trabajo registrado, stock actualizado y finalizado exitosamente.</p></html>");
        } else {
            if (dao.actualizarAvance(placa, estado, mecanico, obs)) {
                JOptionPane.showMessageDialog(vista, "Avance guardado.");
            } else {
                JOptionPane.showMessageDialog(vista, "No se pudo guardar el avance. Revise la conexión con la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        cargarVehiculosEnTaller();
        vista.getTxaDiagnostico().setText("");
    }
    
    private void filtrarProductos() {
        String texto = vista.getTxtBuscarProducto().getText();
        
        DefaultTableModel modServ = (DefaultTableModel) vista.getTablaServicios().getModel();
        DefaultTableModel modRep = (DefaultTableModel) vista.getTablaRepuestos().getModel();
        modServ.setRowCount(0);
        modRep.setRowCount(0);

        for (Servicio s : dao.listarServicios()) {
            if (s.getTipo().equalsIgnoreCase("Servicio") && (texto.isEmpty() || s.getDescripcion().toLowerCase().contains(texto.toLowerCase()))) {
                modServ.addRow(new Object[]{false, s.getDescripcion(), s.getCosto(), s.getId()});
            }
        }

        List<String[]> repuestosInv = dao.listarRepuestosInventario();
        for (String[] r : repuestosInv) {
            if (texto.isEmpty() || r[1].toLowerCase().contains(texto.toLowerCase())) {
                modRep.addRow(new Object[]{false, r[1], Double.parseDouble(r[2]), Integer.parseInt(r[0])});
            }
        }
    }
}