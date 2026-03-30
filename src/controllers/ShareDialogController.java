package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.collections.FXCollections;
import javafx.stage.Stage;
import utils.FileManager;

public class ShareDialogController {

    @FXML private TextField        emailField;      // recipient e-mail
    @FXML private ComboBox<String> permissionBox;   // view / edit (future use)

    private int mapId;                              // set by MainCanvasView

    public void setMapId(int id) {
        this.mapId = id;
    }

    @FXML
    private void initialize() {
        permissionBox.setItems(FXCollections.observableArrayList("view", "edit"));
        permissionBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void onShareClicked() {

        String recipient = emailField.getText().trim();
        if (recipient.isEmpty()) {
            System.out.println("❌ Recipient e-mail required!");
            return;
        }

        // 1️⃣ Load or Save Map JSON
        String json = FileManager.getSharedMapJson(mapId);

        if (json == null) {
            System.out.println("⚠️ Map file not found. Trying to save it...");
            json = FileManager.getCurrentMapJson(mapId);
            if (json == null) {
                System.out.println("❌ Failed to get map data. Cannot proceed.");
                return;
            }

            boolean saved = FileManager.saveMapForSharing(mapId, json);
            if (!saved) {
                System.out.println("❌ Could not save the map for sharing.");
                return;
            }
        }

        // 2️⃣ Share
        boolean ok = FileManager.shareUserMap(mapId, json, recipient);
        if (ok) {
            System.out.println("✅ Map shared with " + recipient);
            close();
        } else {
            System.out.println("❌ Failed to share map. Try again.");
        }
    }

    
    @FXML
    private void handleCancel() {
        close();
    }

    private void close() {
        ((Stage) emailField.getScene().getWindow()).close();
    }
}
