package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.ObjectProperty;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

import java.util.List;

/**
 * Keeps the {@code content} property of a pane with one content node in step
 * with its children, which are the pane's own parts and the content.
 *
 * <p>{@link Pane#getChildren()} is public, and FXML and Scene Builder add
 * children through it. A node added there becomes the content (the last one, if
 * there are more), a content removed there is no longer the content, and the
 * pane's own parts come back.
 *
 * <p>This happens in {@link #settle()}, which the pane calls when it is laid out
 * or asked for its content: a JavaFX list can't be changed from its own
 * listeners.
 */
final class ContentChild {
    private final ObservableList<Node> children;
    private final ObjectProperty<Node> content;
    private final List<Node> parts;
    private boolean updating;

    ContentChild(Pane pane, ObjectProperty<Node> content, Node... parts) {
        this.children = pane.getChildren();
        this.content = content;
        this.parts = List.of(parts);
        children.addAll(this.parts);
        content.addListener((obs, old, now) -> {
            boolean before = updating;
            updating = true;
            try {
                if (old != null) children.remove(old);
                if (now != null && !children.contains(now)) children.add(now);
            } finally {
                updating = before;
            }
        });
    }

    void settle() {
        if (updating) return;
        Node current = content.get();
        Node next = current != null && children.contains(current) ? current : null;
        for (Node child : children) {
            if (child != current && !parts.contains(child)) next = child;
        }
        boolean settled = next == current && children.containsAll(parts);
        if (settled || content.isBound()) return;

        updating = true;
        try {
            Node keep = next;
            children.removeIf(child -> child != keep && !parts.contains(child));
            for (int i = 0; i < parts.size(); i++) {
                if (!children.contains(parts.get(i))) children.add(Math.min(i, children.size()), parts.get(i));
            }
            if (next != current) content.set(next);
        } finally {
            updating = false;
        }
    }
}
