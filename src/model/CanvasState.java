package model;

import ui.NeuromapCanvas;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class CanvasState {
    private static final CanvasState instance = new CanvasState();
    private final Stack<Memento> undoStack = new Stack<>();
    private final Stack<Memento> redoStack = new Stack<>();

    public static CanvasState getInstance() {
        return instance;
    }

    public void saveState(NeuromapCanvas canvas) {
        List<IdeaNode> copiedNodes = deepCopyNodes(canvas.currentNodeList());
        List<Connection> copiedConnections = deepCopyConnections(canvas.currentConnectionList(), copiedNodes);
        undoStack.push(new Memento(copiedNodes, copiedConnections));
        redoStack.clear();
    }

    public void undo(NeuromapCanvas canvas) {
        if (!undoStack.isEmpty()) {
            List<IdeaNode> currentNodes = deepCopyNodes(canvas.currentNodeList());
            List<Connection> currentConnections = deepCopyConnections(canvas.currentConnectionList(), currentNodes);
            redoStack.push(new Memento(currentNodes, currentConnections));

            Memento prev = undoStack.pop();
            canvas.currentNodeList().clear();
            canvas.currentNodeList().addAll(prev.getNodes());
            canvas.currentConnectionList().clear();
            canvas.currentConnectionList().addAll(prev.getConnections());

            Platform.runLater(canvas::refreshView);
        }
    }

    public void redo(NeuromapCanvas canvas) {
        if (!redoStack.isEmpty()) {
            List<IdeaNode> currentNodes = deepCopyNodes(canvas.currentNodeList());
            List<Connection> currentConnections = deepCopyConnections(canvas.currentConnectionList(), currentNodes);
            undoStack.push(new Memento(currentNodes, currentConnections));

            Memento next = redoStack.pop();
            canvas.currentNodeList().clear();
            canvas.currentNodeList().addAll(next.getNodes());
            canvas.currentConnectionList().clear();
            canvas.currentConnectionList().addAll(next.getConnections());

            Platform.runLater(canvas::refreshView);
        }
    }

    private List<IdeaNode> deepCopyNodes(List<IdeaNode> original) {
        List<IdeaNode> copy = new ArrayList<>();
        for (IdeaNode node : original) {
            copy.add(node.cloneNode());
        }
        return copy;
    }

    private List<Connection> deepCopyConnections(List<Connection> original, List<IdeaNode> copiedNodes) {
        List<Connection> copy = new ArrayList<>();
        for (Connection conn : original) {
            IdeaNode source = findClonedNode(conn.getSource(), copiedNodes);
            IdeaNode target = findClonedNode(conn.getTarget(), copiedNodes);
            if (source != null && target != null) {
                copy.add(new Connection(source, target));
            } else {
                System.err.println("Warning: Failed to clone connection — source or target missing.");
            }
        }
        return copy;
    }

    private IdeaNode findClonedNode(IdeaNode original, List<IdeaNode> copiedNodes) {
        return copiedNodes.stream()
                .filter(n -> n.getUniqueId().equals(original.getUniqueId()))
                .findFirst()
                .orElse(null);
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
