package utils;

import javafx.animation.FadeTransition;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class ParticleEmitter {
    private final Pane parentPane;
    private final Color particleColor;
    private final double particleRadius;

    public ParticleEmitter(Pane parentPane, Color particleColor, double particleRadius) {
        this.parentPane = parentPane;
        this.particleColor = particleColor;
        this.particleRadius = particleRadius;
    }

    public void emit(double x, double y) {
        Circle particle = new Circle(x, y, particleRadius, particleColor);
        DropShadow glow = new DropShadow(10, Color.web("#8e2de2"));
        particle.setEffect(glow);
        particle.setMouseTransparent(true);

        parentPane.getChildren().add(particle);

        FadeTransition fade = new FadeTransition(Duration.seconds(0.8), particle);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(e -> parentPane.getChildren().remove(particle));
        fade.play();
    }
}