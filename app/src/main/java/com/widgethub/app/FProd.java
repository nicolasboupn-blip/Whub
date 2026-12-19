package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Notes, counters, trackers and little random toys. Most of these react to taps. */
final class FProd {
    private FProd() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "note": note(c, w, h, k); return true;
            case "sticky": sticky(c, w, h, k); return true;
            case "check": check(c, w, h, k); return true;
            case "counter": counter(c, w, h, k); return true;
            case "tally": tally(c, w, h, k); return true;
            case "habit": habit(c, w, h, k); return true;
            case "water": water(c, w, h, k); return true;
            case "dice": dice(c, w, h, k); return true;
            case "coin": coin(c, w, h, k); return true;
            case "eight": eight(c, w, h, k); return true;
            case "randnum": randnum(c, w, h, k); return true;
            case "decide": decide(c, w, h, k); return true;
            case "score": score(c, w, h, k); return true;
            case "mood": mood(c, w, h, k); return true;
            case "progress": progress(c, w, h, k); return true;
            default: return false;
        }
    }

    static void note(Canvas c, float w, float h, Cfg k) {
        c.drawRect(0, 0, k.dp(4f), h, Gfx.fill(k.acc));
        Gfx.wrap(c, k.text, k.dp(14f), 0, w, h, k.fg, k.tf, Paint.Align.LEFT, h * 0.5f);
    }

    static void sticky(Canvas c, float w, float h, Cfg k) {
        c.save();
        c.rotate(-3f, w / 2f, h / 2f);
        float m = k.dp(3f);
        float fold = Math.min(w, h) * 0.2f;
        Path p = new Path();
        p.moveTo(m, m);
        p.lineTo(w - m, m);
        p.lineTo(w - m, h - m - fold);
        p.lineTo(w - m - fold, h - m);
        p.lineTo(m, h - m);
        p.close();
        c.drawPath(p, Gfx.fill(k.acc));
        Path f = new Path();
        f.moveTo(w - m, h - m - fold);
        f.lineTo(w - m - fold, h - m);
        f.lineTo(w - m - fold, h - m - fold);
        f.close();
        c.drawPath(f, Gfx.fill(Gfx.mix(k.acc, 0xFF000000, 0.3f)));
        Gfx.wrap(c, k.text, m + k.dp(8f), m + k.dp(8f), w - m - k.dp(8f), h - m - k.dp(8f), k.onAcc, k.tf, Paint.Align.LEFT, h * 0.4f);
        c.restore();
    }

    static void check(Canvas c, float w, float h, Cfg k) {
        String[] lines = Gfx.lines(k.text, 6);
        if (lines.length == 0) return;
        float rh = h / Math.max(lines.length, 3);
        float box = rh * 0.56f;
        for (int i = 0; i < lines.length; i++) {
            float y = i * rh;
            boolean done = (k.n & (1 << i)) != 0;
            float bx = 0, by = y + (rh - box) / 2f;
            if (done) {
                c.drawRect(bx, by, bx + box, by + box, Gfx.fill(k.acc));
                Paint ck = Gfx.line(k.onAcc, Math.max(1.5f, box * 0.14f));
                c.drawLine(bx + box * 0.22f, by + box * 0.52f, bx + box * 0.42f, by + box * 0.74f, ck);
                c.drawLine(bx + box * 0.42f, by + box * 0.74f, bx + box * 0.8f, by + box * 0.26f, ck);
            } else {
                c.drawRect(bx + k.dp(1f), by + k.dp(1f), bx + box - k.dp(1f), by + box - k.dp(1f), Gfx.line(k.fg, k.dp(2f)));
            }
            float tx = box + k.dp(10f);
            Gfx.fit(c, lines[i].toUpperCase(), null, tx, y + rh * 0.16f, w, y + rh * 0.84f, done ? k.dim : k.fg, k.tf, Paint.Align.LEFT, 0f);
            if (done) {
                c.drawLine(tx, y + rh / 2f, Math.min(w, tx + (w - tx) * 0.6f), y + rh / 2f, Gfx.line(k.dim, Math.max(1f, k.dp(1.5f))));
            }
        }
    }

    static void counter(Canvas c, float w, float h, Cfg k) {
        float s = Math.min(w * 0.1f, h * 0.2f);
        float t = Math.max(1.5f, k.dp(2.5f));
        Paint p = Gfx.fill(k.dim);
        c.drawRect(0, h / 2f - t / 2f, s, h / 2f + t / 2f, p);
        c.drawRect(w - s, h / 2f - t / 2f, w, h / 2f + t / 2f, p);
        c.drawRect(w - s / 2f - t / 2f, h / 2f - s / 2f, w - s / 2f + t / 2f, h / 2f + s / 2f, p);
        Gfx.fit(c, String.valueOf(k.n), "000", w * 0.2f, h * 0.14f, w * 0.8f, h * 0.86f, k.n < 0 ? k.dim : k.fg, k.tf, Paint.Align.CENTER, 0f);
        if (k.labels) Gfx.lab(c, k, "COUNT", w / 2f, h, Paint.Align.CENTER);
    }

    static void tally(Canvas c, float w, float h, Cfg k) {
        int n = Math.max(0, k.n);
        int groups = n / 5, rem = n % 5;
        int total = groups + (rem > 0 ? 1 : 0);
        int shown = Math.min(total, 10);
        int first = total - shown;
        float areaW = w * 0.70f;
        float gw = areaW / 5f, gh = h / 2f;
        for (int i = 0; i < shown; i++) {
            int gi = first + i;
            int marks = gi < groups ? 5 : rem;
            int col = i % 5, row = i / 5;
            float gx = col * gw, gy = row * gh;
            float x0 = gx + gw * 0.12f, span = gw * 0.62f;
            int cnt = Math.min(marks, 4);
            for (int j = 0; j < cnt; j++) {
                float x = x0 + span * j / 3f;
                c.drawLine(x, gy + gh * 0.16f, x, gy + gh * 0.84f, Gfx.line(k.fg, k.dp(2.4f)));
            }
            if (marks == 5) c.drawLine(x0 - gw * 0.06f, gy + gh * 0.76f, x0 + span + gw * 0.06f, gy + gh * 0.24f, Gfx.line(k.acc, k.dp(2.4f)));
        }
        Gfx.fit(c, String.valueOf(n), "000", w * 0.74f, 0, w, h, k.acc, k.tf, Paint.Align.RIGHT, 0f);
    }

    static void habit(Canvas c, float w, float h, Cfg k) {
        long today = Logic.today();
        int streak = Logic.streak(k.sdata, today);
        Gfx.fit(c, "STREAK " + streak, "STREAK 00", 0, 0, w * 0.55f, h * 0.3f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        boolean doneToday = Logic.hasDay(k.sdata, today);
        Gfx.txt(c, doneToday ? "DONE TODAY" : "TAP TO MARK", w, h * 0.22f, Math.min(h * 0.14f, k.dp(11f)), doneToday ? k.acc : k.dim, Paint.Align.RIGHT, k.mono);
        float top = h * 0.38f;
        float cell = Math.min(w / 14f, (h - top) / 2f);
        float x0 = (w - cell * 14f) / 2f;
        for (int i = 0; i < 28; i++) {
            long day = today - 27 + i;
            int col = i % 14, row = i / 14;
            float x = x0 + col * cell, y = top + row * cell;
            float sq = cell * 0.78f;
            boolean done = Logic.hasDay(k.sdata, day);
            if (done) c.drawRect(x, y, x + sq, y + sq, Gfx.fill(k.acc));
            else c.drawRect(x + k.dp(0.5f), y + k.dp(0.5f), x + sq - k.dp(0.5f), y + sq - k.dp(0.5f), Gfx.line(Gfx.alpha(k.dim, 140), Math.max(1f, k.dp(1f))));
            if (day == today) c.drawRect(x - k.dp(1.5f), y - k.dp(1.5f), x + sq + k.dp(1.5f), y + sq + k.dp(1.5f), Gfx.line(k.fg, k.dp(1.5f)));
        }
    }

    static void water(Canvas c, float w, float h, Cfg k) {
        String t = String.valueOf(Logic.today());
        int v = t.equals(k.sdata) ? k.n : 0;
        float f = Math.min(1f, v / 8f);
        float gh = h * 0.94f, gwT = Math.min(w * 0.52f, h * 0.7f), gwB = gwT * 0.72f;
        float cx = w / 2f, top = h * 0.03f, bot = top + gh;
        float lw = k.dp(3f);
        // water
        float lvl = bot - (bot - top - lw) * f;
        float wl = gwB + (gwT - gwB) * ((bot - lvl) / (bot - top));
        Path wp = new Path();
        wp.moveTo(cx - wl / 2f, lvl);
        wp.lineTo(cx + wl / 2f, lvl);
        wp.lineTo(cx + gwB / 2f, bot - lw);
        wp.lineTo(cx - gwB / 2f, bot - lw);
        wp.close();
        if (f > 0f) c.drawPath(wp, Gfx.fill(k.acc));
        Path gp = new Path();
        gp.moveTo(cx - gwT / 2f, top);
        gp.lineTo(cx - gwB / 2f, bot);
        gp.lineTo(cx + gwB / 2f, bot);
        gp.lineTo(cx + gwT / 2f, top);
        c.drawPath(gp, Gfx.line(k.fg, lw));
        Gfx.fit(c, v + "/8", "00/8", 0, h * 0.2f, cx - gwT / 2f - k.dp(6f), h * 0.6f, k.fg, k.tf, Paint.Align.RIGHT, 0f);
        Gfx.txt(c, "GLASSES", cx - gwT / 2f - k.dp(6f), h * 0.82f, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void dice(Canvas c, float w, float h, Cfg k) {
        float s = Math.min(w, h) * 0.96f;
        float x = (w - s) / 2f, y = (h - s) / 2f;
        Gfx.rrect(c, x, y, x + s, y + s, s * 0.14f, Gfx.fill(k.fg));
        if (k.n < 1 || k.n > 6) {
            Gfx.fit(c, "TAP", null, x + s * 0.15f, y + s * 0.3f, x + s * 0.85f, y + s * 0.7f, k.bg, k.tf, Paint.Align.CENTER, 0f);
            return;
        }
        int[][] pat = {{4}, {0, 8}, {0, 4, 8}, {0, 2, 6, 8}, {0, 2, 4, 6, 8}, {0, 2, 3, 5, 6, 8}};
        for (int idx : pat[k.n - 1]) {
            int col = idx % 3, row = idx / 3;
            float px = x + s * (0.25f + col * 0.25f), py = y + s * (0.25f + row * 0.25f);
            c.drawCircle(px, py, s * 0.075f, Gfx.fill(k.n == 1 ? k.acc : k.bg));
        }
    }

    static void coin(Canvas c, float w, float h, Cfg k) {
        float r = Math.min(w, h * 0.84f) / 2f * 0.96f;
        float cx = w / 2f, cy = r + k.dp(1f);
        c.drawCircle(cx, cy, r, Gfx.fill(k.acc));
        c.drawCircle(cx, cy, r * 0.82f, Gfx.line(k.onAcc, Math.max(1.5f, k.dp(2f))));
        String s = k.n == 1 ? "H" : (k.n == 2 ? "T" : "?");
        Gfx.fit(c, s, "H", cx - r * 0.4f, cy - r * 0.45f, cx + r * 0.4f, cy + r * 0.45f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, k.n == 1 ? "HEADS" : (k.n == 2 ? "TAILS" : "TAP TO FLIP"), cx, h, Math.min(h * 0.13f, k.dp(11f)), k.fg, Paint.Align.CENTER, k.mono);
    }

    static void eight(Canvas c, float w, float h, Cfg k) {
        float r = Math.min(w, h) / 2f * 0.97f;
        float cx = w / 2f, cy = h / 2f;
        c.drawCircle(cx, cy, r, Gfx.fill(0xFF0A0A0A));
        c.drawCircle(cx, cy, r, Gfx.line(k.fg, Math.max(1.5f, k.dp(2f))));
        float wr = r * 0.58f;
        c.drawCircle(cx, cy, wr, Gfx.fill(k.fg));
        if (k.n >= 1 && k.n <= Data.EIGHT.length) {
            Gfx.wrap(c, Data.EIGHT[k.n - 1], cx - wr * 0.78f, cy - wr * 0.5f, cx + wr * 0.78f, cy + wr * 0.5f, 0xFF0A0A0A, k.tf, Paint.Align.CENTER, wr * 0.5f);
        } else {
            Gfx.fit(c, "8", "8", cx - wr * 0.4f, cy - wr * 0.55f, cx + wr * 0.4f, cy + wr * 0.55f, 0xFF0A0A0A, k.tf, Paint.Align.CENTER, 0f);
        }
    }

    static void randnum(Canvas c, float w, float h, Cfg k) {
        if (k.labels) Gfx.lab(c, k, "RANDOM 1-100", 0, h * 0.1f, Paint.Align.LEFT);
        Gfx.fit(c, k.n > 0 ? String.valueOf(k.n) : "--", "000", 0, h * 0.18f, w, h * 0.86f, k.n > 0 ? k.fg : k.dim, k.mono, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.93f, w * 0.3f, h * 0.93f + k.dp(3f), Gfx.fill(k.acc));
    }

    static void decide(Canvas c, float w, float h, Cfg k) {
        String[] o = Gfx.lines(k.text, 8);
        String pick = (k.n >= 1 && k.n <= o.length) ? o[k.n - 1].toUpperCase() : "TAP";
        if (k.labels) Gfx.lab(c, k, "DECIDE  (" + o.length + " OPTIONS)", 0, h * 0.1f, Paint.Align.LEFT);
        Gfx.fit(c, pick, null, 0, h * 0.2f, w, h * 0.88f, k.n > 0 ? k.fg : k.dim, k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.94f, w * 0.3f, h * 0.94f + k.dp(3f), Gfx.fill(k.acc));
    }

    static void score(Canvas c, float w, float h, Cfg k) {
        int[] ab = Logic.score(k.sdata);
        float gap = k.dp(10f);
        float mid = w / 2f;
        boolean aLead = ab[0] > ab[1], bLead = ab[1] > ab[0];
        Gfx.fit(c, String.valueOf(ab[0]), "00", 0, h * 0.16f, mid - gap, h, aLead ? k.acc : k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, String.valueOf(ab[1]), "00", mid + gap, h * 0.16f, w, h, bLead ? k.acc : k.fg, k.tf, Paint.Align.CENTER, 0f);
        c.drawRect(mid - k.dp(1f), 0, mid + k.dp(1f), h, Gfx.fill(Gfx.alpha(k.dim, 140)));
        Gfx.txt(c, "A", 0, h * 0.12f, h * 0.14f, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "B", w, h * 0.12f, h * 0.14f, k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void mood(Canvas c, float w, float h, Cfg k) {
        int n = Math.max(0, Math.min(4, k.n));
        float r = Math.min(w, h * 0.8f) / 2f * 0.95f;
        float cx = w / 2f, cy = r + k.dp(1f);
        int col = n >= 3 ? k.acc : k.fg;
        c.drawCircle(cx, cy, r, Gfx.line(col, k.dp(3.5f)));
        c.drawCircle(cx - r * 0.36f, cy - r * 0.2f, r * 0.09f, Gfx.fill(col));
        c.drawCircle(cx + r * 0.36f, cy - r * 0.2f, r * 0.09f, Gfx.fill(col));
        float my = cy + r * 0.38f;
        float curve = (n - 2) * r * 0.32f;
        Path m = new Path();
        m.moveTo(cx - r * 0.42f, my);
        m.quadTo(cx, my + curve * 2f, cx + r * 0.42f, my);
        c.drawPath(m, Gfx.line(col, k.dp(3.5f)));
        Gfx.txt(c, Data.MOODS[n], cx, h, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void progress(Canvas c, float w, float h, Cfg k) {
        String[] l = Gfx.lines(k.text, 1);
        String label = l.length > 0 ? l[0].toUpperCase() : "PROGRESS";
        Gfx.fit(c, label, null, 0, 0, w * 0.62f, h * 0.3f, k.dim, k.mono, Paint.Align.LEFT, 0f);
        Gfx.fit(c, k.n + "%", "100%", 0, h * 0.26f, w * 0.5f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, 0, h * 0.78f, w, h, 20, k.n / 100f, k.acc, Gfx.alpha(k.dim, 80), k.dp(2f));
    }
}
