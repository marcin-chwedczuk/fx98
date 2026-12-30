package pl.marcinchwedczuk.fx98.browser.snapshots;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Compares two folders of page images pixel by pixel. For each page that
 * differs it writes one image: before, after, and the changed pixels in red
 * over a faded copy, side by side.
 */
final class SnapshotDiff {
    private static final int GAP = 20;
    private static final int GAP_COLOR = 0xff3a6ea5;
    private static final int CHANGED = 0xffff0000;

    private SnapshotDiff() { }

    /**
     * Compares the images and returns the report.
     *
     * @param partial only some pages were rendered again: the others aren't missing
     */
    static String compare(Path before, Path after, Path diff, boolean partial) throws IOException {
        deleteImages(diff);
        Files.createDirectories(diff);
        Set<String> old = images(before);
        Set<String> now = images(after);
        Set<String> names = new TreeSet<>(now);
        if (!partial) names.addAll(old);

        StringBuilder changes = new StringBuilder();
        int changed = 0;
        for (String name : names) {
            String page = name.substring(0, name.length() - ".png".length());
            String change;
            if (!old.contains(name)) change = "new page";
            else if (!now.contains(name)) change = "missing now";
            else change = comparePage(before.resolve(name), after.resolve(name), diff.resolve(name));
            if (change == null) continue;
            changed++;
            changes.append("  ").append(page).append(": ").append(change).append('\n');
        }
        String compared = names.size() + " pages compared, " + changed + " changed";
        if (changed == 0) return compared + "\n";
        return compared + ":\n" + changes + "Before | after | changed pixels: " + diff.toAbsolutePath() + "\n";
    }

    /** What changed, or null when the images are the same. */
    private static String comparePage(Path before, Path after, Path diff) throws IOException {
        BufferedImage a = ImageIO.read(before.toFile());
        BufferedImage b = ImageIO.read(after.toFile());
        if (same(a, b)) return null;

        int w = Math.max(a.getWidth(), b.getWidth());
        int h = Math.max(a.getHeight(), b.getHeight());
        BufferedImage out = new BufferedImage(3 * w + 2 * GAP, h, BufferedImage.TYPE_INT_RGB);
        long count = 0;
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean inA = x < a.getWidth() && y < a.getHeight();
                boolean inB = x < b.getWidth() && y < b.getHeight();
                int pa = inA ? a.getRGB(x, y) : GAP_COLOR;
                int pb = inB ? b.getRGB(x, y) : GAP_COLOR;
                boolean differs = inA != inB || pa != pb;
                out.setRGB(x, y, pa);
                out.setRGB(w + GAP + x, y, pb);
                out.setRGB(2 * (w + GAP) + x, y, differs ? CHANGED : faded(pb));
                if (differs) {
                    count++;
                    minX = Math.min(minX, x);
                    maxX = Math.max(maxX, x);
                    minY = Math.min(minY, y);
                    maxY = Math.max(maxY, y);
                }
            }
            for (int x = 0; x < GAP; x++) {
                out.setRGB(w + x, y, GAP_COLOR);
                out.setRGB(2 * w + GAP + x, y, GAP_COLOR);
            }
        }
        ImageIO.write(out, "png", diff.toFile());

        String size = a.getWidth() == b.getWidth() && a.getHeight() == b.getHeight() ? ""
                : "size " + a.getWidth() + "x" + a.getHeight() + " -> " + b.getWidth() + "x" + b.getHeight() + ", ";
        return size + count + " pixels in " + minX + "," + minY + " - " + maxX + "," + maxY;
    }

    private static boolean same(BufferedImage a, BufferedImage b) {
        int w = a.getWidth();
        int h = a.getHeight();
        if (w != b.getWidth() || h != b.getHeight()) return false;
        int[] rowA = new int[w];
        int[] rowB = new int[w];
        for (int y = 0; y < h; y++) {
            a.getRGB(0, y, w, 1, rowA, 0, w);
            b.getRGB(0, y, w, 1, rowB, 0, w);
            if (!Arrays.equals(rowA, rowB)) return false;
        }
        return true;
    }

    /** Three parts white. */
    private static int faded(int rgb) {
        return 0xff000000 | ((rgb >> 2) & 0x3f3f3f) + 0xc0c0c0;
    }

    private static Set<String> images(Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return new TreeSet<>(files.map(f -> f.getFileName().toString()).filter(n -> n.endsWith(".png")).toList());
        }
    }

    /** Deletes a folder's images from the run before. */
    static void deleteImages(Path folder) throws IOException {
        if (!Files.isDirectory(folder)) return;
        for (String name : images(folder)) Files.delete(folder.resolve(name));
    }
}
