package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.Calendar;
import java.util.TimeZone;

/** Fourth batch extras ex01..ex30, spread over existing categories. Read only. */
final class FExtra {
    private FExtra() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "ex");
        if (i < 0 || i >= 30) return false;
        run(c, w, h, k, i);
        return true;
    }

    static int off(Cfg k) { return Gfx.alpha(k.dim, 70); }
    static final String[] MON = {"JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"};

    /** {sunrise, sunset} in local hours, approx for 47N 8.5E. */
    static double[] sun(Cfg k) {
        Calendar n = k.now;
        int doy = n.get(Calendar.DAY_OF_YEAR);
        double lat = Math.toRadians(47.4), dec = Math.toRadians(23.44) * Math.sin(2 * Math.PI * (doy - 81) / 365.0);
        double x = -Math.tan(lat) * Math.tan(dec);
        x = Math.max(-1, Math.min(1, x));
        double half = Math.acos(x) * 12.0 / Math.PI;
        double eot = (9.87 * Math.sin(4 * Math.PI * (doy - 81) / 364.0) - 7.53 * Math.cos(2 * Math.PI * (doy - 81) / 364.0) - 1.5 * Math.sin(2 * Math.PI * (doy - 81) / 364.0)) / 60.0;
        double off = n.getTimeZone().getOffset(n.getTimeInMillis()) / 3600000.0;
        double noon = 12.0 - 8.54 / 15.0 - eot + off;
        return new double[] {noon - half, noon + half, half * 2};
    }

    static String hm(double hrs) {
        int m = (int) Math.round(hrs * 60);
        m = ((m % 1440) + 1440) % 1440;
        return Gfx.two(m / 60) + ":" + Gfx.two(m % 60);
    }

    static boolean prime(int n) { if (n < 2) return false; for (int d = 2; d * d <= n; d++) if (n % d == 0) return false; return true; }

    static void run(Canvas c, float w, float h, Cfg k, int i) {
        Calendar n = k.now;
        int doy = n.get(Calendar.DAY_OF_YEAR), y = n.get(Calendar.YEAR), tot = n.getActualMaximum(Calendar.DAY_OF_YEAR);
        int d = n.get(Calendar.DAY_OF_MONTH), mo = n.get(Calendar.MONTH), dim = n.getActualMaximum(Calendar.DAY_OF_MONTH);
        int hr = n.get(Calendar.HOUR_OF_DAY), mi = n.get(Calendar.MINUTE);
        float gap = k.dp(4f);
        switch (i) {
            case 0: {
                double jd = n.getTimeInMillis() / 86400000.0 + 2440587.5;
                Gfx.fit(c, String.format("%.3f", jd), "0000000.000", 0, 0, w, h * 0.62f, k.fg, k.mono, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "MJD " + String.format("%.2f", jd - 2400000.5), 0, h * 0.85f, h * 0.2f, k.acc, Paint.Align.LEFT, k.mono);
                Gfx.lab(c, k, "JULIAN DATE", 0, h, Paint.Align.LEFT); return;
            }
            case 1: {
                Gfx.fit(c, String.valueOf(tot - doy), "000", 0, 0, w * 0.6f, h * 0.68f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "DAYS LEFT IN " + y, w, h * 0.3f, Math.min(h * 0.14f, k.dp(12f)), k.dim, Paint.Align.RIGHT, k.mono);
                Gfx.seg(c, 0, h * 0.76f, w, h * 0.88f, 40, (float) (tot - doy) / tot, k.acc, off(k), k.dp(1.5f)); return;
            }
            case 2: {
                Calendar f = (Calendar) n.clone(); f.set(Calendar.DAY_OF_MONTH, 1);
                int fd = (f.get(Calendar.DAY_OF_WEEK) + 5) % 7, wk = (fd + d - 1) / 7 + 1, weeks = (fd + dim + 6) / 7;
                Gfx.fit(c, "WEEK " + wk, "WEEK 0", 0, 0, w, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                float bw = (w - gap * (weeks - 1)) / weeks;
                for (int j = 0; j < weeks; j++) c.drawRect(j * (bw + gap), h * 0.68f, j * (bw + gap) + bw, h * 0.84f, Gfx.fill(j + 1 == wk ? k.acc : (j + 1 < wk ? k.fg : off(k))));
                Gfx.lab(c, k, "OF " + weeks + " THIS MONTH", 0, h, Paint.Align.LEFT); return;
            }
            case 3: {
                String[] l = {"M", "T", "W", "T", "F", "S", "S"};
                int dow = (n.get(Calendar.DAY_OF_WEEK) + 5) % 7;
                for (int j = 0; j < 7; j++) Gfx.fit(c, l[j], "W", j * w / 7f, h * 0.05f, (j + 1) * w / 7f - gap, h * 0.8f, j == dow ? k.acc : (j < dow ? k.fg : k.dim), k.tf, Paint.Align.CENTER, 0f);
                c.drawRect((dow) * w / 7f, h * 0.88f, (dow + 1) * w / 7f - gap, h * 0.88f + k.dp(3f), Gfx.fill(k.acc)); return;
            }
            case 4: {
                float r = Math.min(w, h) / 2f - k.dp(3f), cx = w / 2f, cy = h / 2f;
                c.drawCircle(cx, cy, r, Gfx.fill(k.acc));
                Gfx.fit(c, String.valueOf(d), "00", cx - r * 0.5f, cy - r * 0.5f, cx + r * 0.5f, cy + r * 0.3f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, MON[mo], cx, cy + r * 0.62f, r * 0.2f, k.onAcc, Paint.Align.CENTER, k.mono); return;
            }
            case 5: {
                int[] b = Dev.battery(k.ctx);
                Gfx.fit(c, String.valueOf(b[0]), "100", 0, 0, w * 0.7f, h * 0.8f, k.acc, k.mono, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "%", w, h * 0.4f, h * 0.35f, k.dim, Paint.Align.RIGHT, k.mono);
                Gfx.lab(c, k, b[2] == 1 ? "BATTERY CHARGING" : "BATTERY", 0, h, Paint.Align.LEFT); return;
            }
            case 6: {
                long[] s = Dev.storage();
                Gfx.fit(c, Dev.gb(Math.max(0, s[1] - s[0])), "000.0 GB", 0, 0, w, h * 0.65f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.seg(c, 0, h * 0.74f, w, h * 0.84f, 30, s[1] <= 0 ? 0f : (float) (s[1] - s[0]) / s[1], k.acc, off(k), k.dp(1.5f));
                Gfx.lab(c, k, "STORAGE FREE OF " + Dev.gb(s[1]), 0, h, Paint.Align.LEFT); return;
            }
            case 7: {
                long[] s = Dev.ram(k.ctx);
                Gfx.fit(c, Dev.gb(Math.max(0, s[1] - s[0])), "0.0 GB", 0, 0, w, h * 0.65f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.seg(c, 0, h * 0.74f, w, h * 0.84f, 30, s[1] <= 0 ? 0f : (float) (s[1] - s[0]) / s[1], k.acc, off(k), k.dp(1.5f));
                Gfx.lab(c, k, "MEMORY FREE OF " + Dev.gb(s[1]), 0, h, Paint.Align.LEFT); return;
            }
            case 8: {
                long up = Dev.uptimeMs() / 3600000L;
                Gfx.fit(c, up >= 48 ? String.valueOf(up / 24) : String.valueOf(up), "000", 0, 0, w * 0.6f, h * 0.75f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, up >= 48 ? "DAYS" : "HOURS", w, h * 0.4f, h * 0.22f, k.acc, Paint.Align.RIGHT, k.tf);
                Gfx.lab(c, k, "SINCE LAST RESTART", 0, h, Paint.Align.LEFT); return;
            }
            case 9: {
                int[] b = Dev.battery(k.ctx);
                String[] v = {String.format("%.2f V", b[4] / 1000f), String.format("%.1f C", b[3] / 10f), b[1] == 0 ? "ON BATTERY" : (b[1] == 4 ? "WIRELESS" : (b[1] == 2 ? "USB" : "AC POWER"))};
                String[] l = {"VOLTAGE", "TEMPERATURE", "SOURCE"};
                float rh = h / 3f;
                for (int j = 0; j < 3; j++) { Gfx.txt(c, l[j], 0, j * rh + rh * 0.72f, rh * 0.4f, k.dim, Paint.Align.LEFT, k.mono); Gfx.fit(c, v[j], "00.00 V", w * 0.4f, j * rh + rh * 0.08f, w, (j + 1) * rh - rh * 0.1f, j == 2 ? k.acc : k.fg, k.mono, Paint.Align.RIGHT, 0f); }
                return;
            }
            case 10: {
                float bw = Math.min(w * 0.3f, h * 0.3f), bx = w * 0.12f, t = h * 0.04f, b = h * 0.8f, fr = (float) doy / tot;
                c.drawRoundRect(new RectF(bx, t, bx + bw, b), bw / 2f, bw / 2f, Gfx.fill(off(k)));
                c.save(); c.clipRect(bx, b - (b - t) * fr, bx + bw, b);
                c.drawRoundRect(new RectF(bx, t, bx + bw, b), bw / 2f, bw / 2f, Gfx.fill(k.acc)); c.restore();
                Gfx.fit(c, Math.round(fr * 100) + "%", "100%", bx + bw + gap * 2, h * 0.2f, w, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, String.valueOf(y), bx + bw + gap * 2, h * 0.72f, Math.min(h * 0.13f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono); return;
            }
            case 11: {
                float r = Math.min(w, h) / 2f - k.dp(6f), cx = w / 2f, cy = h / 2f;
                for (int j = 0; j < 24; j++) c.drawCircle(Gfx.px(cx, r, j * 15f), Gfx.py(cy, r, j * 15f), j == hr ? r * 0.12f : r * 0.07f, Gfx.fill(j < hr ? k.fg : (j == hr ? k.acc : off(k))));
                Gfx.fit(c, String.valueOf(hr), "00", cx - r * 0.4f, cy - r * 0.25f, cx + r * 0.4f, cy + r * 0.25f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, "OF 24 H", cx, cy + r * 0.5f, r * 0.13f, k.dim, Paint.Align.CENTER, k.mono); return;
            }
            case 12: {
                float r = Math.min(w, h) / 2f - k.dp(3f), cx = w / 2f, cy = h / 2f;
                for (int j = 0; j < 60; j++) Gfx.bar(c, cx, cy, j * 6f, r * 0.78f, r * (j % 5 == 0 ? 0.98f : 0.92f), Math.max(1.2f, r * 0.014f), Gfx.fill(j <= mi ? k.acc : off(k)));
                Gfx.fit(c, Gfx.two(mi), "00", cx - r * 0.4f, cy - r * 0.25f, cx + r * 0.4f, cy + r * 0.25f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, "MIN", cx, cy + r * 0.5f, r * 0.14f, k.dim, Paint.Align.CENTER, k.mono); return;
            }
            case 13: {
                float r = Math.min(w, h) / 2f - k.dp(3f), cx = w / 2f, cy = h / 2f;
                Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), (float) d / dim, k.acc, off(k));
                Gfx.fit(c, Math.round(100f * d / dim) + "%", "100%", cx - r * 0.55f, cy - r * 0.25f, cx + r * 0.55f, cy + r * 0.15f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, MON[mo], cx, cy + r * 0.5f, r * 0.17f, k.dim, Paint.Align.CENTER, k.mono); return;
            }
            case 14: {
                float rh = h / 4f; int q = mo / 3;
                for (int j = 0; j < 4; j++) {
                    float fr = j < q ? 1f : (j == q ? ((mo % 3) + (float) d / dim) / 3f : 0f);
                    Gfx.txt(c, "Q" + (j + 1), 0, j * rh + rh * 0.78f, rh * 0.62f, j == q ? k.acc : k.dim, Paint.Align.LEFT, k.tf);
                    c.drawRect(w * 0.14f, j * rh + rh * 0.2f, w, j * rh + rh * 0.8f, Gfx.fill(off(k)));
                    c.drawRect(w * 0.14f, j * rh + rh * 0.2f, w * 0.14f + (w * 0.86f) * fr, j * rh + rh * 0.8f, Gfx.fill(j == q ? k.acc : k.fg));
                }
                return;
            }
            case 15: {
                float r = Math.min(h * 0.28f, (w - gap * 12f) / 14f), start = (w - 7 * r * 2f - 6 * gap * 2f) / 2f;
                for (int j = 0; j < 7; j++) {
                    long ms = n.getTimeInMillis() + j * 86400000L;
                    double age = FCycle.moonAge(ms);
                    FCycle.moonDisc(c, start + r + j * (r * 2f + gap * 2f), h * 0.42f, r * 0.95f, age, k);
                    Calendar q = Calendar.getInstance(); q.setTimeInMillis(ms);
                    Gfx.txt(c, j == 0 ? "NOW" : String.valueOf(q.get(Calendar.DAY_OF_MONTH)), start + r + j * (r * 2f + gap * 2f), h * 0.95f, Math.min(h * 0.14f, k.dp(11f)), j == 0 ? k.acc : k.dim, Paint.Align.CENTER, k.mono);
                }
                return;
            }
            case 16: {
                float r = Math.min(w, h) / 2f - k.dp(3f), cx = w / 2f, cy = h / 2f;
                String[] sn = {"WINTER", "SPRING", "SUMMER", "AUTUMN"};
                int cur = (mo == 11 ? 0 : (mo + 1) / 3) % 4;
                RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
                for (int j = 0; j < 4; j++) c.drawArc(o, -90f + j * 90f + 3f, 84f, false, Gfx.line(j == cur ? k.acc : off(k), r * 0.22f));
                Gfx.fit(c, sn[cur], "SUMMER", cx - r * 0.6f, cy - r * 0.2f, cx + r * 0.6f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f); return;
            }
            case 17: {
                double[] s = sun(k);
                Gfx.txt(c, "SUNRISE", 0, h * 0.18f, h * 0.14f, k.dim, Paint.Align.LEFT, k.mono);
                Gfx.fit(c, hm(s[0]), "00:00", 0, h * 0.22f, w * 0.48f, h * 0.65f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "SUNSET", w * 0.52f, h * 0.18f, h * 0.14f, k.dim, Paint.Align.LEFT, k.mono);
                Gfx.fit(c, hm(s[1]), "00:00", w * 0.52f, h * 0.22f, w, h * 0.65f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.lab(c, k, "APPROX 47N  " + hm(s[2]) + " OF DAYLIGHT", 0, h, Paint.Align.LEFT); return;
            }
            case 18: {
                double[] s = sun(k);
                Gfx.txt(c, "GOLDEN HOUR", 0, h * 0.18f, h * 0.15f, k.dim, Paint.Align.LEFT, k.mono);
                Gfx.fit(c, hm(s[1] - 1.0) + " - " + hm(s[1]), "00:00 - 00:00", 0, h * 0.24f, w, h * 0.66f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                Gfx.lab(c, k, "EVENING  APPROX", 0, h, Paint.Align.LEFT); return;
            }
            case 19: {
                int[][] ev = {{2, 20}, {5, 21}, {8, 22}, {11, 21}};
                String[] nm = {"MARCH EQUINOX", "JUNE SOLSTICE", "SEPTEMBER EQUINOX", "DECEMBER SOLSTICE"};
                int best = -1; long bd = Long.MAX_VALUE;
                for (int j = 0; j < 8; j++) {
                    Calendar e = Calendar.getInstance(); e.clear(); e.set(y + j / 4, ev[j % 4][0], ev[j % 4][1]);
                    long dd = (e.getTimeInMillis() - n.getTimeInMillis()) / 86400000L;
                    if (dd >= 0 && dd < bd) { bd = dd; best = j % 4; }
                }
                Gfx.fit(c, String.valueOf(bd), "000", 0, 0, w * 0.5f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "DAYS TO", w, h * 0.3f, h * 0.16f, k.dim, Paint.Align.RIGHT, k.mono);
                Gfx.fit(c, nm[best], "SEPTEMBER EQUINOX", w * 0.35f, h * 0.45f, w, h * 0.7f, k.acc, k.tf, Paint.Align.RIGHT, 0f);
                Gfx.lab(c, k, "NEXT TURN OF THE SEASON", 0, h, Paint.Align.LEFT); return;
            }
            case 20: {
                String[] zs = Gfx.lines(k.text.length() == 0 ? "Europe/Zurich\nAmerica/New_York\nAsia/Tokyo" : k.text, 4);
                int rows = Math.max(1, zs.length);
                float rh = h / rows, lw = w * 0.28f, cw = (w - lw) / 24f;
                for (int r = 0; r < rows; r++) {
                    TimeZone tz = TimeZone.getTimeZone(zs[r].trim());
                    Calendar lc = Calendar.getInstance(tz); lc.setTimeInMillis(n.getTimeInMillis());
                    int lh = lc.get(Calendar.HOUR_OF_DAY);
                    String nm = zs[r].substring(zs[r].lastIndexOf('/') + 1).replace('_', ' ').toUpperCase();
                    Gfx.fit(c, nm, "WWWWWWWWW", 0, r * rh + rh * 0.12f, lw - gap, r * rh + rh * 0.88f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                    for (int j = 0; j < 24; j++) {
                        int hh2 = (lh + j - 12 + 48) % 24; boolean work = hh2 >= 9 && hh2 < 18;
                        c.drawRect(lw + j * cw + 0.5f, r * rh + rh * 0.18f, lw + (j + 1) * cw - 0.5f, r * rh + rh * 0.82f, Gfx.fill(j == 12 ? k.acc : (work ? k.fg : off(k))));
                    }
                }
                return;
            }
            case 21: {
                int off = n.getTimeZone().getOffset(n.getTimeInMillis()) / 60000;
                String s = "UTC" + (off >= 0 ? "+" : "-") + Math.abs(off / 60) + (off % 60 != 0 ? ":" + Gfx.two(Math.abs(off % 60)) : "");
                Gfx.fit(c, s, "UTC+00:00", 0, h * 0.1f, w, h * 0.6f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, n.getTimeZone().getID(), w / 2f, h * 0.9f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.CENTER, k.mono); return;
            }
            case 22: {
                double[] s = sun(k);
                float r = Math.min(w / 2f, h * 0.8f) - k.dp(4f), cx = w / 2f, cy = h * 0.82f;
                double now = hr + mi / 60.0;
                float fr = (float) Math.max(0, Math.min(1, (now - s[0]) / (s[1] - s[0])));
                c.drawArc(new RectF(cx - r, cy - r, cx + r, cy + r), 180f, 180f, false, Gfx.line(off(k), r * 0.06f));
                c.drawLine(cx - r - 4f, cy, cx + r + 4f, cy, Gfx.line(k.dim, 2f));
                boolean up = now >= s[0] && now <= s[1];
                float a = -90f + (fr * 180f - 90f) * 1f;
                float ang = 270f + fr * 180f;
                float sx = cx + (float) Math.cos(Math.toRadians(ang + 0f)) * r, sy = cy + (float) Math.sin(Math.toRadians(ang)) * r;
                c.drawCircle(sx, sy, r * 0.11f, Gfx.fill(up ? k.acc : off(k)));
                Gfx.txt(c, up ? "SUN UP" : "SUN DOWN", cx, h * 0.97f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.CENTER, k.mono); return;
            }
            case 23: {
                String bin = Integer.toBinaryString(doy), hex = Integer.toHexString(doy).toUpperCase();
                String[] l = {"DEC", "BIN", "HEX", "PRIME"}, v = {String.valueOf(doy), bin, "0x" + hex, prime(doy) ? "YES" : "NO"};
                float rh = h / 4f;
                for (int j = 0; j < 4; j++) { Gfx.txt(c, l[j], 0, j * rh + rh * 0.75f, rh * 0.42f, k.dim, Paint.Align.LEFT, k.mono); Gfx.fit(c, v[j], "00000000000", w * 0.25f, j * rh + rh * 0.16f, w, (j + 1) * rh - rh * 0.2f, j == 0 ? k.acc : k.fg, k.mono, Paint.Align.RIGHT, 0f); }
                return;
            }
            case 24: {
                double f = 100.0 * (doy - 1 + (hr * 60 + mi) / 1440.0) / tot;
                Gfx.fit(c, String.format("%.3f%%", f), "00.000%", 0, 0, w, h * 0.65f, k.fg, k.mono, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "OF " + y + " IS GONE", 0, h * 0.86f, h * 0.17f, k.acc, Paint.Align.LEFT, k.mono);
                Gfx.lab(c, k, doy + " / " + tot + " DAYS", w, h, Paint.Align.RIGHT); return;
            }
            case 25: case 26: {
                long born = k.date > 0 ? k.date : n.getTimeInMillis() - 9000L * 86400000L, diff = Math.max(0, n.getTimeInMillis() - born);
                if (i == 25) {
                    Gfx.fit(c, String.format("%,d", diff / 1000L), "0,000,000,000", 0, 0, w, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                    Gfx.txt(c, "SECONDS ALIVE", 0, h * 0.8f, h * 0.2f, k.acc, Paint.Align.LEFT, k.mono);
                } else {
                    String[] v = {String.format("%,d", diff / 3600000L), String.format("%,d", diff / 86400000L), String.format("%,d", diff / 604800000L)};
                    String[] l = {"HOURS", "DAYS", "WEEKS"};
                    float rh = h / 3f;
                    for (int j = 0; j < 3; j++) { Gfx.fit(c, v[j], "000,000,000", 0, j * rh + rh * 0.08f, w * 0.7f, (j + 1) * rh - rh * 0.08f, j == 1 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f); Gfx.txt(c, l[j], w, j * rh + rh * 0.75f, rh * 0.4f, k.dim, Paint.Align.RIGHT, k.mono); }
                }
                return;
            }
            case 27: {
                String[][] f = {{"0", "Zero, the only number that is neither positive nor negative"}, {"7", "The most popular favorite number"}, {"12", "The number of months, signs and hours on a clock face"}, {"13", "Often treated as unlucky"}, {"42", "The answer to life, the universe and everything"}, {"64", "Squares on a chess board"}, {"100", "Degrees Celsius where water boils"}, {"144", "The twelfth Fibonacci number and 12 squared"}, {"256", "Values in one byte"}, {"365", "Days in a common year"}, {"1024", "One kibibyte in bytes"}, {"1729", "The smallest sum of two cubes in two ways"}, {"3.14", "Pi, rounded"}, {"6174", "Kaprekar's constant"}, {"2520", "Smallest number divisible by 1 through 10"}, {"86400", "Seconds in a day"}};
                String[] e = f[((doy + y) % f.length)];
                Gfx.fit(c, e[0], "0000", 0, 0, w * 0.5f, h * 0.55f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                Gfx.wrap(c, e[1], 0, h * 0.58f, w, h * 0.92f, k.fg, k.tf, Paint.Align.LEFT, h * 0.26f);
                Gfx.lab(c, k, "NUMBER OF THE DAY", w, h * 0.12f, Paint.Align.RIGHT); return;
            }
            case 28: {
                int cnt = 0, p = 1;
                while (cnt < doy) { p++; if (prime(p)) cnt++; }
                Gfx.fit(c, String.valueOf(p), "0000", 0, 0, w * 0.7f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "PRIME NUMBER " + doy, 0, h * 0.9f, h * 0.17f, k.acc, Paint.Align.LEFT, k.mono);
                Gfx.lab(c, k, "THE PRIME OF THE DAY", w, h * 0.1f, Paint.Align.RIGHT); return;
            }
            default: {
                int nn = 6 + (doy % 80);
                java.math.BigInteger a = java.math.BigInteger.ZERO, b = java.math.BigInteger.ONE;
                for (int j = 0; j < nn; j++) { java.math.BigInteger t = a.add(b); a = b; b = t; }
                String s = a.toString();
                Gfx.fit(c, s.length() > 14 ? s.substring(0, 12) + ".." : s, "00000000000000", 0, 0, w, h * 0.55f, k.fg, k.mono, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "FIBONACCI NUMBER " + nn, 0, h * 0.8f, h * 0.17f, k.acc, Paint.Align.LEFT, k.mono);
                Gfx.lab(c, k, s.length() + " DIGITS", 0, h, Paint.Align.LEFT);
            }
        }
    }
}
