package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.css.PseudoClass;
import javafx.event.Event;
import javafx.event.EventDispatchChain;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

/**
 * A Windows 98 window: a raised frame around a caption ({@link TitleBar}) and
 * the client area ({@link #contentProperty() content}).
 *
 * <p>It is the root of a top-level window ({@link #decorate(Stage, Node)}),
 * or, as an {@link MdiWindow}, a child window inside an {@link MdiDesktop}.
 * The frame moves (drag the caption), resizes (drag an edge or a corner),
 * maximizes (the maximize button or a double-click on the caption), minimizes
 * and closes, and has a system menu (click the icon, right-click the caption,
 * or Alt+Space; Alt+- for an MDI child).
 *
 * <p>A sizable frame is 4px thick, a fixed-size (dialog) one 3px; set the
 * thickness with {@code -fx-padding}. The <b>?</b> button shows only on a
 * window without minimize and maximize buttons, as on Windows.
 *
 * <p>It holds one node, its content: a node added to {@link #getChildren()}
 * replaces it.
 *
 * <p>Style class {@code window-frame}; pseudo-classes {@code :active},
 * {@code :sizable}, {@code :maximized}, {@code :minimized}.
 */
public class WindowFrame extends Pane {
    private static final PseudoClass ACTIVE = PseudoClass.getPseudoClass("active");
    private static final PseudoClass SIZABLE = PseudoClass.getPseudoClass("sizable");
    private static final PseudoClass MAXIMIZED = PseudoClass.getPseudoClass("maximized");
    private static final PseudoClass MINIMIZED = PseudoClass.getPseudoClass("minimized");

    /** How far from a corner, along an edge, the corner's diagonal resize reaches. */
    private static final double CORNER = 20;
    /** The 1px face line under the caption. */
    private static final double CAPTION_GAP = 1;
    /** How far a keyboard move or size goes per arrow key. */
    private static final double KEY_STEP = 8;

    enum Gesture {
        NONE(Cursor.DEFAULT), MOVE(Cursor.DEFAULT),
        N(Cursor.N_RESIZE), S(Cursor.S_RESIZE), E(Cursor.E_RESIZE), W(Cursor.W_RESIZE),
        NE(Cursor.NE_RESIZE), NW(Cursor.NW_RESIZE), SE(Cursor.SE_RESIZE), SW(Cursor.SW_RESIZE);

        final Cursor cursor;

        Gesture(Cursor cursor) {
            this.cursor = cursor;
        }

        boolean left() { return this == W || this == NW || this == SW; }
        boolean right() { return this == E || this == NE || this == SE; }
        boolean top() { return this == N || this == NE || this == NW; }
        boolean bottom() { return this == S || this == SE || this == SW; }
    }

    final TitleBar titleBar = new TitleBar(this);
    private final Rectangle contentClip = new Rectangle();

    private final StringProperty title = new SimpleStringProperty(this, "title", "");
    private final ObjectProperty<Node> icon = new SimpleObjectProperty<>(this, "icon");
    private final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");
    private final ContentChild contentChild = new ContentChild(this, content, titleBar);
    private final BooleanProperty active = new SimpleBooleanProperty(this, "active", true);
    private final BooleanProperty sizable = new SimpleBooleanProperty(this, "sizable", true);
    private final BooleanProperty minimizable = new SimpleBooleanProperty(this, "minimizable", true);
    private final BooleanProperty maximizable = new SimpleBooleanProperty(this, "maximizable", true);
    private final BooleanProperty closable = new SimpleBooleanProperty(this, "closable", true);
    private final BooleanProperty helpButton = new SimpleBooleanProperty(this, "helpButton", false);
    private final ReadOnlyBooleanWrapper maximized = new ReadOnlyBooleanWrapper(this, "maximized", false);
    private final ReadOnlyBooleanWrapper minimized = new ReadOnlyBooleanWrapper(this, "minimized", false);
    private final ObjectProperty<EventHandler<FrameEvent>> onCloseRequest = new SimpleObjectProperty<>(this, "onCloseRequest") {
        @Override
        protected void invalidated() {
            setEventHandler(FrameEvent.CLOSE_REQUEST, get());
        }
    };
    private final ObjectProperty<EventHandler<FrameEvent>> onHelp = new SimpleObjectProperty<>(this, "onHelp") {
        @Override
        protected void invalidated() {
            setEventHandler(FrameEvent.HELP, get());
        }
    };
    /** The next event dispatched to this frame is its own FrameEvent, which its parents don't see. */
    private boolean firingFrameEvent;
    private int askingToClose;

