package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.Random;

/** Generative art that changes every day. ar01..ar40 = 20 patterns x 2 palettes. */
final class FGenA {
    private FGenA() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "ar");
        if (i < 0 || i >= 40) return false;
        long day = Logic.today();
        Random r = new Random(day * 7919L + i * 104729L);
        int[] pal = i < 20
            ? new int[] {k.acc, k.fg, k.dim, Gfx.alpha(k.fg, 70)}
            : new int[] {k.acc, Gfx.mix(k.acc, k.bg, 0.55f), k.fg, Gfx.alpha(k.dim, 150)};
        if (i >= 20) c.drawRect(0, 0, w, h, Gfx.fill(Gfx.mix(k.bg, k.acc, 0.12f)));
        c.save();
        c.clipRect(0, 0, w, h);
        pattern(c, w, h, k, r, pal, i % 20);
        c.restore();
        return true;
    }

    static int pick(int[] pal, Random r) { return pal[r.nextInt(pal.length)]; }

    static void pattern(Canvas c, float w, float h, Cfg k, Random r, int[] pal, int p) {
        float m = Math.max(w, h);
        switch (p) {
            case 0: {
                float cx = w * (0.25f + r.nextFloat() * 0.5f), cy = h * (0.25f + r.nextFloat() * 0.5f);
                for (int j = 9; j >= 1; j--) c.drawCircle(cx, cy, m * 0.09f * j, Gfx.fill(pal[j % pal.length]));
                break;
            }
            case 1: {
                int n = 60;
                for (int j = 0; j < n; j++) c.drawCircle(r.nextFloat() * w, r.nextFloat() * h, h * (0.02f + r.nextFloat() * 0.07f), Gfx.fill(pick(pal, r)));
                break;
            }
            case 2: {
                int cols = Math.max(2, Math.round(w / (h / 2.2f))), rows = 2;
                float cw = w / cols, ch = h / rows;
                for (int a = 0; a < cols; a++) for (int b = 0; b < rows; b++) {
                    float x = a * cw, y = b * ch, s = Math.min(cw, ch) * 0.86f;
                    float ox = x + (cw - s) / 2f, oy = y + (ch - s) / 2f;
                    Paint f = Gfx.fill(pick(pal, r));
                    switch (r.nextInt(4)) {
                        case 0: c.drawCircle(ox + s / 2f, oy + s / 2f, s / 2f, f); break;
                        case 1: c.drawRect(ox, oy, ox + s, oy + s, f); break;
                        case 2: { Path t = new Path(); t.moveTo(ox, oy + s); t.lineTo(ox + s, oy + s); t.lineTo(ox + s / 2f, oy); t.close(); c.drawPath(t, f); break; }
                        default: c.drawArc(new RectF(ox, oy, ox + s * 2, oy + s * 2), 180f, 90f, true, f);
                    }
                }
                break;
            }
            case 3: {
                c.save();
                c.rotate(-28f + r.nextInt(20), w / 2f, h / 2f);
                float y = -m;
                while (y < m * 2) {
                    float th = m * (0.02f + r.nextFloat() * 0.07f);
                    c.drawRect(-m, y, m * 2, y + th, Gfx.fill(pick(pal, r)));
                    y += th + m * (0.01f + r.nextFloat() * 0.05f);
                }
                c.restore();
                break;
            }
            case 4: {
                for (int b = 0; b < 6; b++) {
                    Path pa = new Path();
                    float base = h * (0.2f + b * 0.14f), amp = h * (0.04f + r.nextFloat() * 0.08f), ph = r.nextFloat() * 6.28f, fr = 2f + r.nextFloat() * 3f;
                    pa.moveTo(0, h);
                    for (int x = 0; x <= 40; x++) pa.lineTo(w * x / 40f, base + (float) Math.sin(ph + x / 40f * fr * 6.28f) * amp);
                    pa.lineTo(w, h); pa.close();
                    c.drawPath(pa, Gfx.fill(pal[b % pal.length]));
                }
                break;
            }
            case 5: {
                float[] xs = {0, w * (0.2f + r.nextFloat() * 0.2f), w * (0.55f + r.nextFloat() * 0.25f), w};
                float[] ys = {0, h * (0.3f + r.nextFloat() * 0.3f), h};
                for (int a = 0; a < 3; a++) for (int b = 0; b < 2; b++) {
                    int col = r.nextInt(3) == 0 ? pick(pal, r) : Gfx.alpha(k.fg, 235);
                    c.drawRect(xs[a], ys[b], xs[a + 1], ys[b + 1], Gfx.fill(a == 1 && b == 0 ? pal[0] : (r.nextInt(2) == 0 ? pal[1] : col)));
                }
                Paint ln = Gfx.fill(k.bg);
                float t = Math.max(3f, h * 0.035f);
                for (int a = 1; a < 3; a++) c.drawRect(xs[a] - t / 2f, 0, xs[a] + t / 2f, h, ln);
                c.drawRect(0, ys[1] - t / 2f, w, ys[1] + t / 2f, ln);
                break;
            }
            case 6: {
                float s = h / 4f;
                int cols = (int) Math.ceil(w / s);
                Paint ln = Gfx.line(pal[0], Math.max(3f, s * 0.18f));
                for (int a = 0; a < cols; a++) for (int b = 0; b < 4; b++) {
                    float x = a * s, y = b * s;
                    RectF o1, o2;
                    if (r.nextBoolean()) { o1 = new RectF(x - s / 2f, y - s / 2f, x + s / 2f, y + s / 2f); o2 = new RectF(x + s / 2f, y + s / 2f, x + s * 1.5f, y + s * 1.5f);
                        c.drawArc(o1, 0f, 90f, false, ln); c.drawArc(o2, 180f, 90f, false, ln);
                    } else { o1 = new RectF(x + s / 2f, y - s / 2f, x + s * 1.5f, y + s / 2f); o2 = new RectF(x - s / 2f, y + s / 2f, x + s / 2f, y + s * 1.5f);
                        c.drawArc(o1, 90f, 90f, false, ln); c.drawArc(o2, 270f, 90f, false, ln); }
                }
                break;
            }
            case 7: {
                float cx = w * (0.2f + r.nextFloat() * 0.6f), cy = h * (0.2f + r.nextFloat() * 0.6f);
                int n = 28;
                for (int j = 0; j < n; j++) {
                    float a = j * 360f / n + r.nextInt(6);
                    Gfx.bar(c, cx, cy, a, m * 0.05f, m * (0.4f + r.nextFloat() * 0.6f), m * (0.004f + r.nextFloat() * 0.012f), Gfx.fill(pick(pal, r)));
                }
                c.drawCircle(cx, cy, h * 0.07f, Gfx.fill(pal[0]));
                break;
            }
            case 8: {
                int rows = 5; float ch = h / rows, cw = ch * 1.1f;
                for (int b = 0; b < rows; b++) {
                    float sh = r.nextFloat() * cw * 2f;
                    for (int a = -2; a < w / cw + 2; a++) if ((a + b) % 2 == 0) {
                        float x = a * cw + sh; c.drawRect(x, b * ch, x + cw, (b + 1) * ch, Gfx.fill(pal[(b + 1) % pal.length]));
                    }
                }
                break;
            }
            case 9: {
                int n = Math.max(8, (int) (w / (h * 0.12f)));
                float bw = w / n;
                for (int a = 0; a < n; a++) {
                    float bh = h * (0.15f + r.nextFloat() * 0.8f);
                    c.drawRect(a * bw + bw * 0.1f, h - bh, (a + 1) * bw - bw * 0.1f, h, Gfx.fill(a == n / 2 ? pal[0] : pal[1 + a % 3]));
                }
                break;
            }
            case 10: {
                float cx = w / 2f, cy = h / 2f;
                for (int j = 1; j < 220; j++) {
                    float a = (float) (j * 2.39996323), rr = (float) Math.sqrt(j) * h * 0.034f;
                    c.drawCircle(cx + (float) Math.cos(a) * rr * (w / h > 1.5f ? 1.8f : 1f), cy + (float) Math.sin(a) * rr, h * 0.012f + j * h * 0.00012f, Gfx.fill(j % 9 == 0 ? pal[0] : pal[1]));
                }
                break;
            }
            case 11: {
                float cx = w / 2f, cy = h / 2f, s = h * 0.46f;
                for (int j = 0; j < 14; j++) {
                    c.save(); c.rotate(j * (4f + r.nextInt(2)), cx, cy);
                    float q = s * (1f - j * 0.055f);
                    c.drawRect(cx - q, cy - q, cx + q, cy + q, Gfx.line(j % 3 == 0 ? pal[0] : pal[1], Math.max(2f, h * 0.012f)));
                    c.restore();
                }
                break;
            }
            case 12: {
                float s = h / 3f;
                for (int a = 0; a < Math.ceil(w / s); a++) for (int b = 0; b < 3; b++) {
                    float x = a * s, y = b * s;
                    Path t1 = new Path(), t2 = new Path();
                    t1.moveTo(x, y); t1.lineTo(x + s, y); t1.lineTo(x, y + s); t1.close();
                    t2.moveTo(x + s, y); t2.lineTo(x + s, y + s); t2.lineTo(x, y + s); t2.close();
                    c.drawPath(t1, Gfx.fill(pick(pal, r))); c.drawPath(t2, Gfx.fill(pick(pal, r)));
                }
                break;
            }
            case 13: {
                int cols = 28, rows = 9;
                float cw = w / cols, ch = h / rows;
                for (int a = 0; a < cols; a++) for (int b = 0; b < rows; b++) {
                    float t = (float) a / cols + (r.nextFloat() - 0.5f) * 0.12f;
                    c.drawCircle(a * cw + cw / 2f, b * ch + ch / 2f, Math.min(cw, ch) * 0.5f * Math.max(0.05f, t), Gfx.fill(pal[0]));
                }
                break;
            }
            case 14: {
                float cx = w / 2f, cy = h / 2f;
                for (int j = 1; j <= 6; j++) {
                    float rr = h * 0.08f * j + h * 0.03f;
                    c.drawCircle(cx, cy, rr, Gfx.line(pal[3], Math.max(1.5f, h * 0.008f)));
                    float a = r.nextInt(360);
                    c.drawCircle(Gfx.px(cx, rr, a), Gfx.py(cy, rr, a), h * 0.03f + j * h * 0.004f, Gfx.fill(j % 2 == 0 ? pal[0] : pal[1]));
                }
                c.drawCircle(cx, cy, h * 0.06f, Gfx.fill(pal[0]));
                break;
            }
            case 15: {
                float cx = w * 0.45f, cy = h * 0.5f;
                for (int j = 0; j < 14; j++) c.drawCircle(cx + j * w * 0.012f, cy - j * h * 0.006f, h * (0.08f + j * 0.03f), Gfx.line(j % 4 == 0 ? pal[0] : pal[2], Math.max(1.5f, h * 0.01f)));
                break;
            }
            case 16: {
                float ang = r.nextInt(180);
                for (int j = 0; j < 90; j++) {
                    float x = r.nextFloat() * w, y = r.nextFloat() * h;
                    Gfx.bar(c, x, y, ang, 0, h * (0.1f + r.nextFloat() * 0.2f), h * 0.012f, Gfx.fill(pick(pal, r)));
                }
                break;
            }
            case 17: {
                float s = h / 4f;
                for (int b = 0; b < 4; b++) for (int a = -1; a < w / s + 1; a++) {
                    float x = a * s + (b % 2) * s / 2f, y = b * s + s;
                    c.drawArc(new RectF(x, y - s, x + s, y + s), 180f, 180f, true, Gfx.fill(pal[(a + b + 4) % pal.length]));
                }
                break;
            }
            case 18: {
                int n = Math.max(6, (int) (w / (h * 0.14f)));
                float bw = w / n;
                for (int a = 0; a < n; a++) { float bh = h * (0.12f + 0.8f * a / n); c.drawRect(a * bw + 1f, h - bh, (a + 1) * bw - 1f, h, Gfx.fill(a % 4 == 3 ? pal[0] : pal[1])); }
                break;
            }
            default: {
                float cx = w / 2f, cy = h / 2f;
                int pet = 8 + r.nextInt(5);
                for (int j = 0; j < pet; j++) {
                    c.save(); c.rotate(j * 360f / pet, cx, cy);
                    c.drawOval(new RectF(cx - h * 0.07f, cy - h * 0.46f, cx + h * 0.07f, cy - h * 0.04f), Gfx.fill(j % 2 == 0 ? pal[0] : pal[1]));
                    c.restore();
                }
                c.drawCircle(cx, cy, h * 0.07f, Gfx.fill(pal[2]));
            }
        }
    }
}
