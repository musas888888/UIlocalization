package com.example.bmi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class  Db {
    private static final String URL  = "jdbc:mariadb://localhost:3307/bmiapp"; // sama nimi kuin yllä
    private static final String USER = "appuser";
    private static final String PASS = "StrongPass123!";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}

