# fx98 — classic Windows 2000/Me look for JavaFX

![Build Status](https://github.com/marcin-chwedczuk/fx98/actions/workflows/ci.yaml/badge.svg)

A JavaFX theme that recreates the classic Windows 2000/Me look,
plus a demo component browser application.

Project bootstrapped from [javafx-template](https://github.com/marcin-chwedczuk/javafx-template).

* JDK 25 + JavaFX 25, with Java modules support
* Multi-module Maven project (`theme`, `controls`, `component-browser`)
* Sass used instead of CSS
* assertJ and jUnit 5 used for unit testing
* TestFX used for integration testing
* Example GitHub action that builds the project and runs integration tests in headless mode

### Modules

* `theme`: the fx98 stylesheet (`Fx98Theme.install()`), which replaces Modena.
* `controls`: Windows pieces JavaFX lacks, drawn by the theme:
  `WindowFrame` (a caption and frame for an undecorated stage:
  `WindowFrame.decorate(stage, content)`), `MdiDesktop`, `MdiWindow` and
  `MdiMenuBar` (MDI), `StatusBar` with a size grip, `DialogWindow`,
  `MessageBox` and `GroupBox`.
* `component-browser`: the demo component browser (not published); its "Windows & MDI" group shows the controls.

### How to run application
```
./mvnw install -DskipTests   # once (and after changing `theme` or `controls`), so `component-browser` can resolve them
./mvnw javafx:run -pl component-browser
```

### How to rebuild `.css` files from `.scss`
```
./mvnw nl.geodienstencentrum.maven:sass-maven-plugin:update-stylesheets -pl theme,component-browser
```

### How to watch for SCSS changes and regenerate them when they change
```
fswatch --exclude='.*' --include='.*[.]scss$' --print0 . | while read -d "" event; do
    ./mvnw nl.geodienstencentrum.maven:sass-maven-plugin:update-stylesheets -pl theme,component-browser 
done
```
You need to install `fswatch` command for this to work.

### How to generate `jlink` image
```
./mvnw javafx:jlink -pl component-browser 
```
You can now send `./component-browser/target/component-browser.zip` to your friends :tada:

### How to run integration tests (TestFX)
```
./mvnw verify -Dskip.integration.tests=false -Dskip.unit.tests=true
```

### How to run single integration test
```
./mvnw clean verify -Dskip.integration.tests=false -Dskip.unit.tests=true \
    -pl component-browser -Dit.test=MainWindowIT
```

### How to run integration tests in the headless mode
```
_JAVA_OPTIONS="-Djava.awt.headless=true \
-Dtestfx.robot=glass \
-Dtestfx.headless=true \
-Dprism.order=sw \
-Dprism.verbose=true" ./mvnw verify -Dskip.integration.tests=false -pl component-browser 
```

On macOS you must allow IntelliJ or the terminal app that you are using,
to "take over your computer":
![macOS settings needed for IT](docs/macOS-it-perm.png)


