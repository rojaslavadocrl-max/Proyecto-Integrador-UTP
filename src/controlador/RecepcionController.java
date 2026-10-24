/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
import dao.ClienteDAO;
import dao.VehiculoDAO;
import modelo.Cliente;
import modelo.Vehiculo;
import vistas.PanelRecepcion;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class RecepcionController implements ActionListener {

    private Vehiculo vehiculo;
    private VehiculoDAO dao;
    private PanelRecepcion vista;
    private DefaultTableModel modelo;

    public RecepcionController(Vehiculo vehiculo, VehiculoDAO dao, PanelRecepcion vista) {
        this.vehiculo = vehiculo;
        this.dao = dao;
        this.vista = vista;

        this.vista.getBtnRegistrar().addActionListener(this);
        this.vista.getBtnLimpiar().addActionListener(this);
        this.vista.getBtnEliminar().addActionListener(this);
        this.vista.getBtnAtender().addActionListener(this);

        this.vista.getTxtDniCliente().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarClientePorDniRapido();
            }
        });

        this.vista.getTxtBuscarPlaca().addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                buscarVehiculo();
            }
        });

        this.vista.getTablaVehiculos().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.getTablaVehiculos().rowAtPoint(e.getPoint());
                if (fila > -1) {
                    vista.getTxtPlaca().setText(vista.getTablaVehiculos().getValueAt(fila, 0).toString().split(" ")[0]); 
                    vista.getTxtPlaca().setEnabled(false);
                }
            }
        });

        listarVehiculos();
    }

    private void buscarClientePorDniRapido() {
        String dni = vista.getTxtDniCliente().getText().trim();
        if (dni.length() == 8) {
            ClienteDAO clienteDAO = new ClienteDAO(); 
            List<Cliente> clientes = clienteDAO.buscarClientePorDni(dni);
            boolean encontrado = false;

            for (Cliente c : clientes) {
                if (c.getDni().equals(dni)) {
                    vista.getTxtNombreCliente().setText(c.getNombres()); 
                    encontrado = true;
                    vista.getTxtPlaca().requestFocus();
                    break;
                }
            }
            if (!encontrado) {
                vista.getTxtNombreCliente().setText("No registrado. Vaya a 'Registrar Cliente'");
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.getBtnRegistrar()) {
            registrarVehiculo();
        } else if (e.getSource() == vista.getBtnLimpiar()) {
            limpiarCampos();
        } else if (e.getSource() == vista.getBtnEliminar()) {
            eliminarVehiculo();
        } else if (e.getSource() == vista.getBtnAtender()) {
            atenderVehiculo();
        }
    }

    private void registrarVehiculo() {
        String placa = vista.getTxtPlaca().getText().trim().toUpperCase();
        String marca = vista.getTxtMarca().getText().trim();
        String modeloStr = vista.getTxtModelo().getText().trim();
        String dni = vista.getTxtDniCliente().getText().trim();
        String motivo = vista.getTxaMotivo().getText().trim();

        if (placa.isEmpty() || dni.isEmpty() || marca.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "La Placa, DNI y Marca son obligatorios.");
            return;
        }

        vehiculo.setPlaca(placa);
        vehiculo.setMarca(marca);
        vehiculo.setModelo(modeloStr);
        vehiculo.setDniCliente(dni);
        vehiculo.setMotivoIngreso(motivo);

        if (dao.registrarVehiculo(vehiculo)) {
            JOptionPane.showMessageDialog(vista, "Vehículo registrado en la cola de espera.");
            limpiarCampos();
            listarVehiculos();
        } else {
            JOptionPane.showMessageDialog(vista, "Verifique si el DNI pertenece a un cliente válido o si la placa ya existe.");
        }
    }

    private void eliminarVehiculo() {
        String placa = vista.getTxtPlaca().getText().trim();
        if (placa.isEmpty() || vista.getTxtPlaca().isEnabled()) {
            JOptionPane.showMessageDialog(vista, "Seleccione un vehículo de la tabla para cancelar su recepción.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(vista, "¿Cancelar la recepción del vehículo " + placa + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            if (dao.eliminarVehiculo(placa)) {
                JOptionPane.showMessageDialog(vista, "Recepción cancelada.");
                limpiarCampos();
                listarVehiculos();
            }
        }
    }

    private void atenderVehiculo() {
        String placa = vista.getTxtPlaca().getText().trim();
        
        if (placa.isEmpty() || vista.getTxtPlaca().isEnabled()) {
            JOptionPane.showMessageDialog(vista, "Seleccione un vehículo de la tabla de Cola de Espera primero.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(vista, "¿Desea ingresar el vehículo con placa " + placa + " al Taller para su diagnóstico?", "Ingreso a Taller", JOptionPane.YES_NO_OPTION);
        
        if (confirmar == JOptionPane.YES_OPTION) {
            if (dao.enviarATaller(placa)) {
                JOptionPane.showMessageDialog(vista, "¡Vehículo enviado al Taller exitosamente!");
                limpiarCampos(); 
                listarVehiculos();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al enviar el vehículo al taller. Asegúrate de tener el método enviarATaller en tu DAO.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void listarVehiculos() {
        List<Vehiculo> lista = dao.listarVehiculosEnEspera();
        llenarTabla(lista);

        vista.getLblTotalEspera().setText("<html><div style='border-left: 3px solid #dc2626; padding-left: 10px;'><span style='font-size: 20px; font-weight: bold; color: #1e293b;'>" + lista.size() + "</span><br><span style='font-size: 11px; color: #94a3b8;'>Vehículos en cola</span></div></html>");

        int tiempoEstimado = lista.size() * 15;

        vista.getLblTiempoPromedio().setText("<html><div style='border-left: 3px solid #dc2626; padding-left: 10px;'><span style='font-size: 20px; font-weight: bold; color: #1e293b;'>" + tiempoEstimado + " min</span><br><span style='font-size: 11px; color: #94a3b8;'>Espera promedio</span></div></html>");
    }

    private void buscarVehiculo() {
        String texto = vista.getTxtBuscarPlaca().getText().trim();
        List<Vehiculo> lista = dao.buscarVehiculo(texto);
        llenarTabla(lista);
    }

    private void llenarTabla(List<Vehiculo> lista) {
        modelo = (DefaultTableModel) vista.getTablaVehiculos().getModel();
        modelo.setRowCount(0);
        Object[] ob = new Object[5];
        for (int i = 0; i < lista.size(); i++) {
            ob[0] = lista.get(i).getPlaca() + "   (" + lista.get(i).getMarca() + ")";
            ob[1] = lista.get(i).getDniCliente();
            ob[2] = lista.get(i).getMotivoIngreso();
            ob[3] = "<html><font color='#f59e0b'>●</font> En espera</html>";
            ob[4] = lista.get(i).getFechaRegistro();
            modelo.addRow(ob);
        }
    }

    private void limpiarCampos() {
        vista.getTxtPlaca().setText("");
        vista.getTxtPlaca().setEnabled(true);
        vista.getTxtMarca().setText("");
        vista.getTxtModelo().setText("");
        vista.getTxtDniCliente().setText("");
        vista.getTxtNombreCliente().setText("");
        vista.getTxaMotivo().setText("");
        vista.getTxtBuscarPlaca().setText("");
        listarVehiculos();
    }
}