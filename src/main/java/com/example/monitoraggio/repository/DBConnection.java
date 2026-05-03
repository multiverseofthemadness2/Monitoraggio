package com.example.monitoraggio.repository;


import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        String connectionURL = "jdbc:mysql://localhost:3306/gestione_distributori?serverTimezone=Europe/Rome";
        Connection connection;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(connectionURL, "root", "interprincipe22");
        } catch (Exception exc) {
            connection = null;
        }
        return connection;
    }
}

