package com.agrilink.demo.jdbc;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;
import java.util.UUID;

/**
 * Direct JDBC CRUD and manual transaction rollback demonstration using PreparedStatement.
 */
public class JdbcProductDao {
    private final String jdbcUrl;
    private final String user;
    private final String password;

    public JdbcProductDao(String jdbcUrl, String user, String password) {
        this.jdbcUrl = jdbcUrl;
        this.user = user;
        this.password = password;
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(jdbcUrl, user, password);
    }

    public void initDemoTable() {
        String sql = "CREATE TABLE IF NOT EXISTS demo_products (" +
                "id UUID PRIMARY KEY, name VARCHAR(140) NOT NULL, price NUMERIC(12,2) NOT NULL CHECK (price > 0), " +
                "quantity NUMERIC(12,3) NOT NULL)";
        try (Connection conn = open(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to initialize demo_products table: " + ex.getSQLState(), ex);
        }
    }

    public void insert(UUID id, String name, BigDecimal price, BigDecimal quantity) {
        String sql = "INSERT INTO demo_products (id, name, price, quantity) VALUES (?, ?, ?, ?)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            ps.setString(2, name);
            ps.setBigDecimal(3, price);
            ps.setBigDecimal(4, quantity);
            if (ps.executeUpdate() != 1) {
                throw new IllegalStateException("Expected 1 inserted row");
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("JDBC insert failed [SQLState=" + ex.getSQLState() + "]", ex);
        }
    }

    public Optional<BigDecimal> findPriceById(UUID id) {
        String sql = "SELECT price FROM demo_products WHERE id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getBigDecimal("price"));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("JDBC select failed [SQLState=" + ex.getSQLState() + "]", ex);
        }
    }

    public int updatePrice(UUID id, BigDecimal newPrice) {
        String sql = "UPDATE demo_products SET price = ? WHERE id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newPrice);
            ps.setObject(2, id);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("JDBC update failed [SQLState=" + ex.getSQLState() + "]", ex);
        }
    }

    public int deleteById(UUID id) {
        String sql = "DELETE FROM demo_products WHERE id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, id);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("JDBC delete failed [SQLState=" + ex.getSQLState() + "]", ex);
        }
    }

    /**
     * Demonstrates atomic rollback when the second statement in a manual transaction fails.
     */
    public void demonstrateRollback(UUID firstId, UUID failingSecondId) {
        String sql = "INSERT INTO demo_products (id, name, price, quantity) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        boolean originalAutoCommit = true;
        try {
            conn = open();
            originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sql)) {
                ps1.setObject(1, firstId);
                ps1.setString(2, "Rollback Test Maize");
                ps1.setBigDecimal(3, new BigDecimal("4200.00"));
                ps1.setBigDecimal(4, new BigDecimal("10.000"));
                ps1.executeUpdate();
            }

            // Force CHECK (price > 0) violation on the second insert
            try (PreparedStatement ps2 = conn.prepareStatement(sql)) {
                ps2.setObject(1, failingSecondId);
                ps2.setString(2, "Invalid Price Item");
                ps2.setBigDecimal(3, new BigDecimal("-10.00"));
                ps2.setBigDecimal(4, new BigDecimal("5.000"));
                ps2.executeUpdate();
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {}
            }
            throw new IllegalStateException("Rolled back transaction cleanly [SQLState=" + ex.getSQLState() + "]", ex);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(originalAutoCommit);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }
}
