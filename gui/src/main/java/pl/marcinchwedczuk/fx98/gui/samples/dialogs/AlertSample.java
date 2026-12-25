package pl.marcinchwedczuk.fx98.gui.samples.dialogs;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.layout.FlowPane;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.gui.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.gui.samples.dialogs.DialogTiles.inline;

public class AlertSample implements ComponentSample {
    @Override
    public String name() {
        return "Alert";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Alert.class)
                .note("Windows 2000 message boxes have no header band: an icon on the left, the "
                        + "message beside it and centered buttons below. The pane has the classes "
                        + ".dialog-pane.alert plus the type (.information, .warning, .error, .confirmation).");

        page.states("Types")
                .tile("Information", inline(alert(AlertType.INFORMATION, null,
                        "The disk in drive A: is not formatted.")))
                .tile("Warning", inline(alert(AlertType.WARNING, null,
                        "The file name is too long.")))
                .tile("Error", inline(alert(AlertType.ERROR, null,
                        "Cannot find the file 'C:\\WINNT\\notepad.exe'.")))
                .tile("Confirmation", inline(alert(AlertType.CONFIRMATION, null,
                        "Are you sure you want to delete 'report.doc'?")))
                .tile("No type (plain)", inline(plain()));

        page.variants()
                .tile("With header", inline(alert(AlertType.INFORMATION, "Setup complete",
                        "Windows has finished installing the new hardware.")))
                .tile("Warning with header", inline(alert(AlertType.WARNING, "Low disk space",
                        "You are running out of disk space on drive C:.")))
                .tile("Long message (wraps)", inline(alert(AlertType.ERROR, null,
                        "Windows cannot access the specified device, path, or file. You may not have the "
                                + "appropriate permissions to access the item.")))
                .tile("Yes / No / Cancel", inline(yesNoCancel()))
                .tile("Expandable details (collapsed)", inline(expandable(false)))
                .tile("Expandable details (expanded)", inline(expandable(true)));

        page.interactive()
                .tile("Open a real alert", launchers());

        return page.build();
    }

    private static Alert alert(AlertType type, String header, String content) {
        Alert alert = new Alert(type, content);
        alert.setHeaderText(header);
        alert.setTitle("fx98");
        return alert;
    }

    private static Alert plain() {
        Alert alert = new Alert(AlertType.NONE, "Notepad has finished searching the document.", ButtonType.OK);
        alert.setHeaderText(null);
        return alert;
    }

    private static Alert yesNoCancel() {
        Alert alert = new Alert(AlertType.WARNING,
                "The text in the Untitled file has changed. Do you want to save the changes?",
                ButtonType.YES, ButtonType.NO, ButtonType.CANCEL);
        alert.setHeaderText(null);
        return alert;
    }

    private static Alert expandable(boolean expanded) {
        Alert alert = alert(AlertType.ERROR, null, "Explorer has caused an error and will be closed.");
        TextArea details = new TextArea("EXPLORER caused an invalid page fault in\nmodule SHELL32.DLL at 0167:7fcd4a2b.");
        details.setEditable(false);
        details.setPrefRowCount(3);
        alert.getDialogPane().setExpandableContent(details);
        alert.getDialogPane().setExpanded(expanded);
        return alert;
    }

    private static Node launchers() {
        FlowPane buttons = new FlowPane(8, 8);
        for (AlertType type : new AlertType[] { AlertType.INFORMATION, AlertType.WARNING,
                AlertType.ERROR, AlertType.CONFIRMATION }) {
            Button open = new Button(type.name().charAt(0) + type.name().substring(1).toLowerCase() + "...");
            open.setOnAction(e -> DialogTiles.framed(alert(type, null, "This is a real " + type.name().toLowerCase() + " alert."))
                    .showAndWait());
            buttons.getChildren().add(open);
        }
        Button details = new Button("Error with details...");
        details.setOnAction(e -> DialogTiles.framed(expandable(false)).showAndWait());
        buttons.getChildren().add(details);
        buttons.setPrefWrapLength(360);
        return buttons;
    }
}
