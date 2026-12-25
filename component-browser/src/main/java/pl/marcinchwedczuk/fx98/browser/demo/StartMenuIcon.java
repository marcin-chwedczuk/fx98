package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * A 32x32 placeholder for the Sails menu's large icons: a little program
 * window (blue caption, white client area) on a grey frame.
 */
final class StartMenuIcon {
    private StartMenuIcon() { }

    static Node placeholder() {
        Rectangle box = new Rectangle(32, 32, Color.TRANSPARENT);
        Rectangle frame = rect(3, 5, 26, 22, Color.web("#c0c0c0"));
        frame.setStroke(Color.BLACK);
        frame.setStrokeWidth(1);
        Rectangle caption = rect(5, 7, 23, 4, Color.web("#000080"));
        Rectangle client = rect(5, 12, 23, 13, Color.WHITE);
        Rectangle line1 = rect(7, 15, 14, 1, Color.web("#808080"));
        Rectangle line2 = rect(7, 18, 18, 1, Color.web("#808080"));
        Rectangle line3 = rect(7, 21, 10, 1, Color.web("#808080"));
        return new Group(box, frame, caption, client, line1, line2, line3);
    }

    private static Rectangle rect(double x, double y, double w, double h, Color fill) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setFill(fill);
        return r;
    }
}
