package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

/** Calendar, season and sky cycles. Read-only displays. */
final class FCycle {
    private FCycle() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "cy01": season(c, w, h, k); return true;
            case "cy02": zodiac(c, w, h, k); return true;
            case "cy03": chinese(c, w, h, k); return true;
            case "cy04": moonBig(c, w, h, k); return true;
            case "cy05": moonInfo(c, w, h, k); return true;
            case "cy06": daylight(c, w, h, k); return true;
            case "cy07": solstice(c, w, h, k); return true;
            case "cy08": yearDots(c, w, h, k); return true;
            case "cy09": decade(c, w, h, k); return true;
            case "cy10": century(c, w, h, k); return true;
            case "cy11": leap(c, w, h, k); return true;
            case "cy12": xmas(c, w, h, k); return true;
            case "cy13": newYear(c, w, h, k); return true;
            case "cy14": birthday(c, w, h, k); return true;
            case "cy15": wheel(c, w, h, k, 7); return true;
            case "cy16": wheel(c, w, h, k, 12); return true;
            case "cy17": weeksLeft(c, w, h, k); return true;
            case "cy18": payday(c, w, h, k); return true;
            case "cy19": sunCurve(c, w, h, k); return true;
            case "cy20": planetDay(c, w, h, k); return true;
            default: return false;
        }
    }

    // ---------- helpers ----------
    static int doy(Cfg k) { return k.now.get(Calendar.DAY_OF_YEAR); }
    static int diy(Cfg k) { return k.now.getActualMaximum(Calendar.DAY_OF_YEAR); }
    static long dayStart(Calendar x) {
        Calendar d = (Calendar) x.clone();
        d.set(Calendar.HOUR_OF_DAY, 0); d.set(Calendar.MINUTE, 0); d.set(Calendar.SECOND, 0); d.set(Calendar.MILLISECOND, 0);
        return d.getTimeInMillis();
    }
    static long daysTo(Cfg k, int y, int mo, int d) {
        Calendar t = Calendar.getInstance();
        t.clear(); t.set(y, mo, d);
        return Math.round((t.getTimeInMillis() - dayStart(k.now)) / 86400000.0);
    }
    static float sm(float h, Cfg k) { return Math.min(h * 0.12f, k.dp(10f)); }

    static void caption(Canvas c, float w, float h, Cfg k, String s) {
        Gfx.txt(c, s, 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void bigNum(Canvas c, float w, float h, Cfg k, String big, String tpl, String cap, boolean hot) {
        Gfx.fit(c, big, tpl, 0, 0, w, h * 0.72f, hot ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        caption(c, w, h, k, cap);
    }

    // ---------- 01 season ----------
    static void season(Canvas c, float w, float h, Cfg k) {
        int m = k.now.get(Calendar.MONTH);
        int s = (m + 1) % 12 / 3; // 0 winter (Dec-Feb), 1 spring, 2 summer, 3 autumn
        String[] nm = {"WINTER", "SPRING", "SUMMER", "AUTUMN"};
        int startMonth = new int[] {11, 2, 5, 8}[s];
        Calendar st = Calendar.getInstance();
        st.clear();
        st.set(k.now.get(Calendar.YEAR) - (s == 0 && m < 2 ? 1 : 0), startMonth, 1);
        Calendar en = (Calendar) st.clone();
        en.add(Calendar.MONTH, 3);
        float f = (float) ((dayStart(k.now) - st.getTimeInMillis()) / (double) (en.getTimeInMillis() - st.getTimeInMillis()));
        Gfx.fit(c, nm[s], "SUMMER", 0, 0, w, h * 0.58f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, 0, h * 0.68f, w, h * 0.8f, 30, f, k.acc, Gfx.alpha(k.dim, 70), k.dp(2f));
        caption(c, w, h, k, Math.round(f * 100) + "% THROUGH THE SEASON");
    }

    // ---------- 02 zodiac ----------
    static final String[] ZN = {"AQUARIUS", "PISCES", "ARIES", "TAURUS", "GEMINI", "CANCER", "LEO", "VIRGO", "LIBRA", "SCORPIO", "SAGITTARIUS", "CAPRICORN"};
    static final int[][] ZS = {{1, 20}, {2, 19}, {3, 21}, {4, 20}, {5, 21}, {6, 21}, {7, 23}, {8, 23}, {9, 23}, {10, 23}, {11, 22}, {12, 22}};

    static int zodiacIdx(int mo, int d) {
        int cur = 11;
        for (int i = 0; i < 12; i++) if (mo > ZS[i][0] || (mo == ZS[i][0] && d >= ZS[i][1])) cur = i;
        return cur;
    }

    static void zodiac(Canvas c, float w, float h, Cfg k) {
        int i = zodiacIdx(k.now.get(Calendar.MONTH) + 1, k.now.get(Calendar.DAY_OF_MONTH));
        int j = (i + 1) % 12;
        Gfx.fit(c, ZN[i], "SAGITTARIUS", 0, 0, w, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, Data.MONTHS3[ZS[i][0] - 1] + " " + ZS[i][1] + " - " + Data.MONTHS3[ZS[j][0] - 1] + " " + (ZS[j][1] - 1), 0, h * 0.7f, Math.min(h * 0.15f, k.dp(12f)), k.acc, Paint.Align.LEFT, k.mono);
        float d = Math.min(h * 0.1f, (w - 11 * k.dp(4f)) / 12f);
        for (int q = 0; q < 12; q++) c.drawRect(q * (d + k.dp(4f)), h - d, q * (d + k.dp(4f)) + d, h, Gfx.fill(q == i ? k.acc : Gfx.alpha(k.dim, 80)));
    }

    // ---------- 03 chinese zodiac ----------
    static void chinese(Canvas c, float w, float h, Cfg k) {
        String[] an = {"RAT", "OX", "TIGER", "RABBIT", "DRAGON", "SNAKE", "HORSE", "GOAT", "MONKEY", "ROOSTER", "DOG", "PIG"};
        int y = k.now.get(Calendar.YEAR);
        int i = ((y - 4) % 12 + 12) % 12;
        Gfx.txt(c, "YEAR OF THE", 0, h * 0.14f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, an[i], "ROOSTER", 0, h * 0.2f, w, h * 0.74f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        float d = Math.min(h * 0.1f, (w - 11 * k.dp(4f)) / 12f);
        for (int q = 0; q < 12; q++) c.drawRect(q * (d + k.dp(4f)), h - d, q * (d + k.dp(4f)) + d, h, Gfx.fill(q == i ? k.acc : Gfx.alpha(k.dim, 80)));
    }

    // ---------- moon ----------
    static double moonAge(long ms) {
        double jd = ms / 86400000.0 + 2440587.5;
        double age = (jd - 2451550.1) % 29.530588853;
        return age < 0 ? age + 29.530588853 : age;
    }

    static void moonDisc(Canvas c, float cx, float cy, float r, double age, Cfg k) {
        c.drawCircle(cx, cy, r, Gfx.fill(Gfx.alpha(k.dim, 70)));
        double phi = 2 * Math.PI * age / 29.530588853;
        boolean waxing = age < 14.765;
        float step = 1f;
        for (float y = -r; y < r; y += step) {
            float half = (float) Math.sqrt(Math.max(0, r * r - y * y));
            float t = half * (float) Math.cos(phi);
            float x0 = waxing ? t : -half, x1 = waxing ? half : -t;
            if (x1 > x0) c.drawRect(cx + x0, cy + y, cx + x1, cy + y + 2f, Gfx.fill(k.fg));
        }
        c.drawCircle(cx, cy, r, Gfx.line(Gfx.alpha(k.fg, 120), Math.max(1f, k.dp(1f))));
    }

    static String phaseName(double a) {
        if (a < 1.0 || a > 28.5) return "NEW MOON";
        if (a < 6.4) return "WAXING CRESCENT";
        if (a < 8.4) return "FIRST QUARTER";
        if (a < 13.8) return "WAXING GIBBOUS";
        if (a < 15.8) return "FULL MOON";
        if (a < 21.1) return "WANING GIBBOUS";
        if (a < 23.1) return "LAST QUARTER";
        return "WANING CRESCENT";
    }

    static void moonBig(Canvas c, float w, float h, Cfg k) {
        double a = moonAge(k.now.getTimeInMillis());
        float r = Math.min(w, h * 0.8f) / 2f;
        moonDisc(c, w / 2f, r + k.dp(1f), r, a, k);
        Gfx.txt(c, phaseName(a), w / 2f, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void moonInfo(Canvas c, float w, float h, Cfg k) {
        double a = moonAge(k.now.getTimeInMillis());
        float r = h / 2f * 0.94f;
        moonDisc(c, r, h / 2f, r, a, k);
        double ill = (1 - Math.cos(2 * Math.PI * a / 29.530588853)) / 2 * 100;
        float x = r * 2f + k.dp(14f);
        Gfx.fit(c, phaseName(a), "WAXING CRESCENT", x, 0, w, h * 0.3f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, Math.round(ill) + "%", "100%", x, h * 0.36f, w, h * 0.72f, k.acc, k.tf, Paint.Align.LEFT, 0f);
        double toFull = (14.765 - a + 29.530588853) % 29.530588853, toNew = (29.530588853 - a) % 29.530588853;
        Gfx.txt(c, "FULL IN " + Math.round(toFull) + "D   NEW IN " + Math.round(toNew) + "D", x, h, Math.min(h * 0.1f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    // ---------- 06 daylight ----------
    static double dayLen(int doy) { return 12 + 3.55 * Math.sin(2 * Math.PI * (doy - 80) / 365.0); }

    static void daylight(Canvas c, float w, float h, Cfg k) {
        double l = dayLen(doy(k)), prev = dayLen(doy(k) - 1);
        int mins = (int) Math.round(l * 60);
        int diff = (int) Math.round((l - prev) * 60 * 10) ; // tenths of a minute
        Gfx.fit(c, (mins / 60) + "H " + Gfx.two(mins % 60) + "M", "00H 00M", 0, 0, w, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "OF DAYLIGHT", 0, h * 0.78f, Math.min(h * 0.14f, k.dp(11f)), k.acc, Paint.Align.LEFT, k.mono);
        caption(c, w, h, k, (diff >= 0 ? "+" : "-") + String.format(Locale.US, "%.1f", Math.abs(diff) / 10f) + " MIN VS YESTERDAY  APPROX 47N");
    }

    // ---------- 07 solstice ----------
    static void solstice(Canvas c, float w, float h, Cfg k) {
        int y = k.now.get(Calendar.YEAR);
        int[][] ev = {{2, 20}, {5, 21}, {8, 22}, {11, 21}};
        String[] nm = {"MARCH EQUINOX", "JUNE SOLSTICE", "SEPTEMBER EQUINOX", "DECEMBER SOLSTICE"};
        long best = Long.MAX_VALUE; int bi = 0;
        for (int i = 0; i < 8; i++) {
            long d = daysTo(k, y + i / 4, ev[i % 4][0], ev[i % 4][1]);
            if (d >= 0 && d < best) { best = d; bi = i % 4; }
        }
        bigNum(c, w, h, k, String.valueOf(best), "000", "DAYS TO " + nm[bi], best == 0);
    }

    // ---------- 08 year dots ----------
    static void yearDots(Canvas c, float w, float h, Cfg k) {
        int y = k.now.get(Calendar.YEAR), today = doy(k), n = diy(k);
        Calendar j = Calendar.getInstance();
        j.clear(); j.set(y, 0, 1);
        int off = (j.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        float cell = Math.min(w / 54f, h * 0.84f / 7f);
        float x0 = 0, y0 = (h * 0.86f - 7 * cell) / 2f;
        for (int d = 0; d < n; d++) {
            int col = (d + off) / 7, row = (d + off) % 7;
            int colr = d + 1 == today ? k.acc : (d + 1 < today ? k.fg : Gfx.alpha(k.dim, 80));
            c.drawRect(x0 + col * cell, y0 + row * cell, x0 + col * cell + cell * 0.8f, y0 + row * cell + cell * 0.8f, Gfx.fill(colr));
        }
        Gfx.txt(c, y + "  DAY " + today + " OF " + n, 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    // ---------- 09 decade / 10 century ----------
    static void decade(Canvas c, float w, float h, Cfg k) {
        int y = k.now.get(Calendar.YEAR);
        int into = y % 10;
        float f = (into + (doy(k) - 1f) / diy(k)) / 10f;
        Gfx.fit(c, (y / 10 * 10) + "s", "0000s", 0, 0, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, 0, h * 0.6f, w, h * 0.8f, 10, f, k.acc, Gfx.alpha(k.dim, 70), k.dp(3f));
        caption(c, w, h, k, Math.round(f * 100) + "% OF THE DECADE");
    }

    static String ord(int n) {
        int m = n % 100;
        if (m >= 11 && m <= 13) return n + "TH";
        switch (n % 10) { case 1: return n + "ST"; case 2: return n + "ND"; case 3: return n + "RD"; default: return n + "TH"; }
    }

    static void century(Canvas c, float w, float h, Cfg k) {
        int y = k.now.get(Calendar.YEAR);
        int into = y % 100 == 0 ? 100 : y % 100;
        int cent = (y - 1) / 100 + 1;
        float cell = Math.min(w * 0.5f, h * 0.94f) / 10f;
        for (int i = 0; i < 100; i++) {
            float x = (i % 10) * cell, yy = (i / 10) * cell;
            c.drawRect(x, yy, x + cell * 0.82f, yy + cell * 0.82f, Gfx.fill(i + 1 < into ? k.fg : (i + 1 == into ? k.acc : Gfx.alpha(k.dim, 80))));
        }
        float x = cell * 10f + k.dp(14f);
        Gfx.fit(c, ord(cent), "00TH", x, 0, w, h * 0.45f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "CENTURY", x, h * 0.62f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, into + "% DONE", x, h * 0.86f, Math.min(h * 0.14f, k.dp(11f)), k.acc, Paint.Align.LEFT, k.mono);
    }

    // ---------- 11 leap ----------
    static void leap(Canvas c, float w, float h, Cfg k) {
        int y = k.now.get(Calendar.YEAR);
        GregorianCalendar g = new GregorianCalendar();
        boolean is = g.isLeapYear(y);
        int next = y;
        while (!g.isLeapYear(next) || next == y && false) next++;
        if (is) { next = y; }
        int after = y + 1;
        while (!g.isLeapYear(after)) after++;
        Gfx.fit(c, is ? "LEAP YEAR" : "NOT A LEAP YEAR", "NOT A LEAP YEAR", 0, 0, w, h * 0.55f, is ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, is ? "366 DAYS IN " + y : "365 DAYS IN " + y, 0, h * 0.74f, Math.min(h * 0.15f, k.dp(12f)), k.dim, Paint.Align.LEFT, k.mono);
        caption(c, w, h, k, "NEXT LEAP YEAR " + (is ? after : next));
    }

    // ---------- 12 / 13 countdowns ----------
    static void xmas(Canvas c, float w, float h, Cfg k) {
        int y = k.now.get(Calendar.YEAR);
        long d = daysTo(k, y, 11, 25);
        if (d < 0) d = daysTo(k, y + 1, 11, 25);
        Gfx.fit(c, d == 0 ? "TODAY" : String.valueOf(d), "000", 0, 0, w * 0.8f, h * 0.7f, d == 0 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        float s = Math.min(h * 0.55f, w * 0.18f), cx = w - s * 0.6f, by = h * 0.62f;
        android.graphics.Path p = new android.graphics.Path();
        for (int i = 0; i < 3; i++) {
            float top = by - s * (1.1f - i * 0.28f) , half = s * (0.28f + i * 0.2f), bot = by - s * (0.55f - i * 0.28f) + s * 0.1f;
            p.reset();
            p.moveTo(cx, top); p.lineTo(cx + half, bot); p.lineTo(cx - half, bot); p.close();
            c.drawPath(p, Gfx.fill(k.acc));
        }
        c.drawRect(cx - s * 0.07f, by + s * 0.25f, cx + s * 0.07f, by + s * 0.42f, Gfx.fill(k.dim));
        caption(c, w, h, k, d == 0 ? "MERRY CHRISTMAS" : (d == 1 ? "DAY TO CHRISTMAS" : "DAYS TO CHRISTMAS"));
    }

    static void newYear(Canvas c, float w, float h, Cfg k) {
        Calendar t = Calendar.getInstance();
        t.clear(); t.set(k.now.get(Calendar.YEAR) + 1, 0, 1);
        long ms = t.getTimeInMillis() - k.now.getTimeInMillis();
        long days = ms / 86400000L, hrs = (ms / 3600000L) % 24;
        Gfx.fit(c, String.valueOf(days), "000", 0, 0, w * 0.6f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "D", w * 0.62f, h * 0.5f, h * 0.2f, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, Gfx.two((int) hrs), "00", w * 0.72f, h * 0.1f, w * 0.94f, h * 0.55f, k.acc, k.tf, Paint.Align.RIGHT, 0f);
        Gfx.txt(c, "H", w, h * 0.7f, h * 0.14f, k.dim, Paint.Align.RIGHT, k.mono);
        caption(c, w, h, k, "UNTIL " + (k.now.get(Calendar.YEAR) + 1));
    }

    static void birthday(Canvas c, float w, float h, Cfg k) {
        Calendar b = Calendar.getInstance();
        b.setTimeInMillis(k.date);
        int y = k.now.get(Calendar.YEAR);
        long d = daysTo(k, y, b.get(Calendar.MONTH), b.get(Calendar.DAY_OF_MONTH));
        int turning = y - b.get(Calendar.YEAR);
        if (d < 0) { d = daysTo(k, y + 1, b.get(Calendar.MONTH), b.get(Calendar.DAY_OF_MONTH)); turning++; }
        Gfx.fit(c, d == 0 ? "TODAY" : String.valueOf(d), "000", 0, 0, w * 0.75f, h * 0.7f, d == 0 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "TURNING", w, h * 0.3f, Math.min(h * 0.13f, k.dp(10f)), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.fit(c, String.valueOf(Math.max(0, turning)), "00", w * 0.74f, h * 0.36f, w, h * 0.7f, k.acc, k.tf, Paint.Align.RIGHT, 0f);
        caption(c, w, h, k, d == 1 ? "DAY TO YOUR BIRTHDAY" : "DAYS TO YOUR BIRTHDAY");
    }

    // ---------- 15 / 16 wheels ----------
    static void wheel(Canvas c, float w, float h, Cfg k, int n) {
        float r = Math.min(w, h) / 2f * 0.9f, cx = w / 2f, cy = h / 2f;
        int cur = n == 7 ? (k.now.get(Calendar.DAY_OF_WEEK) + 5) % 7 : k.now.get(Calendar.MONTH);
        float gap = n == 7 ? 6f : 4f, sw = Math.max(5f, r * 0.2f);
        RectF o = new RectF(cx - r + sw / 2f, cy - r + sw / 2f, cx + r - sw / 2f, cy + r - sw / 2f);
        for (int i = 0; i < n; i++) {
            float a0 = -90 + i * 360f / n + gap / 2f;
            c.drawArc(o, a0, 360f / n - gap, false, Gfx.line(i == cur ? k.acc : (i < cur ? Gfx.alpha(k.fg, 150) : Gfx.alpha(k.dim, 80)), sw));
        }
        String nm = n == 7 ? Data.DAYS3[(cur + 1) % 7] : Data.MONTHS3[cur];
        Gfx.fit(c, nm, "WWW", cx - r * 0.5f, cy - r * 0.22f, cx + r * 0.5f, cy + r * 0.22f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, String.valueOf(k.now.get(Calendar.DAY_OF_MONTH)), cx, cy + r * 0.55f, r * 0.2f, k.acc, Paint.Align.CENTER, k.mono);
    }

    // ---------- 17 weeks left ----------
    static void weeksLeft(Canvas c, float w, float h, Cfg k) {
        int left = (diy(k) - doy(k)) / 7;
        Gfx.fit(c, String.valueOf(left), "00", 0, 0, w * 0.38f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        float cols = 13, rows = 4;
        float cell = Math.min((w * 0.58f) / cols, h * 0.8f / rows);
        float x0 = w - cell * cols;
        int passed = 52 - left;
        for (int i = 0; i < 52; i++) {
            float x = x0 + (i % 13) * cell, y = (i / 13) * cell;
            c.drawRect(x, y, x + cell * 0.8f, y + cell * 0.8f, Gfx.fill(i < passed ? k.fg : (i == passed ? k.acc : Gfx.alpha(k.dim, 80))));
        }
        caption(c, w, h, k, "WEEKS LEFT IN " + k.now.get(Calendar.YEAR));
    }

    // ---------- 18 payday ----------
    static void payday(Canvas c, float w, float h, Cfg k) {
        int d = k.now.get(Calendar.DAY_OF_MONTH), y = k.now.get(Calendar.YEAR), m = k.now.get(Calendar.MONTH);
        long left = daysTo(k, y, m, 25);
        long prev = daysTo(k, y, m - 1, 25);
        if (left < 0) { left = daysTo(k, y, m + 1, 25); prev = daysTo(k, y, m, 25); }
        float f = (float) (-prev) / (float) (left - prev);
        Gfx.fit(c, left == 0 ? "TODAY" : String.valueOf(left), "00", 0, 0, w, h * 0.62f, left == 0 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, 0, h * 0.7f, w, h * 0.8f, 25, f, k.acc, Gfx.alpha(k.dim, 70), k.dp(2f));
        caption(c, w, h, k, "DAYS TO THE 25TH");
    }

    // ---------- 19 sun curve ----------
    static void sunCurve(Canvas c, float w, float h, Cfg k) {
        double l = dayLen(doy(k));
        float base = h * 0.82f;
        c.drawRect(0, base, w, base + Math.max(1f, k.dp(1f)), Gfx.fill(Gfx.alpha(k.dim, 120)));
        double rise = 12 - l / 2;
        android.graphics.Path p = new android.graphics.Path();
        boolean first = true;
        for (int i = 0; i <= 96; i++) {
            double hr = i / 4.0;
            double e = Math.max(0, Math.sin(Math.PI * (hr - rise) / l));
            if (hr < rise || hr > rise + l) e = 0;
            float x = (float) (w * hr / 24.0), y = (float) (base - e * base * 0.9);
            if (first) { p.moveTo(x, y); first = false; } else p.lineTo(x, y);
        }
        c.drawPath(p, Gfx.line(k.fg, Math.max(2f, k.dp(2f))));
        double hr = k.now.get(Calendar.HOUR_OF_DAY) + k.now.get(Calendar.MINUTE) / 60.0;
        double e = hr < rise || hr > rise + l ? 0 : Math.sin(Math.PI * (hr - rise) / l);
        c.drawCircle((float) (w * hr / 24.0), (float) (base - e * base * 0.9), Math.max(4f, k.dp(5f)), Gfx.fill(k.acc));
        int ri = (int) Math.round(rise * 60), si = (int) Math.round((rise + l) * 60);
        Gfx.txt(c, "RISE " + Gfx.two(ri / 60) + ":" + Gfx.two(ri % 60), 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "SET " + Gfx.two(si / 60) + ":" + Gfx.two(si % 60), w, h, sm(h, k), k.dim, Paint.Align.RIGHT, k.mono);
    }

    // ---------- 20 planet day ----------
    static void planetDay(Canvas c, float w, float h, Cfg k) {
        String[] pl = {"SUN", "MOON", "MARS", "MERCURY", "JUPITER", "VENUS", "SATURN"};
        int i = k.now.get(Calendar.DAY_OF_WEEK) - 1;
        float r = Math.min(w * 0.3f, h * 0.42f), cx = w - r * 1.3f, cy = h * 0.46f;
        c.drawCircle(cx, cy, r, Gfx.fill(i == 0 || i == 5 ? k.acc : k.fg));
        if (i == 6) {
            c.save();
            c.rotate(-18f, cx, cy);
            c.drawArc(new RectF(cx - r * 1.7f, cy - r * 0.45f, cx + r * 1.7f, cy + r * 0.45f), 0, 360, false, Gfx.line(k.dim, Math.max(2f, r * 0.1f)));
            c.restore();
        }
        if (i == 1) c.drawCircle(cx + r * 0.4f, cy - r * 0.1f, r * 0.9f, Gfx.fill(k.bg));
        Gfx.txt(c, "DAY OF", 0, h * 0.14f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, pl[i], "MERCURY", 0, h * 0.2f, w - r * 2.9f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        caption(c, w, h, k, Data.DAYS[i]);
    }
}
