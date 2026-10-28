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

public class POSDAO {

    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public List<String[]> listarVehiculosPorCobrar() {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT placa, mecanico, costo_total, servicios_detalle FROM vehiculos WHERE estado != 'Pagado' AND estado != 'En Taller' AND estado != 'En Pruebas'";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                double costo = rs.getDouble("costo_total");
                String detalle = rs.getString("servicios_detalle");

                lista.add(new String[]{
                    rs.getString("placa"),
                    rs.getString("mecanico") != null ? rs.getString("mecanico") : "Sin Asignar",
                    detalle != null && !detalle.isEmpty() ? detalle.replace("<br>", " | ") : "Mantenimiento General Taller",
                    String.valueOf(costo > 0 ? costo : 150.00)
                });
            }
        } catch (Exception e) {
            System.out.println("Error listando vehículos para POS: " + e.getMessage());
        } finally {
            try {
                if (cn != null) {
                    cn.close();
                }
            } catch (Exception e) {
            }
        }
        return lista;
    }

    public boolean marcarVehiculoComoPagado(String placa) {
        String sql = "UPDATE vehiculos SET estado = 'Pagado' WHERE placa = ?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, placa);
            ps.execute();
            return true;
        } catch (Exception e) {
            System.out.println("Error marcando vehículo como pagado: " + e.getMessage());
            return false;
        } finally {
            try {
                if (cn != null) {
                    cn.close();
                }
            } catch (Exception e) {
            }
        }
    }

    public String obtenerNombreClientePorDni(String dni) {
        String nombre = null;
        String sql = "SELECT nombres FROM clientes WHERE dni = ?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, dni);
            rs = ps.executeQuery();
            if (rs.next()) {
                nombre = rs.getString("nombres");
            }
        } catch (Exception e) {
            System.out.println("Error buscando cliente DNI: " + e.getMessage());
        } finally {
            try {
                if (cn != null) {
                    cn.close();
                }
            } catch (Exception e) {
            }
        }
        return nombre;
    }

    public boolean registrarVentaMostrador(String dniCliente, double total, String detalle) {
        String sqlVenta = "INSERT INTO ventas_mostrador (codigo_venta, dni_cliente, detalle_productos, total, fecha) VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
        String sqlClienteFrecuencia = "UPDATE clientes SET total_compras = COALESCE(total_compras, 0) + 1 WHERE dni = ?";

        try {
            cn = con.conectar();

            String codigoTienda = "T-" + (System.currentTimeMillis() % 10000);

            ps = cn.prepareStatement(sqlVenta);
            ps.setString(1, codigoTienda);
            ps.setString(2, dniCliente);
            ps.setString(3, detalle);
            ps.setDouble(4, total);
            ps.execute();
            ps.close();

            PreparedStatement psC = cn.prepareStatement(sqlClienteFrecuencia);
            psC.setString(1, dniCliente);
            psC.execute();
            psC.close();

            return true;
        } catch (Exception e) {
            System.out.println("Error registrando venta mostrador y CRM: " + e.getMessage());
            return false;
        } finally {
            try {
                if (cn != null) {
                    cn.close();
                }
            } catch (Exception e) {
            }
        }
    }
}
