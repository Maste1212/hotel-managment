package com.hotel.service;

import com.hotel.model.Booking;
import com.hotel.model.Room;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingService {

    public static List<Room> getAvailableRooms(LocalDate start, LocalDate end) {
        List<Room> availableRooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms r WHERE r.room_number NOT IN (" +
                     "  SELECT room_number FROM bookings " +
                     "  WHERE (check_in < ? AND check_out > ?)" +
                     ") AND r.status = 'Clean'"; 
        
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, end.toString());
            pstmt.setString(2, start.toString());
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                availableRooms.add(new Room(
                    rs.getInt("id"),
                    rs.getString("room_number"),
                    rs.getString("status"),
                    rs.getString("occupancy"),
                    rs.getString("assigned_staff")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return availableRooms;
    }

    public static boolean createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (room_number, guest_name, guest_address, guest_phone, assigned_staff, check_in, check_out, status, `guest_email`, `nationality`, `id_number`, `adults`, `children`, `total_amount`, `special_requests`, `vip_status`) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, booking.getRoomNumber());
            pstmt.setString(2, booking.getGuestName());
            pstmt.setString(3, booking.getGuestAddress());
            pstmt.setString(4, booking.getGuestPhone());
            pstmt.setString(5, booking.getAssignedStaff());
            pstmt.setString(6, booking.getCheckIn().toString());
            pstmt.setString(7, booking.getCheckOut().toString());
            pstmt.setString(8, booking.getStatus());
            pstmt.setString(9, booking.getGuestEmail());
            pstmt.setString(10, booking.getNationality());
            pstmt.setString(11, booking.getIdNumber());
            pstmt.setInt(12, booking.getAdults());
            pstmt.setInt(13, booking.getChildren());
            pstmt.setDouble(14, booking.getTotalAmount());
            pstmt.setString(15, booking.getSpecialRequests());
            pstmt.setBoolean(16, booking.isVipStatus());
            
            int affected = pstmt.executeUpdate();
            
            if (booking.getCheckIn().equals(LocalDate.now())) {
                updateRoomOccupancy(booking.getRoomNumber(), "Occupied");
            }
            
            return affected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY check_in DESC";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                list.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Booking> getBookingsByStaff(String staffName) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE assigned_staff = ? ORDER BY check_in DESC";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, staffName);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToBooking(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private static Booking mapResultSetToBooking(ResultSet rs) throws SQLException {
        return new Booking(
            rs.getInt("id"),
            rs.getString("room_number"),
            rs.getString("guest_name"),
            rs.getString("guest_address"),
            rs.getString("guest_phone"),
            rs.getString("assigned_staff"),
            LocalDate.parse(rs.getString("check_in")),
            LocalDate.parse(rs.getString("check_out")),
            rs.getString("status"),
            rs.getString("guest_email"),
            rs.getString("nationality"),
            rs.getString("id_number"),
            rs.getInt("adults"),
            rs.getInt("children"),
            rs.getDouble("total_amount"),
            rs.getString("special_requests"),
            rs.getBoolean("vip_status")
        );
    }

    public static boolean updateBookingAssignment(int bookingId, String staffName) {
        String sql = "UPDATE bookings SET assigned_staff = ? WHERE id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, staffName);
            pstmt.setInt(2, bookingId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteBooking(int id) {
        String sql = "DELETE FROM bookings WHERE id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static void updateRoomOccupancy(String roomNumber, String occupancy) {
        String sql = "UPDATE rooms SET occupancy = ? WHERE room_number = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, occupancy);
            pstmt.setString(2, roomNumber);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
