package pl.marcinchwedczuk.fx98.controls;

import javafx.geometry.Dimension2D;
import javafx.geometry.Rectangle2D;

/**
 * What a {@link WindowFrame} lives in: a top-level stage or an MDI desktop.
 * Bounds are in the host's coordinates (screen for a stage, the desktop for an
 * MDI child); a drag works in screen deltas, which are the same in both.
 */
interface FrameHost {
    /**
     * Where the window is. Parts not known yet are NaN (a stage that hasn't been
     * shown); null when the host hasn't placed the window at all.
     */
    Rectangle2D bounds();

    /** Moves and sizes the window; NaN parts get the window's own size and a place chosen by the host. */
    void setBounds(double x, double y, double width, double height);

    /** Where a maximized window goes. */
    Rectangle2D maximizedBounds();

    /** The smallest size the host allows; the window has its own minimum besides. */
    default Dimension2D minSize() {
        return new Dimension2D(0, 0);
    }

    default Dimension2D maxSize() {
        return new Dimension2D(Double.MAX_VALUE, Double.MAX_VALUE);
    }

    /** Whether the user can maximize the window, if the window allows it. */
    default boolean canMaximize() {
        return true;
    }

    /** Ends the host's own maximized state, if it is in one; the window's normal bounds are set next. */
    default void beforeRestore() { }

    void minimize(WindowFrame frame);

    /** Brings a minimized window back (MDI only; a stage comes back by itself). */
    void restoreFromMinimized(WindowFrame frame);

    /** Closes the window; the close request was already accepted. */
    void close(WindowFrame frame);

    void activate(WindowFrame frame);

    /** The close shortcut shown in the system menu: Alt+F4, or Ctrl+F4 in MDI. */
    String closeShortcut();

    /** Whether a maximized window keeps its caption (a stage does; an MDI child merges it into the menu bar). */
    default boolean captionWhenMaximized() {
        return true;
    }

    /** A maximized frame lays itself out (the desktop fills it) instead of moving. */
    default void maximizedChanged(WindowFrame frame) { }
}
