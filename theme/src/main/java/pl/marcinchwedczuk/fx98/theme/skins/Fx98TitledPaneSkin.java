package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.TitledPane;
import javafx.scene.control.skin.TitledPaneSkin;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;

/**
 * A TitledPane skin that draws a pane that can't collapse as a Windows group
 * box: an etched frame whose top line runs through the middle of the title,
 * the title (on the face colour, so it breaks the line) 6px from the left.
 * As the controls module's GroupBox.
 *
 * <p>Such a pane gets the {@code :group-box} pseudo-class; its frame is a
 * {@code .frame} region behind the title and the content. A pane that can
 * collapse keeps TitledPaneSkin's layout (a title bar above the content).
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98TitledPaneSkin extends TitledPaneSkin {
    private static final PseudoClass GROUP_BOX = PseudoClass.getPseudoClass("group-box");
    /** The title's distance from the frame's left edge (its padding adds 2). */
    private static final double TITLE_X = 6;

    private final Region frame = new Region();
    /** TitledPaneSkin's arrow; its title keeps room for it even when it's gone. */
    private Region arrow;

    public Fx98TitledPaneSkin(TitledPane control) {
        super(control);
        frame.getStyleClass().add("frame");
        frame.setManaged(false);
        frame.setMouseTransparent(true);
        getChildren().addFirst(frame);
        registerChangeListener(control.collapsibleProperty(), e -> update());
        update();
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) return;
        getChildren().remove(frame);
        pseudoClassStateChanged(GROUP_BOX, false);
        if (arrow != null) {
            arrow.setPrefSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
            arrow.setMinSize(Region.USE_COMPUTED_SIZE, Region.USE_COMPUTED_SIZE);
        }
        super.dispose();
    }

    private boolean isGroupBox() {
        return !getSkinnable().isCollapsible();
    }

    private void update() {
        Region title = title();
        if (title != null) {
            for (Node n : title.getChildrenUnmodifiable()) {
                if (n.getStyleClass().contains("arrow-button") && n instanceof Region r) arrow = r;
            }
        }
        // The title region lays its text out after the arrow's width, also
        // when the arrow is not shown (and keeps its height): none for a group box.
        if (arrow != null) {
            double size = isGroupBox() ? 0 : Region.USE_COMPUTED_SIZE;
            arrow.setPrefSize(size, size);
            arrow.setMinSize(isGroupBox() ? 0 : Region.USE_COMPUTED_SIZE, isGroupBox() ? 0 : Region.USE_COMPUTED_SIZE);
        }
        pseudoClassStateChanged(GROUP_BOX, isGroupBox());
        frame.setVisible(isGroupBox());
        if (title != null) title.requestLayout();
        getSkinnable().requestLayout();
    }

    private Region title() {
        for (Node n : getChildren()) {
            if (n.getStyleClass().contains("title") && n instanceof Region r) return r;
        }
        return null;
    }

    private Region contentContainer() {
        for (Node n : getChildren()) {
            if (n != frame && !n.getStyleClass().contains("title") && n instanceof Region r) return r;
        }
        return null;
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
        super.layoutChildren(x, y, w, h);
        Region title = title();
        if (!isGroupBox() || title == null) return;

        // The title as wide as its text, over the frame's top line.
        double titleHeight = title.getHeight();
        double titleWidth = Math.min(snapSizeX(title.prefWidth(-1)), Math.max(0, w - 2 * TITLE_X));
        title.resize(titleWidth, titleHeight);
        title.relocate(snapPositionX(x + TITLE_X), title.getLayoutY());

        double lineY = Math.floor(titleHeight / 2);
        frame.resizeRelocate(x, snapPositionY(y + lineY), w, Math.max(0, h - lineY));

        // TitledPaneSkin clips the content to its height; keep it so.
        Region content = contentContainer();
        if (content != null && content.getClip() instanceof Rectangle clip) {
            clip.setHeight(content.getHeight());
        }
    }

    @Override
    protected double computePrefWidth(double height, double top, double right, double bottom, double left) {
        double pref = super.computePrefWidth(height, top, right, bottom, left);
        Region title = title();
        if (!isGroupBox() || title == null) return pref;
        return Math.max(pref, left + title.prefWidth(-1) + 2 * TITLE_X + right);
    }
}
