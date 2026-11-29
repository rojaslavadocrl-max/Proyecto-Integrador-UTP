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
import modelo.Producto;

public class InventarioDAO {

    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public List<Producto> listarProductos() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM inventario ORDER BY id DESC";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Producto(
                        rs.getInt("id"), rs.getString("codigo"), rs.getString("nombre"),
                        rs.getString("categoria"), rs.getInt("stock"), rs.getInt("stock_minimo"),
                        rs.getDouble("precio_compra"), rs.getDouble("precio_venta"), rs.getString("proveedor")
                ));
            }
        } catch (Exception e) {
            System.out.println("Error listar inventario: " + e.getMessage());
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

    public boolean registrarProducto(Producto p) {
        String sql = "INSERT INTO inventario (codigo, nombre, categoria, stock, stock_minimo, precio_compra, precio_venta, proveedor) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getCategoria());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getStockMinimo());
            ps.setDouble(6, p.getPrecioCompra());
            ps.setDouble(7, p.getPrecioVenta());
            ps.setString(8, p.getProveedor());
            ps.execute();
            return true;
        } catch (Exception e) {
            System.out.println("Error registrar producto: " + e.getMessage());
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

    public boolean actualizarProducto(Producto p) {
        String sql = "UPDATE inventario SET codigo=?, nombre=?, categoria=?, stock=?, stock_minimo=?, precio_compra=?, precio_venta=?, proveedor=? WHERE id=?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getCategoria());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getStockMinimo());
            ps.setDouble(6, p.getPrecioCompra());
            ps.setDouble(7, p.getPrecioVenta());
            ps.setString(8, p.getProveedor());
            ps.setInt(9, p.getId());
            ps.execute();
            return true;
        } catch (Exception e) {
            System.out.println("Error actualizar producto: " + e.getMessage());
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

    public boolean eliminarProducto(int id) {
        String sql = "DELETE FROM inventario WHERE id=?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (Exception e) {
            System.out.println("Error eliminar producto: " + e.getMessage());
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

    public boolean actualizarStock(int id, int cantidadAjuste) {
        String sql = "UPDATE inventario SET stock = stock + ? WHERE id=? AND stock + ? >= 0";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setInt(1, cantidadAjuste);
            ps.setInt(2, id);
            ps.setInt(3, cantidadAjuste);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Error ajustar stock: " + e.getMessage());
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
