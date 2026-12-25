package pl.marcinchwedczuk.fx98.browser.samples;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Control;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Puts controls into visual states that normally need user interaction
 * (hover, press, keyboard focus, open popup).
 *
 * <p>States are forced via CSS pseudo-classes, which is exactly what a theme
 * matches on. JavaFX only updates these pseudo-classes when the matching
 * property (hover, focused, pressed...) changes, so they stay set on nodes
 * that never receive mouse events or focus. That is why
 * {@link SamplePage#states} and {@link SamplePage#variants} freeze their tiles.
 */
public final class ForcedState {
    private static final PseudoClass HOVER = PseudoClass.getPseudoClass("hover");
    private static final PseudoClass PRESSED = PseudoClass.getPseudoClass("pressed");
    private static final PseudoClass FOCUSED = PseudoClass.getPseudoClass("focused");
    private static final PseudoClass FOCUS_VISIBLE = PseudoClass.getPseudoClass("focus-visible");
    private static final PseudoClass FOCUS_WITHIN = PseudoClass.getPseudoClass("focus-within");
    private static final PseudoClass SHOWING = PseudoClass.getPseudoClass("showing");
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
    private static final PseudoClass DEFAULT = PseudoClass.getPseudoClass("default");
    private static final PseudoClass SHOW_MNEMONICS = PseudoClass.getPseudoClass("show-mnemonics");

    private ForcedState() { }

    /**
     * Makes a node ignore the mouse and keyboard so forced states stick.
     * Nothing in its subtree can be reached with Tab either, including nodes
     * that skins and cells add later.
     */
    public static <T extends Node> T frozen(T node) {
        node.setMouseTransparent(true);
        blockFocusTraversal(node);
        return node;
    }

    private static void blockFocusTraversal(Node node) {
        // Skins may bind it (SpinnerSkin binds its editor's to the Spinner's editable property)
        // or turn it back on later, so frozen nodes drop the binding and refuse it.
        node.focusTraversableProperty().unbind();
        node.setFocusTraversable(false);
        node.focusTraversableProperty().addListener((obs, was, traversable) -> {
            if (traversable) {
                if (node.focusTraversableProperty().isBound()) {
                    node.focusTraversableProperty().unbind();
                }
                node.setFocusTraversable(false);
            }
        });
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(ForcedState::blockFocusTraversal);
            parent.getChildrenUnmodifiable().addListener((ListChangeListener<Node>) change -> {
                while (change.next()) {
                    change.getAddedSubList().forEach(ForcedState::blockFocusTraversal);
                }
            });
        }
    }

    public static <T extends Node> T hovered(T node) {
        node.pseudoClassStateChanged(HOVER, true);
        return node;
    }

    /** Focus gained with the keyboard (Tab): focus cues such as a focus rectangle are shown. */
    public static <T extends Node> T focused(T node) {
        focusedByMouse(node);
        node.pseudoClassStateChanged(FOCUS_VISIBLE, true);
        return node;
    }

    /** Focus gained with the mouse: no {@code :focus-visible}, so focus cues stay hidden. */
    public static <T extends Node> T focusedByMouse(T node) {
        node.pseudoClassStateChanged(FOCUSED, true);
        node.pseudoClassStateChanged(FOCUS_WITHIN, true);
        return node;
    }

    /** Mouse button held down over the control: armed, pressed, hovered and focused (no focus cue). */
    public static <T extends ButtonBase> T pressed(T button) {
        button.arm();
        button.pseudoClassStateChanged(PRESSED, true);
        return focusedByMouse(hovered(button));
    }

    /** Mouse button held down over a part of a control's skin, e.g. an arrow button. */
    public static Node pressedPart(Node part) {
        part.pseudoClassStateChanged(PRESSED, true);
        return part;
    }

    /** Space held down on a focused control: armed with focus cues, but not hovered. */
    public static <T extends ButtonBase> T pressedWithKeyboard(T button) {
        button.arm();
        return focused(button);
    }

    /** Selected, e.g. the row of an open submenu. */
    public static <T extends Node> T selected(T node) {
        node.pseudoClassStateChanged(SELECTED, true);
        return node;
    }

    /** Popup (e.g. a menu) open. */
    public static <T extends Node> T showing(T node) {
        node.pseudoClassStateChanged(SHOWING, true);
        return node;
    }

    /**
     * Looks like a default button without calling {@link Button#setDefaultButton},
     * which would register a scene-wide Enter shortcut and steal it from live buttons.
     */
    public static Button defaultLook(Button button) {
        button.pseudoClassStateChanged(DEFAULT, true);
        return button;
    }

    /** Mnemonic underlines shown, as when Alt is held down. Needs a {@code _} in the text. */
    public static <T extends Node> T showingMnemonics(T node) {
        node.pseudoClassStateChanged(SHOW_MNEMONICS, true);
        return node;
    }

    public static <T extends Node> T disabled(T node) {
        node.setDisable(true);
        return node;
    }

    /**
     * Forces a state on the first descendant matching {@code selector}, e.g. a
     * menu row {@code #id}, once CSS and layout have created it.
     */
    public static <T extends Node> T onDescendant(T node, String selector, UnaryOperator<Node> state) {
        return onDescendant(node, selector, 0, found -> true, state);
    }

    /** Like {@link #onDescendant(Node, String, UnaryOperator)}, for the {@code index}-th match. */
    public static <T extends Node> T onDescendant(T node, String selector, int index, UnaryOperator<Node> state) {
        return onDescendant(node, selector, index, found -> true, state);
    }

    /**
     * Like {@link #onDescendant(Node, String, UnaryOperator)}, for the first
     * match accepted by {@code filter}. Useful when a skin has hidden nodes
     * with the same style class.
     */
    public static <T extends Node> T onDescendant(T node, String selector, Predicate<Node> filter,
                                                  UnaryOperator<Node> state) {
        return onDescendant(node, selector, 0, filter, state);
    }

    /**
     * Checked after each layout pass until found, or until the node leaves the
     * scene; works whether or not the node is already in a scene.
     */
    private static <T extends Node> T onDescendant(T node, String selector, int index, Predicate<Node> filter,
                                                   UnaryOperator<Node> state) {
        ChangeListener<Scene> sceneListener = new ChangeListener<>() {
            private Runnable pending;

            @Override
            public void changed(ObservableValue<? extends Scene> obs, Scene oldScene, Scene newScene) {
                if (oldScene != null && pending != null) {
                    oldScene.removePostLayoutPulseListener(pending);
                    pending = null;
                }
                if (newScene == null) {
                    return;
                }
                pending = () -> {
                    List<Node> matches = node.lookupAll(selector).stream()
                            .filter(found -> found != node)
                            .filter(filter)
                            .toList();
                    if (matches.size() > index) {
                        state.apply(matches.get(index));
                        newScene.removePostLayoutPulseListener(pending);
                        node.sceneProperty().removeListener(this);
                        pending = null;
                    }
                };
                newScene.addPostLayoutPulseListener(pending);
                Platform.requestNextPulse();
            }
        };
        node.sceneProperty().addListener(sceneListener);
        if (node.getScene() != null) {
            sceneListener.changed(node.sceneProperty(), null, node.getScene());
        }
        return node;
    }

    /**
     * Forces a state on a part of the control's skin, e.g. the arrow of a
     * SplitMenuButton, for themes that style the parts instead of the control.
     * The part is a direct child of the control, matched by style class.
     * Applied once the part exists: some skins add parts only on first layout.
     */
    public static <T extends Control> T onPart(T control, String partSelector, UnaryOperator<Node> state) {
        String styleClass = partSelector.replaceFirst("^\\.", "");
        if (!applyToPart(control, styleClass, state)) {
            control.getChildrenUnmodifiable().addListener(new ListChangeListener<Node>() {
                @Override
                public void onChanged(Change<? extends Node> change) {
                    if (applyToPart(control, styleClass, state)) {
                        control.getChildrenUnmodifiable().removeListener(this);
                    }
                }
            });
        }
        return control;
    }

    private static boolean applyToPart(Control control, String styleClass, UnaryOperator<Node> state) {
        return control.getChildrenUnmodifiable().stream()
                .filter(child -> child.getStyleClass().contains(styleClass))
                .findFirst()
                .map(part -> {
                    state.apply(part);
                    return true;
                })
                .orElse(false);
    }
}
