package com.lager.service;

import com.lager.model.HardwareItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) Pattern.
 * Diese Klasse führt die eigentlichen SQL-Operationen durch.
 */
public class WarehouseDAO {

    public int createItem(HardwareItem item) throws SQLException {
        String sql = "INSERT INTO hardware(name, category, location, quantity) VALUES(?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.connect();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, item.getName());
            pstmt.setString(2, item.getCategory());
            pstmt.setString(3, item.getLocation());
            pstmt.setInt(4, item.getQuantity());

            int affected = pstmt.executeUpdate();
            if (affected == 0) {
                return -1;
            }

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            // SQLite fallback (falls getGeneratedKeys() leer bleibt)
            try (Statement s = conn.createStatement();
                    ResultSet rs = s.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

            return -1;
        }
    }

    public List<HardwareItem> findAllItems() throws SQLException {
        String sql = "SELECT id, name, category, location, quantity FROM hardware ORDER BY id ASC";
        List<HardwareItem> items = new ArrayList<>();

        try (Connection conn = DatabaseManager.connect();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                HardwareItem item = new HardwareItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getInt("quantity"));
                items.add(item);
            }
        }
        return items;
    }

    public HardwareItem findById(int id) throws SQLException {
        String sql = "SELECT id, name, category, location, quantity FROM hardware WHERE id = ?";

        try (Connection conn = DatabaseManager.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new HardwareItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getInt("quantity"));
            }
        }
    }

    public boolean updateItem(HardwareItem item) throws SQLException {
        String sql = "UPDATE hardware SET name = ?, category = ?, location = ?, quantity = ? WHERE id = ?";

        try (Connection conn = DatabaseManager.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setString(3, item.getLocation());
            ps.setInt(4, item.getQuantity());
            ps.setInt(5, item.getId());

            int affected = ps.executeUpdate();
            return affected == 1;
        }
    }

    public boolean deleteItem(int id) throws SQLException {
        String sql = "DELETE FROM hardware WHERE id = ?";

        try (Connection conn = DatabaseManager.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            return affected == 1;
        }
    }
}
