package pl.marcinchwedczuk.fx98.controls;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.stage.Screen;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Windows' MessageBox: a caption, an optional icon, the text and a centred
 * row of buttons. {@link #show} waits for an answer.
 *
 * <pre>{@code
 * MessageBox.Result r = MessageBox.show(stage,
 *         "The text in the Untitled file has changed.\n\nDo you want to save the changes?",
 *         "Notepad", MessageBox.Buttons.YES_NO_CANCEL, MessageBox.Icon.WARNING);
 * }</pre>
 *
 * <p>As on Windows: the first button is the default (or the one asked for),
 * Esc and the close button answer Cancel (or OK when OK is the only button;
 * otherwise they're disabled), and a button's underlined letter presses it,
 * with or without Alt. The icons are drawn with shapes.
 *
 * <p>Style classes {@code dialog-window} and {@code message-box}, with
 * {@code message-box-text} and {@code message-box-icon}.
 */
public final class MessageBox {
    private static final Color GLYPH_BLUE = Color.web("#0000ff");
    private static final Color SHADOW = Color.web("#000000", 0.35);

    private MessageBox() { }

    public enum Buttons {
        OK(Result.OK),
        OK_CANCEL(Result.OK, Result.CANCEL),
        YES_NO(Result.YES, Result.NO),
        YES_NO_CANCEL(Result.YES, Result.NO, Result.CANCEL),
        RETRY_CANCEL(Result.RETRY, Result.CANCEL),
        ABORT_RETRY_IGNORE(Result.ABORT, Result.RETRY, Result.IGNORE);

        private final List<Result> results;

        Buttons(Result... results) {
            this.results = List.of(results);
        }

        public List<Result> results() {
            return results;
        }
    }

    public enum Icon { NONE, ERROR, WARNING, INFORMATION, QUESTION }

    public enum Result {
        OK("OK"), CANCEL("Cancel"), YES("_Yes"), NO("_No"), ABORT("_Abort"), RETRY("_Retry"), IGNORE("_Ignore");

        private final String label;

        Result(String label) {
            this.label = label;
        }

        /** The button's text; an underscore marks its access key. */
        public String label() {
            return label;
        }
    }

    public static Result show(Window owner, String text, String caption) {
        return show(owner, text, caption, Buttons.OK, Icon.NONE);
    }

    public static Result show(Window owner, String text, String caption, Buttons buttons, Icon icon) {
        return show(owner, text, caption, buttons, createIcon(icon), 0);
    }

    /**
     * @param icon          any node (about 32x32), or null for none
     * @param defaultButton which button is the default, from 0
     */
    public static Result show(Window owner, String text, String caption, Buttons buttons,
                              Node icon, int defaultButton) {
        return create(owner, text, caption, buttons, icon, defaultButton).showAndWait();
    }

    /** Builds the message box without showing it (for tests, or to adjust it first). */
    public static Shown create(Window owner, String text, String caption, Buttons buttons,
                               Node icon, int defaultButton) {
        DialogWindow dialog = new DialogWindow(owner, caption);
        dialog.getRoot().getStyleClass().add("message-box");
        dialog.getButtonBar().setAlignment(Pos.CENTER);

        Label label = new Label(text);
        label.getStyleClass().add("message-box-text");
        label.setWrapText(true);
        label.setMnemonicParsing(false);
        label.setMaxWidth(Math.max(240, Screen.getPrimary().getVisualBounds().getWidth() * 0.45));
        HBox body = new HBox(label);
        body.getStyleClass().add("message-box-body");
        body.setAlignment(Pos.CENTER_LEFT);
        if (icon != null) {
            icon.getStyleClass().add("message-box-icon");
            body.getChildren().addFirst(icon);
        }
        dialog.setContent(body);

        List<Result> results = buttons.results();
        List<Button> created = new ArrayList<>();
        Result[] answer = new Result[1];
        for (Result r : results) {
            ButtonType type = new ButtonType(r.label(), ButtonData.OTHER);
            Button b = dialog.addButton(type);
            b.setOnAction(e -> {
                answer[0] = r;
                dialog.close();
            });
            created.add(b);
        }
        Button def = created.get(Math.max(0, Math.min(defaultButton, created.size() - 1)));
        dialog.setDefaultButton(def);

        Result cancel = results.contains(Result.CANCEL) ? Result.CANCEL
                : results.equals(List.of(Result.OK)) ? Result.OK : null;
        dialog.setCancelButton(cancel == null ? null : created.get(results.indexOf(cancel)));

        // A button's letter presses it, Alt or not (Windows' dialog manager).
        dialog.getStage().getScene().addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.isControlDown() || e.isMetaDown() || e.getText() == null || e.getText().isEmpty()) return;
            String key = e.getText().toLowerCase();
            for (int i = 0; i < results.size(); i++) {
                String l = results.get(i).label();
                int u = l.indexOf('_');
                if (u >= 0 && u + 1 < l.length() && l.substring(u + 1, u + 2).toLowerCase().equals(key)) {
                    created.get(i).fire();
                    e.consume();
                    return;
                }
            }
        });
        return new Shown(dialog, def, answer, cancel);
    }

    /** A built message box. */
    public static final class Shown {
        private final DialogWindow dialog;
        private final Button defaultButton;
        private final Result[] answer;
        private final Result cancel;

        private Shown(DialogWindow dialog, Button defaultButton, Result[] answer, Result cancel) {
            this.dialog = dialog;
            this.defaultButton = defaultButton;
            this.answer = answer;
            this.cancel = cancel;
        }

        public DialogWindow dialog() {
            return dialog;
        }

        /** Shows it and waits; closing it some other way answers Cancel (or OK). */
        public Result showAndWait() {
            answer[0] = null; // from the last time
            defaultButton.requestFocus();
            dialog.showAndWait();
            return answer[0] != null ? answer[0] : cancel;
        }
    }

    /** A 32x32 icon in Windows' colours, or null for {@link Icon#NONE}. */
    public static Node createIcon(Icon icon) {
        if (icon == Icon.NONE) return null;
        Group g = new Group();
        // Always 32x32, so the icon sits on whole pixels wherever it is put.
        g.getChildren().add(new Rectangle(32, 32, Color.TRANSPARENT));
        switch (icon) {
            case ERROR -> {
                Circle circle = new Circle(15, 15, 14, Color.web("#ff0000"));
                circle.setStroke(Color.web("#800000"));
                Circle shadow = new Circle(16.5, 16.5, 14.5, SHADOW);
                SVGPath x = path("M10 10 L20 20 M20 10 L10 20", null, Color.WHITE, 3.5);
                g.getChildren().addAll(shadow, circle, x);
            }
            case WARNING -> {
                Polygon t = new Polygon(16, 2, 30.5, 29.5, 1.5, 29.5);
                t.setFill(Color.web("#ffff00"));
                t.setStroke(Color.BLACK);
                t.setStrokeLineJoin(StrokeLineJoin.ROUND);
                g.getChildren().addAll(t, new Rectangle(14.5, 11, 3, 10), new Rectangle(14.5, 23, 3, 3));
            }
            case INFORMATION -> {
                addBubble(g);
                g.getChildren().addAll(new Circle(15, 7, 2, GLYPH_BLUE),
                        path("M12 11 H17 V19 H19 V21 H11 V19 H13 V13 H12 Z", GLYPH_BLUE, null, 0));
            }
            case QUESTION -> {
                addBubble(g);
                g.getChildren().addAll(
                        path("M10.75 9.75 A4.25 4.25 0 1 1 17.5 13.2 Q15 14.8 15 17", null, GLYPH_BLUE, 3),
                        new Circle(15, 20, 1.9, GLYPH_BLUE));
            }
            default -> throw new IllegalArgumentException(icon.name());
        }
        g.getStyleClass().add(icon.name().toLowerCase(Locale.ROOT));
        return g;
    }

    /** Windows 2000's speech bubble: an ellipse around (15, 13), and its tail. */
    private static void addBubble(Group g) {
        String outline = "M12.5 24.8 L5.5 29.5 L7 22.8 A14 12 0 1 1 12.5 24.8 Z";
        SVGPath shadow = path(outline, SHADOW, SHADOW, 1);
        shadow.setTranslateX(1.5);
        shadow.setTranslateY(1.5);
        g.getChildren().addAll(shadow, path(outline, Color.WHITE, Color.BLACK, 1));
    }

    private static SVGPath path(String content, Color fill, Color stroke, double strokeWidth) {
        SVGPath p = new SVGPath();
        p.setContent(content);
        p.setFill(fill);
        p.setStroke(stroke);
        p.setStrokeWidth(strokeWidth);
        p.setStrokeLineCap(StrokeLineCap.BUTT);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return p;
    }
}
