package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeType;

/**
 * The OpenSails logo: an old ship under full sail, its four overlapping
 * sails bellied out by the wind, in red, green, blue and yellow.
 */
public final class SailsLogo {
    private SailsLogo() { }

    /** The logo in a {@code size} x {@code size} box (drawn on a 16x16 grid). */
    public static Node create(double size) {
        Line mast = new Line(8, 0.5, 8, 11);
        mast.setStroke(Color.web("#402000"));
        mast.setStrokeWidth(1);

        // Back sails first, so the front ones overlap them; each bulges to the
        // right, pushed by the wind from the left.
        Node red = sail(1.5, 1.5, Color.web("#ff0000"));
        Node green = sail(7, 2, Color.web("#00a000"));
        Node blue = sail(1, 6, Color.web("#0000ff"));
        Node yellow = sail(6.5, 6.5, Color.web("#ffd800"));

        Polygon hull = new Polygon(0.5, 11, 15.5, 11, 13, 14.5, 3, 14.5);
        hull.setFill(Color.web("#804000"));
        hull.setStroke(Color.BLACK);
        hull.setStrokeWidth(0.75);
        hull.setStrokeType(StrokeType.INSIDE);

        Rectangle box = new Rectangle(0, 0, 16, 16);
        box.setFill(Color.TRANSPARENT);

        Group logo = new Group(box, mast, red, green, blue, yellow, hull);
        logo.getStyleClass().add("sails-logo");
        double scale = size / 16;
        logo.setScaleX(scale);
        logo.setScaleY(scale);
        return new Group(logo);
    }

    private static Node sail(double x, double y, Color color) {
        SVGPath sail = new SVGPath();
        // 6.5 wide, 4.5 high: a curved top yard, a bellied leech, a curved foot.
        sail.setContent("M0 0.6 Q3.2 -0.6 6.5 0.6 Q8.2 2.4 6.5 4.6 Q3.2 3.6 0 4.6 Q1.2 2.4 0 0.6 Z");
        sail.setFill(color);
        sail.setStroke(Color.BLACK);
        sail.setStrokeWidth(0.6);
        sail.setTranslateX(x);
        sail.setTranslateY(y);
        return sail;
    }
}
