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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Cliente;
import modelo.ResumenCliente;

public class ClienteDAO {
    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public boolean registrarCliente(Cliente cl) {
        String sql = "INSERT INTO clientes (dni, nombres, telefono, correo) VALUES (?, ?, ?, ?)";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, cl.getDni());
            ps.setString(2, cl.getNombres());
            ps.setString(3, cl.getTelefono());
            ps.setString(4, cl.getCorreo());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error SQL al registrar cliente: " + e.getMessage());
            return false;
        } finally {
            try { if (cn != null) cn.close(); } catch (SQLException e) { }
        }
    }

    public boolean actualizarCliente(Cliente cl) {
        String sql = "UPDATE clientes SET nombres=?, telefono=?, correo=? WHERE dni=?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, cl.getNombres());
            ps.setString(2, cl.getTelefono());
            ps.setString(3, cl.getCorreo());
            ps.setString(4, cl.getDni());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error SQL al actualizar cliente: " + e.getMessage());
            return false;
        } finally {
            try { if (cn != null) cn.close(); } catch (SQLException e) { }
        }
    }

    public List<Cliente> listarClientes() {
        String sql = "SELECT * FROM clientes ORDER BY id_cliente DESC";
        return obtenerLista(sql, null);
    }

    /** Búsqueda por DNI con consulta parametrizada (evita inyección SQL). */
    public List<Cliente> buscarClientePorDni(String dniBuscado) {
        String sql = "SELECT * FROM clientes WHERE dni LIKE ? ORDER BY id_cliente DESC";
        return obtenerLista(sql, "%" + dniBuscado + "%");
    }

    private List<Cliente> obtenerLista(String sql, String parametro) {
        List<Cliente> lista = new ArrayList<>();
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                Cliente cl = new Cliente(
                    rs.getInt("id_cliente"),
                    rs.getString("dni"),
                    rs.getString("nombres"),
                    rs.getString("telefono"),
                    rs.getString("correo")
                );
                lista.add(cl);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar clientes: " + e.getMessage());
        } finally {
            try { if (cn != null) cn.close(); } catch (SQLException e) { }
        }
        return lista;
    }

    public boolean eliminarCliente(String dni) {
        String sql = "DELETE FROM clientes WHERE dni = ?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, dni);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar cliente: " + e.getMessage());
            return false;
        } finally {
            try { if (cn != null) cn.close(); } catch (SQLException e) { }
        }
    }

    public Map<String, ResumenCliente> obtenerResumenes() {
        Map<String, ResumenCliente> mapa = new HashMap<>();
        String sql = "SELECT dni, COUNT(*) AS compras, COALESCE(SUM(monto), 0) AS total, MAX(fecha) AS ultima "
                + "FROM ( "
                + "  SELECT dni_cliente AS dni, fecha_salida AS fecha, costo_total AS monto "
                + "  FROM vehiculos WHERE estado = 'Pagado' AND fecha_salida IS NOT NULL "
                + "  UNION ALL "
                + "  SELECT dni_cliente, fecha, total FROM ventas_mostrador "
                + ") t WHERE dni IS NOT NULL GROUP BY dni";
        try (Connection c = con.conectar()) {
            if (c == null) {
                return mapa;
            }
            try (PreparedStatement p = c.prepareStatement(sql);
                 ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Timestamp ts = r.getTimestamp("ultima");
                    LocalDateTime ultima = ts != null ? ts.toLocalDateTime() : null;
                    mapa.put(r.getString("dni"),
                            new ResumenCliente(r.getInt("compras"), r.getDouble("total"), ultima));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener resumen CRM: " + e.getMessage());
        }
        return mapa;
    }


    public List<Object[]> listarComprasCliente(String dni) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT fecha, tipo, detalle, monto FROM ( "
                + "  SELECT fecha_salida AS fecha, 'Taller' AS tipo, "
                + "         (placa || ' - ' || COALESCE(servicios_detalle, 'Servicio de taller')) AS detalle, "
                + "         costo_total AS monto "
                + "  FROM vehiculos "
                + "  WHERE dni_cliente = ? AND estado = 'Pagado' AND fecha_salida IS NOT NULL "
                + "  UNION ALL "
                + "  SELECT fecha, 'Mostrador', COALESCE(detalle_productos, 'Venta de mostrador'), total "
                + "  FROM ventas_mostrador WHERE dni_cliente = ? "
                + ") t ORDER BY fecha DESC";
        try (Connection c = con.conectar()) {
            if (c == null) {
                return lista;
            }
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setString(1, dni);
                p.setString(2, dni);
                try (ResultSet r = p.executeQuery()) {
                    while (r.next()) {
                        Timestamp ts = r.getTimestamp("fecha");
                        lista.add(new Object[]{
                            ts != null ? ts.toLocalDateTime() : null,
                            r.getString("tipo"),
                            r.getString("detalle"),
                            r.getDouble("monto")
                        });
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar compras del cliente: " + e.getMessage());
        }
        return lista;
    }
}