package com.hotel.service;

import com.hotel.model.MaintenanceLog;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceService {

    public static List<MaintenanceLog> getAllLogs() {
        List<MaintenanceLog> list = new ArrayList<>();
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM maintenance_logs")) {

            while (rs.next()) {
                list.add(new MaintenanceLog(
                        rs.getInt("id"),
                        rs.getString("room_number"),
                        rs.getString("issue"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void addMaintenanceLog(String roomNumber, String issue, String status) {
        try (Connection conn = DatabaseService.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement("INSERT INTO maintenance_logs (room_number, issue, status) VALUES (?, ?, ?)")) {
            pstmt.setString(1, roomNumber);
            pstmt.setString(2, issue);
            pstmt.setString(3, status);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteMaintenanceLog(int id) {
        try (Connection conn = DatabaseService.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement("DELETE FROM maintenance_logs WHERE id = ?")) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateMaintenanceLog(MaintenanceLog log) {
        try (Connection conn = DatabaseService.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement("UPDATE maintenance_logs SET room_number = ?, issue = ?, status = ? WHERE id = ?")) {
            pstmt.setString(1, log.getRoomNumber());
            pstmt.setString(2, log.getIssue());
            pstmt.setString(3, log.getStatus());
            pstmt.setInt(4, log.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
