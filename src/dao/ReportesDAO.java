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
import java.util.ArrayList;
import java.util.List;

public class ReportesDAO {
    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public double getTotalIngresos() {
        double total = 0.0;
        String sql = "SELECT SUM(costo_total) as suma FROM vehiculos WHERE estado = 'Completado'";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                total = rs.getDouble("suma");
            }
        } catch (Exception e) {
            System.out.println("Error total ingresos: " + e.getMessage());
        } finally {
            try { if (cn != null) cn.close(); } catch (Exception e) {}
        }
        return total;
    }

    public int getTotalServiciosRealizados() {
        int count = 0;
        String sql = "SELECT COUNT(*) as total FROM vehiculos WHERE estado = 'Completado'";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (Exception e) {
            System.out.println("Error total servicios: " + e.getMessage());
        } finally {
            try { if (cn != null) cn.close(); } catch (Exception e) {}
        }
        return count;
    }

    public List<String[]> listarReporteTrabajos() {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT placa, mecanico, costo_total, fecha_salida, servicios_detalle FROM vehiculos WHERE estado = 'Completado' ORDER BY fecha_salida DESC";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new String[]{
                    rs.getString("placa"),
                    rs.getString("mecanico"),
                    rs.getString("servicios_detalle").replace("<br>", " | "),
                    "S/ " + rs.getDouble("costo_total"),
                    rs.getString("fecha_salida")
                });
            }
        } catch (Exception e) {
            System.out.println("Error listar reporte trabajos: " + e.getMessage());
        } finally {
            try { if (cn != null) cn.close(); } catch (Exception e) {}
        }
        return lista;
    }
}