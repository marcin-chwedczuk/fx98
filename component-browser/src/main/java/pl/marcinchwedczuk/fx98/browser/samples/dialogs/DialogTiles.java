package pl.marcinchwedczuk.fx98.browser.samples.dialogs;

import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.skin.ButtonBarSkin;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.browser.Theme;
import pl.marcinchwedczuk.fx98.theme.skins.Fx98ButtonBarSkin;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;

/**
 * Dialog panes shown inline.
 *
 * <p>A dialog's content is its {@link DialogPane}, an ordinary node: a never
 * shown dialog's pane can be put into a tile. A real dialog's pane is the root
 * of its own window, so {@code .root} rules don't reach the inline copy.
 */
final class DialogTiles {
    private DialogTiles() { }

    /**
     * The dialog's pane, taken out of the (never shown) dialog's scene, where
     * it is the root. The Dialog keeps the pane's {@code :header} and
     * {@code :no-header} pseudo-classes up to date, so panes are always built
     * through a Dialog.
     *
     * <p>A pane in a never-shown dialog would shrink to its min height on
     * layout passes after the first (the window's height reads 0), so its min
     * height is its pref height.
     */
    /** Under the fx98 theme, gives a dialog that will be shown fx98's window frame. */
    static <D extends Dialog<?>> D framed(D dialog) {
        if (Theme.current() == Theme.FX98) {
            WindowFrame.decorate(dialog);
        }
        return dialog;
    }

    static DialogPane inline(Dialog<?> dialog) {
        DialogPane pane = dialog.getDialogPane();
        if (pane.getScene() != null && pane.getScene().getRoot() == pane) {
            pane.getScene().setRoot(new Group());
        }
        pane.setMinHeight(Region.USE_PREF_SIZE);
        return defused(pane);
    }

    /**
     * Like {@link #inline}, for ChoiceDialog and TextInputDialog. Their field
     * requests focus in a {@code Platform.runLater} queued when they are built
     * and when their content text changes. The pane is added to the page by a
     * later runLater, so it is in no scene when that request runs and the page
     * keeps its focus. Don't change the dialog's content text after this call.
     */
    static Node inlineAfterFocusRequest(Dialog<?> dialog) {
        DialogPane pane = inline(dialog);
        StackPane holder = new StackPane();
        Platform.runLater(() -> {
            holder.getChildren().add(pane);
            // The pane can still be marked for CSS from its dialog's scene;
            // JavaFX then doesn't tell its new parents, and it would stay
            // unstyled and empty.
            pane.applyCss();
        });
        return holder;
    }

    /**
     * Default and cancel buttons listen for Enter and Esc on the whole window.
     * The inline buttons only look the part: {@code :default} is forced instead.
     * A dialog opens with its default button focused, so that is forced too
     * (without the keyboard focus cue, as Windows 2000 shows it).
     */
    static DialogPane defused(DialogPane pane) {
        // The button types' buttons, and buttons in the content (FaultDialogPane's).
        java.util.Set<Node> buttons = new java.util.LinkedHashSet<>();
        for (ButtonType type : pane.getButtonTypes()) {
            Node node = pane.lookupButton(type);
            if (node != null) buttons.add(node);
        }
        buttons.addAll(pane.lookupAll(".button"));
        for (Node node : buttons) {
            if (node instanceof Button button) {
                if (button.isDefaultButton()) {
                    button.setDefaultButton(false);
                    ForcedState.defaultLook(button);
                    ForcedState.focusedByMouse(button);
                }
                button.setCancelButton(false);
            }
        }
        if (pane.lookup(".button-bar") instanceof ButtonBar bar) {
            withoutFocusGrab(bar);
        }
        return pane;
    }

    /**
     * ButtonBarSkin focuses the default (or first OK-type) button whenever it
     * lays out its buttons: when it is created and when the buttons change.
     * A skin created before the bar is in a scene can't take focus, so the
     * inline bar never takes it from the page.
     */
    static <T extends ButtonBar> T withoutFocusGrab(T bar) {
        if (bar.getScene() != null) {
            throw new IllegalStateException("Too late: the bar is already in a scene");
        }
        if (bar.getSkin() == null) {
            bar.setSkin(Theme.current() == Theme.FX98 ? new Fx98ButtonBarSkin(bar) : new ButtonBarSkin(bar));
        }
        return bar;
    }
}
