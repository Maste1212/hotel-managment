package com.hotel.service;

import com.hotel.model.Inventory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryService {

    public static List<Inventory> getAllInventory() {
        List<Inventory> list = new ArrayList<>();
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM inventory")) {

            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Inventory> getLowInventory() {
        List<Inventory> list = new ArrayList<>();
        try (Connection conn = DatabaseService.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM inventory WHERE quantity <= threshold")) {

            while (rs.next()) {
                list.add(mapResultSetToInventory(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private static Inventory mapResultSetToInventory(ResultSet rs) throws SQLException {
        return new Inventory(
                rs.getInt("id"),
                rs.getString("item_name"),
                rs.getInt("quantity"),
                rs.getInt("threshold"),
                rs.getString("category"),
                rs.getString("type"),
                rs.getString("usage_info"),
                rs.getString("lifespan"),
                rs.getBoolean("repairable"),
                rs.getBoolean("rebuildable"),
                rs.getString("unit"),
                rs.getDouble("price"),
                rs.getString("sku"),
                rs.getString("supplier"),
                rs.getString("expiry_date"),
                rs.getString("storage_location"),
                rs.getInt("min_order_qty"),
                rs.getInt("lead_time"),
                rs.getBoolean("is_hazardous")
        );
    }

    public static void addInventory(Inventory inv) {
        String sql = "INSERT INTO inventory (item_name, quantity, threshold, category, type, usage_info, lifespan, repairable, rebuildable, `unit`, `price`, `sku`, `supplier`, `expiry_date`, `storage_location`, `min_order_qty`, `lead_time`, `is_hazardous`) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, inv.getItemName());
            pstmt.setInt(2, inv.getQuantity());
            pstmt.setInt(3, inv.getThreshold());
            pstmt.setString(4, inv.getCategory());
            pstmt.setString(5, inv.getType());
            pstmt.setString(6, inv.getUsage());
            pstmt.setString(7, inv.getLifespan());
            pstmt.setBoolean(8, inv.isRepairable());
            pstmt.setBoolean(9, inv.isRebuildable());
            pstmt.setString(10, inv.getUnit());
            pstmt.setDouble(11, inv.getPrice());
            pstmt.setString(12, inv.getSku());
            pstmt.setString(13, inv.getSupplier());
            pstmt.setString(14, inv.getExpiryDate());
            pstmt.setString(15, inv.getLocation());
            pstmt.setInt(16, inv.getMinOrderQty());
            pstmt.setInt(17, inv.getLeadTime());
            pstmt.setBoolean(18, inv.isHazardous());
            
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                inv.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Legacy method for backward compatibility
    public static void addInventory(String itemName, int quantity, int threshold, 
                                   String category, String type, String usage, String lifespan, 
                                   boolean repairable, boolean rebuildable, String unit, double price) {
        addInventory(new Inventory(0, itemName, quantity, threshold, category, type, usage, lifespan, repairable, rebuildable, unit, price));
    }

    public static void deleteInventory(int id) {
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM inventory WHERE id = ?")) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateInventory(Inventory inv) {
        String sql = "UPDATE inventory SET item_name = ?, quantity = ?, threshold = ?, " +
                     "category = ?, type = ?, usage_info = ?, lifespan = ?, " +
                     "repairable = ?, rebuildable = ?, `unit` = ?, `price` = ?, " +
                     "`sku` = ?, `supplier` = ?, `expiry_date` = ?, `storage_location` = ?, " +
                     "`min_order_qty` = ?, `lead_time` = ?, `is_hazardous` = ? WHERE id = ?";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, inv.getItemName());
            pstmt.setInt(2, inv.getQuantity());
            pstmt.setInt(3, inv.getThreshold());
            pstmt.setString(4, inv.getCategory());
            pstmt.setString(5, inv.getType());
            pstmt.setString(6, inv.getUsage());
            pstmt.setString(7, inv.getLifespan());
            pstmt.setBoolean(8, inv.isRepairable());
            pstmt.setBoolean(9, inv.isRebuildable());
            pstmt.setString(10, inv.getUnit());
            pstmt.setDouble(11, inv.getPrice());
            pstmt.setString(12, inv.getSku());
            pstmt.setString(13, inv.getSupplier());
            pstmt.setString(14, inv.getExpiryDate());
            pstmt.setString(15, inv.getLocation());
            pstmt.setInt(16, inv.getMinOrderQty());
            pstmt.setInt(17, inv.getLeadTime());
            pstmt.setBoolean(18, inv.isHazardous());
            pstmt.setInt(19, inv.getId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
