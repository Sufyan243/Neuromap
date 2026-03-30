package utils;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class RippleEffect {

    /**
     * Plays a ripple animation on the given Pane at (x, y) coordinates.
     * The ripple expands and fades out automatically.
     *
     * @param pane The Pane to add the ripple animation to.
     * @param x The x-coordinate for the ripple center.
     * @param y The y-coordinate for the ripple center.
     */
    public static void play(Pane pane, double x, double y) {
        Circle ripple = new Circle(x, y, 10, Color.web("#7f4f24", 0.5));
        ripple.setStroke(Color.web("#c2c5aa", 0.7));
        ripple.setStrokeWidth(2);
        ripple.setFill(null);
        ripple.setMouseTransparent(true);

        pane.getChildren().add(ripple);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(1), ripple);
        scale.setFromX(1);
        scale.setFromY(1);
        scale.setToX(4);
        scale.setToY(4);

        FadeTransition fade = new FadeTransition(Duration.seconds(1), ripple);
        fade.setFromValue(0.7);
        fade.setToValue(0);

        scale.play();
        fade.play();

        fade.setOnFinished(e -> pane.getChildren().remove(ripple));
    }
}