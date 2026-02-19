package dao;

import modelo.ConexionDB;
import java.sql.*;

public class CierreDAO {

    private Connection con;

    public CierreDAO() {
        try {
            // Se usa el método estático getConnection() de tu clase ConexionDB
            this.con = ConexionDB.getConnection(); 
        } catch (SQLException e) {
            System.err.println("Error al obtener la conexión en CierreDAO: " + e.getMessage());
        }
    }

    /**
     * Calcula el total de ventas y la cantidad de cuentas cerradas el día de hoy.
     * @return un arreglo double donde [0] es el monto total y [1] es la cantidad de cuentas.
     */
    public double[] obtenerResumenVentasHoy() {
        double totalDia = 0;
        int cantidadCuentas = 0;
        // Consulta filtrando por el día actual y cuentas cerradas (cerrada = 1)
        String sql = "SELECT COUNT(*) as cantidad, SUM(total) as total_ventas " +
                    "FROM cuentas WHERE cerrada = 1 AND DATE(fecha_cierre) = CURDATE()";
        
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                cantidadCuentas = rs.getInt("cantidad");
                totalDia = rs.getDouble("total_ventas");
            }
        } catch (SQLException e) {
            System.err.println("Error al calcular ventas del día: " + e.getMessage());
        }
        return new double[]{totalDia, (double) cantidadCuentas};
    }

    /**
     * Inserta un registro en la tabla cierres_caja incluyendo apertura y arqueo.
     * @param idUsuario ID del usuario que realiza el cierre.
     * @param montoApertura El dinero con el que se inició la caja.
     * @param totalVentas Lo que el sistema registró en ventas hoy.
     * @param montoReal El dinero físico que el cajero entregó.
     * @param cantidadCuentas Número de tickets del día.
     */
    public boolean registrarCierre(int idUsuario, double montoApertura, double totalVentas, double montoReal, int cantidadCuentas) {
        // La diferencia se calcula sumando la apertura + las ventas contra lo que hay físicamente
        double totalEsperado = montoApertura + totalVentas;
        double diferencia = montoReal - totalEsperado;
        
        String sql = "INSERT INTO cierres_caja (usuario_id, monto_apertura, total_ventas, monto_real, diferencia, cantidad_cuentas) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setDouble(2, montoApertura);
            ps.setDouble(3, totalVentas);
            ps.setDouble(4, montoReal);
            ps.setDouble(5, diferencia);
            ps.setInt(6, cantidadCuentas);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar en cierres_caja: " + e.getMessage());
            return false;
        }
    }
}