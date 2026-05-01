package com.hotel.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class ImportService {

    public static int importSupplyOrders(File csvFile) throws Exception {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile));
             Connection conn = DatabaseService.getConnection()) {
            
            String line = br.readLine(); // skip header
            String sql = "INSERT OR IGNORE INTO inventory (item_name, quantity, threshold) VALUES (?, ?, ?)";
            
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if(values.length >= 3) {
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        pstmt.setString(1, values[0].trim());
                        pstmt.setInt(2, Integer.parseInt(values[1].trim()));
                        pstmt.setInt(3, Integer.parseInt(values[2].trim()));
                        count += pstmt.executeUpdate();
                    }
                }
            }
        }
        return count;
    }

    public static int importGuestRequests(File csvFile) throws Exception {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile));
             Connection conn = DatabaseService.getConnection()) {
            
            String line = br.readLine(); // skip header
            // Map to staff_requests: sender_role is USER, recipient_role is STAFF
            String sql = "INSERT INTO staff_requests (staff_name, sender_role, recipient_role, category, message, status) VALUES (?, ?, ?, ?, ?, ?)";
            
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if(values.length >= 3) {
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        pstmt.setString(1, "Guest (Room " + values[0].trim() + ")"); // Staff name field used as identifier
                        pstmt.setString(2, "USER");
                        pstmt.setString(3, "STAFF");
                        pstmt.setString(4, "Special Request");
                        pstmt.setString(5, values[1].trim()); // The message/request
                        pstmt.setString(6, values[2].trim()); // Status (e.g., Pending)
                        count += pstmt.executeUpdate();
                    }
                }
            }
        }
        return count;
    }

    public static int importStaffAssignments(File csvFile) throws Exception {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile));
             Connection conn = DatabaseService.getConnection()) {
            
            String line = br.readLine(); // skip header
            String sql = "UPDATE rooms SET assigned_staff = ? WHERE room_number = ?";
            
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if(values.length >= 2) {
                    try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                        pstmt.setString(1, values[1].trim()); // Staff name
                        pstmt.setString(2, values[0].trim()); // Room Number
                        count += pstmt.executeUpdate();
                    }
                }
            }
        }
        return count;
    }
}
