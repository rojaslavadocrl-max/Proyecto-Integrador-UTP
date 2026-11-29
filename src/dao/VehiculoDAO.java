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
import modelo.Vehiculo;

public class VehiculoDAO {

    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public boolean registrarVehiculo(Vehiculo v) {
        String sql = "INSERT INTO vehiculos (placa, marca, modelo, dni_cliente, motivo_ingreso, estado) VALUES (?, ?, ?, ?, ?, 'Pendiente')";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setString(4, v.getDniCliente());
            ps.setString(5, v.getMotivoIngreso());
            ps.execute();
            return true;
        } catch (Exception e) {
            System.out.println("Error registrar: " + e.getMessage());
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

    public List<Vehiculo> listarVehiculosEnEspera() {
        String sql = "SELECT * FROM vehiculos WHERE estado = 'Pendiente' ORDER BY fecha_registro ASC";
        return obtenerLista(sql);
    }

    /**
     * Búsqueda por placa o DNI dentro de la cola de espera.
     * Consulta parametrizada: el texto del usuario nunca se pega en el SQL.
     */
    public List<Vehiculo> buscarVehiculo(String texto) {
        String sql = "SELECT * FROM vehiculos WHERE (placa LIKE ? OR dni_cliente LIKE ?) "
                + "AND estado = 'Pendiente' ORDER BY fecha_registro ASC";
        String patron = "%" + texto + "%";
        return obtenerLista(sql, patron, patron);
    }

    private List<Vehiculo> obtenerLista(String sql, String... parametros) {
        List<Vehiculo> lista = new ArrayList<>();
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                Vehiculo v = new Vehiculo();
                v.setPlaca(rs.getString("placa"));
                v.setMarca(rs.getString("marca"));
                v.setModelo(rs.getString("modelo"));
                v.setDniCliente(rs.getString("dni_cliente"));
                v.setMotivoIngreso(rs.getString("motivo_ingreso"));
                v.setEstado(rs.getString("estado"));
                String fecha = rs.getString("fecha_registro");
                v.setFechaRegistro(fecha != null && fecha.length() >= 16 ? fecha.substring(0, 16) : "");
                lista.add(v);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar vehículos: " + e.getMessage());
        } finally {
            try {
                if (cn != null) {
                    cn.close();
                }
            } catch (SQLException e) {
            }
        }
        return lista;
    }

    public boolean eliminarVehiculo(String placa) {
        String sql = "DELETE FROM vehiculos WHERE placa = ?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, placa);
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.out.println("Error al eliminar vehículo: " + e.getMessage());
            return false;
        } finally {
            try {
                if (cn != null) {
                    cn.close();
                }
            } catch (SQLException e) {
            }
        }
    }

    public boolean enviarATaller(String placa) {
        String sql = "UPDATE vehiculos SET estado = 'En Taller' WHERE placa = ? AND estado = 'Pendiente'";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, placa);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Error al enviar a taller: " + e.getMessage());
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