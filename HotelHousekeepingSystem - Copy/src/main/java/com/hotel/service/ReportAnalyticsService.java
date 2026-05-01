package com.hotel.service;

import com.hotel.model.CleaningLog;
import com.hotel.model.InventoryLog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportAnalyticsService {

    public static List<InventoryLog> getInventoryConsumption() {
        List<InventoryLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM inventory_logs ORDER BY timestamp DESC";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                logs.add(new InventoryLog(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity_change"),
                        rs.getString("action"),
                        rs.getString("timestamp")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public static void logInventoryAction(String itemName, int change, String action) {
        String sql = "INSERT INTO inventory_logs (item_name, quantity_change, action) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, itemName);
            pstmt.setInt(2, change);
            pstmt.setString(3, action);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
