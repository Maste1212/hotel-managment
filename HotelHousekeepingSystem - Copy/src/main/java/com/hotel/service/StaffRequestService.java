package com.hotel.service;

import com.hotel.model.StaffRequest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffRequestService {

    public static List<StaffRequest> getAllRequests() {
        List<StaffRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM staff_requests ORDER BY created_at DESC";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new StaffRequest(
                        rs.getInt("id"),
                        rs.getString("staff_name"),
                        rs.getString("category"),
                        rs.getString("message"),
                        rs.getString("admin_response"),
                        rs.getString("status"),
                        rs.getString("created_at"),
                        rs.getString("sender_role"),
                        rs.getString("recipient_role"),
                        rs.getString("handled_by"),
                        rs.getString("feedback"),
                        rs.getInt("rating")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<StaffRequest> getRequestsForRecipient(String role) {
        List<StaffRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM staff_requests WHERE recipient_role = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new StaffRequest(
                            rs.getInt("id"),
                            rs.getString("staff_name"),
                            rs.getString("category"),
                            rs.getString("message"),
                            rs.getString("admin_response"),
                            rs.getString("status"),
                            rs.getString("created_at"),
                            rs.getString("sender_role"),
                            rs.getString("recipient_role"),
                            rs.getString("handled_by"),
                            rs.getString("feedback"),
                            rs.getInt("rating")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<StaffRequest> getRequestsBySender(String senderId, String role) {
        List<StaffRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM staff_requests WHERE staff_name = ? AND sender_role = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, senderId);
            pstmt.setString(2, role);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new StaffRequest(
                            rs.getInt("id"),
                            rs.getString("staff_name"),
                            rs.getString("category"),
                            rs.getString("message"),
                            rs.getString("admin_response"),
                            rs.getString("status"),
                            rs.getString("created_at"),
                            rs.getString("sender_role"),
                            rs.getString("recipient_role"),
                            rs.getString("handled_by"),
                            rs.getString("feedback"),
                            rs.getInt("rating")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void submitRequest(String senderId, String senderRole, String recipientRole, String category, String message) {
        String sql = "INSERT INTO staff_requests (staff_name, sender_role, recipient_role, category, message) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, senderId);
            pstmt.setString(2, senderRole);
            pstmt.setString(3, recipientRole);
            pstmt.setString(4, category);
            pstmt.setString(5, message);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateResponse(int requestId, String response, String status, String handledBy) {
        String sql = "UPDATE staff_requests SET admin_response = ?, status = ?, handled_by = ? WHERE id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, response);
            pstmt.setString(2, status);
            pstmt.setString(3, handledBy);
            pstmt.setInt(4, requestId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void submitFeedback(int requestId, String feedback, int rating) {
        String sql = "UPDATE staff_requests SET feedback = ?, rating = ? WHERE id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, feedback);
            pstmt.setInt(2, rating);
            pstmt.setInt(3, requestId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteRequest(int requestId) {
        String sql = "DELETE FROM staff_requests WHERE id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, requestId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
