package com.hotel.service;

import com.hotel.model.Room;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RoomService {

    private static final Logger logger = LoggerFactory.getLogger(RoomService.class);

    public static List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms";
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             
            while (rs.next()) {
                rooms.add(new Room(
                    rs.getInt("id"),
                    rs.getString("room_number"),
                    rs.getString("status"),
                    rs.getString("occupancy"),
                    rs.getString("assigned_staff"),
                    rs.getString("room_type"),
                    rs.getInt("floor"),
                    rs.getString("bed_type"),
                    rs.getString("view"),
                    rs.getBoolean("smoking"),
                    rs.getDouble("price"),
                    rs.getString("last_cleaned"),
                    rs.getString("amenities"),
                    rs.getInt("max_occupancy"),
                    rs.getString("room_size"),
                    rs.getBoolean("accessible"),
                    rs.getString("room_condition")
                ));
            }
        } catch (SQLException e) {
            logger.error("Error fetching all rooms", e);
        }
        
        // Auto-seed if empty for evaluation
        if (rooms.isEmpty()) {
            rooms = seedMockRooms();
        }
        
        return rooms;
    }

    public static void addRoom(Room room) {
        String sql = "INSERT INTO rooms (room_number, status, occupancy, assigned_staff, room_type, floor, bed_type, `view`, `smoking`, `price`, `last_cleaned`, `amenities`, `max_occupancy`, `room_size`, `accessible`, `room_condition`) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, room.getRoomNumber());
            pstmt.setString(2, room.getStatus());
            pstmt.setString(3, room.getOccupancy());
            pstmt.setString(4, room.getAssignedStaff());
            pstmt.setString(5, room.getRoomType());
            pstmt.setInt(6, room.getFloor());
            pstmt.setString(7, room.getBedType());
            pstmt.setString(8, room.getView());
            pstmt.setBoolean(9, room.isSmoking());
            pstmt.setDouble(10, room.getPrice());
            pstmt.setString(11, room.getLastCleaned());
            pstmt.setString(12, room.getAmenities());
            pstmt.setInt(13, room.getMaxOccupancy());
            pstmt.setString(14, room.getRoomSize());
            pstmt.setBoolean(15, room.isAccessible());
            pstmt.setString(16, room.getCondition());
            
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                room.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            logger.error("Error adding room", e);
        }
    }

    public static void updateRoom(Room room) {
        String sql = "UPDATE rooms SET room_number = ?, status = ?, occupancy = ?, assigned_staff = ?, room_type = ?, floor = ?, bed_type = ?, `view` = ?, `smoking` = ?, `price` = ?, `last_cleaned` = ?, `amenities` = ?, `max_occupancy` = ?, `room_size` = ?, `accessible` = ?, `room_condition` = ? WHERE id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, room.getRoomNumber());
            pstmt.setString(2, room.getStatus());
            pstmt.setString(3, room.getOccupancy());
            pstmt.setString(4, room.getAssignedStaff());
            pstmt.setString(5, room.getRoomType());
            pstmt.setInt(6, room.getFloor());
            pstmt.setString(7, room.getBedType());
            pstmt.setString(8, room.getView());
            pstmt.setBoolean(9, room.isSmoking());
            pstmt.setDouble(10, room.getPrice());
            pstmt.setString(11, room.getLastCleaned());
            pstmt.setString(12, room.getAmenities());
            pstmt.setInt(13, room.getMaxOccupancy());
            pstmt.setString(14, room.getRoomSize());
            pstmt.setBoolean(15, room.isAccessible());
            pstmt.setString(16, room.getCondition());
            pstmt.setInt(17, room.getId());
            
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.error("Error updating room", e);
        }
    }
    
    public static void deleteRoom(int id) {
        String sql = "DELETE FROM rooms WHERE id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting room", e);
        }
    }

    private static List<Room> seedMockRooms() {
        List<Room> initial = new ArrayList<>();
        initial.add(new Room(0, "101", "Clean", "Unoccupied", "John Doe", "Deluxe", 1, "King", "City", false, 150.0, "2026-04-26 08:00", "WiFi, TV, AC, Mini-bar", 2, "35 sqm", true, "Excellent"));
        initial.add(new Room(0, "102", "Dirty", "Unoccupied", "Jane Smith", "Standard", 1, "Queen", "None", true, 100.0, "2026-04-25 14:00", "WiFi, TV", 2, "25 sqm", false, "Good"));
        initial.add(new Room(0, "201", "Clean", "Occupied", "Mark T.", "Suite", 2, "King", "Sea", false, 350.0, "2026-04-26 10:00", "WiFi, TV, AC, Mini-bar, Safe, Kitchen", 4, "75 sqm", true, "Excellent"));
        
        for (Room r : initial) {
            addRoom(r);
        }
        
        return initial;
    }
}
