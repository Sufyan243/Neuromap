package controllers;

import db.DatabaseManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class SignupController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private TextField emailField;


    @FXML
public void handleSignup() {
    String username = usernameField.getText();
    String email = emailField.getText();
    String password = passwordField.getText();

    if (username.isBlank() || email.isBlank() || password.isBlank()) {
        errorLabel.setText("Please fill in all fields.");
        return;
    }

    if (!email.matches("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
        errorLabel.setText("Invalid email format.");
        return;
    }

    try {
        if (DatabaseManager.registerUser(username, email, password)) {
            // Redirect to Login screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/Login.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Login - Neuromap");
            stage.show();

            ((Stage) usernameField.getScene().getWindow()).close();
        } else {
            errorLabel.setText("Username or Email already exists.");
        }
    } catch (IOException e) {
        e.printStackTrace();
        errorLabel.setText("Error loading login screen.");
    } catch (Exception e) {
        e.printStackTrace();
        errorLabel.setText("Error registering user.");
    }
}

}
