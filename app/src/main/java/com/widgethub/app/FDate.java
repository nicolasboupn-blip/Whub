package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.Calendar;
import java.util.TimeZone;

/** Date and calendar faces. */
final class FDate {
    private FDate() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "datebig": dateBig(c, w, h, k); return true;
            case "monthgrid": monthgrid(c, w, h, k); return true;
            case "weekstrip": weekstrip(c, w, h, k); return true;
            case "doy": doy(c, w, h, k); return true;
            case "weeknum": weeknum(c, w, h, k); return true;
            case "daysleft": daysleft(c, w, h, k); return true;
            case "moon": moon(c, w, h, k); return true;
            case "weekday": weekday(c, w, h, k); return true;
            case "countdown": countdown(c, w, h, k, true); return true;
            case "since": countdown(c, w, h, k, false); return true;
            case "quarter": quarter(c, w, h, k); return true;
            case "stamp": stamp(c, w, h, k); return true;
            default: return false;
        }
    }

    static int dow(Cfg k) { return k.now.get(Calendar.DAY_OF_WEEK) - 1; }

    static void dateBig(Canvas c, float w, float h, Cfg k) {
        Gfx.fit(c, String.valueOf(k.now.get(Calendar.DAY_OF_MONTH)), "00", 0, 0, w, h * 0.70f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, Data.DAYS3[dow(k)], "WWW", 0, h * 0.76f, w * 0.48f, h, k.acc, k.mono, Paint.Align.LEFT, 0f);
        Gfx.fit(c, Data.MONTHS3[k.now.get(Calendar.MONTH)], "WWW", w * 0.52f, h * 0.76f, w, h, k.dim, k.mono, Paint.Align.RIGHT, 0f);
    }

    static void monthgrid(Canvas c, float w, float h, Cfg k) {
        Calendar first = (Calendar) k.now.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        int off = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        int days = k.now.getActualMaximum(Calendar.DAY_OF_MONTH);
        int today = k.now.get(Calendar.DAY_OF_MONTH);
        int rows = (off + days + 6) / 7;
        float head = h * 0.13f, wk = h * 0.09f;
        Gfx.fit(c, Data.MONTHS[k.now.get(Calendar.MONTH)] + " " + k.now.get(Calendar.YEAR), null, 0, 0, w, head * 0.9f, k.fg, k.mono, Paint.Align.LEFT, 0f);
        float cw = w / 7f, ch = (h - head - wk) / rows;
        String ini = "MTWTFSS";
        for (int i = 0; i < 7; i++) {
            Gfx.txt(c, String.valueOf(ini.charAt(i)), cw * (i + 0.5f), head + wk * 0.8f, wk * 0.85f, k.dim, Paint.Align.CENTER, k.mono);
        }
        float ts = Math.min(cw, ch) * 0.5f;
        for (int d = 1; d <= days; d++) {
            int pos = off + d - 1;
            int col = pos % 7, row = pos / 7;
            float x = col * cw, y = head + wk + row * ch;
            boolean now = d == today;
            if (now) c.drawRect(x + cw * 0.1f, y + ch * 0.08f, x + cw * 0.9f, y + ch * 0.92f, Gfx.fill(k.acc));
            int tc = now ? k.onAcc : (col >= 5 ? k.dim : k.fg);
            Gfx.txt(c, String.valueOf(d), x + cw / 2f, y + ch / 2f + ts * 0.36f, ts, tc, Paint.Align.CENTER, k.mono);
        }
    }

    static void weekstrip(Canvas c, float w, float h, Cfg k) {
        int off = (k.now.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        Calendar d = (Calendar) k.now.clone();
        d.add(Calendar.DAY_OF_MONTH, -off);
        float gap = k.dp(4f);
        float cw = (w - 6 * gap) / 7f;
        String ini = "MTWTFSS";
        for (int i = 0; i < 7; i++) {
            float l = i * (cw + gap), r = l + cw;
            boolean now = i == off;
            if (now) c.drawRect(l, 0, r, h, Gfx.fill(k.acc));
            else c.drawRect(l, 0, r, h, Gfx.line(Gfx.alpha(k.dim, 110), Math.max(1f, k.dp(1f))));
            Gfx.txt(c, String.valueOf(ini.charAt(i)), (l + r) / 2f, h * 0.28f, h * 0.2f, now ? k.onAcc : k.dim, Paint.Align.CENTER, k.mono);
            Gfx.fit(c, String.valueOf(d.get(Calendar.DAY_OF_MONTH)), "00", l + cw * 0.08f, h * 0.38f, r - cw * 0.08f, h * 0.9f,
                now ? k.onAcc : k.fg, k.tf, Paint.Align.CENTER, 0f);
            d.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    static void doy(Canvas c, float w, float h, Cfg k) {
        int d = k.now.get(Calendar.DAY_OF_YEAR), total = k.now.getActualMaximum(Calendar.DAY_OF_YEAR);
        if (k.labels) Gfx.lab(c, k, "DAY OF YEAR", 0, h * 0.1f, Paint.Align.LEFT);
        Gfx.fit(c, String.valueOf(d), "000", 0, h * 0.16f, w * 0.6f, h * 0.68f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, "/" + total, "/000", w * 0.62f, h * 0.36f, w, h * 0.68f, k.dim, k.mono, Paint.Align.RIGHT, 0f);
        Gfx.seg(c, 0, h * 0.78f, w, h, 52, d / (float) total, k.acc, Gfx.alpha(k.dim, 80), k.dp(1.2f));
    }

    static void weeknum(Canvas c, float w, float h, Cfg k) {
        Calendar cal = (Calendar) k.now.clone();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.setMinimalDaysInFirstWeek(4);
        int wk = cal.get(Calendar.WEEK_OF_YEAR);
        Gfx.txt(c, "WEEK", 0, h * 0.18f, h * 0.18f, k.acc, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, Gfx.two(wk), "00", 0, h * 0.24f, w, h, k.fg, k.tf, Paint.Align.LEFT, 0f);
    }

    static void daysleft(Canvas c, float w, float h, Cfg k) {
        int total = k.now.getActualMaximum(Calendar.DAY_OF_YEAR);
        int left = total - k.now.get(Calendar.DAY_OF_YEAR);
        Gfx.fit(c, String.valueOf(left), "000", 0, 0, w, h * 0.72f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.78f, w * 0.35f, h * 0.78f + k.dp(3f), Gfx.fill(k.acc));
        Gfx.txt(c, "DAYS LEFT IN " + k.now.get(Calendar.YEAR), 0, h, Math.min(h * 0.13f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void moon(Canvas c, float w, float h, Cfg k) {
        double days = (k.now.getTimeInMillis() - 947182440000L) / 86400000.0;
        double syn = 29.530588853;
        double p = (days % syn) / syn;
        if (p < 0) p += 1.0;
        float r = Math.min(w, h * 0.78f) / 2f * 0.96f;
        float cx = w / 2f, cy = r + k.dp(1f);
        RectF disc = new RectF(cx - r, cy - r, cx + r, cy + r);
        int lit = k.fg, dark = Gfx.mix(k.bg, k.fg, 0.16f);
        c.drawCircle(cx, cy, r, Gfx.fill(dark));
        float rx = (float) (r * Math.abs(Math.cos(2 * Math.PI * p)));
        RectF ell = new RectF(cx - rx, cy - r, cx + rx, cy + r);
        if (p < 0.5) {
            c.drawArc(disc, -90, 180, true, Gfx.fill(lit));
            if (p < 0.25) c.drawArc(ell, -90, 180, true, Gfx.fill(dark));
            else c.drawArc(ell, 90, 180, true, Gfx.fill(lit));
        } else {
            c.drawArc(disc, 90, 180, true, Gfx.fill(lit));
            if (p > 0.75) c.drawArc(ell, 90, 180, true, Gfx.fill(dark));
            else c.drawArc(ell, -90, 180, true, Gfx.fill(lit));
        }
        c.drawCircle(cx, cy, r, Gfx.line(k.fg, Math.max(1f, k.dp(1.2f))));
        String[] names = {"NEW MOON", "WAXING CRESCENT", "FIRST QUARTER", "WAXING GIBBOUS", "FULL MOON",
            "WANING GIBBOUS", "LAST QUARTER", "WANING CRESCENT"};
        int idx = (int) Math.floor(p * 8 + 0.5) % 8;
        int ill = (int) Math.round((1 - Math.cos(2 * Math.PI * p)) / 2 * 100);
        Gfx.txt(c, names[idx] + "  " + ill + "%", cx, h, Math.min(h * 0.12f, k.dp(10f)), k.acc, Paint.Align.CENTER, k.mono);
    }

    static void weekday(Canvas c, float w, float h, Cfg k) {
        Gfx.fit(c, Data.DAYS[dow(k)], null, 0, 0, w, h * 0.74f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.8f, w * 0.3f, h * 0.8f + k.dp(3f), Gfx.fill(k.acc));
        String d = k.now.get(Calendar.DAY_OF_MONTH) + " " + Data.MONTHS3[k.now.get(Calendar.MONTH)] + " " + k.now.get(Calendar.YEAR);
        Gfx.txt(c, d, w, h, Math.min(h * 0.17f, k.dp(13f)), k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void countdown(Canvas c, float w, float h, Cfg k, boolean until) {
        String title = k.text == null || k.text.trim().length() == 0 ? (until ? "COUNTDOWN" : "SINCE") : k.text.trim().split("\n")[0].toUpperCase();
        if (k.date <= 0) {
            Gfx.fit(c, "SET DATE", null, 0, h * 0.2f, w, h * 0.7f, k.dim, k.tf, Paint.Align.LEFT, 0f);
            Gfx.txt(c, "EDIT WIDGET", 0, h, Math.min(h * 0.14f, k.dp(11f)), k.acc, Paint.Align.LEFT, k.mono);
            return;
        }
        long off = TimeZone.getDefault().getOffset(k.date);
        long target = (k.date + off) / 86400000L;
        long diff = until ? target - Logic.today() : Logic.today() - target;
        long abs = Math.abs(diff);
        Gfx.txt(c, title, 0, h * 0.16f, Math.min(h * 0.16f, k.dp(13f)), k.fg, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, String.valueOf(abs), "000", 0, h * 0.24f, w * 0.78f, h * 0.9f, diff < 0 ? k.dim : k.fg, k.tf, Paint.Align.LEFT, 0f);
        String unit = abs == 1 ? "DAY" : "DAYS";
        String tail = diff < 0 ? (until ? "AGO" : "TO GO") : (until ? "LEFT" : "AGO");
        Gfx.txt(c, unit, w, h * 0.66f, Math.min(h * 0.17f, k.dp(13f)), k.acc, Paint.Align.RIGHT, k.mono);
        Gfx.txt(c, tail, w, h * 0.66f + Math.min(h * 0.19f, k.dp(14f)), Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void quarter(Canvas c, float w, float h, Cfg k) {
        int mo = k.now.get(Calendar.MONTH);
        int q = mo / 3 + 1;
        int dim = k.now.getActualMaximum(Calendar.DAY_OF_MONTH);
        float f = ((mo % 3) + (k.now.get(Calendar.DAY_OF_MONTH) - 1f) / dim) / 3f;
        Gfx.fit(c, "Q" + q, "Q0", 0, 0, w, h * 0.66f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, 0, h * 0.74f, w, h * 0.88f, 13, f, k.acc, Gfx.alpha(k.dim, 80), k.dp(2f));
        Gfx.txt(c, Math.round(f * 100) + "% DONE", 0, h, Math.min(h * 0.11f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void stamp(Canvas c, float w, float h, Cfg k) {
        c.save();
        c.rotate(-5f, w / 2f, h / 2f);
        float m = k.dp(4f);
        Gfx.rrect(c, m, m, w - m, h - m, k.dp(6f), Gfx.line(k.acc, k.dp(3f)));
        Gfx.rrect(c, m + k.dp(6f), m + k.dp(6f), w - m - k.dp(6f), h - m - k.dp(6f), k.dp(3f), Gfx.line(k.acc, Math.max(1f, k.dp(1.2f))));
        String big = Data.MONTHS3[k.now.get(Calendar.MONTH)] + " " + Gfx.two(k.now.get(Calendar.DAY_OF_MONTH));
        Gfx.fit(c, big, null, w * 0.12f, h * 0.2f, w * 0.88f, h * 0.68f, k.acc, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, Data.DAYS3[dow(k)] + "  " + k.now.get(Calendar.YEAR), null, w * 0.25f, h * 0.7f, w * 0.75f, h * 0.84f, k.acc, k.mono, Paint.Align.CENTER, 0f);
        c.restore();
    }
}
