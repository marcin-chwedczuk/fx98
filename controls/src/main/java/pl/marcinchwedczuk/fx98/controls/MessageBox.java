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
import javafx.stage.Screen;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.List;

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
 * with or without Alt. The icons are simple placeholders drawn with shapes.
 *
 * <p>Style classes {@code dialog-window} and {@code message-box}, with
 * {@code message-box-text} and {@code message-box-icon}.
 */
public final class MessageBox {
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
            dialog.getStage().setOnShown(e -> defaultButton.requestFocus());
            dialog.showAndWait();
            return answer[0] != null ? answer[0] : cancel;
        }
    }

    /** A 32x32 placeholder icon in Windows' colours, or null for {@link Icon#NONE}. */
    public static Node createIcon(Icon icon) {
        Group g = switch (icon) {
            case NONE -> null;
            case ERROR -> {
                Circle c = circle(Color.web("#ff0000"), Color.web("#800000"));
                SVGPath x = new SVGPath();
                x.setContent("M10 8 L16 14 L22 8 L24 10 L18 16 L24 22 L22 24 L16 18 L10 24 L8 22 L14 16 L8 10 Z");
                x.setFill(Color.WHITE);
                yield new Group(shadow(), c, x);
            }
            case WARNING -> {
                Polygon t = new Polygon(16, 1, 31, 29, 1, 29);
                t.setFill(Color.web("#ffff00"));
                t.setStroke(Color.BLACK);
                Rectangle bar = new Rectangle(14.5, 10, 3, 11);
                Rectangle dot = new Rectangle(14.5, 23, 3, 3);
                yield new Group(t, bar, dot);
            }
            case INFORMATION -> {
                Circle c = circle(Color.WHITE, Color.web("#000080"));
                Rectangle dot = new Rectangle(14, 7, 4, 4);
                dot.setFill(Color.web("#0000ff"));
                SVGPath stem = new SVGPath();
                stem.setContent("M12 13 H18 V23 H20 V25 H12 V23 H14 V15 H12 Z");
                stem.setFill(Color.web("#0000ff"));
                yield new Group(shadow(), c, dot, stem);
            }
            case QUESTION -> {
                Circle c = circle(Color.WHITE, Color.web("#000080"));
                SVGPath q = new SVGPath();
                q.setContent("M11 10 Q11 6 16 6 Q21 6 21 10.5 Q21 13 18 15 Q17 16 17 19 H15 Q15 15 16.5 13.5 Q18.5 12 18.5 10.5 Q18.5 8.5 16 8.5 Q13.5 8.5 13.5 11 Z M15 21 H17.5 V23.5 H15 Z");
                q.setFill(Color.web("#0000ff"));
                yield new Group(shadow(), c, q);
            }
        };
        if (g != null) g.getStyleClass().add(icon.name().toLowerCase());
        return g;
    }

    private static Circle circle(Color fill, Color stroke) {
        Circle c = new Circle(15, 15, 14);
        c.setFill(fill);
        c.setStroke(stroke);
        return c;
    }

    private static Circle shadow() {
        Circle s = new Circle(17, 17, 14);
        s.setFill(Color.web("#000000", 0.35));
        return s;
    }
}
