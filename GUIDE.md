# fx98 guide

How to build JavaFX applications with the classic Windows 2000/Me look. Written
for people and for coding assistants: every example uses only public API, and
compiles against fx98 0.1.0.

**Contents:**
[Rules in short](#rules-in-short) ·
[Set up](#set-up) ·
[A first application](#a-first-application) ·
[Which class to use](#which-class-to-use) ·
[Windows](#windows) ·
[Dialogs](#dialogs) ·
[Menus, tool bars and status bars](#menus-tool-bars-and-status-bars) ·
[Forms](#forms) ·
[Lists, trees and tables](#lists-trees-and-tables) ·
[MDI applications](#mdi-applications) ·
[FXML](#fxml) ·
[Colours and CSS](#colours-and-css) ·
[Limits](#limits) ·
[Troubleshooting](#troubleshooting)

## Rules in short

1. Call `Fx98Theme.install()` first in `start()`, before creating any control.
2. Use the standard JavaFX controls. fx98 restyles them; there is no
   `Fx98Button`.
3. The theme doesn't change windows. Put a Windows caption and frame around a
   stage with `WindowFrame.decorate(stage, content)`, and around a JavaFX dialog
   with `WindowFrame.decorate(dialog)`, **before** showing it.
4. `decorate` creates the stage's scene. Don't call `stage.setScene(...)` after
   it. To replace what the window shows, call `frame.setContent(...)`.
5. For questions and messages use `MessageBox.show(...)`; for your own dialog
   boxes use `DialogWindow`.
6. Don't set fonts, control heights, borders or background colours. The theme
   uses Tahoma 11px, 23px buttons and 21px fields. Set only widths and spacing.
7. In your own CSS use the theme's colours (`-fx98-button-face`), not fixed ones.
8. Mark access keys with an underscore: `"_Open"`, `"Save _As..."`.

## Set up

fx98 needs Java 25 and JavaFX 25, and is tuned for macOS. The
[README](README.md#how-to-use) shows the repository and dependencies for Maven.
There are two libraries:

| Artifact | Java module and package | What it is |
|---|---|---|
| `fx98-theme` | `pl.marcinchwedczuk.fx98.theme` | the stylesheet and skins for JavaFX's own controls |
| `fx98-controls` | `pl.marcinchwedczuk.fx98.controls` | what JavaFX lacks: window frames, MDI, message boxes, status bars, rebars, group boxes |

`fx98-controls` needs the theme to be installed: without it, its controls have
no frames or colours.

With `module-info.java`:

```java
module com.example.app {
    requires javafx.controls;
    requires pl.marcinchwedczuk.fx98.theme;
    requires pl.marcinchwedczuk.fx98.controls;

    exports com.example.app;
}
```

FXML needs `requires javafx.fxml;` and `opens com.example.app to javafx.fxml;`
too.

## A first application

```java
package com.example.app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pl.marcinchwedczuk.fx98.controls.MessageBox;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

public class HelloApp extends Application {
    @Override
    public void start(Stage stage) {
        Fx98Theme.install(); // before creating controls

        TextField name = new TextField();
        Label label = new Label("_Name:");
        label.setMnemonicParsing(true);
        label.setLabelFor(name);

        Button hello = new Button("_Say Hello");
        hello.setDefaultButton(true);
        hello.setPrefWidth(75);
        hello.setOnAction(e -> MessageBox.show(stage, "Hello, " + name.getText() + "!",
                "Hello", MessageBox.Buttons.OK, MessageBox.Icon.INFORMATION));

        HBox buttons = new HBox(6, hello);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        VBox content = new VBox(7, label, name, buttons);
        content.setPadding(new Insets(11));

        stage.setTitle("Hello");
        stage.setResizable(false);
        WindowFrame.decorate(stage, content); // instead of stage.setScene(...)
        stage.setWidth(260);
        stage.setHeight(119);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
```

To keep the system's own window frame, use `stage.setScene(new Scene(content))`
as usual instead of `decorate`. Everything inside still has the fx98 look.

## Which class to use

| You want | Use |
|---|---|
| Buttons, fields, lists, trees, tables, tabs, sliders, menus, charts... | the JavaFX control, unchanged |
| A main window with a Windows caption | `WindowFrame.decorate(stage, content)` |
| "Save changes?", errors, information | `MessageBox` |
| Your own dialog box (OK, Cancel, Apply) | `DialogWindow` |
| An existing `Alert`, `TextInputDialog`, `ChoiceDialog` or `Dialog` | keep it, and call `WindowFrame.decorate(dialog)` |
| A titled frame around related controls | `GroupBox` |
| A bar with panes at the bottom, and a size grip | `StatusBar` with `StatusBarPane`s |
| Explorer's rows of menu, tool and address bars | `Rebar` with `RebarBand`s |
| Several documents inside one window | `MdiDesktop`, `MdiWindow` and `MdiMenuBar` |

## Windows

### The main window

`decorate` returns the `WindowFrame`, which holds the window's settings. The
frame and the stage share the title.

```java
void showMainWindow(Stage stage, Node content) {
    stage.setTitle("Notepad");
    WindowFrame frame = WindowFrame.decorate(stage, content);
    frame.setIcon(new ImageView(icon16)); // a 16x16 node, drawn in the caption
    stage.setWidth(640);
    stage.setHeight(440);
    stage.show();
}
```

The window can be moved, resized, maximized, minimized and closed as on Windows.
Alt+F4 closes it, and Alt+Space, a click on the icon or a right-click on the
caption opens the system menu.

The width and height include the frame: 4px on each side (3px when the size is
fixed) and an 18px caption.

### Fixed size and caption buttons

```java
void fixedSize(WindowFrame frame) {
    frame.setSizable(false);    // a 3px dialog frame that can't be resized
    frame.setMaximizable(false);
    frame.setMinimizable(false);
}
```

When only one of minimize and maximize is allowed, both buttons show and the
other one is greyed, as on Windows. `stage.setResizable(false)` before
`decorate` also gives a fixed-size frame.

`frame.setHelpButton(true)` adds the **?** button, only on a window with no
minimize and maximize buttons. `frame.setOnHelp(...)` handles it.

### Asking before closing

Use the frame's handler. It runs for the close button, Alt+F4, the system menu
and requests from the system such as Cmd+Q. Consume the event to keep the
window open.

```java
void askBeforeClosing(Stage stage, WindowFrame frame) {
    frame.setOnCloseRequest(e -> {
        MessageBox.Result answer = MessageBox.show(stage,
                "The text in the Untitled file has changed.\n\nDo you want to save the changes?",
                "Notepad", MessageBox.Buttons.YES_NO_CANCEL, MessageBox.Icon.WARNING);
        if (answer == MessageBox.Result.CANCEL) e.consume();
        if (answer == MessageBox.Result.YES) save();
    });
}
```

A menu's Exit command should call `frame.close()`, which asks too.
`stage.close()` closes at once, without asking.

### Maximizing

Call `frame.maximize()`, `frame.restore()` and `frame.minimize()`, and watch
`frame.maximizedProperty()`. The frame follows `stage.setMaximized(...)`, but the
user's click on the maximize button doesn't change `stage.isMaximized()`.

## Dialogs

### Message boxes

`MessageBox.show` waits for the answer.

```java
boolean confirmDelete(Window owner) {
    return MessageBox.show(owner, "Are you sure you want to delete 'notes.txt'?",
            "Confirm File Delete", MessageBox.Buttons.YES_NO, MessageBox.Icon.QUESTION)
            == MessageBox.Result.YES;
}

void showError(Window owner, String message) {
    MessageBox.show(owner, message, "Error", MessageBox.Buttons.OK, MessageBox.Icon.ERROR);
}
```

- **Buttons:** `OK`, `OK_CANCEL`, `YES_NO`, `YES_NO_CANCEL`, `RETRY_CANCEL`,
  `ABORT_RETRY_IGNORE`.
- **Icons:** `NONE`, `ERROR`, `WARNING`, `INFORMATION`, `QUESTION`.
- Esc and the close button answer `CANCEL`, or `OK` when that is the only
  button. With `YES_NO` and `ABORT_RETRY_IGNORE` they do nothing: the user has
  to choose.
- The first button is the default. To make another one the default, pass its
  index, and the icon as a node:

```java
MessageBox.Result askWithNoAsDefault(Window owner) {
    return MessageBox.show(owner, "Format drive C:?", "Format",
            MessageBox.Buttons.YES_NO,
            MessageBox.createIcon(MessageBox.Icon.WARNING), 1);
}
```

### Your own dialog box

`DialogWindow` is modal, has a fixed size and lines its buttons up at the bottom
right. It sizes itself to its content and opens centred on its owner.

```java
Optional<String> askForName(Window owner) {
    TextField name = new TextField();
    name.setPrefColumnCount(25);
    Label label = new Label("_New name:");
    label.setMnemonicParsing(true);
    label.setLabelFor(name);

    DialogWindow dialog = new DialogWindow(owner, "Rename");
    dialog.setContent(new VBox(4, label, name));
    Button ok = dialog.addButton(ButtonType.OK);
    dialog.addButton(ButtonType.CANCEL);

    // Consume the button's event in a filter to keep the dialog open.
    ok.addEventFilter(ActionEvent.ACTION, e -> {
        if (name.getText().isBlank()) {
            MessageBox.show(dialog.getStage(), "Type a name.", "Rename",
                    MessageBox.Buttons.OK, MessageBox.Icon.WARNING);
            e.consume();
        }
    });

    return dialog.showAndWait()
            .filter(button -> button == ButtonType.OK)
            .map(button -> name.getText());
}
```

- Add the buttons in the order you want them: OK, Cancel, Apply.
- `ButtonType.APPLY` doesn't close the dialog. Give its button your own handler
  with `addEventHandler(ActionEvent.ACTION, ...)`.
- Don't call `setOnAction` on these buttons: it replaces the handler that closes
  the dialog.
- Esc and the close button press Cancel.
- The first control in the content gets the focus. For another one, call its
  `requestFocus()` before showing the dialog.

### JavaFX's own dialogs

`Alert` and the other dialogs work unchanged, with fx98's look inside a system
window. For a Windows frame, decorate them before showing:

```java
Optional<String> askWithJavaFxDialog(Window owner) {
    TextInputDialog dialog = new TextInputDialog("notes.txt");
    dialog.initOwner(owner);
    dialog.setTitle("Open");
    dialog.setHeaderText(null); // Windows' dialogs have no header band
    dialog.setContentText("File name:");
    WindowFrame.decorate(dialog);
    return dialog.showAndWait();
}
```

`FileChooser` and `DirectoryChooser` are the system's own; fx98 can't style them.

## Menus, tool bars and status bars

An Explorer-like window: a rebar at the top, the content, and a status bar.

```java
BorderPane explorerWindow(WindowFrame frame, Node content) {
    MenuItem exit = new MenuItem("E_xit");
    exit.setOnAction(e -> frame.close());
    MenuItem undo = new MenuItem("_Undo");
    undo.setAccelerator(KeyCombination.valueOf("Shortcut+Z"));
    MenuBar menuBar = new MenuBar(
            new Menu("_File", null, new MenuItem("_New"), new SeparatorMenuItem(), exit),
            new Menu("_Edit", null, undo));

    ToolBar tools = new ToolBar(new Button("Back"), new Button("Forward"),
            new Separator(), new ToggleButton("Folders"));

    ComboBox<String> address = new ComboBox<>();
    address.setEditable(true);
    address.setMaxWidth(Double.MAX_VALUE);

    RebarBand toolBand = new RebarBand(tools);
    toolBand.setBreakBefore(true); // starts a new row
    RebarBand addressBand = new RebarBand("A_ddress", address);
    addressBand.setBreakBefore(true);

    StatusBarPane message = new StatusBarPane("4 object(s)");
    message.setGrow(true); // takes the spare width
    StatusBarPane zone = new StatusBarPane("My Computer");
    zone.setPrefWidth(150);

    BorderPane window = new BorderPane(content);
    window.setTop(new Rebar(new RebarBand(menuBar), toolBand, addressBand));
    window.setBottom(new StatusBar(message, zone));
    return window;
}
```

- **No rebar?** Put the `MenuBar` and `ToolBar`s in a `VBox` at the top.
- **Tool bar buttons** are flat until the pointer is over them. For the raised
  buttons of WordPad and Paint, with 16x16 images, add the style class `raised`
  to the tool bar. The style class `docked` gives it their dock's borders.
- **Status bar:** `statusBar.setSimpleText("Creates a new document.")` shows one
  message in place of the panes, for example while a menu item is highlighted;
  `setSimpleText(null)` brings the panes back. The size grip resizes the window,
  and hides when the window can't be resized.
- Rebar bands can't be moved with the mouse.

## Forms

Windows' usual distances are 11px around a dialog's content, 7px between groups
and rows, and 4px or 6px between controls that belong together.

```java
Node searchForm() {
    TextField what = new TextField();
    what.setPrefColumnCount(25);
    Label whatLabel = new Label("Fi_nd what:");
    whatLabel.setMnemonicParsing(true);
    whatLabel.setLabelFor(what);
    HBox whatRow = new HBox(6, whatLabel, what);
    whatRow.setAlignment(Pos.CENTER_LEFT);

    ToggleGroup direction = new ToggleGroup();
    RadioButton up = new RadioButton("_Up");
    RadioButton down = new RadioButton("_Down");
    up.setToggleGroup(direction);
    down.setToggleGroup(direction);
    down.setSelected(true);

    // A group box holds one node: use a layout pane for more.
    GroupBox directionBox = new GroupBox("Direction", new HBox(11, up, down));

    HBox options = new HBox(11, new CheckBox("Match _case"), directionBox);
    options.setAlignment(Pos.CENTER_LEFT);

    VBox form = new VBox(7, whatRow, options);
    form.setPadding(new Insets(11)); // not inside a DialogWindow: it adds its own
    return form;
}
```

- `Button`, `CheckBox`, `RadioButton` and menus read `_` as an access key by
  themselves. A `Label` needs `setMnemonicParsing(true)` and `setLabelFor(...)`.
- Buttons in dialogs are 75px wide: `button.setPrefWidth(75)`. In a
  `DialogWindow` or a `ButtonBar` they are already.
- A `TitledPane` with `setCollapsible(false)` is also drawn as a group box, if
  you don't want to depend on `fx98-controls`.
- Property sheets are a `TabPane` with
  `setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE)`.

## Lists, trees and tables

Use `ListView`, `TreeView`, `TableView` and `TreeTableView` as they are. There
are no grid lines, striped rows or hover, as in Windows.

```java
Node foldersAndFiles() {
    TreeItem<String> desktop = new TreeItem<>("Desktop");
    desktop.getChildren().add(new TreeItem<>("My Computer"));
    desktop.setExpanded(true);
    TreeView<String> folders = new TreeView<>(desktop);
    folders.getStyleClass().add("no-root-lines"); // as Explorer's folder tree

    TableView<Path> files = new TableView<>();
    TableColumn<Path, String> name = new TableColumn<>("Name");
    name.setCellValueFactory(row -> new SimpleStringProperty(row.getValue().getFileName().toString()));
    files.getColumns().add(name);

    SplitPane split = new SplitPane(folders, files);
    split.setDividerPositions(0.35);
    return split;
}
```

The theme sets its own skin on tree cells and table rows. In a cell factory,
extend `TreeCell`, `TableCell` or `ListCell` and set the text and graphic;
don't set a background, or the selection won't show.

## MDI applications

```java
Node mdiEditor(WindowFrame frame) {
    MdiDesktop desktop = new MdiDesktop();

    MenuItem newDocument = new MenuItem("_New");
    newDocument.setOnAction(e ->
            desktop.open(new MdiWindow("Document" + (desktop.getWindows().size() + 1), new TextArea())));
    MenuItem close = new MenuItem("_Close");
    close.setOnAction(e -> {
        if (desktop.getActiveWindow() != null) desktop.getActiveWindow().close();
    });

    MenuItem cascade = new MenuItem("_Cascade");
    cascade.setOnAction(e -> desktop.cascade());
    MenuItem tile = new MenuItem("_Tile");
    tile.setOnAction(e -> desktop.tileVertically());
    Menu windowMenu = new Menu("_Window", null, cascade, tile);
    desktop.installWindowList(windowMenu); // adds "1 Document1", "2 Document2"...

    MenuBar menuBar = new MenuBar(new Menu("_File", null, newDocument, close), windowMenu);

    // "Editor", or "Editor - [Document1]" while a child is maximized
    frame.titleProperty().bind(desktop.titleWithMaximizedWindow(new SimpleStringProperty("Editor")));

    BorderPane content = new BorderPane(desktop);
    content.setTop(new MdiMenuBar(desktop, menuBar)); // shows a maximized child's buttons
    content.setBottom(new StatusBar(new StatusBarPane("Ready")));
    return content;
}
```

The content needs its frame, so decorate the stage first and set the content
after:

```java
void showMdiEditor(Stage stage) {
    WindowFrame frame = WindowFrame.decorate(stage, null);
    frame.setContent(mdiEditor(frame));
    stage.setWidth(700);
    stage.setHeight(500);
    stage.show();
}
```

- An `MdiWindow` is a `WindowFrame`: `setIcon`, `setOnCloseRequest`,
  `setSizable`, `maximize()` and the rest work on it.
- `window.setBounds(x, y, width, height)` before `desktop.open(window)` chooses
  where it opens. Without it, children cascade.
- Ctrl+F6 switches between children, Ctrl+F4 closes the active one, and Alt+-
  opens its system menu.

## FXML

The controls work in FXML. Their children go in directly, or in `<children>`:

```xml
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.CheckBox?>
<?import javafx.scene.layout.BorderPane?>
<?import javafx.scene.layout.VBox?>
<?import pl.marcinchwedczuk.fx98.controls.GroupBox?>
<?import pl.marcinchwedczuk.fx98.controls.StatusBar?>
<?import pl.marcinchwedczuk.fx98.controls.StatusBarPane?>

<BorderPane xmlns="http://javafx.com/javafx" xmlns:fx="http://javafx.com/fxml">
    <center>
        <GroupBox title="Options">
            <BorderPane.margin><Insets topRightBottomLeft="11"/></BorderPane.margin>
            <children>
                <VBox spacing="4">
                    <CheckBox text="_Word wrap"/>
                    <CheckBox text="_Status bar"/>
                </VBox>
            </children>
        </GroupBox>
    </center>
    <bottom>
        <StatusBar>
            <children>
                <StatusBarPane text="Ready" grow="true"/>
            </children>
        </StatusBar>
    </bottom>
</BorderPane>
```

Keep the window out of the file and decorate in code:

```java
void showFxml(Stage stage) throws IOException {
    Parent content = FXMLLoader.load(getClass().getResource("main.fxml"));
    WindowFrame.decorate(stage, content);
    stage.show();
}
```

To design screens visually, see
[Using fx98 in Scene Builder](docs/scene-builder.md).

## Colours and CSS

The theme is the application's user agent stylesheet, so your own stylesheets
are added as usual and win over it. After `decorate`:

```java
void addStylesheet(Stage stage) {
    stage.getScene().getStylesheets().add(getClass().getResource("app.css").toExternalForm());
}
```

Each colour is a looked-up colour, named after Windows' system colours. The most
useful ones:

| Name | Default | For |
|---|---|---|
| `-fx98-button-face` | `#d4d0c8` | windows, dialogs, buttons |
| `-fx98-button-highlight` | `#ffffff` | the lit edge of raised things |
| `-fx98-button-shadow` | `#808080` | the shaded edge, etched lines |
| `-fx98-button-dark-shadow` | `#404040` | the outer shaded edge |
| `-fx98-button-text` | `#000000` | text on the face colour |
| `-fx98-gray-text` | `#808080` | disabled text |
| `-fx98-window` | `#ffffff` | the inside of fields and lists |
| `-fx98-window-text` | `#000000` | text in fields and lists |
| `-fx98-highlight` | `#0a246a` | the selection |
| `-fx98-highlight-text` | `#ffffff` | selected text |
| `-fx98-active-caption`, `-fx98-active-caption-end` | `#0a246a`, `#a6caf0` | the active window's caption, from left to right |
| `-fx98-inactive-caption`, `-fx98-inactive-caption-end` | `#808080`, `#c0c0c0` | the same for other windows |
| `-fx98-app-workspace` | `#808080` | behind MDI children |
| `-fx98-info-background` | `#ffffe1` | tooltips |

All of them are in
[`_palette.scss`](theme/src/main/java/pl/marcinchwedczuk/fx98/theme/base/_palette.scss):
an entry `name` there is `-fx98-name`. Modena's names, such as `-fx-base` and
`-fx-accent`, are mapped to them, so existing CSS that uses them keeps working.

### Your own parts

```css
/* A sunken white box, as around a list */
.preview {
    -fx-background-color: -fx98-button-highlight, -fx98-button-shadow,
                          -fx98-button-light, -fx98-button-dark-shadow, -fx98-window;
    -fx-background-insets: 0, 0 1 1 0, 1, 1 2 2 1, 2;
    -fx-padding: 2;
}

.hint {
    -fx-text-fill: -fx98-gray-text;
}
```

Use square corners, whole pixels, and no shadows or gradients.

### Another colour scheme

Set the colours again on `.root` in your stylesheet. This is close to
Windows 98's grey:

```css
.root {
    -fx98-button-face: #c0c0c0;
    -fx98-button-light: #dfdfdf;
    -fx98-button-dark-shadow: #000000;
    -fx98-scrollbar: #c0c0c0;
    -fx98-menu: #c0c0c0;
    -fx98-highlight: #000080;
    -fx98-active-caption: #000080;
    -fx98-active-caption-end: #1084d0;
    -fx98-desktop: #008080;
}
```

Menus and tooltips take the stylesheets of the window that opens them, and so do
JavaFX's dialogs after `dialog.initOwner(stage)`. A `DialogWindow` and a message
box don't: add the stylesheet to their own scene.

```java
MessageBox.Result showStyled(Window owner, DialogWindow dialog, String css) {
    dialog.getStage().getScene().getStylesheets().add(css);
    dialog.showAndWait();

    // create() builds the message box without showing it
    MessageBox.Shown box = MessageBox.create(owner, "Continue?", "Setup",
            MessageBox.Buttons.OK_CANCEL, MessageBox.createIcon(MessageBox.Icon.QUESTION), 0);
    box.dialog().getStage().getScene().getStylesheets().add(css);
    return box.showAndWait();
}
```

## Limits

Current gaps, as of 0.1.0. [`TODO.md`](TODO.md) has the full list.

- **macOS** is the supported platform. Without Tahoma (most Linux systems) texts
  are wider and some don't fit.
- **Access keys** aren't underlined on macOS, because JavaFX doesn't draw them
  there. Menu shortcuts are written the Mac way.
- **Switching themes** while the application runs isn't fully supported:
  controls that already exist keep fx98's skins after `Fx98Theme.uninstall()`.
- **Dark schemes** don't fully work: some marks are fixed images.
- **Right-to-left** layouts have known bugs.
- **Color picker:** there is no "Custom Color...".

## Troubleshooting

| What you see | Why, and what to do |
|---|---|
| fx98's controls have no frames or colours | The theme isn't installed. Call `Fx98Theme.install()`. |
| Some controls look or behave like plain JavaFX | They were created before `install()`. Call it first in `start()`. |
| The window has the system's caption | `WindowFrame.decorate` wasn't called. |
| The frame disappeared | `stage.setScene(...)` was called after `decorate`. Use `frame.setContent(...)`. |
| The window has two captions, or decorating a dialog throws `IllegalStateException` | It was already shown. Decorate it before `show()`. |
| Exit doesn't ask to save | It calls `stage.close()`. Call `frame.close()`. |
| A dialog's button doesn't close it | `setOnAction` replaced its handler. Use `addEventHandler` or `addEventFilter`. |
| Your new control replaced the old one in a `GroupBox` | It holds one node. Put both in a `VBox` or `HBox`. |
| Your colours don't show in a dialog | Call `initOwner` on a JavaFX dialog; add the stylesheet to the scene of a `DialogWindow` or message box ([example](#another-colour-scheme)). |

For more examples, run the component browser: it shows every control in all its
states, and its sources are in
[`component-browser`](component-browser/src/main/java/pl/marcinchwedczuk/fx98/browser).

```
./mvnw install -DskipTests
./mvnw javafx:run -pl component-browser
```
