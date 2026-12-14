package dentalclinic.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String username = "root";
    private static final String password = "1234";
    private static final String url = "jdbc:mysql://localhost:3306/projectdentalclinic";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}