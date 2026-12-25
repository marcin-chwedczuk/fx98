package pl.marcinchwedczuk.fx98.browser.samples.lists;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.TreeItem;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.LocalDate;

/** Sample data for the list, tree and table samples: a Windows 2000 C: drive. */
final class ListsData {
    private ListsData() { }

    /** A file or folder. The name is editable, the rest is read-only. */
    static final class FileEntry {
        private final StringProperty name;
        private final long sizeKb;
        private final String type;
        private final LocalDate modified;

        FileEntry(String name, long sizeKb, String type, LocalDate modified) {
            this.name = new SimpleStringProperty(name);
            this.sizeKb = sizeKb;
            this.type = type;
            this.modified = modified;
        }

        StringProperty nameProperty() { return name; }
        String name() { return name.get(); }
        long sizeKb() { return sizeKb; }
        String type() { return type; }
        LocalDate modified() { return modified; }
        boolean isFolder() { return type.equals("File Folder"); }

        String sizeText() {
            return isFolder() ? "" : String.format("%,d KB", sizeKb);
        }

        @Override
        public String toString() {
            return name();
        }
    }

    static ObservableList<FileEntry> files() {
        LocalDate install = LocalDate.of(2000, 2, 17);
        return FXCollections.observableArrayList(
                new FileEntry("Documents and Settings", 0, "File Folder", install),
                new FileEntry("Inetpub", 0, "File Folder", install),
                new FileEntry("Program Files", 0, "File Folder", install),
                new FileEntry("WINNT", 0, "File Folder", install),
                new FileEntry("AUTOEXEC.BAT", 0, "MS-DOS Batch File", install),
                new FileEntry("boot.ini", 1, "Configuration Settings", LocalDate.of(2000, 3, 2)),
                new FileEntry("CONFIG.SYS", 0, "System file", install),
                new FileEntry("IO.SYS", 0, "System file", install),
                new FileEntry("MSDOS.SYS", 0, "System file", install),
                new FileEntry("NTDETECT.COM", 34, "MS-DOS Application", LocalDate.of(1999, 12, 7)),
                new FileEntry("ntldr", 209, "System file", LocalDate.of(1999, 12, 7)),
                new FileEntry("pagefile.sys", 393_216, "System file", LocalDate.of(2000, 3, 14)));
    }

    static ObservableList<String> names() {
        ObservableList<String> names = FXCollections.observableArrayList();
        files().forEach(f -> names.add(f.name()));
        return names;
    }

    static Node icon(FileEntry file) {
        return new FontIcon(file.isFolder() ? FontAwesomeSolid.FOLDER : FontAwesomeSolid.FILE_ALT);
    }

    /** "My Computer" tree, all folders expanded. */
    static TreeItem<String> computerTree() {
        TreeItem<String> root = item("My Computer", FontAwesomeSolid.DESKTOP,
                item("3½ Floppy (A:)", FontAwesomeSolid.SAVE),
                item("Local Disk (C:)", FontAwesomeSolid.HDD,
                        folder("Documents and Settings",
                                folder("Administrator"),
                                folder("All Users")),
                        folder("Program Files",
                                folder("Internet Explorer"),
                                folder("Windows Media Player")),
                        folder("WINNT",
                                folder("Fonts"),
                                folder("system32"))),
                item("Compact Disc (D:)", FontAwesomeSolid.COMPACT_DISC),
                item("Control Panel", FontAwesomeSolid.COGS));
        expandAll(root);
        return root;
    }

    @SafeVarargs
    private static TreeItem<String> folder(String name, TreeItem<String>... children) {
        return item(name, FontAwesomeSolid.FOLDER, children);
    }

    @SafeVarargs
    private static TreeItem<String> item(String name, FontAwesomeSolid icon, TreeItem<String>... children) {
        TreeItem<String> item = new TreeItem<>(name, new FontIcon(icon));
        item.getChildren().addAll(children);
        return item;
    }

    static void expandAll(TreeItem<?> item) {
        item.setExpanded(true);
        item.getChildren().forEach(ListsData::expandAll);
    }

    /** Folders with files, for the tree table. */
    static TreeItem<FileEntry> fileTree() {
        LocalDate install = LocalDate.of(2000, 2, 17);
        TreeItem<FileEntry> root = new TreeItem<>(new FileEntry("Local Disk (C:)", 0, "File Folder", install));
        TreeItem<FileEntry> winnt = new TreeItem<>(new FileEntry("WINNT", 0, "File Folder", install));
        winnt.getChildren().addAll(
                new TreeItem<>(new FileEntry("explorer.exe", 233, "Application", LocalDate.of(1999, 12, 7))),
                new TreeItem<>(new FileEntry("notepad.exe", 50, "Application", LocalDate.of(1999, 12, 7))),
                new TreeItem<>(new FileEntry("win.ini", 1, "Configuration Settings", install)));
        TreeItem<FileEntry> programFiles = new TreeItem<>(new FileEntry("Program Files", 0, "File Folder", install));
        programFiles.getChildren().add(
                new TreeItem<>(new FileEntry("Internet Explorer", 0, "File Folder", install)));
        root.getChildren().add(programFiles);
        root.getChildren().add(winnt);
        files().stream().filter(f -> !f.isFolder()).forEach(f -> root.getChildren().add(new TreeItem<>(f)));
        expandAll(root);
        return root;
    }
}
