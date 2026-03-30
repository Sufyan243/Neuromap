package model;

import javafx.event.Event;
import javafx.event.EventTarget;
import javafx.event.EventType;

public class NodeActionEvent extends Event {

    public static final EventType<NodeActionEvent> DUPLICATE = new EventType<>(Event.ANY, "DUPLICATE");
    public static final EventType<NodeActionEvent> DELETE = new EventType<>(Event.ANY, "DELETE");
    public static final EventType<NodeActionEvent> ADD_CHILD = new EventType<>(Event.ANY, "ADD_CHILD");
    public static final EventType<NodeActionEvent> CONNECT = new EventType<>(Event.ANY, "CONNECT");

    private final IdeaNode sourceNode;  // ✅ Strongly typed now

    public NodeActionEvent(EventType<? extends Event> eventType, IdeaNode sourceNode) {
        super(eventType);
        this.sourceNode = sourceNode;
    }

    public IdeaNode getSourceNode() {
        return sourceNode;
    }

    @Override
    public NodeActionEvent copyFor(Object newSource, EventTarget newTarget) {
        return new NodeActionEvent(getEventType(), sourceNode);
    }

    @Override
    public EventType<? extends NodeActionEvent> getEventType() {
        return (EventType<? extends NodeActionEvent>) super.getEventType();
    }
}