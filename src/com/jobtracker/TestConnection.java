package com.jobtracker;

import com.jobtracker.db.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnection {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM applications")) {
            rs.next();
            System.out.println("Connected! Applications in DB: " + rs.getInt(1));
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}