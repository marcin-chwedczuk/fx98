package pl.marcinchwedczuk.fx98.controls;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.MenuBar;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * An MDI application's menu bar: a {@link MenuBar} that, while a child window
 * is maximized, also holds that child's caption: its icon on the left (its
 * system menu; double-click closes it) and its minimize, restore and close
 * buttons on the right.
 *
 * <p>Style class {@code mdi-menu-bar}, with {@code mdi-child-icon} and
 * {@code mdi-child-buttons}. A child without an icon gets a
 * {@code default-icon} placeholder.
 */
public class MdiMenuBar extends HBox {
    private final MdiDesktop desktop;
    private final MenuBar menuBar;
    private final StackPane iconSlot = new StackPane();
    private final Region defaultIcon = new Region();
    private final CaptionButton minButton = new CaptionButton(CaptionButton.Kind.MINIMIZE);
    private final CaptionButton restoreButton = new CaptionButton(CaptionButton.Kind.RESTORE);
    private final CaptionButton closeButton = new CaptionButton(CaptionButton.Kind.CLOSE);
    private final HBox buttons = new HBox(minButton, restoreButton, closeButton);

    public MdiMenuBar(MdiDesktop desktop, MenuBar menuBar) {
        this.desktop = desktop;
        this.menuBar = menuBar;
        getStyleClass().add("mdi-menu-bar");
        setAlignment(Pos.CENTER_LEFT);
        setFillHeight(false);

        iconSlot.getStyleClass().add("mdi-child-icon");
        defaultIcon.getStyleClass().add("default-icon");
        buttons.getStyleClass().add("mdi-child-buttons");
        buttons.setAlignment(Pos.CENTER_RIGHT);
        HBox.setMargin(closeButton, new javafx.geometry.Insets(0, 0, 0, 2));
        HBox.setHgrow(menuBar, Priority.ALWAYS);
        menuBar.setMaxWidth(Double.MAX_VALUE);
        getChildren().addAll(iconSlot, menuBar, buttons);

        iconSlot.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            MdiWindow w = desktop.getMaximizedWindow();
            e.consume();
            if (w == null) return;
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                w.close();
            } else if (e.getClickCount() == 1) {
                var b = iconSlot.localToScreen(iconSlot.getLayoutBounds());
                w.showSystemMenu(b.getMinX(), b.getMaxY());
            }
        });
        minButton.setOnAction(e -> run(WindowFrame::minimize));
        restoreButton.setOnAction(e -> run(WindowFrame::restore));
        closeButton.setOnAction(e -> run(WindowFrame::close));

        desktop.maximizedWindowProperty().addListener((obs, old, now) -> show(old, now));
        show(null, desktop.getMaximizedWindow());
    }

    public MenuBar getMenuBar() {
        return menuBar;
    }

    public MdiDesktop getDesktop() {
        return desktop;
    }

    private void run(java.util.function.Consumer<MdiWindow> action) {
        MdiWindow w = desktop.getMaximizedWindow();
        if (w != null) action.accept(w);
    }

    /** Moves the maximized child's icon here (and an old one back to its caption). */
    private void show(MdiWindow old, MdiWindow now) {
        if (old != null) {
            old.titleBar.setIcon(old.getIcon());
            minButton.disableProperty().unbind();
            closeButton.disableProperty().unbind();
        }
        boolean merged = now != null;
        iconSlot.setVisible(merged);
        iconSlot.setManaged(merged);
        buttons.setVisible(merged);
        buttons.setManaged(merged);
        if (now != null) {
            Node icon = now.getIcon();
            iconSlot.getChildren().setAll(icon != null ? icon : defaultIcon);
            minButton.disableProperty().bind(now.minimizableProperty().not());
            closeButton.disableProperty().bind(now.closableProperty().not());
        } else {
            iconSlot.getChildren().clear();
        }
    }
}
