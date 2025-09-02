package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/food_delivery_system";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Suhas123";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found", e);
        }
    }

    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", USERNAME, PASSWORD);
             Statement stmt = conn.createStatement()) {

            // Create database if not exists
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS food_delivery_system");
            stmt.executeUpdate("USE food_delivery_system");

            // Create tables
            createTables(stmt);
            insertDefaultData(stmt);

            System.out.println("Database initialized successfully!");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    private static void createTables(Statement stmt) throws SQLException {
        // Users table
        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(50) UNIQUE NOT NULL,
                password VARCHAR(100) NOT NULL,
                email VARCHAR(100) UNIQUE NOT NULL,
                full_name VARCHAR(100) NOT NULL,
                phone VARCHAR(15),
                address TEXT,
                role ENUM('ADMIN', 'RESTAURANT_MANAGER', 'DELIVERY_PERSON', 'CUSTOMER') NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                is_active BOOLEAN DEFAULT TRUE
            )
        """);

        // Restaurants table
        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS restaurants (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                description TEXT,
                address TEXT NOT NULL,
                phone VARCHAR(15),
                email VARCHAR(100),
                manager_id INT,
                is_active BOOLEAN DEFAULT TRUE,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (manager_id) REFERENCES users(id)
            )
        """);

        // Menu items table
        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS menu_items (
                id INT AUTO_INCREMENT PRIMARY KEY,
                restaurant_id INT NOT NULL,
                name VARCHAR(100) NOT NULL,
                description TEXT,
                price DECIMAL(10,2) NOT NULL,
                category VARCHAR(50),
                is_available BOOLEAN DEFAULT TRUE,
                image_path VARCHAR(255),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE
            )
        """);

        // Orders table
        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS orders (
                id INT AUTO_INCREMENT PRIMARY KEY,
                customer_id INT NOT NULL,
                restaurant_id INT NOT NULL,
                delivery_person_id INT,
                total_amount DECIMAL(10,2) NOT NULL,
                delivery_address TEXT NOT NULL,
                status ENUM('PENDING', 'CONFIRMED', 'PREPARING', 'READY', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED') DEFAULT 'PENDING',
                payment_method ENUM('CASH', 'CARD', 'ONLINE') DEFAULT 'CASH',
                payment_status ENUM('PENDING', 'PAID', 'FAILED') DEFAULT 'PENDING',
                order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                delivered_at TIMESTAMP NULL,
                FOREIGN KEY (customer_id) REFERENCES users(id),
                FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
                FOREIGN KEY (delivery_person_id) REFERENCES users(id)
            )
        """);

        // Order items table
        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS order_items (
                id INT AUTO_INCREMENT PRIMARY KEY,
                order_id INT NOT NULL,
                menu_item_id INT NOT NULL,
                quantity INT NOT NULL,
                price DECIMAL(10,2) NOT NULL,
                FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
            )
        """);

        // Delivery assignments table
        stmt.executeUpdate("""
            CREATE TABLE IF NOT EXISTS delivery_assignments (
                id INT AUTO_INCREMENT PRIMARY KEY,
                order_id INT NOT NULL,
                delivery_person_id INT NOT NULL,
                assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                status ENUM('ASSIGNED', 'PICKED_UP', 'DELIVERED') DEFAULT 'ASSIGNED',
                FOREIGN KEY (order_id) REFERENCES orders(id),
                FOREIGN KEY (delivery_person_id) REFERENCES users(id)
            )
        """);
    }

    private static void insertDefaultData(Statement stmt) throws SQLException {
        // Insert default admin user
        stmt.executeUpdate("""
            INSERT IGNORE INTO users (username, password, email, full_name, role) 
            VALUES ('admin', 'admin123', 'admin@fooddelivery.com', 'System Administrator', 'ADMIN')
        """);

        // Insert sample restaurant manager
        stmt.executeUpdate("""
            INSERT IGNORE INTO users (username, password, email, full_name, phone, role) 
            VALUES ('manager1', 'manager123', 'manager1@restaurant.com', 'John Manager', '9876543210', 'RESTAURANT_MANAGER')
        """);

        // Insert sample delivery person
        stmt.executeUpdate("""
            INSERT IGNORE INTO users (username, password, email, full_name, phone, role) 
            VALUES ('delivery1', 'delivery123', 'delivery1@fooddelivery.com', 'Mike Delivery', '9876543211', 'DELIVERY_PERSON')
        """);

        // Insert sample customer
        stmt.executeUpdate("""
            INSERT IGNORE INTO users (username, password, email, full_name, phone, address, role) 
            VALUES ('customer1', 'customer123', 'customer1@email.com', 'Jane Customer', '9876543212', '123 Main St, City', 'CUSTOMER')
        """);
    }
}
