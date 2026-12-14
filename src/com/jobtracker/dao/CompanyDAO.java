package com.jobtracker.dao;

import com.jobtracker.db.DBConnection;
import com.jobtracker.exception.DatabaseException;
import com.jobtracker.model.Company;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CompanyDAO {

    public int add(Company company) throws DatabaseException {
        String sql = "INSERT INTO companies (name, location) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, company.getName());
            ps.setString(2, company.getLocation());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    company.setId(id);
                    return id;
                }
            }
            throw new DatabaseException("Company was inserted but no id was returned.");
        } catch (SQLException e) {
            throw new DatabaseException("Could not add company: " + e.getMessage(), e);
        }
    }

    public Company findByName(String name) throws DatabaseException {
        String sql = "SELECT id, name, location FROM companies WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Company(rs.getInt("id"), rs.getString("name"), rs.getString("location"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not look up company: " + e.getMessage(), e);
        }
    }

    public List<Company> getAll() throws DatabaseException {
        String sql = "SELECT id, name, location FROM companies ORDER BY name";
        List<Company> companies = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                companies.add(new Company(rs.getInt("id"), rs.getString("name"), rs.getString("location")));
            }
            return companies;
        } catch (SQLException e) {
            throw new DatabaseException("Could not load companies: " + e.getMessage(), e);
        }
    }
}