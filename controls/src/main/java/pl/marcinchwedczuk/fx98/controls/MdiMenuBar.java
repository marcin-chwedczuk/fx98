package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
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
 * <p>In FXML, set {@link #desktopProperty() desktop} and {@link
 * #menuBarProperty() menuBar}. {@code desktop="$desktop"} finds the desktop by
 * its {@code fx:id} only if the desktop comes earlier in the file.
 *
 * <p>Style class {@code mdi-menu-bar}, with {@code mdi-child-icon} and
 * {@code mdi-child-buttons}. A child without an icon gets a
 * {@code default-icon} placeholder.
 */
public class MdiMenuBar extends HBox {
    private final ObjectProperty<MdiDesktop> desktop = new SimpleObjectProperty<>(this, "desktop");
    private final ObjectProperty<MenuBar> menuBar = new SimpleObjectProperty<>(this, "menuBar");
    private final StackPane iconSlot = new StackPane();
    private final Region defaultIcon = new Region();
    private final CaptionButton minButton = new CaptionButton(CaptionButton.Kind.MINIMIZE);
    private final CaptionButton restoreButton = new CaptionButton(CaptionButton.Kind.RESTORE);
    private final CaptionButton closeButton = new CaptionButton(CaptionButton.Kind.CLOSE);
    private final HBox buttons = new HBox(minButton, restoreButton, closeButton);

    private final ChangeListener<MdiWindow> maximizedListener = (obs, old, now) -> show(old, now);

    public MdiMenuBar() {
        this(null, null);
    }

    public MdiMenuBar(MdiDesktop desktop, MenuBar menuBar) {
        getStyleClass().add("mdi-menu-bar");
        setAlignment(Pos.CENTER_LEFT);
        setFillHeight(false);

        iconSlot.getStyleClass().add("mdi-child-icon");
        defaultIcon.getStyleClass().add("default-icon");
        buttons.getStyleClass().add("mdi-child-buttons");
        buttons.setAlignment(Pos.CENTER_RIGHT);
        HBox.setMargin(closeButton, new javafx.geometry.Insets(0, 0, 0, 2));
        getChildren().addAll(iconSlot, buttons);

        iconSlot.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            MdiWindow w = maximizedWindow();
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

        this.menuBar.addListener((obs, old, now) -> {
            if (old != null) getChildren().remove(old);
            if (now != null) {
                HBox.setHgrow(now, Priority.ALWAYS);
                now.setMaxWidth(Double.MAX_VALUE);
                getChildren().add(getChildren().indexOf(iconSlot) + 1, now);
            }
        });
        this.desktop.addListener((obs, old, now) -> {
            if (old != null) old.maximizedWindowProperty().removeListener(maximizedListener);
            if (now != null) now.maximizedWindowProperty().addListener(maximizedListener);
            show(old == null ? null : old.getMaximizedWindow(), maximizedWindow());
        });
        show(null, null);
        setMenuBar(menuBar);
        setDesktop(desktop);
    }

    /** The application's menus. */
    public final ObjectProperty<MenuBar> menuBarProperty() { return menuBar; }
    public final MenuBar getMenuBar() { return menuBar.get(); }
    public final void setMenuBar(MenuBar value) { menuBar.set(value); }

    /** The desktop whose maximized child this shows. */
    public final ObjectProperty<MdiDesktop> desktopProperty() { return desktop; }
    public final MdiDesktop getDesktop() { return desktop.get(); }
    public final void setDesktop(MdiDesktop value) { desktop.set(value); }

    private MdiWindow maximizedWindow() {
        return getDesktop() == null ? null : getDesktop().getMaximizedWindow();
    }

    private void run(java.util.function.Consumer<MdiWindow> action) {
        MdiWindow w = maximizedWindow();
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
