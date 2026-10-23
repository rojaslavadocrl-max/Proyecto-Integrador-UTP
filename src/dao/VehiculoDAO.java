/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Cristhofer Rojas
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import modelo.Vehiculo;

public class VehiculoDAO {
    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public boolean registrarVehiculo(Vehiculo v) {
        String sqlCliente = "SELECT id_cliente FROM clientes WHERE dni = ?";
        int idCliente = -1;

        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sqlCliente);
            ps.setString(1, v.getDniCliente());
            rs = ps.executeQuery();
            
            if (rs.next()) {
                idCliente = rs.getInt("id_cliente");
            } else {
                JOptionPane.showMessageDialog(null, "Error: El DNI del cliente no existe en la base de datos. Primero registre al cliente.");
                return false;
            }

            String sqlVehiculo = "INSERT INTO vehiculos (placa, marca, modelo, id_cliente) VALUES (?, ?, ?, ?)";
            ps = cn.prepareStatement(sqlVehiculo);
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setInt(4, idCliente);
            ps.execute();
            
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar el vehículo: " + e.getMessage());
            return false;
        } finally {
            try {
                if (cn != null) cn.close();
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }
}