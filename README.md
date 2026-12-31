# fx98: the classic Windows look for JavaFX

![Build Status](https://github.com/marcin-chwedczuk/fx98/actions/workflows/ci.yaml/badge.svg)

## What is this project?

fx98 is a JavaFX theme that recreates the classic Windows 2000/Me look:
bevelled buttons, sunken fields, dotted tree lines, the grey face colour and
Tahoma 8pt. It replaces JavaFX's default Modena stylesheet with one call
(`Fx98Theme.install()`), so existing JavaFX applications pick up the look
without other code changes. Where CSS alone can't
match Windows, the theme installs its own skins (sliders, trees, tab panes,
button bars, colour pickers, titled panes as group boxes).

It comes in two libraries and a demo:

* **theme**: the fx98 stylesheet and skins for the standard JavaFX controls.
* **controls**: the Windows pieces JavaFX lacks: `WindowFrame` (a Windows
  caption and frame for a stage or a JavaFX dialog), `MdiDesktop`,
  `MdiWindow` and `MdiMenuBar` for MDI applications, `StatusBar` with a size
  grip, `DialogWindow`, `MessageBox` and `GroupBox`.
* **component-browser**: a demo application that shows every control in all
  its states, with a switch between fx98 and Modena, and a simulated desktop
  with Explorer, Paint, WordPad and other accessories.

The component browser:

![TreeView in the component browser](docs/img/tree-view.png)

| TextField | MdiDesktop |
|---|---|
| ![TextField page](docs/img/text-field.png) | ![MdiDesktop page](docs/img/mdi-desktop.png) |

The demo desktop:

![Explorer on the demo desktop](docs/img/demo-explorer.png)

| Paint | WordPad |
|---|---|
| ![Paint on the demo desktop](docs/img/demo-paint.png) | ![WordPad on the demo desktop](docs/img/demo-wordpad.png) |

## How to use

fx98 needs Java 25 and JavaFX 25. Add the repository and the libraries to your
`pom.xml`:

```xml
<repositories>
  <repository>
    <id>marcin-chwedczuk</id>
    <url>https://marcin-chwedczuk.github.io/maven/</url>
    <snapshots><enabled>false</enabled></snapshots>
  </repository>
</repositories>

<dependencies>
  <dependency>
    <groupId>pl.marcinchwedczuk.fx98</groupId>
    <artifactId>fx98-theme</artifactId>
    <version>0.1.0</version>
  </dependency>
  <!-- Only for window frames, MDI, status bars and message boxes -->
  <dependency>
    <groupId>pl.marcinchwedczuk.fx98</groupId>
    <artifactId>fx98-controls</artifactId>
    <version>0.1.0</version>
  </dependency>
</dependencies>
```

Then install the theme before showing the first window:

```java
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

@Override
public void start(Stage stage) {
    Fx98Theme.install();
    // ...
}
```

If your application has a `module-info.java`, require the modules in it:

```java
requires pl.marcinchwedczuk.fx98.theme;
requires pl.marcinchwedczuk.fx98.controls;
```

The [guide](GUIDE.md) shows how to build windows, dialogs, menus and forms, with
examples.

To design screens with fx98 in Scene Builder, see
[Using fx98 in Scene Builder](docs/scene-builder.md).

## How to build

### Requirements

* JDK 25 (CI uses Eclipse Temurin 25).
* Nothing else to install: Maven comes with the project (`./mvnw`), and
  JavaFX 25 and the Sass compiler are Maven dependencies.
* macOS. It is the only supported platform for now: the theme is tuned to
  the Tahoma font, which macOS (and Windows) ship with. On Linux the theme
  looks good enough (tried on Xfce), but without Tahoma a wider font is used
  and some text doesn't fit (for example the demo Calculator's Backspace key).

### Build and run the unit tests

```
./mvnw install
```

### Run the component browser

```
./mvnw install -DskipTests   # once, and after changing theme or controls
./mvnw javafx:run -pl component-browser
```

Use "Switch to fx98" / "Switch to Modena" to compare the themes, and
"Demo desktop..." to open the simulated desktop.

### Run the integration tests (TestFX)

All of them:

```
./mvnw verify -Dskip.integration.tests=false -Dskip.unit.tests=true
```

A single test class or method (theme and controls must be installed first):

```
./mvnw verify -Dskip.integration.tests=false -Dskip.unit.tests=true \
    -pl component-browser -Dit.test='MainWindowIT#fx98_theme_lays_out_button_bars_like_windows'
```

The tests drive a real window with the mouse and keyboard. On macOS, allow
your terminal (or IntelliJ) to control the computer:

![macOS settings needed for IT](docs/macOS-it-perm.png)

Or run them headless, as CI does:

```
_JAVA_OPTIONS="-Djava.awt.headless=true \
-Dtestfx.robot=glass \
-Dtestfx.headless=true \
-Dprism.order=sw" ./mvnw verify -Dskip.integration.tests=false -Dskip.unit.tests=true
```

### See what a theme change does to every sample page

```
./snapshots.sh before    # on the code before the change
./snapshots.sh after     # after it: lists the pages that differ
```

This renders the component browser's pages (headless, with fx98) and compares
them pixel by pixel. Images of what changed go to
`component-browser/target/page-snapshots/diff`. To render only some pages, name
them: `./snapshots.sh after TableView,ListView`. It doesn't cover real popups,
the mouse and keyboard, or windows: those need integration tests.

### Build a runtime image of the component browser

```
./mvnw javafx:jlink -pl component-browser
```

This makes `component-browser/target/component-browser.zip`, a standalone
image with its own Java runtime.

### Build a macOS application

```
./mvnw package -Pmacos-app -DskipTests
```

This makes `component-browser/target/macos/fx98 Component Browser.app`, which
runs without Java installed: `jpackage` wraps the same runtime image. It is for
the processor it was built on (Apple silicon or Intel), and it isn't signed with
an Apple developer certificate, so macOS warns about it when it was downloaded
from the internet.

An application that uses fx98 needs nothing special for `jlink` and `jpackage`:
`theme` and `controls` are named modules. Require them in `module-info.java`:

```java
requires pl.marcinchwedczuk.fx98.theme;
requires pl.marcinchwedczuk.fx98.controls;
```

### Rebuild the stylesheets

The build compiles the `.scss` files. To recompile them alone, for example
while editing the theme:

```
./mvnw nl.geodienstencentrum.maven:sass-maven-plugin:update-stylesheets -pl theme,component-browser
```
