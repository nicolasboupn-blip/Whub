package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.Calendar;

/** Fourth batch: 40 more clocks (cx01..cx40). cx01-20 analog (2x2), cx21-40 digital (4x2). */
final class FClock2 {
    private FClock2() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "cx");
        if (i < 0 || i >= 40) return false;
        if (i < 20) analog(c, w, h, k, i); else digital(c, w, h, k, i);
        return true;
    }

    static float hDeg(Cfg k) { return ((k.now.get(Calendar.HOUR_OF_DAY) % 12) + k.now.get(Calendar.MINUTE) / 60f) * 30f; }
    static float mDeg(Cfg k) { return k.now.get(Calendar.MINUTE) * 6f; }
    static int off(Cfg k) { return Gfx.alpha(k.dim, 70); }
    static final String[] RN = {"XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"};

    static void ticks(Canvas c, float cx, float cy, float r, Cfg k, int n, float len, float sw, int col) {
        Paint p = Gfx.line(col, sw);
        for (int j = 0; j < n; j++) {
            float a = j * 360f / n;
            c.drawLine(Gfx.px(cx, r, a), Gfx.py(cy, r, a), Gfx.px(cx, r - len, a), Gfx.py(cy, r - len, a), p);
        }
    }

    static void nums(Canvas c, float cx, float cy, float r, Cfg k, boolean roman, boolean quarter, float size) {
        for (int j = 0; j < 12; j++) {
            if (quarter && j % 3 != 0) continue;
            float a = j * 30f;
            String s = roman ? RN[j] : String.valueOf(j == 0 ? 12 : j);
            Gfx.txt(c, s, Gfx.px(cx, r, a), Gfx.py(cy, r, a) + size * 0.35f, size, j % 3 == 0 ? k.fg : k.dim, Paint.Align.CENTER, k.tf);
        }
    }

    static void tri(Canvas c, float cx, float cy, float deg, float len, float hw, int col) {
        Path p = new Path();
        p.moveTo(Gfx.px(cx, len, deg), Gfx.py(cy, len, deg));
        p.lineTo(Gfx.px(cx, hw, deg + 90f), Gfx.py(cy, hw, deg + 90f));
        p.lineTo(Gfx.px(cx, hw, deg - 90f), Gfx.py(cy, hw, deg - 90f));
        p.close();
        c.drawPath(p, Gfx.fill(col));
    }

    static void analog(Canvas c, float w, float h, Cfg k, int i) {
        float r = Math.min(w, h) / 2f - k.dp(2f), cx = w / 2f, cy = h / 2f;
        float hd = hDeg(k), md = mDeg(k), sw = Math.max(2f, r * 0.05f);
        switch (i) {
            case 0:
                ticks(c, cx, cy, r, k, 12, r * 0.12f, sw * 0.7f, k.dim);
                Gfx.hand(c, cx, cy, hd, r * 0.5f, 0f, sw * 1.3f, k.fg); Gfx.hand(c, cx, cy, md, r * 0.78f, 0f, sw * 0.8f, k.acc);
                c.drawCircle(cx, cy, sw * 1.2f, Gfx.fill(k.acc)); return;
            case 1:
                nums(c, cx, cy, r * 0.8f, k, false, false, r * 0.19f);
                Gfx.hand(c, cx, cy, hd, r * 0.45f, 0f, sw, k.fg); Gfx.hand(c, cx, cy, md, r * 0.62f, 0f, sw * 0.7f, k.acc);
                c.drawCircle(cx, cy, sw, Gfx.fill(k.fg)); return;
            case 2:
                nums(c, cx, cy, r * 0.78f, k, true, false, r * 0.15f);
                Gfx.hand(c, cx, cy, hd, r * 0.42f, 0f, sw, k.fg); Gfx.hand(c, cx, cy, md, r * 0.6f, 0f, sw * 0.7f, k.acc);
                c.drawCircle(cx, cy, sw, Gfx.fill(k.acc)); return;
            case 3:
                ticks(c, cx, cy, r, k, 4, r * 0.22f, sw * 1.3f, k.fg);
                for (int j = 0; j < 12; j++) if (j % 3 != 0) c.drawCircle(Gfx.px(cx, r * 0.92f, j * 30f), Gfx.py(cy, r * 0.92f, j * 30f), sw * 0.5f, Gfx.fill(k.dim));
                Gfx.hand(c, cx, cy, hd, r * 0.5f, 0f, sw * 1.4f, k.fg); Gfx.hand(c, cx, cy, md, r * 0.8f, 0f, sw, k.fg);
                c.drawCircle(cx, cy, sw * 1.3f, Gfx.fill(k.acc)); return;
            case 4:
                c.drawCircle(cx, cy, r, Gfx.fill(k.acc));
                ticks(c, cx, cy, r * 0.93f, k, 12, r * 0.1f, sw * 0.7f, Gfx.alpha(k.onAcc, 150));
                Gfx.hand(c, cx, cy, hd, r * 0.5f, 0f, sw * 1.4f, k.onAcc); Gfx.hand(c, cx, cy, md, r * 0.78f, 0f, sw * 0.9f, k.onAcc);
                c.drawCircle(cx, cy, sw * 1.2f, Gfx.fill(k.bg)); return;
            case 5: {
                RectF o = new RectF(cx - r, cy - r, cx + r, cy + r), o2 = new RectF(cx - r * 0.6f, cy - r * 0.6f, cx + r * 0.6f, cy + r * 0.6f);
                c.drawCircle(cx, cy, r, Gfx.fill(off(k)));
                c.drawArc(o, -90f, md, true, Gfx.fill(Gfx.alpha(k.acc, 200)));
                c.drawCircle(cx, cy, r * 0.6f, Gfx.fill(k.bg));
                c.drawArc(o2, -90f, hd, true, Gfx.fill(k.fg));
                c.drawCircle(cx, cy, r * 0.3f, Gfx.fill(k.bg)); return;
            }
            case 6:
                ticks(c, cx, cy, r, k, 12, r * 0.08f, sw * 0.6f, k.dim);
                Gfx.bar(c, cx, cy, hd, 0f, r * 0.5f, sw * 1.2f, Gfx.fill(k.fg)); Gfx.bar(c, cx, cy, md, 0f, r * 0.8f, sw * 0.8f, Gfx.fill(k.acc));
                c.drawCircle(cx, cy, sw * 1.5f, Gfx.fill(k.bg)); return;
            case 7:
                ticks(c, cx, cy, r, k, 60, r * 0.04f, 1.5f, off(k));
                Gfx.hand(c, cx, cy, hd, r * 0.4f, 0f, sw * 0.8f, k.fg); c.drawCircle(Gfx.px(cx, r * 0.5f, hd), Gfx.py(cy, r * 0.5f, hd), r * 0.1f, Gfx.fill(k.fg));
                Gfx.hand(c, cx, cy, md, r * 0.65f, 0f, sw * 0.6f, k.acc); c.drawCircle(Gfx.px(cx, r * 0.75f, md), Gfx.py(cy, r * 0.75f, md), r * 0.08f, Gfx.fill(k.acc)); return;
            case 8:
                ticks(c, cx, cy, r, k, 12, r * 0.08f, sw * 0.6f, k.dim);
                tri(c, cx, cy, hd, r * 0.55f, r * 0.08f, k.fg); tri(c, cx, cy, md, r * 0.85f, r * 0.06f, k.acc);
                c.drawCircle(cx, cy, sw, Gfx.fill(k.bg)); return;
            case 9:
                c.drawCircle(cx, cy, r * 0.45f, Gfx.line(off(k), sw * 0.5f)); c.drawCircle(cx, cy, r * 0.85f, Gfx.line(off(k), sw * 0.5f));
                c.drawCircle(Gfx.px(cx, r * 0.45f, hd), Gfx.py(cy, r * 0.45f, hd), r * 0.13f, Gfx.fill(k.fg));
                c.drawCircle(Gfx.px(cx, r * 0.85f, md), Gfx.py(cy, r * 0.85f, md), r * 0.1f, Gfx.fill(k.acc)); return;
            case 10: {
                int m = k.now.get(Calendar.MINUTE);
                for (int j = 0; j < 60; j++) { float a = j * 6f; Gfx.bar(c, cx, cy, a, r * 0.8f, r * (j % 5 == 0 ? 0.98f : 0.92f), Math.max(1.2f, r * 0.012f), Gfx.fill(j <= m ? k.acc : off(k))); }
                Gfx.fit(c, String.valueOf(hour(k)), "00", cx - r * 0.4f, cy - r * 0.25f, cx + r * 0.4f, cy + r * 0.25f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                return;
            }
            case 11: {
                c.drawRoundRect(new RectF(cx - r, cy - r, cx + r, cy + r), r * 0.28f, r * 0.28f, Gfx.line(k.fg, sw * 0.8f));
                ticks(c, cx, cy, r * 0.82f, k, 12, r * 0.07f, sw * 0.5f, k.dim);
                Gfx.hand(c, cx, cy, hd, r * 0.45f, 0f, sw * 1.2f, k.fg); Gfx.hand(c, cx, cy, md, r * 0.7f, 0f, sw * 0.8f, k.acc); return;
            }
            case 12: {
                boolean day = k.now.get(Calendar.HOUR_OF_DAY) >= 6 && k.now.get(Calendar.HOUR_OF_DAY) < 18;
                c.drawCircle(cx, cy, r, Gfx.fill(day ? k.fg : off(k)));
                int hc = day ? k.bg : k.fg;
                ticks(c, cx, cy, r * 0.92f, k, 12, r * 0.1f, sw * 0.6f, Gfx.alpha(hc, 160));
                Gfx.hand(c, cx, cy, hd, r * 0.5f, 0f, sw * 1.4f, hc); Gfx.hand(c, cx, cy, md, r * 0.78f, 0f, sw * 0.9f, k.acc);
                c.drawCircle(cx, cy, sw * 1.2f, Gfx.fill(k.acc)); return;
            }
            case 13: {
                RectF o = new RectF(cx - r, cy - r, cx + r, cy + r), o2 = new RectF(cx - r * 0.66f, cy - r * 0.66f, cx + r * 0.66f, cy + r * 0.66f);
                c.drawArc(o, -90f, 360f, false, Gfx.line(off(k), sw * 1.6f)); c.drawArc(o, -90f, Math.max(2f, md), false, Gfx.line(k.acc, sw * 1.6f));
                c.drawArc(o2, -90f, 360f, false, Gfx.line(off(k), sw * 1.6f)); c.drawArc(o2, -90f, Math.max(2f, hd), false, Gfx.line(k.fg, sw * 1.6f));
                Gfx.fit(c, FTime.hh(k) + ":" + FTime.mm(k), "00:00", cx - r * 0.4f, cy - r * 0.15f, cx + r * 0.4f, cy + r * 0.15f, k.fg, k.mono, Paint.Align.CENTER, 0f); return;
            }
            case 14:
                c.drawCircle(cx, cy, r, Gfx.line(k.fg, sw * 0.7f)); c.drawCircle(cx, cy, r * 0.9f, Gfx.line(k.dim, sw * 0.4f));
                nums(c, cx, cy, r * 0.73f, k, false, true, r * 0.24f);
                Gfx.hand(c, cx, cy, hd, r * 0.45f, r * 0.12f, sw, k.fg); Gfx.hand(c, cx, cy, md, r * 0.68f, r * 0.12f, sw * 0.7f, k.fg);
                c.drawCircle(cx, cy, sw * 1.1f, Gfx.fill(k.acc)); return;
            case 15: {
                Paint p = Gfx.line(off(k), sw * 0.6f);
                c.drawLine(cx - r, cy, cx + r, cy, p); c.drawLine(cx, cy - r, cx, cy + r, p); c.drawCircle(cx, cy, r, p);
                Gfx.hand(c, cx, cy, hd, r * 0.5f, 0f, sw * 1.3f, k.fg); Gfx.hand(c, cx, cy, md, r * 0.9f, 0f, sw, k.acc); return;
            }
            case 16:
                for (int j = 0; j < 12; j++) { boolean cur = j == (int) (hd / 30f) % 12; c.drawCircle(Gfx.px(cx, r * 0.85f, j * 30f), Gfx.py(cy, r * 0.85f, j * 30f), cur ? r * 0.1f : r * 0.045f, Gfx.fill(cur ? k.acc : k.dim)); }
                c.drawCircle(Gfx.px(cx, r * 0.5f, md), Gfx.py(cy, r * 0.5f, md), r * 0.07f, Gfx.line(k.fg, sw * 0.7f));
                Gfx.fit(c, FTime.hh(k), "00", cx - r * 0.3f, cy - r * 0.15f, cx + r * 0.3f, cy + r * 0.15f, k.fg, k.tf, Paint.Align.CENTER, 0f); return;
            case 17:
                c.drawCircle(cx, cy, r, Gfx.line(off(k), sw * 0.6f));
                tri(c, cx, cy, hd, r * 0.95f, r * 0.14f, k.acc);
                c.drawCircle(cx, cy, r * 0.5f, Gfx.fill(k.bg));
                Gfx.fit(c, FTime.hh(k) + ":" + FTime.mm(k), "00:00", cx - r * 0.42f, cy - r * 0.18f, cx + r * 0.42f, cy + r * 0.18f, k.fg, k.tf, Paint.Align.CENTER, 0f); return;
            case 18: {
                float hh24 = k.now.get(Calendar.HOUR_OF_DAY) + k.now.get(Calendar.MINUTE) / 60f, a = hh24 * 15f;
                for (int j = 0; j < 24; j++) c.drawCircle(Gfx.px(cx, r * 0.88f, j * 15f), Gfx.py(cy, r * 0.88f, j * 15f), j % 6 == 0 ? r * 0.05f : r * 0.03f, Gfx.fill(k.dim));
                Gfx.hand(c, cx, cy, a, r * 0.75f, r * 0.1f, sw, k.acc);
                Gfx.txt(c, "24", cx, cy - r * 0.55f, r * 0.14f, k.dim, Paint.Align.CENTER, k.mono);
                Gfx.txt(c, "12", cx, cy + r * 0.72f, r * 0.14f, k.dim, Paint.Align.CENTER, k.mono);
                c.drawCircle(cx, cy, sw * 1.1f, Gfx.fill(k.fg)); return;
            }
            default: {
                float s = r * 0.8f, ax = cx - r * 0.1f;
                ticks(c, ax, cy, s, k, 12, s * 0.12f, sw * 0.6f, k.dim);
                Gfx.hand(c, ax, cy, hd, s * 0.5f, 0f, sw, k.fg); Gfx.hand(c, ax, cy, md, s * 0.78f, 0f, sw * 0.7f, k.acc);
                float bx = cx + r * 0.55f;
                c.drawRect(bx - r * 0.2f, cy - r * 0.14f, bx + r * 0.2f, cy + r * 0.14f, Gfx.fill(k.fg));
                Gfx.fit(c, String.valueOf(k.now.get(Calendar.DAY_OF_MONTH)), "00", bx - r * 0.17f, cy - r * 0.12f, bx + r * 0.17f, cy + r * 0.12f, k.bg, k.tf, Paint.Align.CENTER, 0f);
            }
        }
    }

    static int hour(Cfg k) { return FTime.hour(k); }

    static String words(Cfg k) {
        String[] n = {"TWELVE", "ONE", "TWO", "THREE", "FOUR", "FIVE", "SIX", "SEVEN", "EIGHT", "NINE", "TEN", "ELEVEN"};
        int hh = k.now.get(Calendar.HOUR_OF_DAY), m = k.now.get(Calendar.MINUTE);
        int r = (m + 2) / 5 * 5;
        int hr = (hh + (r > 30 ? 1 : 0)) % 12;
        if (r == 60) { r = 0; hr = (hh + 1) % 12; }
        switch (r) {
            case 0: return n[hr] + " O'CLOCK";
            case 5: return "FIVE PAST " + n[hr];
            case 10: return "TEN PAST " + n[hr];
            case 15: return "QUARTER PAST " + n[hr];
            case 20: return "TWENTY PAST " + n[hr];
            case 25: return "TWENTY FIVE PAST " + n[hr];
            case 30: return "HALF PAST " + n[hr];
            case 35: return "TWENTY FIVE TO " + n[hr];
            case 40: return "TWENTY TO " + n[hr];
            case 45: return "QUARTER TO " + n[hr];
            case 50: return "TEN TO " + n[hr];
            default: return "FIVE TO " + n[hr];
        }
    }

    static void digital(Canvas c, float w, float h, Cfg k, int i) {
        String hh = FTime.hh(k), mm = FTime.mm(k), t = hh + ":" + mm;
        Calendar n = k.now;
        float gap = k.dp(4f);
        String[] dn = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};
        String[] mo = {"JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"};
        int min = n.get(Calendar.MINUTE), hr24 = n.get(Calendar.HOUR_OF_DAY), dow = (n.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int mod = hr24 * 60 + min;
        switch (i - 20) {
            case 0: Gfx.fit(c, t, "00:00", 0, 0, w, h, k.fg, k.tf, Paint.Align.CENTER, 0f); return;
            case 1: Gfx.fit(c, t, "00:00", 0, 0, w, h, k.fg, k.mono, Paint.Align.CENTER, 0f); return;
            case 2:
                Gfx.fit(c, hh, "00", 0, 0, w * 0.55f, h * 0.46f, k.fg, k.tf, Paint.Align.LEFT, 0f); Gfx.fit(c, mm, "00", 0, h * 0.54f, w * 0.55f, h, k.acc, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, dn[n.get(Calendar.DAY_OF_WEEK) - 1], w, h * 0.45f, h * 0.3f, k.fg, Paint.Align.RIGHT, k.tf);
                Gfx.txt(c, n.get(Calendar.DAY_OF_MONTH) + " " + mo[n.get(Calendar.MONTH)], w, h * 0.75f, h * 0.18f, k.dim, Paint.Align.RIGHT, k.mono); return;
            case 3: Gfx.fit(c, hh, "00", 0, 0, w * 0.47f, h, k.acc, k.tf, Paint.Align.RIGHT, 0f); Gfx.fit(c, mm, "00", w * 0.53f, 0, w, h, k.fg, k.tf, Paint.Align.LEFT, 0f); return;
            case 4:
                Gfx.fit(c, t, "00:00", 0, 0, w, h * 0.72f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.seg(c, 0, h * 0.8f, w, h * 0.9f, 30, min / 60f, k.acc, off(k), k.dp(2f)); return;
            case 5:
                Gfx.fit(c, t, "00:00", 0, 0, w, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                for (int j = 0; j < 7; j++) { float cw = (w - gap * 6) / 7f; c.drawRect(j * (cw + gap), h * 0.8f, j * (cw + gap) + cw, h * 0.9f, Gfx.fill(j == dow ? k.acc : (j < dow ? k.fg : off(k)))); } return;
            case 6: {
                Gfx.fit(c, t, "00:00", 0, 0, w, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                String[] l = {"M", "T", "W", "T", "F", "S", "S"};
                for (int j = 0; j < 7; j++) Gfx.txt(c, l[j], j * w / 7f + w / 14f, h * 0.92f, h * 0.2f, j == dow ? k.acc : k.dim, Paint.Align.CENTER, k.tf);
                return;
            }
            case 7: Gfx.wrap(c, words(k), 0, 0, w, h, k.fg, k.tf, Paint.Align.LEFT, h * 0.55f); return;
            case 8:
                Gfx.txt(c, "H", 0, h * 0.45f, h * 0.25f, k.dim, Paint.Align.LEFT, k.mono); Gfx.fit(c, hh, "00", w * 0.1f, 0, w * 0.48f, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "M", w * 0.52f, h * 0.45f, h * 0.25f, k.dim, Paint.Align.LEFT, k.mono); Gfx.fit(c, mm, "00", w * 0.62f, 0, w, h * 0.5f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                Gfx.seg(c, 0, h * 0.62f, w, h * 0.72f, 24, hr24 / 24f, k.fg, off(k), k.dp(2f));
                Gfx.lab(c, k, "HOUR " + hr24 + " OF 24", 0, h, Paint.Align.LEFT); return;
            case 9: Gfx.fit(c, t, "00:00", 0, 0, w, h, k.fg, k.tf, Paint.Align.CENTER, Math.max(1.5f, h * 0.012f)); return;
            case 10:
                Gfx.fit(c, t, "00:00", 0, 0, w, h * 0.68f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "DAY " + Math.round(mod / 14.4f) + "% GONE", 0, h * 0.95f, h * 0.18f, k.acc, Paint.Align.LEFT, k.mono); return;
            case 11: {
                String d = hh + mm;
                float cw = (w - gap * 3) / 4f;
                for (int j = 0; j < 4; j++) {
                    float x = j * (cw + gap);
                    c.drawRoundRect(new RectF(x, h * 0.05f, x + cw, h * 0.95f), k.dp(8f), k.dp(8f), Gfx.fill(j < 2 ? k.acc : Gfx.alpha(k.dim, 90)));
                    Gfx.fit(c, d.substring(j, j + 1), "0", x + cw * 0.15f, h * 0.18f, x + cw * 0.85f, h * 0.82f, j < 2 ? k.onAcc : k.fg, k.tf, Paint.Align.CENTER, 0f);
                }
                return;
            }
            case 12:
                Gfx.fit(c, t, "00:00", 0, 0, w * 0.8f, h, k.fg, k.tf, Paint.Align.LEFT, 0f);
                if (!k.h24) { Gfx.txt(c, hr24 < 12 ? "AM" : "PM", w, h * 0.4f, h * 0.22f, k.acc, Paint.Align.RIGHT, k.tf); Gfx.txt(c, dn[n.get(Calendar.DAY_OF_WEEK) - 1], w, h * 0.75f, h * 0.18f, k.dim, Paint.Align.RIGHT, k.mono); }
                else { Gfx.txt(c, dn[n.get(Calendar.DAY_OF_WEEK) - 1], w, h * 0.4f, h * 0.22f, k.acc, Paint.Align.RIGHT, k.tf); Gfx.txt(c, String.valueOf(n.get(Calendar.DAY_OF_MONTH)), w, h * 0.75f, h * 0.22f, k.fg, Paint.Align.RIGHT, k.tf); } return;
            case 13: { StringBuilder b = new StringBuilder(); for (char ch : t.toCharArray()) b.append(ch).append(' '); Gfx.fit(c, b.toString().trim(), "0 0 : 0 0", 0, h * 0.25f, w, h * 0.75f, k.fg, k.tf, Paint.Align.CENTER, 0f); return; }
            case 14:
                Gfx.fit(c, t, "00:00", 0, 0, w, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, dn[n.get(Calendar.DAY_OF_WEEK) - 1] + " " + n.get(Calendar.DAY_OF_MONTH) + " " + mo[n.get(Calendar.MONTH)], 0, h * 0.93f, h * 0.2f, k.acc, Paint.Align.LEFT, k.mono); return;
            case 15:
                c.drawRoundRect(new RectF(0, h * 0.12f, w, h * 0.88f), h * 0.38f, h * 0.38f, Gfx.fill(k.acc));
                Gfx.fit(c, t, "00:00", h * 0.4f, h * 0.25f, w - h * 0.4f, h * 0.75f, k.onAcc, k.tf, Paint.Align.CENTER, 0f); return;
            case 16: {
                int cols = 24; float s = Math.min((w - gap * (cols - 1)) / cols, h * 0.14f);
                for (int j = 0; j < cols; j++) c.drawCircle(j * (s + gap) + s / 2f, h * 0.9f - s / 2f, s / 2f, Gfx.fill(j < hr24 ? k.fg : (j == hr24 ? k.acc : off(k))));
                Gfx.fit(c, t, "00:00", 0, 0, w, h * 0.72f, k.fg, k.tf, Paint.Align.LEFT, 0f); return;
            }
            case 17: Gfx.fit(c, String.valueOf(mod), "0000", 0, 0, w * 0.7f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f); Gfx.txt(c, "MINUTES SINCE MIDNIGHT", 0, h * 0.95f, h * 0.15f, k.dim, Paint.Align.LEFT, k.mono); Gfx.txt(c, t, w, h * 0.3f, h * 0.2f, k.acc, Paint.Align.RIGHT, k.mono); return;
            case 18: {
                String dec = String.format("%.2f", mod / 60f);
                Gfx.fit(c, dec, "00.00", 0, 0, w, h * 0.7f, k.acc, k.tf, Paint.Align.LEFT, 0f); Gfx.txt(c, "DECIMAL HOURS   " + t, 0, h * 0.95f, h * 0.15f, k.dim, Paint.Align.LEFT, k.mono); return;
            }
            default:
                c.drawRoundRect(new RectF(0, 0, w, h), k.dp(12f), k.dp(12f), Gfx.fill(k.acc));
                c.drawRoundRect(new RectF(k.dp(4f), k.dp(4f), w - k.dp(4f), h - k.dp(4f)), k.dp(9f), k.dp(9f), Gfx.line(k.onAcc, k.dp(2f)));
                Gfx.fit(c, t, "00:00", w * 0.1f, h * 0.18f, w * 0.9f, h * 0.82f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
        }
    }
}
