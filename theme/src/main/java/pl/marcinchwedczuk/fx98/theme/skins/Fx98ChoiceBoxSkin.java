package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.geometry.Side;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.skin.ChoiceBoxSkin;
import javafx.scene.layout.Region;
import javafx.stage.Window;

import java.util.Optional;

/**
 * A ChoiceBox skin whose list drops down like a Windows drop-down list:
 * directly under the field, its left edge level with the field's, and at
 * least as wide as the field.
 *
 * <p>The default skin moves the list up so that the selected item covers the
 * field (as macOS pop-up buttons do). This skin lets it show the list, then
 * shows it again (which only moves it) under the field. The list is the
 * skin's private ContextMenu; it is found among the open windows by its id.
 *
 * <p>The default skin sizes the field from the list's width, so while the
 * list is open (and widened to the field) the field keeps the minimum and
 * preferred widths it had when the list opened; otherwise each would widen
 * the other.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98ChoiceBoxSkin<T> extends ChoiceBoxSkin<T> {
    // ChoiceBoxSkin gives its popup this id.
    private static final String POPUP_ID = "choice-box-popup-menu";

    private ContextMenu menu;
    private double minWidthWhileShowing = -1;
    private double prefWidthWhileShowing = -1;

    public Fx98ChoiceBoxSkin(ChoiceBox<T> control) {
        super(control);
        // Registered after the default skin's listener, so it runs after it.
        registerChangeListener(control.showingProperty(), e -> {
            if (control.isShowing()) {
                minWidthWhileShowing = -1;
                prefWidthWhileShowing = -1;
                minWidthWhileShowing = control.minWidth(-1);
                prefWidthWhileShowing = control.prefWidth(-1);
                dropDown();
            } else {
                minWidthWhileShowing = -1;
                prefWidthWhileShowing = -1;
                listOf(menu).ifPresent(list -> list.setMinWidth(Region.USE_COMPUTED_SIZE));
            }
        });
        // Before showing, the default skin resizes the control to its preferred
        // size; its parent sizes it back on the next layout. Follow the field.
        registerChangeListener(control.widthProperty(), e -> {
            if (control.isShowing()) {
                dropDown();
            }
        });
        registerChangeListener(control.heightProperty(), e -> {
            if (control.isShowing()) {
                dropDown();
            }
        });
    }

    @Override
    protected double computeMinWidth(double height, double topInset, double rightInset,
                                     double bottomInset, double leftInset) {
        if (minWidthWhileShowing >= 0) {
            return minWidthWhileShowing;
        }
        return super.computeMinWidth(height, topInset, rightInset, bottomInset, leftInset);
    }

    @Override
    protected double computePrefWidth(double height, double topInset, double rightInset,
                                      double bottomInset, double leftInset) {
        if (prefWidthWhileShowing >= 0) {
            return prefWidthWhileShowing;
        }
        return super.computePrefWidth(height, topInset, rightInset, bottomInset, leftInset);
    }

    private void dropDown() {
        ChoiceBox<T> control = getSkinnable();
        menu = popupOf(control).orElse(menu);
        if (menu == null) {
            return;
        }
        listOf(menu).ifPresent(list -> list.setMinWidth(control.getWidth()));
        menu.show(control, Side.BOTTOM, 0, 0);
    }

    private static Optional<Region> listOf(ContextMenu menu) {
        if (menu != null && menu.getSkin() != null && menu.getSkin().getNode() instanceof Region list) {
            return Optional.of(list);
        }
        return Optional.empty();
    }

    private static Optional<ContextMenu> popupOf(ChoiceBox<?> control) {
        return Window.getWindows().stream()
                .filter(window -> window instanceof ContextMenu m
                        && m.getOwnerNode() == control
                        && POPUP_ID.equals(m.getId()))
                .map(ContextMenu.class::cast)
                .findFirst();
    }
}
