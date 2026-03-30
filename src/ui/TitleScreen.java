package ui;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class TitleScreen extends VBox {

    public TitleScreen() {
        setStyle("-fx-background-color: linear-gradient(to bottom right, #0f0c29, #302b63, #24243e);");
        setAlignment(Pos.CENTER);
        setSpacing(20);

        DropShadow glow = new DropShadow();
        glow.setRadius(10);
        glow.setColor(Color.web("#ff2e63", 0.7));

        Label title = new Label("Neuromap");
        title.setTextFill(Color.web("#ff2e63"));
        title.setFont(Font.font("Montserrat", FontWeight.EXTRA_BOLD, 64));
        title.setEffect(glow);

        Label subtitle = new Label("Visualize Your Mind");
        subtitle.setTextFill(Color.web("#08d9d6"));
        subtitle.setFont(Font.font("JetBrains Mono", FontWeight.NORMAL, 22));

        Button loginButton = new Button("Login");
        Button signupButton = new Button("Signup");
        Button guestButton = new Button("Continue as Guest");

        Button[] buttons = { loginButton, signupButton, guestButton };
        for (Button btn : buttons) {
            btn.setFont(Font.font("JetBrains Mono", FontWeight.BOLD, 20));
            btn.setTextFill(Color.WHITE);
            btn.setStyle(
                "-fx-background-color: #08d9d6;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 10 28 10 28;" +
                "-fx-cursor: hand;"
            );

            btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: #ff2e63;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 10 28 10 28;" +
                "-fx-cursor: hand;"
            ));
            btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: #08d9d6;" +
                "-fx-background-radius: 20;" +
                "-fx-padding: 10 28 10 28;" +
                "-fx-cursor: hand;"
            ));
        }

        // Direct scene loading logic
        loginButton.setOnAction(e -> loadScene("/views/Login.fxml", "Login - Neuromap"));
        signupButton.setOnAction(e -> loadScene("/views/Signup.fxml", "Signup - Neuromap"));
        guestButton.setOnAction(e -> {
            ui.MainCanvasView.launch(new Stage());
            ((Stage) this.getScene().getWindow()).close();
        });

        getChildren().addAll(title, subtitle, loginButton, signupButton, guestButton);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(1.4), this);
        scale.setFromX(0.9);
        scale.setFromY(0.9);
        scale.setToX(1);
        scale.setToY(1);

        FadeTransition fade = new FadeTransition(Duration.seconds(1.4), this);
        fade.setFromValue(0);
        fade.setToValue(1);

        scale.play();
        fade.play();
    }

    private void loadScene(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle(title);
            stage.show();

            ((Stage) this.getScene().getWindow()).close();  // Close title screen
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
