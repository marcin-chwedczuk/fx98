package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.control.ContextMenu;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import javafx.stage.WindowEvent;

/**
 * The band down the left of the Sails menu, as in Windows Me's Start menu:
 * a gradient from black to blue with the product name written up it.
 *
 * <p>A menu holds only items, so the band is put into the menu's popup, over
 * its left padding ({@code .start-menu} makes that 21px wider), once the
 * popup exists. Style classes {@code start-menu-strip}, with {@code product},
 * {@code edition} and {@code release} texts.
 */
final class StartMenuStrip {
    /** Where the band sits: inside the menu's frame and its 1px padding. */
    private static final double INSET = 3;
    private static final double WIDTH = 21;

    private StartMenuStrip() { }

    static ContextMenu install(ContextMenu menu) {
        menu.getStyleClass().add("start-menu");
        menu.addEventHandler(WindowEvent.WINDOW_SHOWN, e -> attach(menu));
        return menu;
    }

    private static void attach(ContextMenu menu) {
        // The popup's root holds a CSS bridge (a Pane) with the menu's content.
        Parent root = menu.getScene().getRoot();
        if (!(root.getChildrenUnmodifiable().getFirst() instanceof Pane bridge)
                || bridge.lookup(".start-menu-strip") != null) {
            return;
        }
        Region content = (Region) bridge.getChildren().getFirst();
        Region strip = strip();
        bridge.getChildren().add(strip);
        Runnable place = () -> strip.resizeRelocate(INSET, INSET, WIDTH, content.getHeight() - 2 * INSET);
        content.heightProperty().addListener((obs, old, now) -> place.run());
        place.run();
    }

    private static Region strip() {
        Text product = text("OpenSails", "product");
        Text release = text("Me", "release");
        Text edition = text("Millennium Edition", "edition");
        HBox line = new HBox(4, product, release, edition);
        HBox.setMargin(edition, new Insets(0, 0, 0, 6));
        line.setAlignment(Pos.BASELINE_LEFT);

        // Written upwards, ending 4px above the bottom; the group's bounds
        // are the turned line's (its top, the ascent side, now on the left).
        line.setRotate(-90);
        Group up = new Group(line);
        Pane strip = new Pane(up) {
            @Override
            protected void layoutChildren() {
                line.autosize();
                line.layout();
                double baseline = product.getBoundsInParent().getMinY() + product.getBaselineOffset();
                Bounds b = up.getLayoutBounds();
                // The baseline (now upright, on the right) 4px in from the
                // right, as in Windows Me: room for descenders inside the band.
                up.relocate(getWidth() - 5 - baseline, getHeight() - 4 - b.getHeight());
            }
        };
        strip.getStyleClass().add("start-menu-strip");
        strip.setManaged(false);
        return strip;
    }

    private static Text text(String s, String styleClass) {
        Text text = new Text(s);
        text.getStyleClass().add(styleClass);
        return text;
    }
}