    FrameHost host;
    private Rectangle2D restoreBounds;

    private Gesture gesture = Gesture.NONE;
    private double pressScreenX, pressScreenY;
    private Rectangle2D pressBounds;

    /** Ends the system menu's Move or Size and gives the keyboard back; null when none is on. */
    private Runnable endKeyboardGesture;

    private ContextMenu systemMenu;

    public WindowFrame() {
        this("", null);
    }

    public WindowFrame(String title, Node content) {
        getStyleClass().add("window-frame");
        setTitle(title);

        titleBar.title.textProperty().bind(this.title);
        icon.addListener((obs, old, now) -> titleBar.setIcon(now));
        this.content.addListener((obs, old, now) -> {
            // (Another frame may have the old one by now.)
            if (old != null && old.getClip() == contentClip) old.setClip(null);
            if (now != null) now.setClip(contentClip);
        });
        setContent(content);

        // The scene's key filter must not outlive the window (or its scene) in it.
        sceneProperty().addListener((obs, old, now) -> endKeyboardGesture());

        active.addListener((obs, old, now) -> updateState());
        sizable.addListener((obs, old, now) -> updateState());
        minimizable.addListener((obs, old, now) -> updateState());
        maximizable.addListener((obs, old, now) -> updateState());
        closable.addListener((obs, old, now) -> updateState());
        helpButton.addListener((obs, old, now) -> updateState());
        maximized.addListener((obs, old, now) -> updateState());
        minimized.addListener((obs, old, now) -> updateState());
        updateState();

        titleBar.closeButton.setOnAction(e -> close());
        titleBar.helpButton.setOnAction(e -> fireFrameEvent(FrameEvent.HELP));
        titleBar.minButton.setOnAction(e -> {
            if (isMinimized()) restore();
            else minimize();
        });
        titleBar.maxButton.setOnAction(e -> {
            if (isMinimized()) {
                restore();
                if (!isMaximized()) maximize();
            } else {
                toggleMaximized();
            }
        });

        addEventFilter(MouseEvent.MOUSE_PRESSED, e -> activateInHost());
        // A filter: children near the edges (the Explorer's tree and list)
        // consume MOUSE_MOVED, and a handler then never saw the mouse leave
        // the border, so the resize cursor stayed.
        addEventFilter(MouseEvent.MOUSE_MOVED, e -> updateCursor(hitTest(e.getX(), e.getY())));
        addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            if (gesture == Gesture.NONE) setCursor(null);
        });
        addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            Gesture edge = hitTest(e.getX(), e.getY());
            if (e.getButton() == MouseButton.PRIMARY && edge != Gesture.NONE) {
                beginGesture(edge, e);
                e.consume();
            }
        });
        // Filters, so a drag that began on the caption or the edge keeps going
        // whichever child is under the mouse.
        addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            if (gesture != Gesture.NONE) {
                drag(e.getScreenX(), e.getScreenY());
                e.consume();
            }
        });
        addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            if (gesture != Gesture.NONE && e.getButton() == MouseButton.PRIMARY) {
                // The release can come further than the last drag event (X11).
                drag(e.getScreenX(), e.getScreenY());
                gesture = Gesture.NONE;
                setCursor(null);
            }
        });
    }

    // ---- Top-level windows ----

    /**
     * Makes {@code stage} a Windows 98 window: a {@link StageStyle#TRANSPARENT}
     * stage (so no native title bar, rounded corners or shadow; Windows 98
     * had none) whose scene's root is a new frame around {@code content}.
     * Call before the stage is shown.
     *
     * <p>The frame takes the stage's title, closes it (after its own and the
     * stage's close request handlers), minimizes it to the dock or task bar,
     * maximizes it to the screen's work area, and is active while the stage
     * has the focus. Alt+Space opens the system menu, Alt+F4 closes. When the
     * system asks the stage to close, the frame's close request handlers run
     * too, before the stage's.
     *
     * <p>The frame follows the stage's {@code resizable} (a stage that isn't has
     * a dialog frame and can't be maximized by the user), {@code maximized} and
     * minimum and maximum size. The other way, the maximize button doesn't set
     * the stage's {@code maximized}: use {@link #maximizedProperty()}.
     *
     * <p>Decorating a stage again puts a new frame in place of the old one.
     */
    public static WindowFrame decorate(Stage stage, Node content) {
        return decorate(stage, content, StageStyle.TRANSPARENT);
    }

    /**
     * Like {@link #decorate(Stage, Node)}, with the stage style:
     * {@link StageStyle#TRANSPARENT} (the default) or
     * {@link StageStyle#UNDECORATED}, which keeps the shadow some systems
     * (macOS) draw around undecorated windows.
     */
    public static WindowFrame decorate(Stage stage, Node content, StageStyle style) {
        WindowFrame frame = new WindowFrame(stage.getTitle() == null ? "" : stage.getTitle(), content);
        attach(stage, frame, style);
        return frame;
    }

    /**
     * Gives a JavaFX {@link Dialog} (an Alert, a TextInputDialog...) a Windows
     * 98 frame, as {@link #decorate(Stage, Node)} gives a stage: a fixed-size
     * frame (sizable if the dialog is resizable) with no minimize or maximize
     * button. Call before the dialog is shown; it can be shown again later.
     *
     * <p>The dialog puts its pane back as its scene's root each time it
     * shows, so the frame wraps the pane while the dialog is showing and lets
     * it go when it hides. The close button and Alt+F4 close the dialog as
     * its native close button does (with the cancel button's result).
     *
     * <p>As there, the stage is {@link StageStyle#TRANSPARENT}, with no
     * shadow; see {@link #decorate(Dialog, StageStyle)} to keep it.
     *
     * <p>A dialog that has a frame already keeps it, and it is returned.
     */
    public static WindowFrame decorate(Dialog<?> dialog) {
        return decorate(dialog, StageStyle.TRANSPARENT);
    }

    /**
     * Like {@link #decorate(Dialog)}, with the stage style:
     * {@link StageStyle#TRANSPARENT} (the default, no shadow) or
     * {@link StageStyle#UNDECORATED}.
     */
    public static WindowFrame decorate(Dialog<?> dialog, StageStyle style) {
        Scene scene = dialog.getDialogPane().getScene();
        if (scene == null || !(scene.getWindow() instanceof Stage stage)) {
            throw new IllegalStateException("The dialog has no stage of its own");
        }
        StageHost existing = StageHost.of(stage);
        if (existing != null) return existing.frame();
        if (stage.isShowing()) {
            throw new IllegalStateException("Decorate the dialog before it is shown");
        }
        WindowFrame frame = new WindowFrame("", null);
        frame.setMinimizable(false);
        frame.setMaximizable(false);
        frame.setSizable(stage.isResizable());
        Parent pane = scene.getRoot();
        attach(stage, frame, style);
        scene.setRoot(pane);

        stage.addEventHandler(WindowEvent.WINDOW_SHOWING, e -> {
            Parent root = scene.getRoot();
            if (root == frame) return;
            scene.setRoot(frame);
            frame.setContent(root);
            frame.setSizable(stage.isResizable());
            stage.sizeToScene();
        });
        stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, e -> {
            if (scene.getRoot() != frame || !(frame.getContent() instanceof Parent root)) return;
            frame.setContent(null);
            scene.setRoot(root);
        });
        return frame;
    }

    /** Like {@link #decorate(Stage, Node)}, with a frame you made (for example a styled subclass). */
    public static void attach(Stage stage, WindowFrame frame) {
        attach(stage, frame, StageStyle.TRANSPARENT);
    }

    private static void attach(Stage stage, WindowFrame frame, StageStyle style) {
        if (style != StageStyle.UNDECORATED && style != StageStyle.TRANSPARENT) {
            throw new IllegalArgumentException("A frame needs an UNDECORATED or TRANSPARENT stage, not " + style);
        }
        if (!stage.isShowing() && stage.getStyle() != style) stage.initStyle(style);
        Scene scene = stage.getScene();
        if (scene == null) stage.setScene(new Scene(frame));
        else scene.setRoot(frame);
        StageHost.install(stage, frame);
    }

    // ---- Properties ----

    public final StringProperty titleProperty() { return title; }
    public final String getTitle() { return title.get(); }
    public final void setTitle(String value) { title.set(value); }

    /** A 16x16 icon at the left of the caption; clicking it opens the system menu. Dialogs have none. */
    public final ObjectProperty<Node> iconProperty() { return icon; }
    public final Node getIcon() { return icon.get(); }
    public final void setIcon(Node value) { icon.set(value); }

    /** The client area. */
    public final ObjectProperty<Node> contentProperty() {
        contentChild.settle();
        return content;
    }
    public final Node getContent() { return contentProperty().get(); }
    public final void setContent(Node value) { content.set(value); }

    /** Drawn with the active caption colours. Hosts keep it in step with the focus. */
    public final BooleanProperty activeProperty() { return active; }
    public final boolean isActive() { return active.get(); }
    public final void setActive(boolean value) { active.set(value); }

    /** A sizing frame (4px, edges and corners drag) rather than a fixed dialog frame (3px). */
    public final BooleanProperty sizableProperty() { return sizable; }
    public final boolean isSizable() { return sizable.get(); }
    public final void setSizable(boolean value) { sizable.set(value); }

    /** Has a minimize button (shown with the maximize button, greyed when only the other is allowed). */
    public final BooleanProperty minimizableProperty() { return minimizable; }
    public final boolean isMinimizable() { return minimizable.get(); }
    public final void setMinimizable(boolean value) { minimizable.set(value); }

    public final BooleanProperty maximizableProperty() { return maximizable; }
    public final boolean isMaximizable() { return maximizable.get(); }
    public final void setMaximizable(boolean value) { maximizable.set(value); }

    /** When false the close button and the Close command are greyed. */
    public final BooleanProperty closableProperty() { return closable; }
    public final boolean isClosable() { return closable.get(); }
    public final void setClosable(boolean value) { closable.set(value); }

    /**
     * Shows the <b>?</b> button; see {@link #onHelpProperty()}. As on Windows it
     * shows only when the window has no minimize or maximize button.
     */
    public final BooleanProperty helpButtonProperty() { return helpButton; }
    public final boolean isHelpButton() { return helpButton.get(); }
    public final void setHelpButton(boolean value) { helpButton.set(value); }

    public final ReadOnlyBooleanProperty maximizedProperty() { return maximized.getReadOnlyProperty(); }
    public final boolean isMaximized() { return maximized.get(); }

    public final ReadOnlyBooleanProperty minimizedProperty() { return minimized.getReadOnlyProperty(); }
    public final boolean isMinimized() { return minimized.get(); }

    /**
     * Called when the user asks to close the window, after the handlers added
     * for {@link FrameEvent#CLOSE_REQUEST}; consume the event to keep it open.
     */
    public final ObjectProperty<EventHandler<FrameEvent>> onCloseRequestProperty() { return onCloseRequest; }
    public final EventHandler<FrameEvent> getOnCloseRequest() { return onCloseRequest.get(); }
    public final void setOnCloseRequest(EventHandler<FrameEvent> value) { onCloseRequest.set(value); }

    /** Called when the user clicks the <b>?</b> button. */
    public final ObjectProperty<EventHandler<FrameEvent>> onHelpProperty() { return onHelp; }
    public final EventHandler<FrameEvent> getOnHelp() { return onHelp.get(); }
    public final void setOnHelp(EventHandler<FrameEvent> value) { onHelp.set(value); }

    /** The caption button, for tests and for apps that add tooltips. */
    public CaptionButton getCaptionButton(CaptionButton.Kind kind) {
        return switch (kind) {
            case MINIMIZE -> titleBar.minButton;
            case MAXIMIZE, RESTORE -> titleBar.maxButton;
            case CLOSE -> titleBar.closeButton;
            case HELP -> titleBar.helpButton;
        };
    }

    // ---- Commands ----

    /** Asks to close the window: the close request handler may veto it. */
    public void close() {
        if (host == null) requestClose();
        else if (requestClose()) host.close(this);
    }

    /** Runs the close request handlers. Whether the window may close. */
    boolean requestClose() {
        if (!isClosable()) return false;
        askingToClose++;
        try {
            return !fireFrameEvent(FrameEvent.CLOSE_REQUEST).isConsumed();
        } finally {
            askingToClose--;
        }
    }

    /** Whether a close request handler is running now (it may be showing a dialog). */
    boolean isAskingToClose() {
        return askingToClose > 0;
    }

    /** Whether the user can maximize the window. */
    boolean canMaximize() {
        return isMaximizable() && (host == null || host.canMaximize());
    }

    public void maximize() {
        if (isMaximized() || host == null) return;
        endKeyboardGesture();
        if (isMinimized()) {
            host.restoreFromMinimized(this);
        }
        restoreBounds = host.bounds();
        maximized.set(true);
        Rectangle2D max = host.maximizedBounds();
        if (max != null) host.setBounds(max.getMinX(), max.getMinY(), max.getWidth(), max.getHeight());
        host.maximizedChanged(this);
    }

    /** Restores a minimized window, or else a maximized one, to its previous size. */
    public void restore() {
        if (host == null) return;
        if (isMinimized()) {
            host.restoreFromMinimized(this);
            return;
        }
        if (!isMaximized()) return;
        maximized.set(false);
        host.beforeRestore();
        if (restoreBounds != null) {
            host.setBounds(restoreBounds.getMinX(), restoreBounds.getMinY(),
                    restoreBounds.getWidth(), restoreBounds.getHeight());
        }
        host.maximizedChanged(this);
    }

    public void toggleMaximized() {
        if (isMaximized()) restore();
        else maximize();
    }

    public void minimize() {
        if (host == null || isMinimized()) return;
        endKeyboardGesture();
        host.minimize(this);
    }

    /** The bounds the window goes back to when restored from maximized. */
    Rectangle2D restoreBounds() {
        return restoreBounds;
    }

    void setRestoreBounds(Rectangle2D bounds) {
        restoreBounds = bounds;
    }

    void setMaximizedState(boolean value) {
        maximized.set(value);
    }

    void setMinimizedState(boolean value) {
        minimized.set(value);
    }

    void setHost(FrameHost host) {
        endKeyboardGesture();
        this.host = host;
        updateState();
    }

    void activateInHost() {
        if (host != null) host.activate(this);
    }

    private FrameEvent fireFrameEvent(EventType<FrameEvent> type) {
        FrameEvent event = new FrameEvent(this, type);
        firingFrameEvent = true;
        try {
            Event.fireEvent(this, event);
        } finally {
            firingFrameEvent = false;
        }
        return event;
    }

    @Override
    public EventDispatchChain buildEventDispatchChain(EventDispatchChain tail) {
        if (!firingFrameEvent) return super.buildEventDispatchChain(tail);
        // Only this frame's own filters and handlers: an MDI child's request
        // must not look like one of the frame around its desktop. (Reset
        // here: the handlers may cause other events, which take the usual way.)
        firingFrameEvent = false;
        return tail.prepend(getEventDispatcher());
    }

    // ---- System menu ----

    /** Opens the system menu under the caption's left end (as Alt+Space does). */
    public void showSystemMenu() {
        var b = titleBar.localToScreen(titleBar.getLayoutBounds());
        if (b == null) return;
        showSystemMenu(b.getMinX(), b.getMaxY());
    }

    void showSystemMenu(double screenX, double screenY) {
        if (systemMenu != null && systemMenu.isShowing()) {
            systemMenu.hide();
            return;
        }
        systemMenu = buildSystemMenu();
        systemMenu.show(this, screenX, screenY);
    }

    ContextMenu buildSystemMenu() {
        boolean max = isMaximized();
        boolean min = isMinimized();
        boolean boxes = isMinimizable() || isMaximizable();

        MenuItem restore = item("_Restore", CaptionButton.Kind.RESTORE, max || min, this::restore);
        MenuItem move = item("_Move", null, !max, () -> beginKeyboardGesture(Gesture.MOVE));
        MenuItem size = item("_Size", null, isSizable() && !max && !min, () -> beginKeyboardGesture(Gesture.SE));
        MenuItem minimize = item("Mi_nimize", CaptionButton.Kind.MINIMIZE, isMinimizable() && !min, this::minimize);
        MenuItem maximize = item("Ma_ximize", CaptionButton.Kind.MAXIMIZE, canMaximize() && !max, this::maximize);
        MenuItem close = item("_Close", CaptionButton.Kind.CLOSE, isClosable(), this::close);
        close.getStyleClass().add("default-item");
        String shortcut = host == null ? "Alt+F4" : host.closeShortcut();
        close.setAccelerator(KeyCombination.valueOf(shortcut));

        ContextMenu menu = new ContextMenu();
        menu.getStyleClass().add("system-menu");
        if (boxes) {
            menu.getItems().addAll(restore, move, size, minimize, maximize, new SeparatorMenuItem(), close);
        } else {
            menu.getItems().addAll(move, new SeparatorMenuItem(), close);
        }
        return menu;
    }

    private static MenuItem item(String text, CaptionButton.Kind glyph, boolean enabled, Runnable action) {
        MenuItem item = new MenuItem(text);
        item.setMnemonicParsing(true);
        if (glyph != null) item.setGraphic(CaptionButton.menuGlyph(glyph));
        item.setDisable(!enabled);
        item.setOnAction(e -> action.run());
        return item;
    }

    // ---- Moving and sizing ----

    void updateState() {
        boolean boxes = isMinimizable() || isMaximizable();
        titleBar.minButton.setVisible(boxes);
        titleBar.maxButton.setVisible(boxes);
        titleBar.helpButton.setVisible(isHelpButton() && !boxes);
        titleBar.minButton.setDisable(!isMinimizable());
        titleBar.maxButton.setDisable(!canMaximize());
        titleBar.closeButton.setDisable(!isClosable());
        titleBar.minButton.setKind(isMinimized() ? CaptionButton.Kind.RESTORE : CaptionButton.Kind.MINIMIZE);
        titleBar.maxButton.setKind(isMaximized() && !isMinimized() ? CaptionButton.Kind.RESTORE : CaptionButton.Kind.MAXIMIZE);
        titleBar.setActive(isActive());

        pseudoClassStateChanged(ACTIVE, isActive());
        pseudoClassStateChanged(SIZABLE, isSizable());
        pseudoClassStateChanged(MAXIMIZED, isMaximized());
        pseudoClassStateChanged(MINIMIZED, isMinimized());

        boolean caption = !isMaximized() || host == null || host.captionWhenMaximized() || isMinimized();
        titleBar.setVisible(caption);
        titleBar.setManaged(caption);
        Node c = getContent();
        if (c != null) c.setVisible(!isMinimized());
        requestLayout();
    }

    /** Which resize gesture a press at a point (in the frame's coordinates) starts. */
    Gesture hitTest(double x, double y) {
        if (!isSizable() || isMaximized() || isMinimized()) return Gesture.NONE;
        Insets in = getInsets();
        double w = getWidth();
        double h = getHeight();
        boolean l = x < in.getLeft();
        boolean r = x >= w - in.getRight();
        boolean t = y < in.getTop();
        boolean b = y >= h - in.getBottom();
        if (!(l || r || t || b)) return Gesture.NONE;
        boolean nearL = x < CORNER;
        boolean nearR = x >= w - CORNER;
        boolean nearT = y < CORNER;
        boolean nearB = y >= h - CORNER;
        if (nearT && nearL) return Gesture.NW;
        if (nearT && nearR) return Gesture.NE;
        if (nearB && nearL) return Gesture.SW;
        if (nearB && nearR) return Gesture.SE;
        if (t) return Gesture.N;
        if (b) return Gesture.S;
        if (l) return Gesture.W;
        return Gesture.E;
    }

    private void updateCursor(Gesture edge) {
        if (gesture != Gesture.NONE) return;
        setCursor(edge == Gesture.NONE ? null : edge.cursor);
    }

    void beginGesture(Gesture g, MouseEvent e) {
        if (host == null) return;
        if (g == Gesture.MOVE && (isMaximized() || isMinimized())) return;
        gesture = g;
        pressScreenX = e.getScreenX();
        pressScreenY = e.getScreenY();
        pressBounds = host.bounds();
        if (g != Gesture.MOVE) setCursor(g.cursor);
    }

    /** Starts a resize from the bottom-right corner (the status bar's size grip). */
    void beginGripResize(MouseEvent e) {
        beginGesture(Gesture.SE, e);
    }

    void drag(double screenX, double screenY) {
        if (gesture == Gesture.NONE || pressBounds == null) return;
        moveOrSize(gesture, screenX - pressScreenX, screenY - pressScreenY);
    }

    void endGesture() {
        gesture = Gesture.NONE;
        setCursor(null);
    }

    private void moveOrSize(Gesture g, double dx, double dy) {
        double x = pressBounds.getMinX();
        double y = pressBounds.getMinY();
        double w = pressBounds.getWidth();
        double h = pressBounds.getHeight();
        if (g == Gesture.MOVE) {
            host.setBounds(Math.round(x + dx), Math.round(y + dy), w, h);
            return;
        }
        double minW = Math.max(minWidth(-1), host.minSize().getWidth());
        double minH = Math.max(minHeight(-1), host.minSize().getHeight());
        double maxW = Math.max(minW, host.maxSize().getWidth());
        double maxH = Math.max(minH, host.maxSize().getHeight());
        if (g.right()) w = Math.clamp(w + dx, minW, maxW);
        if (g.bottom()) h = Math.clamp(h + dy, minH, maxH);
        if (g.left()) {
            double nw = Math.clamp(w - dx, minW, maxW);
            x += w - nw;
            w = nw;
        }
        if (g.top()) {
            double nh = Math.clamp(h - dy, minH, maxH);
            y += h - nh;
            h = nh;
        }
        host.setBounds(Math.round(x), Math.round(y), Math.round(w), Math.round(h));
    }

    /**
     * The system menu's Move and Size: the arrow keys move the window (or its
     * bottom-right corner), Enter keeps the change, Esc undoes it. It also ends,
     * keeping the change, when the window closes, minimizes or maximizes.
     */
    private void beginKeyboardGesture(Gesture g) {
        Scene scene = getScene();
        if (scene == null || scene.getWindow() == null || host == null) return;
        endKeyboardGesture();
        Rectangle2D start = host.bounds();
        if (start == null) return;
        pressBounds = start;
        double[] delta = new double[2];
        EventHandler<KeyEvent> filter = new EventHandler<>() {
            @Override
            public void handle(KeyEvent e) {
                if (e.getEventType() != KeyEvent.KEY_PRESSED) {
                    e.consume();
                    return;
                }
                KeyCode code = e.getCode();
                switch (code) {
                    case LEFT -> delta[0] -= KEY_STEP;
                    case RIGHT -> delta[0] += KEY_STEP;
                    case UP -> delta[1] -= KEY_STEP;
                    case DOWN -> delta[1] += KEY_STEP;
                    case ENTER, ESCAPE -> {
                        if (code == KeyCode.ESCAPE) {
                            host.setBounds(start.getMinX(), start.getMinY(), start.getWidth(), start.getHeight());
                        }
                        endKeyboardGesture();
                    }
                    default -> { }
                }
                if (code.isArrowKey()) moveOrSize(g, delta[0], delta[1]);
                e.consume();
            }
        };
        setCursor(g == Gesture.MOVE ? Cursor.MOVE : Cursor.SE_RESIZE);
        scene.addEventFilter(KeyEvent.ANY, filter);
        Window window = scene.getWindow();
        EventHandler<WindowEvent> onHidden = e -> endKeyboardGesture();
        window.addEventHandler(WindowEvent.WINDOW_HIDDEN, onHidden);
        endKeyboardGesture = () -> {
            scene.removeEventFilter(KeyEvent.ANY, filter);
            window.removeEventHandler(WindowEvent.WINDOW_HIDDEN, onHidden);
            setCursor(null);
        };
    }

    private void endKeyboardGesture() {
        Runnable end = endKeyboardGesture;
        endKeyboardGesture = null;
        if (end != null) end.run();
    }

    // ---- Layout ----

    /** Horizontal when the content's height depends on its width (it has wrapped text). */
    @Override
    public Orientation getContentBias() {
        Node c = getContent();
        return c != null && c.getContentBias() == Orientation.HORIZONTAL ? Orientation.HORIZONTAL : null;
    }

    @Override
    protected void layoutChildren() {
        Insets in = getInsets();
        double x = in.getLeft();
        double y = in.getTop();
        double w = getWidth() - in.getLeft() - in.getRight();
        double h = getHeight() - in.getTop() - in.getBottom();
        if (titleBar.isManaged()) {
            titleBar.resizeRelocate(x, y, w, TitleBar.HEIGHT);
            y += TitleBar.HEIGHT + CAPTION_GAP;
            h -= TitleBar.HEIGHT + CAPTION_GAP;
        }
        Node c = getContent();
        if (c != null) {
            double ch = Math.max(0, h);
            c.resizeRelocate(x, y, Math.max(0, w), ch);
            contentClip.setX(0);
            contentClip.setY(0);
            contentClip.setWidth(Math.max(0, w));
            contentClip.setHeight(ch);
        }
    }

    private double captionHeight() {
        return titleBar.isManaged() ? TitleBar.HEIGHT + CAPTION_GAP : 0;
    }

    @Override
    protected double computePrefWidth(double height) {
        Insets in = getInsets();
        Node c = getContent();
        double cw = c == null || isMinimized() ? 0 : c.prefWidth(-1);
        double tw = titleBar.isManaged() ? titleBar.prefWidth(-1) : 0;
        if (isMinimized()) return MdiDesktop.MINIMIZED_WIDTH;
        return in.getLeft() + Math.max(cw, tw) + in.getRight();
    }

    @Override
    protected double computePrefHeight(double width) {
        Insets in = getInsets();
        Node c = getContent();
        if (isMinimized()) return in.getTop() + TitleBar.HEIGHT + in.getBottom();
        // The content is asked at the width it will get, so wrapped text counts all its lines.
        double w = width < 0 ? prefWidth(-1) : width;
        double ch = c == null ? 0 : c.prefHeight(Math.max(0, w - in.getLeft() - in.getRight()));
        return in.getTop() + captionHeight() + ch + in.getBottom();
    }

    /** Small, as on Windows: the content is clipped rather than kept at its minimum. */
    @Override
    protected double computeMinWidth(double height) {
        Insets in = getInsets();
        return in.getLeft() + (titleBar.isManaged() ? titleBar.minWidth(-1) : 0) + in.getRight();
    }

    @Override
    protected double computeMinHeight(double width) {
        Insets in = getInsets();
        return in.getTop() + captionHeight() + in.getBottom();
    }
}
