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
import java.util.ArrayList;
import java.util.List;

public class POSDAO {

    Conexion con = new Conexion();

    public static class ItemVenta {
        public final int idProducto;
        public final int cantidad;
        public final String nombre;

        public ItemVenta(int idProducto, int cantidad, String nombre) {
            this.idProducto = idProducto;
            this.cantidad = cantidad;
            this.nombre = nombre;
        }
    }


    public List<String[]> listarVehiculosPorCobrar() {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT placa, mecanico, costo_total, servicios_detalle, dni_cliente "
                + "FROM vehiculos WHERE estado = 'Listo para Entrega'";
        try (Connection cn = con.conectar()) {
            if (cn == null) {
                return lista;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double costo = rs.getDouble("costo_total");
                    String detalle = rs.getString("servicios_detalle");
                    String dni = rs.getString("dni_cliente");

                    lista.add(new String[]{
                        rs.getString("placa"),
                        rs.getString("mecanico") != null ? rs.getString("mecanico") : "Sin Asignar",
                        detalle != null && !detalle.isEmpty() ? detalle.replace("<br>", " | ") : "Mantenimiento General Taller",
                        String.valueOf(costo > 0 ? costo : 150.00),
                        dni != null ? dni : ""
                    });
                }
            }
        } catch (SQLException e) {
            System.out.println("Error listando vehículos para POS: " + e.getMessage());
        }
        return lista;
    }

    public boolean cobrarVehiculoTaller(String placa, double totalFinal, String nota) {
        String sqlPago = "UPDATE vehiculos SET estado = 'Pagado', costo_total = ?, "
                + "servicios_detalle = COALESCE(servicios_detalle, '') || ?, fecha_salida = CURRENT_TIMESTAMP "
                + "WHERE placa = ? AND estado = 'Listo para Entrega' RETURNING dni_cliente";
        String sqlCrm = "UPDATE clientes SET total_compras = COALESCE(total_compras, 0) + 1 WHERE dni = ?";

        Connection cn = null;
        try {
            cn = con.conectar();
            if (cn == null) {
                return false;
            }
            cn.setAutoCommit(false);

            String dni = null;
            try (PreparedStatement ps = cn.prepareStatement(sqlPago)) {
                ps.setDouble(1, totalFinal);
                ps.setString(2, nota != null ? nota : "");
                ps.setString(3, placa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        cn.rollback();
                        return false;
                    }
                    dni = rs.getString("dni_cliente");
                }
            }

            if (dni != null && !dni.isEmpty()) {
                try (PreparedStatement ps = cn.prepareStatement(sqlCrm)) {
                    ps.setString(1, dni);
                    ps.executeUpdate();
                }
            }

            cn.commit();
            return true;
        } catch (SQLException e) {
            System.out.println("Error cobrando vehículo (se deshizo todo): " + e.getMessage());
            deshacer(cn);
            return false;
        } finally {
            cerrar(cn);
        }
    }

    public String obtenerNombreClientePorDni(String dni) {
        String nombre = null;
        String sql = "SELECT nombres FROM clientes WHERE dni = ?";
        try (Connection cn = con.conectar()) {
            if (cn == null) {
                return null;
            }
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, dni);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        nombre = rs.getString("nombres");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error buscando cliente DNI: " + e.getMessage());
        }
        return nombre;
    }

    public String procesarVentaMostrador(String dniCliente, double total, String detalle, List<ItemVenta> items) {
        String sqlStock = "UPDATE inventario SET stock = stock - ? WHERE id = ? AND stock >= ?";
        String sqlVenta = "INSERT INTO ventas_mostrador (codigo_venta, dni_cliente, detalle_productos, total, fecha) "
                + "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
        String sqlCrm = "UPDATE clientes SET total_compras = COALESCE(total_compras, 0) + 1 WHERE dni = ?";

        Connection cn = null;
        try {
            cn = con.conectar();
            if (cn == null) {
                return "No hay conexión con la base de datos.";
            }
            cn.setAutoCommit(false);

            try (PreparedStatement ps = cn.prepareStatement(sqlStock)) {
                for (ItemVenta it : items) {
                    ps.setInt(1, it.cantidad);
                    ps.setInt(2, it.idProducto);
                    ps.setInt(3, it.cantidad);
                    if (ps.executeUpdate() == 0) {
                        cn.rollback();
                        return "Stock insuficiente para: " + it.nombre
                                + ". Actualice la lista y vuelva a intentar. No se registró la venta.";
                    }
                }
            }

            String codigoTienda = "T-" + (System.currentTimeMillis() % 1000000);
            try (PreparedStatement ps = cn.prepareStatement(sqlVenta)) {
                ps.setString(1, codigoTienda);
                ps.setString(2, dniCliente);
                ps.setString(3, detalle);
                ps.setDouble(4, total);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = cn.prepareStatement(sqlCrm)) {
                ps.setString(1, dniCliente);
                ps.executeUpdate();
            }

            cn.commit();
            return null;
        } catch (SQLException e) {
            System.out.println("Error registrando venta (se deshizo todo): " + e.getMessage());
            deshacer(cn);
            return "No se pudo registrar la venta: " + e.getMessage() + ". No se descontó stock.";
        } finally {
            cerrar(cn);
        }
    }

    private void deshacer(Connection cn) {
        try {
            if (cn != null) {
                cn.rollback();
            }
        } catch (SQLException ex) {
            System.out.println("Error en rollback: " + ex.getMessage());
        }
    }

    private void cerrar(Connection cn) {
        try {
            if (cn != null) {
                cn.setAutoCommit(true);
                cn.close();
            }
        } catch (SQLException ex) {
        }
    }
}