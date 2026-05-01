package com.hotel.service;

import com.hotel.model.User;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    public static void seedDefaultAdmin() {
        try (Connection conn = DatabaseService.getConnection()) {
            String checkSql = "SELECT count(*) FROM users WHERE role = 'ADMIN'";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) return;
            }

            String insertSql = "INSERT INTO users (username, password_hash, role, full_name, email, employee_id) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, ADMIN_USERNAME);
                insertStmt.setString(2, BCrypt.hashpw(ADMIN_PASSWORD, BCrypt.gensalt()));
                insertStmt.setString(3, "ADMIN");
                insertStmt.setString(4, "System Administrator");
                insertStmt.setString(5, "admin@hotel.com");
                insertStmt.setString(6, "ADM-001");
                insertStmt.executeUpdate();
            }
        } catch (SQLException e) {
            logger.error("Error seeding default admin", e);
        }
    }

    public static User authenticate(String username, String plaintextPassword) {
        try (Connection conn = DatabaseService.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String hash = rs.getString("password_hash");
                        if (BCrypt.checkpw(plaintextPassword, hash)) {
                            return mapResultSetToUser(rs);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error authenticating user", e);
        }
        return null;
    }

    /**
     * Legacy registration for generic roles. 
     * ADMIN and STAFF roles are blocked from self-registration.
     */
    public static boolean registerUser(String username, String password, String role) {
        if ("ADMIN".equalsIgnoreCase(role) || "STAFF".equalsIgnoreCase(role)) return false;
        
        User newUser = new User(0, username, role);
        return registerStaff(newUser, password); 
    }

    public static boolean registerStaff(User user, String password) {
        if ("ADMIN".equalsIgnoreCase(user.getRole())) return false;

        try (Connection conn = DatabaseService.getConnection()) {
            String insertSql = "INSERT INTO users (username, password_hash, role, full_name, email, phone, employee_id, shift, specialization, salary, joining_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, BCrypt.hashpw(password, BCrypt.gensalt()));
                pstmt.setString(3, "STAFF");
                pstmt.setString(4, user.getFullName());
                pstmt.setString(5, user.getEmail());
                pstmt.setString(6, user.getPhone());
                pstmt.setString(7, user.getEmployeeId());
                pstmt.setString(8, user.getShift());
                pstmt.setString(9, user.getSpecialization());
                pstmt.setDouble(10, user.getSalary());
                pstmt.setString(11, user.getJoiningDate());
                return pstmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            logger.error("Error registering staff", e);
        }
        return false;
    }

    public static List<String> getStaffUsernames() {
        List<String> staff = new ArrayList<>();
        String sql = "SELECT username FROM users WHERE role = 'STAFF'";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) staff.add(rs.getString("username"));
        } catch (SQLException e) {
            logger.error("Error fetching staff usernames", e);
        }
        return staff;
    }

    public static List<User> getAllStaffUsers() {
        List<User> staff = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'STAFF'";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) staff.add(mapResultSetToUser(rs));
        } catch (SQLException e) {
            logger.error("Error fetching all staff users", e);
        }
        return staff;
    }

    private static User mapResultSetToUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("role"),
            rs.getString("full_name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("employee_id"),
            rs.getString("shift"),
            rs.getString("specialization"),
            rs.getDouble("salary"),
            rs.getString("joining_date")
        );
    }

    public static boolean deleteUser(int id) {
        String sql = "DELETE FROM users WHERE id = ? AND role != 'ADMIN'";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting user", e);
            return false;
        }
    }
}
