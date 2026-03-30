package db;

import services.ShareService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import db.DatabaseManager;
import auth.SessionManager;

public class MapModel {

    private int id;
    private String title;
    private int ownerId;
    private String permission;

    public MapModel(int id, String title, int ownerId, String permission) {
        this.id = id;
        this.title = title;
        this.ownerId = ownerId;
        this.permission = permission;
    }

    public MapModel(int id, String title, int ownerId) {
        this(id, title, ownerId, null);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getPermission() {
        return permission;
    }

    public static List<MapModel> getAllAccessibleMaps(int userId) {
        List<MapModel> maps = new ArrayList<>();

        try (Connection conn = DatabaseManager.connect()) {
            String sql = """
                SELECT m.id, m.title, m.owner_id, 
                       CASE 
                           WHEN m.owner_id = ? THEN 'edit'
                           ELSE sm.permission
                       END as permission
                FROM maps m
                LEFT JOIN shared_maps sm ON m.id = sm.map_id
                WHERE m.owner_id = ? OR sm.shared_with_user_id = ?
            """;

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setInt(3, userId);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                maps.add(new MapModel(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getInt("owner_id"),
                    rs.getString("permission")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return maps;
    }

    public static List<MapModel> getMapsByUserId(int userId) {
        List<MapModel> maps = new ArrayList<>();
        try (Connection conn = DatabaseManager.connect()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM maps WHERE owner_id = ?");
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                maps.add(new MapModel(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getInt("owner_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return maps;
    }

    public static MapModel getMapById(int id) {
        try (Connection conn = DatabaseManager.connect()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM maps WHERE id = ?");
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new MapModel(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getInt("owner_id")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean shareMapWithUser(int mapId, String recipientEmail, String permission) {
        try (Connection conn = DatabaseManager.connect()) {
            PreparedStatement getUserStmt = conn.prepareStatement("SELECT id FROM users WHERE email = ?");
            getUserStmt.setString(1, recipientEmail);
            ResultSet rs = getUserStmt.executeQuery();

            if (!rs.next()) return false;
            int recipientId = rs.getInt("id");

            PreparedStatement checkStmt = conn.prepareStatement(
                "SELECT * FROM shared_maps WHERE map_id = ? AND shared_with_user_id = ?"
            );
            checkStmt.setInt(1, mapId);
            checkStmt.setInt(2, recipientId);
            ResultSet checkResult = checkStmt.executeQuery();

            if (checkResult.next()) {
                PreparedStatement updateStmt = conn.prepareStatement(
                    "UPDATE shared_maps SET permission = ? WHERE map_id = ? AND shared_with_user_id = ?"
                );
                updateStmt.setString(1, permission);
                updateStmt.setInt(2, mapId);
                updateStmt.setInt(3, recipientId);
                return updateStmt.executeUpdate() > 0;
            } else {
                PreparedStatement shareStmt = conn.prepareStatement(
                    "INSERT INTO shared_maps (map_id, owner_id, shared_with_user_id, permission) VALUES (?, ?, ?, ?)"
                );
                shareStmt.setInt(1, mapId);
                shareStmt.setInt(2, SessionManager.getCurrentUser().getId());
                shareStmt.setInt(3, recipientId);
                shareStmt.setString(4, permission);
                return shareStmt.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<MapModel> getMapsSharedWithUserEmail(String email) {
        List<MapModel> sharedMaps = new ArrayList<>();
        List<Integer> sharedMapIds = ShareService.getSharedMapIdsForUser(email);

        for (int mapId : sharedMapIds) {
            MapModel map = getMapById(mapId);
            if (map != null) {
                sharedMaps.add(map);
            }
        }
        return sharedMaps;
    }
}
