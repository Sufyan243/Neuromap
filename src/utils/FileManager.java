package utils;

import com.google.gson.*;
import db.DatabaseManager;
import javafx.scene.paint.Color;
import model.Connection;
import model.IdeaNode;
import ui.NeuromapCanvas;
import ui.ThemeManager;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;


public class FileManager {

    private static final Logger LOG = Logger.getLogger(FileManager.class.getName());

    private static final Path SHARED_DIR = Paths.get("src", "shared_maps");
    private static final Path LOCAL_DIR = Paths.get("src", "user_maps");
    private static final String MAP_PREFIX = "map_";
    private static final String MAP_SUFFIX = ".json";

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /* ============================================================ */
    /*  SHARE-MAP HELPERS                                           */
    /* ============================================================ */

    public static String getSharedMapJson(int mapId) {
        Path p = SHARED_DIR.resolve(MAP_PREFIX + mapId + MAP_SUFFIX);
        return readJson(p, "Shared map");
    }

    public static boolean saveSharedMap(int mapId, String json) {
        try {
            Files.createDirectories(SHARED_DIR);
            Path f = SHARED_DIR.resolve(MAP_PREFIX + mapId + MAP_SUFFIX);
            Files.writeString(f, json, StandardCharsets.UTF_8);
            LOG.info("✅ Shared map file written → " + f.toAbsolutePath());
            return true;
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Failed to write shared map", ex);
            return false;
        }
    }

