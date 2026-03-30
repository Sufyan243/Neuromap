
package ui;

import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.layout.Pane;

public class ThemeManager {

    // Enum for different themes
    public enum Theme {
        DARK,
        LIGHT,
        CYBERPUNK,
        RETRO_TERMINAL,
        MINIMAL_WHITE,
        OCEAN_BLUE,
        MIDNIGHT_JAZZ,
        SOLARIZED_DARK,
        GRUVBOX,
        NEON_NIGHT
    }

    // Default theme is DARK
    private static Theme currentTheme = Theme.DARK;

    // Apply selected theme to the scene
    public static void applyTheme(Scene scene, Theme theme) {
        currentTheme = theme;
        scene.getStylesheets().clear();
        String css = "/themes/" + theme.name().toLowerCase() + ".css";  // Load corresponding CSS for the theme
        scene.getStylesheets().add(css);
    }

    // Style the pane based on the selected theme
    public static void stylePane(Pane pane) {
        pane.getStyleClass().clear();
        pane.getStyleClass().add(currentTheme.name().toLowerCase() + "-pane");  // Add theme-specific class
    }

    // Get default color for nodes based on the selected theme
    public static Color getDefaultNodeColor() {
        return switch (currentTheme) {
            case DARK -> Color.CORNFLOWERBLUE;
            case LIGHT -> Color.DARKBLUE;
            case CYBERPUNK -> Color.HOTPINK;
            case RETRO_TERMINAL -> Color.LIME;
            case MINIMAL_WHITE -> Color.GRAY;
            case OCEAN_BLUE -> Color.DEEPSKYBLUE;
            case MIDNIGHT_JAZZ -> Color.ORANGE;
            case SOLARIZED_DARK -> Color.SANDYBROWN;
            case GRUVBOX -> Color.OLIVEDRAB;
            case NEON_NIGHT -> Color.LIGHTGREEN;
        };
    }

    // Get the currently selected theme
    public static Theme getCurrentTheme() {
        return currentTheme;
    }
}