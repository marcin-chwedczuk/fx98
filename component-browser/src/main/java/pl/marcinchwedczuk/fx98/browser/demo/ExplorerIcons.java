package pl.marcinchwedczuk.fx98.browser.demo;

import static pl.marcinchwedczuk.fx98.browser.demo.Pix.*;

/**
 * The Explorer demo's icons: original, simple drawings (16x16 for the tree
 * the toolbar and the status bar, 32x32 for the folder view).
 * The toolbar's are grey, as Internet Explorer shows its buttons until the
 * mouse is over them.
 */
final class ExplorerIcons {
    private ExplorerIcons() { }

    // ---- 16x16 ----

    static Pix folder16(boolean faded) {
        return folder(new Pix(16, 16), 0, 2, 15, 12, faded);
    }

    /** A folder: a tab on the left, the body below it, outlined in olive. */
    private static Pix folder(Pix p, int x, int y, int w, int h, boolean faded) {
        int face = faded ? LY : Y, edge = faded ? FY : O, light = faded ? W : LY;
        int tab = Math.max(5, w * 2 / 5);
        p.fill(x + 1, y + 1, tab - 1, 2, face).hl(x + 1, y, tab - 2, edge).dot(x, y + 1, edge).dot(x + tab - 1, y + 1, edge);
        p.fill(x + 1, y + 2, w - 2, h - 3, face).box(x, y + 2, w, h - 2, edge);
        p.hl(x + 1, y + 3, w - 3, light).vl(x + 1, y + 3, h - 5, light);
        if (!faded) p.hl(x + 1, y + h, w, K).vl(x + w, y + 3, h - 2, K);
        return p;
    }

    static Pix explorer16() {
        Pix p = folder16(false);
        p.disc(9, 9, 3, C, K).line(11, 11, 14, 14, K).line(12, 11, 15, 14, M);
        return p;
    }

    static Pix desktop16() {
        Pix p = new Pix(16, 16);
        p.fill(1, 1, 14, 10, T).box(0, 0, 16, 12, K).fill(2, 2, 5, 3, W).box(2, 2, 5, 3, N).dot(10, 6, Y).dot(11, 6, Y);
        p.fill(5, 12, 6, 2, S).hl(3, 14, 10, G).hl(3, 15, 10, K);
        return p;
    }

    static Pix documents16() {
        Pix p = folder16(false);
        p.fill(4, 1, 8, 7, W).box(4, 0, 8, 8, G).hl(6, 2, 4, B).hl(6, 4, 4, B);
        return p;
    }

    static Pix computer16() {
        Pix p = new Pix(16, 16);
        p.fill(2, 1, 12, 9, S).box(2, 0, 12, 10, K).fill(4, 2, 8, 6, T).box(4, 2, 8, 6, G);
        p.fill(5, 10, 6, 1, G).fill(1, 11, 14, 3, S).box(0, 11, 16, 4, K).hl(9, 12, 4, G);
        return p;
    }

    static Pix floppy16() {
        Pix p = new Pix(16, 16);
        p.fill(1, 6, 14, 7, S).box(0, 6, 16, 8, K).hl(1, 7, 13, W).hl(4, 9, 8, K).dot(12, 11, LG);
        p.fill(4, 1, 8, 5, N).fill(6, 2, 4, 3, S).box(3, 0, 10, 6, K);
        return p;
    }

    static Pix drive16() {
        Pix p = new Pix(16, 16);
        p.fill(1, 6, 14, 6, S).box(0, 5, 16, 8, K).hl(1, 6, 14, W).vl(1, 6, 6, W).hl(1, 11, 14, G);
        p.hl(3, 9, 7, G).dot(12, 9, LG);
        return p;
    }

    static Pix cd16() {
        Pix p = drive16();
        p.disc(8, 5, 5, S, G).disc(8, 5, 1, W, K).dot(6, 3, C).dot(10, 7, Y).dot(5, 6, R);
        return p;
    }

