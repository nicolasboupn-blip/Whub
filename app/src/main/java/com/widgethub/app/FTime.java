package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.Calendar;
import java.util.TimeZone;

/** Clocks: digital, analog, and time-based specials. */
final class FTime {
    private FTime() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "block": block(c, w, h, k); return true;
            case "stack": stack(c, w, h, k); return true;
            case "seg7": seg7clock(c, w, h, k); return true;
            case "dotm": dotm(c, w, h, k); return true;
            case "bin": bin(c, w, h, k); return true;
            case "word": word(c, w, h, k); return true;
            case "flip": flip(c, w, h, k); return true;
            case "outl": outl(c, w, h, k); return true;
            case "bars": bars(c, w, h, k); return true;
            case "cells": cells(c, w, h, k); return true;
            case "a_min": aMin(c, w, h, k); return true;
            case "a_brut": aBrut(c, w, h, k); return true;
            case "a_mil": aMil(c, w, h, k); return true;
            case "a_skel": aSkel(c, w, h, k); return true;
            case "a_dots": aDots(c, w, h, k); return true;
            case "a_radar": aRadar(c, w, h, k); return true;
            case "a_orbit": aOrbit(c, w, h, k); return true;
            case "a_ticks": aTicks(c, w, h, k); return true;
            case "a_square": aSquare(c, w, h, k); return true;
            case "arc": arc(c, w, h, k); return true;
            case "world": world(c, w, h, k); return true;
            case "dayprog": dayprog(c, w, h, k); return true;
            case "weekprog": weekprog(c, w, h, k); return true;
            case "yearprog": yearprog(c, w, h, k); return true;
            case "monthprog": monthprog(c, w, h, k); return true;
            case "unix": unix(c, w, h, k); return true;
            case "beats": beats(c, w, h, k); return true;
            case "roman": roman(c, w, h, k); return true;
            case "morse": morse(c, w, h, k); return true;
            case "utc": utc(c, w, h, k); return true;
            default: return false;
        }
    }

    // ---- helpers ----

    static int hour(Cfg k) {
        int h = k.now.get(Calendar.HOUR_OF_DAY);
        if (!k.h24) { h %= 12; if (h == 0) h = 12; }
        return h;
    }
    static String hh(Cfg k) { return Gfx.two(hour(k)); }
    static String mm(Cfg k) { return Gfx.two(k.now.get(Calendar.MINUTE)); }

    static void ampm(Canvas c, Cfg k, float w, float h) {
        if (k.h24 || !k.labels) return;
        String s = k.now.get(Calendar.HOUR_OF_DAY) < 12 ? "AM" : "PM";
        Gfx.lab(c, k, s, w, h, Paint.Align.RIGHT);
    }

    static float ha(Cfg k) { return ((k.now.get(Calendar.HOUR_OF_DAY) % 12) + k.now.get(Calendar.MINUTE) / 60f) * 30f; }
    static float ma(Cfg k) { return k.now.get(Calendar.MINUTE) * 6f; }

    // ---- digital ----

    static void block(Canvas c, float w, float h, Cfg k) {
        float gap = Math.min(w, h) * 0.09f;
        Gfx.fit(c, hh(k), "00", 0, 0, w / 2 - gap, h, k.fg, k.tf, Paint.Align.RIGHT, 0f);
        Gfx.fit(c, mm(k), "00", w / 2 + gap, 0, w, h, k.acc, k.tf, Paint.Align.LEFT, 0f);
        float s = Math.min(w, h) * 0.065f;
        c.drawRect(w / 2 - s / 2, h * 0.30f - s / 2, w / 2 + s / 2, h * 0.30f + s / 2, Gfx.fill(k.dim));
        c.drawRect(w / 2 - s / 2, h * 0.70f - s / 2, w / 2 + s / 2, h * 0.70f + s / 2, Gfx.fill(k.dim));
        ampm(c, k, w, h);
    }

    static void stack(Canvas c, float w, float h, Cfg k) {
        float bar = k.dp(5f);
        Gfx.fit(c, hh(k), "00", 0, 0, w - bar * 2, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, mm(k), "00", 0, h * 0.5f, w - bar * 2, h, k.acc, k.tf, Paint.Align.LEFT, 0f);
        float f = k.now.get(Calendar.MINUTE) / 60f;
        c.drawRect(w - bar, 0, w, h, Gfx.fill(Gfx.alpha(k.dim, 110)));
        c.drawRect(w - bar, h * (1 - f), w, h, Gfx.fill(k.acc));
        ampm(c, k, w - bar * 3, h);
    }

    static void seg7digit(Canvas c, float x, float y, float dw, float dh, int d, int on, int off, float t) {
        int[] mask = {0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F};
        float g = t * 0.18f;
        float[][] r = {
            {x + t + g, y, x + dw - t - g, y + t},
            {x + dw - t, y + t + g, x + dw, y + dh / 2 - g / 2},
            {x + dw - t, y + dh / 2 + g / 2, x + dw, y + dh - t - g},
            {x + t + g, y + dh - t, x + dw - t - g, y + dh},
            {x, y + dh / 2 + g / 2, x + t, y + dh - t - g},
            {x, y + t + g, x + t, y + dh / 2 - g / 2},
            {x + t + g, y + dh / 2 - t / 2, x + dw - t - g, y + dh / 2 + t / 2},
        };
        for (int i = 0; i < 7; i++) {
            boolean lit = ((mask[d] >> i) & 1) == 1;
            c.drawRect(r[i][0], r[i][1], r[i][2], r[i][3], Gfx.fill(lit ? on : off));
        }
    }

    static void seg7clock(Canvas c, float w, float h, Cfg k) {
        float dh = h, dw = dh * 0.52f, t = dw * 0.2f;
        float gap = t * 0.9f, gap2 = t * 1.3f, colon = t * 1.4f;
        float total = 4 * dw + 2 * gap + 2 * gap2 + colon;
        float f = Math.min(1f, w / total);
        dh *= f; dw *= f; t *= f; gap *= f; gap2 *= f; colon *= f; total *= f;
        float x = (w - total) / 2f, y = (h - dh) / 2f;
        int off = Gfx.alpha(k.dim, 70);
        String a = hh(k), b = mm(k);
        seg7digit(c, x, y, dw, dh, a.charAt(0) - '0', k.fg, off, t); x += dw + gap;
        seg7digit(c, x, y, dw, dh, a.charAt(1) - '0', k.fg, off, t); x += dw + gap2;
        c.drawRect(x, y + dh * 0.30f, x + colon, y + dh * 0.30f + colon, Gfx.fill(k.dim));
        c.drawRect(x, y + dh * 0.62f, x + colon, y + dh * 0.62f + colon, Gfx.fill(k.dim));
        x += colon + gap2;
        seg7digit(c, x, y, dw, dh, b.charAt(0) - '0', k.acc, off, t); x += dw + gap;
        seg7digit(c, x, y, dw, dh, b.charAt(1) - '0', k.acc, off, t);
    }

    static void dotDigit(Canvas c, float x0, float y0, float cell, int d, int on, int off) {
        for (int r = 0; r < 7; r++) {
            for (int q = 0; q < 5; q++) {
                boolean lit = Data.DOT[d][r].charAt(q) == '1';
                c.drawCircle(x0 + (q + 0.5f) * cell, y0 + (r + 0.5f) * cell, cell * 0.4f, Gfx.fill(lit ? on : off));
            }
        }
    }

    static void dotm(Canvas c, float w, float h, Cfg k) {
        float cell = Math.min(w / 27f, h / 7f);
        float x0 = (w - 27 * cell) / 2f, y0 = (h - 7 * cell) / 2f;
        int off = Gfx.alpha(k.dim, 60);
        String a = hh(k), b = mm(k);
        dotDigit(c, x0, y0, cell, a.charAt(0) - '0', k.fg, off);
        dotDigit(c, x0 + 6 * cell, y0, cell, a.charAt(1) - '0', k.fg, off);
        c.drawCircle(x0 + 13.5f * cell, y0 + 2.5f * cell, cell * 0.4f, Gfx.fill(k.dim));
        c.drawCircle(x0 + 13.5f * cell, y0 + 4.5f * cell, cell * 0.4f, Gfx.fill(k.dim));
        dotDigit(c, x0 + 16 * cell, y0, cell, b.charAt(0) - '0', k.acc, off);
        dotDigit(c, x0 + 22 * cell, y0, cell, b.charAt(1) - '0', k.acc, off);
    }

    static void bin(Canvas c, float w, float h, Cfg k) {
        int hr = hour(k), mi = k.now.get(Calendar.MINUTE);
        int[] vals = {hr / 10, hr % 10, mi / 10, mi % 10};
        int[] rows = {2, 4, 3, 4};
        float cw = w / 4f, ch = h / 4f;
        float rad = Math.min(cw, ch) * 0.34f;
        for (int col = 0; col < 4; col++) {
            for (int r = 0; r < 4; r++) {
                int bit = 8 >> r;
                if (r < 4 - rows[col]) continue;
                boolean lit = (vals[col] & bit) != 0;
                float cx = cw * (col + 0.5f), cy = ch * (r + 0.5f);
                int onc = col < 2 ? k.fg : k.acc;
                if (lit) c.drawCircle(cx, cy, rad, Gfx.fill(onc));
                else c.drawCircle(cx, cy, rad * 0.8f, Gfx.line(Gfx.alpha(k.dim, 140), Math.max(1f, k.dp(1.2f))));
            }
        }
        if (k.labels) Gfx.lab(c, k, "BCD", 0, h, Paint.Align.LEFT);
    }

    static void mark(boolean[][] on, int row, int col, int len) {
        for (int i = 0; i < len; i++) on[row][col + i] = true;
    }

    static void word(Canvas c, float w, float h, Cfg k) {
        int hr = k.now.get(Calendar.HOUR_OF_DAY) % 12, mi = k.now.get(Calendar.MINUTE);
        int s = mi / 5;
        boolean[][] on = new boolean[10][11];
        mark(on, 0, 0, 2);
        mark(on, 0, 3, 2);
        if (s == 0) {
            mark(on, 9, 5, 6);
        } else {
            if (s == 1 || s == 11) mark(on, 2, 6, 4);
            if (s == 2 || s == 10) mark(on, 3, 5, 3);
            if (s == 3 || s == 9) { mark(on, 1, 0, 1); mark(on, 1, 2, 7); }
            if (s == 4 || s == 8) mark(on, 2, 0, 6);
            if (s == 5 || s == 7) { mark(on, 2, 0, 6); mark(on, 2, 6, 4); }
            if (s == 6) mark(on, 3, 0, 4);
            if (s <= 6) mark(on, 4, 0, 4); else mark(on, 3, 9, 2);
        }
        int hw = (s >= 7 ? hr + 1 : hr) % 12;
        int[][] hwords = {{8, 5, 6}, {5, 0, 3}, {6, 8, 3}, {5, 6, 5}, {6, 0, 4}, {6, 4, 4},
            {5, 3, 3}, {8, 0, 5}, {7, 0, 5}, {4, 7, 4}, {9, 0, 3}, {7, 5, 6}};
        mark(on, hwords[hw][0], hwords[hw][1], hwords[hw][2]);
        float cell = Math.min(w / 11f, h / 10f);
        float x0 = (w - 11 * cell) / 2f, y0 = (h - 10 * cell) / 2f;
        for (int r = 0; r < 10; r++) {
            for (int q = 0; q < 11; q++) {
                char ch = Data.WORDGRID[r].charAt(q);
                int col = on[r][q] ? (r <= 0 ? k.dim : k.acc) : Gfx.alpha(k.dim, 85);
                if (on[r][q] && r > 0) col = k.fg;
                Gfx.txt(c, String.valueOf(ch), x0 + (q + 0.5f) * cell, y0 + (r + 0.5f) * cell + cell * 0.28f,
                    cell * 0.8f, col, Paint.Align.CENTER, k.mono);
            }
        }
    }

    static void flip(Canvas c, float w, float h, Cfg k) {
        float gap = k.dp(8f);
        float cw = (w - gap) / 2f;
        int card = Gfx.mix(k.bg, k.fg, 0.14f);
        float rad = k.dp(5f);
        String[] t = {hh(k), mm(k)};
        for (int i = 0; i < 2; i++) {
            float l = i * (cw + gap), r = l + cw;
            Gfx.rrect(c, l, 0, r, h, rad, Gfx.fill(card));
            Gfx.fit(c, t[i], "00", l + cw * 0.08f, h * 0.1f, r - cw * 0.08f, h * 0.9f,
                i == 0 ? k.fg : k.acc, k.tf, Paint.Align.CENTER, 0f);
            c.drawRect(l, h / 2f - k.dp(1.2f), r, h / 2f + k.dp(1.2f), Gfx.fill(k.bg));
            c.drawCircle(l, h / 2f, k.dp(3f), Gfx.fill(k.bg));
            c.drawCircle(r, h / 2f, k.dp(3f), Gfx.fill(k.bg));
        }
        ampm(c, k, w, h);
    }

    static void outl(Canvas c, float w, float h, Cfg k) {
        String s = hh(k) + ":" + mm(k);
        float off = k.dp(3.5f);
        Gfx.fit(c, s, "00:00", off, off, w, h, k.acc, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, s, "00:00", 0, 0, w - off, h - off, k.fg, k.tf, Paint.Align.CENTER, k.dp(2f));
    }

    static void bars(Canvas c, float w, float h, Cfg k) {
        int hr = k.now.get(Calendar.HOUR_OF_DAY), mi = k.now.get(Calendar.MINUTE);
        float bw = w * 0.60f;
        float rh = h * 0.30f;
        float y1 = h * 0.12f, y2 = h * 0.58f;
        int off = Gfx.alpha(k.dim, 80);
        Gfx.seg(c, 0, y1 + rh * 0.3f, bw, y1 + rh, 24, (hr + mi / 60f) / 24f, k.fg, off, k.dp(1.5f));
        Gfx.seg(c, 0, y2 + rh * 0.3f, bw, y2 + rh, 30, mi / 60f, k.acc, off, k.dp(1.5f));
        if (k.labels) {
            Gfx.lab(c, k, "HOUR", 0, y1 + rh * 0.2f, Paint.Align.LEFT);
            Gfx.lab(c, k, "MIN", 0, y2 + rh * 0.2f, Paint.Align.LEFT);
        }
        Gfx.fit(c, hh(k) + ":" + mm(k), "00:00", w * 0.66f, 0, w, h, k.fg, k.tf, Paint.Align.RIGHT, 0f);
    }

    static void cells(Canvas c, float w, float h, Cfg k) {
        float gap = k.dp(6f);
        float cw = (w - 3 * gap) / 4f;
        String s = hh(k) + mm(k);
        for (int i = 0; i < 4; i++) {
            float l = i * (cw + gap), r = l + cw;
            boolean hot = i >= 2;
            if (hot) Gfx.rrect(c, l, 0, r, h, k.dp(3f), Gfx.fill(k.acc));
            else Gfx.rrect(c, l + k.dp(1f), k.dp(1f), r - k.dp(1f), h - k.dp(1f), k.dp(3f), Gfx.line(k.fg, k.dp(2f)));
            Gfx.fit(c, String.valueOf(s.charAt(i)), "0", l + cw * 0.15f, h * 0.14f, r - cw * 0.15f, h * 0.86f,
                hot ? k.onAcc : k.fg, k.tf, Paint.Align.CENTER, 0f);
        }
    }

    // ---- analog ----

    static void aMin(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, r = Math.min(w, h) / 2 * 0.98f;
        for (int i = 0; i < 12; i++) {
            float rad = i % 3 == 0 ? r * 0.04f : r * 0.022f;
            c.drawCircle(Gfx.px(cx, r * 0.92f, i * 30), Gfx.py(cy, r * 0.92f, i * 30), rad, Gfx.fill(i % 3 == 0 ? k.fg : k.dim));
        }
        Gfx.hand(c, cx, cy, ha(k), r * 0.5f, 0, k.dp(3.5f), k.fg);
        Gfx.hand(c, cx, cy, ma(k), r * 0.8f, 0, k.dp(2.2f), k.fg);
        c.drawCircle(cx, cy, k.dp(4f), Gfx.fill(k.acc));
    }

    static void aBrut(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, r = Math.min(w, h) / 2 * 0.97f;
        c.drawCircle(cx, cy, r - k.dp(1.5f), Gfx.line(k.fg, k.dp(3f)));
        for (int i = 0; i < 12; i++) {
            boolean big = i % 3 == 0;
            Gfx.bar(c, cx, cy, i * 30, r * (big ? 0.70f : 0.82f), r * 0.92f, k.dp(big ? 3.2f : 1.5f), Gfx.fill(big ? k.fg : k.dim));
        }
        Gfx.bar(c, cx, cy, ha(k), -r * 0.1f, r * 0.5f, k.dp(5f), Gfx.fill(k.fg));
        Gfx.bar(c, cx, cy, ma(k), -r * 0.1f, r * 0.78f, k.dp(3.2f), Gfx.fill(k.acc));
    }

    static void aMil(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, r = Math.min(w, h) / 2 * 0.97f;
        RectF o = new RectF(cx - r * 0.93f, cy - r * 0.93f, cx + r * 0.93f, cy + r * 0.93f);
        c.drawArc(o, 300 - 90, 150, false, Gfx.line(Gfx.alpha(k.dim, 90), k.dp(6f)));
        c.drawCircle(cx, cy, r, Gfx.line(k.fg, k.dp(1.6f)));
        for (int i = 0; i < 24; i++) {
            boolean q = i % 6 == 0;
            Gfx.bar(c, cx, cy, i * 15, r * (q ? 0.84f : 0.9f), r * 0.98f, k.dp(q ? 1.5f : 0.8f), Gfx.fill(q ? k.fg : k.dim));
        }
        String[] lbl = {"00", "06", "12", "18"};
        for (int i = 0; i < 4; i++) {
            Gfx.txt(c, lbl[i], Gfx.px(cx, r * 0.68f, i * 90), Gfx.py(cy, r * 0.68f, i * 90) + r * 0.07f,
                r * 0.2f, k.fg, Paint.Align.CENTER, k.mono);
        }
        float h24 = (k.now.get(Calendar.HOUR_OF_DAY) + k.now.get(Calendar.MINUTE) / 60f) * 15f;
        Gfx.hand(c, cx, cy, ma(k), r * 0.8f, 0, k.dp(1.8f), k.fg);
        Gfx.hand(c, cx, cy, h24, r * 0.52f, 0, k.dp(4f), k.acc);
        c.drawCircle(cx, cy, k.dp(3.5f), Gfx.fill(k.acc));
    }

    static void aSkel(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, r = Math.min(w, h) / 2 * 0.97f;
        c.drawCircle(cx, cy, r, Gfx.line(k.fg, k.dp(1.4f)));
        for (int i = 0; i < 60; i++) {
            boolean five = i % 5 == 0;
            Gfx.bar(c, cx, cy, i * 6, r * (five ? 0.84f : 0.92f), r * 0.98f, k.dp(five ? 0.9f : 0.4f), Gfx.fill(five ? k.fg : k.dim));
        }
        Gfx.bar(c, cx, cy, ha(k), -r * 0.1f, r * 0.5f, k.dp(4.5f), Gfx.line(k.fg, k.dp(1.6f)));
        Gfx.bar(c, cx, cy, ma(k), -r * 0.1f, r * 0.82f, k.dp(3f), Gfx.line(k.acc, k.dp(1.6f)));
        c.drawCircle(cx, cy, k.dp(4f), Gfx.line(k.acc, k.dp(1.6f)));
    }

    static void aDots(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, r = Math.min(w, h) / 2 * 0.97f;
        int mi = k.now.get(Calendar.MINUTE);
        for (int i = 0; i < 60; i++) {
            float ang = i * 6;
            if (i == mi) c.drawCircle(Gfx.px(cx, r * 0.9f, ang), Gfx.py(cy, r * 0.9f, ang), r * 0.075f, Gfx.fill(k.acc));
            else c.drawCircle(Gfx.px(cx, r * 0.9f, ang), Gfx.py(cy, r * 0.9f, ang), r * 0.02f, Gfx.fill(k.dim));
        }
        for (int i = 0; i < 12; i++) {
            c.drawCircle(Gfx.px(cx, r * 0.58f, i * 30), Gfx.py(cy, r * 0.58f, i * 30), r * 0.03f, Gfx.fill(Gfx.alpha(k.dim, 160)));
        }
        float a = ha(k);
        c.drawCircle(Gfx.px(cx, r * 0.58f, a), Gfx.py(cy, r * 0.58f, a), r * 0.12f, Gfx.fill(k.fg));
    }

    static void aRadar(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, r = Math.min(w, h) / 2 * 0.97f;
        float lw = Math.max(1f, k.dp(1f));
        Paint grid = Gfx.line(Gfx.alpha(k.dim, 160), lw);
        c.drawCircle(cx, cy, r, grid);
        c.drawCircle(cx, cy, r * 0.66f, grid);
        c.drawCircle(cx, cy, r * 0.33f, grid);
        c.drawLine(cx - r, cy, cx + r, cy, grid);
        c.drawLine(cx, cy - r, cx, cy + r, grid);
        float m = ma(k);
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        for (int i = 0; i < 45; i++) {
            c.drawArc(o, m - 90 - (i + 1) * 2f, 2.3f, true, Gfx.fill(Gfx.alpha(k.acc, (45 - i) * 4)));
        }
        Gfx.hand(c, cx, cy, m, r, 0, k.dp(2f), k.acc);
        float a = ha(k);
        float bx = Gfx.px(cx, r * 0.55f, a), by = Gfx.py(cy, r * 0.55f, a);
        c.drawCircle(bx, by, k.dp(4.5f), Gfx.fill(k.fg));
        c.drawCircle(bx, by, k.dp(8f), Gfx.line(Gfx.alpha(k.fg, 140), lw));
    }

    static void aOrbit(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, r = Math.min(w, h) / 2 * 0.95f;
        float lw = Math.max(1f, k.dp(1f));
        c.drawCircle(cx, cy, r * 0.45f, Gfx.line(Gfx.alpha(k.dim, 170), lw));
        c.drawCircle(cx, cy, r * 0.85f, Gfx.line(Gfx.alpha(k.dim, 170), lw));
        c.drawCircle(cx, cy, r * 0.12f, Gfx.fill(k.acc));
        float a = ha(k), m = ma(k);
        c.drawCircle(Gfx.px(cx, r * 0.45f, a), Gfx.py(cy, r * 0.45f, a), r * 0.1f, Gfx.fill(k.fg));
        float mx = Gfx.px(cx, r * 0.85f, m), my = Gfx.py(cy, r * 0.85f, m);
        c.drawCircle(mx, my, r * 0.075f, Gfx.fill(k.acc));
        c.drawCircle(mx, my, r * 0.13f, Gfx.line(Gfx.alpha(k.acc, 120), lw));
        c.drawCircle(cx, cy - r * 0.85f, r * 0.02f, Gfx.fill(k.dim));
    }

    static void aTicks(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, r = Math.min(w, h) / 2 * 0.98f;
        int mi = k.now.get(Calendar.MINUTE);
        for (int i = 0; i < 60; i++) {
            boolean lit = i <= mi;
            Gfx.bar(c, cx, cy, i * 6, r * (lit ? 0.80f : 0.86f), r * 0.98f, k.dp(lit ? 1.3f : 0.8f), Gfx.fill(lit ? k.acc : Gfx.alpha(k.dim, 150)));
        }
        Gfx.fit(c, String.valueOf(hour(k)), "00", cx - r * 0.5f, cy - r * 0.42f, cx + r * 0.5f, cy + r * 0.32f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        if (k.labels) Gfx.lab(c, k, "MIN " + Gfx.two(mi), cx, cy + r * 0.55f, Paint.Align.CENTER);
    }

    static float ray(float deg, float half) {
        double a = Math.toRadians(deg);
        float s = (float) Math.abs(Math.sin(a)), co = (float) Math.abs(Math.cos(a));
        float m = Math.max(s, co);
        return half / Math.max(0.0001f, m);
    }

    static void aSquare(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h / 2, half = Math.min(w, h) / 2 * 0.95f;
        Gfx.rrect(c, cx - half, cy - half, cx + half, cy + half, k.dp(8f), Gfx.line(k.fg, k.dp(3f)));
        for (int i = 0; i < 12; i++) {
            float l = ray(i * 30, half) * 0.82f;
            c.drawCircle(Gfx.px(cx, l, i * 30), Gfx.py(cy, l, i * 30), i % 3 == 0 ? half * 0.045f : half * 0.025f, Gfx.fill(i % 3 == 0 ? k.fg : k.dim));
        }
        float a = ha(k), m = ma(k);
        Gfx.hand(c, cx, cy, a, ray(a, half) * 0.5f, 0, k.dp(4f), k.fg);
        Gfx.hand(c, cx, cy, m, ray(m, half) * 0.72f, 0, k.dp(2.4f), k.acc);
        c.drawRect(cx - k.dp(3.5f), cy - k.dp(3.5f), cx + k.dp(3.5f), cy + k.dp(3.5f), Gfx.fill(k.acc));
    }

    static void arc(Canvas c, float w, float h, Cfg k) {
        float cx = w / 2, cy = h * 0.93f;
        float r = Math.min(w / 2, h * 0.88f) * 0.97f;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        float f = (k.now.get(Calendar.HOUR_OF_DAY) + k.now.get(Calendar.MINUTE) / 60f) / 24f;
        c.drawArc(o, 180, 180, false, Gfx.line(Gfx.alpha(k.dim, 120), k.dp(4f)));
        c.drawArc(o, 180, 180 * f, false, Gfx.line(k.acc, k.dp(4f)));
        c.drawLine(cx - r - k.dp(4f), cy, cx + r + k.dp(4f), cy, Gfx.line(k.fg, k.dp(1.5f)));
        for (int i = 0; i <= 8; i++) {
            double th = Math.PI - Math.PI * i / 8.0;
            float x1 = cx + (float) Math.cos(th) * r * 0.86f, y1 = cy - (float) Math.sin(th) * r * 0.86f;
            float x2 = cx + (float) Math.cos(th) * r * 0.93f, y2 = cy - (float) Math.sin(th) * r * 0.93f;
            c.drawLine(x1, y1, x2, y2, Gfx.line(k.dim, Math.max(1f, k.dp(1f))));
        }
        double th = Math.PI - Math.PI * f;
        float sx = cx + (float) Math.cos(th) * r, sy = cy - (float) Math.sin(th) * r;
        c.drawCircle(sx, sy, k.dp(7f), Gfx.fill(k.fg));
        c.drawCircle(sx, sy, k.dp(11f), Gfx.line(Gfx.alpha(k.fg, 110), Math.max(1f, k.dp(1.2f))));
        Gfx.fit(c, hh(k) + ":" + mm(k), "00:00", cx - r * 0.55f, cy - r * 0.55f, cx + r * 0.55f, cy - k.dp(4f), k.fg, k.tf, Paint.Align.CENTER, 0f);
    }

    // ---- specials ----

    static void world(Canvas c, float w, float h, Cfg k) {
        String[] ids = Gfx.lines(k.text, 4);
        if (ids.length == 0) ids = new String[] {"Europe/Zurich", "America/New_York", "Asia/Tokyo"};
        float rh = h / ids.length;
        long ms = k.now.getTimeInMillis();
        long localOff = TimeZone.getDefault().getOffset(ms);
        for (int i = 0; i < ids.length; i++) {
            TimeZone tz = TimeZone.getTimeZone(ids[i]);
            Calendar z = Calendar.getInstance(tz);
            z.setTimeInMillis(ms);
            String city = ids[i].substring(ids[i].lastIndexOf('/') + 1).replace('_', ' ').toUpperCase();
            int hh = z.get(Calendar.HOUR_OF_DAY);
            if (!k.h24) { hh %= 12; if (hh == 0) hh = 12; }
            String t = Gfx.two(hh) + ":" + Gfx.two(z.get(Calendar.MINUTE));
            float y0 = i * rh;
            Gfx.fit(c, t, "00:00", w * 0.5f, y0 + rh * 0.1f, w, y0 + rh * 0.9f, i == 0 ? k.acc : k.fg, k.tf, Paint.Align.RIGHT, 0f);
            Gfx.txt(c, city, 0, y0 + rh * 0.62f, Math.min(rh * 0.36f, k.dp(15f)), i == 0 ? k.fg : k.dim, Paint.Align.LEFT, k.mono);
            long dz = Math.floorDiv(ms + tz.getOffset(ms), 86400000L) - Math.floorDiv(ms + localOff, 86400000L);
            if (dz != 0) Gfx.lab(c, k, (dz > 0 ? "+" : "") + dz + "D", w * 0.5f - k.dp(6f), y0 + rh * 0.62f, Paint.Align.RIGHT);
            if (i < ids.length - 1) c.drawRect(0, y0 + rh - k.dp(0.5f), w, y0 + rh + k.dp(0.5f), Gfx.fill(Gfx.alpha(k.dim, 90)));
        }
    }

    static void dayprog(Canvas c, float w, float h, Cfg k) {
        int mins = k.now.get(Calendar.HOUR_OF_DAY) * 60 + k.now.get(Calendar.MINUTE);
        float f = mins / 1440f;
        Gfx.fit(c, Math.round(f * 100) + "%", "00%", 0, 0, w * 0.55f, h * 0.64f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, hh(k) + ":" + mm(k), "00:00", w * 0.58f, h * 0.08f, w, h * 0.34f, k.dim, k.tf, Paint.Align.RIGHT, 0f);
        if (k.labels) Gfx.lab(c, k, "OF TODAY GONE", w, h * 0.5f, Paint.Align.RIGHT);
        Gfx.seg(c, 0, h * 0.74f, w, h, 24, f, k.acc, Gfx.alpha(k.dim, 80), k.dp(2f));
    }

    static void weekprog(Canvas c, float w, float h, Cfg k) {
        int dow = (k.now.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        float dayF = (k.now.get(Calendar.HOUR_OF_DAY) * 60 + k.now.get(Calendar.MINUTE)) / 1440f;
        float f = (dow + dayF) / 7f;
        Gfx.fit(c, "WEEK " + Math.round(f * 100) + "%", "WEEK 00%", 0, 0, w * 0.7f, h * 0.24f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        float gap = k.dp(4f);
        float bw = (w - 6 * gap) / 7f;
        float top = h * 0.32f, bot = h * 0.82f;
        String letters = "MTWTFSS";
        for (int i = 0; i < 7; i++) {
            float l = i * (bw + gap), r = l + bw;
            c.drawRect(l, top, r, bot, Gfx.fill(Gfx.alpha(k.dim, 70)));
            if (i < dow) c.drawRect(l, top, r, bot, Gfx.fill(k.fg));
            if (i == dow) c.drawRect(l, bot - (bot - top) * dayF, r, bot, Gfx.fill(k.acc));
            Gfx.txt(c, String.valueOf(letters.charAt(i)), (l + r) / 2f, h * 0.98f, h * 0.14f,
                i == dow ? k.acc : k.dim, Paint.Align.CENTER, k.mono);
        }
    }

    static void yearprog(Canvas c, float w, float h, Cfg k) {
        int doy = k.now.get(Calendar.DAY_OF_YEAR);
        int total = k.now.getActualMaximum(Calendar.DAY_OF_YEAR);
        Calendar jan = (Calendar) k.now.clone();
        jan.set(Calendar.DAY_OF_YEAR, 1);
        int off = (jan.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        float topLab = k.labels ? h * 0.22f : 0f;
        float cell = Math.min(w / 54f, (h - topLab) / 7f);
        float gw = cell * 54f, x0 = (w - gw) / 2f, y0 = topLab + ((h - topLab) - cell * 7f) / 2f;
        float sq = cell * 0.78f;
        for (int i = 0; i < total; i++) {
            int pos = i + off;
            int col = pos / 7, row = pos % 7;
            float x = x0 + col * cell, y = y0 + row * cell;
            int colr = (i + 1) < doy ? k.fg : ((i + 1) == doy ? k.acc : Gfx.alpha(k.dim, 70));
            c.drawRect(x, y, x + sq, y + sq, Gfx.fill(colr));
        }
        if (k.labels) {
            Gfx.fit(c, "DAY " + doy + " OF " + total, null, 0, 0, w * 0.6f, topLab * 0.8f, k.fg, k.mono, Paint.Align.LEFT, 0f);
            Gfx.fit(c, Math.round(doy * 1000f / total) / 10f + "%", null, w * 0.7f, 0, w, topLab * 0.8f, k.acc, k.mono, Paint.Align.RIGHT, 0f);
        }
    }

    static void monthprog(Canvas c, float w, float h, Cfg k) {
        int dim = k.now.getActualMaximum(Calendar.DAY_OF_MONTH);
        int day = k.now.get(Calendar.DAY_OF_MONTH);
        Gfx.fit(c, Gfx.two(day), "00", 0, 0, w * 0.30f, h, k.fg, k.tf, Paint.Align.LEFT, 0f);
        float x0 = w * 0.36f, aw = w - x0;
        float bw = aw / dim;
        Calendar d = (Calendar) k.now.clone();
        for (int i = 1; i <= dim; i++) {
            d.set(Calendar.DAY_OF_MONTH, i);
            int dw = d.get(Calendar.DAY_OF_WEEK);
            boolean weekend = dw == Calendar.SATURDAY || dw == Calendar.SUNDAY;
            float bh = h * (weekend ? 0.82f : 0.56f);
            if (i == day) bh = h;
            int col = i < day ? k.fg : (i == day ? k.acc : Gfx.alpha(k.dim, 90));
            float l = x0 + (i - 1) * bw;
            c.drawRect(l + bw * 0.12f, h - bh, l + bw * 0.88f, h, Gfx.fill(col));
        }
    }

    static void unix(Canvas c, float w, float h, Cfg k) {
        long secs = System.currentTimeMillis() / 1000L;
        if (k.labels) Gfx.lab(c, k, "UNIX EPOCH", 0, h * 0.1f, Paint.Align.LEFT);
        Gfx.fit(c, String.valueOf(secs), "0000000000", 0, h * 0.18f, w, h * 0.66f, k.fg, k.mono, Paint.Align.LEFT, 0f);
        Gfx.fit(c, "0x" + Long.toHexString(secs).toUpperCase(), "0x00000000", 0, h * 0.74f, w, h, k.acc, k.mono, Paint.Align.LEFT, 0f);
    }

    static void beats(Canvas c, float w, float h, Cfg k) {
        long ms = System.currentTimeMillis();
        long bmt = (ms + 3600000L) % 86400000L;
        int b = (int) (bmt / 86400L);
        String s = b < 10 ? "00" + b : (b < 100 ? "0" + b : String.valueOf(b));
        Gfx.fit(c, "@" + s, "@000", 0, 0, w, h * 0.76f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.82f, w, h * 0.82f + k.dp(3f), Gfx.fill(k.acc));
        if (k.labels) Gfx.lab(c, k, ".BEATS  BMT", 0, h, Paint.Align.LEFT);
    }

    static String toRoman(int v) {
        if (v <= 0) return "N";
        int[] n = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] s = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n.length; i++) while (v >= n[i]) { sb.append(s[i]); v -= n[i]; }
        return sb.toString();
    }

    static void roman(Canvas c, float w, float h, Cfg k) {
        Gfx.fit(c, toRoman(hour(k)), "XVIII", 0, 0, w, h * 0.48f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.5f - k.dp(1f), w, h * 0.5f + k.dp(1f), Gfx.fill(Gfx.alpha(k.dim, 120)));
        Gfx.fit(c, toRoman(k.now.get(Calendar.MINUTE)), "XXXVIII", 0, h * 0.52f, w, h, k.acc, k.tf, Paint.Align.LEFT, 0f);
    }

    static void morse(Canvas c, float w, float h, Cfg k) {
        String s = Gfx.two(k.now.get(Calendar.HOUR_OF_DAY)) + Gfx.two(k.now.get(Calendar.MINUTE));
        float cw = w / 4f, rh = h / 5f;
        for (int i = 0; i < 4; i++) {
            String code = Data.MORSE[s.charAt(i) - '0'];
            int col = i < 2 ? k.fg : k.acc;
            float cx = cw * (i + 0.5f);
            for (int j = 0; j < 5; j++) {
                float cy = rh * (j + 0.5f);
                if (code.charAt(j) == '.') c.drawCircle(cx, cy, rh * 0.26f, Gfx.fill(col));
                else Gfx.rrect(c, cx - cw * 0.3f, cy - rh * 0.2f, cx + cw * 0.3f, cy + rh * 0.2f, rh * 0.1f, Gfx.fill(col));
            }
        }
    }

    static void utc(Canvas c, float w, float h, Cfg k) {
        Calendar u = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        u.setTimeInMillis(k.now.getTimeInMillis());
        String loc = hh(k) + ":" + mm(k);
        String utc = Gfx.two(u.get(Calendar.HOUR_OF_DAY)) + ":" + Gfx.two(u.get(Calendar.MINUTE));
        Gfx.txt(c, "LOC", 0, h * 0.40f, h * 0.16f, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, loc, "00:00", w * 0.25f, 0, w, h * 0.48f, k.fg, k.tf, Paint.Align.RIGHT, 0f);
        c.drawRect(0, h * 0.5f - k.dp(1f), w, h * 0.5f + k.dp(1f), Gfx.fill(Gfx.alpha(k.dim, 120)));
        Gfx.txt(c, "UTC", 0, h * 0.92f, h * 0.16f, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, utc, "00:00", w * 0.25f, h * 0.52f, w, h, k.acc, k.tf, Paint.Align.RIGHT, 0f);
    }
}
