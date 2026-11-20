package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartamentoDAO {
    private final Conexion cn = new Conexion();

    public boolean registrar(Departamento d) {
        String sql = "INSERT INTO Departamentos(nombre) VALUES(?)";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getNombre());
            return ps.executeUpdate() > 0;
        } catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /*public boolean eliminar(String nombre) {
        String sql = "DELETE FROM Departamentos WHERE nombre = ?";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            return ps.executeUpdate() > 0;
        } catch(SQLException e) {
            e.printStackTrace();
            return false;
        }
    }*/
        
    public boolean eliminar(String nombre) {
        String sql = "DELETE FROM Departamentos WHERE LOWER(nombre) = ?";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre.toLowerCase());
            int filas = ps.executeUpdate();
            return filas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

       

    public List<Departamento> listar() {
        List<Departamento> list = new ArrayList<>();
        String sql = "SELECT * FROM Departamentos ORDER BY id";
        try (Connection con = cn.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                list.add(new Departamento(
                    rs.getInt("id"),
                    rs.getString("nombre")
                ));
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}