    static Pix controlPanel16() {
        Pix p = folder16(false);
        p.fill(4, 6, 8, 6, S).box(4, 6, 8, 6, K).fill(5, 7, 2, 2, R).fill(8, 7, 2, 2, B).fill(5, 9, 2, 2, DG).fill(8, 9, 2, 2, Y);
        return p;
    }

    static Pix network16() {
        Pix p = new Pix(16, 16);
        p.fill(1, 1, 7, 5, T).box(0, 0, 9, 7, K).fill(8, 7, 7, 5, T).box(7, 6, 9, 7, K);
        p.hl(2, 8, 3, K).vl(4, 7, 6, K).hl(2, 13, 12, G).vl(11, 13, 2, K).hl(9, 15, 5, K);
        return p;
    }

    static Pix recycleBin16() {
        Pix p = new Pix(16, 16);
        p.fill(3, 3, 10, 12, S).box(2, 2, 12, 13, K).hl(1, 2, 14, K).fill(5, 1, 6, 1, K);
        p.vl(5, 5, 8, G).vl(8, 5, 8, G).vl(11, 5, 8, G).disc(8, 8, 2, LG, DG);
        return p;
    }

    static Pix briefcase16() {
        Pix p = new Pix(16, 16);
        p.box(5, 2, 6, 3, K).fill(1, 5, 14, 9, O).box(0, 4, 16, 11, K).hl(1, 5, 14, Y).hl(1, 8, 14, K).fill(7, 7, 2, 3, Y);
        return p;
    }

    // ---- 32x32 ----

    static Pix folder32(boolean faded) {
        return folder(new Pix(32, 32), 1, 6, 29, 22, faded);
    }

    /** A sheet of paper, its top right corner folded over. */
    private static Pix page32() {
        Pix p = new Pix(32, 32);
        for (int y = 1; y < 31; y++) {
            for (int x = 6; x < 27; x++) {
                if (x < 21 || x - 21 < y) p.dot(x, y, W);
            }
        }
        // The fold: a grey triangle under the cut corner.
        for (int y = 1; y < 6; y++) p.hl(22, y, y, S);
        p.hl(5, 0, 17, K).line(21, 0, 27, 6, K).vl(5, 0, 32, K).vl(27, 6, 26, K).hl(5, 31, 23, K)
                .vl(21, 0, 7, K).hl(21, 6, 6, K).vl(28, 7, 25, G).hl(6, 32 - 1, 22, K);
        return p;
    }

    static Pix textPage32() {
        Pix p = page32();
        for (int y = 7; y < 27; y += 2) p.hl(9, y, y % 6 == 1 ? 10 : 14, G);
        return p;
    }

    static Pix settingsPage32() {
        Pix p = page32();
        p.fill(9, 9, 14, 12, S).box(8, 8, 16, 14, K).fill(9, 9, 14, 2, N).fill(10, 12, 3, 3, R).fill(14, 12, 3, 3, B)
                .fill(18, 12, 3, 3, DG).hl(10, 17, 11, G).hl(10, 19, 8, G);
        return p;
    }

    static Pix systemPage32() {
        Pix p = page32();
        gear(p, 15, 15, Y);
        return p;
    }

    private static void gear(Pix p, int cx, int cy, int face) {
        for (int a = 0; a < 8; a++) {
            double t = a * Math.PI / 4;
            int tx = cx + (int) Math.round(Math.cos(t) * 6), ty = cy + (int) Math.round(Math.sin(t) * 6);
            p.fill(tx - 1, ty - 1, 3, 3, K);
        }
        p.disc(cx, cy, 5, face, K).disc(cx, cy, 1, W, K);
    }

    static Pix program32() {
        Pix p = new Pix(32, 32);
        p.fill(2, 5, 28, 22, S).box(1, 4, 30, 24, K).fill(3, 6, 26, 3, N).fill(26, 7, 2, 1, W)
                .fill(3, 10, 26, 15, W).box(3, 10, 26, 16, G).hl(2, 28, 30, G).vl(31, 5, 24, G);
        return p;
    }

