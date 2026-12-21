package pl.marcinchwedczuk.fx98.theme;

import javafx.application.Application;

import java.net.URL;
import java.util.Objects;

/**
 * The fx98 theme: a JavaFX user agent stylesheet with the classic Windows
 * 2000/Me look. It replaces Modena, the default JavaFX theme.
 *
 * <pre>{@code
 * public void start(Stage stage) {
 *     Fx98Theme.install();
 *     ...
 * }
 * }</pre>
 *
 * <p>Colours are looked-up colours defined on {@code .root} (for example
 * {@code -fx98-button-face}), so an application can change the colour scheme
 * at runtime, e.g. with {@code root.setStyle("-fx98-highlight: #800000;")}.
 */
public final class Fx98Theme {
    private Fx98Theme() { }

    /** The stylesheet's URL, for {@link Application#setUserAgentStylesheet} or a Scene. */
    public static String stylesheet() {
        URL url = Objects.requireNonNull(Fx98Theme.class.getResource("fx98.css"),
                "fx98.css is missing: was the theme built with its Sass step?");
        return url.toExternalForm();
    }

    /**
     * Makes fx98 the theme of the whole application. Call on the JavaFX
     * thread, before creating controls: fx98 gives some controls its own
     * skins (tab panes, choice boxes), and a control that already has a skin
     * keeps it.
     */
    public static void install() {
        Application.setUserAgentStylesheet(stylesheet());
    }

    /** Goes back to the default JavaFX theme (Modena). Call on the JavaFX thread. */
    public static void uninstall() {
        Application.setUserAgentStylesheet(null);
    }
}
