package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DetalleVentasDAO {
    public void insertarDetalle(int ventaId, String codigoBarras, String nombreProducto, int productoId, int cantidad, double precioUnitario, double subtotal) throws SQLException {
        String sql = "INSERT INTO DetalleVentas (ventaId, codigoBarras, nombreProducto, productoId, cantidad, precioUnitario, subtotal) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ventaId);
            ps.setString(2, codigoBarras);    
            ps.setString(3, nombreProducto);                
            ps.setInt(4, productoId);
            ps.setInt(5, cantidad);
            ps.setDouble(6, precioUnitario);
            ps.setDouble(7, subtotal);
            ps.executeUpdate();
        }
    }
    
        
    
}
/*
public ResultSet obtenerDetallesPorVenta(int ventaId) throws SQLException {
        String sql = "SELECT codigoBarras, nombreProducto, cantidad, precioUnitario, subtotal FROM DetalleVentas WHERE ventaId = ?";
        Connection conn = Conexion.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, ventaId);
        return ps.executeQuery();
    } */