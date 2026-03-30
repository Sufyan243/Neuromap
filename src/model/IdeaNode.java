package model;

import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import utils.EmotionAnalyzer;
import utils.ParticleEmitter;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class IdeaNode extends StackPane {

    public static boolean globalEmotionMode = false; // ✅ NEW: Global flag

    private String uniqueId = UUID.randomUUID().toString();
    private Shape background;
    private NodeType currentType;

    private final Label label;
    private final TextField editor;

    private double mouseX, mouseY;
    private ParticleEmitter particleEmitter;
    private String emotion;

    private Color defaultColor;
    private final BooleanProperty emotionModeEnabled = new SimpleBooleanProperty(false);

    private final List<IdeaNode> subNodes = new ArrayList<>();
    private final List<Connection> subConnections = new ArrayList<>();
    private IdeaNode parentNode = null;
    private DeepDiveListener deepDiveListener;

    private final List<String> tags = new ArrayList<>();
    private final Label tagLabel = new Label();

    public enum NodeType { IDEA, QUESTION, TASK, DECISION }

    public IdeaNode(String text, double x, double y, Color color) {
        this.uniqueId = UUID.randomUUID().toString();
        this.label = new Label(text);
        this.editor = new TextField(text);
        this.currentType = NodeType.IDEA;

        this.background = createShape(currentType);
        applyShapeStyle(background);

        this.defaultColor = color;
        this.emotion = EmotionAnalyzer.detectEmotion(text);

        setLayoutX(x);
        setLayoutY(y);
        getChildren().addAll(background, label);

        // ✅ NEW: Sync emotion mode globally
        setEmotionModeEnabled(globalEmotionMode);

        updateStyle();

        editor.setOnAction(e -> finishEditing());
        editor.focusedProperty().addListener((obs, wf, nf) -> {
            if (!nf) finishEditing();
        });

        editor.textProperty().addListener((obs, oldText, newText) -> {
            if (emotionModeEnabled.get()) {
                emotion = EmotionAnalyzer.detectEmotion(newText);
                updateStyle();
            }
        });

        label.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) enableTextEditing();
        });

        background.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                if (deepDiveListener != null) deepDiveListener.onEnterSubMap(this);
            }
        });

        setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                mouseX = e.getSceneX() - getLayoutX();
                mouseY = e.getSceneY() - getLayoutY();
            }
        });

        setOnMouseDragged(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                setLayoutX(e.getSceneX() - mouseX);
                setLayoutY(e.getSceneY() - mouseY);
                if (positionListener != null) positionListener.onPositionChanged(this);
                if (particleEmitter != null) particleEmitter.emit(e.getSceneX(), e.getSceneY());
            }
        });

        emotionModeEnabled.addListener((obs, ov, nv) -> updateStyle());
    }

    public IdeaNode(IdeaNode original) {
        this(original.getText(), original.getLayoutX(), original.getLayoutY(), original.getColor());
        this.setUniqueId(original.getUniqueId());
        this.changeShape(original.getCurrentType());
        for (String tag : original.getTags()) this.addTag(tag);
        this.setEmotionModeEnabled(original.emotionModeEnabled.get());
    }

    public IdeaNode cloneNode() {
        return new IdeaNode(this);
    }

    public List<IdeaNode> getSubNodes() {
        return subNodes;
    }

    public List<Connection> getSubConnections() {
        return subConnections;
    }

    public void addSubNode(IdeaNode node) {
        subNodes.add(node);
        node.setParentNode(this);
        updateStyle();
    }

    public boolean hasSubMap() {
        return !subNodes.isEmpty();
    }

    public IdeaNode getParentNode() {
        return parentNode;
    }

    public void setParentNode(IdeaNode parent) {
        this.parentNode = parent;
    }

    public void setDeepDiveListener(DeepDiveListener listener) {
        this.deepDiveListener = listener;
    }

    public interface DeepDiveListener {
        void onEnterSubMap(IdeaNode node);
    }

    public void addTag(String tag) {
        if (!tags.contains(tag)) {
            tags.add(tag);
            updateTagLabel();
        }
    }

    public void removeTag(String tag) {
        tags.remove(tag);
        updateTagLabel();
    }

    public List<String> getTags() {
        return tags;
    }

    public void clearTags() {
        tags.clear();
        updateTagLabel();
    }

    private void updateTagLabel() {
        if (tags.isEmpty()) {
            getChildren().remove(tagLabel);
        } else {
            tagLabel.setText(String.join(", ", tags));
            tagLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: gray;");
            tagLabel.setTranslateY(30);
            tagLabel.setMouseTransparent(true);
            if (!getChildren().contains(tagLabel)) getChildren().add(tagLabel);
        }
    }

    private Shape createShape(NodeType type) {
        return switch (type) {
            case QUESTION -> new Ellipse(75, 25);
            case TASK -> hexagon(75, 25, 60, 25);
            case DECISION -> triangle();
            default -> roundedRect();
        };
    }

    private Rectangle roundedRect() {
        Rectangle r = new Rectangle(150, 50);
        r.setArcWidth(10);
        r.setArcHeight(10);
        return r;
    }

    private Polygon triangle() {
        return new Polygon(75.0, 0.0, 150.0, 50.0, 0.0, 50.0);
    }

    private Polygon hexagon(double cx, double cy, double rx, double ry) {
        Polygon p = new Polygon();
        for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(60 * i);
            p.getPoints().addAll(cx + rx * Math.cos(a), cy + ry * Math.sin(a));
        }
        return p;
    }

    private void applyShapeStyle(Shape s) {
        s.setStroke(Color.DARKGRAY);
        DropShadow ds = new DropShadow(2, 2, 2, Color.gray(0.5));
        s.setEffect(ds);
    }

    public void enableTextEditing() {
        if (!getChildren().contains(editor)) {
            getChildren().remove(label);
            editor.setText(label.getText());
            getChildren().add(editor);
            editor.requestFocus();
        }
    }

    private void finishEditing() {
        setText(editor.getText());
        getChildren().remove(editor);
        getChildren().add(label);
    }

    public void setText(String txt) {
        label.setText(txt);
        emotion = EmotionAnalyzer.detectEmotion(txt);
        updateStyle();
    }

    public String getText() {
        return label.getText();
    }

    public void setColor(Color c) {
        defaultColor = c;
        updateStyle();
    }

    public Color getColor() {
        return (Color) background.getFill();
    }

    public void changeShape(NodeType t) {
        getChildren().remove(background);
        background = createShape(t);
        currentType = t;
        applyShapeStyle(background);
        getChildren().add(0, background);
        updateStyle();
    }

    public double getNodeWidth() {
        if (background instanceof Rectangle r) return r.getWidth();
        if (background instanceof Ellipse e) return e.getRadiusX() * 2;
        return 150;
    }

    public double getNodeHeight() {
        if (background instanceof Rectangle r) return r.getHeight();
        if (background instanceof Ellipse e) return e.getRadiusY() * 2;
        return 50;
    }

    public NodeType getCurrentType() {
        return currentType;
    }

    public void setEmotionModeEnabled(boolean b) {
        emotionModeEnabled.set(b);
    }

    public String getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(String id) {
        this.uniqueId = id;
    }

    private Color emotionColor(String emotion) {
        return switch (emotion.toLowerCase()) {
          case "joy" -> Color.LIGHTGOLDENRODYELLOW;   
    case "sadness" -> Color.CORNFLOWERBLUE;     
    case "anger" -> Color.FIREBRICK;           
    case "fear" -> Color.SLATEBLUE;             
    case "surprise" -> Color.ORANGE;            
    default -> Color.LIGHTGRAY;                 
};
    }

    private void updateStyle() {
        background.setFill(emotionModeEnabled.get() ? emotionColor(emotion) : defaultColor);

        if (hasSubMap()) {
            background.setEffect(new Glow(0.6));
            if (!getChildren().contains(subMapIndicator)) getChildren().add(subMapIndicator);
        } else {
            applyShapeStyle(background);
            getChildren().remove(subMapIndicator);
        }

        updateTagLabel();
    }

    private final Label subMapIndicator = createSubMapIndicator();

    private Label createSubMapIndicator() {
        Label lbl = new Label("\u22ef");
        lbl.setStyle("-fx-font-size: 18px; -fx-text-fill: darkblue; -fx-font-weight: bold;");
        lbl.setMouseTransparent(true);
        lbl.setTranslateX(60);
        lbl.setTranslateY(-20);
        return lbl;
    }

    public interface PositionListener {
        void onPositionChanged(IdeaNode n);
    }

    private PositionListener positionListener;

    public void setPositionListener(PositionListener l) {
        positionListener = l;
    }

    public void setParticleEmitter(ParticleEmitter p) {
        particleEmitter = p;
    }
}
