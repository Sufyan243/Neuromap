package ui;

import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import model.IdeaNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.function.Consumer;

/**
 * Tiny breadcrumb bar showing the navigation path inside nested “Node DNA” maps.
 * Supply it with the current navigation stack and optionally listen for crumb clicks.
 */
public class BreadcrumbBar extends HBox {

    /** Nodes in order: root … current. */
    private final List<IdeaNode> pathNodes = new ArrayList<>();

    /** Callback fired when a breadcrumb ( *except* the last / current one ) is clicked. */
    private Consumer<IdeaNode> onCrumbClicked;

    public BreadcrumbBar() {
        setSpacing(5);
        setStyle("-fx-padding: 6px 10px; -fx-background-color: #2e2e2e;");
    }

    /* ───────────────  Public API  ─────────────── */

    /** Refresh breadcrumbs from a navigation stack supplied by NeuromapCanvas. */
    public void update(Stack<IdeaNode> navStack) {
        pathNodes.clear();
        pathNodes.addAll(navStack);                 // bottom → top order
        refreshUI();
    }

    /** Wire a listener that receives the IdeaNode represented by the crumb the user selects. */
    public void setOnCrumbClicked(Consumer<IdeaNode> listener) {
        this.onCrumbClicked = listener;
    }

    /* ───────────────  Internal rendering  ─────────────── */
    private void refreshUI() {
        getChildren().clear();

        for (int i = 0; i < pathNodes.size(); i++) {
            IdeaNode node = pathNodes.get(i);
            Label crumb = new Label(node.getText());
            crumb.setFont(Font.font("Segoe UI Semibold", 13));
            crumb.setTextFill(i == pathNodes.size() - 1 ? Color.WHITE : Color.LIGHTGRAY);

            // Make intermediate crumbs clickable (not the last/current one)
            if (i < pathNodes.size() - 1) {
                crumb.setOnMouseClicked(e -> {
                    if (e.getButton() == MouseButton.PRIMARY && onCrumbClicked != null) {
                        onCrumbClicked.accept(node);
                    }
                });
                crumb.setStyle("-fx-cursor: hand;");
            }

            getChildren().add(crumb);

            // Add separator “>” except after last crumb
            if (i < pathNodes.size() - 1) {
                Label sep = new Label(">");
                sep.setFont(Font.font("Segoe UI", 13));
                sep.setTextFill(Color.DARKGRAY);
                getChildren().add(sep);
            }
        }
    }
}
