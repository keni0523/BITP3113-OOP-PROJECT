package controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/wattage_estimator_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String generateNextId(String tableName, String columnName, String prefix) {
        String sql = "SELECT MAX(" + columnName + ") FROM " + tableName;
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next() && rs.getString(1) != null) {
                String lastId = rs.getString(1);
                int number = Integer.parseInt(lastId.substring(prefix.length()));
                return String.format("%s%03d", prefix, number + 1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prefix + "001";
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Connected to wattage_estimator_db successfully!");
        } catch (SQLException e) {
            System.out.println("Connection Error: " + e.getMessage());
        }
    }
}