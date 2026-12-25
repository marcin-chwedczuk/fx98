package pl.marcinchwedczuk.fx98.browser.demo;

/** A small pixel painter for the demo's icons: rectangles, lines and dots in Windows' 16 colours. */
final class Pix {
    static final int K = 0xff000000, W = 0xffffffff, G = 0xff808080, S = 0xffc0c0c0, D = 0xff404040;
    static final int Y = 0xffffff00, O = 0xff808000, LY = 0xffffffc0, FY = 0xffe0e0a0;
    static final int N = 0xff000080, B = 0xff0000ff, R = 0xffff0000, M = 0xff800000;
    static final int C = 0xff00ffff, T = 0xff008080, LG = 0xff00ff00, DG = 0xff008000;

    final int w, h;
    final int[] p;

    Pix(int w, int h) {
        this.w = w;
        this.h = h;
        this.p = new int[w * h];
    }

    Pix dot(int x, int y, int c) {
        if (x >= 0 && y >= 0 && x < w && y < h) p[y * w + x] = c;
        return this;
    }

    Pix fill(int x, int y, int fw, int fh, int c) {
        for (int j = y; j < y + fh; j++) for (int i = x; i < x + fw; i++) dot(i, j, c);
        return this;
    }

    /** A 1px outline. */
    Pix box(int x, int y, int bw, int bh, int c) {
        hl(x, y, bw, c).hl(x, y + bh - 1, bw, c).vl(x, y, bh, c).vl(x + bw - 1, y, bh, c);
        return this;
    }

    Pix hl(int x, int y, int len, int c) {
        return fill(x, y, len, 1, c);
    }

    Pix vl(int x, int y, int len, int c) {
        return fill(x, y, 1, len, c);
    }

    Pix line(int x0, int y0, int x1, int y1, int c) {
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
        while (true) {
            dot(x0, y0, c);
            if (x0 == x1 && y0 == y1) return this;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
    }

    /** A filled disc with an outline. */
    Pix disc(int cx, int cy, int r, int fillColor, int outline) {
        for (int j = -r; j <= r; j++) {
            for (int i = -r; i <= r; i++) {
                int d = i * i + j * j;
                if (d <= r * r) dot(cx + i, cy + j, d >= (r - 1) * (r - 1) + (r > 3 ? 1 : 0) ? outline : fillColor);
            }
        }
        return this;
    }

    PixelIcon icon() {
        return new PixelIcon(w, h, p);
    }
}
