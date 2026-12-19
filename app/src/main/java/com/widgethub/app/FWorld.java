package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;

/** World time, markets, and calculator widgets driven by the widget text. */
final class FWorld {
    private FWorld() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "w_tzlist": tzlist(c, w, h, k); return true;
            case "w_tzbig": tzbig(c, w, h, k); return true;
            case "w_tzdiff": tzdiff(c, w, h, k); return true;
            case "w_tzdual": tzdual(c, w, h, k); return true;
            case "w_markets": markets(c, w, h, k); return true;
            case "w_weekend": weekend(c, w, h, k); return true;
            case "w_daynight": daynight(c, w, h, k); return true;
            case "w_sunbar": sunbar(c, w, h, k); return true;
            case "c_tip": tip(c, w, h, k); return true;
            case "c_split": split(c, w, h, k); return true;
            case "c_c2f": c2f(c, w, h, k); return true;
            case "c_kmmi": conv(c, w, h, k, "KM", "MI", 0.621371, 1.609344); return true;
            case "c_kglb": conv(c, w, h, k, "KG", "LB", 2.204623, 0.453592); return true;
            case "c_bin": bin(c, w, h, k); return true;
            case "c_pct": pct(c, w, h, k); return true;
            case "c_rate": rate(c, w, h, k); return true;
            case "c_roman": roman(c, w, h, k); return true;
            case "c_age": age(c, w, h, k); return true;
            default: return false;
        }
    }

    // ---------- time zones ----------
    static Calendar at(Cfg k, String id) {
        TimeZone tz = TimeZone.getTimeZone(id.trim());
        Calendar x = Calendar.getInstance(tz);
        x.setTimeInMillis(k.now.getTimeInMillis());
        return x;
    }

    static boolean valid(String id) {
        TimeZone tz = TimeZone.getTimeZone(id.trim());
        return !(tz.getID().equals("GMT") && !id.trim().equalsIgnoreCase("GMT") && !id.trim().equalsIgnoreCase("UTC"));
    }

    static String city(String id) {
        String s = id.trim();
        int i = s.lastIndexOf('/');
        if (i >= 0) s = s.substring(i + 1);
        return s.replace('_', ' ').toUpperCase(Locale.US);
    }

    static String hm(Calendar x, boolean h24) {
        int hr = x.get(Calendar.HOUR_OF_DAY);
        if (!h24) { hr = hr % 12; if (hr == 0) hr = 12; return hr + ":" + Gfx.two(x.get(Calendar.MINUTE)); }
        return Gfx.two(hr) + ":" + Gfx.two(x.get(Calendar.MINUTE));
    }

    static String dayTag(Calendar there, Calendar here) {
        int d = there.get(Calendar.DAY_OF_YEAR) - here.get(Calendar.DAY_OF_YEAR);
        if (there.get(Calendar.YEAR) != here.get(Calendar.YEAR)) d = there.get(Calendar.YEAR) > here.get(Calendar.YEAR) ? 1 : -1;
        return d > 0 ? "+1D" : (d < 0 ? "-1D" : "");
    }

    static void tzlist(Canvas c, float w, float h, Cfg k) {
        String[] ln = Gfx.lines(k.text, 4);
        if (ln.length == 0) ln = new String[] {"Europe/Zurich"};
        Calendar here = k.now;
        float rh = h / ln.length;
        for (int i = 0; i < ln.length; i++) {
            float t = i * rh, b = t + rh;
            if (i > 0) c.drawRect(0, t, w, t + Math.max(1f, k.dp(0.8f)), Gfx.fill(Gfx.alpha(k.dim, 70)));
            boolean ok = valid(ln[i]);
            Gfx.fit(c, ok ? city(ln[i]) : "?", "WWWWWWWWWWWW", 0, t + rh * 0.2f, w * 0.5f, b - rh * 0.2f, i == 0 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
            if (ok) {
                Calendar x = at(k, ln[i]);
                Gfx.fit(c, hm(x, k.h24), "00:00", w * 0.62f, t + rh * 0.08f, w, b - rh * 0.08f, k.fg, k.tf, Paint.Align.RIGHT, 0f);
                String tag = dayTag(x, here);
                if (tag.length() > 0) Gfx.txt(c, tag, w * 0.58f, b - rh * 0.25f, Math.min(rh * 0.25f, k.dp(10f)), k.dim, Paint.Align.RIGHT, k.mono);
            }
        }
    }

    static void tzbig(Canvas c, float w, float h, Cfg k) {
        String id = k.text.trim().length() > 0 ? Gfx.lines(k.text, 1)[0] : "Asia/Tokyo";
        if (!valid(id)) { Gfx.fit(c, "BAD ZONE", null, 0, 0, w, h, k.dim, k.tf, Paint.Align.CENTER, 0f); return; }
        Calendar x = at(k, id);
        Gfx.txt(c, city(id), 0, h * 0.14f, Math.min(h * 0.16f, k.dp(13f)), k.acc, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, hm(x, k.h24), "00:00", 0, h * 0.2f, w, h * 0.8f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, Data.DAYS[x.get(Calendar.DAY_OF_WEEK) - 1] + " " + x.get(Calendar.DAY_OF_MONTH) + " " + Data.MONTHS[x.get(Calendar.MONTH)], w, h * 0.14f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.txt(c, id.trim().toUpperCase(Locale.US), 0, h, Math.min(h * 0.1f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void tzdiff(Canvas c, float w, float h, Cfg k) {
        String id = k.text.trim().length() > 0 ? Gfx.lines(k.text, 1)[0] : "America/New_York";
        if (!valid(id)) { Gfx.fit(c, "BAD ZONE", null, 0, 0, w, h, k.dim, k.tf, Paint.Align.CENTER, 0f); return; }
        long now = k.now.getTimeInMillis();
        int offThere = TimeZone.getTimeZone(id.trim()).getOffset(now), offHere = TimeZone.getDefault().getOffset(now);
        float d = (offThere - offHere) / 3600000f;
        String s = (d >= 0 ? "+" : "-") + (Math.abs(d) == Math.floor(Math.abs(d)) ? String.valueOf((int) Math.abs(d)) : String.format(Locale.US, "%.1f", Math.abs(d)));
        Gfx.fit(c, s + "H", "+00.0H", 0, h * 0.04f, w, h * 0.58f, d == 0 ? k.dim : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, city(id), 0, h * 0.78f, Math.min(h * 0.17f, k.dp(13f)), k.acc, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, hm(at(k, id), k.h24) + " THERE", 0, h, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void miniAnalog(Canvas c, float cx, float cy, float r, Calendar x, Cfg k, String name) {
        c.drawCircle(cx, cy, r, Gfx.line(k.fg, Math.max(1.5f, r * 0.04f)));
        for (int i = 0; i < 12; i++) {
            float a = i * 30f;
            c.drawLine(Gfx.px(cx, r * 0.82f, a), Gfx.py(cy, r * 0.82f, a), Gfx.px(cx, r * 0.94f, a), Gfx.py(cy, r * 0.94f, a), Gfx.line(k.dim, Math.max(1f, r * 0.03f)));
        }
        float hh = (x.get(Calendar.HOUR) + x.get(Calendar.MINUTE) / 60f) * 30f, mm = x.get(Calendar.MINUTE) * 6f;
        Gfx.hand(c, cx, cy, hh, r * 0.5f, 0, Math.max(3f, r * 0.09f), k.fg);
        Gfx.hand(c, cx, cy, mm, r * 0.78f, 0, Math.max(2f, r * 0.055f), k.acc);
        c.drawCircle(cx, cy, Math.max(2.5f, r * 0.06f), Gfx.fill(k.fg));
        Gfx.txt(c, name, cx, cy + r + k.dp(11f), Math.min(r * 0.2f, k.dp(10f)), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void tzdual(Canvas c, float w, float h, Cfg k) {
        String[] ln = Gfx.lines(k.text, 2);
        String a = ln.length > 0 ? ln[0] : "Europe/Zurich", b = ln.length > 1 ? ln[1] : "Asia/Tokyo";
        float r = Math.min(w / 4.4f, (h - k.dp(14f)) / 2f);
        miniAnalog(c, w * 0.25f, r + k.dp(1f), r, at(k, a), k, city(a));
        miniAnalog(c, w * 0.75f, r + k.dp(1f), r, at(k, b), k, city(b));
    }

    // ---------- markets ----------
    static void markets(Canvas c, float w, float h, Cfg k) {
        String[][] m = {{"SIX", "Europe/Zurich", "9:00", "17:20"}, {"LSE", "Europe/London", "8:00", "16:30"},
            {"NYSE", "America/New_York", "9:30", "16:00"}, {"TSE", "Asia/Tokyo", "9:00", "15:00"}};
        float rh = h / 4f;
        for (int i = 0; i < 4; i++) {
            Calendar x = at(k, m[i][1]);
            int mins = x.get(Calendar.HOUR_OF_DAY) * 60 + x.get(Calendar.MINUTE);
            String[] o = m[i][2].split(":"), cl = m[i][3].split(":");
            int open = Integer.parseInt(o[0]) * 60 + Integer.parseInt(o[1]), close = Integer.parseInt(cl[0]) * 60 + Integer.parseInt(cl[1]);
            int dow = x.get(Calendar.DAY_OF_WEEK);
            boolean wk = dow != Calendar.SATURDAY && dow != Calendar.SUNDAY;
            boolean isOpen = wk && mins >= open && mins < close;
            float t = i * rh, cy = t + rh / 2f;
            c.drawCircle(rh * 0.2f, cy, rh * 0.15f, Gfx.fill(isOpen ? k.acc : Gfx.alpha(k.dim, 110)));
            Gfx.fit(c, m[i][0], "WWWW", rh * 0.5f, t + rh * 0.18f, w * 0.34f, t + rh * 0.82f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.fit(c, isOpen ? "OPEN" : "CLOSED", "CLOSED", w * 0.38f, t + rh * 0.24f, w * 0.64f, t + rh * 0.76f, isOpen ? k.acc : k.dim, k.mono, Paint.Align.LEFT, 0f);
            Gfx.fit(c, hm(x, true), "00:00", w * 0.72f, t + rh * 0.12f, w, t + rh * 0.88f, k.fg, k.tf, Paint.Align.RIGHT, 0f);
        }
    }

    // ---------- weekend, day/night ----------
    static void weekend(Canvas c, float w, float h, Cfg k) {
        int dow = k.now.get(Calendar.DAY_OF_WEEK); // 1 Sun .. 7 Sat
        int idx = (dow + 5) % 7; // 0 Mon .. 6 Sun
        boolean we = idx >= 5;
        int left = we ? 0 : 5 - idx;
        Gfx.fit(c, we ? "GO" : String.valueOf(left), "00", 0, 0, w, h * 0.55f, we ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, we ? "ENJOY THE WEEKEND" : (left == 1 ? "DAY TO WEEKEND" : "DAYS TO WEEKEND"), 0, h * 0.7f, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
        float s = (w - 6 * k.dp(3f)) / 7f;
        for (int i = 0; i < 7; i++) {
            float x = i * (s + k.dp(3f));
            c.drawRect(x, h * 0.8f, x + s, h, Gfx.fill(i == idx ? k.acc : (i >= 5 ? Gfx.alpha(k.fg, 140) : Gfx.alpha(k.dim, 70))));
        }
    }

    static void daynight(Canvas c, float w, float h, Cfg k) {
        float hr = k.now.get(Calendar.HOUR_OF_DAY) + k.now.get(Calendar.MINUTE) / 60f;
        float cx = w / 2f, base = h * 0.82f, r = Math.min(w / 2f * 0.96f, base * 0.96f);
        RectF o = new RectF(cx - r, base - r, cx + r, base + r);
        c.drawArc(o, 180, 180, false, Gfx.line(Gfx.alpha(k.dim, 90), Math.max(2f, k.dp(2f))));
        c.drawRect(cx - r, base, cx + r, base + Math.max(1.5f, k.dp(1.5f)), Gfx.fill(k.dim));
        boolean day = hr >= 6f && hr < 18f;
        float f = day ? (hr - 6f) / 12f : ((hr >= 18f ? hr - 18f : hr + 6f) / 12f);
        float ang = 180f + 180f * f;
        float sx = cx + (float) Math.cos(Math.toRadians(ang)) * r, sy = base + (float) Math.sin(Math.toRadians(ang)) * r;
        c.drawArc(o, 180, 180f * f, false, Gfx.line(day ? k.acc : k.fg, Math.max(3f, k.dp(3f))));
        if (day) c.drawCircle(sx, sy, Math.max(6f, r * 0.1f), Gfx.fill(k.acc));
        else {
            c.drawCircle(sx, sy, Math.max(6f, r * 0.09f), Gfx.fill(k.fg));
            c.drawCircle(sx + r * 0.04f, sy - r * 0.02f, Math.max(5f, r * 0.08f), Gfx.fill(k.bg));
        }
        Gfx.txt(c, day ? "DAYTIME" : "NIGHT", cx, base - r * 0.25f, Math.min(r * 0.2f, k.dp(16f)), k.fg, Paint.Align.CENTER, k.tf);
        Gfx.txt(c, "06", cx - r, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
        Gfx.txt(c, "18", cx + r, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void sunbar(Canvas c, float w, float h, Cfg k) {
        float hr = k.now.get(Calendar.HOUR_OF_DAY) + k.now.get(Calendar.MINUTE) / 60f;
        float y0 = h * 0.2f, y1 = h * 0.62f;
        c.drawRect(0, y0, w, y1, Gfx.fill(Gfx.alpha(k.dim, 70)));
        c.drawRect(w * 6f / 24f, y0, w * 18f / 24f, y1, Gfx.fill(Gfx.alpha(k.acc, 200)));
        float x = w * hr / 24f;
        c.drawRect(x - k.dp(1.5f), 0, x + k.dp(1.5f), h * 0.74f, Gfx.fill(k.fg));
        for (int i = 0; i <= 24; i += 6) {
            Gfx.txt(c, Gfx.two(i % 24), w * i / 24f, h, Math.min(h * 0.22f, k.dp(9f)), k.dim, i == 0 ? Paint.Align.LEFT : (i == 24 ? Paint.Align.RIGHT : Paint.Align.CENTER), k.mono);
        }
    }

    // ---------- calculators ----------
    static double num(Cfg k, double def) {
        String[] ln = Gfx.lines(k.text, 1);
        if (ln.length == 0) return def;
        try { return Double.parseDouble(ln[0].split("\\s+")[0].replace(',', '.')); } catch (Exception e) { return Double.NaN; }
    }

    static String f(double v, int dec) {
        if (Double.isNaN(v) || Double.isInfinite(v)) return "ERR";
        return String.format(Locale.US, "%." + dec + "f", v);
    }

    static void tip(Canvas c, float w, float h, Cfg k) {
        double bill = num(k, 0);
        int pct = k.n == 0 ? 15 : k.n;
        double t = bill * pct / 100.0;
        Gfx.fit(c, f(bill + t, 2), "000.00", 0, 0, w * 0.8f, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "TOTAL", w, h * 0.3f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.txt(c, "BILL " + f(bill, 2) + "   TIP " + f(t, 2), 0, h * 0.74f, Math.min(h * 0.15f, k.dp(12f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "- " + pct + "% +", w / 2f, h, Math.min(h * 0.17f, k.dp(14f)), k.acc, Paint.Align.CENTER, k.mono);
    }

    static void split(Canvas c, float w, float h, Cfg k) {
        double amt = num(k, 0);
        int p = k.n == 0 ? 2 : k.n;
        Gfx.fit(c, f(amt / p, 2), "000.00", 0, 0, w * 0.8f, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "EACH", w, h * 0.3f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.txt(c, f(amt, 2) + " / " + p, 0, h * 0.74f, Math.min(h * 0.15f, k.dp(12f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "- " + p + " PEOPLE +", w / 2f, h, Math.min(h * 0.17f, k.dp(14f)), k.acc, Paint.Align.CENTER, k.mono);
    }

    static void rows(Canvas c, float w, float h, Cfg k, String[] left, String[] right, boolean[] hot) {
        float rh = h / left.length;
        for (int i = 0; i < left.length; i++) {
            float t = i * rh;
            if (i > 0) c.drawRect(0, t, w, t + Math.max(1f, k.dp(0.8f)), Gfx.fill(Gfx.alpha(k.dim, 70)));
            Gfx.fit(c, left[i], "WWWWWWWW", 0, t + rh * 0.22f, w * 0.34f, t + rh * 0.78f, k.dim, k.mono, Paint.Align.LEFT, 0f);
            Gfx.fit(c, right[i], "00000000.00", w * 0.38f, t + rh * 0.1f, w, t + rh * 0.9f, hot != null && hot[i] ? k.acc : k.fg, k.tf, Paint.Align.RIGHT, 0f);
        }
    }

    static void c2f(Canvas c, float w, float h, Cfg k) {
        double v = num(k, 21);
        rows(c, w, h, k, new String[] {f(v, 1) + " C", f(v, 1) + " F"}, new String[] {f(v * 9 / 5 + 32, 1) + " F", f((v - 32) * 5 / 9, 1) + " C"}, new boolean[] {true, false});
    }

    static void conv(Canvas c, float w, float h, Cfg k, String a, String b, double ab, double ba) {
        double v = num(k, 10);
        rows(c, w, h, k, new String[] {f(v, 1) + " " + a, f(v, 1) + " " + b}, new String[] {f(v * ab, 2) + " " + b, f(v * ba, 2) + " " + a}, new boolean[] {true, false});
    }

    static void bin(Canvas c, float w, float h, Cfg k) {
        double d = num(k, 42);
        long v = Double.isNaN(d) ? 0 : (long) Math.abs(d);
        rows(c, w, h, k, new String[] {"DEC", "BIN", "HEX", "OCT"}, new String[] {String.valueOf(v), Long.toBinaryString(v), "0x" + Long.toHexString(v).toUpperCase(Locale.US), Long.toOctalString(v)}, new boolean[] {true, false, false, false});
    }

    static void pct(Canvas c, float w, float h, Cfg k) {
        String[] ln = Gfx.lines(k.text, 1);
        double a = 25, b = 200;
        try {
            String[] p = ln.length > 0 ? ln[0].split("\\s+") : new String[0];
            if (p.length >= 2) { a = Double.parseDouble(p[0].replace(',', '.')); b = Double.parseDouble(p[1].replace(',', '.')); }
        } catch (Exception e) { a = Double.NaN; }
        double r = b == 0 ? Double.NaN : a / b * 100.0;
        Gfx.fit(c, f(r, 1) + "%", "000.0%", 0, 0, w, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, 0, h * 0.7f, w, h * 0.82f, 20, (float) Math.max(0, Math.min(1, r / 100.0)), k.acc, Gfx.alpha(k.dim, 70), k.dp(2f));
        Gfx.lab(c, k, f(a, 2) + " IS " + f(r, 1) + "% OF " + f(b, 2), 0, h, Paint.Align.LEFT);
    }

    static void rate(Canvas c, float w, float h, Cfg k) {
        double v = num(k, 45);
        rows(c, w, h, k, new String[] {"HOUR", "DAY 8H", "WEEK", "MONTH", "YEAR"}, new String[] {f(v, 2), f(v * 8, 0), f(v * 40, 0), f(v * 173.3, 0), f(v * 2080, 0)}, new boolean[] {true, false, false, false, false});
    }

    static String roman(int n) {
        int[] v = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] s = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < v.length; i++) while (n >= v[i]) { sb.append(s[i]); n -= v[i]; }
        return sb.toString();
    }

    static void roman(Canvas c, float w, float h, Cfg k) {
        double d = num(k, 2026);
        int n = Double.isNaN(d) ? 0 : (int) d;
        if (n < 1 || n > 3999) { Gfx.fit(c, "1 - 3999", null, 0, 0, w, h * 0.8f, k.dim, k.tf, Paint.Align.LEFT, 0f); return; }
        Gfx.fit(c, roman(n), "MMMDCCC", 0, h * 0.05f, w, h * 0.75f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.lab(c, k, n + " IN ROMAN NUMERALS", 0, h, Paint.Align.LEFT);
    }

    static void age(Canvas c, float w, float h, Cfg k) {
        long born = k.date;
        long now = k.now.getTimeInMillis();
        long days = Math.max(0, (now - born) / 86400000L);
        Calendar b = Calendar.getInstance();
        b.setTimeInMillis(born);
        int years = k.now.get(Calendar.YEAR) - b.get(Calendar.YEAR);
        if (k.now.get(Calendar.DAY_OF_YEAR) < b.get(Calendar.DAY_OF_YEAR)) years--;
        years = Math.max(0, years);
        Gfx.fit(c, String.valueOf(years), "00", 0, 0, w * 0.5f, h * 0.65f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "YEARS", w * 0.52f, h * 0.55f, Math.min(h * 0.16f, k.dp(13f)), k.acc, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, days + " DAYS", 0, h * 0.86f, Math.min(h * 0.16f, k.dp(13f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.lab(c, k, "AGE  SET DATE IN SETTINGS", 0, h, Paint.Align.LEFT);
    }
}
