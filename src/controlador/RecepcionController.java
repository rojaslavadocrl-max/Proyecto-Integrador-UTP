/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

/**
 *
 * @author Cristhofer Rojas
 */
import dao.VehiculoDAO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import modelo.Vehiculo;
import vistas.PanelRecepcion;

public class RecepcionController implements ActionListener {
    
    private Vehiculo vehiculo;
    private VehiculoDAO vehiculoDAO;
    private PanelRecepcion panelRecepcion;

    public RecepcionController(Vehiculo vehiculo, VehiculoDAO vehiculoDAO, PanelRecepcion panelRecepcion) {
        this.vehiculo = vehiculo;
        this.vehiculoDAO = vehiculoDAO;
        this.panelRecepcion = panelRecepcion;
        
        this.panelRecepcion.getBtnRegistrar().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == panelRecepcion.getBtnRegistrar()) {
            
            // 1. Extraemos los datos que el usuario escribió en la pantalla
            vehiculo.setPlaca(panelRecepcion.getTxtPlaca().getText());
            vehiculo.setMarca(panelRecepcion.getTxtMarca().getText());
            vehiculo.setModelo(panelRecepcion.getTxtModelo().getText());
            vehiculo.setDniCliente(panelRecepcion.getTxtDni().getText());
            vehiculo.setMotivoIngreso(panelRecepcion.getTxtMotivo().getText());
            
            if (vehiculo.getPlaca().isEmpty() || vehiculo.getDniCliente().isEmpty()) {
                JOptionPane.showMessageDialog(panelRecepcion, "Error: La Placa y el DNI son obligatorios.");
                return;
            }
            
            if (vehiculoDAO.registrarVehiculo(vehiculo)) {
                JOptionPane.showMessageDialog(panelRecepcion, "¡Vehículo registrado con éxito!");
                limpiarCampos();
            }
        }
    }

    private void limpiarCampos() {
        panelRecepcion.getTxtPlaca().setText("");
        panelRecepcion.getTxtMarca().setText("");
        panelRecepcion.getTxtModelo().setText("");
        panelRecepcion.getTxtDni().setText("");
        panelRecepcion.getTxtMotivo().setText("");
    }
}