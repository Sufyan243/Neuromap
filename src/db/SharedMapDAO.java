package db;

import java.sql.*;

public class SharedMapDAO {
    
    

    public static boolean insertSharedMap(int mapId, int ownerId, int sharedWithUserId, String permission) {
        String checkSql = """
            SELECT id FROM shared_maps 
            WHERE map_id = ? AND owner_id = ? AND shared_with_user_id = ?
            """;
        String insertSql = """
            INSERT INTO shared_maps (map_id, owner_id, shared_with_user_id, permission) VALUES (?, ?, ?, ?)
            """;
        String updateSql = """
            UPDATE shared_maps SET permission = ? WHERE map_id = ? AND owner_id = ? AND shared_with_user_id = ?
            """;
        try (Connection conn = DatabaseManager.connect()) {
            // Check if already shared
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, mapId);
                checkStmt.setInt(2, ownerId);
                checkStmt.setInt(3, sharedWithUserId);
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next()) {
                    // Already shared — update permission
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setString(1, permission);
                        updateStmt.setInt(2, mapId);
                        updateStmt.setInt(3, ownerId);
                        updateStmt.setInt(4, sharedWithUserId);
                        updateStmt.executeUpdate();
                        return true;
                    }
                }
            }

            // Insert new share
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, mapId);
                insertStmt.setInt(2, ownerId);
                insertStmt.setInt(3, sharedWithUserId);
                insertStmt.setString(4, permission);
                insertStmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
