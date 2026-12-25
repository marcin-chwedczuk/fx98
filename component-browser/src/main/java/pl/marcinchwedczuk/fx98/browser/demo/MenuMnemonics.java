package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.MenuBar;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview;

/**
 * Shows the mnemonic underlines of a menu and its submenus all the time, as
 * Windows Me does (later versions hide them until Alt is pressed, as the
 * fx98 theme does).
 */
final class MenuMnemonics {
    private static final String MARK = MenuMnemonics.class.getName();

    private MenuMnemonics() { }

    static ContextMenu alwaysShown(ContextMenu menu) {
        // The rows are created when a popup first shows: mark them then.
        menu.addEventHandler(WindowEvent.WINDOW_SHOWN, e -> Platform.runLater(MenuMnemonics::markShowingMenus));
        menu.getItems().forEach(MenuMnemonics::watchSubmenus);
        return menu;
    }

    static MenuBar alwaysShown(MenuBar bar) {
        bar.getMenus().forEach(MenuMnemonics::watchSubmenus);
        // The bar's buttons are made with its skin.
        bar.skinProperty().addListener((o, was, skin) -> Platform.runLater(() -> {
            for (Node button : bar.lookupAll(".menu-button")) {
                if (button instanceof Labeled labeled) {
                    MnemonicPreview.showingMnemonics(labeled);
                    labeled.requestLayout();
                }
            }
        }));
        return bar;
    }

    private static void watchSubmenus(MenuItem item) {
        if (item instanceof Menu menu) {
            menu.addEventHandler(Menu.ON_SHOWN, e -> Platform.runLater(MenuMnemonics::markShowingMenus));
            menu.getItems().forEach(MenuMnemonics::watchSubmenus);
        }
    }

    // A submenu is a popup of its own, without a public handle: mark every
    // menu popup that is showing.
    private static void markShowingMenus() {
        for (Window window : Window.getWindows()) {
            if (window instanceof ContextMenu && window.isShowing() && window.getScene() != null) {
                for (Node row : window.getScene().getRoot().lookupAll(".menu-item")) {
                    for (Node child : ((Parent) row).getChildrenUnmodifiable()) {
                        if (child instanceof Label label && label.getStyleClass().contains("label")
                                && !label.getProperties().containsKey(MARK)) {
                            label.getProperties().put(MARK, true);
                            MnemonicPreview.showingMnemonics(label);
                            // It draws the underline after the label's next layout.
                            label.requestLayout();
                        }
                    }
                }
            }
        }
    }
}
