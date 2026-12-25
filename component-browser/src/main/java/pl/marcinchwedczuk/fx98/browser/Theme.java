package pl.marcinchwedczuk.fx98.browser;

import javafx.application.Application;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

import java.util.prefs.Preferences;

/**
 * The browser's theme: fx98 or Modena (the JavaFX default), for comparing.
 *
 * <p>The choice is remembered between runs. The {@code fx98.theme} system
 * property ({@code fx98} or {@code modena}) overrides it and turns
 * remembering off, so tests never change the user's choice.
 */
public enum Theme {
    FX98("fx98"),
    MODENA("Modena");

    private static final String PROPERTY = "fx98.theme";
    private static final String PREFERENCE = "theme";

    private static Theme current;

    private final String displayName;

    Theme(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public Theme other() {
        return this == FX98 ? MODENA : FX98;
    }

    /** The theme to start with: the system property, else the remembered choice, else fx98. */
    public static Theme initial() {
        String forced = System.getProperty(PROPERTY);
        return parse(forced != null ? forced : preferences().get(PREFERENCE, FX98.name()));
    }

    /** The theme in use. */
    public static Theme current() {
        if (current == null) {
            String stylesheet = Application.getUserAgentStylesheet();
            current = stylesheet != null && stylesheet.equals(Fx98Theme.stylesheet()) ? FX98 : MODENA;
        }
        return current;
    }

    /** Applies this theme to the whole application. Call on the JavaFX thread. */
    public void apply() {
        if (this == FX98) {
            Fx98Theme.install();
        } else {
            Application.setUserAgentStylesheet(Application.STYLESHEET_MODENA);
        }
        current = this;
        if (System.getProperty(PROPERTY) == null) {
            preferences().put(PREFERENCE, name());
        }
    }

    private static Theme parse(String name) {
        for (Theme theme : values()) {
            if (theme.name().equalsIgnoreCase(name)) {
                return theme;
            }
        }
        if (System.getProperty(PROPERTY) != null) {
            throw new IllegalArgumentException("Unknown theme in -D" + PROPERTY + ": " + name);
        }
        return FX98;
    }

    private static Preferences preferences() {
        return Preferences.userNodeForPackage(Theme.class);
    }
}
