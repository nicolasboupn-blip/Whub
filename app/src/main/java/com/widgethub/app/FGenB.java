package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.Calendar;

/** Calendar faces cl01..cl20 and device meters dv01..dv20. Read only. */
final class FGenB {
    private FGenB() {}

    static final String[] DAY = {"SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"};
    static final String[] MON = {"JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"};

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "cl");
        if (i >= 0 && i < 20) { cal(c, w, h, k, i); return true; }
        i = GenSpec.idx(key, "dv");
        if (i >= 0 && i < 20) { dev(c, w, h, k, i); return true; }
        return false;
    }

    static int off(Cfg k) { return Gfx.alpha(k.dim, 70); }

    // ----- calendar helpers -----
    static int dim(Calendar n) { return n.getActualMaximum(Calendar.DAY_OF_MONTH); }
    static int firstDow(Calendar n) { Calendar f = (Calendar) n.clone(); f.set(Calendar.DAY_OF_MONTH, 1); return (f.get(Calendar.DAY_OF_WEEK) + 5) % 7; }
    static int dow(Calendar n) { return (n.get(Calendar.DAY_OF_WEEK) + 5) % 7; }
    static String cap(String s) { return s.charAt(0) + s.substring(1).toLowerCase(); }

    static void cal(Canvas c, float w, float h, Cfg k, int i) {
        Calendar n = k.now;
        int d = n.get(Calendar.DAY_OF_MONTH), mo = n.get(Calendar.MONTH), y = n.get(Calendar.YEAR);
        int wd = n.get(Calendar.DAY_OF_WEEK) - 1;
        float gap = k.dp(3f);
        switch (i) {
            case 0: case 1: {
                int fd = firstDow(n), dm = dim(n);
                float gx0 = w * 0.34f;
                float cw = (w - gx0 - gap * 6) / 7f, top = h * 0.16f, ch = (h - top - gap * 5) / 6f, s = Math.min(cw, ch);
                Gfx.fit(c, MON[mo], "SEPTEMBER", 0, 0, gx0 - k.dp(8f), h * 0.45f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, String.valueOf(y), 0, h * 0.62f, h * 0.16f, k.acc, Paint.Align.LEFT, k.mono);
                String[] hd = {"M", "T", "W", "T", "F", "S", "S"};
                for (int j = 0; j < 7; j++) Gfx.txt(c, hd[j], gx0 + j * (cw + gap) + cw / 2f, top - gap, Math.min(ch * 0.5f, k.dp(10f)), k.dim, Paint.Align.CENTER, k.mono);
                for (int day = 1; day <= dm; day++) {
                    int idx = fd + day - 1, cx = idx % 7, cy = idx / 7;
                    float x = gx0 + cx * (cw + gap) + cw / 2f, yy = top + cy * (ch + gap) + ch / 2f;
                    boolean today = day == d, we = cx >= 5;
                    if (i == 0) {
                        if (today) c.drawRoundRect(new RectF(x - s * 0.55f, yy - s * 0.5f, x + s * 0.55f, yy + s * 0.5f), k.dp(4f), k.dp(4f), Gfx.fill(k.acc));
                        Gfx.txt(c, String.valueOf(day), x, yy + s * 0.22f, s * 0.7f, today ? k.onAcc : (we ? k.dim : k.fg), Paint.Align.CENTER, k.tf);
                    } else {
                        float rr = s * 0.34f;
                        if (today) c.drawCircle(x, yy, rr, Gfx.fill(k.acc));
                        else if (day < d) c.drawCircle(x, yy, rr, Gfx.fill(k.fg));
                        else c.drawCircle(x, yy, rr, Gfx.fill(we ? off(k) : Gfx.alpha(k.dim, 140)));
                    }
                }
                return;
            }
            case 2: case 3: {
                int cells = i == 2 ? 7 : 14, per = 7, rows = cells / per;
                Calendar s0 = (Calendar) n.clone(); s0.add(Calendar.DAY_OF_MONTH, -dow(n));
                float cw = (w - gap * 6) / 7f, ch = (h * 0.9f - gap * (rows - 1)) / rows;
                String[] hd = {"M", "T", "W", "T", "F", "S", "S"};
                for (int j = 0; j < cells; j++) {
                    Calendar q = (Calendar) s0.clone(); q.add(Calendar.DAY_OF_MONTH, j);
                    float x = (j % 7) * (cw + gap), yy = (j / 7) * (ch + gap);
                    boolean today = q.get(Calendar.DAY_OF_YEAR) == n.get(Calendar.DAY_OF_YEAR) && q.get(Calendar.YEAR) == y;
                    c.drawRoundRect(new RectF(x, yy, x + cw, yy + ch), k.dp(6f), k.dp(6f), Gfx.fill(today ? k.acc : off(k)));
                    if (rows == 1) Gfx.txt(c, hd[j % 7], x + cw / 2f, yy + ch * 0.3f, Math.min(ch * 0.16f, k.dp(11f)), today ? k.onAcc : k.dim, Paint.Align.CENTER, k.mono);
                    Gfx.fit(c, String.valueOf(q.get(Calendar.DAY_OF_MONTH)), "00", x + cw * 0.15f, yy + ch * (rows == 1 ? 0.4f : 0.15f), x + cw * 0.85f, yy + ch * 0.85f, today ? k.onAcc : k.fg, k.tf, Paint.Align.CENTER, 0f);
                }
                return;
            }
            case 4: Gfx.fit(c, String.valueOf(d), "00", 0, 0, w * 0.6f, h * 0.86f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, DAY[wd], w, h * 0.3f, h * 0.2f, k.acc, Paint.Align.RIGHT, k.tf);
                Gfx.txt(c, MON[mo], w, h * 0.55f, h * 0.15f, k.fg, Paint.Align.RIGHT, k.tf);
                Gfx.txt(c, String.valueOf(y), w, h * 0.78f, h * 0.13f, k.dim, Paint.Align.RIGHT, k.mono); return;
            case 5: Gfx.fit(c, DAY[wd], "WEDNESDAY", 0, 0, w, h * 0.66f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, d + " " + MON[mo] + " " + y, 0, h * 0.9f, Math.min(h * 0.17f, k.dp(15f)), k.acc, Paint.Align.LEFT, k.mono); return;
            case 6: {
                String[] a = {DAY[wd].substring(0, 3), String.valueOf(d), MON[mo].substring(0, 3)};
                float rh = h / 3f;
                for (int j = 0; j < 3; j++) Gfx.fit(c, a[j], "000", 0, j * rh, w, (j + 1) * rh - gap, j == 1 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
                return;
            }
            case 7: {
                int wk = n.get(Calendar.WEEK_OF_YEAR);
                Gfx.fit(c, "W" + wk, "W00", 0, 0, w * 0.7f, h * 0.65f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.seg(c, 0, h * 0.72f, w, h * 0.84f, 52, wk / 52f, k.acc, off(k), k.dp(1.5f));
                Gfx.lab(c, k, "WEEK " + wk + " OF 52", 0, h, Paint.Align.LEFT); return;
            }
            case 8: {
                int q = mo / 3 + 1;
                Gfx.fit(c, "Q" + q, "Q0", 0, 0, w * 0.5f, h * 0.8f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                float s = Math.min(h * 0.2f, w * 0.4f / 6.4f);
                for (int j = 0; j < 3; j++) {
                    int mm = (q - 1) * 3 + j;
                    float x = w - 6.4f * s + j * (s * 2.2f);
                    c.drawRect(x, h * 0.22f, x + s * 2f, h * 0.22f + s * 2f, Gfx.fill(mm < mo ? k.fg : (mm == mo ? k.acc : off(k))));
                    Gfx.txt(c, MON[mm].substring(0, 3), x + s, h * 0.22f + s * 3.3f, s * 0.55f, k.dim, Paint.Align.CENTER, k.mono);
                }
                Gfx.lab(c, k, "QUARTER " + q + " OF " + y, 0, h, Paint.Align.LEFT); return;
            }
            case 9: {
                int doy = n.get(Calendar.DAY_OF_YEAR), tot = n.getActualMaximum(Calendar.DAY_OF_YEAR);
                float r = Math.min(w, h * 0.86f) / 2f, cx = w / 2f, cy = r;
                Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), (float) doy / tot, k.acc, off(k));
                Gfx.fit(c, String.valueOf(doy), "000", cx - r * 0.55f, cy - r * 0.3f, cx + r * 0.55f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, "OF " + tot, cx, cy + r * 0.5f, r * 0.17f, k.dim, Paint.Align.CENTER, k.mono);
                Gfx.lab(c, k, "DAY OF YEAR", cx, h, Paint.Align.CENTER); return;
            }
            case 10: Gfx.fit(c, MON[mo], "SEPTEMBER", 0, 0, w, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.seg(c, 0, h * 0.7f, w, h * 0.8f, dim(n), d / (float) dim(n), k.acc, off(k), k.dp(1.5f));
                Gfx.lab(c, k, y + "   " + (dim(n) - d) + " DAYS LEFT", 0, h, Paint.Align.LEFT); return;
            case 11: {
                int cols = 6, rows = 2;
                float mw = (w - gap * (cols - 1)) / cols, mh = (h - gap * (rows - 1)) / rows;
                for (int m = 0; m < 12; m++) {
                    Calendar f = Calendar.getInstance(); f.clear(); f.set(y, m, 1);
                    int fd = (f.get(Calendar.DAY_OF_WEEK) + 5) % 7, dmm = f.getActualMaximum(Calendar.DAY_OF_MONTH);
                    float ox = (m % cols) * (mw + gap), oy = (m / cols) * (mh + gap);
                    float ds = Math.min(mw / 7.5f, (mh * 0.8f) / 6.5f), r0 = ds * 0.36f;
                    Gfx.txt(c, MON[m].substring(0, 3), ox, oy + mh * 0.14f, Math.min(mh * 0.14f, k.dp(9f)), m == mo ? k.acc : k.dim, Paint.Align.LEFT, k.mono);
                    for (int day = 1; day <= dmm; day++) {
                        int idx = fd + day - 1;
                        boolean today = m == mo && day == d, past = m < mo || (m == mo && day < d);
                        c.drawCircle(ox + (idx % 7) * ds + ds / 2f, oy + mh * 0.2f + (idx / 7) * ds + ds / 2f, r0, Gfx.fill(today ? k.acc : (past ? k.fg : off(k))));
                    }
                }
                return;
            }
            case 12: {
                Calendar e = (Calendar) n.clone();
                int left = 0, work = 0;
                for (int day = d; day <= dim(n); day++) { e.set(Calendar.DAY_OF_MONTH, day); int dw = e.get(Calendar.DAY_OF_WEEK); left++; if (dw != 1 && dw != 7) work++; }
                Gfx.fit(c, String.valueOf(work), "00", 0, 0, w * 0.48f, h * 0.65f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, String.valueOf(left), "00", w * 0.55f, 0, w, h * 0.65f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "WORKDAYS LEFT", 0, h * 0.85f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
                Gfx.txt(c, "DAYS LEFT", w * 0.55f, h * 0.85f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
                Gfx.lab(c, k, "THIS MONTH", 0, h, Paint.Align.LEFT); return;
            }
            case 13: {
                Gfx.fit(c, String.valueOf(dim(n)), "00", 0, 0, w * 0.35f, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "DAYS IN " + MON[mo], w * 0.4f, h * 0.2f, Math.min(h * 0.13f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
                int dm = dim(n); float s = Math.min((w * 0.6f - gap * 9) / 10f, h * 0.12f);
                for (int j = 0; j < dm; j++) c.drawRect(w * 0.4f + (j % 10) * (s + gap), h * 0.3f + (j / 10) * (s + gap), w * 0.4f + (j % 10) * (s + gap) + s, h * 0.3f + (j / 10) * (s + gap) + s, Gfx.fill(j + 1 == d ? k.acc : (j + 1 < d ? k.fg : off(k))));
                return;
            }
            case 14: {
                float pw = Math.min(w, h * 0.95f * 0.85f), px = (w - pw) / 2f;
                c.drawRoundRect(new RectF(px, 0, px + pw, h * 0.94f), k.dp(8f), k.dp(8f), Gfx.fill(k.fg));
                c.drawRect(px, 0, px + pw, h * 0.22f, Gfx.fill(k.acc));
                Gfx.txt(c, MON[mo].substring(0, 3) + " " + y, px + pw / 2f, h * 0.16f, h * 0.13f, k.onAcc, Paint.Align.CENTER, k.mono);
                Gfx.fit(c, String.valueOf(d), "00", px + pw * 0.1f, h * 0.28f, px + pw * 0.9f, h * 0.72f, k.bg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, DAY[wd], px + pw / 2f, h * 0.87f, h * 0.11f, k.dim, Paint.Align.CENTER, k.mono);
                return;
            }
            case 15: {
                float rh = h / 7f;
                for (int j = 0; j < 7; j++) {
                    Calendar q = (Calendar) n.clone(); q.add(Calendar.DAY_OF_MONTH, j);
                    String lab = j == 0 ? "TODAY" : DAY[q.get(Calendar.DAY_OF_WEEK) - 1].substring(0, 3);
                    Gfx.txt(c, lab, 0, j * rh + rh * 0.78f, rh * 0.62f, j == 0 ? k.acc : k.fg, Paint.Align.LEFT, k.tf);
                    Gfx.txt(c, q.get(Calendar.DAY_OF_MONTH) + " " + MON[q.get(Calendar.MONTH)].substring(0, 3), w, j * rh + rh * 0.78f, rh * 0.55f, j == 0 ? k.acc : k.dim, Paint.Align.RIGHT, k.mono);
                    if (j < 6) c.drawRect(0, (j + 1) * rh - 1f, w, (j + 1) * rh, Gfx.fill(off(k)));
                }
                return;
            }
            case 16: {
                int[] v = {d, mo + 1};
                float s = Math.min((w - gap * 5) / 6f, h * 0.3f);
                String[] nm = {"DAY " + d, "MONTH " + (mo + 1)};
                for (int r = 0; r < 2; r++) {
                    int bits = r == 0 ? 5 : 4;
                    for (int b = 0; b < bits; b++) {
                        boolean on = ((v[r] >> (bits - 1 - b)) & 1) == 1;
                        float x = b * (s + gap) + (r == 0 ? 0 : s + gap), yy2 = h * 0.04f + r * (s + gap * 3);
                        c.drawCircle(x + s / 2f, yy2 + s / 2f, s / 2f, Gfx.fill(on ? k.acc : off(k)));
                    }
                    Gfx.txt(c, nm[r], w, h * 0.22f + r * (s + gap * 3), Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.RIGHT, k.mono);
                }
                Gfx.lab(c, k, "DATE IN BINARY", 0, h, Paint.Align.LEFT); return;
            }
            case 17: {
                int doy = n.get(Calendar.DAY_OF_YEAR);
                String[] a = {y + "-" + Gfx.two(mo + 1) + "-" + Gfx.two(d), Gfx.two(d) + "." + Gfx.two(mo + 1) + "." + y, Gfx.two(mo + 1) + "/" + Gfx.two(d) + "/" + y, "DAY " + doy};
                String[] l = {"ISO", "EU", "US", "ORD"};
                float rh = h / 4f;
                for (int j = 0; j < 4; j++) {
                    Gfx.txt(c, l[j], 0, j * rh + rh * 0.72f, rh * 0.42f, k.dim, Paint.Align.LEFT, k.mono);
                    Gfx.fit(c, a[j], "00.00.0000", w * 0.2f, j * rh + rh * 0.08f, w, (j + 1) * rh - rh * 0.1f, j == 0 ? k.acc : k.fg, k.mono, Paint.Align.RIGHT, 0f);
                }
                return;
            }
            case 18: {
                Gfx.txt(c, DAY[wd].substring(0, 3) + " " + d + " " + MON[mo].substring(0, 3) + " " + y, 0, h * 0.5f, h * 0.42f, k.fg, Paint.Align.LEFT, k.tf);
                int dw2 = dow(n); float s = Math.min(h * 0.22f, (w - gap * 6) / 7f);
                for (int j = 0; j < 7; j++) { float x = j * (s + gap); if (j == dw2) c.drawRect(x, h * 0.66f, x + s, h * 0.66f + s, Gfx.fill(k.acc)); else if (j < dw2) c.drawRect(x, h * 0.66f, x + s, h * 0.66f + s, Gfx.fill(k.fg)); else c.drawRect(x, h * 0.66f, x + s, h * 0.66f + s, Gfx.line(k.dim, k.dp(1.5f))); }
                return;
            }
            default: {
                int doy = n.get(Calendar.DAY_OF_YEAR), wk = Math.min(52, (doy - 1) / 7 + 1);
                int cols = 13, rows = 4;
                float s = Math.min((w - gap * (cols - 1)) / cols, (h * 0.8f - gap * (rows - 1)) / rows);
                for (int j = 0; j < 52; j++) c.drawRect((j % cols) * (s + gap), (j / cols) * (s + gap), (j % cols) * (s + gap) + s, (j / cols) * (s + gap) + s, Gfx.fill(j + 1 == wk ? k.acc : (j + 1 < wk ? k.fg : off(k))));
                Gfx.lab(c, k, "WEEK " + wk + " OF 52 IN " + y, 0, h, Paint.Align.LEFT);
            }
        }
    }

    // ----- device -----
    static void dev(Canvas c, float w, float h, Cfg k, int i) {
        int metric = i / 4, style = i % 4;
        float frac; String label, val, sub;
        switch (metric) {
            case 0: { int[] b = Dev.battery(k.ctx); frac = b[0] / 100f; label = "BATTERY"; val = b[0] + "%"; sub = b[2] == 1 ? "CHARGING" : (b[3] / 10f) + " C"; break; }
            case 1: { long[] s = Dev.storage(); int p = FMeter.pctOf(s); frac = p / 100f; label = "STORAGE"; val = p + "%"; sub = Dev.gb(s[0]) + " / " + Dev.gb(s[1]); break; }
            case 2: { long[] s = Dev.ram(k.ctx); int p = FMeter.pctOf(s); frac = p / 100f; label = "MEMORY"; val = p + "%"; sub = Dev.gb(s[0]) + " / " + Dev.gb(s[1]); break; }
            case 3: { long up = Dev.uptimeMs() / 60000L; frac = Math.min(1f, up / 4320f); label = "UPTIME"; val = up >= 1440 ? (up / 1440) + "D" : (up / 60) + "H"; sub = "OF 3 DAYS"; break; }
            default: { int[] b = Dev.battery(k.ctx); float t = b[3] / 10f; frac = Math.max(0f, Math.min(1f, (t - 10f) / 40f)); label = "TEMPERATURE"; val = String.format("%.1f", t); sub = "CELSIUS"; break; }
        }
        float gap = k.dp(3f);
        switch (style) {
            case 0: {
                float r = Math.min(h * 0.92f, w * 0.5f) / 2f * 2f, cx = r / 2f + k.dp(2f), cy = h / 2f;
                RectF o = new RectF(cx - r / 2f, cy - r / 2f, cx + r / 2f, cy + r / 2f);
                c.drawArc(o, 135f, 270f, false, Gfx.line(off(k), Math.max(5f, r * 0.11f)));
                c.drawArc(o, 135f, 270f * frac, false, Gfx.line(k.acc, Math.max(5f, r * 0.11f)));
                Gfx.fit(c, val, "100%", cx - r * 0.3f, cy - r * 0.16f, cx + r * 0.3f, cy + r * 0.16f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.fit(c, label, "TEMPERATURE", cx * 2f + k.dp(10f), h * 0.2f, w, h * 0.4f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, sub, cx * 2f + k.dp(10f), h * 0.65f, Math.min(h * 0.14f, k.dp(12f)), k.acc, Paint.Align.LEFT, k.mono);
                return;
            }
            case 1: {
                int n = 16; float bw = (w * 0.55f - gap * (n - 1)) / n;
                for (int j = 0; j < n; j++) {
                    float bh = h * (0.3f + 0.6f * j / n);
                    c.drawRect(j * (bw + gap), h * 0.9f - bh, j * (bw + gap) + bw, h * 0.9f, Gfx.fill(j < Math.round(frac * n) ? k.acc : off(k)));
                }
                Gfx.fit(c, val, "100%", w * 0.6f, 0, w, h * 0.55f, k.fg, k.tf, Paint.Align.RIGHT, 0f);
                Gfx.txt(c, sub, w, h * 0.72f, Math.min(h * 0.14f, k.dp(12f)), k.acc, Paint.Align.RIGHT, k.mono);
                Gfx.lab(c, k, label, w, h, Paint.Align.RIGHT);
                return;
            }
            case 2: {
                int cols = 20, rows = 5; float s = Math.min((w - gap * (cols - 1)) / cols, (h * 0.5f - gap * (rows - 1)) / rows);
                int lit = Math.round(frac * cols * rows);
                for (int j = 0; j < cols * rows; j++) {
                    int cc = j % rows == 0 ? j / rows : j / rows; int rr = j % rows;
                    c.drawCircle(cc * (s + gap) + s / 2f, h * 0.02f + rr * (s + gap) + s / 2f, s / 2f, Gfx.fill(j < lit ? k.acc : off(k)));
                }
                Gfx.fit(c, val, "100%", 0, h * 0.62f, w * 0.4f, h * 0.9f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, label + "  " + sub, w, h * 0.84f, Math.min(h * 0.13f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
                return;
            }
            default: {
                float t = h * 0.38f, b = h * 0.64f;
                c.drawRoundRect(new RectF(0, t, w, b), (b - t) / 2f, (b - t) / 2f, Gfx.fill(off(k)));
                c.drawRoundRect(new RectF(0, t, Math.max(b - t, w * frac), b), (b - t) / 2f, (b - t) / 2f, Gfx.fill(k.acc));
                Gfx.txt(c, label, 0, h * 0.28f, h * 0.2f, k.fg, Paint.Align.LEFT, k.tf);
                Gfx.txt(c, val, w, h * 0.28f, h * 0.24f, k.acc, Paint.Align.RIGHT, k.tf);
                Gfx.txt(c, sub, 0, h * 0.88f, Math.min(h * 0.14f, k.dp(12f)), k.dim, Paint.Align.LEFT, k.mono);
            }
        }
    }
}