    public static boolean saveSharedInfo(int mapId, String email) {
        String sql = "INSERT INTO shared_maps (map_id, shared_with_email, shared_at) VALUES (?, ?, ?)";
        try (java.sql.Connection c = DatabaseManager.connect();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, mapId);
            ps.setString(2, email);
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
            LOG.info("📨 DB record saved: map=" + mapId + " → " + email);
            return true;

        } catch (SQLException ex) {
            LOG.log(Level.SEVERE, "DB insert failed", ex);
            return false;
        }
    }

    public static boolean shareUserMap(int mapId, String json, String email) {
        return saveSharedMap(mapId, json) && saveSharedInfo(mapId, email);
    }

    public static boolean loadSharedMap(int mapId, NeuromapCanvas canvas) {
        String json = getSharedMapJson(mapId);
        if (json == null) return false;

        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            new FileManager().parseJsonToCanvas(root, canvas);
            return true;
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Failed parsing shared map JSON", ex);
            return false;
        }
    }

    /* ============================================================ */
    /*  LOCAL CANVAS SAVE / LOAD                                    */
    /* ============================================================ */

    public void save(List<IdeaNode> nodes, List<Connection> conns, File file) {
        try (Writer w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            w.write(gson.toJson(toJson(nodes, conns)));
            LOG.info("✅ Canvas saved → " + file.getAbsolutePath());
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Failed saving canvas", ex);
        }
    }

    public void load(File file, NeuromapCanvas canvas) {
        try (Reader r = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            parseJsonToCanvas(root, canvas);
            LOG.info("✅ Canvas loaded ← " + file.getAbsolutePath());
        } catch (IOException | IllegalStateException ex) {
            LOG.log(Level.SEVERE, "Failed loading canvas", ex);
        }
    }

    /* ============================================================ */
    /*  FILE MANAGER FUNCTIONS                                      */
    /* ============================================================ */

    public boolean saveToUserMapFile(String fileName, List<IdeaNode> nodes, List<Connection> conns) {
        try {
            Files.createDirectories(LOCAL_DIR);
            Path file = LOCAL_DIR.resolve(fileName + ".json");
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                writer.write(gson.toJson(toJson(nodes, conns)));
            }
            LOG.info("📝 User map saved → " + file.toAbsolutePath());
            return true;
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Failed to save user map", ex);
            return false;
        }
    }

    public boolean deleteUserMapFile(String fileName) {
        try {
            Path file = LOCAL_DIR.resolve(fileName + ".json");
            if (Files.exists(file)) {
                Files.delete(file);
                LOG.info("🗑️ User map deleted → " + file.toAbsolutePath());
                return true;
            } else {
                LOG.warning("Delete failed: File not found → " + file.toAbsolutePath());
                return false;
            }
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Failed to delete user map", ex);
            return false;
        }
    }

    public List<String> listUserMapFiles() {
        List<String> fileNames = new ArrayList<>();
        try {
            Files.createDirectories(LOCAL_DIR);
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(LOCAL_DIR, "*.json")) {
                for (Path path : stream) {
                    fileNames.add(path.getFileName().toString().replace(".json", ""));
                }
            }
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Failed to list user map files", ex);
        }
        return fileNames;
    }

    public boolean loadUserMapFile(String fileName, NeuromapCanvas canvas) {
        Path file = LOCAL_DIR.resolve(fileName + ".json");
        if (Files.notExists(file)) {
            LOG.warning("Load failed: File does not exist → " + file.toAbsolutePath());
            return false;
        }
        load(file.toFile(), canvas);
        return true;
    }

    /* ============================================================ */
    /*  THEME CONFIG                                                */
    /* ============================================================ */

    public static void saveUserConfig(ThemeManager.Theme t) {
        try (Writer w = Files.newBufferedWriter(Paths.get("config.json"), StandardCharsets.UTF_8)) {
            JsonObject o = new JsonObject();
            o.addProperty("theme", t.name());
            new Gson().toJson(o, w);
        } catch (IOException ex) {
            LOG.log(Level.WARNING, "Failed saving theme config", ex);
        }
    }

    public static ThemeManager.Theme loadUserConfig() {
        try (Reader r = Files.newBufferedReader(Paths.get("config.json"), StandardCharsets.UTF_8)) {
            JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
            return ThemeManager.Theme.valueOf(o.get("theme").getAsString().toUpperCase());
        } catch (Exception ex) {
            return ThemeManager.Theme.DARK;
        }
    }

    /* ============================================================ */
    /*  INTERNAL HELPERS                                            */
    /* ============================================================ */

    private static String readJson(Path p, String label) {
        try {
            if (Files.exists(p)) return Files.readString(p, StandardCharsets.UTF_8);
            LOG.info(label + " not found: " + p.toAbsolutePath());
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, "Error reading " + label.toLowerCase(), ex);
        }
        return null;
    }

    private JsonObject toJson(List<IdeaNode> nodes, List<Connection> conns) {
        JsonObject root = new JsonObject();
        JsonArray nArr = new JsonArray();
        for (IdeaNode n : nodes) {
            JsonObject o = new JsonObject();
            o.addProperty("id", n.getUniqueId());
            o.addProperty("title", n.getText());
            o.addProperty("x", n.getLayoutX());
            o.addProperty("y", n.getLayoutY());
            o.addProperty("color", toHex(n.getColor()));
            nArr.add(o);
        }
        JsonArray cArr = new JsonArray();
        for (Connection c : conns) {
            JsonObject o = new JsonObject();
            o.addProperty("sourceId", c.getSource().getUniqueId());
            o.addProperty("targetId", c.getTarget().getUniqueId());
            cArr.add(o);
        }
        root.add("nodes", nArr);
        root.add("connections", cArr);
        return root;
    }

    private void parseJsonToCanvas(JsonObject root, NeuromapCanvas canvas) {
        if (!root.has("nodes") || !root.has("connections"))
            throw new JsonParseException("Invalid map JSON");

        canvas.clearCanvas();
        Map<String, IdeaNode> idx = new HashMap<>();

        for (JsonElement e : root.getAsJsonArray("nodes")) {
            JsonObject o = e.getAsJsonObject();
            IdeaNode n = new IdeaNode(
                    o.get("title").getAsString(),
                    o.get("x").getAsDouble(),
                    o.get("y").getAsDouble(),
                    Color.web(o.get("color").getAsString())
            );
            n.setUniqueId(o.get("id").getAsString());
            canvas.addNode(n);
            idx.put(n.getUniqueId(), n);
        }

        for (JsonElement e : root.getAsJsonArray("connections")) {
            JsonObject o = e.getAsJsonObject();
            IdeaNode src = idx.get(o.get("sourceId").getAsString());
            IdeaNode tgt = idx.get(o.get("targetId").getAsString());
            if (src != null && tgt != null) canvas.connectNodes(src, tgt);
        }
        canvas.refreshConnections();
    }

    /** Temporary storage for map JSONs before sharing. */
private static final Map<Integer, String> currentMapJsons = new HashMap<>();

/** Call this to register current canvas JSON when working on a map. */
public static void setCurrentMapJson(int mapId, String json) {
    currentMapJsons.put(mapId, json);
}

/** Used by ShareDialogController to retrieve the latest JSON. */
public static String getCurrentMapJson(int mapId) {
    return currentMapJsons.get(mapId);
}

/** Save a current map JSON to a file so it can be shared later. */
public static boolean saveMapForSharing(int mapId, String json) {
    return saveSharedMap(mapId, json);  // reuse the shared map saving method
}

    private String toHex(Color c) {
        return String.format("#%02X%02X%02X",
                (int) (c.getRed() * 255),
                (int) (c.getGreen() * 255),
                (int) (c.getBlue() * 255));
    }
}
