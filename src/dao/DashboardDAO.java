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

public class DashboardDAO {
    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public int getTotalClientes() {
        int total = 0;
        String sql = "SELECT COUNT(*) AS total FROM clientes";
        try {
            cn = con.conectar();
            if (cn != null) {
                ps = cn.prepareStatement(sql);
                rs = ps.executeQuery();
                if (rs.next()) {
                    total = rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            if (!e.getMessage().contains("does not exist")) {
                System.out.println("Error SQL en getTotalClientes: " + e.getMessage());
            }
        } finally {
            try { if (cn != null) cn.close(); } catch (SQLException e) { }
        }
        return total;
    }

    public int getVehiculosEnTaller() {
        int total = 0;
        String sql = "SELECT COUNT(*) AS total FROM vehiculos WHERE estado IN ('Pendiente', 'En Progreso')";
        try {
            cn = con.conectar();
            if (cn != null) {
                ps = cn.prepareStatement(sql);
                rs = ps.executeQuery();
                if (rs.next()) {
                    total = rs.getInt("total");
                }
            }
        } catch (SQLException e) {
             if (!e.getMessage().contains("does not exist")) {
                System.out.println("Error SQL en getVehiculosEnTaller: " + e.getMessage());
             }
        } finally {
            try { if (cn != null) cn.close(); } catch (SQLException e) { }
        }
        return total;
    }
}