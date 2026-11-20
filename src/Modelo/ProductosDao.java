package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductosDao {
    private final Conexion cn = new Conexion();

    
    public boolean registrar(Productos p) {
    String sql = "INSERT INTO Productos(codigoBarras, producto, unidadKit, costo, precio, departamentoId) VALUES(?,?,?,?,?,?)";
    try (Connection con = cn.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, p.getCodigoBarras());
        ps.setString(2, p.getProducto());

        // ← Aquí mapeas ‘U’/’K’ a “Unidad”/“Kit”
        String uk;
        if (p.getUnidadKit() == 'U') {
            uk = "Unidad";
        } else if (p.getUnidadKit() == 'K') {
            uk = "Kit";
        } else {
            throw new IllegalArgumentException(
                "Valor de unidadKit inválido: " + p.getUnidadKit());
        }
        ps.setString(3, uk);

        ps.setDouble(4, p.getCosto());
        ps.setDouble(5, p.getPrecio());
        ps.setInt   (6, p.getDepartamentoId());

        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}       
        
    
    public boolean eliminar(String codigoBarras) {
        String sql = "DELETE FROM Productos WHERE codigoBarras = ?";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigoBarras);
            return ps.executeUpdate() > 0;
        } catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }    
 
    
    public Productos buscarPorCodigo(String codigo) {
        String sql = "SELECT p.*, d.nombre AS departamento, p.stock " +
                     "FROM Productos p " +
                     "JOIN Departamentos d ON p.departamentoId = d.id " +
                     "WHERE p.codigoBarras = ?";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Productos p = new Productos();
                    p.setCodigoBarras(rs.getString("codigoBarras"));
                    p.setProducto(rs.getString("producto"));
                    p.setUnidadKit(rs.getString("unidadKit").charAt(0));
                    p.setCosto(rs.getDouble("costo"));
                    p.setPrecio(rs.getDouble("precio"));
                    p.setDepartamento(rs.getString("departamento"));
                    // si tu entidad tiene departamentoId y setters, puedes setearlo también:
                    p.setDepartamentoId(rs.getInt("departamentoId"));
                    p.setStock(rs.getInt("stock"));   // ← aquí se agregó el stock
                    return p;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    
    public Productos buscarPorCodigoConStock(String codigo) {
    String sql = 
      "SELECT p.*, d.nombre AS departamento, p.stock " +
      "FROM Productos p " +
      "JOIN Departamentos d ON p.departamentoId = d.id " +
      "WHERE p.codigoBarras = ?";
    try (Connection con = cn.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setString(1, codigo);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          Productos p = new Productos();
          p.setCodigoBarras(rs.getString("codigoBarras"));
          p.setProducto(rs.getString("producto"));
          p.setUnidadKit(rs.getString("unidadKit").charAt(0));
          p.setCosto(rs.getDouble("costo"));
          p.setPrecio(rs.getDouble("precio"));
          p.setDepartamento(rs.getString("departamento"));
          p.setStock(rs.getInt("stock"));
          return p;
        }
      }
        } catch (SQLException e) {
      e.printStackTrace();
        }
    return null;
    }    
    
        
    //Modifica el stock sumando delta (positivo o negativo) 
    public boolean actualizarStock(String codigo, int delta) {
        String sql = "UPDATE Productos SET stock = stock + ? WHERE codigoBarras = ?";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setString(2, codigo);
            return ps.executeUpdate() == 1;
        } catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    
        /**
     * Lista todos los productos, opcionalmente filtrados por departamentoId.
     * @param deptId Si es 0, devuelve todos; si >0, solo los de ese departamento.
     */
    public List<Productos> listarPorDepartamento(int deptId) {
        List<Productos> list = new ArrayList<>();
        String sql = "SELECT p.*, d.nombre AS departamento FROM Productos p "
                   + "JOIN Departamentos d ON p.departamentoId=d.id "
                   + (deptId>0 ? "WHERE p.departamentoId=? " : "")
                   + "ORDER BY p.producto";
        try (Connection con=cn.getConnection();
             PreparedStatement ps=con.prepareStatement(sql)) {
            if (deptId>0) ps.setInt(1, deptId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Productos p = new Productos();
                p.setCodigoBarras(rs.getString("codigoBarras"));
                p.setProducto(rs.getString("producto"));
                p.setUnidadKit(rs.getString("unidadKit").charAt(0));
                p.setCosto(rs.getDouble("costo"));
                p.setPrecio(rs.getDouble("precio"));
                p.setDepartamento(rs.getString("departamento"));
                p.setStock(rs.getInt("stock"));
                list.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
    
    
    
    
    // Devuelve el producto completo, o null si no existe
    /*public Productos buscarPorCodigo(String codigoBarras) {
        String sql = "SELECT * FROM Productos WHERE codigoBarras = ?";
        try (Connection c = cn.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, codigoBarras);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Productos p = new Productos();
                    p.setId(rs.getInt("id"));
                    p.setCodigoBarras(rs.getString("codigoBarras"));
                    p.setProducto(rs.getString("producto"));
                    p.setUnidadKit(rs.getString("unidadKit").charAt(0));
                    p.setCosto(rs.getDouble("costo"));
                    p.setPrecio(rs.getDouble("precio"));
                    p.setDepartamentoId(rs.getInt("departamentoId"));
                    p.setStock(rs.getInt("stock"));
                    return p;
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }*/
    
    
    

    // Resta stock tras la venta
    public boolean actualizarStock(int productoId, int nuevaCantidad) {
        String sql = "UPDATE Productos SET stock = ? WHERE id = ?";
        try (Connection c = cn.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, nuevaCantidad);
            ps.setInt(2, productoId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
























































/*public boolean registrar(Productos p) {
        String sql = "INSERT INTO Productos(codigoBarras, producto, unidadKit, costo, precio, departamentoId) VALUES(?,?,?,?,?,?)";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigoBarras());
            ps.setString(2, p.getProducto());
            ps.setString(3, String.valueOf(p.getUnidadKit())); // 'U' o 'K'
            ps.setDouble(4, p.getCosto());
            ps.setDouble(5, p.getPrecio());
            ps.setInt(6, p.getDepartamentoId());
            return ps.executeUpdate() > 0;
        } catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }*/