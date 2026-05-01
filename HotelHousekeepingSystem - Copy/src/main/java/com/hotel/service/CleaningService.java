package com.hotel.service;

import com.hotel.model.CleaningLog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CleaningService {

    public static List<CleaningLog> getAllCleaningLogs() {
        List<CleaningLog> logs = new ArrayList<>();
        String sql = "SELECT * FROM cleaning_logs ORDER BY timestamp DESC";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                logs.add(new CleaningLog(
                        rs.getInt("id"),
                        rs.getString("room_number"),
                        rs.getString("staff_name"),
                        rs.getString("action"),
                        rs.getInt("duration_minutes"),
                        rs.getString("timestamp")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return logs;
    }

    public static void logCleaning(String roomNumber, String staffName, int duration) {
        String sql = "INSERT INTO cleaning_logs (room_number, staff_name, action, duration_minutes) VALUES (?, ?, 'Cleaned', ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomNumber);
            pstmt.setString(2, staffName);
            pstmt.setInt(3, duration);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static double getAverageCleaningTime() {
        String sql = "SELECT AVG(duration_minutes) FROM cleaning_logs";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
}
