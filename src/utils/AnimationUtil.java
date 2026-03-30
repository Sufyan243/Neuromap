package utils;  // or ui.util

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Path;
import javafx.util.Duration;

public class AnimationUtil {

    // Soft pulsing glow animation (for connections)
    public static void createPulseAnimation(Node node) {
        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1), node);
        pulse.setFromX(1);
        pulse.setFromY(1);
        pulse.setToX(1.05);
        pulse.setToY(1.05);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();
    }

    // Ripple effect on node addition
    public static void playRippleEffect(Pane canvas, double x, double y) {
        Circle ripple = new Circle(x, y, 10, Color.web("#7f4f24", 0.5));
        ripple.setStroke(Color.web("#c2c5aa", 0.7));
        ripple.setStrokeWidth(2);
        ripple.setFill(null);
        ripple.setMouseTransparent(true);

        canvas.getChildren().add(ripple);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(1), ripple);
        scale.setFromX(1);
        scale.setFromY(1);
        scale.setToX(4);
        scale.setToY(4);

        FadeTransition fade = new FadeTransition(Duration.seconds(1), ripple);
        fade.setFromValue(0.7);
        fade.setToValue(0);

        ParallelTransition pt = new ParallelTransition(scale, fade);
        pt.setOnFinished(e -> canvas.getChildren().remove(ripple));
        pt.play();
    }

    // Spark effect (example, path should be connection line path)
    public static void playSparkEffect(Pane canvas, Path path) {
        Circle spark = new Circle(5, Color.web("#ffdd55"));
        spark.setMouseTransparent(true);

        canvas.getChildren().add(spark);

        PathTransition pt = new PathTransition(Duration.seconds(1), path, spark);
        pt.setCycleCount(1);

        pt.setOnFinished(e -> canvas.getChildren().remove(spark));
        pt.play();
    }

    // Emit a single fading particle at (x,y)
    public static void emitParticle(Pane canvas, double x, double y) {
        Circle particle = new Circle(x, y, 4, Color.web("#a68a64", 0.7));
        particle.setMouseTransparent(true);
        canvas.getChildren().add(particle);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.8), particle);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setOnFinished(e -> canvas.getChildren().remove(particle));
        fade.play();
    }
}