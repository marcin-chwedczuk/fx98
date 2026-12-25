package pl.marcinchwedczuk.fx98.browser.samples.textinput;

import javafx.beans.binding.Bindings;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.GridPane;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.FakeFocus;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.SampleControls.mnemonicLabel;

public class PasswordFieldSample implements ComponentSample {
    @Override
    public String name() {
        return "PasswordField";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), PasswordField.class)
                .note("The mask character (\u25CF) is hard-coded in the skin; Windows 2000 used '*'. "
                        + "CSS cannot change it, a theme would need a custom skin.");

        new TextInputStates(
                () -> sized(new PasswordField()),
                () -> sized(new FakeFocus.FocusedPasswordField()),
                "secret123").addTo(page.states());

        page.interactive()
                .tile("Change password", changePassword());

        return page.build();
    }

    private static PasswordField field() {
        return sized(new PasswordField());
    }

    private static PasswordField sized(PasswordField field) {
        field.setPrefColumnCount(12);
        return field;
    }

    private static Node changePassword() {
        PasswordField password = field();
        PasswordField confirm = field();

        Label status = new Label();
        status.textProperty().bind(Bindings.createStringBinding(() -> {
            if (password.getText().isEmpty()) {
                return "Type a password.";
            }
            return password.getText().equals(confirm.getText())
                    ? "Passwords match." : "Passwords do not match.";
        }, password.textProperty(), confirm.textProperty()));

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(6);
        grid.addRow(0, mnemonicLabel("_New password:", password), password);
        grid.addRow(1, mnemonicLabel("C_onfirm password:", confirm), confirm);
        grid.add(status, 1, 2);
        return grid;
    }
}
