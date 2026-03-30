package model;

import model.Connection;
import model.IdeaNode;

import java.util.ArrayList;
import java.util.List;

public class Memento {
    private final List<IdeaNode> nodes;
    private final List<Connection> connections;

    public Memento(List<IdeaNode> originalNodes, List<Connection> originalConnections) {
        // Clone nodes
        this.nodes = new ArrayList<>();
        for (IdeaNode node : originalNodes) {
            this.nodes.add(node.cloneNode());  // Use cloneNode() method
        }

        // Clone connections with reference to cloned nodes
        this.connections = new ArrayList<>();
        for (Connection conn : originalConnections) {
            try {
                this.connections.add(conn.cloneConnection(this.nodes));
            } catch (RuntimeException e) {
                System.err.println("Error cloning connection: " + e.getMessage());
            }
        }
    }

    public List<IdeaNode> getNodes() {
        return nodes;
    }

    public List<Connection> getConnections() {
        return connections;
    }
}
