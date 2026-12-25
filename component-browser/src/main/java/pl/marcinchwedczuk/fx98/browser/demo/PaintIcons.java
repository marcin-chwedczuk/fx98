package pl.marcinchwedczuk.fx98.browser.demo;

import static pl.marcinchwedczuk.fx98.browser.demo.Pix.*;

/** Original 16x16 icons for the demo's Paint: the window's and the tool box's sixteen tools. */
final class PaintIcons {
    private PaintIcons() { }

    /** The window icon: a brush over a picture. */
    static Pix app16() {
        Pix p = new Pix(16, 16);
        p.fill(1, 4, 12, 11, W).box(1, 4, 12, 11, K);
        p.fill(3, 10, 3, 3, R).fill(7, 9, 4, 4, B).fill(4, 6, 3, 3, Y);
        p.line(9, 8, 14, 1, O).line(10, 8, 15, 1, O).fill(8, 8, 2, 2, K);
        return p;
    }

    /** The tools in the tool box's order, two to a row. */
    static Pix[] tools() {
        return new Pix[] {
                freeFormSelect(), select(), eraser(), fill(), pickColor(), magnifier(), pencil(), brush(),
                airbrush(), text(), line(), curve(), rectangle(), polygon(), ellipse(), roundedRectangle() };
    }

    private static Pix dotted(Pix p, int x0, int y0, int x1, int y1) {
        int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= n; i += 2) {
            p.dot(x0 + Math.round((x1 - x0) * i / (float) Math.max(n, 1)),
                    y0 + Math.round((y1 - y0) * i / (float) Math.max(n, 1)), K);
        }
        return p;
    }

    static Pix freeFormSelect() {
        Pix p = new Pix(16, 16);
        int[][] star = { { 7, 1 }, { 9, 6 }, { 14, 6 }, { 10, 9 }, { 12, 14 }, { 7, 11 }, { 2, 14 }, { 4, 9 }, { 0, 6 }, { 5, 6 } };
        for (int i = 0; i < star.length; i++) {
            int[] a = star[i], b = star[(i + 1) % star.length];
            dotted(p, a[0], a[1], b[0], b[1]);
        }
        return p;
    }

    static Pix select() {
        Pix p = new Pix(16, 16);
        return dotted(dotted(dotted(dotted(p, 1, 3, 14, 3), 14, 3, 14, 12), 14, 12, 1, 12), 1, 12, 1, 3);
    }

    static Pix eraser() {
        Pix p = new Pix(16, 16);
        for (int i = 0; i < 6; i++) p.hl(5 - i + 4, 4 + i, 8, Y);
        p.line(9, 3, 15, 3, K).line(9, 3, 3, 9, K).line(15, 3, 9, 9, K).hl(3, 9, 7, K)
                .fill(3, 10, 7, 3, W).line(3, 9, 3, 12, K).hl(3, 12, 7, K).line(9, 12, 15, 6, K).vl(15, 3, 4, K);
        return p;
    }

    static Pix fill() {
        Pix p = new Pix(16, 16);
        p.fill(6, 4, 7, 8, T).box(6, 4, 7, 8, K).line(6, 4, 9, 1, K).line(12, 4, 9, 1, K);
        p.fill(2, 4, 3, 9, K).dot(1, 12, K).dot(3, 13, K);
        return p;
    }

    static Pix pickColor() {
        Pix p = new Pix(16, 16);
        p.fill(11, 1, 4, 4, K).line(4, 11, 11, 4, K).line(5, 12, 12, 5, K).line(4, 12, 10, 6, W);
        p.hl(1, 14, 5, T).hl(2, 13, 3, T).dot(2, 13, C);
        return p;
    }

    static Pix magnifier() {
        Pix p = new Pix(16, 16);
        p.disc(6, 6, 5, W, K).dot(4, 4, S).dot(4, 5, S).dot(5, 4, S);
        p.line(10, 10, 14, 14, N).line(11, 10, 15, 14, N).line(10, 11, 14, 15, B);
        return p;
    }

    static Pix pencil() {
        Pix p = new Pix(16, 16);
        for (int i = 0; i < 9; i++) p.fill(5 + i, 11 - i, 2, 2, Y);
        p.line(4, 11, 12, 3, K).line(6, 13, 14, 5, K).fill(12, 1, 3, 3, R).dot(15, 3, K).dot(12, 0, K);
        p.fill(3, 13, 2, 2, K).dot(2, 15, K);
        return p;
    }

    static Pix brush() {
        Pix p = new Pix(16, 16);
        p.fill(7, 1, 2, 6, O).fill(5, 7, 6, 2, Y).box(5, 7, 6, 2, K);
        p.fill(5, 9, 6, 6, W).box(5, 9, 6, 6, K).vl(7, 11, 4, K).vl(9, 11, 4, K);
        return p;
    }

    static Pix airbrush() {
        Pix p = new Pix(16, 16);
        p.fill(8, 5, 6, 6, B).box(8, 5, 6, 6, N).fill(10, 3, 2, 2, K);
        for (int y = 2; y < 15; y += 2) for (int x = 1; x < 7; x += 2) if ((x + y) % 4 == 1) p.dot(x, y, B);
        return p;
    }

    static Pix text() {
        Pix p = new Pix(16, 16);
        p.line(3, 14, 8, 1, K).line(4, 14, 9, 1, K).line(8, 1, 13, 14, K).line(9, 1, 14, 14, K).hl(5, 9, 7, K);
        p.hl(1, 14, 5, K).hl(11, 14, 5, K);
        return p;
    }

    static Pix line() {
        Pix p = new Pix(16, 16);
        return p.line(2, 2, 13, 13, K);
    }

    static Pix curve() {
        Pix p = new Pix(16, 16);
        p.line(8, 1, 10, 3, K).line(10, 3, 6, 7, K).line(6, 7, 9, 10, K).line(9, 10, 6, 14, K);
        return p;
    }

    static Pix rectangle() {
        Pix p = new Pix(16, 16);
        return p.fill(1, 4, 14, 8, S).box(1, 4, 14, 8, K);
    }

    static Pix polygon() {
        Pix p = new Pix(16, 16);
        p.line(5, 2, 14, 2, K).line(5, 2, 1, 13, K).hl(1, 13, 13, K).vl(13, 9, 5, K).line(9, 8, 13, 8, K).line(14, 2, 9, 8, K);
        for (int y = 3; y < 13; y++) for (int x = 2; x < 13; x++) {
            if (p.p[y * 16 + x] == 0 && x > 5 - (y - 2) * 4 / 11 && (y > 8 || x < 14 - (y - 2))) p.dot(x, y, S);
        }
        return p;
    }

    static Pix ellipse() {
        Pix p = new Pix(16, 16);
        p.fill(3, 5, 10, 6, S).hl(4, 4, 8, K).hl(4, 11, 8, K).vl(1, 6, 4, K).vl(14, 6, 4, K)
                .dot(2, 5, K).dot(3, 5, K).dot(12, 5, K).dot(13, 5, K).dot(2, 10, K).dot(3, 10, K).dot(12, 10, K).dot(13, 10, K)
                .fill(2, 6, 12, 4, S);
        return p;
    }

    static Pix roundedRectangle() {
        Pix p = new Pix(16, 16);
        p.fill(2, 4, 12, 8, S).hl(3, 3, 10, K).hl(3, 12, 10, K).vl(1, 5, 6, K).vl(14, 5, 6, K)
                .dot(2, 4, K).dot(13, 4, K).dot(2, 11, K).dot(13, 11, K);
        return p;
    }
}
