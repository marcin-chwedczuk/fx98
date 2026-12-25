package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.geometry.Side;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ToggleButton;

/**
 * The task bar's "Sails" button (Windows' Start button): a push button with
 * the logo and bold text, held in while its menu is open. No drop-down arrow.
 *
 * <p>Style class {@code start-button} (it drops {@code toggle-button}).
 */
public class StartButton extends ToggleButton {
    private final ContextMenu menu;

    public StartButton(ContextMenu menu) {
        super("Sails", SailsLogo.create(16));
        this.menu = menu;
        getStyleClass().setAll("start-button");
        setMnemonicParsing(false);
        setFocusTraversable(false);

        selectedProperty().addListener((obs, old, now) -> {
            if (now && !menu.isShowing()) {
                menu.show(this, Side.TOP, 0, 0);
            } else if (!now && menu.isShowing()) {
                menu.hide();
            }
        });
        menu.setOnHidden(e -> setSelected(false));
    }

    public ContextMenu getMenu() {
        return menu;
    }
}
