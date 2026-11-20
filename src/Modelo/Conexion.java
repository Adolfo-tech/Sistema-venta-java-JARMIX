package Modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Conexion {
    private static final String DRIVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=J;encrypt=true;trustServerCertificate=true";
    private static final String USER = "Adolfo";
    private static final String PASSWORD = "10";

    public static Connection getConnection() {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            //JOptionPane.showMessageDialog(null, "Se conectó correctamente a la base de datos", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            return connection;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "No se conectó correctamente a la base de datos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return null; // O lanza la excepción según tu necesidad
        }
    }
}