package ui;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import model.Connection;
import model.IdeaNode;
import model.IdeaNode.NodeType;
import services.AIService;
import services.WebcamFeedService;
import model.CanvasState;
import utils.ParticleEmitter;
import utils.ZoomManager;

import java.util.*;
import java.util.function.Consumer;

public class NeuromapCanvas extends Pane {

    private final List<IdeaNode> rootNodes = new ArrayList<>();
    private final List<Connection> rootConnections = new ArrayList<>();

    private final Stack<IdeaNode> nav = new Stack<>();
    private IdeaNode currentRoot = null;

    private IdeaNode selectedNode = null;
    private Color currentNodeColor = Color.CORNFLOWERBLUE;

    private Consumer<Stack<IdeaNode>> breadcrumbUpdater;

    private final ZoomManager zoomManager = new ZoomManager();
    private double dragStartX, dragStartY;
    private double initialTranslateX, initialTranslateY;

    private WebcamFeedService webcamFeedService = new WebcamFeedService();
    private Label expressionLabel = new Label("Expression: neutral");
    private boolean emotionModeEnabled = true;
    private IdeaNode activeNode = null;

    public NeuromapCanvas() {
        setStyle("-fx-background-color: #1e1e1e;");
        setOnMouseClicked(this::handleCanvasClick);
        setupZoomAndPan();
        setupUndoRedoKeys();
        setupWebcamExpressionDetection();
    }

