package services;

import db.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.Timestamp;

/**
 * Service‑layer helper for the shared‑maps feature.
 * <p>
 *    Responsibilities:
 *    <ul>
 *        <li>lookup user IDs by email/username</li>
 *        <li>insert / update rows in <code>shared_maps</code></li>
 *        <li>fetch map IDs (and permissions) for the current user</li>
 *    </ul>
 *    Designed so the UI layer only needs <strong>one</strong> call:
 *    {@code ShareService.shareMapWithUser(mapId, ownerEmail, recipient, "edit")}
 * </p>
 */
public final class ShareService {

    private static final Logger LOG = Logger.getLogger(ShareService.class.getName());

    /* ------------------------------------------------------------------ */
    /*  User helpers                                                       */
    /* ------------------------------------------------------------------ */

    private static final String SQL_USER_BY_NAME = "SELECT id FROM users WHERE username = ?";

    /**
     * Looks up a user's DB id by email. Caller supplies an open connection so we can piggy‑back
     * on an existing transaction when needed.
     */
    private static int getUserIdByEmail(String email, Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_USER_BY_NAME)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : -1;
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Share logic                                                        */
    /* ------------------------------------------------------------------ */

    private static final String SQL_CHECK_EXISTING =
            "SELECT 1 FROM shared_maps WHERE map_id = ? AND shared_with_user_id = ?";
    private static final String SQL_INSERT_SHARE =
            "INSERT INTO shared_maps(map_id, owner_id, shared_with_user_id, permission, shared_at) " +
            "VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE_SHARE =
            "UPDATE shared_maps SET permission = ?, shared_at = ? " +
            "WHERE map_id = ? AND shared_with_user_id = ?";

    /**
     * Shares <code>mapId</code> from <code>ownerEmail</code> to <code>recipientEmail</code>.
     * If a row already exists it updates the permission &amp; timestamp, otherwise inserts.
     *
     * @return <code>true</code> on success, <code>false</code> on any error.
     */
    public static boolean shareMapWithUser(int mapId,
                                           String ownerEmail,
                                           String recipientEmail,
                                           String permission) {
        if (ownerEmail.equalsIgnoreCase(recipientEmail)) {
            LOG.warning("Owner attempted to share map with themselves – ignored.");
            return false;
        }
        try (Connection conn = DatabaseManager.connect()) {
            conn.setAutoCommit(false);   // single TX for id lookups + insert/update

            int ownerId     = getUserIdByEmail(ownerEmail, conn);
            int recipientId = getUserIdByEmail(recipientEmail, conn);

            if (ownerId == -1 || recipientId == -1) {
                LOG.warning("Either owner or recipient email not found in DB.");
                return false;
            }

            boolean exists;
            try (PreparedStatement ps = conn.prepareStatement(SQL_CHECK_EXISTING)) {
                ps.setInt(1, mapId);
                ps.setInt(2, recipientId);
                try (ResultSet rs = ps.executeQuery()) { exists = rs.next(); }
            }

            if (exists) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_SHARE)) {
                    ps.setString(1, permission);
                    ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                    ps.setInt(3, mapId);
                    ps.setInt(4, recipientId);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_SHARE)) {
                    ps.setInt(1, mapId);
                    ps.setInt(2, ownerId);
                    ps.setInt(3, recipientId);
                    ps.setString(4, permission);
                    ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
                    ps.executeUpdate();
                }
            }
            conn.commit();
            LOG.info(() -> "✅ Map " + mapId + " shared with " + recipientEmail + " (perm=" + permission + ")");
            return true;
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Share failed", ex);
            return false;
        }
    }

    /* ------------------------------------------------------------------ */
    /*  Fetch helpers                                                      */
    /* ------------------------------------------------------------------ */

    private static final String SQL_MAPS_FOR_USER =
            "SELECT map_id FROM shared_maps WHERE shared_with_user_id = ?";
    private static final String SQL_PERMISSION_FOR_MAP =
            "SELECT permission FROM shared_maps WHERE map_id = ? AND shared_with_user_id = ?";

    /** Returns all map IDs shared with <code>email</code>. */
    public static List<Integer> getSharedMapIdsForUser(String email) {
        List<Integer> out = new ArrayList<>();
        try (Connection conn = DatabaseManager.connect()) {
            int uid = getUserIdByEmail(email, conn);
            if (uid == -1) return out;

            try (PreparedStatement ps = conn.prepareStatement(SQL_MAPS_FOR_USER)) {
                ps.setInt(1, uid);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) out.add(rs.getInt(1));
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Failed to fetch shared map IDs", ex);
        }
        return out;
    }

    /** Returns permission string (e.g. "view" / "edit") for this user–map combo, or null if none. */
    public static String getPermissionForMap(int mapId, String email) {
        try (Connection conn = DatabaseManager.connect()) {
            int uid = getUserIdByEmail(email, conn);
            if (uid == -1) return null;

            try (PreparedStatement ps = conn.prepareStatement(SQL_PERMISSION_FOR_MAP)) {
                ps.setInt(1, mapId);
                ps.setInt(2, uid);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getString(1) : null;
                }
            }
        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "Permission lookup failed", ex);
            return null;
        }
    }

    private ShareService() {} // util class – no instances
}
