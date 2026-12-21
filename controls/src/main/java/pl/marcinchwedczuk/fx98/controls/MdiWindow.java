package pl.marcinchwedczuk.fx98.controls;

import javafx.geometry.Rectangle2D;
import javafx.scene.Node;

/**
 * A child window of an {@link MdiDesktop}: a {@link WindowFrame} clipped to
 * the desktop. Maximized, it fills the desktop and its caption merges into the
 * application's: its icon and buttons go to the {@link MdiMenuBar}, its title
 * into {@link MdiDesktop#titleWithMaximizedWindow}. Minimized, it is a short
 * caption at the bottom of the desktop.
 *
 * <p>Style classes {@code window-frame}, {@code mdi-window}.
 */
public class MdiWindow extends WindowFrame {
    MdiDesktop desktop;
    Rectangle2D requestedBounds;
    /** Whether it was maximized when minimized, so it comes back maximized. */
    boolean maximizeOnRestore;
    Node lastFocused;

    public MdiWindow() {
        this("", null);
    }

    public MdiWindow(String title, Node content) {
        super(title, content);
        getStyleClass().add("mdi-window");
    }

    /** The desktop it is on, or null. */
    public MdiDesktop getDesktop() {
        return desktop;
    }

    /**
     * Moves and sizes the window, in the desktop's coordinates (inside its
     * edge). Before it is added to a desktop, sets where it opens; otherwise it
     * opens where Windows would put it (cascaded).
     */
    public void setBounds(double x, double y, double width, double height) {
        Rectangle2D b = new Rectangle2D(x, y, width, height);
        if (desktop == null) requestedBounds = b;
        else desktop.setNormalBounds(this, b);
    }
}
