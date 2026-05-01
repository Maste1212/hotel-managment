package com.hotel.service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserActivityService {

    public static void logLogin(String username, String role) {
        String sql = "INSERT INTO user_activity (username, role, action) VALUES (?, ?, 'LOGIN')";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, role);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int getDailyUserCount() {
        String sql = "SELECT COUNT(DISTINCT username) FROM user_activity WHERE date(timestamp) = date('now')";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static List<String[]> getDailyUsers() {
        List<String[]> users = new ArrayList<>();
        String sql = "SELECT DISTINCT username, role, timestamp FROM user_activity WHERE date(timestamp) = date('now') ORDER BY timestamp DESC";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(new String[]{
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("timestamp")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }
}
