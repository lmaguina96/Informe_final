package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL = "jdbc:mysql://localhost:3306/vetsys_db?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // ASEGÚRATE DE QUE TU MÉTODO SE VEA EXACTAMENTE ASÍ:
    // public static Connection getConnection()
    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
}