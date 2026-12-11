package pl.marcinchwedczuk.fx98.gui.samples;

import pl.marcinchwedczuk.fx98.gui.samples.buttons.ButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.CheckBoxSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.HyperlinkSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.MenuButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.RadioButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.SplitMenuButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.ToggleButtonSample;

import java.util.List;

/**
 * Which samples belong to which group, in display order.
 */
public final class ComponentCatalog {
    private ComponentCatalog() { }

    public static List<ComponentSample> samplesOf(ComponentGroup group) {
        return switch (group) {
            case BUTTONS -> List.of(
                    new ButtonSample(),
                    new ToggleButtonSample(),
                    new RadioButtonSample(),
                    new CheckBoxSample(),
                    new HyperlinkSample(),
                    new MenuButtonSample(),
                    new SplitMenuButtonSample());
            // Not implemented yet. No default branch, so a new group must be listed here.
            case TEXT_INPUT, CHOOSERS_AND_PICKERS, VALUE_AND_PROGRESS, LISTS_TREES_AND_TABLES,
                 MENUS, CONTAINERS_AND_SCROLLING, LABELS_AND_DECORATION, DIALOGS, CHARTS, WEB -> List.of();
        };
    }
}
