package pl.marcinchwedczuk.fx98.browser.demo;

import static pl.marcinchwedczuk.fx98.browser.demo.Pix.*;

/** Original icons for the Run and Shut Down dialogs and Calculator, in Windows' 16 colours. */
final class DialogIcons {
    private DialogIcons() { }

    /** Run: a window with a green arrow going into it. */
    static Pix run32() {
        Pix p = new Pix(32, 32);
        p.fill(8, 4, 22, 20, W).box(7, 3, 24, 22, K).fill(8, 4, 22, 4, N);
        p.fill(26, 5, 2, 2, S).fill(23, 5, 2, 2, S);
        p.hl(10, 11, 16, S).hl(10, 14, 12, S).hl(10, 17, 14, S);
        // The arrow, from the bottom left into the window.
        for (int i = 0; i < 9; i++) p.fill(2 + i, 27 - i, 4, 2, DG);
        p.fill(10, 15, 7, 2, LG).fill(15, 15, 2, 7, LG).line(2, 28, 11, 19, K);
        return p;
    }

    /** Shut Down: a computer with a red power button. */
    static Pix shutDown32() {
        Pix p = new Pix(32, 32);
        p.fill(3, 2, 24, 19, S).box(3, 2, 24, 19, K).hl(4, 3, 22, W).vl(4, 3, 17, W);
        p.fill(6, 5, 18, 13, T).box(6, 5, 18, 13, G);
        p.fill(12, 21, 6, 2, G).fill(7, 23, 16, 3, S).box(7, 23, 16, 3, K);
        p.disc(24, 24, 6, R, K);
        p.vl(24, 20, 5, W).line(21, 22, 21, 26, W).line(27, 22, 27, 26, W).hl(22, 28, 5, W);
        return p;
    }

    /** Calculator: a grey case, its display and keys. */
    static Pix calculator16() {
        Pix p = new Pix(16, 16);
        p.fill(2, 0, 12, 16, S).box(2, 0, 12, 16, K);
        p.fill(4, 2, 8, 3, W).box(4, 2, 8, 3, G);
        for (int y = 7; y < 14; y += 2) {
            for (int x = 4; x < 12; x += 2) p.dot(x, y, y == 13 && x == 10 ? R : K);
        }
        return p;
    }
}
