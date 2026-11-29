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
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDAO {

    private final Conexion con = new Conexion();

    /**
     * Ejecuta una consulta que devuelve un solo número (COUNT, SUM, etc.).
     * Usa su propia conexión, así que es seguro llamarla desde un hilo aparte.
     */
    private double consultarNumero(String sql) {
        try (Connection cn = con.conectar()) {
            if (cn == null) {
                return 0;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("Error SQL en dashboard: " + e.getMessage());
            return 0;
        }
    }

    /** Total de clientes registrados. */
    public int getTotalClientes() {
        return (int) consultarNumero("SELECT COUNT(*) FROM clientes");
    }

    /** Vehículos esperando en la Cola de Espera (estado 'Pendiente'). */
    public int getVehiculosEnCola() {
        return (int) consultarNumero("SELECT COUNT(*) FROM vehiculos WHERE estado = 'Pendiente'");
    }

    /** Vehículos que están siendo atendidos en el taller. */
    public int getVehiculosEnTaller() {
        return (int) consultarNumero("SELECT COUNT(*) FROM vehiculos WHERE estado IN ('En Taller', 'En Pruebas')");
    }

    /** Productos con stock igual o menor al stock mínimo (misma regla que Inventario). */
    public int getAlertasStock() {
        return (int) consultarNumero("SELECT COUNT(*) FROM inventario WHERE stock <= stock_minimo");
    }

    /**
     * Ingresos de hoy: trabajos de taller pagados con fecha de salida de hoy
     * más las ventas de mostrador de hoy.
     */
    public double getIngresosHoy() {
        return consultarNumero(
                "SELECT COALESCE((SELECT SUM(costo_total) FROM vehiculos "
                + "WHERE estado = 'Pagado' AND fecha_salida::date = CURRENT_DATE), 0) "
                + "+ COALESCE((SELECT SUM(total) FROM ventas_mostrador "
                + "WHERE fecha::date = CURRENT_DATE), 0)");
    }

    /** Ventas (taller + mostrador) de los últimos 7 días, del más antiguo al de hoy. */
    public Map<LocalDate, Double> getVentasUltimos7Dias() {
        Map<LocalDate, Double> ventas = new LinkedHashMap<>();
        String sql = "SELECT (CURRENT_DATE - g) AS dia, "
                + "COALESCE((SELECT SUM(costo_total) FROM vehiculos "
                + "          WHERE estado = 'Pagado' AND fecha_salida::date = CURRENT_DATE - g), 0) "
                + "+ COALESCE((SELECT SUM(total) FROM ventas_mostrador "
                + "          WHERE fecha::date = CURRENT_DATE - g), 0) AS total "
                + "FROM generate_series(6, 0, -1) AS g";
        try (Connection cn = con.conectar()) {
            if (cn == null) {
                return ventas;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ventas.put(rs.getDate("dia").toLocalDate(), rs.getDouble("total"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error SQL en ventas de 7 días: " + e.getMessage());
        }
        return ventas;
    }
}