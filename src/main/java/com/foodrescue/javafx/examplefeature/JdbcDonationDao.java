package com.foodrescue.javafx.examplefeature;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Direct JDBC DAO using {@link DataSource}, {@link Connection}, and parameterized
 * {@link PreparedStatement} queries for donation CRUD and category reporting.
 */
@Repository
public class JdbcDonationDao {

    private final DataSource dataSource;

    public JdbcDonationDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<Donation> findAll() throws SQLException {
        String sql = "SELECT id, food_name, category, quantity, donor, expiry_time, status "
                + "FROM donations ORDER BY id";
        List<Donation> results = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
        }
        return results;
    }

    public List<Donation> findByCategory(String category) throws SQLException {
        String sql = "SELECT id, food_name, category, quantity, donor, expiry_time, status "
                + "FROM donations WHERE LOWER(category) = LOWER(?) ORDER BY food_name";
        List<Donation> results = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public List<Donation> findByStatus(DonationStatus status) throws SQLException {
        String sql = "SELECT id, food_name, category, quantity, donor, expiry_time, status "
                + "FROM donations WHERE LOWER(status) = LOWER(?) ORDER BY id";
        List<Donation> results = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.getLabel());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public int insert(Donation donation) throws SQLException {
        String sql = "INSERT INTO donations (food_name, category, quantity, donor, expiry_time, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, donation.getFoodName());
            ps.setString(2, donation.getCategory());
            ps.setInt(3, donation.getQuantity());
            ps.setString(4, donation.getDonor());
            ps.setString(5, donation.getExpiryTime());
            ps.setString(6, donation.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    donation.setId(generatedId);
                    return generatedId;
                }
            }
        }
        return 0;
    }

    public int updateStatus(int id, DonationStatus status) throws SQLException {
        String sql = "UPDATE donations SET status = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.getLabel());
            ps.setInt(2, id);
            return ps.executeUpdate();
        }
    }

    public int deleteById(int id) throws SQLException {
        String sql = "DELETE FROM donations WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    /** Returns available stock totals grouped by category using a parameterized SQL aggregate. */
    public Map<String, Integer> getTotalAvailableQuantityByCategory() throws SQLException {
        String sql = "SELECT category, SUM(quantity) AS total_qty FROM donations "
                + "WHERE LOWER(status) = LOWER(?) GROUP BY category ORDER BY total_qty DESC";
        Map<String, Integer> totals = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, DonationStatus.AVAILABLE.getLabel());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totals.put(rs.getString("category"), rs.getInt("total_qty"));
                }
            }
        }
        return totals;
    }

    private static Donation mapRow(ResultSet rs) throws SQLException {
        Donation donation = new Donation(
                rs.getString("food_name"),
                rs.getString("category"),
                rs.getInt("quantity"),
                rs.getString("donor"),
                rs.getString("expiry_time")
        );
        donation.setId(rs.getInt("id"));
        donation.setStatus(rs.getString("status"));
        return donation;
    }
}
