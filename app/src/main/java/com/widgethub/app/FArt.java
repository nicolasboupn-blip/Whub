package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.Calendar;
import java.util.Random;

/** Decorative faces. Patterns change daily or every minute so they never look frozen. */
final class FArt {
    private FArt() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "pixels": pixels(c, w, h, k); return true;
            case "topo": topo(c, w, h, k); return true;
            case "barcode": barcode(c, w, h, k); return true;
            case "crosshair": crosshair(c, w, h, k); return true;
            case "oscillo": oscillo(c, w, h, k); return true;
            case "halftone": halftone(c, w, h, k); return true;
            case "glitch": glitch(c, w, h, k); return true;
            case "mondrian": mondrian(c, w, h, k); return true;
            case "speedo": speedo(c, w, h, k); return true;
            case "ping": ping(c, w, h, k); return true;
            case "eq": eq(c, w, h, k); return true;
            default: return false;
        }
    }

    static long daySeed(Cfg k) { return k.now.get(Calendar.YEAR) * 1000L + k.now.get(Calendar.DAY_OF_YEAR); }
    static long minSeed(Cfg k) { return k.now.getTimeInMillis() / 60000L; }

    static void pixels(Canvas c, float w, float h, Cfg k) {
        Random r = new Random(daySeed(k));
        float cell = Math.min(w / 16f, h / 8f);
        float x0 = (w - cell * 16f) / 2f, y0 = (h - cell * 8f) / 2f;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 16; col++) {
                float v = r.nextFloat();
                float thr = 0.12f + 0.8f * col / 15f;
                int colr = v < thr * 0.35f ? k.acc : (v < thr ? k.fg : Gfx.alpha(k.dim, 60));
                float x = x0 + col * cell, y = y0 + row * cell;
                c.drawRect(x, y, x + cell * 0.84f, y + cell * 0.84f, Gfx.fill(colr));
            }
        }
    }

    static void topo(Canvas c, float w, float h, Cfg k) {
        Random r = new Random(daySeed(k) * 31L);
        float ph1 = r.nextFloat() * 6.28f, ph2 = r.nextFloat() * 6.28f;
        float f1 = 2.5f + r.nextFloat() * 2f, f2 = 5f + r.nextFloat() * 3f;
        int n = 13;
        for (int i = 0; i < n; i++) {
            float y0 = h * (i + 1f) / (n + 1f);
            Path p = new Path();
            for (int s = 0; s <= 60; s++) {
                float t = s / 60f;
                float x = t * w;
                float y = y0 + h * 0.09f * ((float) Math.sin(t * f1 * 3.14f + ph1 + i * 0.28f) + 0.6f * (float) Math.sin(t * f2 * 3.14f + ph2 - i * 0.18f));
                if (s == 0) p.moveTo(x, y); else p.lineTo(x, y);
            }
            c.drawPath(p, Gfx.line(i % 4 == 0 ? k.acc : Gfx.alpha(k.fg, i % 2 == 0 ? 200 : 120), Math.max(1f, k.dp(i % 4 == 0 ? 2f : 1.2f))));
        }
    }

    static void barcode(Canvas c, float w, float h, Cfg k) {
        Random r = new Random(daySeed(k) * 17L);
        float unit = w / 96f;
        float x = 0;
        float bh = k.labels ? h * 0.74f : h;
        boolean on = true;
        while (x < w) {
            float bw = (1 + r.nextInt(4)) * unit;
            if (x + bw > w) bw = w - x;
            if (on) c.drawRect(x, 0, x + bw, bh, Gfx.fill(r.nextInt(9) == 0 ? k.acc : k.fg));
            x += bw;
            on = !on;
        }
        if (k.labels) {
            String d = Gfx.two(k.now.get(Calendar.DAY_OF_MONTH)) + Gfx.two(k.now.get(Calendar.MONTH) + 1) + k.now.get(Calendar.YEAR);
            Gfx.fit(c, d, null, 0, h * 0.8f, w, h, k.dim, k.mono, Paint.Align.CENTER, 0f);
        }
    }

    static void crosshair(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) / 2f * 0.92f;
        float lw = Math.max(1f, k.dp(1.5f));
        c.drawCircle(cx, cy, r, Gfx.line(k.fg, lw));
        c.drawCircle(cx, cy, r * 0.5f, Gfx.line(Gfx.alpha(k.dim, 200), lw));
        float gap = r * 0.18f;
        Paint p = Gfx.line(k.acc, k.dp(2f));
        c.drawLine(cx - r * 1.05f, cy, cx - gap, cy, p);
        c.drawLine(cx + gap, cy, cx + r * 1.05f, cy, p);
        c.drawLine(cx, cy - r * 1.05f, cx, cy - gap, p);
        c.drawLine(cx, cy + gap, cx, cy + r * 1.05f, p);
        c.drawCircle(cx, cy, k.dp(2.5f), Gfx.fill(k.acc));
        for (int i = 1; i <= 4; i++) {
            float t = r * 0.5f * i / 4f * 2f;
            c.drawLine(cx + t, cy - k.dp(3f), cx + t, cy + k.dp(3f), Gfx.line(k.dim, lw));
            c.drawLine(cx - t, cy - k.dp(3f), cx - t, cy + k.dp(3f), Gfx.line(k.dim, lw));
        }
        if (k.labels) {
            int a = (int) (minSeed(k) % 900) + 100, b = (int) ((minSeed(k) * 7) % 900) + 100;
            Gfx.lab(c, k, "X" + a + " Y" + b, 0, h, Paint.Align.LEFT);
        }
    }

    static void oscillo(Canvas c, float w, float h, Cfg k) {
        Random r = new Random(minSeed(k));
        Paint g = Gfx.line(Gfx.alpha(k.dim, 90), Math.max(1f, k.dp(0.8f)));
        for (int i = 0; i <= 8; i++) c.drawLine(w * i / 8f, 0, w * i / 8f, h, g);
        for (int i = 0; i <= 6; i++) c.drawLine(0, h * i / 6f, w, h * i / 6f, g);
        float f1 = 2f + r.nextInt(5), f2 = 5f + r.nextInt(8), ph = r.nextFloat() * 6.28f, a2 = 0.2f + r.nextFloat() * 0.4f;
        Path p = new Path();
        for (int s = 0; s <= 120; s++) {
            float t = s / 120f;
            float y = h / 2f - h * 0.34f * ((float) Math.sin(t * f1 * 6.283f + ph) + a2 * (float) Math.sin(t * f2 * 6.283f)) / (1f + a2);
            if (s == 0) p.moveTo(0, y); else p.lineTo(t * w, y);
        }
        c.drawPath(p, Gfx.line(k.acc, k.dp(2.4f)));
        if (k.labels) Gfx.lab(c, k, "CH1  " + (int) f1 + "HZ", 0, h * 0.09f, Paint.Align.LEFT);
    }

    static void halftone(Canvas c, float w, float h, Cfg k) {
        int cols = 14;
        float cell = w / cols;
        int rows = Math.max(1, (int) (h / cell));
        float y0 = (h - rows * cell) / 2f;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                float t = (col / (float) (cols - 1) + row / (float) Math.max(1, rows - 1)) / 2f;
                float rad = cell * 0.5f * t;
                if (rad < 0.5f) continue;
                c.drawCircle(col * cell + cell / 2f, y0 + row * cell + cell / 2f, rad, Gfx.fill(t > 0.8f ? k.acc : k.fg));
            }
        }
    }

    static void glitch(Canvas c, float w, float h, Cfg k) {
        String s = TimeHelp.hm(k);
        float o = Math.max(2f, k.dp(3.5f));
        Gfx.fit(c, s, "00:00", o, 0, w, h, 0xFFFF1744, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, s, "00:00", 0, 0, w - o, h, 0xFF00E5FF, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, s, "00:00", o / 2f, 0, w - o / 2f, h, k.fg, k.tf, Paint.Align.CENTER, 0f);
    }

    static void split(Canvas c, Cfg k, Random r, float l, float t, float rr, float b, int depth) {
        if (depth == 0 || (depth < 3 && r.nextInt(5) == 0) || (rr - l) < 12f || (b - t) < 12f) {
            int v = r.nextInt(10);
            int col = v < 2 ? k.acc : (v < 4 ? k.fg : (v < 6 ? Gfx.alpha(k.dim, 160) : Gfx.mix(k.bg, k.fg, 0.06f)));
            c.drawRect(l, t, rr, b, Gfx.fill(col));
            return;
        }
        float f = 0.3f + r.nextFloat() * 0.4f;
        if ((rr - l) >= (b - t)) {
            float m = l + (rr - l) * f;
            split(c, k, r, l, t, m, b, depth - 1);
            split(c, k, r, m, t, rr, b, depth - 1);
            c.drawLine(m, t, m, b, Gfx.line(k.fg, k.dp(2.5f)));
        } else {
            float m = t + (b - t) * f;
            split(c, k, r, l, t, rr, m, depth - 1);
            split(c, k, r, l, m, rr, b, depth - 1);
            c.drawLine(l, m, rr, m, Gfx.line(k.fg, k.dp(2.5f)));
        }
    }

    static void mondrian(Canvas c, float w, float h, Cfg k) {
        Random r = new Random(daySeed(k) * 13L);
        split(c, k, r, 0, 0, w, h, 4);
        c.drawRect(k.dp(1f), k.dp(1f), w - k.dp(1f), h - k.dp(1f), Gfx.line(k.fg, k.dp(2.5f)));
    }

    static void speedo(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) / 2f * 0.94f;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        int mi = k.now.get(Calendar.MINUTE);
        c.drawArc(o, 135, 270, false, Gfx.line(Gfx.alpha(k.dim, 100), k.dp(7f)));
        c.drawArc(o, 135, 270f * mi / 59f, false, Gfx.line(k.acc, k.dp(7f)));
        for (int i = 0; i <= 12; i++) {
            float ang = -135f + i * 22.5f;
            float len = i % 3 == 0 ? 0.2f : 0.1f;
            c.drawLine(Gfx.px(cx, r * (0.8f - len), ang), Gfx.py(cy, r * (0.8f - len), ang),
                Gfx.px(cx, r * 0.8f, ang), Gfx.py(cy, r * 0.8f, ang), Gfx.line(k.fg, Math.max(1f, k.dp(1.3f))));
        }
        float ang = -135f + 270f * mi / 59f;
        Gfx.hand(c, cx, cy, ang, r * 0.72f, 0, k.dp(2.6f), k.fg);
        c.drawCircle(cx, cy, k.dp(5f), Gfx.fill(k.fg));
        Gfx.fit(c, Gfx.two(mi), "00", cx - r * 0.3f, cy + r * 0.28f, cx + r * 0.3f, cy + r * 0.6f, k.fg, k.tf, Paint.Align.CENTER, 0f);
    }

    static void ping(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) / 2f * 0.96f;
        float lw = Math.max(1f, k.dp(1f));
        Paint g = Gfx.line(Gfx.alpha(k.dim, 150), lw);
        c.drawCircle(cx, cy, r, g);
        c.drawCircle(cx, cy, r * 0.66f, g);
        c.drawCircle(cx, cy, r * 0.33f, g);
        c.drawLine(cx - r, cy, cx + r, cy, g);
        c.drawLine(cx, cy - r, cx, cy + r, g);
        float ang = k.now.get(Calendar.MINUTE) * 6f;
        Gfx.hand(c, cx, cy, ang, r, 0, k.dp(1.8f), k.acc);
        Random rnd = new Random(minSeed(k));
        for (int i = 0; i < 5; i++) {
            float a = rnd.nextFloat() * 360f, d = r * (0.2f + rnd.nextFloat() * 0.7f);
            float bx = Gfx.px(cx, d, a), by = Gfx.py(cy, d, a);
            c.drawCircle(bx, by, k.dp(3f), Gfx.fill(k.fg));
            c.drawCircle(bx, by, k.dp(6f), Gfx.line(Gfx.alpha(k.fg, 110), lw));
        }
    }

    static void eq(Canvas c, float w, float h, Cfg k) {
        Random r = new Random(minSeed(k) * 3L);
        int bars = 16, segs = 12;
        float bw = w / bars;
        float sh = h / segs;
        for (int i = 0; i < bars; i++) {
            float shape = 1f - Math.abs(i - bars / 2f) / (bars / 2f) * 0.55f;
            int lit = Math.max(1, Math.round(segs * shape * (0.25f + r.nextFloat() * 0.75f)));
            for (int s = 0; s < segs; s++) {
                float y = h - (s + 1) * sh;
                int col = s < lit ? (s >= segs - 3 ? k.acc : k.fg) : Gfx.alpha(k.dim, 50);
                c.drawRect(i * bw + bw * 0.1f, y + sh * 0.12f, (i + 1) * bw - bw * 0.1f, y + sh * 0.88f, Gfx.fill(col));
            }
        }
    }
}
