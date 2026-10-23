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

public class UsuarioDAO {

    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public String[] validarLogin(String username, String password) {
        String sql = "SELECT nombres, username FROM usuarios WHERE username = ? AND password = ?";
        try {
            cn = con.conectar();
            if (cn == null) {
                return null;
            }

            ps = cn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            rs = ps.executeQuery();

            if (rs.next()) {
                return new String[]{rs.getString("nombres"), rs.getString("username")};
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error SQL: " + e.getMessage(), "Error Interno", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (cn != null) {
                    cn.close();
                }
            } catch (SQLException e) {
            }
        }
        return null;
    }

    public boolean registrarUsuario(String nombres, String username, String password) {
        String sql = "INSERT INTO usuarios (nombres, username, password, id_rol) VALUES (?, ?, ?, 1)";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, nombres);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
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
}
