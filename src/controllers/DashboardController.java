package controllers;

import db.MapModel;
import auth.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.application.Platform;
import javafx.stage.Stage;
import ui.ShareDialog;

public class DashboardController {

    @FXML
    private ListView<String> ownedMapsListView;

    @FXML
    private ListView<String> sharedMapsListView;

    @FXML
    private Button shareMapButton;

    @FXML
    private Button openMapButton;

    private ObservableList<String> ownedMaps = FXCollections.observableArrayList();
    private ObservableList<String> sharedMaps = FXCollections.observableArrayList();

    private int selectedMapId = -1;
    private boolean isSelectedMapOwned = false;

    @FXML
    public void initialize() {
        System.out.println("DashboardController initialize");

        loadMaps();

        System.out.println("Owned Maps Loaded: " + ownedMaps.size());
        System.out.println("Shared Maps Loaded: " + sharedMaps.size());

        ownedMapsListView.setItems(ownedMaps);
        sharedMapsListView.setItems(sharedMaps);

        ownedMapsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedMapId = extractMapId(newVal);
                isSelectedMapOwned = true;
                shareMapButton.setDisable(false);
                openMapButton.setDisable(false);
                sharedMapsListView.getSelectionModel().clearSelection(); // Deselect from shared list
            }
        });

        sharedMapsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedMapId = extractMapId(newVal);
                isSelectedMapOwned = false;
                shareMapButton.setDisable(true); // Can't share shared maps
                openMapButton.setDisable(false);
                ownedMapsListView.getSelectionModel().clearSelection(); // Deselect from owned list
            }
        });

        shareMapButton.setDisable(true);
        openMapButton.setDisable(true);

        shareMapButton.setOnAction(e -> {
            if (selectedMapId != -1 && isSelectedMapOwned) {
                int currentUserId = SessionManager.getCurrentUser().getId();

                Stage primaryStage = (Stage) shareMapButton.getScene().getWindow();

                ShareDialog.show(primaryStage, selectedMapId, currentUserId, (email, permission) -> {
                    boolean success = MapModel.shareMapWithUser(selectedMapId, email, permission);
                    Platform.runLater(() -> {
                        Alert alert = new Alert(success ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
                        alert.setTitle(success ? "Share Success" : "Share Failed");
                        alert.setHeaderText(null);
                        alert.setContentText(success
                                ? "Map shared with " + email + " (" + permission + ") successfully."
                                : "Failed to share map. Make sure the user exists.");
                        alert.showAndWait();
                        loadMaps(); // Refresh maps
                    });
                });
            }
        });

        openMapButton.setOnAction(e -> {
            if (selectedMapId != -1) {
                // TODO: Replace this with actual loading logic
                System.out.println("Opening map ID: " + selectedMapId + (isSelectedMapOwned ? " (Owned)" : " (Shared)"));

                // Example: open map editor scene
                // MainCanvasController.loadMapById(selectedMapId);
            }
        });
    }

    private void loadMaps() {
        ownedMaps.clear();
        sharedMaps.clear();

        int currentUserId = SessionManager.getCurrentUser().getId();

        for (MapModel map : MapModel.getAllAccessibleMaps(currentUserId)) {
            if (map.getOwnerId() == currentUserId) {
                ownedMaps.add(formatMapString(map));
            } else {
                sharedMaps.add(formatMapString(map) + " (" + map.getPermission() + ")");
            }
        }
    }

    private String formatMapString(MapModel map) {
        return map.getId() + ": " + map.getTitle();
    }

    private int extractMapId(String listItem) {
        try {
            return Integer.parseInt(listItem.split(":")[0].trim());
        } catch (Exception e) {
            return -1;
        }
    }
}
