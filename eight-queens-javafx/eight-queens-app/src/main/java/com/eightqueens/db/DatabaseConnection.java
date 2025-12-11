package com.eightqueens.db;
import java.sql.Connection;
import java.sql.DriverManager;
public class DatabaseConnection {
 private static final String URL = "jdbc:mysql://localhost:3306/eight_queens?serverTimezone=UTC";
 private static final String USER = "root";
 private static final String PASSWORD = "root"; // Wamp default
 public static Connection getConnection() {
 try {
 return DriverManager.getConnection(URL, USER, PASSWORD);
 } catch (Exception e) {
 e.printStackTrace();
 return null;
 }
 }
}