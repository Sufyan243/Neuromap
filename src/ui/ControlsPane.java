package ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.IdeaNode;
import utils.FileManager;
import model.CanvasState; // Make sure this is imported
import static ui.ThemeManager.Theme;
import ui.NeuromapCanvas;
import java.io.File;


public class ControlsPane extends HBox {

    private final ColorPicker colorPicker;
    private final Button saveButton;
    private final Button loadButton;
    private final ComboBox<Theme> themeSelector;
    private final ToggleButton emotionToggle;

    private final BreadcrumbBar breadcrumb;
    private final Button backButton;

    private final Button undoButton;
    private final Button redoButton;

    private final FileManager fileManager = new FileManager();

    public ControlsPane(NeuromapCanvas canvas) {
        setPadding(new Insets(10));
        setSpacing(10);
        ThemeManager.stylePane(this);

        breadcrumb = new BreadcrumbBar();
        backButton = new Button("⟵ Back");
        backButton.setOnAction(e -> canvas.goBack());

        canvas.setBreadcrumbUpdater(nav -> breadcrumb.update(nav));
        breadcrumb.setOnCrumbClicked(canvas::openSubMap);

        colorPicker   = new ColorPicker(Color.CORNFLOWERBLUE);
        saveButton    = new Button("💾 Save");
        loadButton    = new Button("📂 Load");
        undoButton    = new Button("↶ Undo");
        redoButton    = new Button("↷ Redo");
        emotionToggle = new ToggleButton("Emotion Colors");

        themeSelector = new ComboBox<>();
        themeSelector.getItems().addAll(Theme.values());
        themeSelector.setValue(ThemeManager.getCurrentTheme());

        // Add buttons to the top bar
        getChildren().addAll(
            backButton, breadcrumb,
            colorPicker, undoButton, redoButton,
            saveButton, loadButton,
            themeSelector, emotionToggle
        );

        colorPicker.setOnAction(e -> {
            IdeaNode selected = canvas.currentNodeList().stream()
                                       .filter(IdeaNode::isFocused)
                                       .findFirst()
                                       .orElse(null);

            Color picked = colorPicker.getValue();
            if (selected != null) selected.setColor(picked);
            canvas.setNodeColor(picked);
        });

        undoButton.setOnAction(e -> {
            canvas.requestFocus(); // Ensure canvas has focus
            CanvasState.getInstance().undo(canvas);
        });

        redoButton.setOnAction(e -> {
            canvas.requestFocus();
            CanvasState.getInstance().redo(canvas);
        });

        saveButton.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Save Neuromap");
            fc.getExtensionFilters()
              .add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
            File f = fc.showSaveDialog(new Stage());
            if (f != null) {
                fileManager.save(canvas.currentNodeList(),
                                 canvas.currentConnectionList(), f);
            }
        });

        loadButton.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Open Neuromap");
            fc.getExtensionFilters()
              .add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
            File f = fc.showOpenDialog(new Stage());
            if (f != null) fileManager.load(f, canvas);
        });

        themeSelector.setOnAction(e -> {
            Theme chosen = themeSelector.getValue();
            ThemeManager.applyTheme(getScene(), chosen);
            ThemeManager.stylePane(this);
            canvas.setStyle("-fx-background-color: transparent;");
            canvas.setNodeColor(ThemeManager.getDefaultNodeColor());
            FileManager.saveUserConfig(chosen);
        });

        emotionToggle.setOnAction(e -> {
            boolean enabled = emotionToggle.isSelected();
            applyEmotionRecursively(canvas.currentNodeList(), enabled);
        });
    }

    private void applyEmotionRecursively(java.util.List<IdeaNode> nodes, boolean enabled) {
        for (IdeaNode n : nodes) {
            n.setEmotionModeEnabled(enabled);
            applyEmotionRecursively(n.getSubNodes(), enabled);
        }
    }

    public ComboBox<Theme> getThemeSelector() {
        return themeSelector;
    }
}
