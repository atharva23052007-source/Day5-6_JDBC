package com.day6practice;
import java.sql.*;
public final class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/day6_practice";
    private static final String USER = System.getenv("DB_USER");
private static final String PASSWORD = System.getenv("DB_PASSWORD");
    private DBConnection() {}
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
