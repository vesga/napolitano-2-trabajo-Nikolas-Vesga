package dao;

import modelo.ConexionDB;
import modelo.Cuenta;
import modelo.Item;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CuentaDAO {

    public List<Cuenta> listarAbiertas() {
        List<Cuenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM cuentas WHERE cerrada = 0 ORDER BY fecha_apertura DESC";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Cuenta c = mapRow(rs);
                c.setItems(listarItems(c.getId()));
                lista.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Cuenta> listarTodas() {
        List<Cuenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM cuentas ORDER BY fecha_apertura DESC";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Cuenta c = mapRow(rs);
                c.setItems(listarItems(c.getId()));
                lista.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Cuenta> listarCerradasEntreFechas(LocalDateTime desde, LocalDateTime hasta) {
        List<Cuenta> lista = new ArrayList<>();
        String sql = "SELECT * FROM cuentas WHERE cerrada = 1 AND fecha_cierre BETWEEN ? AND ? ORDER BY fecha_cierre DESC";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(desde));
            ps.setTimestamp(2, Timestamp.valueOf(hasta));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Cuenta c = mapRow(rs);
                c.setItems(listarItems(c.getId()));
                lista.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public int abrirCuenta(int mesaId, int usuarioId) {
        String sql = "INSERT INTO cuentas (mesa_id, usuario_id) VALUES (?, ?)";
        int generatedId = -1;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, mesaId);
            ps.setInt(2, usuarioId);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                generatedId = keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (generatedId > 0) {
            new MesaDAO().actualizarEstado(mesaId, "Ocupada");
        }
        return generatedId;
    }

    public boolean agregarItem(int cuentaId, int productoId, int cantidad, double precioUnit) {
        String checkSql = "SELECT id, cantidad FROM items_cuenta WHERE cuenta_id = ? AND producto_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setInt(1, cuentaId);
            checkPs.setInt(2, productoId);
            ResultSet rs = checkPs.executeQuery();
            if (rs.next()) {
                int itemId = rs.getInt("id");
                int nuevaCantidad = rs.getInt("cantidad") + cantidad;
                String updateSql = "UPDATE items_cuenta SET cantidad = ?, subtotal = ? WHERE id = ?";
                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setInt(1, nuevaCantidad);
                    updatePs.setDouble(2, precioUnit * nuevaCantidad);
                    updatePs.setInt(3, itemId);
                    return updatePs.executeUpdate() > 0;
                }
            } else {
                String insertSql = "INSERT INTO items_cuenta (cuenta_id, producto_id, cantidad, precio_unit, subtotal) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setInt(1, cuentaId);
                    insertPs.setInt(2, productoId);
                    insertPs.setInt(3, cantidad);
                    insertPs.setDouble(4, precioUnit);
                    insertPs.setDouble(5, precioUnit * cantidad);
                    return insertPs.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarItem(int itemId) {
        String sql = "DELETE FROM items_cuenta WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Item> listarItems(int cuentaId) {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT ic.*, p.nombre AS producto_nombre FROM items_cuenta ic "
                   + "JOIN productos p ON ic.producto_id = p.id WHERE ic.cuenta_id = ? ORDER BY ic.id";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cuentaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                items.add(new Item(
                    rs.getInt("id"),
                    rs.getInt("cuenta_id"),
                    rs.getInt("producto_id"),
                    rs.getString("producto_nombre"),
                    rs.getInt("cantidad"),
                    rs.getDouble("precio_unit")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public boolean cerrarCuenta(int cuentaId, int mesaId, double subtotal, double impuesto, double total) {
        String sql = "UPDATE cuentas SET cerrada = 1, fecha_cierre = NOW(), subtotal = ?, impuesto = ?, total = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, subtotal);
            ps.setDouble(2, impuesto);
            ps.setDouble(3, total);
            ps.setInt(4, cuentaId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                new MesaDAO().actualizarEstado(mesaId, "Disponible");
            }
            return ok;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public double getTotalVentasHoy() {
        String sql = "SELECT COALESCE(SUM(total), 0) AS total_hoy FROM cuentas WHERE cerrada = 1 AND DATE(fecha_cierre) = CURDATE()";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble("total_hoy");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getCuentasAbiertasCount() {
        String sql = "SELECT COUNT(*) AS total FROM cuentas WHERE cerrada = 0";
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Cuenta mapRow(ResultSet rs) throws SQLException {
        Cuenta c = new Cuenta();
        c.setId(rs.getInt("id"));
        c.setMesaId(rs.getInt("mesa_id"));
        c.setUsuarioId(rs.getInt("usuario_id"));
        Timestamp tsApertura = rs.getTimestamp("fecha_apertura");
        if (tsApertura != null) c.setFechaApertura(tsApertura.toLocalDateTime());
        Timestamp tsCierre = rs.getTimestamp("fecha_cierre");
        if (tsCierre != null) c.setFechaCierre(tsCierre.toLocalDateTime());
        c.setCerrada(rs.getBoolean("cerrada"));
        c.setSubtotal(rs.getDouble("subtotal"));
        c.setImpuesto(rs.getDouble("impuesto"));
        c.setTotal(rs.getDouble("total"));
        return c;
    }
}
