package org.example;
import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConnector {
    public static Connection connect() throws Exception {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/shop_db",
                "root","makoto699qwllhz");
    }
}