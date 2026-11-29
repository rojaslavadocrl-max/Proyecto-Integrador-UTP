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
import modelo.Mecanico;
import modelo.Servicio;
import modelo.Vehiculo;

public class HistorialDAO {

    Conexion con = new Conexion();
    Connection cn;
    PreparedStatement ps;
    ResultSet rs;

    public List<Mecanico> listarMecanicos() {
        List<Mecanico> lista = new ArrayList<>();
        String sql = "SELECT * FROM mecanicos WHERE estado = 'Activo'";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Mecanico(rs.getInt("id_mecanico"), rs.getString("nombres")));
            }
        } catch (Exception e) {
            System.out.println("Error al listar mecanicos: " + e.getMessage());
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

    public List<String[]> listarRepuestosInventario() {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, precio_venta FROM inventario ORDER BY nombre ASC";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new String[]{
                    String.valueOf(rs.getInt("id")),
                    rs.getString("nombre"),
                    String.valueOf(rs.getDouble("precio_venta"))
                });
            }
        } catch (Exception e) {
            System.out.println("Error listar repuestos inventario: " + e.getMessage());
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

    public List<Vehiculo> listarVehiculosTaller() {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT placa, estado, mecanico, observaciones, motivo_ingreso FROM vehiculos WHERE estado IN ('En Taller', 'En Pruebas')";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Vehiculo v = new Vehiculo();
                v.setPlaca(rs.getString("placa"));
                v.setEstado(rs.getString("estado"));
                v.setMarca(rs.getString("mecanico"));

                String obs = rs.getString("observaciones");
                String motivo = rs.getString("motivo_ingreso");

                if (obs == null || obs.trim().isEmpty()) {
                    v.setMotivoIngreso("MOTIVO DE INGRESO:\n" + motivo);
                } else {
                    v.setMotivoIngreso(obs);
                }
                lista.add(v);
            }
        } catch (Exception e) {
            System.out.println("Error vehículos taller: " + e.getMessage());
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

    public boolean actualizarAvance(String placa, String estado, String mecanico, String observaciones) {
        String sql = "UPDATE vehiculos SET estado = ?, mecanico = ?, observaciones = ? WHERE placa = ?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, estado);
            ps.setString(2, mecanico);
            ps.setString(3, observaciones);
            ps.setString(4, placa);
            ps.execute();
            return true;
        } catch (Exception e) {
            System.out.println("Error al actualizar avance: " + e.getMessage());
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

    public boolean registrarServicio(Servicio s) {
        String sql = "INSERT INTO servicios_catalogo (tipo, descripcion, costo) VALUES (?, ?, ?)";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, s.getTipo());
            ps.setString(2, s.getDescripcion());
            ps.setDouble(3, s.getCosto());
            ps.execute();
            return true;
        } catch (Exception e) {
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

    public boolean actualizarServicio(Servicio s) {
        String sql = "UPDATE servicios_catalogo SET tipo=?, descripcion=?, costo=? WHERE id_servicio=?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, s.getTipo());
            ps.setString(2, s.getDescripcion());
            ps.setDouble(3, s.getCosto());
            ps.setInt(4, s.getId());
            ps.execute();
            return true;
        } catch (Exception e) {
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

    public boolean eliminarServicio(int id) {
        String sql = "DELETE FROM servicios_catalogo WHERE id_servicio=?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.execute();
            return true;
        } catch (Exception e) {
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

    public boolean facturarVehiculo(String placa, String mecanico, String obs, String detalle, double total) {
        String sql = "UPDATE vehiculos SET estado = 'Listo para Entrega', mecanico = ?, observaciones = ?, servicios_detalle = ?, costo_total = ?, fecha_salida = CURRENT_TIMESTAMP WHERE placa = ?";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            ps.setString(1, mecanico);
            ps.setString(2, obs);
            ps.setString(3, detalle);
            ps.setDouble(4, total);
            ps.setString(5, placa);
            ps.execute();
            return true;
        } catch (Exception e) {
            System.out.println("Error facturando historial: " + e);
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

    public String facturarVehiculoConStock(String placa, String mecanico, String obs, String detalle,
            double total, List<POSDAO.ItemVenta> repuestos) {
        String sqlStock = "UPDATE inventario SET stock = stock - ? WHERE id = ? AND stock >= ?";
        String sqlOrden = "UPDATE vehiculos SET estado = 'Listo para Entrega', mecanico = ?, observaciones = ?, "
                + "servicios_detalle = ?, costo_total = ?, fecha_salida = CURRENT_TIMESTAMP "
                + "WHERE placa = ? AND estado IN ('En Taller', 'En Pruebas')";

        Connection c = null;
        try {
            c = con.conectar();
            if (c == null) {
                return "No hay conexión con la base de datos.";
            }
            c.setAutoCommit(false);

            try (PreparedStatement p = c.prepareStatement(sqlStock)) {
                for (POSDAO.ItemVenta r : repuestos) {
                    p.setInt(1, r.cantidad);
                    p.setInt(2, r.idProducto);
                    p.setInt(3, r.cantidad);
                    if (p.executeUpdate() == 0) {
                        c.rollback();
                        return "Stock insuficiente para: " + r.nombre
                                + ". No se cerró la orden ni se descontó ningún repuesto.";
                    }
                }
            }

            try (PreparedStatement p = c.prepareStatement(sqlOrden)) {
                p.setString(1, mecanico);
                p.setString(2, obs);
                p.setString(3, detalle);
                p.setDouble(4, total);
                p.setString(5, placa);
                if (p.executeUpdate() == 0) {
                    c.rollback();
                    return "El vehículo " + placa + " ya no está en taller (quizá otro usuario ya cerró la orden). No se descontó stock.";
                }
            }

            c.commit();
            return null;
        } catch (SQLException e) {
            System.out.println("Error cerrando orden (se deshizo todo): " + e.getMessage());
            try {
                if (c != null) {
                    c.rollback();
                }
            } catch (SQLException ex) {
                System.out.println("Error en rollback: " + ex.getMessage());
            }
            return "No se pudo cerrar la orden: " + e.getMessage() + ". No se descontó stock.";
        } finally {
            try {
                if (c != null) {
                    c.setAutoCommit(true);
                    c.close();
                }
            } catch (SQLException ex) {
            }
        }
    }

    public List<String[]> listarCompletadosHoy() {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT placa, mecanico, observaciones, servicios_detalle, costo_total, TO_CHAR(fecha_salida, 'HH12:MI AM') as hora, dni_cliente FROM vehiculos WHERE estado = 'Pagado' AND fecha_salida IS NOT NULL ORDER BY fecha_salida DESC LIMIT 50";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new String[]{
                    rs.getString("placa"), rs.getString("mecanico"), rs.getString("observaciones"),
                    rs.getString("servicios_detalle"), rs.getString("costo_total"),
                    rs.getString("hora"), rs.getString("dni_cliente")
                });
            }
        } catch (Exception e) {
            System.out.println("Error trayendo completados: " + e.getMessage());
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

    public List<Servicio> listarServicios() {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT * FROM servicios_catalogo WHERE estado = 'Activo'";
        try {
            cn = con.conectar();
            ps = cn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Servicio(
                        rs.getInt("id_servicio"),
                        rs.getString("tipo"),
                        rs.getString("descripcion"),
                        rs.getDouble("costo")
                ));
            }
        } catch (Exception e) {
            System.out.println("Error al listar servicios: " + e.getMessage());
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

}