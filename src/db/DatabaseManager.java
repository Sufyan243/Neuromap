package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:D:/Neuromap/src/db/neuromap.db";

    // Connect to the database
    public static Connection connect() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.out.println(" SQLite connection failed");
            e.printStackTrace();
            return null;
        }
    }

    // Validate user login
    public static boolean validateLogin(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Register a new user
    public static boolean registerUser(String username, String email, String password) {
    String checkQuery = "SELECT * FROM users WHERE username = ? OR email = ?";
    String insertQuery = "INSERT INTO users (username, email, password) VALUES (?, ?, ?)";

    try (Connection conn = connect();
         PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
         PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {

        checkStmt.setString(1, username);
        checkStmt.setString(2, email);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next()) {
            return false; // Username or email exists
        }

        insertStmt.setString(1, username);
        insertStmt.setString(2, email);
        insertStmt.setString(3, password);
        insertStmt.executeUpdate();

        return true;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}


    // Initialize all required tables (nodes, users, maps, shared_maps)
    public static void initDatabase() {
        String nodesTable = """
            CREATE TABLE IF NOT EXISTS nodes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                text TEXT NOT NULL,
                x REAL NOT NULL,
                y REAL NOT NULL,
                color TEXT
            );
        """;

        String usersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                email TEXT UNIQUE
            );
        """;
        try (Connection conn = connect();
     Statement stmt = conn.createStatement()) {

   

} catch (SQLException e) {
    e.printStackTrace();
}


        String mapsTable = """
            CREATE TABLE IF NOT EXISTS maps (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                title TEXT,
                data TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                updated_at DATETIME,
                FOREIGN KEY (user_id) REFERENCES users(id)
            );
        """;

        String sharedMapsTable = """
            CREATE TABLE IF NOT EXISTS shared_maps (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                map_id INTEGER NOT NULL,
                owner_id INTEGER NOT NULL,
                shared_with_user_id INTEGER NOT NULL,
                permission TEXT CHECK(permission IN ('view', 'edit')) NOT NULL,
                shared_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (map_id) REFERENCES maps(id),
                FOREIGN KEY (owner_id) REFERENCES users(id),
                FOREIGN KEY (shared_with_user_id) REFERENCES users(id)
            );
        """;

        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(nodesTable);
            stmt.execute(usersTable);
            stmt.execute(mapsTable);
            stmt.execute(sharedMapsTable);
            System.out.println("✅ Database initialized with all required tables.");
        } catch (SQLException e) {
            System.out.println("❌ Failed to initialize DB:");
            e.printStackTrace();
        }
        
        
    }
    
    
}
