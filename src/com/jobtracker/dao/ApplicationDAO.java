package com.jobtracker.dao;

import com.jobtracker.db.DBConnection;
import com.jobtracker.exception.DatabaseException;
import com.jobtracker.model.JobApplication;
import com.jobtracker.model.Status;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApplicationDAO {

    private static final String BASE_SELECT =
            "SELECT a.id, a.company_id, c.name AS company_name, a.role, a.status, " +
                    "a.applied_date, a.notes " +
                    "FROM applications a JOIN companies c ON a.company_id = c.id ";

    public int add(JobApplication app) throws DatabaseException {
        String sql = "INSERT INTO applications (company_id, role, status, applied_date, notes) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, app.getCompanyId());
            ps.setString(2, app.getRole());
            ps.setString(3, app.getStatus().name());
            ps.setDate(4, Date.valueOf(app.getAppliedDate()));
            ps.setString(5, app.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    app.setId(keys.getInt(1));
                    return app.getId();
                }
            }
            throw new DatabaseException("Application was inserted but no id was returned.");
        } catch (SQLException e) {
            throw new DatabaseException("Could not add application: " + e.getMessage(), e);
        }
    }

    public List<JobApplication> getAll() throws DatabaseException {
        return query(BASE_SELECT + "ORDER BY a.applied_date DESC, a.id DESC", null);
    }

    public List<JobApplication> getByStatus(Status status) throws DatabaseException {
        return query(BASE_SELECT + "WHERE a.status = ? ORDER BY a.applied_date DESC", status.name());
    }

    public boolean updateStatus(int id, Status status) throws DatabaseException {
        String sql = "UPDATE applications SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not update application: " + e.getMessage(), e);
        }
    }

    public boolean delete(int id) throws DatabaseException {
        String sql = "DELETE FROM applications WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete application: " + e.getMessage(), e);
        }
    }

    public Map<String, Integer> countByStatus() throws DatabaseException {
        String sql = "SELECT status, COUNT(*) AS total FROM applications " +
                "GROUP BY status ORDER BY total DESC";
        return countQuery(sql);
    }

    public Map<String, Integer> countByCompany() throws DatabaseException {
        String sql = "SELECT c.name AS label, COUNT(a.id) AS total " +
                "FROM companies c LEFT JOIN applications a ON c.id = a.company_id " +
                "GROUP BY c.id, c.name ORDER BY total DESC, c.name";
        return countQuery(sql);
    }

    private List<JobApplication> query(String sql, String param) throws DatabaseException {
        List<JobApplication> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Could not load applications: " + e.getMessage(), e);
        }
    }

    private Map<String, Integer> countQuery(String sql) throws DatabaseException {
        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString(1), rs.getInt(2));
            }
            return result;
        } catch (SQLException e) {
            throw new DatabaseException("Could not generate report: " + e.getMessage(), e);
        }
    }

    private JobApplication mapRow(ResultSet rs) throws SQLException {
        return new JobApplication(
                rs.getInt("id"),
                rs.getInt("company_id"),
                rs.getString("company_name"),
                rs.getString("role"),
                Status.valueOf(rs.getString("status")),
                rs.getDate("applied_date").toLocalDate(),
                rs.getString("notes"));
    }
}