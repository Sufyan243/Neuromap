package ui;

import javafx.application.Platform;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import model.IdeaNode;
import services.AIService;

import java.util.List;

/**
 * Adds right-click context menu to IdeaNodes.
 */
public class ContextMenuHandler {

    /**
     * Attach a context-menu with “Expand with AI” to a node.
     *
     * @param node   the IdeaNode
     * @param canvas reference to the NeuromapCanvas for adding nodes
     */
    public static void attachContextMenu(IdeaNode node, NeuromapCanvas canvas) {
        ContextMenu menu = new ContextMenu();

        MenuItem expand = new MenuItem("🧠 Expand with AI");
        expand.setOnAction(e -> {
            // Off-thread API call to avoid freezing UI
            new Thread(() -> {
                try {
                    List<String> ideas = AIService.fetchRelatedIdeas(node.getText());
                    Platform.runLater(() ->
                            canvas.addAIExpandedNodes(node, ideas));
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();
        });

        menu.getItems().add(expand);

        node.setOnContextMenuRequested(e ->
                menu.show(node, e.getScreenX(), e.getScreenY()));
    }
}
