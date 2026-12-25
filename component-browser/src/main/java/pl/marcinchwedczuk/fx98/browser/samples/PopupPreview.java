package pl.marcinchwedczuk.fx98.browser.samples;

import javafx.css.PseudoClass;
import javafx.css.Styleable;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.MenuItem;
import javafx.scene.control.skin.ContextMenuSkin;
import javafx.scene.layout.Region;

import java.util.List;
import java.util.function.Consumer;

/**
 * Shows popup content (a ComboBox list, a calendar, a menu...) inline on the
 * page, so it can be inspected without opening a real popup window.
 *
 * <p>A real popup is styled as if it were a child of its owner control.
 * To make theme selectors match the same way, the content is wrapped in
 * {@link Group}s standing in for the owner and the popup:
 * <ul>
 *   <li>the owner wrapper copies the owner's style classes and is
 *       {@code :showing} and {@code :focused}, as an owner with an open popup is;</li>
 *   <li>the popup wrapper carries the popup's style class (for ComboBox-like
 *       controls {@code combo-box-popup}). A real popup's CSS node has no
 *       background or padding either; unlike it, a Group would apply
 *       {@code -fx-effect} or {@code -fx-opacity} set on the popup class;</li>
 *   <li>the content is {@code :focused}, as a real popup's content gets focus when it opens.</li>
 * </ul>
 */
public final class PopupPreview {
    private PopupPreview() { }

    /**
     * Popup content of a ComboBox-like control.
     *
     * @param owner             a control like the one that would own the popup;
     *                          only its style classes are used
     * @param popupStyleClass   the popup's style class, e.g. {@code combo-box-popup}
     * @param content           the popup's root node, e.g. from a skin's {@code getPopupContent()}
     */
    public static Node popup(Control owner, String popupStyleClass, Node content) {
        // A real popup sizes its content by hand, so skins may mark it unmanaged;
        // inline it must be managed for the wrapper to lay it out.
        content.setManaged(true);
        ForcedState.focusedByMouse(content);
        Group popupWrapper = new Group(content);
        popupWrapper.getStyleClass().add(popupStyleClass);
        return ownerWrapper(owner, popupWrapper);
    }

    /**
     * A context menu's content as its skin draws it, shown inline.
     *
     * <p>Menu content does not use its parent node for CSS: it reports the
     * {@link ContextMenu} as its styleable parent, and a shown menu reports its
     * owner node. Here the menu reports the owner wrapper instead, giving the
     * same chain as a real menu: {@code owner > context menu > content}.
     *
     * @param owner     a control like the one showing the menu (only its style classes
     *                  are used), or {@code null} for a plain owner without style classes
     * @param customize called on the menu before its skin is created, e.g. to set an id
     */
    public static Node contextMenu(Control owner, List<? extends MenuItem> items, Consumer<ContextMenu> customize) {
        // An owner with an open popup is showing it and focused.
        String[] ancestors = owner == null
                ? new String[0]
                : new String[] { String.join(" ", owner.getStyleClass()) + ":showing:focused" };
        return contextMenu(ancestors, items, customize);
    }

    public static Node contextMenu(Control owner, List<? extends MenuItem> items) {
        return contextMenu(owner, items, menu -> { });
    }

    /**
     * Like {@link #contextMenu(Control, List, Consumer)}, but the owner and its
     * ancestors are described by strings, outermost first. Each entry holds
     * space-separated style classes, optionally followed by pseudo-classes to
     * force, e.g. {@code "menu-button menu:showing:hover"}.
     */
    public static Node contextMenu(String[] ancestors, List<? extends MenuItem> items,
                                   Consumer<ContextMenu> customize) {
        Group outer = null;
        Group owner = null;
        for (String ancestor : ancestors) {
            Group group = styledGroup(ancestor);
            if (owner != null) {
                owner.getChildren().add(group);
            } else {
                outer = group;
            }
            owner = group;
        }
        if (owner == null) {
            outer = owner = new Group();
        }
        Group styleableOwner = owner;
        ContextMenu menu = new ContextMenu(items.toArray(MenuItem[]::new)) {
            @Override
            public Styleable getStyleableParent() {
                return styleableOwner;
            }
        };
        customize.accept(menu);
        // Not installed with setSkin: that would put the node into the popup's own scene graph.
        Region content = (Region) new ContextMenuSkin(menu).getNode();
        // A popup window sizes the content; inline, the Group must (it sizes managed nodes only).
        content.setManaged(true);
        // Without an owner window the content's computed max height is -1 (it is the
        // screen's height), which would clamp it to 0.
        content.setMaxHeight(Region.USE_PREF_SIZE);
        owner.getChildren().add(content);
        return outer;
    }

    /** A Group from {@code "class1 class2:pseudo1:pseudo2"}. */
    private static Group styledGroup(String spec) {
        String[] parts = spec.trim().split(":");
        Group group = new Group();
        group.getStyleClass().setAll(parts[0].trim().split("\\s+"));
        for (int i = 1; i < parts.length; i++) {
            group.pseudoClassStateChanged(PseudoClass.getPseudoClass(parts[i]), true);
        }
        return group;
    }

    private static Group ownerWrapper(Control owner, Node child) {
        Group wrapper = child == null ? new Group() : new Group(child);
        if (owner != null) {
            wrapper.getStyleClass().setAll(owner.getStyleClass());
            ForcedState.showing(wrapper);
            ForcedState.focusedByMouse(wrapper);
        }
        return wrapper;
    }
}
