package com.hotel.service;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseService {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseService.class);

    private static String dbUrl;
    private static String dbUser = "";
    private static String dbPass = "";
    private static boolean isMysql = false;

    private static HikariDataSource dataSource;

    static {
        loadConfig();
        initializeDataSource();
        initializeDatabase();
    }

    private static void loadConfig() {
        Properties prop = new Properties();
        try (InputStream input = DatabaseService.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (input == null) {
                logger.warn("Sorry, unable to find database.properties. Falling back to default SQLite.");
                dbUrl = "jdbc:sqlite:hotel.db";
                isMysql = false;
            } else {
                prop.load(input);
                String type = prop.getProperty("db.type", "sqlite").toLowerCase();
                if ("mysql".equals(type)) {
                    isMysql = true;
                    String host = prop.getProperty("db.mysql.host", "localhost");
                    String port = prop.getProperty("db.mysql.port", "3306");
                    String name = prop.getProperty("db.mysql.name", "hotel_db");
                    dbUser = prop.getProperty("db.mysql.user", "root");
                    dbPass = prop.getProperty("db.mysql.pass", "admin123");
                    dbUrl = String.format("jdbc:mysql://%s:%s/%s?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true", host, port, name);
                } else {
                    isMysql = false;
                    String path = prop.getProperty("db.sqlite.path", "hotel.db");
                    dbUrl = "jdbc:sqlite:" + path;
                }
            }
        } catch (IOException ex) {
            logger.error("Error loading database.properties, falling back to SQLite", ex);
            dbUrl = "jdbc:sqlite:hotel.db";
            isMysql = false;
        }
    }

    private static synchronized void initializeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(dbUrl);
        if (isMysql) {
            config.setUsername(dbUser);
            config.setPassword(dbPass);
            config.setDriverClassName("com.mysql.cj.jdbc.Driver");
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setIdleTimeout(30000);
            config.setConnectionTimeout(10000);
            logger.info("Connecting to Remote MySQL at: " + dbUrl);
        } else {
            config.setDriverClassName("org.sqlite.JDBC");
            config.setMaximumPoolSize(1); // SQLite handles concurrent connections poorly
            logger.info("Connecting to Local SQLite at: " + dbUrl);
        }

        dataSource = new HikariDataSource(config);
        logger.info("Connection Pool Initialized Successfully!");
    }

    /**
     * Configure an external MySQL connection BEFORE calling getConnection().
     */
    public static synchronized void configure(String url, String user, String pass) {
        dbUrl  = url;
        dbUser = user;
        dbPass = pass;
        isMysql = url.startsWith("jdbc:mysql");
        
        initializeDataSource();
        initializeDatabase();
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("DataSource is not initialized or is closed.");
        }
        return dataSource.getConnection();
    }
    
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Database connection pool closed.");
        }
    }

    private static void initializeDatabase() {
        String autoId = isMysql ? "INT AUTO_INCREMENT PRIMARY KEY" : "INTEGER PRIMARY KEY AUTOINCREMENT";
        String timestampType = isMysql ? "DATETIME DEFAULT CURRENT_TIMESTAMP" : "TIMESTAMP DEFAULT CURRENT_TIMESTAMP";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // Create Users Table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    " id " + autoId + "," +
                    " username VARCHAR(255) UNIQUE NOT NULL," +
                    " password_hash TEXT NOT NULL," +
                    " role VARCHAR(50) NOT NULL," +
                    " `full_name` VARCHAR(255)," +
                    " `email` VARCHAR(100)," +
                    " `phone` VARCHAR(50)," +
                    " `employee_id` VARCHAR(50)," +
                    " `shift` VARCHAR(50) DEFAULT 'Morning'," +
                    " `specialization` VARCHAR(100) DEFAULT 'General'," +
                    " `salary` DOUBLE DEFAULT 0.0," +
                    " `joining_date` VARCHAR(100)" +
                    ");");

            // Create Rooms Table
            stmt.execute("CREATE TABLE IF NOT EXISTS rooms (" +
                    " id " + autoId + "," +
                    " room_number VARCHAR(50) UNIQUE NOT NULL," +
                    " status VARCHAR(50) NOT NULL," +
                    " occupancy VARCHAR(50) NOT NULL DEFAULT 'Unoccupied'," +
                    " assigned_staff VARCHAR(255)," +
                    " room_type VARCHAR(100)," +
                    " floor INT," +
                    " bed_type VARCHAR(100)," +
                    " `view` VARCHAR(100)," +
                    " `smoking` BOOLEAN DEFAULT FALSE," +
                    " `price` DOUBLE DEFAULT 0.0," +
                    " `last_cleaned` VARCHAR(100)," +
                    " `amenities` TEXT," +
                    " `max_occupancy` INT DEFAULT 2," +
                    " `room_size` VARCHAR(50)," +
                    " `accessible` BOOLEAN DEFAULT FALSE," +
                    " `room_condition` VARCHAR(100) DEFAULT 'Excellent'" +
                    ");");

            // Create Staff Requests Table
            stmt.execute("CREATE TABLE IF NOT EXISTS staff_requests (" +
                    " id " + autoId + "," +
                    " staff_name VARCHAR(255) NOT NULL," +
                    " sender_role VARCHAR(50) DEFAULT 'STAFF'," +
                    " recipient_role VARCHAR(50) DEFAULT 'ADMIN'," +
                    " category VARCHAR(100) NOT NULL," +
                    " message TEXT NOT NULL," +
                    " admin_response TEXT," +
                    " handled_by VARCHAR(255)," +
                    " feedback TEXT," +
                    " rating INT," +
                    " status VARCHAR(50) DEFAULT 'Pending'," +
                    " created_at " + timestampType +
                    ");");

            // Create Inventory Table
            stmt.execute("CREATE TABLE IF NOT EXISTS inventory (" +
                    " id " + autoId + "," +
                    " item_name VARCHAR(255) UNIQUE NOT NULL," +
                    " quantity INT NOT NULL," +
                    " threshold INT NOT NULL," +
                    " category VARCHAR(100)," +
                    " type VARCHAR(100)," +
                    " usage_info TEXT," +
                    " lifespan VARCHAR(50)," +
                    " repairable BOOLEAN DEFAULT FALSE," +
                    " rebuildable BOOLEAN DEFAULT FALSE," +
                    " `unit` VARCHAR(50)," +
                    " `price` DOUBLE DEFAULT 0.0," +
                    " `sku` VARCHAR(100)," +
                    " `supplier` VARCHAR(200)," +
                    " `expiry_date` VARCHAR(100)," +
                    " `storage_location` VARCHAR(100)," +
                    " `min_order_qty` INT DEFAULT 1," +
                    " `lead_time` INT DEFAULT 3," +
                    " `is_hazardous` BOOLEAN DEFAULT FALSE" +
                    ");");

            // Create Maintenance Table
            stmt.execute("CREATE TABLE IF NOT EXISTS maintenance_logs (" +
                    " id " + autoId + "," +
                    " room_number VARCHAR(50) NOT NULL," +
                    " issue TEXT NOT NULL," +
                    " status VARCHAR(50) NOT NULL" +
                    ");");

            // Create Guest Requests Table
            stmt.execute("CREATE TABLE IF NOT EXISTS guest_requests (" +
                    " id " + autoId + "," +
                    " room_number VARCHAR(50) NOT NULL," +
                    " request TEXT NOT NULL," +
                    " status VARCHAR(50) NOT NULL" +
                    ");");

            // Create Guest Registry Table
            stmt.execute("CREATE TABLE IF NOT EXISTS guest_registry (" +
                    " id " + autoId + "," +
                    " full_name VARCHAR(255) NOT NULL," +
                    " id_type VARCHAR(100) NOT NULL DEFAULT 'Passport'," +
                    " identification VARCHAR(100) NOT NULL," +
                    " email VARCHAR(100)," +
                    " nationality VARCHAR(100) NOT NULL," +
                    " guest_address TEXT," +
                    " guest_phone VARCHAR(50)," +
                    " admission_date VARCHAR(100) NOT NULL," +
                    " created_at " + timestampType +
                    ");");

            // Migration fix: Ensure Address and Phone exist in guest_registry if table existed before update
            try { stmt.execute("ALTER TABLE guest_registry ADD COLUMN guest_address TEXT;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE guest_registry ADD COLUMN guest_phone VARCHAR(50);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE guest_registry ADD COLUMN email VARCHAR(100);"); } catch (SQLException ignored) {}

            // Create User Activity Table
            stmt.execute("CREATE TABLE IF NOT EXISTS user_activity (" +
                    " id " + autoId + "," +
                    " username VARCHAR(255) NOT NULL," +
                    " role VARCHAR(50) NOT NULL," +
                    " action TEXT NOT NULL," +
                    " timestamp " + timestampType +
                    ");");

            // Create Cleaning Logs Table
            stmt.execute("CREATE TABLE IF NOT EXISTS cleaning_logs (" +
                    " id " + autoId + "," +
                    " room_number VARCHAR(50) NOT NULL," +
                    " staff_name VARCHAR(255) NOT NULL," +
                    " action VARCHAR(100) NOT NULL," +
                    " duration_minutes INT DEFAULT 0," +
                    " timestamp " + timestampType +
                    ");");

            // Create Inventory Logs Table
            stmt.execute("CREATE TABLE IF NOT EXISTS inventory_logs (" +
                    " id " + autoId + "," +
                    " item_name VARCHAR(255) NOT NULL," +
                    " quantity_change INT NOT NULL," +
                    " action VARCHAR(100) NOT NULL," +
                    " timestamp " + timestampType +
                    ");");

            // Create Bookings Table
            stmt.execute("CREATE TABLE IF NOT EXISTS bookings (" +
                    " id " + autoId + "," +
                    " room_number VARCHAR(50) NOT NULL," +
                    " guest_name VARCHAR(255) NOT NULL," +
                    " guest_address TEXT," +
                    " guest_phone VARCHAR(50)," +
                    " assigned_staff VARCHAR(255)," +
                    " check_in DATE NOT NULL," +
                    " check_out DATE NOT NULL," +
                    " status VARCHAR(50) DEFAULT 'Confirmed'," +
                    " `guest_email` VARCHAR(100)," +
                    " `nationality` VARCHAR(100)," +
                    " `id_number` VARCHAR(100)," +
                    " `adults` INT DEFAULT 1," +
                    " `children` INT DEFAULT 0," +
                    " `total_amount` DOUBLE DEFAULT 0.0," +
                    " `special_requests` TEXT," +
                    " `vip_status` BOOLEAN DEFAULT FALSE," +
                    " created_at " + timestampType +
                    ");");

            // Migration fix: Ensure Address and Phone exist in bookings if table existed before update
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN guest_address TEXT;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN guest_phone VARCHAR(50);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN assigned_staff VARCHAR(255);"); } catch (SQLException ignored) {}

            // Migration for Inventory
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN category VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN type VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN usage_info TEXT;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN lifespan VARCHAR(50);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN repairable BOOLEAN DEFAULT FALSE;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN rebuildable BOOLEAN DEFAULT FALSE;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN unit VARCHAR(50);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN price DOUBLE DEFAULT 0.0;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN `sku` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN `supplier` VARCHAR(200);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN `expiry_date` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN `storage_location` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN `min_order_qty` INT DEFAULT 1;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE inventory ADD COLUMN `lead_time` INT DEFAULT 3;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN `guest_email` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN `nationality` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN `id_number` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN `adults` INT DEFAULT 1;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN `children` INT DEFAULT 0;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN `total_amount` DOUBLE DEFAULT 0.0;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN `special_requests` TEXT;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE bookings ADD COLUMN `vip_status` BOOLEAN DEFAULT FALSE;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN `full_name` VARCHAR(255);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN `email` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN `phone` VARCHAR(50);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN `employee_id` VARCHAR(50);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN `shift` VARCHAR(50) DEFAULT 'Morning';"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN `specialization` VARCHAR(100) DEFAULT 'General';"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN `salary` DOUBLE DEFAULT 0.0;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE users ADD COLUMN `joining_date` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN floor INT;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN bed_type VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN view VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN smoking BOOLEAN DEFAULT FALSE;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN price DOUBLE DEFAULT 0.0;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN `view` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN `last_cleaned` VARCHAR(100);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN `amenities` TEXT;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN `max_occupancy` INT DEFAULT 2;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN `room_size` VARCHAR(50);"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN `accessible` BOOLEAN DEFAULT FALSE;"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE rooms ADD COLUMN `room_condition` VARCHAR(100) DEFAULT 'Excellent';"); } catch (SQLException ignored) {}

            // Seed Initial Data
            seedData(stmt);

        } catch (SQLException e) {
            logger.error("Error initializing database schema", e);
        }
    }

    private static void seedData(Statement stmt) throws SQLException {
        String ignore = isMysql ? "IGNORE" : "OR IGNORE";
        
        stmt.execute("INSERT " + ignore + " INTO inventory (item_name, quantity, threshold, category, type, unit, price) VALUES ('Towels', 15, 20, 'Linens', 'Reusable', 'pcs', 5.0)");
        stmt.execute("INSERT " + ignore + " INTO inventory (item_name, quantity, threshold, category, type, unit, price) VALUES ('Toilet Paper', 50, 30, 'Cleaning Supplies', 'Consumable', 'rolls', 0.5)");
        stmt.execute("INSERT " + ignore + " INTO inventory (item_name, quantity, threshold, category, type, unit, price) VALUES ('Shampoo', 10, 25, 'Toiletries', 'Disposable', 'bottles', 1.2)");

        java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM maintenance_logs");
        if (rs.next() && rs.getInt(1) == 0) {
            stmt.execute("INSERT INTO maintenance_logs (room_number, issue, status) VALUES ('101', 'Broken AC', 'Pending')");
            stmt.execute("INSERT INTO maintenance_logs (room_number, issue, status) VALUES ('105', 'Leaking sink', 'In-Progress')");
        }
        rs.close();
    }

    /** @deprecated Use database.properties or configure(url, user, pass) */
    @Deprecated
    public static void setDbUrl(String url) {
        dbUrl = url;
    }
}
