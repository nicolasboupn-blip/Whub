package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/** Typography widgets tx01..tx30 that show the user's own text. Read only. */
final class FGenT {
    private FGenT() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "tx");
        if (i < 0 || i >= 30) return false;
        String t = k.text == null || k.text.trim().length() == 0 ? "HELLO" : k.text.trim();
        String one = t.split("\n")[0];
        String up = one.toUpperCase();
        float gap = k.dp(4f);
        String tpl = up;
        switch (i) {
            case 0: for (int j = 3; j >= 0; j--) Gfx.fit(c, up, tpl, j * k.dp(6f), j * h * 0.1f, w - (3 - j) * k.dp(6f), h * 0.55f + j * h * 0.1f, j == 0 ? k.fg : Gfx.alpha(k.acc, 255 - j * 55), k.tf, Paint.Align.LEFT, 0f); return true;
            case 1: Gfx.fit(c, up, tpl, 0, 0, w, h, k.fg, k.tf, Paint.Align.CENTER, Math.max(1.5f, h * 0.012f)); return true;
            case 2: Gfx.fit(c, up, tpl, k.dp(5f), k.dp(5f), w, h, k.acc, k.tf, Paint.Align.LEFT, 0f); Gfx.fit(c, up, tpl, 0, 0, w - k.dp(5f), h - k.dp(5f), k.fg, k.tf, Paint.Align.LEFT, 0f); return true;
            case 3: c.drawRoundRect(new RectF(0, h * 0.2f, w, h * 0.8f), k.dp(8f), k.dp(8f), Gfx.fill(k.acc)); Gfx.fit(c, up, tpl, w * 0.05f, h * 0.28f, w * 0.95f, h * 0.72f, k.onAcc, k.tf, Paint.Align.CENTER, 0f); return true;
            case 4: c.drawRect(0, h * 0.3f, w, h * 0.7f, Gfx.fill(k.fg)); Gfx.fit(c, up, tpl, w * 0.04f, h * 0.34f, w * 0.96f, h * 0.66f, k.bg, k.tf, Paint.Align.CENTER, 0f); return true;
            case 5: case 6: {
                String s = up.length() > 10 ? up.substring(0, 10) : up;
                int n = Math.max(1, s.length());
                float cw = Math.min((w - gap * (n - 1)) / n, h * 0.7f);
                float x0 = (w - (cw * n + gap * (n - 1))) / 2f, y0 = (h - cw * 1.25f) / 2f;
                for (int j = 0; j < n; j++) {
                    float x = x0 + j * (cw + gap);
                    c.drawRoundRect(new RectF(x, y0, x + cw, y0 + cw * 1.25f), cw * 0.1f, cw * 0.1f, Gfx.fill(i == 5 ? Gfx.alpha(k.dim, 90) : k.acc));
                    Gfx.fit(c, s.substring(j, j + 1), "W", x + cw * 0.12f, y0 + cw * 0.15f, x + cw * 0.88f, y0 + cw * 1.1f, i == 5 ? k.fg : k.onAcc, k.tf, Paint.Align.CENTER, 0f);
                    if (i == 5) c.drawRect(x, y0 + cw * 0.625f - 1f, x + cw, y0 + cw * 0.625f + 1f, Gfx.fill(k.bg));
                }
                return true;
            }
            case 7: { StringBuilder b = new StringBuilder(); for (char ch : up.toCharArray()) b.append(ch).append(' '); Gfx.fit(c, b.toString().trim(), "W W W W W W W W W W", 0, h * 0.25f, w, h * 0.75f, k.fg, k.tf, Paint.Align.CENTER, 0f); return true; }
            case 8: c.drawRect(0, h * 0.14f, w, h * 0.14f + k.dp(3f), Gfx.fill(k.acc)); Gfx.fit(c, up, tpl, 0, h * 0.28f, w, h * 0.72f, k.fg, k.tf, Paint.Align.LEFT, 0f); c.drawRect(0, h * 0.86f - k.dp(3f), w, h * 0.86f, Gfx.fill(k.acc)); return true;
            case 9: Gfx.fit(c, "[", "[", 0, 0, w * 0.1f, h, k.acc, k.mono, Paint.Align.LEFT, 0f); Gfx.fit(c, "]", "]", w * 0.9f, 0, w, h, k.acc, k.mono, Paint.Align.RIGHT, 0f); Gfx.fit(c, one, tpl, w * 0.13f, h * 0.2f, w * 0.87f, h * 0.8f, k.fg, k.tf, Paint.Align.CENTER, 0f); return true;
            case 10: { String[] w2 = t.split("\\s+"); Gfx.fit(c, w2[0].toUpperCase(), tpl, 0, 0, w, h * 0.55f, k.acc, k.tf, Paint.Align.LEFT, 0f); Gfx.txt(c, w2.length > 1 ? t.substring(w2[0].length()).trim() : "", 0, h * 0.86f, Math.min(h * 0.18f, k.dp(15f)), k.dim, Paint.Align.LEFT, k.mono); return true; }
            case 11: { String s = up.replace("\n", ""); float rh = h / Math.max(1, Math.min(s.length(), 7)); for (int j = 0; j < Math.min(s.length(), 7); j++) Gfx.fit(c, s.substring(j, j + 1), "W", 0, j * rh, w, (j + 1) * rh, j % 2 == 0 ? k.fg : k.acc, k.tf, Paint.Align.CENTER, 0f); return true; }
            case 12: { c.save(); c.rotate(-8f, w / 2f, h / 2f); c.drawRect(w * 0.04f, h * 0.22f, w * 0.96f, h * 0.78f, Gfx.fill(k.acc)); Gfx.fit(c, up, tpl, w * 0.1f, h * 0.3f, w * 0.9f, h * 0.7f, k.onAcc, k.tf, Paint.Align.CENTER, 0f); c.restore(); return true; }
            case 13: for (int r = 0; r < 4; r++) Gfx.txt(c, up + "  " + up + "  " + up + "  " + up, -r * k.dp(20f), (r + 1) * h / 4f - h * 0.05f, h * 0.2f, r == 1 ? k.acc : Gfx.alpha(k.dim, 150), Paint.Align.LEFT, k.tf); return true;
            case 14: Gfx.fit(c, up, tpl, -k.dp(3f), 0, w - k.dp(3f), h, k.acc, k.tf, Paint.Align.CENTER, 0f); Gfx.fit(c, up, tpl, k.dp(3f), 0, w + k.dp(3f), h, Gfx.alpha(k.fg, 180), k.tf, Paint.Align.CENTER, 0f); return true;
            case 15: for (int j = 6; j >= 0; j--) Gfx.fit(c, up, tpl, j * k.dp(1.5f), j * k.dp(1.5f), w * 0.92f + j * k.dp(1.5f), h * 0.8f + j * k.dp(1.5f), j == 0 ? k.fg : Gfx.mix(k.acc, k.bg, j * 0.1f), k.tf, Paint.Align.LEFT, 0f); return true;
            case 16: { c.drawRoundRect(new RectF(0, 0, w, h * 0.78f), k.dp(14f), k.dp(14f), Gfx.fill(k.fg)); c.drawRect(w * 0.12f, h * 0.7f, w * 0.26f, h * 0.9f, Gfx.fill(k.fg)); Gfx.fit(c, one, tpl, w * 0.06f, h * 0.12f, w * 0.94f, h * 0.62f, k.bg, k.tf, Paint.Align.CENTER, 0f); return true; }
            case 17: { c.drawRoundRect(new RectF(0, 0, w, h * 0.86f), k.dp(10f), k.dp(10f), Gfx.line(k.fg, k.dp(3f))); c.drawRect(0, 0, w, h * 0.2f, Gfx.fill(k.fg)); for (int j = 0; j < 3; j++) c.drawCircle(k.dp(12f) + j * k.dp(14f), h * 0.1f, k.dp(4f), Gfx.fill(j == 0 ? k.acc : k.bg)); Gfx.fit(c, one, tpl, w * 0.08f, h * 0.3f, w * 0.92f, h * 0.7f, k.fg, k.tf, Paint.Align.CENTER, 0f); return true; }
            case 18: { c.drawRoundRect(new RectF(0, h * 0.2f, w, h * 0.8f), (h * 0.6f) / 2f, (h * 0.6f) / 2f, Gfx.fill(k.acc)); Gfx.fit(c, up, tpl, h * 0.35f, h * 0.3f, w - h * 0.35f, h * 0.7f, k.onAcc, k.tf, Paint.Align.CENTER, 0f); return true; }
            case 19: { Gfx.txt(c, "LOADING", 0, h * 0.2f, Math.min(h * 0.15f, k.dp(12f)), k.dim, Paint.Align.LEFT, k.mono); Gfx.fit(c, up, tpl, 0, h * 0.28f, w, h * 0.68f, k.fg, k.tf, Paint.Align.LEFT, 0f); Gfx.seg(c, 0, h * 0.78f, w, h * 0.88f, 24, 0.72f, k.acc, Gfx.alpha(k.dim, 70), k.dp(2f)); return true; }
            case 20: { c.drawRoundRect(new RectF(0, h * 0.1f, w, h * 0.9f), k.dp(10f), k.dp(10f), Gfx.fill(k.fg)); c.drawRoundRect(new RectF(k.dp(4f), h * 0.1f + k.dp(4f), w - k.dp(4f), h * 0.9f - k.dp(4f)), k.dp(8f), k.dp(8f), Gfx.line(k.bg, k.dp(2f))); Gfx.fit(c, up.length() > 8 ? up.substring(0, 8) : up, "WWWWWWWW", w * 0.12f, h * 0.22f, w * 0.88f, h * 0.78f, k.bg, k.mono, Paint.Align.CENTER, 0f); return true; }
            case 21: { c.drawRect(0, 0, w, h * 0.33f, Gfx.fill(k.acc)); c.drawRect(0, h * 0.33f, w, h * 0.66f, Gfx.fill(k.fg)); c.drawRect(0, h * 0.66f, w, h, Gfx.fill(Gfx.alpha(k.dim, 140))); Gfx.fit(c, up, tpl, w * 0.08f, h * 0.12f, w * 0.92f, h * 0.88f, k.bg, k.tf, Paint.Align.CENTER, 0f); return true; }
            case 22: { Gfx.fit(c, up, tpl, 0, h * 0.1f, w, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f); float x = 0, y = h * 0.86f; while (x < w) { c.drawRect(x, y, Math.min(w, x + k.dp(10f)), y + k.dp(3f), Gfx.fill(k.acc)); x += k.dp(16f); } return true; }
            case 23: { Gfx.txt(c, "NOTE", 0, h * 0.14f, Math.min(h * 0.14f, k.dp(11f)), k.acc, Paint.Align.LEFT, k.mono); c.drawRect(0, h * 0.2f, w, h * 0.2f + k.dp(1.5f), Gfx.fill(Gfx.alpha(k.dim, 120))); Gfx.wrap(c, t, 0, h * 0.26f, w, h, k.fg, k.tf, Paint.Align.LEFT, h * 0.3f); return true; }
            case 24: Gfx.wrap(c, t, 0, 0, w, h, k.fg, k.tf, Paint.Align.LEFT, h * 0.4f); return true;
            case 25: Gfx.wrap(c, t, 0, 0, w, h, k.acc, k.tf, Paint.Align.CENTER, h * 0.4f); return true;
            case 26: Gfx.fit(c, one, tpl, 0, 0, w, h * 0.8f, k.fg, k.mono, Paint.Align.LEFT, 0f); Gfx.seg(c, 0, h * 0.86f, w, h * 0.92f, 6, 1f, k.acc, k.dim, k.dp(2f)); return true;
            case 27: { for (int r = 0; r < 3; r++) Gfx.fit(c, up, tpl, 0, r * h / 3f, w, (r + 1) * h / 3f - gap, r == 1 ? k.acc : Gfx.alpha(k.fg, r == 0 ? 120 : 255), k.tf, Paint.Align.LEFT, r == 2 ? 0f : 0f); return true; }
            case 28: { Gfx.txt(c, "\u201C", 0, h * 0.5f, h * 0.8f, k.acc, Paint.Align.LEFT, k.tf); Gfx.wrap(c, t, h * 0.4f, h * 0.1f, w, h * 0.9f, k.fg, k.tf, Paint.Align.LEFT, h * 0.34f); return true; }
            default: { Gfx.fit(c, up, tpl, 0, 0, w, h * 0.62f, k.fg, k.tf, Paint.Align.RIGHT, 0f); c.drawRect(w * 0.55f, h * 0.7f, w, h * 0.7f + k.dp(3f), Gfx.fill(k.acc)); Gfx.txt(c, t.length() > 24 ? "" : "MY WIDGET", w, h * 0.95f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.RIGHT, k.mono); return true; }
        }
    }
}
