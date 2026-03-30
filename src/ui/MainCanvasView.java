package ui;

import auth.SessionManager;
import controllers.ShareDialogController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import utils.FileManager;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javafx.stage.FileChooser;

public class MainCanvasView {

    private static final String SHARED_MAP_DIR = "src/shared_maps";
    private static int currentMapId = -1;

    private static void ensureSharedMapsFolderExists() {
        File dir = new File(SHARED_MAP_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private static File getSharedMapFile(int mapId) {
        File sharedFile = new File(SHARED_MAP_DIR + "/map_" + mapId + ".json");
        return sharedFile.exists() ? sharedFile : null;
    }

    public static void setCurrentMapId(int mapId) {
        currentMapId = mapId;
    }

    public static void launch(Stage stage) {
        BorderPane root = new BorderPane();
        NeuromapCanvas canvas = new NeuromapCanvas();
        ControlsPane controls = new ControlsPane(canvas);

        VBox topContainer = new VBox();
        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(5));
        topBar.setAlignment(Pos.CENTER_RIGHT);

        Label welcomeLabel = new Label();
        welcomeLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");

        if (SessionManager.isGuest()) {
            welcomeLabel.setText("Welcome, Guest!");

            Button loginBtn = new Button("Login");
            Button signupBtn = new Button("Signup");

            loginBtn.setOnAction(e -> openScreen("/views/Login.fxml", "Login - Neuromap"));
            signupBtn.setOnAction(e -> openScreen("/views/Signup.fxml", "Signup - Neuromap"));

            topBar.getChildren().addAll(welcomeLabel, loginBtn, signupBtn);
        } else {
            if (SessionManager.getCurrentUser() == null) {
    welcomeLabel.setText("Welcome, Guest!");
    SessionManager.logout(); 
} else {
    String username = SessionManager.getCurrentUser().getUsername();
    welcomeLabel.setText("Welcome, " + username + "!");
}


            Button shareBtn = new Button("Share");
            Button logoutBtn = new Button("Logout");
            Button loadBtn = new Button("Load");

            shareBtn.setOnAction(e -> {
                if (currentMapId == -1) {
                    showAlert("Error", "No map loaded to share.", Alert.AlertType.ERROR);
                    return;
                }

                try {
                    FXMLLoader loader = new FXMLLoader(MainCanvasView.class.getResource("/views/ShareDialog.fxml"));
                    Parent rootDialog = loader.load();

                    ShareDialogController controller = loader.getController();
                    controller.setMapId(currentMapId);

                    Stage dialogStage = new Stage();
                    dialogStage.setTitle("Share Map");
                    dialogStage.setScene(new Scene(rootDialog));
                    dialogStage.initOwner(stage);
                    dialogStage.show();
                } catch (IOException ex) {
                    ex.printStackTrace();
                    showAlert("Load Error", "Unable to load share dialog.", Alert.AlertType.ERROR);
                }
            });

            loadBtn.setOnAction(e -> {
                ensureSharedMapsFolderExists();

                File sharedFile = getSharedMapFile(currentMapId);
                File fileToLoad;

                if (sharedFile != null) {
                    fileToLoad = sharedFile;
                } else {
                    FileChooser fileChooser = new FileChooser();
                    fileChooser.setTitle("Load Map File");
                    fileChooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("JSON Files", "*.json")
                    );
                    fileToLoad = fileChooser.showOpenDialog(stage);
                }

                if (fileToLoad != null) {
                    try {
                        FileManager fileManager = new FileManager();
                        fileManager.load(fileToLoad, canvas);
                        showAlert("Success", "Map loaded successfully.", Alert.AlertType.INFORMATION);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        showAlert("Load Error", "Failed to load map from file.", Alert.AlertType.ERROR);
                    }
                } else {
                    showAlert("Info", "No shared map found and no file selected.", Alert.AlertType.INFORMATION);
                }
            });

            logoutBtn.setOnAction(e -> {
                SessionManager.logout();
                stage.close();

                TitleScreen titleScreen = new TitleScreen();
                Scene scene = new Scene(titleScreen, 800, 600);
                Stage newStage = new Stage();
                newStage.setTitle("Welcome - Neuromap");
                newStage.setScene(scene);
                newStage.show();
            });

            topBar.getChildren().addAll(welcomeLabel, loadBtn, shareBtn, logoutBtn);
        }

        topContainer.getChildren().addAll(topBar, controls);
        root.setTop(topContainer);
        root.setCenter(canvas);

        Scene scene = new Scene(root, 1200, 800);

        ThemeManager.Theme savedTheme = FileManager.loadUserConfig();
        if (savedTheme == null) {
            savedTheme = ThemeManager.Theme.LIGHT;
        }
        controls.getThemeSelector().setValue(savedTheme);
        ThemeManager.applyTheme(scene, savedTheme);

        String windowTitle = SessionManager.isGuest()
                ? "Neuromap - Guest Mode"
                : "Neuromap - Logged in as " + SessionManager.getCurrentUser().getUsername();
        stage.setTitle(windowTitle);
        stage.setScene(scene);
        stage.show();
    }

    private static void openScreen(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(MainCanvasView.class.getResource(fxmlPath));
            Parent root = loader.load();
            Stage newStage = new Stage();
            newStage.setScene(new Scene(root));
            newStage.setTitle(title);
            newStage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to open screen: " + title, Alert.AlertType.ERROR);
        }
    }

    public static void openDashboard(Stage loginStage) {
        try {
            FXMLLoader loader = new FXMLLoader(MainCanvasView.class.getResource("/views/dashboard.fxml"));
            Parent dashboardRoot = loader.load();

            Stage dashboardStage = new Stage();
            dashboardStage.setScene(new Scene(dashboardRoot));
            dashboardStage.setTitle("Dashboard - Neuromap");
            dashboardStage.show();

            loginStage.close();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Unable to load dashboard.", Alert.AlertType.ERROR);
        }
    }

    private static void showAlert(String title, String message, Alert.AlertType type) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private static String fetchSharedMapJson(int mapId) {
        try {
            File sharedFile = new File(SHARED_MAP_DIR + "/map_" + mapId + ".json");
            if (!sharedFile.exists()) {
                return null;
            }
            return new String(Files.readAllBytes(sharedFile.toPath()));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
