package ui;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;

public class ShareDialog {

    public interface ShareCallback {
        void onShare(String email, String permission);
    }

    public static void show(Stage owner, int mapId, int ownerId, ShareCallback callback) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Share Map");

        Label emailLabel = new Label("Email:");
        TextField emailField = new TextField();

        Label permissionLabel = new Label("Permission:");
        ComboBox<String> permissionCombo = new ComboBox<>();
        permissionCombo.getItems().addAll("view", "edit");
        permissionCombo.setValue("view");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(emailLabel, 0, 0);
        grid.add(emailField, 1, 0);
        grid.add(permissionLabel, 0, 1);
        grid.add(permissionCombo, 1, 1);

        dialog.getDialogPane().setContent(grid);
        ButtonType shareButtonType = new ButtonType("Share", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(shareButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == shareButtonType) {
                String email = emailField.getText().trim();
                String permission = permissionCombo.getValue();
                callback.onShare(email, permission);
            }
            return null;
        });

        dialog.initOwner(owner);
        dialog.showAndWait();
    }
}
