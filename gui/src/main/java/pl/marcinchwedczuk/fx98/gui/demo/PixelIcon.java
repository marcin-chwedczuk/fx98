package pl.marcinchwedczuk.fx98.gui.demo;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

import java.util.Map;

/**
 * A small pixel-art image, drawn from rows of palette letters (one letter a
 * pixel, '.' transparent). Disabled, it shows the image embossed as Windows
 * embosses toolbar images: its dark pixels grey, over a white copy 1px down
 * and right; its light pixels (white, yellow) left out.
 */
final class PixelIcon extends ImageView {
    private static final Map<Character, Integer> PALETTE = Map.ofEntries(
            Map.entry('#', 0xff000000),
            Map.entry('W', 0xffffffff),
            Map.entry('g', 0xff808080),
            Map.entry('s', 0xffc0c0c0),
            Map.entry('y', 0xffffff00),
            Map.entry('o', 0xff808000),
            Map.entry('b', 0xff000080),
            Map.entry('B', 0xff0000ff),
            Map.entry('r', 0xffff0000),
            Map.entry('R', 0xff800000),
            Map.entry('c', 0xff00ffff),
            Map.entry('t', 0xff008080),
            Map.entry('G', 0xff00ff00));
    private static final int SHADOW = 0xff808080;
    private static final int HIGHLIGHT = 0xffffffff;

    private final Image normal;
    private final Image embossed;

    PixelIcon(String... rows) {
        normal = draw(rows);
        embossed = emboss(rows);
        setSmooth(false);
        setImage(normal);
        // A node is disabled with its button.
        disabledProperty().addListener((o, was, is) -> setImage(is ? embossed : normal));
    }

    private static Image draw(String[] rows) {
        WritableImage image = new WritableImage(rows[0].length(), rows.length);
        PixelWriter pixels = image.getPixelWriter();
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char c = rows[y].charAt(x);
                pixels.setArgb(x, y, c == '.' ? 0 : color(c));
            }
        }
        return image;
    }

    private static Image emboss(String[] rows) {
        int w = rows[0].length(), h = rows.length;
        WritableImage image = new WritableImage(w, h);
        PixelWriter pixels = image.getPixelWriter();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (dark(rows, x - 1, y - 1)) pixels.setArgb(x, y, HIGHLIGHT);
            }
        }
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (dark(rows, x, y)) pixels.setArgb(x, y, SHADOW);
            }
        }
        return image;
    }

    private static boolean dark(String[] rows, int x, int y) {
        if (y < 0 || x < 0 || y >= rows.length || x >= rows[y].length() || rows[y].charAt(x) == '.') {
            return false;
        }
        int argb = color(rows[y].charAt(x));
        int r = (argb >> 16) & 0xff, g = (argb >> 8) & 0xff, b = argb & 0xff;
        return 0.299 * r + 0.587 * g + 0.114 * b < 220;
    }

    private static int color(char c) {
        Integer argb = PALETTE.get(c);
        if (argb == null) throw new IllegalArgumentException("No colour for '" + c + "'");
        return argb;
    }
}
