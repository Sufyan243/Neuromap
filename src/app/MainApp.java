package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ui.TitleScreen;
import db.DatabaseManager;
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.initDatabase();
        TitleScreen titleScreen = new TitleScreen();

        Scene scene = new Scene(titleScreen, 600, 400);  
        primaryStage.setScene(scene);
        primaryStage.setTitle("Neuromap");
        primaryStage.show();
        
    }

    public static void main(String[] args) {
        launch(args);
    }
}
