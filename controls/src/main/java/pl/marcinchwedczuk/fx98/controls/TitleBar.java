package pl.marcinchwedczuk.fx98.controls;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

/**
 * A window's caption: the icon, the title and the caption buttons on a
 * gradient (Windows' DrawCaption). 18px high; buttons 16x14, 2px from the
 * top and right edge; minimize and maximize touch, close stands 2px apart.
 *
 * <p>Style classes: {@code title-bar} (pseudo-class {@code :active}) with
 * {@code caption-gradient} and {@code caption-gradient-end} (the solid colour
 * behind the buttons), {@code icon} and {@code title}.
 */
final class TitleBar extends Region {
    static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");

    static final double HEIGHT = 18;
    static final double BUTTON_WIDTH = 16;
    static final double BUTTON_HEIGHT = 14;
    static final double ICON_SIZE = 16;

    private final WindowFrame frame;
    private final Region gradient = styled(new Region(), "caption-gradient");
    private final Region gradientEnd = styled(new Region(), "caption-gradient-end");
    final StackPane iconSlot = styled(new StackPane(), "icon");
    final Label title = styled(new Label(), "title");
    final CaptionButton helpButton = new CaptionButton(CaptionButton.Kind.HELP);
    final CaptionButton minButton = new CaptionButton(CaptionButton.Kind.MINIMIZE);
    final CaptionButton maxButton = new CaptionButton(CaptionButton.Kind.MAXIMIZE);
    final CaptionButton closeButton = new CaptionButton(CaptionButton.Kind.CLOSE);

    TitleBar(WindowFrame frame) {
        this.frame = frame;
        getStyleClass().add("title-bar");
        title.setMnemonicParsing(false);
        title.setMinWidth(0);
        getChildren().addAll(gradient, gradientEnd, iconSlot, title,
                helpButton, minButton, maxButton, closeButton);

        // The icon opens the system menu, a double-click on it closes.
        iconSlot.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            e.consume();
            frame.activateInHost();
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                frame.close();
            } else if (e.getClickCount() == 1) {
                var b = iconSlot.localToScreen(iconSlot.getLayoutBounds());
                frame.showSystemMenu(b.getMinX() - 2, b.getMaxY() + 2);
            }
        });
        iconSlot.addEventHandler(MouseEvent.ANY, MouseEvent::consume);

        addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            frame.activateInHost();
            if (e.getButton() == MouseButton.PRIMARY) {
                if (e.getClickCount() == 2) {
                    if (frame.isMinimized()) frame.restore();
                    else if (frame.isMaximizable()) frame.toggleMaximized();
                } else {
                    frame.beginGesture(WindowFrame.Gesture.MOVE, e);
                }
                e.consume();
            }
        });
        addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                frame.showSystemMenu(e.getScreenX(), e.getScreenY());
                e.consume();
            }
        });
    }

    void setIcon(Node icon) {
        if (icon == null) iconSlot.getChildren().clear();
        else iconSlot.getChildren().setAll(icon);
        requestLayout();
    }

    void setActive(boolean active) {
        pseudoClassStateChanged(ACTIVE, active);
    }

    @Override
    protected double computePrefHeight(double width) {
        return HEIGHT;
    }

    @Override
    protected double computeMinHeight(double width) {
        return HEIGHT;
    }

    @Override
    protected double computeMaxHeight(double width) {
        return HEIGHT;
    }

    @Override
    protected double computePrefWidth(double height) {
        return buttonsWidth() + 2 + (iconSlot.getChildren().isEmpty() ? 0 : ICON_SIZE + 2)
                + title.prefWidth(-1) + 8;
    }

    @Override
    protected double computeMinWidth(double height) {
        return buttonsWidth() + 2 + (iconSlot.getChildren().isEmpty() ? 0 : ICON_SIZE + 2) + 24;
    }

    private double buttonsWidth() {
        double w = 2 + BUTTON_WIDTH;
        if (minButton.isVisible()) w += 2 + 2 * BUTTON_WIDTH;
        if (helpButton.isVisible()) w += 2 + BUTTON_WIDTH;
        return w;
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        double by = Math.floor((h - BUTTON_HEIGHT) / 2);

        double x = w - 2 - BUTTON_WIDTH;
        closeButton.resizeRelocate(x, by, BUTTON_WIDTH, BUTTON_HEIGHT);
        if (maxButton.isVisible()) {
            x -= 2 + BUTTON_WIDTH;
            maxButton.resizeRelocate(x, by, BUTTON_WIDTH, BUTTON_HEIGHT);
            x -= BUTTON_WIDTH;
            minButton.resizeRelocate(x, by, BUTTON_WIDTH, BUTTON_HEIGHT);
        }
        if (helpButton.isVisible()) {
            x -= 2 + BUTTON_WIDTH;
            helpButton.resizeRelocate(x, by, BUTTON_WIDTH, BUTTON_HEIGHT);
        }
        double buttonsLeft = x;

        double textX = 2;
        double gradientX = 0;
        if (!iconSlot.getChildren().isEmpty()) {
            iconSlot.resizeRelocate(2, Math.floor((h - ICON_SIZE) / 2), ICON_SIZE, ICON_SIZE);
            gradientX = 2 + ICON_SIZE;
            textX = gradientX + 2;
        } else {
            iconSlot.resizeRelocate(0, 0, 0, 0);
        }
        gradient.resizeRelocate(gradientX, 0, Math.max(0, buttonsLeft - gradientX), h);
        gradientEnd.resizeRelocate(buttonsLeft, 0, Math.max(0, w - buttonsLeft), h);
        title.resizeRelocate(textX, 0, Math.max(0, buttonsLeft - 2 - textX), h);
    }

    private static <T extends Region> T styled(T region, String styleClass) {
        region.getStyleClass().add(styleClass);
        return region;
    }
}
