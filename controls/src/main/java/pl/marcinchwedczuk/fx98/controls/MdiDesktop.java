package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.binding.StringBinding;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableStringValue;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * An MDI client area: the application-workspace grey, sunken, holding
 * {@link MdiWindow}s clipped to it.
 *
 * <p>One child is active (drawn with the active caption while the stage has
 * the focus); clicking a child or focusing a control in it activates it.
 * Maximizing one maximizes whichever child is active from then on, until it
 * is restored. Keys: Ctrl+F6 and Ctrl+Shift+F6 switch children, Ctrl+F4
 * closes the active one, Alt+- opens its system menu. Enter and Esc press the
 * default and cancel buttons of the active child only.
 *
 * <p>The Window menu commands are {@link #cascade()}, {@link #tileVertically()},
 * {@link #tileHorizontally()} and {@link #arrangeIcons()}; {@link
 * #installWindowList(Menu)} lists the children in a menu.
 *
 * <p>A window added to {@link #getChildren()} is opened, one removed from
 * there is closed, and another node gets a window of its own. Their order there
 * is the stacking order; {@link #getWindows()} is in the order of opening.
 *
 * <p>Style class {@code mdi-desktop}.
 */
public class MdiDesktop extends Pane {
    /** A minimized child's width (Windows' SM_CXMINIMIZED). */
    static final double MINIMIZED_WIDTH = 160;
    /** The cascade step: SM_CYCAPTION + SM_CYFRAME - 1. */
    static final double CASCADE_STEP = 22;

    private final ObservableList<MdiWindow> windows = FXCollections.observableArrayList();
    private final ReadOnlyObjectWrapper<MdiWindow> activeWindow = new ReadOnlyObjectWrapper<>(this, "activeWindow");
    private final ReadOnlyObjectWrapper<MdiWindow> maximizedWindow = new ReadOnlyObjectWrapper<>(this, "maximizedWindow");
    private final Map<MdiWindow, Rectangle2D> normalBounds = new HashMap<>();
    private final List<MdiWindow> minimizedOrder = new ArrayList<>();
    private final Map<MdiWindow, Integer> openIndex = new HashMap<>();
    private final Rectangle clip = new Rectangle();
    private int opened;
    private boolean maximizedMode;
    private boolean windowFocused = true;
    private boolean desktopMode;
    /** The children are being brought in step with {@link #windows}. */
    private boolean updating;

    private final ChangeListener<Boolean> focusListener = (obs, old, now) -> {
        windowFocused = now;
        updateActiveAppearance();
    };
    private final ChangeListener<Node> focusOwnerListener = (obs, old, now) -> {
        MdiWindow w = windowContaining(now);
        if (w != null) {
            w.lastFocused = now;
            activate(w);
        }
    };

    public MdiDesktop() {
        getStyleClass().add("mdi-desktop");
        setClip(clip);
        windows.addListener((ListChangeListener<MdiWindow>) c -> {
            boolean before = updating;
            updating = true;
            try {
                while (c.next()) {
                    for (MdiWindow w : c.getRemoved()) detach(w);
                    for (MdiWindow w : c.getAddedSubList()) attach(w);
                }
            } finally {
                updating = before;
            }
        });
        sceneProperty().addListener((obs, old, now) -> {
            if (old != null) {
                old.focusOwnerProperty().removeListener(focusOwnerListener);
                old.windowProperty().removeListener(windowListener);
                old.removeEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
                old.removeEventHandler(KeyEvent.KEY_PRESSED, dialogKeys);
                windowListener.changed(null, old.getWindow(), null);
            }
            if (now != null) {
                now.focusOwnerProperty().addListener(focusOwnerListener);
                now.windowProperty().addListener(windowListener);
                now.addEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
                now.addEventHandler(KeyEvent.KEY_PRESSED, dialogKeys);
                windowListener.changed(null, null, now.getWindow());
            }
        });
    }

    /**
     * Makes this a desktop rather than an application's MDI workspace: the
     * desktop colour with no sunken edge, and children behave like top-level
     * windows. A maximized child keeps its caption (nothing merges into a menu
     * bar, other children don't follow it into maximized), and a minimized
     * one is hidden rather than shown as a caption at the bottom (a task bar
     * can list {@link #getWindows()} and {@link MdiWindow#restore()} them).
     * Set it before opening children.
     *
     * <p>Adds the style class {@code desktop}.
     */
    public void setDesktopMode(boolean value) {
        desktopMode = value;
        if (value) {
            if (!getStyleClass().contains("desktop")) getStyleClass().add("desktop");
        } else {
            getStyleClass().remove("desktop");
        }
    }

    public boolean isDesktopMode() {
        return desktopMode;
    }

    /**
     * Brings the windows in step with {@link #getChildren()}, which FXML and
     * Scene Builder add to. (Not from a listener: a JavaFX list can't be changed
     * there, and a window on its way to the front is removed for a moment.)
     */
    private void settle() {
        if (updating) return;
        List<Node> children = getChildren();
        for (MdiWindow w : List.copyOf(windows)) {
            if (!children.contains(w)) windows.remove(w);
        }
        for (Node child : List.copyOf(children)) {
            if (!(child instanceof MdiWindow w)) windows.add(new MdiWindow("", child));
            else if (!windows.contains(w)) windows.add(w);
        }
    }

    /** The children, in the order they were opened (the Window menu's order). */
    public ObservableList<MdiWindow> getWindows() {
        settle();
        return windows;
    }

    /** Adds a child and activates it. One that is open already is activated (and restored, if minimized). */
    public void open(MdiWindow window) {
        settle();
        if (window.desktop != this) {
            windows.add(window);
            return;
        }
        if (window.isMinimized()) window.restore();
        activate(window);
    }

    public ReadOnlyObjectProperty<MdiWindow> activeWindowProperty() {
        return activeWindow.getReadOnlyProperty();
    }

    public MdiWindow getActiveWindow() {
        settle();
        return activeWindow.get();
    }

    /** The maximized child, whose caption is merged into the application's; null when none is. */
    public ReadOnlyObjectProperty<MdiWindow> maximizedWindowProperty() {
        return maximizedWindow.getReadOnlyProperty();
    }

    public MdiWindow getMaximizedWindow() {
        settle();
        return maximizedWindow.get();
    }

    /**
     * The application's title with a maximized child's, like {@code
     * "Notepad - [Untitled]"}. Bind the frame's (or stage's) title to it.
     */
    public StringBinding titleWithMaximizedWindow(ObservableStringValue appTitle) {
        return new StringBinding() {
            private MdiWindow bound;

            {
                bind(appTitle, maximizedWindow);
                rebindTitle();
                maximizedWindow.addListener((obs, old, now) -> rebindTitle());
            }

            private void rebindTitle() {
                if (bound != null) unbind(bound.titleProperty());
                bound = maximizedWindow.get();
                if (bound != null) bind(bound.titleProperty());
                invalidate();
            }

            @Override
            protected String computeValue() {
                MdiWindow w = maximizedWindow.get();
                String app = appTitle.get() == null ? "" : appTitle.get();
                return w == null ? app : app + " - [" + w.getTitle() + "]";
            }
        };
    }

    // ---- Activation ----

    /** Brings a child to the front, makes it active and gives it the focus. */
    public void activate(MdiWindow w) {
        if (w == null || w.desktop != this) return;
        if (maximizedMode && w.isMinimized()) {
            // A minimized child comes back maximized, like the others.
            w.restore();
            return;
        }
        MdiWindow previous = activeWindow.get();
        if (previous != w) {
            if (maximizedMode && !w.isMinimized()) {
                if (previous != null && previous.isMaximized()) {
                    previous.setMaximizedState(false);
                }
                if (!w.isMaximized()) {
                    w.setRestoreBounds(normalBounds.get(w));
                    w.setMaximizedState(true);
                }
            }
            activeWindow.set(w);
        }
        w.toFront();
        updateMaximized();
        updateActiveAppearance();
        moveFocusInto(w);
        requestLayout();
    }

    /** Ctrl+F6: activates the next child down, sending the active one to the back. */
    public void activateNext() {
        List<MdiWindow> order = zOrder();
        if (order.size() < 2) return;
        MdiWindow current = order.get(order.size() - 1);
        MdiWindow next = order.get(order.size() - 2);
        current.toBack();
        activate(next);
    }

    /** Ctrl+Shift+F6: activates the bottom child. */
    public void activatePrevious() {
        List<MdiWindow> order = zOrder();
        if (order.size() < 2) return;
        activate(order.get(0));
    }

    /** Children bottom to top, minimized ones included. */
    private List<MdiWindow> zOrder() {
        List<MdiWindow> order = new ArrayList<>();
        for (Node n : getChildrenUnmodifiable()) {
            if (n instanceof MdiWindow w) order.add(w);
        }
        return order;
    }

    private void moveFocusInto(MdiWindow w) {
        Scene scene = getScene();
        if (scene == null) return;
        if (windowContaining(scene.getFocusOwner()) == w) return;
        // A new window's split panes, scroll panes and tabs have no children
        // before their skins exist: make those now, not on the next pulse.
        if (!w.isMinimized()) w.applyCss();
        Node target = w.lastFocused != null && isInside(w.lastFocused, w) ? w.lastFocused : firstFocusable(w.getContent());
        if (target != null && !w.isMinimized()) target.requestFocus();
    }

    static Node firstFocusable(Node node) {
        if (node == null || !node.isVisible() || node.isDisabled()) return null;
        if (node.isFocusTraversable()) return node;
        if (node instanceof Parent p) {
            for (Node child : p.getChildrenUnmodifiable()) {
                Node found = firstFocusable(child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private MdiWindow windowContaining(Node node) {
        for (Node n = node; n != null; n = n.getParent()) {
            if (n instanceof MdiWindow w && w.desktop == this) return w;
        }
        return null;
    }

    private static boolean isInside(Node node, Node ancestor) {
        for (Node n = node; n != null; n = n.getParent()) {
            if (n == ancestor) return true;
        }
        return false;
    }

    private void updateActiveAppearance() {
        for (MdiWindow w : windows) {
            w.setActive(w == activeWindow.get() && windowFocused);
        }
    }

    private void updateMaximized() {
        if (desktopMode) {
            maximizedWindow.set(null);
            return;
        }
        MdiWindow active = activeWindow.get();
        maximizedWindow.set(active != null && active.isMaximized() && !active.isMinimized() ? active : null);
        if (maximizedWindow.get() == null) {
            for (MdiWindow w : windows) {
                if (w.isMaximized() && !w.isMinimized()) {
                    maximizedWindow.set(w);
                    break;
                }
            }
        }
    }

    /** Follows the focus of the stage the desktop is shown in, which may change. */
    private final ChangeListener<Window> windowListener = (obs, old, now) -> {
        if (old != null) old.focusedProperty().removeListener(focusListener);
        if (now != null) {
            now.focusedProperty().addListener(focusListener);
            windowFocused = now.isFocused();
            updateActiveAppearance();
        }
    };

    private final EventHandler<KeyEvent> keyFilter = e -> {
        MdiWindow active = activeWindow.get();
        if (e.isControlDown() && e.getCode() == KeyCode.F6) {
            if (e.isShiftDown()) activatePrevious();
            else activateNext();
            e.consume();
        } else if (e.isControlDown() && !e.isShiftDown() && e.getCode() == KeyCode.F4) {
            if (active != null) active.close();
            e.consume();
        } else if (e.isAltDown() && (e.getCode() == KeyCode.MINUS || e.getCode() == KeyCode.SUBTRACT)) {
            if (active != null) active.showSystemMenu();
            e.consume();
        }
    };

    /**
     * Enter and Esc for the children's default and cancel buttons. JavaFX keeps
     * one of each for the whole scene, the last one set, whichever window it is
     * in; this runs before that and presses the active child's.
     */
    private final EventHandler<KeyEvent> dialogKeys = e -> {
        if (e.isConsumed() || e.isShiftDown() || e.isControlDown() || e.isAltDown() || e.isMetaDown()) return;
        Predicate<Button> kind = switch (e.getCode()) {
            case ENTER -> Button::isDefaultButton;
            case ESCAPE -> Button::isCancelButton;
            default -> null;
        };
        // With no such button in any child, JavaFX does the right thing.
        if (kind == null || windows.stream().allMatch(w -> findButton(w, kind) == null)) return;

        Node focused = getScene().getFocusOwner();
        MdiWindow target = activeWindow.get();
        Button button = null;
        for (Node n = focused; n != null; n = n.getParent()) {
            if (n instanceof MdiWindow w && w.desktop != null) {
                if (w.desktop != this) return; // another desktop's child, and its keys
                target = w;
                break;
            }
            // The focus is outside the desktop: the application's own button comes first.
            if (n.getParent() == null && n != this) button = findButton(n, kind);
        }
        if (button == null) button = findButton(target, kind);
        if (button != null && !button.isDisabled()) button.fire();
        e.consume();
    };

    /** The first such button in {@code node}, a visible one if there is any; doesn't look into (other) MDI children. */
    private static Button findButton(Node node, Predicate<Button> kind) {
        Button visible = findButton(node, kind, true);
        return visible != null ? visible : findButton(node, kind, false);
    }

    private static Button findButton(Node node, Predicate<Button> kind, boolean visibleOnly) {
        if (node == null || visibleOnly && !node.isVisible()) return null;
        if (node instanceof Button b && kind.test(b)) return b;
        if (node instanceof Parent p) {
            for (Node child : p.getChildrenUnmodifiable()) {
                if (child instanceof MdiWindow) continue;
                Button found = findButton(child, kind, visibleOnly);
                if (found != null) return found;
            }
        }
        return null;
    }

    // ---- Window menu ----

    /** Tiles the children side by side (Windows' Tile Vertically, the default Tile). */
    public void tileVertically() {
        tile(false);
    }

    /** Tiles the children one above another. */
    public void tileHorizontally() {
        tile(true);
    }

    private void tile(boolean horizontal) {
        restoreMaximized();
        List<MdiWindow> tiled = new ArrayList<>(zOrder().reversed());
        tiled.removeIf(WindowFrame::isMinimized);
        int total = tiled.size();
        if (total == 0) return;
        Rectangle2D area = workArea(!minimizedOrder.isEmpty());
        int rows = (int) Math.sqrt(total);
        int columns = total / rows;
        if (horizontal) {
            int t = rows;
            rows = columns;
            columns = t;
        }
        double ysize = Math.floor(area.getHeight() / rows);
        double xsize = Math.floor(area.getWidth() / columns);
        int i = 0;
        double x = 0;
        for (int c = 1; c <= columns && i < total; c++) {
            if (c == columns) {
                rows = total - i;
                ysize = Math.floor(area.getHeight() / rows);
            }
            double y = 0;
            for (int r = 1; r <= rows && i < total; r++, i++) {
                MdiWindow w = tiled.get(i);
                if (w.isSizable()) setNormalBounds(w, new Rectangle2D(x, y, xsize, ysize));
                else moveTo(w, x, y);
                y += ysize;
            }
            x += xsize;
        }
    }

    /** Stacks the children diagonally, each one caption lower than the one under it. */
    public void cascade() {
        restoreMaximized();
        List<MdiWindow> stack = zOrder();
        stack.removeIf(WindowFrame::isMinimized);
        int n = 0;
        for (MdiWindow w : stack) {
            Rectangle2D pos = defaultBounds(n++, !minimizedOrder.isEmpty());
            if (w.isSizable()) setNormalBounds(w, pos);
            else moveTo(w, pos.getMinX(), pos.getMinY());
        }
    }

    /** Lines the minimized children up along the bottom. */
    public void arrangeIcons() {
        minimizedOrder.clear();
        for (MdiWindow w : windows) {
            if (w.isMinimized()) minimizedOrder.add(w);
        }
        requestLayout();
    }

    /**
     * Lists the children at the end of {@code menu} each time it opens: a
     * separator, then "1 Title", "2 Title"... with the active one checked.
     */
    public void installWindowList(Menu menu) {
        List<MenuItem> fixed = new ArrayList<>(menu.getItems());
        menu.addEventHandler(Menu.ON_SHOWING, e -> {
            List<MenuItem> items = new ArrayList<>(fixed);
            if (!windows.isEmpty()) {
                items.add(new SeparatorMenuItem());
                int i = 1;
                for (MdiWindow w : windows) {
                    CheckMenuItem item = new CheckMenuItem((i <= 9 ? "_" + i : String.valueOf(i)) + " " + w.getTitle());
                    item.setMnemonicParsing(true);
                    item.setSelected(w == activeWindow.get());
                    item.setOnAction(ev -> {
                        if (w.isMinimized()) w.restore();
                        activate(w);
                    });
                    items.add(item);
                    i++;
                }
            }
            menu.getItems().setAll(items);
        });
    }

    private void restoreMaximized() {
        maximizedMode = false;
        for (MdiWindow w : windows) {
            if (w.isMaximized() && !w.isMinimized()) w.setMaximizedState(false);
            w.maximizeOnRestore = false;
        }
        updateMaximized();
        requestLayout();
    }

    private void moveTo(MdiWindow w, double x, double y) {
        Rectangle2D b = normalBounds.get(w);
        double width = b == null ? w.prefWidth(-1) : b.getWidth();
        double height = b == null ? w.prefHeight(-1) : b.getHeight();
        setNormalBounds(w, new Rectangle2D(x, y, width, height));
    }

    // ---- Children ----

    private void attach(MdiWindow w) {
        if (w.desktop != null && w.desktop != this) w.desktop.getWindows().remove(w);
        w.desktop = this;
        openIndex.put(w, opened++);
        w.setHost(new Host(w));
        if (w.requestedBounds != null) normalBounds.put(w, w.requestedBounds);
        w.requestedBounds = null;
        w.setMinimizedState(false);
        if (!getChildren().contains(w)) getChildren().add(w);
        activate(w);
        if (maximizedMode && !w.isMaximized()) {
            w.setRestoreBounds(normalBounds.get(w));
            w.setMaximizedState(true);
            updateMaximized();
        }
    }

    private void detach(MdiWindow w) {
        getChildren().remove(w);
        normalBounds.remove(w);
        minimizedOrder.remove(w);
        openIndex.remove(w);
        w.setHost(null);
        w.desktop = null;
        if (activeWindow.get() == w) {
            activeWindow.set(null);
            List<MdiWindow> order = zOrder();
            for (int i = order.size() - 1; i >= 0; i--) {
                if (!order.get(i).isMinimized()) {
                    activate(order.get(i));
                    break;
                }
            }
            if (activeWindow.get() == null && !order.isEmpty()) activate(order.get(order.size() - 1));
        }
        if (windows.isEmpty()) maximizedMode = false;
        updateMaximized();
        updateActiveAppearance();
        requestLayout();
    }

    void setNormalBounds(MdiWindow w, Rectangle2D b) {
        normalBounds.put(w, b);
        requestLayout();
    }

    /** Where the n-th new (or cascaded) child goes: Wine's MDI_CalcDefaultChildPos. */
    private Rectangle2D defaultBounds(int n, boolean hasIcons) {
        Rectangle2D area = workArea(hasIcons);
        int stagger = Math.max(0, (int) (area.getHeight() / (3 * CASCADE_STEP)));
        double offset = CASCADE_STEP * (n % (stagger + 1));
        return new Rectangle2D(offset, offset,
                Math.max(100, area.getWidth() - stagger * CASCADE_STEP),
                Math.max(60, area.getHeight() - stagger * CASCADE_STEP));
    }

    /** The inside of the desktop, less a row of minimized children if asked. */
    private Rectangle2D workArea(boolean hasIcons) {
        Insets in = getInsets();
        double w = Math.max(0, getWidth() - in.getLeft() - in.getRight());
        double h = Math.max(0, getHeight() - in.getTop() - in.getBottom());
        if (hasIcons) {
            double iconRow = minimizedHeight();
            if (h - iconRow >= CASCADE_STEP) h -= iconRow;
        }
        return new Rectangle2D(0, 0, w, h);
    }

    private double minimizedHeight() {
        for (MdiWindow w : windows) {
            if (w.isMinimized()) return w.prefHeight(-1);
        }
        return 0;
    }

    @Override
    protected void layoutChildren() {
        settle();
        Insets in = getInsets();
        double left = in.getLeft();
        double top = in.getTop();
        double width = Math.max(0, getWidth() - left - in.getRight());
        double height = Math.max(0, getHeight() - top - in.getBottom());
        clip.setX(left);
        clip.setY(top);
        clip.setWidth(width);
        clip.setHeight(height);

        int slot = 0;
        int perRow = Math.max(1, (int) (width / MINIMIZED_WIDTH));
        for (MdiWindow w : minimizedOrder) {
            double h = w.prefHeight(-1);
            int row = slot / perRow;
            int col = slot % perRow;
            w.resizeRelocate(left + col * MINIMIZED_WIDTH, top + height - (row + 1) * h, MINIMIZED_WIDTH, h);
            slot++;
        }
        for (MdiWindow w : windows) {
            if (w.isMinimized()) continue;
            if (w.isMaximized()) {
                w.resizeRelocate(left, top, width, height);
                continue;
            }
            Rectangle2D b = normalBounds.get(w);
            if (b == null) {
                if (width <= 0) continue;
                b = defaultBounds(openIndex.getOrDefault(w, 0), !minimizedOrder.isEmpty());
                normalBounds.put(w, b);
            }
            w.resizeRelocate(left + b.getMinX(), top + b.getMinY(), b.getWidth(), b.getHeight());
        }
    }

    @Override
    protected double computePrefWidth(double height) {
        return 400;
    }

    @Override
    protected double computePrefHeight(double width) {
        return 300;
    }

    /** Hosts one child. */
    private final class Host implements FrameHost {
        private final MdiWindow w;

        Host(MdiWindow w) {
            this.w = w;
        }

        @Override
        public Rectangle2D bounds() {
            // Null until the first layout, which then gives the window its default place.
            return normalBounds.get(w);
        }

        @Override
        public void setBounds(double x, double y, double width, double height) {
            setNormalBounds(w, new Rectangle2D(x, y, width, height));
        }

        @Override
        public Rectangle2D maximizedBounds() {
            return null; // the layout fills the desktop
        }

        @Override
        public void minimize(WindowFrame frame) {
            w.maximizeOnRestore = w.isMaximized();
            if (w.isMaximized()) w.setMaximizedState(false);
            w.setMinimizedState(true);
            if (desktopMode) w.setVisible(false);
            else minimizedOrder.add(w);
            // Windows activates the next child that isn't minimized.
            List<MdiWindow> order = zOrder();
            for (int i = order.size() - 1; i >= 0; i--) {
                MdiWindow other = order.get(i);
                if (other != w && !other.isMinimized()) {
                    MdiDesktop.this.activate(other);
                    break;
                }
            }
            if (windows.stream().noneMatch(o -> o.isMaximized() && !o.isMinimized())) maximizedMode = false;
            updateMaximized();
            updateActiveAppearance();
            requestLayout();
        }

        @Override
        public void restoreFromMinimized(WindowFrame frame) {
            w.setMinimizedState(false);
            w.setVisible(true);
            minimizedOrder.remove(w);
            if (w.maximizeOnRestore || (maximizedMode && !desktopMode)) {
                w.maximizeOnRestore = false;
                w.setRestoreBounds(normalBounds.get(w));
                w.setMaximizedState(true);
                maximizedMode = !desktopMode;
            }
            MdiDesktop.this.activate(w);
        }

        @Override
        public void close(WindowFrame frame) {
            windows.remove(w);
        }

        @Override
        public void activate(WindowFrame frame) {
            MdiDesktop.this.activate(w);
        }

        @Override
        public String closeShortcut() {
            return "Ctrl+F4";
        }

        @Override
        public boolean captionWhenMaximized() {
            return desktopMode;
        }

        @Override
        public void maximizedChanged(WindowFrame frame) {
            maximizedMode = !desktopMode && w.isMaximized();
            if (!maximizedMode) {
                for (MdiWindow other : windows) {
                    if (other != w && other.isMaximized() && !other.isMinimized()) other.setMaximizedState(false);
                }
            }
            updateMaximized();
            requestLayout();
        }
    }
}
