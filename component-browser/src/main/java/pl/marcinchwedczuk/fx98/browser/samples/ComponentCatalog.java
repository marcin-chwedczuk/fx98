package pl.marcinchwedczuk.fx98.browser.samples;

import pl.marcinchwedczuk.fx98.browser.samples.buttons.ButtonSample;
import pl.marcinchwedczuk.fx98.browser.samples.buttons.CheckBoxSample;
import pl.marcinchwedczuk.fx98.browser.samples.buttons.HyperlinkSample;
import pl.marcinchwedczuk.fx98.browser.samples.buttons.MenuButtonSample;
import pl.marcinchwedczuk.fx98.browser.samples.buttons.RadioButtonSample;
import pl.marcinchwedczuk.fx98.browser.samples.buttons.SplitMenuButtonSample;
import pl.marcinchwedczuk.fx98.browser.samples.buttons.ToggleButtonSample;
import pl.marcinchwedczuk.fx98.browser.samples.charts.AreaChartSample;
import pl.marcinchwedczuk.fx98.browser.samples.charts.BarChartSample;
import pl.marcinchwedczuk.fx98.browser.samples.charts.BubbleChartSample;
import pl.marcinchwedczuk.fx98.browser.samples.charts.LineChartSample;
import pl.marcinchwedczuk.fx98.browser.samples.charts.PieChartSample;
import pl.marcinchwedczuk.fx98.browser.samples.charts.ScatterChartSample;
import pl.marcinchwedczuk.fx98.browser.samples.charts.StackedAreaChartSample;
import pl.marcinchwedczuk.fx98.browser.samples.charts.StackedBarChartSample;
import pl.marcinchwedczuk.fx98.browser.samples.choosers.ChoiceBoxSample;
import pl.marcinchwedczuk.fx98.browser.samples.choosers.ColorPickerSample;
import pl.marcinchwedczuk.fx98.browser.samples.choosers.ComboBoxSample;
import pl.marcinchwedczuk.fx98.browser.samples.choosers.DatePickerSample;
import pl.marcinchwedczuk.fx98.browser.samples.choosers.SpinnerSample;
import pl.marcinchwedczuk.fx98.browser.samples.containers.AccordionSample;
import pl.marcinchwedczuk.fx98.browser.samples.containers.PaginationSample;
import pl.marcinchwedczuk.fx98.browser.samples.containers.ScrollBarSample;
import pl.marcinchwedczuk.fx98.browser.samples.containers.ScrollPaneSample;
import pl.marcinchwedczuk.fx98.browser.samples.containers.SplitPaneSample;
import pl.marcinchwedczuk.fx98.browser.samples.containers.TabPaneSample;
import pl.marcinchwedczuk.fx98.browser.samples.containers.TitledPaneSample;
import pl.marcinchwedczuk.fx98.browser.samples.containers.ToolBarSample;
import pl.marcinchwedczuk.fx98.browser.samples.dialogs.AlertSample;
import pl.marcinchwedczuk.fx98.browser.samples.dialogs.ButtonBarSample;
import pl.marcinchwedczuk.fx98.browser.samples.dialogs.ChoiceDialogSample;
import pl.marcinchwedczuk.fx98.browser.samples.dialogs.DialogPaneSample;
import pl.marcinchwedczuk.fx98.browser.samples.dialogs.TextInputDialogSample;
import pl.marcinchwedczuk.fx98.browser.samples.labels.LabelSample;
import pl.marcinchwedczuk.fx98.browser.samples.labels.SeparatorSample;
import pl.marcinchwedczuk.fx98.browser.samples.labels.TooltipSample;
import pl.marcinchwedczuk.fx98.browser.samples.lists.ListViewSample;
import pl.marcinchwedczuk.fx98.browser.samples.lists.TableViewSample;
import pl.marcinchwedczuk.fx98.browser.samples.lists.TreeTableViewSample;
import pl.marcinchwedczuk.fx98.browser.samples.lists.TreeViewSample;
import pl.marcinchwedczuk.fx98.browser.samples.menus.CheckMenuItemSample;
import pl.marcinchwedczuk.fx98.browser.samples.menus.ContextMenuSample;
import pl.marcinchwedczuk.fx98.browser.samples.menus.CustomMenuItemSample;
import pl.marcinchwedczuk.fx98.browser.samples.menus.MenuBarSample;
import pl.marcinchwedczuk.fx98.browser.samples.menus.MenuItemSample;
import pl.marcinchwedczuk.fx98.browser.samples.menus.MenuSample;
import pl.marcinchwedczuk.fx98.browser.samples.menus.RadioMenuItemSample;
import pl.marcinchwedczuk.fx98.browser.samples.menus.SeparatorMenuItemSample;
import pl.marcinchwedczuk.fx98.browser.samples.textinput.PasswordFieldSample;
import pl.marcinchwedczuk.fx98.browser.samples.textinput.TextAreaSample;
import pl.marcinchwedczuk.fx98.browser.samples.textinput.TextFieldSample;
import pl.marcinchwedczuk.fx98.browser.samples.values.ProgressBarSample;
import pl.marcinchwedczuk.fx98.browser.samples.values.ProgressIndicatorSample;
import pl.marcinchwedczuk.fx98.browser.samples.values.SliderSample;
import pl.marcinchwedczuk.fx98.browser.samples.windows.DialogWindowSample;
import pl.marcinchwedczuk.fx98.browser.samples.windows.MdiDesktopSample;
import pl.marcinchwedczuk.fx98.browser.samples.windows.MessageBoxSample;
import pl.marcinchwedczuk.fx98.browser.samples.windows.StatusBarSample;
import pl.marcinchwedczuk.fx98.browser.samples.windows.WindowFrameSample;

import java.util.List;

/**
 * Which samples belong to which group, in display order.
 */
public final class ComponentCatalog {
    private ComponentCatalog() { }

    /** How many samples there are in all groups. */
    public static int count() {
        int count = 0;
        for (ComponentGroup group : ComponentGroup.values()) count += samplesOf(group).size();
        return count;
    }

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
            case LABELS_AND_DECORATION -> List.of(
                    new LabelSample(),
                    new SeparatorSample(),
                    new TooltipSample());
            case WINDOWS -> List.of(
                    new WindowFrameSample(),
                    new MdiDesktopSample(),
                    new StatusBarSample(),
                    new MessageBoxSample(),
                    new DialogWindowSample());
            case DIALOGS -> List.of(
                    new AlertSample(),
                    new DialogPaneSample(),
                    new ChoiceDialogSample(),
                    new TextInputDialogSample(),
                    new ButtonBarSample());
            case CHARTS -> List.of(
                    new PieChartSample(),
                    new LineChartSample(),
                    new AreaChartSample(),
                    new StackedAreaChartSample(),
                    new BarChartSample(),
                    new StackedBarChartSample(),
                    new ScatterChartSample(),
                    new BubbleChartSample());
            case WEB -> List.of();
        };
    }
}
