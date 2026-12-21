package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.TabPane;
import javafx.scene.control.skin.TabPaneSkin;

/**
 * A TabPane skin whose tabs can overlap, as Windows property sheet tabs do.
 *
 * <p>Windows draws the selected tab 2px wider on each side, over both of its
 * neighbours (comctl32 tab.c, SELECTED_TAB_OFFSET). The stylesheet draws
 * each tab's edge 2px to the left of its own box (and the selected one
 * further out), which the default skin cuts off: it clips every tab to its
 * own bounds. This skin removes those clips and draws the selected tab over
 * the others.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98TabPaneSkin extends TabPaneSkin {
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");

    // TabPaneSkin gives the tab headers view order 1, and the one being
    // dragged 0 while it is dragged. The selected tab goes in between.
    private static final double UNSELECTED_VIEW_ORDER = 1;
    private static final double SELECTED_VIEW_ORDER = 0.5;

    public Fx98TabPaneSkin(TabPane control) {
        super(control);
        registerChangeListener(control.getSelectionModel().selectedItemProperty(), e -> control.requestLayout());
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
        super.layoutChildren(x, y, w, h);
        for (Node area : getChildren()) {
            if (area.getStyleClass().contains("tab-header-area") && area instanceof Parent areaParent) {
                for (Node headers : areaParent.getChildrenUnmodifiable()) {
                    if (headers.getStyleClass().contains("headers-region") && headers instanceof Parent headersParent) {
                        headersParent.getChildrenUnmodifiable().forEach(Fx98TabPaneSkin::unclip);
                    }
                }
            }
        }
    }

    private static void unclip(Node tab) {
        tab.setClip(null);
        boolean selected = tab.getPseudoClassStates().contains(SELECTED);
        if (selected && tab.getViewOrder() == UNSELECTED_VIEW_ORDER) {
            tab.setViewOrder(SELECTED_VIEW_ORDER);
        } else if (!selected && tab.getViewOrder() == SELECTED_VIEW_ORDER) {
            tab.setViewOrder(UNSELECTED_VIEW_ORDER);
        }
    }
}
