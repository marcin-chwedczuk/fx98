package pl.marcinchwedczuk.fx98.browser.samples.labels;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.util.Duration;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

public class TooltipSample implements ComponentSample {
    @Override
    public String name() {
        return "Tooltip";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Tooltip.class)
                .note("Windows 2000 tooltips are pale yellow (InfoBackground) with a thin black "
                        + "border and black text, without rounded corners or shadows. The tiles show "
                        + "the label a tooltip shows, with the tooltip's style classes (.tooltip).");

        page.states()
                .tile("Short", inline(new Tooltip("Back")))
                .tile("Long, one line", inline(new Tooltip(
                        "C:\\Documents and Settings\\Administrator\\My Documents\\report.doc")))
                .tile("With icon", inline(withIcon(new Tooltip("Recycle Bin"))))
                .tile("Wrapped text", inline(wrapped(new Tooltip(
                        "Contains the files and folders that you have deleted."))));

        page.interactive()
                .tile("Hover the buttons", interactive());

        return page.build();
    }

    /**
     * The node a tooltip shows: a Label with the tooltip's style classes, as
     * TooltipSkin builds it. TooltipSkin's own node can't be used: it binds its
     * font to the never-shown Tooltip's, which keeps the theme's font out.
     */
    private static Node inline(Tooltip tooltip) {
        Label label = new Label(tooltip.getText(), tooltip.getGraphic());
        label.getStyleClass().setAll(tooltip.getStyleClass());
        label.setWrapText(tooltip.isWrapText());
        if (tooltip.getPrefWidth() > 0) {
            label.setPrefWidth(tooltip.getPrefWidth());
            label.setMaxWidth(tooltip.getMaxWidth());
        }
        return label;
    }

    private static Tooltip withIcon(Tooltip tooltip) {
        tooltip.setGraphic(new FontIcon(FontAwesomeSolid.TRASH));
        return tooltip;
    }

    private static Tooltip wrapped(Tooltip tooltip) {
        tooltip.setWrapText(true);
        tooltip.setMaxWidth(200);
        tooltip.setPrefWidth(200);
        return tooltip;
    }

    private static Node interactive() {
        Button back = new Button("Back");
        back.setTooltip(new Tooltip("Back to the previous folder"));
        Button bin = new Button(null, new FontIcon(FontAwesomeSolid.TRASH));
        Tooltip binTip = wrapped(new Tooltip("Contains the files and folders that you have deleted."));
        binTip.setShowDelay(Duration.millis(300));
        bin.setTooltip(binTip);
        return new HBox(8, back, bin);
    }
}
