package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.Objects;

/**
 * A caption button: minimize, maximize, restore, close or help (<b>?</b>).
 * Used on a {@link WindowFrame}'s title bar and, for a maximized MDI child,
 * on the {@link MdiMenuBar}.
 *
 * <p>Style classes: {@code caption-button} plus the kind's ({@code minimize},
 * {@code maximize}, {@code restore}, {@code close}, {@code help}). The glyph is
 * a {@code glyph} pane with a {@code glyph-shadow} (the white copy of a greyed
 * glyph) and a {@code glyph-mark}.
 */
public class CaptionButton extends Button {
    public enum Kind {
        MINIMIZE("minimize"),
        MAXIMIZE("maximize"),
        RESTORE("restore"),
        CLOSE("close"),
        HELP("help");

        private final String styleClass;

        Kind(String styleClass) {
            this.styleClass = styleClass;
        }

        public String styleClass() {
            return styleClass;
        }
    }

    private final ObjectProperty<Kind> kind = new SimpleObjectProperty<>(this, "kind");

    public CaptionButton(Kind kind) {
        getStyleClass().setAll("caption-button");
        setFocusTraversable(false);
        setMnemonicParsing(false);
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);

        Region shadow = new Region();
        shadow.getStyleClass().add("glyph-shadow");
        Region mark = new Region();
        mark.getStyleClass().add("glyph-mark");
        StackPane glyph = new StackPane(shadow, mark);
        glyph.getStyleClass().add("glyph");
        setGraphic(glyph);

        this.kind.addListener((obs, old, now) -> {
            if (old != null) getStyleClass().remove(old.styleClass());
            if (now != null) getStyleClass().add(now.styleClass());
        });
        setKind(Objects.requireNonNull(kind));

        // The window doesn't see presses on its buttons: no drag, no double-click maximize.
        addEventHandler(javafx.scene.input.MouseEvent.ANY, e -> {
            if (e.getEventType() != javafx.scene.input.MouseEvent.MOUSE_MOVED) e.consume();
        });
    }

    public final ObjectProperty<Kind> kindProperty() {
        return kind;
    }

    public final Kind getKind() {
        return kind.get();
    }

    public final void setKind(Kind value) {
        kind.set(value);
    }

    /** A small glyph alone (for menus), styled like a caption button's. */
    static Region menuGlyph(Kind kind) {
        Region mark = new Region();
        mark.getStyleClass().addAll("caption-glyph", kind.styleClass());
        return mark;
    }
}
