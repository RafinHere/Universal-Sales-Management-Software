package com.rafin.salesmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String HOST = System.getenv().getOrDefault("DB_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "3306");
    private static final String DB = System.getenv().getOrDefault("DB_NAME", "universal_sales_db");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "");

    private static String url(String database) {
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + database
                + "?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(DB), USER, PASSWORD);
    }

    public static void initialize() throws SQLException {
        try (Connection c = DriverManager.getConnection(url(""), USER, PASSWORD);
             Statement s = c.createStatement()) {
            s.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + DB + "`");
        }
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS products ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(150) NOT NULL,"
                    + "category VARCHAR(100) NOT NULL, price DECIMAL(10,2) NOT NULL,"
                    + "quantity INT NOT NULL DEFAULT 0, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS sales ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, product_id INT NOT NULL,"
                    + "product_name VARCHAR(150) NOT NULL, quantity INT NOT NULL,"
                    + "unit_price DECIMAL(10,2) NOT NULL, total_amount DECIMAL(10,2) NOT NULL,"
                    + "sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "CONSTRAINT fk_sales_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT)");
        }
    }
}