    // ---- 16x16 files (the folder in Details view) ----

    /** A small sheet of paper, its top right corner folded over. */
    private static Pix page16() {
        Pix p = new Pix(16, 16);
        for (int y = 1; y < 15; y++) {
            for (int x = 3; x < 13; x++) {
                if (x - 10 < y) p.dot(x, y, W);
            }
        }
        // The fold: a grey triangle under the cut corner.
        p.dot(11, 2, S).hl(11, 3, 2, S);
        p.hl(2, 0, 9, K).line(10, 0, 13, 3, K).vl(13, 3, 13, K).hl(2, 15, 12, K).vl(2, 0, 16, K)
                .vl(10, 0, 4, K).hl(10, 3, 3, K);
        return p;
    }

    static Pix textPage16() {
        Pix p = page16();
        for (int y = 5; y < 14; y += 2) p.hl(4, y, y == 13 ? 5 : 8, G);
        return p;
    }

    /** A file of no known type: a window on a page. */
    static Pix settingsPage16() {
        Pix p = page16();
        p.fill(4, 6, 8, 6, S).box(4, 5, 8, 7, K).hl(5, 6, 6, N).dot(6, 9, R).dot(8, 9, B).dot(10, 9, DG);
        return p;
    }

    static Pix systemPage16() {
        Pix p = page16();
        p.disc(7, 9, 3, Y, K).dot(7, 9, W).dot(7, 4, K).dot(7, 14, K).dot(2 + 1, 9, K).dot(11, 9, K)
                .dot(4, 6, K).dot(10, 6, K).dot(4, 12, K).dot(10, 12, K);
        return p;
    }

    /** A batch file: a page with a window and a gear. */
    static Pix batchPage16() {
        Pix p = page16();
        p.fill(4, 5, 8, 2, N).box(4, 5, 8, 7, K).disc(8, 9, 2, Y, K);
        return p;
    }

    /** A program without its own icon: a plain window. */
    static Pix program16() {
        Pix p = new Pix(16, 16);
        p.fill(1, 2, 14, 12, W).box(0, 1, 16, 14, K).fill(1, 2, 14, 2, N).dot(13, 2, W).box(1, 4, 14, 10, S);
        return p;
    }

    /** The MS-DOS prompt's shortcut: a black screen with a prompt, the shortcut arrow over it. */
    static Pix dosShortcut16() {
        Pix p = new Pix(16, 16);
        p.fill(0, 1, 16, 11, S).box(0, 1, 16, 11, K).fill(2, 3, 12, 7, K)
                .hl(3, 5, 2, W).dot(5, 6, W).hl(3, 7, 2, W).hl(7, 7, 3, W);
        p.fill(0, 10, 7, 6, W).box(0, 10, 7, 6, K).line(2, 14, 5, 11, K).hl(3, 11, 3, K).vl(5, 11, 3, K);
        return p;
    }

    /** A drive, as in the address bar's list and the web view's picture. */
    static Pix drive32() {
        Pix p = new Pix(32, 16);
        p.fill(1, 3, 30, 10, S).box(0, 2, 32, 12, K).hl(1, 3, 30, W).vl(1, 3, 10, W).hl(1, 12, 30, G).vl(30, 3, 10, G)
                .hl(4, 7, 22, G).hl(4, 9, 22, G).fill(26, 5, 3, 2, LG);
        return p;
    }

    // ---- 16x16, Internet Explorer's toolbar (grey until hovered) ----

    static Pix back16(boolean enabled) {
        Pix p = new Pix(16, 16);
        int f = enabled ? G : S;
        for (int i = 0; i < 6; i++) p.vl(1 + i, 7 - i, 2 * i + 2, f);
        p.fill(7, 5, 7, 6, f);
        p.line(1, 7, 6, 2, K).line(1, 8, 6, 13, K).vl(6, 2, 3, K).vl(6, 11, 3, K)
                .hl(6, 4, 9, K).hl(6, 11, 9, K).vl(14, 4, 8, K);
        return p;
    }

