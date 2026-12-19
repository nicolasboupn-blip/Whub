package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Small drawing helpers shared by all faces. */
final class Gfx {
    private Gfx() {}

    static Paint fill(int c) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(c);
        p.setStyle(Paint.Style.FILL);
        return p;
    }

    static Paint line(int c, float sw) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(c);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        return p;
    }

    static int alpha(int c, int a) { return (c & 0x00FFFFFF) | (a << 24); }

    static int mix(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t), g = (int) (ag + (bg - ag) * t), bl = (int) (ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    static String two(int v) { return v < 10 ? "0" + v : String.valueOf(v); }

    static void rect(Canvas c, float l, float t, float r, float b, Paint p) { c.drawRect(l, t, r, b, p); }

    static void rrect(Canvas c, float l, float t, float r, float b, float rad, Paint p) {
        c.drawRoundRect(new RectF(l, t, r, b), rad, rad, p);
    }

    /** Point on a circle, angle in degrees, 0 = up, clockwise. */
    static float px(float cx, float r, float deg) { return cx + (float) Math.sin(Math.toRadians(deg)) * r; }
    static float py(float cy, float r, float deg) { return cy - (float) Math.cos(Math.toRadians(deg)) * r; }

    static void txt(Canvas c, String s, float x, float y, float size, int col, Paint.Align a, Typeface tf) {
        Paint p = fill(col);
        p.setTextSize(size);
        p.setTextAlign(a);
        p.setTypeface(tf);
        c.drawText(s, x, y, p);
    }

    /**
     * Draw text as large as it fits in the box. tpl (optional) is a template string used for
     * sizing so digits do not jump around. sw > 0 draws an outline instead of a fill.
     */
    static void fit(Canvas c, String s, String tpl, float l, float t, float r, float b,
                    int col, Typeface tf, Paint.Align al, float sw) {
        if (s == null || s.length() == 0 || r <= l || b <= t) return;
        String sizing = tpl == null ? s : tpl;
        Paint p = fill(col);
        p.setTypeface(tf);
        p.setTextSize(100f);
        Rect bd = new Rect();
        p.getTextBounds(sizing, 0, sizing.length(), bd);
        float w100 = Math.max(1f, p.measureText(sizing));
        float h100 = Math.max(1f, bd.height());
        float sz = 100f * Math.min((r - l) / w100, (b - t) / h100);
        p.setTextSize(sz);
        p.getTextBounds(s, 0, s.length(), bd);
        if (sw > 0) { p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(sw); }
        p.setTextAlign(al);
        float x = al == Paint.Align.LEFT ? l : (al == Paint.Align.RIGHT ? r : (l + r) / 2f);
        float y = (t + b) / 2f - (bd.top + bd.bottom) / 2f;
        c.drawText(s, x, y, p);
    }

    static void fit(Canvas c, String s, float l, float t, float r, float b, int col, Typeface tf, Paint.Align al) {
        fit(c, s, null, l, t, r, b, col, tf, al, 0f);
    }

    /** Small caps style caption. */
    static void lab(Canvas c, Cfg k, String s, float x, float y, Paint.Align al) {
        Paint p = fill(k.dim);
        p.setTextSize(k.dp(9f));
        p.setTextAlign(al);
        p.setTypeface(k.mono);
        p.setLetterSpacing(0.12f);
        c.drawText(s, x, y, p);
    }

    /** Segmented horizontal bar. */
    static void seg(Canvas c, float l, float t, float r, float b, int n, float frac, int on, int off, float gap) {
        float w = (r - l - gap * (n - 1)) / n;
        int lit = Math.round(Math.max(0f, Math.min(1f, frac)) * n);
        for (int i = 0; i < n; i++) {
            float x = l + i * (w + gap);
            rect(c, x, t, x + w, b, fill(i < lit ? on : off));
        }
    }

    /** Progress ring starting at the top. */
    static void ring(Canvas c, float cx, float cy, float r, float sw, float frac, int col, int track) {
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        c.drawArc(o, 0, 360, false, line(track, sw));
        float f = Math.max(0f, Math.min(1f, frac));
        if (f > 0f) c.drawArc(o, -90, 360f * f, false, line(col, sw));
    }

    static void hand(Canvas c, float cx, float cy, float deg, float len, float tail, float w, int col) {
        Paint p = line(col, w);
        c.drawLine(px(cx, -tail, deg), py(cy, -tail, deg), px(cx, len, deg), py(cy, len, deg), p);
    }

    /** Hollow or solid hand shaped like a thin diamond/bar. */
    static void bar(Canvas c, float cx, float cy, float deg, float from, float to, float hw, Paint p) {
        double a = Math.toRadians(deg);
        float dx = (float) Math.sin(a), dy = -(float) Math.cos(a);
        float nx = -dy, ny = dx;
        Path path = new Path();
        path.moveTo(cx + dx * from + nx * hw, cy + dy * from + ny * hw);
        path.lineTo(cx + dx * to + nx * hw, cy + dy * to + ny * hw);
        path.lineTo(cx + dx * to - nx * hw, cy + dy * to - ny * hw);
        path.lineTo(cx + dx * from - nx * hw, cy + dy * from - ny * hw);
        path.close();
        c.drawPath(path, p);
    }

    /** Word wrap and shrink-to-fit paragraph. */
    static void wrap(Canvas c, String text, float l, float t, float r, float b, int col, Typeface tf,
                     Paint.Align al, float maxSize) {
        if (text == null || text.length() == 0) return;
        float width = r - l, height = b - t;
        float size = maxSize;
        java.util.List<String> lines = null;
        while (size > 6f) {
            Paint p = fill(col);
            p.setTypeface(tf);
            p.setTextSize(size);
            lines = breakLines(text, p, width);
            float lh = size * 1.12f;
            if (lines.size() * lh <= height) break;
            size *= 0.92f;
        }
        if (lines == null) return;
        Paint p = fill(col);
        p.setTypeface(tf);
        p.setTextSize(size);
        p.setTextAlign(al);
        float lh = size * 1.12f;
        float y = t + size * 0.82f;
        float x = al == Paint.Align.LEFT ? l : (al == Paint.Align.RIGHT ? r : (l + r) / 2f);
        for (String ln : lines) {
            if (y - size > b) break;
            c.drawText(ln, x, y, p);
            y += lh;
        }
    }

    static java.util.List<String> breakLines(String text, Paint p, float width) {
        java.util.List<String> out = new java.util.ArrayList<String>();
        String[] paras = text.split("\n");
        for (String para : paras) {
            String[] words = para.split(" ");
            StringBuilder cur = new StringBuilder();
            for (String w : words) {
                String test = cur.length() == 0 ? w : cur + " " + w;
                if (p.measureText(test) <= width || cur.length() == 0) {
                    cur.setLength(0);
                    cur.append(test);
                } else {
                    out.add(cur.toString());
                    cur.setLength(0);
                    cur.append(w);
                }
            }
            out.add(cur.toString());
        }
        return out;
    }

    static String[] lines(String text, int max) {
        String[] raw = text == null ? new String[0] : text.split("\n");
        java.util.ArrayList<String> out = new java.util.ArrayList<String>();
        for (String s : raw) {
            String t = s.trim();
            if (t.length() > 0 && out.size() < max) out.add(t);
        }
        return out.toArray(new String[0]);
    }

    /** Background shape for a widget, depends on the chosen background style. */
    static void background(Canvas c, float w, float h, Cfg k) {
        int a = k.opacity * 255 / 100;
        int fillc = alpha(k.bg, a);
        float r = k.dp(k.radius);
        float sw = k.dp(3f);
        switch (k.bgStyle) {
            case 1: { // outline
                rrect(c, 0, 0, w, h, r, fill(alpha(k.bg, a / 3)));
                rrect(c, sw / 2, sw / 2, w - sw / 2, h - sw / 2, r, line(k.acc == k.bg ? k.fg : k.acc, sw));
                break;
            }
            case 2: { // hard offset shadow
                float s = k.dp(5f);
                rrect(c, s, s, w, h, r, fill(k.acc == k.bg ? k.fg : k.acc));
                rrect(c, 0, 0, w - s, h - s, r, fill(fillc));
                break;
            }
            case 3: // none
                break;
            case 4: { // grid texture
                rrect(c, 0, 0, w, h, r, fill(fillc));
                float step = k.dp(14f);
                Paint g = line(alpha(k.fg, 22), Math.max(1f, k.dp(0.7f)));
                for (float x = step; x < w; x += step) c.drawLine(x, 0, x, h, g);
                for (float y = step; y < h; y += step) c.drawLine(0, y, w, y, g);
                break;
            }
            default:
                rrect(c, 0, 0, w, h, r, fill(fillc));
        }
    }

    /** Content box {x, y, w, h} inside the background. */
    static float[] content(float w, float h, Cfg k) {
        float pad = Math.min(k.dp(12f), Math.min(w, h) * 0.14f);
        if (k.bgStyle == 3) pad = Math.min(k.dp(4f), pad);
        float shadow = k.bgStyle == 2 ? k.dp(5f) : 0f;
        return new float[] { pad, pad, w - 2 * pad - shadow, h - 2 * pad - shadow };
    }
}
