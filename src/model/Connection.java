package model;

import javafx.animation.*;
import javafx.scene.effect.Glow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.util.Duration;

import java.util.List;

public class Connection  {
    private final IdeaNode source;
    private final IdeaNode target;
    private final Line line;
    private final Polygon arrow;
    private final Timeline pulseTimeline;
    

    public Connection(IdeaNode source, IdeaNode target) {
        this.source = source;
        this.target = target;

        line = new Line();
        line.setStrokeWidth(2);
        line.setStroke(Color.GRAY);

        arrow = new Polygon();
        arrow.setFill(Color.GRAY);

        updatePosition();
        pulseTimeline = createPulseAnimation();
        pulseTimeline.play();
    }

    public void updatePosition() {
        double startX = source.getLayoutX() + source.getWidth() / 2;
        double startY = source.getLayoutY() + source.getHeight() / 2;
        double endX = target.getLayoutX() + target.getWidth() / 2;
        double endY = target.getLayoutY() + target.getHeight() / 2;

        line.setStartX(startX);
        line.setStartY(startY);
        line.setEndX(endX);
        line.setEndY(endY);

        double arrowLength = 10;
        double arrowWidth = 7;

        double dx = endX - startX;
        double dy = endY - startY;
        double angle = Math.atan2(dy, dx);

        double x1 = endX - arrowLength * Math.cos(angle - Math.PI / 6);
        double y1 = endY - arrowLength * Math.sin(angle - Math.PI / 6);
        double x2 = endX - arrowLength * Math.cos(angle + Math.PI / 6);
        double y2 = endY - arrowLength * Math.sin(angle + Math.PI / 6);

        arrow.getPoints().setAll(endX, endY, x1, y1, x2, y2);
    }

    private Timeline createPulseAnimation() {
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(line.strokeProperty(), Color.LIGHTBLUE),
                        new KeyValue(arrow.fillProperty(), Color.LIGHTBLUE)
                ),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(line.strokeProperty(), Color.GRAY),
                        new KeyValue(arrow.fillProperty(), Color.GRAY)
                )
        );
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.setAutoReverse(true);
        return timeline;
    }

    public void triggerSpark(Pane canvas) {
        double startX = line.getStartX();
        double startY = line.getStartY();
        double endX = line.getEndX();
        double endY = line.getEndY();

        Circle spark = new Circle(5, Color.YELLOW);
        spark.setEffect(new Glow(1.0));
        spark.setTranslateX(startX);
        spark.setTranslateY(startY);

        Path path = new Path();
        path.getElements().add(new MoveTo(startX, startY));
        path.getElements().add(new LineTo(endX, endY));

        PathTransition transition = new PathTransition(Duration.seconds(0.5), path, spark);
        transition.setOnFinished(e -> canvas.getChildren().remove(spark));

        canvas.getChildren().add(spark);
        transition.play();
    }

    public Line getLine() {
        return line;
    }

    public Polygon getArrow() {
        return arrow;
    }

    public IdeaNode getSource() {
        return source;
    }

    public IdeaNode getTarget() {
        return target;
    }
public Connection cloneConnection(List<IdeaNode> clonedNodes) {
    IdeaNode clonedSource = findClonedNode(this.getSource(), clonedNodes, "source");
    IdeaNode clonedTarget = findClonedNode(this.getTarget(), clonedNodes, "target");
    return new Connection(clonedSource, clonedTarget);
}

private IdeaNode findClonedNode(IdeaNode original, List<IdeaNode> clonedList, String label) {
    return clonedList.stream()
        .filter(n -> n.getUniqueId().equals(original.getUniqueId()))
        .findFirst()
        .orElseThrow(() -> new RuntimeException("No matching node found for connection " + label + ": " + original.getUniqueId()));
}


}
