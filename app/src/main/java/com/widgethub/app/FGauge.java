package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.Calendar;
import java.util.Locale;

/** Time progress shown in many shapes. Read-only displays. */
final class FGauge {
    private FGauge() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "ga01": waffle(c, w, h, k); return true;
            case "ga02": stairs(c, w, h, k); return true;
            case "ga03": thermo(c, w, h, k); return true;
            case "ga04": dayPie(c, w, h, k); return true;
            case "ga05": battery(c, w, h, k); return true;
            case "ga06": bullets(c, w, h, k); return true;
            case "ga07": candle(c, w, h, k); return true;
            case "ga08": glass(c, w, h, k); return true;
            case "ga09": mountain(c, w, h, k); return true;
            case "ga10": road(c, w, h, k); return true;
            case "ga11": speedo(c, w, h, k); return true;
            case "ga12": rings(c, w, h, k); return true;
            case "ga13": hourBars(c, w, h, k); return true;
            case "ga14": spark(c, w, h, k); return true;
            case "ga15": months(c, w, h, k); return true;
            case "ga16": life(c, w, h, k); return true;
            case "ga17": ruler(c, w, h, k); return true;
            case "ga18": days30(c, w, h, k); return true;
            case "ga19": split(c, w, h, k); return true;
            case "ga20": workday(c, w, h, k); return true;
            default: return false;
        }
    }

    // ---------- fractions ----------
    static float dayF(Cfg k) { return (k.now.get(Calendar.HOUR_OF_DAY) * 60f + k.now.get(Calendar.MINUTE)) / 1440f; }
    static float weekF(Cfg k) { int d = (k.now.get(Calendar.DAY_OF_WEEK) + 5) % 7; return (d + dayF(k)) / 7f; }
    static float monthF(Cfg k) { return (k.now.get(Calendar.DAY_OF_MONTH) - 1 + dayF(k)) / k.now.getActualMaximum(Calendar.DAY_OF_MONTH); }
    static float yearF(Cfg k) { return (k.now.get(Calendar.DAY_OF_YEAR) - 1 + dayF(k)) / k.now.getActualMaximum(Calendar.DAY_OF_YEAR); }
    static int pc(float f) { return Math.round(f * 100f); }
    static float sm(float h, Cfg k) { return Math.min(h * 0.12f, k.dp(10f)); }
    static int track(Cfg k) { return Gfx.alpha(k.dim, 70); }
    static void cap(Canvas c, float w, float h, Cfg k, String s) { Gfx.txt(c, s, 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono); }

    static void waffle(Canvas c, float w, float h, Cfg k) {
        float p = yearF(k) * 100f;
        float cell = Math.min(w * 0.5f, h * 0.92f) / 10f;
        for (int i = 0; i < 100; i++) {
            float x = (i % 10) * cell, y = (i / 10) * cell;
            int col = i + 1 <= (int) p ? k.fg : (i == (int) p ? k.acc : track(k));
            c.drawRect(x, y, x + cell * 0.84f, y + cell * 0.84f, Gfx.fill(col));
        }
        float x = cell * 10f + k.dp(16f);
        Gfx.fit(c, pc(yearF(k) / 1f) + "%", "100%", x, h * 0.05f, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "OF " + k.now.get(Calendar.YEAR), x, h * 0.66f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void stairs(Canvas c, float w, float h, Cfg k) {
        int d = (k.now.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        String[] nm = {"M", "T", "W", "T", "F", "S", "S"};
        float gap = k.dp(4f), bw = (w - gap * 6f) / 7f, base = h * 0.84f;
        for (int i = 0; i < 7; i++) {
            float bh = base * (0.22f + 0.78f * (i + 1) / 7f), x = i * (bw + gap);
            c.drawRect(x, base - bh, x + bw, base, Gfx.fill(i < d ? k.fg : (i == d ? k.acc : track(k))));
            Gfx.txt(c, nm[i], x + bw / 2f, h, Math.min(h * 0.13f, k.dp(10f)), i == d ? k.acc : k.dim, Paint.Align.CENTER, k.mono);
        }
    }

    static void thermo(Canvas c, float w, float h, Cfg k) {
        float f = monthF(k);
        float tw = Math.min(w * 0.2f, h * 0.2f), cx = tw, top = h * 0.02f, bot = h * 0.86f;
        Gfx.rrect(c, cx - tw / 2f, top, cx + tw / 2f, bot, tw / 2f, Gfx.line(k.fg, Math.max(2f, k.dp(2f))));
        c.drawCircle(cx, bot, tw * 0.95f, Gfx.fill(k.acc));
        float lvl = bot - (bot - top - tw) * f;
        c.drawRect(cx - tw * 0.2f, lvl, cx + tw * 0.2f, bot, Gfx.fill(k.acc));
        Gfx.fit(c, pc(f) + "%", "100%", cx + tw + k.dp(12f), 0, w, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "OF " + Data.MONTHS[k.now.get(Calendar.MONTH)], cx + tw + k.dp(12f), h * 0.8f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void dayPie(Canvas c, float w, float h, Cfg k) {
        float f = dayF(k), r = Math.min(w * 0.5f, h) / 2f * 0.94f, cx = r + k.dp(2f), cy = h / 2f;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        c.drawArc(o, -90, 360, true, Gfx.fill(track(k)));
        c.drawArc(o, -90, 360f * f, true, Gfx.fill(k.acc));
        for (int i = 0; i < 24; i++) {
            float a = i * 15f, l = i % 6 == 0 ? 0.82f : 0.9f;
            c.drawLine(Gfx.px(cx, r * l, a), Gfx.py(cy, r * l, a), Gfx.px(cx, r, a), Gfx.py(cy, r, a), Gfx.line(k.bg, Math.max(1f, r * 0.02f)));
        }
        float x = cx + r + k.dp(16f);
        Gfx.fit(c, pc(f) + "%", "100%", x, h * 0.1f, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "OF TODAY GONE", x, h * 0.66f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        int left = Math.round((1f - f) * 1440f);
        Gfx.txt(c, (left / 60) + "H " + Gfx.two(left % 60) + "M LEFT", x, h * 0.9f, Math.min(h * 0.15f, k.dp(13f)), k.acc, Paint.Align.LEFT, k.mono);
    }

    static void battery(Canvas c, float w, float h, Cfg k) {
        float f = yearF(k), bw = w * 0.68f, bh = h * 0.72f, y = (h - bh) / 2f;
        Gfx.rrect(c, 0, y, bw, y + bh, k.dp(5f), Gfx.line(k.fg, Math.max(2f, k.dp(2.5f))));
        c.drawRect(bw, y + bh * 0.3f, bw + w * 0.03f, y + bh * 0.7f, Gfx.fill(k.fg));
        int cells = 10, on = (int) (f * cells);
        float pad = k.dp(5f), cw = (bw - pad * 2f - pad * (cells - 1)) / cells;
        for (int i = 0; i < cells; i++) {
            float x = pad + i * (cw + pad);
            int col = i < on ? k.acc : (i == on ? Gfx.alpha(k.acc, 120) : track(k));
            c.drawRect(x, y + pad, x + cw, y + bh - pad, Gfx.fill(col));
        }
        Gfx.fit(c, pc(f) + "%", "100%", bw + w * 0.07f, 0, w, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, String.valueOf(k.now.get(Calendar.YEAR)), bw + w * 0.07f, h * 0.9f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void bullets(Canvas c, float w, float h, Cfg k) {
        float[] f = {dayF(k), weekF(k), monthF(k), yearF(k)};
        String[] nm = {"DAY", "WEEK", "MONTH", "YEAR"};
        float rh = h / 4f;
        for (int i = 0; i < 4; i++) {
            float t = i * rh;
            Gfx.txt(c, nm[i], 0, t + rh * 0.68f, Math.min(rh * 0.5f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
            float l = w * 0.22f, r = w * 0.8f;
            c.drawRect(l, t + rh * 0.22f, r, t + rh * 0.74f, Gfx.fill(track(k)));
            c.drawRect(l, t + rh * 0.22f, l + (r - l) * f[i], t + rh * 0.74f, Gfx.fill(i == 3 ? k.acc : k.fg));
            Gfx.txt(c, pc(f[i]) + "%", w, t + rh * 0.74f, Math.min(rh * 0.62f, k.dp(14f)), k.fg, Paint.Align.RIGHT, k.tf);
        }
    }

    static void candle(Canvas c, float w, float h, Cfg k) {
        float left = 1f - yearF(k);
        float cw = Math.min(w * 0.22f, h * 0.3f), cx = cw, bot = h * 0.96f, maxH = h * 0.66f;
        float bh = Math.max(h * 0.04f, maxH * left);
        c.drawRect(cx - cw / 2f, bot - bh, cx + cw / 2f, bot, Gfx.fill(Gfx.mix(k.fg, k.bg, 0.1f)));
        c.drawRect(cx - cw / 2f, bot - bh, cx - cw / 2f + cw * 0.18f, bot, Gfx.fill(Gfx.alpha(k.bg, 70)));
        c.drawRect(cx - 1f, bot - bh - h * 0.05f, cx + 1f, bot - bh, Gfx.fill(k.dim));
        Path fl = new Path();
        float fy = bot - bh - h * 0.05f;
        fl.moveTo(cx, fy - h * 0.2f); fl.quadTo(cx + cw * 0.5f, fy - h * 0.05f, cx, fy); fl.quadTo(cx - cw * 0.5f, fy - h * 0.05f, cx, fy - h * 0.2f); fl.close();
        c.drawPath(fl, Gfx.fill(k.acc));
        int days = k.now.getActualMaximum(Calendar.DAY_OF_YEAR) - k.now.get(Calendar.DAY_OF_YEAR);
        float x = cx + cw + k.dp(14f);
        Gfx.fit(c, String.valueOf(days), "000", x, h * 0.2f, w, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "DAYS OF THE YEAR BURN", x, h * 0.8f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void glass(Canvas c, float w, float h, Cfg k) {
        float f = monthF(k), gh = h * 0.94f, gt = Math.min(w * 0.4f, h * 0.7f), gb = gt * 0.7f, cx = gt / 2f + k.dp(2f);
        float top = h * 0.02f, bot = top + gh;
        float lvl = bot - gh * f;
        float wl = gb + (gt - gb) * ((bot - lvl) / gh);
        Path wp = new Path();
        wp.moveTo(cx - wl / 2f, lvl); wp.lineTo(cx + wl / 2f, lvl); wp.lineTo(cx + gb / 2f, bot); wp.lineTo(cx - gb / 2f, bot); wp.close();
        c.drawPath(wp, Gfx.fill(Gfx.alpha(k.acc, 230)));
        Path gp = new Path();
        gp.moveTo(cx - gt / 2f, top); gp.lineTo(cx - gb / 2f, bot); gp.lineTo(cx + gb / 2f, bot); gp.lineTo(cx + gt / 2f, top);
        c.drawPath(gp, Gfx.line(k.fg, Math.max(2f, k.dp(2.5f))));
        float x = gt + k.dp(18f);
        Gfx.fit(c, pc(f) + "%", "100%", x, h * 0.1f, w, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, Data.MONTHS[k.now.get(Calendar.MONTH)] + " FILLED", x, h * 0.78f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void mountain(Canvas c, float w, float h, Cfg k) {
        float f = yearF(k);
        float[] xs = {0, 0.2f, 0.32f, 0.5f, 0.68f, 0.8f, 1f}, ys = {0.9f, 0.5f, 0.64f, 0.12f, 0.55f, 0.42f, 0.9f};
        Path p = new Path();
        p.moveTo(0, h * 0.9f);
        for (int i = 0; i < xs.length; i++) p.lineTo(w * xs[i], h * ys[i]);
        p.lineTo(w, h * 0.9f);
        p.close();
        c.drawPath(p, Gfx.fill(track(k)));
        // climber along the ridge
        float total = 0;
        float[] seg = new float[xs.length - 1];
        for (int i = 0; i < seg.length; i++) { float dx = (xs[i + 1] - xs[i]) * w, dy = (ys[i + 1] - ys[i]) * h; seg[i] = (float) Math.sqrt(dx * dx + dy * dy); total += seg[i]; }
        float want = total * f, acc = 0;
        float px = 0, py = h * 0.9f;
        Path trail = new Path();
        trail.moveTo(0, h * 0.9f);
        for (int i = 0; i < seg.length; i++) {
            float x0 = w * xs[i], y0 = h * ys[i], x1 = w * xs[i + 1], y1 = h * ys[i + 1];
            if (i == 0) { x0 = 0; y0 = h * 0.9f; }
            if (acc + seg[i] >= want) {
                float t = (want - acc) / Math.max(1f, seg[i]);
                px = x0 + (x1 - x0) * t; py = y0 + (y1 - y0) * t;
                trail.lineTo(px, py);
                break;
            }
            trail.lineTo(x1, y1);
            acc += seg[i];
            px = x1; py = y1;
        }
        c.drawPath(trail, Gfx.line(k.fg, Math.max(2f, k.dp(2f))));
        c.drawCircle(px, py, Math.max(4f, k.dp(5f)), Gfx.fill(k.acc));
        Gfx.txt(c, pc(f) + "% OF " + k.now.get(Calendar.YEAR) + " CLIMBED", 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void road(Canvas c, float w, float h, Cfg k) {
        float f = yearF(k), y = h * 0.55f, rh = h * 0.26f;
        c.drawRect(0, y - rh / 2f, w, y + rh / 2f, Gfx.fill(track(k)));
        for (float x = 0; x < w; x += k.dp(16f)) c.drawRect(x, y - 1f, x + k.dp(8f), y + 1f, Gfx.fill(k.dim));
        float cw = rh * 1.6f, cx = (w - cw) * f;
        Gfx.rrect(c, cx, y - rh * 0.3f, cx + cw, y + rh * 0.3f, rh * 0.12f, Gfx.fill(k.acc));
        Gfx.rrect(c, cx + cw * 0.3f, y - rh * 0.3f, cx + cw * 0.7f, y - rh * 0.05f, rh * 0.06f, Gfx.fill(k.bg));
        Gfx.txt(c, "JAN", 0, h * 0.2f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "DEC", w, h * 0.2f, sm(h, k), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.txt(c, pc(f) + "% OF THE YEAR TRAVELLED", 0, h, sm(h, k), k.fg, Paint.Align.LEFT, k.mono);
    }

    static void speedo(Canvas c, float w, float h, Cfg k) {
        float f = dayF(k), r = Math.min(w, h) / 2f * 0.9f, cx = w / 2f, cy = h / 2f;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        float sw = Math.max(5f, r * 0.12f);
        c.drawArc(o, 135, 270, false, Gfx.line(track(k), sw));
        c.drawArc(o, 135, 270f * f, false, Gfx.line(k.acc, sw));
        for (int i = 0; i <= 8; i++) {
            float a = 225f + i * 33.75f;
            c.drawLine(Gfx.px(cx, r * 0.68f, a - 360f + 360f), Gfx.py(cy, r * 0.68f, a), Gfx.px(cx, r * 0.78f, a), Gfx.py(cy, r * 0.78f, a), Gfx.line(k.dim, Math.max(1f, r * 0.02f)));
        }
        float ang = 225f + 270f * f;
        Gfx.hand(c, cx, cy, ang, r * 0.62f, r * 0.1f, Math.max(3f, r * 0.04f), k.fg);
        c.drawCircle(cx, cy, Math.max(4f, r * 0.07f), Gfx.fill(k.fg));
        Gfx.txt(c, pc(f) + "%", cx, cy + r * 0.62f, r * 0.26f, k.fg, Paint.Align.CENTER, k.tf);
        Gfx.txt(c, "DAY", cx, cy + r * 0.9f, Math.min(r * 0.14f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void rings(Canvas c, float w, float h, Cfg k) {
        float[] f = {dayF(k), weekF(k), monthF(k), yearF(k)};
        String[] nm = {"DAY", "WEEK", "MONTH", "YEAR"};
        float R = Math.min(w * 0.5f, h) / 2f * 0.96f, cx = R + k.dp(2f), cy = h / 2f;
        float sw = R * 0.13f;
        for (int i = 0; i < 4; i++) {
            float r = R - sw * (0.5f + i * 1.35f);
            Gfx.ring(c, cx, cy, r, sw * 0.8f, f[i], i == 3 ? k.acc : k.fg, track(k));
        }
        float x = cx + R + k.dp(18f), rh = h / 4f;
        for (int i = 0; i < 4; i++) {
            Gfx.txt(c, nm[i], x, i * rh + rh * 0.45f, Math.min(rh * 0.32f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
            Gfx.txt(c, pc(f[i]) + "%", x, i * rh + rh * 0.9f, Math.min(rh * 0.5f, k.dp(16f)), i == 3 ? k.acc : k.fg, Paint.Align.LEFT, k.tf);
        }
    }

    static void hourBars(Canvas c, float w, float h, Cfg k) {
        int hr = k.now.get(Calendar.HOUR_OF_DAY);
        float frac = k.now.get(Calendar.MINUTE) / 60f;
        float gap = k.dp(2f), bw = (w - gap * 23f) / 24f, base = h * 0.84f;
        for (int i = 0; i < 24; i++) {
            float x = i * (bw + gap);
            float bh = base * (0.35f + 0.65f * (float) Math.sin(Math.PI * (i + 0.5f) / 24f));
            int col = i < hr ? k.fg : (i == hr ? k.acc : track(k));
            c.drawRect(x, base - bh, x + bw, base, Gfx.fill(track(k)));
            float fill = i < hr ? bh : (i == hr ? bh * frac : 0);
            c.drawRect(x, base - fill, x + bw, base, Gfx.fill(col));
        }
        Gfx.txt(c, "00", 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "12", w / 2f, h, sm(h, k), k.dim, Paint.Align.CENTER, k.mono);
        Gfx.txt(c, "24", w, h, sm(h, k), k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void spark(Canvas c, float w, float h, Cfg k) {
        int n = k.now.getActualMaximum(Calendar.DAY_OF_YEAR), today = k.now.get(Calendar.DAY_OF_YEAR);
        Path p = new Path();
        float top = h * 0.05f, bot = h * 0.78f;
        float mx = 0, my = 0;
        for (int d = 1; d <= n; d++) {
            double l = FCycle.dayLen(d);
            float x = w * (d - 1f) / (n - 1f), y = (float) (bot - (l - 8.0) / 8.0 * (bot - top));
            if (d == 1) p.moveTo(x, y); else p.lineTo(x, y);
            if (d == today) { mx = x; my = y; }
        }
        c.drawPath(p, Gfx.line(k.fg, Math.max(2f, k.dp(2f))));
        c.drawRect(mx - 1f, top, mx + 1f, bot, Gfx.fill(Gfx.alpha(k.dim, 120)));
        c.drawCircle(mx, my, Math.max(4f, k.dp(5f)), Gfx.fill(k.acc));
        cap(c, w, h, k, "DAYLIGHT THROUGH THE YEAR  APPROX 47N");
    }

    static void months(Canvas c, float w, float h, Cfg k) {
        int m = k.now.get(Calendar.MONTH), y = k.now.get(Calendar.YEAR);
        String ini = "JFMAMJJASOND";
        float gap = k.dp(3f), bw = (w - gap * 11f) / 12f, base = h * 0.82f;
        for (int i = 0; i < 12; i++) {
            Calendar t = Calendar.getInstance();
            t.clear(); t.set(y, i, 1);
            int dm = t.getActualMaximum(Calendar.DAY_OF_MONTH);
            float bh = base * (0.35f + 0.65f * (dm - 28f) / 3f);
            float x = i * (bw + gap);
            c.drawRect(x, base - bh, x + bw, base, Gfx.fill(i < m ? k.fg : (i == m ? k.acc : track(k))));
            Gfx.txt(c, ini.substring(i, i + 1), x + bw / 2f, h, Math.min(h * 0.13f, k.dp(10f)), i == m ? k.acc : k.dim, Paint.Align.CENTER, k.mono);
        }
    }

    static void life(Canvas c, float w, float h, Cfg k) {
        Calendar b = Calendar.getInstance();
        b.setTimeInMillis(k.date);
        int age = k.now.get(Calendar.YEAR) - b.get(Calendar.YEAR);
        if (k.now.get(Calendar.DAY_OF_YEAR) < b.get(Calendar.DAY_OF_YEAR)) age--;
        age = Math.max(0, age);
        float cell = Math.min(w * 0.6f / 10f, h * 0.9f / 9f);
        for (int i = 0; i < 90; i++) {
            float x = (i % 10) * cell, y = (i / 10) * cell;
            c.drawRect(x, y, x + cell * 0.82f, y + cell * 0.82f, Gfx.fill(i < age ? k.fg : (i == age ? k.acc : track(k))));
        }
        float x = cell * 10f + k.dp(14f);
        Gfx.fit(c, String.valueOf(age), "00", x, h * 0.05f, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "OF 90 YEARS", x, h * 0.66f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, pc(age / 90f) + "% LIVED", x, h * 0.88f, Math.min(h * 0.15f, k.dp(13f)), k.acc, Paint.Align.LEFT, k.mono);
    }

    static void ruler(Canvas c, float w, float h, Cfg k) {
        float f = yearF(k);
        Gfx.fit(c, String.format(Locale.US, "%.1f", f * 100f) + "%", "100.0%", 0, 0, w, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        float y = h * 0.8f;
        for (int i = 0; i <= 100; i++) {
            float x = w * i / 100f;
            float tl = i % 10 == 0 ? h * 0.2f : (i % 5 == 0 ? h * 0.13f : h * 0.07f);
            c.drawRect(x - 0.5f, y - tl, x + 0.5f, y, Gfx.fill(i <= f * 100f ? k.fg : track(k)));
        }
        float mx = w * f;
        Path p = new Path();
        p.moveTo(mx, y + k.dp(1f)); p.lineTo(mx - h * 0.06f, y + h * 0.14f); p.lineTo(mx + h * 0.06f, y + h * 0.14f); p.close();
        c.drawPath(p, Gfx.fill(k.acc));
        cap(c, w, h, k, "");
    }

    static void days30(Canvas c, float w, float h, Cfg k) {
        long ms = k.date - k.now.getTimeInMillis();
        long days = Math.max(0, (ms + 86399999L) / 86400000L);
        Gfx.fit(c, String.valueOf(days), "000", 0, 0, w * 0.45f, h * 0.7f, days == 0 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        float cell = Math.min(w * 0.5f / 10f, h * 0.8f / 3f);
        float x0 = w - cell * 10f;
        for (int i = 0; i < 30; i++) {
            float x = x0 + (i % 10) * cell, y = (i / 10) * cell;
            c.drawRect(x, y, x + cell * 0.8f, y + cell * 0.8f, Gfx.fill(i < days ? k.acc : track(k)));
        }
        Gfx.txt(c, days == 1 ? "DAY LEFT" : "DAYS LEFT", 0, h * 0.86f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        cap(c, w, h, k, days > 30 ? "EACH SQUARE IS A DAY, LAST 30 SHOWN" : "");
    }

    static void split(Canvas c, float w, float h, Cfg k) {
        float r = Math.min(w * 0.5f, h) / 2f * 0.9f, cx = r + k.dp(4f), cy = h / 2f;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        float sw = Math.max(8f, r * 0.26f);
        int[] cols = {track(k), k.fg, k.acc, Gfx.alpha(k.fg, 110)};
        for (int i = 0; i < 4; i++) c.drawArc(o, -90 + i * 90 + 1.5f, 87f, false, Gfx.line(cols[i], sw));
        float a = dayF(k) * 360f;
        c.drawCircle(Gfx.px(cx, r, a), Gfx.py(cy, r, a), Math.max(5f, sw * 0.5f), Gfx.fill(k.fg));
        c.drawCircle(Gfx.px(cx, r, a), Gfx.py(cy, r, a), Math.max(2.5f, sw * 0.25f), Gfx.fill(k.bg));
        String[] nm = {"NIGHT", "MORNING", "AFTERNOON", "EVENING"};
        int part = k.now.get(Calendar.HOUR_OF_DAY) / 6;
        float x = cx + r + k.dp(16f);
        Gfx.txt(c, "NOW", x, h * 0.2f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, nm[part], "AFTERNOON", x, h * 0.28f, w, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, Gfx.two(k.now.get(Calendar.HOUR_OF_DAY)) + ":" + Gfx.two(k.now.get(Calendar.MINUTE)), x, h * 0.82f, Math.min(h * 0.16f, k.dp(14f)), k.acc, Paint.Align.LEFT, k.mono);
    }

    static void workday(Canvas c, float w, float h, Cfg k) {
        float hr = k.now.get(Calendar.HOUR_OF_DAY) + k.now.get(Calendar.MINUTE) / 60f;
        float f = Math.max(0f, Math.min(1f, (hr - 9f) / 8f));
        String big = hr < 9f ? "SOON" : (hr >= 17f ? "DONE" : pc(f) + "%");
        Gfx.fit(c, big, "100%", 0, 0, w * 0.7f, h * 0.55f, hr >= 17f ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        float y0 = h * 0.64f, y1 = h * 0.8f;
        c.drawRect(0, y0, w, y1, Gfx.fill(track(k)));
        c.drawRect(0, y0, w * f, y1, Gfx.fill(k.acc));
        for (int i = 1; i < 8; i++) c.drawRect(w * i / 8f - 1f, y0, w * i / 8f + 1f, y1, Gfx.fill(k.bg));
        Gfx.txt(c, "09:00", 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "WORKDAY", w / 2f, h, sm(h, k), k.dim, Paint.Align.CENTER, k.mono);
        Gfx.txt(c, "17:00", w, h, sm(h, k), k.dim, Paint.Align.RIGHT, k.mono);
    }
}
