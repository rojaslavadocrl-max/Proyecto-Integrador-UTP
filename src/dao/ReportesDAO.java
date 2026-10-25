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

    public double getTotalIngresos(String filtroTiempo) {
        double total = 0.0;
        String condicionFecha = obtenerCondicionFecha(filtroTiempo, "fecha_salida");
        String condicionFechaMostrador = obtenerCondicionFecha(filtroTiempo, "fecha");

        String sqlVehiculos = "SELECT SUM(costo_total) as suma FROM vehiculos WHERE estado = 'Pagado' AND costo_total > 0 " + condicionFecha;
        String sqlMostrador = "SELECT SUM(total) as suma FROM ventas_mostrador WHERE total > 0 " + condicionFechaMostrador;

        try {
            cn = con.conectar();
            
            ps = cn.prepareStatement(sqlVehiculos);
            rs = ps.executeQuery();
            if (rs.next()) total += rs.getDouble("suma");
            rs.close();
            ps.close();

            ps = cn.prepareStatement(sqlMostrador);
            rs = ps.executeQuery();
            if (rs.next()) total += rs.getDouble("suma");
            rs.close();
            ps.close();

        } catch (Exception e) {
            System.out.println("Error total ingresos: " + e.getMessage());
        } finally {
            try { if (cn != null) cn.close(); } catch (Exception e) {}
        }
        return total;
    }

    public int getTotalServiciosRealizados(String filtroTiempo) {
        int count = 0;
        String condicionFecha = obtenerCondicionFecha(filtroTiempo, "fecha_salida");
        String condicionFechaMostrador = obtenerCondicionFecha(filtroTiempo, "fecha");

        String sqlVehiculos = "SELECT COUNT(*) as total FROM vehiculos WHERE estado = 'Pagado' AND costo_total > 0 " + condicionFecha;
        String sqlMostrador = "SELECT COUNT(*) as total FROM ventas_mostrador WHERE total > 0 " + condicionFechaMostrador;

        try {
            cn = con.conectar();
            
            ps = cn.prepareStatement(sqlVehiculos);
            rs = ps.executeQuery();
            if (rs.next()) count += rs.getInt("total");
            rs.close();
            ps.close();

            ps = cn.prepareStatement(sqlMostrador);
            rs = ps.executeQuery();
            if (rs.next()) count += rs.getInt("total");
            rs.close();
            ps.close();

        } catch (Exception e) {
            System.out.println("Error total transacciones: " + e.getMessage());
        } finally {
            try { if (cn != null) cn.close(); } catch (Exception e) {}
        }
        return count;
    }

    public List<String[]> listarReporteTrabajos(String filtroTiempo) {
        List<String[]> lista = new ArrayList<>();
        String condicionVehiculos = obtenerCondicionFecha(filtroTiempo, "fecha_salida");
        String condicionMostrador = obtenerCondicionFecha(filtroTiempo, "fecha");

        String sqlVehiculos = "SELECT placa, mecanico, costo_total, fecha_salida, servicios_detalle, observaciones FROM vehiculos WHERE estado = 'Pagado' AND costo_total > 0 " + condicionVehiculos;
        String sqlMostrador = "SELECT codigo_venta, dni_cliente, total, fecha, detalle_productos FROM ventas_mostrador WHERE total > 0 " + condicionMostrador;

        try {
            cn = con.conectar();
            
            ps = cn.prepareStatement(sqlVehiculos);
            rs = ps.executeQuery();
            while (rs.next()) {
                String placa = rs.getString("placa");
                String mecanico = rs.getString("mecanico");
                String detalle = rs.getString("servicios_detalle") != null ? rs.getString("servicios_detalle").replace("<br>", " | ") : "Sin detalle";
                
                lista.add(new String[]{
                    "🚗 Taller [" + placa + "]",
                    mecanico != null ? mecanico : "Sin Asignar",
                    detalle,
                    "S/ " + rs.getDouble("costo_total"),
                    rs.getString("fecha_salida") != null ? rs.getString("fecha_salida") : "Fecha actual",
                    rs.getString("observaciones") != null ? rs.getString("observaciones") : "Sin observaciones"
                });
            }
            rs.close();
            ps.close();

            ps = cn.prepareStatement(sqlMostrador);
            rs = ps.executeQuery();
            while (rs.next()) {
                String codigo = rs.getString("codigo_venta");
                String dni = rs.getString("dni_cliente");
                String detalle = rs.getString("detalle_productos") != null ? rs.getString("detalle_productos").replace("<br>", " | ") : "Sin detalle";
                
                lista.add(new String[]{
                    "🛒 Mostrador [" + codigo + "]",
                    "Caja POS (DNI: " + (dni != null ? dni : "General") + ")",
                    detalle,
                    "S/ " + rs.getDouble("total"),
                    rs.getString("fecha") != null ? rs.getString("fecha") : "Fecha actual",
                    "Venta directa de repuestos en tienda"
                });
            }
            rs.close();
            ps.close();

        } catch (Exception e) {
            System.out.println("Error listar reporte unificado: " + e.getMessage());
        } finally {
            try { if (cn != null) cn.close(); } catch (Exception e) {}
        }
        return lista;
    }

    private String obtenerCondicionFecha(String filtro, String campoFecha) {
        if (filtro.equals("Hoy")) {
            return "AND DATE(" + campoFecha + ") = CURRENT_DATE";
        } else if (filtro.equals("Semana")) {
            return "AND " + campoFecha + " >= CURRENT_DATE - INTERVAL '7 days'";
        } else if (filtro.equals("Mes")) {
            return "AND " + campoFecha + " >= CURRENT_DATE - INTERVAL '30 days'";
        }
        return "";
    }
}