package model;

public class MapModel {
    private int id;
    private String title;
    private String data;  // JSON string with nodes, connections, etc.
    private int userId;   // Owner's user ID

    public MapModel(int id, String title, String data, int userId) {
        this.id = id;
        this.title = title;
        this.data = data;
        this.userId = userId;
    }

    // Getters and setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
    
}
