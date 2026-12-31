package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;

/**
 * A group box: an etched frame with a title over its top edge, around
 * related controls (Notepad's Find dialog's "Direction"). The title sits 8px
 * from the left, the line passing through its middle.
 *
 * <p>Style class {@code group-box}, with {@code frame} (the etched edge) and
 * {@code title}; the padding is the room between the frame and the content.
 *
 * <p>It holds one node, its {@linkplain #contentProperty() content}: a node
 * added to {@link #getChildren()} replaces it. Use a layout pane for more.
 */
public class GroupBox extends Pane {
    private static final double TITLE_X = 6;

    private final Label title = new Label();
    private final Region frame = new Region();
    private final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");
    private final ContentChild contentChild = new ContentChild(this, content, frame, title);

    public GroupBox() {
        this("", null);
    }

    public GroupBox(String title, Node content) {
        getStyleClass().add("group-box");
        frame.getStyleClass().add("frame");
        this.title.getStyleClass().add("title");
        this.title.setMnemonicParsing(true);
        this.title.setText(title);
        setContent(content);
    }

    public final StringProperty titleProperty() { return title.textProperty(); }
    public final String getTitle() { return title.getText(); }
    public final void setTitle(String value) { title.setText(value); }

    public final ObjectProperty<Node> contentProperty() {
        contentChild.settle();
        return content;
    }
    public final Node getContent() { return contentProperty().get(); }
    public final void setContent(Node value) { content.set(value); }

    /** The title label, e.g. for {@link Label#setLabelFor}. */
    public Label getTitleLabel() {
        return title;
    }

    private double titleHeight() {
        return title.getText() == null || title.getText().isEmpty() ? 0 : title.prefHeight(-1);
    }

    @Override
    protected void layoutChildren() {
        double th = titleHeight();
        double lineY = Math.floor(th / 2);
        frame.resizeRelocate(0, lineY, getWidth(), Math.max(0, getHeight() - lineY));
        double tw = Math.min(title.prefWidth(-1), Math.max(0, getWidth() - 2 * TITLE_X));
        title.resizeRelocate(TITLE_X, 0, tw, th);
        title.setVisible(th > 0);
        Node c = getContent();
        if (c != null) {
            Insets in = getInsets();
            c.resizeRelocate(in.getLeft(), th + in.getTop(),
                    Math.max(0, getWidth() - in.getLeft() - in.getRight()),
                    Math.max(0, getHeight() - th - in.getTop() - in.getBottom()));
        }
    }

    /** Horizontal when the content's height depends on its width (it has wrapped text). */
    @Override
    public Orientation getContentBias() {
        Node c = getContent();
        return c != null && c.getContentBias() == Orientation.HORIZONTAL ? Orientation.HORIZONTAL : null;
    }

    @Override
    protected double computePrefWidth(double height) {
        Insets in = getInsets();
        Node c = getContent();
        double cw = c == null ? 0 : c.prefWidth(-1);
        return Math.max(in.getLeft() + cw + in.getRight(), title.prefWidth(-1) + 2 * TITLE_X);
    }

    @Override
    protected double computePrefHeight(double width) {
        Insets in = getInsets();
        Node c = getContent();
        // The content is asked at the width it will get, so wrapped text counts all its lines.
        double w = width < 0 ? prefWidth(-1) : width;
        double ch = c == null ? 0 : c.prefHeight(Math.max(0, w - in.getLeft() - in.getRight()));
        return titleHeight() + in.getTop() + ch + in.getBottom();
    }

    @Override
    protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }
}