    private void setupZoomAndPan() {
        setOnScroll(e -> {
            double factor = e.getDeltaY() > 0 ? zoomManager.zoomIn() : zoomManager.zoomOut();
            setScaleX(factor);
            setScaleY(factor);
        });

        setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.MIDDLE) {
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
                initialTranslateX = getTranslateX();
                initialTranslateY = getTranslateY();
            }
        });

        setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.MIDDLE) {
                double dx = e.getSceneX() - dragStartX;
                double dy = e.getSceneY() - dragStartY;
                setTranslateX(initialTranslateX + dx);
                setTranslateY(initialTranslateY + dy);
            }
        });
    }

    private void setupUndoRedoKeys() {
        setOnKeyPressed(e -> {
            if (e.isControlDown() && e.getCode() == KeyCode.Z) {
                CanvasState.getInstance().undo(this);
            } else if (e.isControlDown() && e.getCode() == KeyCode.Y) {
                CanvasState.getInstance().redo(this);
            }
        });
        setFocusTraversable(true);
    }

    private void setupWebcamExpressionDetection() {
        expressionLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: darkred;");
        expressionLabel.setTranslateX(10);
        expressionLabel.setTranslateY(10);
        getChildren().add(expressionLabel);

        webcamFeedService.start(emotion -> {
            Platform.runLater(() -> {
                expressionLabel.setText("Expression: " + emotion);
                if (activeNode != null && emotionModeEnabled) {
                    activeNode.setText("Auto-" + emotion);
                }
            });
        });
    }

    public void addNode(IdeaNode node) {
        CanvasState.getInstance().saveState(this);
        finishNodeSetup(node);
        currentNodeList().add(node);
        getChildren().add(node);
        activeNode = node;
    }

    private void handleCanvasClick(MouseEvent e) {
        IdeaNode clicked = getNodeAt(e.getX(), e.getY());

        if (e.getClickCount() == 2 && e.getButton() == MouseButton.PRIMARY) {
            if (clicked == null && e.getTarget() == this) {
                CanvasState.getInstance().saveState(this);
                addFreshNode("Idea", e.getX(), e.getY());
                playRippleEffect(e.getX(), e.getY());
            } else if (clicked != null) {
                openSubMap(clicked);
            }
            return;
        }

        if (e.getButton() == MouseButton.SECONDARY && selectedNode != null) {
            if (clicked != null && clicked != selectedNode) {
                CanvasState.getInstance().saveState(this);
                connectNodes(selectedNode, clicked);
                selectedNode = null;
            }
        } else if (e.getButton() == MouseButton.PRIMARY) {
            selectedNode = clicked;
            activeNode = clicked;
        }
    }

    private ContextMenu createShapeAndAIMenu(IdeaNode node) {
        ContextMenu menu = new ContextMenu();

        MenuItem idea = new MenuItem("Set IDEA (Rectangle)");
        MenuItem question = new MenuItem("Set QUESTION (Ellipse)");
        MenuItem task = new MenuItem("Set TASK (Hexagon)");
        MenuItem decision = new MenuItem("Set DECISION (Triangle)");

        idea.setOnAction(e -> {
            CanvasState.getInstance().saveState(this);
            node.changeShape(NodeType.IDEA);
        });

        question.setOnAction(e -> {
            CanvasState.getInstance().saveState(this);
            node.changeShape(NodeType.QUESTION);
        });

        task.setOnAction(e -> {
            CanvasState.getInstance().saveState(this);
            node.changeShape(NodeType.TASK);
        });

        decision.setOnAction(e -> {
            CanvasState.getInstance().saveState(this);
            node.changeShape(NodeType.DECISION);
        });

        MenuItem expandAI = new MenuItem("\uD83E\uDDE0 Expand with AI");
        expandAI.setOnAction(e -> {
            CanvasState.getInstance().saveState(this);
            triggerAIExpansion(node);
        });

        menu.getItems().addAll(expandAI, idea, question, task, decision);
        return menu;
    }

    private void triggerAIExpansion(IdeaNode parent) {
        new Thread(() -> {
            try {
                List<String> ideas = AIService.fetchRelatedIdeas(parent.getText());
                Platform.runLater(() -> {
                    CanvasState.getInstance().saveState(this);
                    addAIExpandedNodes(parent, ideas);
                });
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    private void addFreshNode(String title, double x, double y) {
        IdeaNode n = new IdeaNode(title, x, y, currentNodeColor);
        addNodeToCurrentMap(n);
        activeNode = n;
    }

    private void addNodeToCurrentMap(IdeaNode n) {
        finishNodeSetup(n);
        currentNodeList().add(n);
        getChildren().add(n);
    }

    private void finishNodeSetup(IdeaNode n) {
        n.setPositionListener(this::updateConnectionsForNode);
        n.setParticleEmitter(new ParticleEmitter(this, Color.web("#a68a64"), 4));
        n.setDeepDiveListener(this::openSubMap);
        ContextMenu menu = createShapeAndAIMenu(n);
        n.setOnContextMenuRequested(ev -> menu.show(n, ev.getScreenX(), ev.getScreenY()));
    }

    public void addAIExpandedNodes(IdeaNode parent, List<String> ideas) {
        double base = 360.0 / ideas.size();
        double r = 180;

        for (int i = 0; i < ideas.size(); i++) {
            double angle = Math.toRadians(i * base);
            double x = parent.getLayoutX() + Math.cos(angle) * r;
            double y = parent.getLayoutY() + Math.sin(angle) * r;

            IdeaNode child = new IdeaNode(ideas.get(i), x, y, Color.LIGHTSKYBLUE);
            addNodeToCurrentMap(child);
            connectNodes(parent, child);
        }
        refreshConnections();
    }

    public void openSubMap(IdeaNode node) {
        CanvasState.getInstance().saveState(this);
        nav.push(node);
        currentRoot = node;
        refreshView();
    }

    public void goBack() {
        if (!nav.isEmpty()) {
            CanvasState.getInstance().saveState(this);
            nav.pop();
            currentRoot = nav.isEmpty() ? null : nav.peek();
            refreshView();
        }
    }

    public void setBreadcrumbUpdater(Consumer<Stack<IdeaNode>> updater) {
        this.breadcrumbUpdater = updater;
        updateBreadcrumb();
    }

    private IdeaNode getNodeAt(double x, double y) {
        return currentNodeList().stream()
                .filter(n -> x >= n.getLayoutX() && x <= n.getLayoutX() + n.getNodeWidth()
                        && y >= n.getLayoutY() && y <= n.getLayoutY() + n.getNodeHeight())
                .findFirst().orElse(null);
    }

    private void updateConnectionsForNode(IdeaNode n) {
        currentConnectionList().stream()
                .filter(c -> c.getSource() == n || c.getTarget() == n)
                .forEach(Connection::updatePosition);
    }

    private void playRippleEffect(double x, double y) {
        Circle ripple = new Circle(x, y, 10, Color.web("#7f4f24", 0.5));
        ripple.setStroke(Color.web("#c2c5aa", 0.7));
        ripple.setStrokeWidth(2);
        ripple.setFill(null);
        ripple.setMouseTransparent(true);
        getChildren().add(ripple);

        ScaleTransition s = new ScaleTransition(Duration.seconds(1), ripple);
        s.setToX(4);
        s.setToY(4);
        FadeTransition f = new FadeTransition(Duration.seconds(1), ripple);
        f.setFromValue(0.7);
        f.setToValue(0);

        s.play();
        f.play();
        f.setOnFinished(e -> getChildren().remove(ripple));
    }

    public void setNodeColor(Color c) {
        currentNodeColor = c;
    }

    public List<IdeaNode> currentNodeList() {
        return currentRoot == null ? rootNodes : currentRoot.getSubNodes();
    }

    public List<Connection> currentConnectionList() {
        return currentRoot == null ? rootConnections : currentRoot.getSubConnections();
    }

    public void refreshConnections() {
        currentConnectionList().forEach(Connection::updatePosition);
    }

    public void clearCanvas() {
        CanvasState.getInstance().saveState(this);
        getChildren().clear();
        rootNodes.clear();
        rootConnections.clear();
        nav.clear();
        currentRoot = null;
        updateBreadcrumb();
    }

    public void connectNodes(IdeaNode a, IdeaNode b) {
        Connection c = new Connection(a, b);
        currentConnectionList().add(c);
        getChildren().addAll(c.getLine(), c.getArrow());
        c.triggerSpark(this);
    }

    public void refreshView() {
        getChildren().clear();
        getChildren().addAll(currentNodeList());
        currentConnectionList().forEach(c -> getChildren().addAll(c.getLine(), c.getArrow()));
        getChildren().add(expressionLabel);
        updateBreadcrumb();
    }

    private void updateBreadcrumb() {
        if (breadcrumbUpdater != null) {
            breadcrumbUpdater.accept(nav);
        }
    }

    public void setRootNodes(List<IdeaNode> nodes) {
        rootNodes.clear();
        rootNodes.addAll(nodes);
    }

    public void setRootConnections(List<Connection> connections) {
        rootConnections.clear();
        rootConnections.addAll(connections);
    }

    public Stack<IdeaNode> getNavStack() {
        return nav;
    }

    public void setNavStack(Stack<IdeaNode> navStack) {
        nav.clear();
        nav.addAll(navStack);
        currentRoot = nav.isEmpty() ? null : nav.peek();
    }
}
