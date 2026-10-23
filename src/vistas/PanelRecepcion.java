/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vistas;

/**
 *
 * @author Cristhofer Rojas
 */
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PanelRecepcion extends JPanel {

    private JTextField txtPlaca;
    private JTextField txtMarca;
    private JTextField txtModelo;
    private JTextField txtDni;
    private JTextField txtMotivo;
    private JButton btnRegistrar;
    private JTable tablaVehiculos;
    private DefaultTableModel modeloTabla;

    public PanelRecepcion() {
        initComponents();
    }

    private void initComponents() {
        this.setLayout(new BorderLayout(15, 15));
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel panelFormulario = new JPanel(new GridLayout(6, 2, 10, 15));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Registrar Nuevo Ingreso"));

        txtPlaca = new JTextField();
        txtMarca = new JTextField();
        txtModelo = new JTextField();
        txtDni = new JTextField();
        txtMotivo = new JTextField();
        btnRegistrar = new JButton("Registrar Vehículo");

        panelFormulario.add(new JLabel("Placa del Vehículo:"));
        panelFormulario.add(txtPlaca);
        
        panelFormulario.add(new JLabel("Marca:"));
        panelFormulario.add(txtMarca);
        
        panelFormulario.add(new JLabel("Modelo:"));
        panelFormulario.add(txtModelo);
        
        panelFormulario.add(new JLabel("DNI del Cliente:"));
        panelFormulario.add(txtDni);
        
        panelFormulario.add(new JLabel("Motivo de Ingreso:"));
        panelFormulario.add(txtMotivo);
        
        panelFormulario.add(new JLabel(""));
        panelFormulario.add(btnRegistrar);

        this.add(panelFormulario, BorderLayout.NORTH);

        String[] columnas = {"Placa", "Marca", "Modelo", "DNI", "Motivo"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaVehiculos = new JTable(modeloTabla);
        
        JScrollPane scrollTabla = new JScrollPane(tablaVehiculos);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Vehículos en Taller"));

        this.add(scrollTabla, BorderLayout.CENTER);
    }


    public JTextField getTxtPlaca() { return txtPlaca; }
    public JTextField getTxtMarca() { return txtMarca; }
    public JTextField getTxtModelo() { return txtModelo; }
    public JTextField getTxtDni() { return txtDni; }
    public JTextField getTxtMotivo() { return txtMotivo; }
    public JButton getBtnRegistrar() { return btnRegistrar; }
    public DefaultTableModel getModeloTabla() { return modeloTabla; }
    public JTable getTablaVehiculos() { return tablaVehiculos; }
}