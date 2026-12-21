package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;

/**
 * A part of a {@link StatusBar}: a sunken box with text and an optional
 * graphic. Its width is its preferred width; panes that {@linkplain
 * #growProperty() grow} share the rest of the bar.
 *
 * <p>Style class {@code status-bar-pane}.
 */
public class StatusBarPane extends Label {
    private final BooleanProperty grow = new SimpleBooleanProperty(this, "grow", false) {
        @Override
        protected void invalidated() {
            if (getParent() != null) getParent().requestLayout();
        }
    };

    public StatusBarPane() {
        this("");
    }

    public StatusBarPane(String text) {
        this(text, null);
    }

    public StatusBarPane(String text, Node graphic) {
        super(text, graphic);
        getStyleClass().setAll("status-bar-pane");
        setMnemonicParsing(false);
        setMinWidth(0);
    }

    /** Takes a share of the bar's spare width. When no pane grows, the first one does. */
    public final BooleanProperty growProperty() { return grow; }
    public final boolean isGrow() { return grow.get(); }
    public final void setGrow(boolean value) { grow.set(value); }
}
