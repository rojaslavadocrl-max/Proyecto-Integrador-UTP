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
import modelo.Cliente;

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
        return obtenerLista(sql);
    }

    public List<Cliente> buscarClientePorDni(String dniBuscado) {
        String sql = "SELECT * FROM clientes WHERE dni LIKE '%" + dniBuscado + "%' ORDER BY id_cliente DESC";
        return obtenerLista(sql);
    }

    private List<Cliente> obtenerLista(String sql) {
        List<Cliente> lista = new ArrayList<>();
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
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
}