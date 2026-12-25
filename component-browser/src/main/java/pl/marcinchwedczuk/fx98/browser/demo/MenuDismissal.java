package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.ContextMenu;
import javafx.scene.input.MouseEvent;
import javafx.stage.Window;

import java.util.List;

/**
 * Closes the demo's menus as Windows does: a mouse press anywhere else in the
 * window only closes the open menu. The press, and the rest of its click,
 * reach nothing else, so a right-click on the desktop doesn't reopen the
 * desktop menu, and a click on Sails doesn't reopen the Sails menu.
 *
 * <p>JavaFX's own auto-hide lets the closing press through, so the menus
 * don't use it; they also close when the window loses the focus.
 */
final class MenuDismissal {
    private final List<ContextMenu> menus;
    private boolean swallowing;

    private MenuDismissal(List<ContextMenu> menus) {
        this.menus = menus;
    }

    static void install(Scene scene, ContextMenu... menus) {
        MenuDismissal dismissal = new MenuDismissal(List.of(menus));
        for (ContextMenu menu : menus) {
            menu.setAutoHide(false);
        }
        scene.addEventFilter(MouseEvent.MOUSE_PRESSED, dismissal::pressed);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, dismissal::swallow);
        scene.addEventFilter(MouseEvent.MOUSE_RELEASED, dismissal::swallow);
        scene.addEventFilter(MouseEvent.MOUSE_CLICKED, dismissal::swallow);
        scene.addEventFilter(MouseEvent.DRAG_DETECTED, dismissal::swallow);
        Window window = scene.getWindow();
        window.focusedProperty().addListener((obs, was, focused) -> {
            if (!focused) {
                dismissal.hideAll();
            }
        });
    }

    private void pressed(MouseEvent e) {
        swallowing = menus.stream().anyMatch(ContextMenu::isShowing);
        if (swallowing) {
            hideAll();
            e.consume();
        }
    }

    private void swallow(Event e) {
        if (swallowing) {
            e.consume();
        }
    }

    private void hideAll() {
        menus.forEach(ContextMenu::hide);
    }
}
