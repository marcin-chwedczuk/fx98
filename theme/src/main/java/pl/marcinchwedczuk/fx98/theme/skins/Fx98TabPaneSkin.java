package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.TabPane;
import javafx.scene.control.skin.TabPaneSkin;
import javafx.scene.shape.Rectangle;

/**
 * A TabPane skin whose tabs can overlap, as Windows property sheet tabs do.
 *
 * <p>Windows draws the selected tab 2px wider on each side, over both of its
 * neighbours (comctl32 tab.c, SELECTED_TAB_OFFSET). The stylesheet draws
 * each tab's edge 2px to the left of its own box (and the selected one
 * further out), which the default skin cuts off: it clips every tab to its
 * own bounds. This skin removes those clips and draws the selected tab over
 * the others. The row of tabs is clipped too (it must not run under the
 * overflow menu button); its clip is widened at both ends, so the first and
 * last tabs' edges show on every side of the pane.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98TabPaneSkin extends TabPaneSkin {
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");

    // TabPaneSkin gives the tab headers view order 1, and the one being
    // dragged 0 while it is dragged. The selected tab goes in between.
    private static final double UNSELECTED_VIEW_ORDER = 1;
    private static final double SELECTED_VIEW_ORDER = 0.5;

    // How far a tab's shape reaches out of its box: the selected tab's 4px.
    private static final double OVERHANG = 4;

    private static final String WIDENED_CLIP = "fx98-widened-clip";
    private static final String KEEPS_ORDER = "fx98-keeps-view-order";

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
                        widenClip(headers);
                        headersParent.getChildrenUnmodifiable().forEach(Fx98TabPaneSkin::unclip);
                    }
                }
            }
        }
    }

    /**
     * Clips the row with a rectangle that follows the skin's own clip (which
     * the skin keeps updating) with {@link #OVERHANG} more at each end.
     */
    private static void widenClip(Node headers) {
        if (headers.getProperties().containsKey(WIDENED_CLIP) || !(headers.getClip() instanceof Rectangle skinClip)) {
            return;
        }
        Rectangle clip = new Rectangle();
        clip.xProperty().bind(skinClip.xProperty().subtract(OVERHANG));
        clip.yProperty().bind(skinClip.yProperty());
        clip.widthProperty().bind(skinClip.widthProperty().add(2 * OVERHANG));
        clip.heightProperty().bind(skinClip.heightProperty());
        headers.setClip(clip);
        headers.getProperties().put(WIDENED_CLIP, clip);
    }

    private static void unclip(Node tab) {
        tab.setClip(null);
        // A click on a tab starts a possible drag: the skin brings the tab
        // forward (view order 0) and, on release, puts it back to 1, laying
        // out only the row of tabs. So each tab restores its own order.
        if (!tab.getProperties().containsKey(KEEPS_ORDER)) {
            tab.getProperties().put(KEEPS_ORDER, Boolean.TRUE);
            tab.viewOrderProperty().addListener((obs, oldOrder, newOrder) -> orderBySelection(tab));
        }
        orderBySelection(tab);
    }

    private static void orderBySelection(Node tab) {
        boolean selected = tab.getPseudoClassStates().contains(SELECTED);
        if (selected && tab.getViewOrder() == UNSELECTED_VIEW_ORDER) {
            tab.setViewOrder(SELECTED_VIEW_ORDER);
        } else if (!selected && tab.getViewOrder() == SELECTED_VIEW_ORDER) {
            tab.setViewOrder(UNSELECTED_VIEW_ORDER);
        }
    }
}
