package pl.marcinchwedczuk.fx98.gui.samples;

import pl.marcinchwedczuk.fx98.gui.samples.buttons.ButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.CheckBoxSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.HyperlinkSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.MenuButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.RadioButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.SplitMenuButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.buttons.ToggleButtonSample;
import pl.marcinchwedczuk.fx98.gui.samples.choosers.ChoiceBoxSample;
import pl.marcinchwedczuk.fx98.gui.samples.choosers.ColorPickerSample;
import pl.marcinchwedczuk.fx98.gui.samples.choosers.ComboBoxSample;
import pl.marcinchwedczuk.fx98.gui.samples.choosers.DatePickerSample;
import pl.marcinchwedczuk.fx98.gui.samples.choosers.SpinnerSample;
import pl.marcinchwedczuk.fx98.gui.samples.containers.AccordionSample;
import pl.marcinchwedczuk.fx98.gui.samples.containers.PaginationSample;
import pl.marcinchwedczuk.fx98.gui.samples.containers.ScrollBarSample;
import pl.marcinchwedczuk.fx98.gui.samples.containers.ScrollPaneSample;
import pl.marcinchwedczuk.fx98.gui.samples.containers.SplitPaneSample;
import pl.marcinchwedczuk.fx98.gui.samples.containers.TabPaneSample;
import pl.marcinchwedczuk.fx98.gui.samples.containers.TitledPaneSample;
import pl.marcinchwedczuk.fx98.gui.samples.containers.ToolBarSample;
import pl.marcinchwedczuk.fx98.gui.samples.lists.ListViewSample;
import pl.marcinchwedczuk.fx98.gui.samples.lists.TableViewSample;
import pl.marcinchwedczuk.fx98.gui.samples.lists.TreeTableViewSample;
import pl.marcinchwedczuk.fx98.gui.samples.lists.TreeViewSample;
import pl.marcinchwedczuk.fx98.gui.samples.menus.CheckMenuItemSample;
import pl.marcinchwedczuk.fx98.gui.samples.menus.ContextMenuSample;
import pl.marcinchwedczuk.fx98.gui.samples.menus.CustomMenuItemSample;
import pl.marcinchwedczuk.fx98.gui.samples.menus.MenuBarSample;
import pl.marcinchwedczuk.fx98.gui.samples.menus.MenuItemSample;
import pl.marcinchwedczuk.fx98.gui.samples.menus.MenuSample;
import pl.marcinchwedczuk.fx98.gui.samples.menus.RadioMenuItemSample;
import pl.marcinchwedczuk.fx98.gui.samples.menus.SeparatorMenuItemSample;
import pl.marcinchwedczuk.fx98.gui.samples.textinput.PasswordFieldSample;
import pl.marcinchwedczuk.fx98.gui.samples.textinput.TextAreaSample;
import pl.marcinchwedczuk.fx98.gui.samples.textinput.TextFieldSample;
import pl.marcinchwedczuk.fx98.gui.samples.values.ProgressBarSample;
import pl.marcinchwedczuk.fx98.gui.samples.values.ProgressIndicatorSample;
import pl.marcinchwedczuk.fx98.gui.samples.values.SliderSample;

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
            case TEXT_INPUT -> List.of(
                    new TextFieldSample(),
                    new PasswordFieldSample(),
                    new TextAreaSample());
            case CHOOSERS_AND_PICKERS -> List.of(
                    new ChoiceBoxSample(),
                    new ComboBoxSample(),
                    new SpinnerSample(),
                    new ColorPickerSample(),
                    new DatePickerSample());
            case VALUE_AND_PROGRESS -> List.of(
                    new SliderSample(),
                    new ProgressBarSample(),
                    new ProgressIndicatorSample());
            case LISTS_TREES_AND_TABLES -> List.of(
                    new ListViewSample(),
                    new TreeViewSample(),
                    new TableViewSample(),
                    new TreeTableViewSample());
            case MENUS -> List.of(
                    new MenuBarSample(),
                    new ContextMenuSample(),
                    new MenuSample(),
                    new MenuItemSample(),
                    new CheckMenuItemSample(),
                    new RadioMenuItemSample(),
                    new CustomMenuItemSample(),
                    new SeparatorMenuItemSample());
            case CONTAINERS_AND_SCROLLING -> List.of(
                    new TabPaneSample(),
                    new TitledPaneSample(),
                    new AccordionSample(),
                    new SplitPaneSample(),
                    new ScrollPaneSample(),
                    new ScrollBarSample(),
                    new ToolBarSample(),
                    new PaginationSample());
            // Not implemented yet. No default branch, so a new group must be listed here.
            case LABELS_AND_DECORATION, DIALOGS, CHARTS, WEB -> List.of();
        };
    }
}
