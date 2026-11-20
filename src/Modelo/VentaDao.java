package Modelo;

import java.sql.*;

public class VentaDao {
    
    public int insertarVenta(double total) throws SQLException {
        String sql = "INSERT INTO Ventas (total) VALUES (?)";
        try (Connection conn = Conexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDouble(1, total);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1); // ID generado
                } else {
                    throw new SQLException("No se pudo obtener el ID de la venta.");
                }
            }
        }
    }

    // Puedes agregar otros métodos aquí si lo necesitas
}

