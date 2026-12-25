package pl.marcinchwedczuk.fx98.browser.samples;

import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Categories shown in the component browser tree.
 * Loosely based on Scene Builder's Library sections, with its flat
 * "Controls" section split into smaller, theme-oriented groups.
 */
public enum ComponentGroup {
    BUTTONS("Buttons", FontAwesomeSolid.HAND_POINTER),
    TEXT_INPUT("Text Input", FontAwesomeSolid.I_CURSOR),
    CHOOSERS_AND_PICKERS("Choosers & Pickers", FontAwesomeSolid.CARET_SQUARE_DOWN),
    VALUE_AND_PROGRESS("Value & Progress", FontAwesomeSolid.SLIDERS_H),
    LISTS_TREES_AND_TABLES("Lists, Trees & Tables", FontAwesomeSolid.TABLE),
    MENUS("Menus", FontAwesomeSolid.BARS),
    CONTAINERS_AND_SCROLLING("Containers & Scrolling", FontAwesomeSolid.LAYER_GROUP),
    LABELS_AND_DECORATION("Labels & Decoration", FontAwesomeSolid.TAG),
    DIALOGS("Dialogs", FontAwesomeSolid.WINDOW_MAXIMIZE),
    WINDOWS("Windows & MDI", FontAwesomeSolid.WINDOW_RESTORE),
    CHARTS("Charts", FontAwesomeSolid.CHART_BAR),
    WEB("Web", FontAwesomeSolid.GLOBE);

    private final String displayName;
    private final Ikon icon;

    ComponentGroup(String displayName, Ikon icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String displayName() {
        return displayName;
    }

    public Ikon icon() {
        return icon;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
