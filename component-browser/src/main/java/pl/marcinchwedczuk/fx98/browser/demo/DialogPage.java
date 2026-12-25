package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Pane;
import pl.marcinchwedczuk.fx98.controls.GroupBox;
import pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview;

/**
 * A dialog page laid out like a Windows dialog template: every control at a
 * fixed place, given in the dialog's client coordinates (as measured on
 * Windows Me screenshots), whatever the page's own offset in the tab pane.
 *
 * <p>Labels and check boxes are placed by what shows: a label by the top of
 * its capitals, a check box by its square, a group box by its frame.
 */
class DialogPage extends Pane {
    private static final String BOUNDS = DialogPage.class.getName();

    /** From a label's top to the top of its capitals (the theme's 11px Tahoma). */
    static final double LABEL_CAP = 3;
    /** From a check box's top-left to its square's. */
    static final double CHECK_X = 0;
    static final double CHECK_Y = 1;
    /** From a group box's top to its frame line (half the title's height). */
    static final double GROUP_LINE = 7;

    private final Node client;

    /** @param client the dialog's client area, whose coordinates the page uses */
    DialogPage(Node client) {
        this.client = client;
    }

    /** A page that is the dialog's whole client area. */
    DialogPage() {
        this.client = this;
    }

    /** Underlines every mnemonic in the dialog, as Windows Me does without Alt. */
    static void showMnemonics(Node node) {
        if (node instanceof Labeled labeled && labeled.isMnemonicParsing()
                && labeled.getText() != null && labeled.getText().contains("_")) {
            MnemonicPreview.showingMnemonics(labeled);
        }
        if (node instanceof TabPane tabPane) {
            tabPane.getTabs().forEach(t -> showMnemonics(t.getContent()));
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(DialogPage::showMnemonics);
        }
    }

    /** Puts a node at x, y in client coordinates; a negative width or height means the preferred one. */
    <T extends Node> T at(T node, double x, double y, double w, double h) {
        node.getProperties().put(BOUNDS, new double[] { x, y, w, h });
        getChildren().add(node);
        return node;
    }

    Label label(String text, double x, double capTop) {
        Label label = new Label(text);
        label.setMnemonicParsing(true);
        return at(label, x, capTop - LABEL_CAP, -1, -1);
    }

    Label disabledLabel(String text, double x, double capTop) {
        Label label = label(text, x, capTop);
        label.setDisable(true);
        return label;
    }

    /** A check box with its square's top-left at boxX, boxY. */
    CheckBox check(String text, double boxX, double boxY, boolean selected) {
        CheckBox check = new CheckBox(text);
        check.setMnemonicParsing(true);
        check.setSelected(selected);
        return at(check, boxX - CHECK_X, boxY - CHECK_Y, -1, -1);
    }

    /** A group box whose frame runs from x, lineY (the top line) to right, bottom (inclusive). */
    GroupBox group(String title, double x, double lineY, double right, double bottom) {
        GroupBox group = new GroupBox(title, null);
        group.setMouseTransparent(true);
        double top = lineY - GROUP_LINE;
        return at(group, x, top, right - x + 1, bottom - top + 1);
    }

    @Override
    protected void layoutChildren() {
        Point2D origin = client.sceneToLocal(localToScene(0, 0));
        for (Node child : getManagedChildren()) {
            double[] b = (double[]) child.getProperties().get(BOUNDS);
            if (b == null) {
                continue;
            }
            double w = b[2] < 0 ? child.prefWidth(-1) : b[2];
            double h = b[3] < 0 ? child.prefHeight(w) : b[3];
            child.resizeRelocate(Math.round(b[0] - origin.getX()), Math.round(b[1] - origin.getY()),
                    Math.ceil(w), Math.ceil(h));
        }
    }
}
