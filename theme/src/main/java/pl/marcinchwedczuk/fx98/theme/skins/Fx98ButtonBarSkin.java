package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.beans.InvalidationListener;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.collections.MapChangeListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.Control;
import javafx.scene.control.DialogPane;
import javafx.scene.control.SkinBase;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A ButtonBar skin that lays dialog buttons out as Windows does, on every
 * OS:
 * <ul>
 * <li>in Windows' order (OK, Cancel, Apply, Help on the right), unless the
 *     application chose another: a bar whose order is the platform's
 *     default (macOS's or Linux's) gets {@link ButtonBar#BUTTON_ORDER_WINDOWS};</li>
 * <li>at least 75px wide (Windows' 50 dialog units), unless the
 *     application set another minimum than the platform's default (70 on
 *     macOS, 85 on Linux);</li>
 * <li>6px apart (the {@code .container}'s {@code -fx-spacing} in the
 *     stylesheet; ButtonBarSkin's 10px is set in code, out of its reach);</li>
 * <li>right-aligned, as in property sheets and other dialogs, but centred in
 *     an {@code Alert}, as a Windows message box centres its buttons.</li>
 * </ul>
 * As ButtonBarSkin does, it makes the uniformly sized buttons as wide as
 * the widest one, and focuses the default button when it lays the buttons
 * out (so a dialog opens with it focused). The bar itself is left as the
 * application set it; only its layout differs.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98ButtonBarSkin extends SkinBase<ButtonBar> {
    /** Windows' minimum dialog button width (50 dialog units, MS Sans Serif 8). */
    public static final double WINDOWS_MIN_WIDTH = 75;

    // ButtonBar's keys in a button's properties (com.sun...Properties).
    private static final String BUTTON_DATA_KEY = "javafx.scene.control.ButtonBar.ButtonData";
    private static final String SIZE_INDEPENDENCE_KEY = "javafx.scene.control.ButtonBar.independentSize";
    // The button types the order string can place (ButtonBarSkin's).
    private static final String CATEGORIZED_TYPES = "LRHEYNXBIACO";
    private static final double GAP_SIZE = 10;

    private static String platformOrder;
    private static double platformMinWidth;

    private final HBox container = new HBox() {
        @Override
        protected void layoutChildren() {
            setUniformWidths();
            super.layoutChildren();
        }

        /** With the uniformly sized buttons already as wide as the widest one. */
        @Override
        protected double computePrefWidth(double height) {
            double width = super.computePrefWidth(height);
            double uniform = uniformWidth();
            for (Region button : uniformButtons()) width += uniform - widthOf(button);
            return width;
        }
    };

    private final InvalidationListener relayout = o -> layoutButtons();
    private final MapChangeListener<Object, Object> buttonPropertiesChanged = c -> {
        if (BUTTON_DATA_KEY.equals(c.getKey())) {
            if (c.getValueRemoved() instanceof ObservableValue<?> old) old.removeListener(relayout);
            if (c.getValueAdded() instanceof ObservableValue<?> now) now.addListener(relayout);
            layoutButtons();
        } else if (SIZE_INDEPENDENCE_KEY.equals(c.getKey())) {
            container.requestLayout();
        }
    };
    private final ListChangeListener<Node> buttonsChanged = c -> {
        while (c.next()) {
            c.getRemoved().forEach(this::unwatch);
            c.getAddedSubList().forEach(this::watch);
        }
        layoutButtons();
    };

    public Fx98ButtonBarSkin(ButtonBar control) {
        super(control);
        container.getStyleClass().add("container");
        container.setAlignment(Pos.CENTER_RIGHT);
        getChildren().add(container);

        control.getButtons().forEach(this::watch);
        control.getButtons().addListener(buttonsChanged);
        registerChangeListener(control.buttonOrderProperty(), e -> layoutButtons());
        registerChangeListener(control.buttonMinWidthProperty(), e -> {
            setMinWidths();
            container.requestLayout();
        });
        // Centred in an Alert: decided by where the bar is.
        registerChangeListener(control.parentProperty(), e -> layoutButtons());
        layoutButtons();
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) return;
        getSkinnable().getButtons().removeListener(buttonsChanged);
        getSkinnable().getButtons().forEach(this::unwatch);
        getChildren().remove(container);
        super.dispose();
    }

    private void watch(Node button) {
        button.getProperties().addListener(buttonPropertiesChanged);
        if (button.getProperties().get(BUTTON_DATA_KEY) instanceof ObjectProperty<?> data) data.addListener(relayout);
    }

    private void unwatch(Node button) {
        button.getProperties().removeListener(buttonPropertiesChanged);
        if (button.getProperties().get(BUTTON_DATA_KEY) instanceof ObjectProperty<?> data) data.removeListener(relayout);
    }

    /** The order and minimum width a new ButtonBar gets on this platform. */
    private static void readPlatformDefaults() {
        if (platformOrder == null) {
            ButtonBar fresh = new ButtonBar();
            platformOrder = fresh.getButtonOrder();
            platformMinWidth = fresh.getButtonMinWidth();
        }
    }

    /** The order the buttons are laid out in. */
    String effectiveOrder() {
        readPlatformDefaults();
        String order = getSkinnable().getButtonOrder();
        if (order == null) order = "";
        if (order.equals(platformOrder)) order = ButtonBar.BUTTON_ORDER_WINDOWS;
        if (isInAlert() && !order.equals(ButtonBar.BUTTON_ORDER_NONE)) {
            // No gaps: the buttons in one centred row.
            order = order.replace("+", "").replace("_", "");
        }
        return order;
    }

    private double effectiveMinWidth() {
        readPlatformDefaults();
        double min = getSkinnable().getButtonMinWidth();
        return min == platformMinWidth ? WINDOWS_MIN_WIDTH : min;
    }

    private boolean isInAlert() {
        Parent parent = getSkinnable().getParent();
        return parent instanceof DialogPane pane && pane.getStyleClass().contains("alert");
    }

    // ---- Layout, after ButtonBarSkin ----

    private void layoutButtons() {
        List<Node> children = new ArrayList<>();
        String order = effectiveOrder();
        List<? extends Node> buttons = getSkinnable().getButtons();
        container.setAlignment(isInAlert() ? Pos.CENTER : Pos.CENTER_RIGHT);

        if (order.equals(ButtonBar.BUTTON_ORDER_NONE)) {
            children.add(spacer(true, false));
            for (Node button : buttons) {
                if (button != null) children.add(button);
            }
        } else {
            Map<String, List<Node>> byType = new HashMap<>();
            for (Node button : buttons) {
                if (button != null) byType.computeIfAbsent(typeOf(button), k -> new ArrayList<>()).add(button);
            }
            // Spacers between button groups: '+' grows, '_' is a small gap;
            // a growing gap replaces a small one, and none starts the row.
            char gap = 0;
            int placed = 0;
            for (char c : order.toCharArray()) {
                if (c == '+') {
                    gap = '+';
                } else if (c == '_') {
                    if (!children.isEmpty() && gap != '+') gap = '_';
                } else {
                    List<Node> group = byType.get(String.valueOf(c).toUpperCase());
                    if (group == null) continue;
                    boolean edge = placed == 0 && group.size() >= buttons.size();
                    if (gap == '+') children.add(spacer(true, edge));
                    else if (gap == '_' && !edge) children.add(spacer(false, false));
                    children.addAll(group);
                    placed += group.size();
                    gap = 0;
                }
            }
        }
        for (Node n : children) {
            if (!(n.getProperties().get(SPACER_KEY) instanceof Boolean)) HBox.setHgrow(n, Priority.NEVER);
        }
        container.getChildren().setAll(children);
        // Set now, so the bar's size counts the buttons' minimum width.
        setMinWidths();
        focusDefaultButton();
    }

    private static final String SPACER_KEY = Fx98ButtonBarSkin.class.getName() + ".spacer";

    private static Region spacer(boolean grows, boolean edge) {
        Region spacer = new Region();
        spacer.getProperties().put(SPACER_KEY, grows);
        ButtonBar.setButtonData(spacer, grows ? ButtonData.BIG_GAP : ButtonData.SMALL_GAP);
        spacer.setMinWidth(edge ? 0 : GAP_SIZE);
        HBox.setHgrow(spacer, grows ? Priority.ALWAYS : Priority.NEVER);
        return spacer;
    }

    private static String typeOf(Node button) {
        ButtonData data = ButtonBar.getButtonData(button);
        String code = (data == null ? ButtonData.OTHER : data).getTypeCode();
        code = code.isEmpty() ? "" : code.substring(0, 1).toUpperCase();
        return CATEGORIZED_TYPES.contains(code) && !code.isEmpty() ? code : ButtonData.OTHER.getTypeCode();
    }

    private void setMinWidths() {
        double min = effectiveMinWidth();
        for (Node button : getSkinnable().getButtons()) {
            if (button instanceof Region r) {
                r.setMinWidth(min);
                r.setMaxWidth(Double.MAX_VALUE);
            }
        }
    }

    /**
     * Makes the uniformly sized buttons as wide as the widest one. Only while
     * laying out: a button without its skin yet measures 0, and the width set
     * here is what it measures from then on.
     */
    private void setUniformWidths() {
        double uniform = uniformWidth();
        for (Region button : uniformButtons()) button.setPrefWidth(uniform);
    }

    private double uniformWidth() {
        double widest = effectiveMinWidth();
        for (Region button : uniformButtons()) widest = Math.max(widest, widthOf(button));
        return widest;
    }

    /** The width the container (an HBox) gives a button. */
    private static double widthOf(Region button) {
        return Math.max(button.minWidth(-1), button.prefWidth(-1));
    }

    /** The buttons of one size that can be measured: managed, and with a skin. */
    private List<Region> uniformButtons() {
        List<Region> uniform = new ArrayList<>();
        for (Node button : getSkinnable().getButtons()) {
            if (button instanceof Region r && r.isManaged() && ButtonBar.isButtonUniformSize(r)
                    && !(r instanceof Control c && c.getSkin() == null)) {
                uniform.add(r);
            }
        }
        return uniform;
    }

    /** As ButtonBarSkin: the default button, or else the first with default-button data. */
    private void focusDefaultButton() {
        List<? extends Node> buttons = getSkinnable().getButtons();
        for (Node button : buttons) {
            if (button instanceof Button b && b.isDefaultButton()) {
                b.requestFocus();
                return;
            }
        }
        for (Node button : buttons) {
            ButtonData data = ButtonBar.getButtonData(button);
            if (data != null && data.isDefaultButton()) {
                button.requestFocus();
                return;
            }
        }
    }

    // ---- Sizes: the container's ----

    @Override
    protected double computeMinWidth(double height, double top, double right, double bottom, double left) {
        return left + container.minWidth(height) + right;
    }

    @Override
    protected double computePrefWidth(double height, double top, double right, double bottom, double left) {
        return left + container.prefWidth(height) + right;
    }

    @Override
    protected double computeMinHeight(double width, double top, double right, double bottom, double left) {
        return top + container.minHeight(width) + bottom;
    }

    @Override
    protected double computePrefHeight(double width, double top, double right, double bottom, double left) {
        return top + container.prefHeight(width) + bottom;
    }
}
