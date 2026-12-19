package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import java.util.Calendar;

/** Text based faces: quotes, phrases, facts, terminal, posters. */
final class FInfo {
    private FInfo() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "quote": quote(c, w, h, k); return true;
            case "latin": latin(c, w, h, k); return true;
            case "fact": fact(c, w, h, k); return true;
            case "dayword": dayword(c, w, h, k); return true;
            case "term": term(c, w, h, k); return true;
            case "greeting": greeting(c, w, h, k); return true;
            case "bigtext": bigtext(c, w, h, k); return true;
            case "hazard": hazard(c, w, h, k); return true;
            case "stack3": stack3(c, w, h, k); return true;
            default: return false;
        }
    }

    static int dayIndex(Cfg k, int len) {
        int d = k.now.get(Calendar.DAY_OF_YEAR) + k.now.get(Calendar.YEAR) * 7;
        return Math.abs(d) % len;
    }

    static void quote(Canvas c, float w, float h, Cfg k) {
        c.drawRect(0, 0, k.dp(4f), h, Gfx.fill(k.acc));
        float x = k.dp(14f);
        if (k.labels) Gfx.lab(c, k, "TODAY", x, h * 0.1f, Paint.Align.LEFT);
        Gfx.wrap(c, Data.QUOTES[dayIndex(k, Data.QUOTES.length)], x, h * 0.18f, w, h, k.fg, k.tf, Paint.Align.LEFT, h * 0.5f);
    }

    static void latin(Canvas c, float w, float h, Cfg k) {
        String[] p = Data.LATIN[dayIndex(k, Data.LATIN.length)];
        Gfx.wrap(c, p[0], 0, 0, w, h * 0.66f, k.fg, k.tf, Paint.Align.LEFT, h * 0.5f);
        c.drawRect(0, h * 0.72f, w * 0.2f, h * 0.72f + k.dp(3f), Gfx.fill(k.acc));
        Gfx.fit(c, p[1].toUpperCase(), null, 0, h * 0.78f, w, h, k.dim, k.mono, Paint.Align.LEFT, 0f);
    }

    static void fact(Canvas c, float w, float h, Cfg k) {
        if (k.labels) Gfx.lab(c, k, "FACT", 0, h * 0.1f, Paint.Align.LEFT);
        Gfx.wrap(c, Data.FACTS[dayIndex(k, Data.FACTS.length)], 0, h * 0.17f, w, h, k.fg, k.tf, Paint.Align.LEFT, h * 0.4f);
    }

    static void dayword(Canvas c, float w, float h, Cfg k) {
        String s = Data.WORDS[dayIndex(k, Data.WORDS.length)];
        Gfx.fit(c, s, null, 0, h * 0.1f, w, h * 0.78f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.86f, w * 0.4f, h * 0.86f + k.dp(4f), Gfx.fill(k.acc));
    }

    static void term(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        long s = Dev.uptimeMs() / 1000L;
        String date = k.now.get(Calendar.YEAR) + "-" + Gfx.two(k.now.get(Calendar.MONTH) + 1) + "-" + Gfx.two(k.now.get(Calendar.DAY_OF_MONTH))
            + " " + Data.DAYS3[k.now.get(Calendar.DAY_OF_WEEK) - 1];
        String[] lines = {
            "> HUB@PHONE",
            "DATE  " + date,
            "TIME  " + Gfx.two(k.now.get(Calendar.HOUR_OF_DAY)) + ":" + Gfx.two(k.now.get(Calendar.MINUTE)),
            "BATT  " + b[0] + "%" + (b[2] == 1 ? " CHG" : ""),
            "UP    " + (s / 86400) + "D " + Gfx.two((int) ((s % 86400) / 3600)) + "H",
            "> _",
        };
        float rh = h / lines.length;
        float sz = Math.min(rh * 0.8f, k.dp(13f));
        for (int i = 0; i < lines.length; i++) {
            int col = (i == 0 || i == lines.length - 1) ? k.acc : k.fg;
            Gfx.txt(c, lines[i], 0, i * rh + rh * 0.78f, sz, col, Paint.Align.LEFT, k.mono);
        }
        float cw = sz * 0.6f;
        float cy = (lines.length - 1) * rh;
        c.drawRect(cw * 2f, cy + rh * 0.12f, cw * 3f, cy + rh * 0.9f, Gfx.fill(k.acc));
    }

    static void greeting(Canvas c, float w, float h, Cfg k) {
        int hr = k.now.get(Calendar.HOUR_OF_DAY);
        String part = hr < 5 ? "NIGHT" : (hr < 12 ? "MORNING" : (hr < 18 ? "AFTERNOON" : (hr < 22 ? "EVENING" : "NIGHT")));
        Gfx.fit(c, "GOOD", null, 0, 0, w * 0.4f, h * 0.3f, k.acc, k.mono, Paint.Align.LEFT, 0f);
        Gfx.fit(c, part, null, 0, h * 0.32f, w, h, k.fg, k.tf, Paint.Align.LEFT, 0f);
    }

    static void bigtext(Canvas c, float w, float h, Cfg k) {
        String[] l = Gfx.lines(k.text, 4);
        if (l.length == 0) return;
        float rh = h / l.length;
        for (int i = 0; i < l.length; i++) {
            Gfx.fit(c, l[i].toUpperCase(), null, 0, i * rh + rh * 0.04f, w, (i + 1) * rh - rh * 0.04f,
                i == l.length - 1 && l.length > 1 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        }
    }

    static void hazard(Canvas c, float w, float h, Cfg k) {
        c.save();
        c.clipRect(0, 0, w, h);
        Gfx.rect(c, 0, 0, w, h, Gfx.fill(k.bg));
        float sw = h * 0.7f;
        for (float x = -h; x < w + h; x += sw * 2f) {
            Path p = new Path();
            p.moveTo(x, h);
            p.lineTo(x + sw, h);
            p.lineTo(x + sw + h, 0);
            p.lineTo(x + h, 0);
            p.close();
            c.drawPath(p, Gfx.fill(k.acc));
        }
        c.restore();
        float l = w * 0.12f, r = w * 0.88f, t = h * 0.14f, b = h * 0.86f;
        Gfx.rect(c, l, t, r, b, Gfx.fill(k.bg));
        Gfx.rect(c, l, t, r, b, Gfx.line(k.fg, k.dp(2f)));
        String[] ln = Gfx.lines(k.text, 1);
        Gfx.fit(c, (ln.length > 0 ? ln[0] : "CAUTION").toUpperCase(), null, l + k.dp(8f), t + (b - t) * 0.14f, r - k.dp(8f), b - (b - t) * 0.14f, k.fg, k.tf, Paint.Align.CENTER, 0f);
    }

    static void stack3(Canvas c, float w, float h, Cfg k) {
        String[] l = Gfx.lines(k.text, 4);
        if (l.length == 0) return;
        float rh = h / l.length;
        for (int i = 0; i < l.length; i++) {
            int col = i % 2 == 0 ? k.fg : k.acc;
            c.drawRect(0, i * rh + rh * 0.1f, k.dp(5f), (i + 1) * rh - rh * 0.1f, Gfx.fill(col));
            Gfx.fit(c, l[i].toUpperCase(), null, k.dp(14f), i * rh + rh * 0.06f, w, (i + 1) * rh - rh * 0.06f, col, k.tf, Paint.Align.LEFT, 0f);
        }
    }
}
