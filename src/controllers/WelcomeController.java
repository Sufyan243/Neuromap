package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import auth.SessionManager;
import ui.MainCanvasView;
import java.io.IOException;

public class WelcomeController {

    @FXML
    private void handleLogin() {
        loadScene("/views/Login.fxml", "Login - Neuromap");
    }

    @FXML
    private void handleSignup() {
        loadScene("/views/Signup.fxml", "Signup - Neuromap");
    }

    @FXML
private void handleGuest() {
    SessionManager.loginAsGuest();
    ui.MainCanvasView.launch(new Stage());
}


    private void loadScene(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
