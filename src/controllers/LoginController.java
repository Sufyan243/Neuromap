package controllers;

import db.DatabaseManager;
import db.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import auth.SessionManager;
import auth.User;
import ui.MainCanvasView;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (DatabaseManager.validateLogin(username, password)) {
            User user = UserDAO.getUserByUsername(username);
            if (user != null) {
                SessionManager.login(user); // Store User object in session
                MainCanvasView.launch(new Stage()); // Open canvas
                ((Stage) usernameField.getScene().getWindow()).close(); // Close login window
            } else {
                errorLabel.setText("User not found after login.");
            }
        } else {
            errorLabel.setText("Invalid username or password.");
        }
    }
}