    static Pix forward16(boolean enabled) {
        Pix back = back16(enabled), p = new Pix(16, 16);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) p.dot(15 - x, y, back.p[y * 16 + x]);
        return p;
    }

    static Pix up16() {
        Pix p = new Pix(16, 16);
        p.fill(1, 5, 14, 9, S).box(1, 4, 14, 10, K).hl(2, 3, 5, K);
        p.vl(8, 6, 6, K).line(5, 9, 8, 6, K).line(11, 9, 8, 6, K);
        return p;
    }

    static Pix search16() {
        Pix p = new Pix(16, 16);
        p.disc(6, 6, 5, S, K).disc(6, 6, 2, W, G).line(10, 10, 14, 14, K).line(11, 10, 15, 14, K).line(10, 11, 14, 15, G);
        return p;
    }

    static Pix folders16() {
        Pix p = new Pix(16, 16);
        folder(p, 0, 1, 9, 7, false);
        folder(p, 5, 6, 10, 8, false);
        return p;
    }

    static Pix history16() {
        Pix p = new Pix(16, 16);
        p.disc(8, 8, 7, S, K).disc(8, 8, 5, W, G).vl(8, 4, 5, K).hl(8, 8, 4, K);
        return p;
    }

    static Pix moveTo16() {
        Pix p = new Pix(16, 16);
        p.fill(2, 1, 7, 9, W).box(1, 0, 9, 11, G).hl(3, 3, 5, G).hl(3, 5, 5, G);
        folder(p, 4, 7, 11, 7, false);
        for (int i = 0; i < 16 * 16; i++) {
            if (p.p[i] == Y || p.p[i] == LY) p.p[i] = S;
            else if (p.p[i] == O) p.p[i] = G;
        }
        p.line(11, 1, 14, 4, K).hl(12, 4, 3, K).vl(14, 2, 3, K);
        return p;
    }

    static Pix copyTo16() {
        Pix p = moveTo16();
        p.fill(11, 0, 5, 6, 0).fill(12, 0, 4, 5, W).box(11, 0, 5, 6, G);
        return p;
    }

    static Pix delete16() {
        Pix p = new Pix(16, 16);
        for (int i = 0; i < 11; i++) p.fill(2 + i, 2 + i, 2, 1, K).fill(12 - i, 2 + i, 2, 1, K);
        return p;
    }

    static Pix undo16() {
        Pix p = new Pix(16, 16);
        p.line(2, 6, 5, 3, K).line(2, 6, 5, 9, K).hl(3, 6, 8, K)
                .line(11, 6, 13, 8, K).vl(13, 8, 3, K).line(13, 11, 11, 13, K);
        return p;
    }

    static Pix views16() {
        Pix p = new Pix(16, 16);
        p.fill(1, 2, 14, 12, W).box(1, 2, 14, 12, K).hl(2, 3, 12, N);
        for (int y = 6; y < 13; y += 3) for (int x = 3; x < 13; x += 4) p.fill(x, y, 2, 2, G);
        return p;
    }

    static Pix go16() {
        Pix p = new Pix(16, 16);
        p.vl(3, 6, 8, K).line(3, 6, 6, 3, K).hl(6, 3, 4, K).line(10, 1, 13, 4, K).line(10, 7, 13, 4, K)
                .vl(10, 1, 7, K).dot(11, 2, G).dot(11, 6, G).dot(12, 4, G).hl(4, 4, 6, G);
        return p;
    }

    /** The close glyph of the Folders bar: 8x7. */
    static Pix close8() {
        Pix p = new Pix(8, 7);
        for (int i = 0; i < 7; i++) p.fill(i, i, 2, 1, K).fill(6 - i, i, 2, 1, K);
        return p;
    }
}
