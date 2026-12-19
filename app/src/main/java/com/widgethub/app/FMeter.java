package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Device meters in many shapes. Read-only displays. */
final class FMeter {
    private FMeter() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "me01": thermo(c, w, h, k); return true;
            case "me02": dotBatt(c, w, h, k); return true;
            case "me03": tank(c, w, h, k); return true;
            case "me04": tickRing(c, w, h, k); return true;
            case "me05": outline(c, w, h, k); return true;
            case "me06": dual(c, w, h, k); return true;
            case "me07": ascii(c, w, h, k); return true;
            case "me08": pie(c, w, h, k, false); return true;
            case "me09": blocks(c, w, h, k, false); return true;
            case "me10": twin(c, w, h, k); return true;
            case "me11": pie(c, w, h, k, true); return true;
            case "me12": blocks(c, w, h, k, true); return true;
            case "me13": sliders(c, w, h, k); return true;
            case "me14": dial(c, w, h, k); return true;
            case "me15": upRing(c, w, h, k); return true;
            case "me16": upDots(c, w, h, k); return true;
            case "me17": pill(c, w, h, k); return true;
            case "me18": devcard(c, w, h, k); return true;
            case "me19": screen(c, w, h, k); return true;
            case "me20": board(c, w, h, k); return true;
            default: return false;
        }
    }

    static final int RED = 0xFFFF3B30;
    static int bc(int p, Cfg k) { return p <= 20 ? RED : k.acc; }
    static int pctOf(long[] v) { return v[1] <= 0 ? 0 : (int) Math.min(100, v[0] * 100 / v[1]); }
    static float sm(float h, Cfg k) { return Math.min(h * 0.12f, k.dp(10f)); }
    static int track(Cfg k) { return Gfx.alpha(k.dim, 70); }

    static void thermo(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        float tw = Math.min(w * 0.22f, h * 0.2f), cx = tw, bulb = tw * 0.95f;
        float top = h * 0.02f, bot = h * 0.88f;
        Gfx.rrect(c, cx - tw / 2f, top, cx + tw / 2f, bot, tw / 2f, Gfx.line(k.fg, Math.max(2f, k.dp(2f))));
        c.drawCircle(cx, bot, bulb, Gfx.fill(bc(b[0], k)));
        float lvl = bot - (bot - top - tw) * b[0] / 100f;
        c.drawRect(cx - tw * 0.22f, lvl, cx + tw * 0.22f, bot, Gfx.fill(bc(b[0], k)));
        Gfx.fit(c, String.valueOf(b[0]), "100", cx + tw + k.dp(10f), 0, w, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, b[2] == 1 ? "CHARGING" : "BATTERY", cx + tw + k.dp(10f), h * 0.9f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void dotBatt(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        String s = String.valueOf(b[0]);
        int n = s.length();
        float cell = Math.min(w / (n * 6f - 1f), h * 0.86f / 7f);
        float x0 = (w - (n * 6f - 1f) * cell) / 2f;
        int off = Gfx.alpha(k.dim, 45);
        for (int i = 0; i < n; i++) FTime.dotDigit(c, x0 + i * 6f * cell, 0, cell, s.charAt(i) - '0', i % 2 == 0 ? k.fg : bc(b[0], k), off);
        Gfx.txt(c, b[2] == 1 ? "CHARGING" : "PERCENT", w / 2f, h, sm(h, k), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void tank(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        float l = w * 0.08f, r = w * 0.92f, t = h * 0.04f, bt = h * 0.94f;
        float lvl = bt - (bt - t) * b[0] / 100f;
        Path p = new Path();
        p.moveTo(l, bt);
        p.lineTo(l, lvl);
        int seg = 6;
        for (int i = 0; i < seg; i++) {
            float x0 = l + (r - l) * i / seg, x1 = l + (r - l) * (i + 1) / seg;
            p.quadTo((x0 + x1) / 2f, lvl + (i % 2 == 0 ? -1 : 1) * h * 0.05f, x1, lvl);
        }
        p.lineTo(r, bt);
        p.close();
        c.drawPath(p, Gfx.fill(Gfx.alpha(bc(b[0], k), 230)));
        Gfx.rrect(c, l, t, r, bt, k.dp(6f), Gfx.line(k.fg, Math.max(2f, k.dp(2f))));
        Gfx.fit(c, b[0] + "%", "100%", w * 0.25f, h * 0.3f, w * 0.75f, h * 0.7f, b[0] > 55 ? k.bg : k.fg, k.tf, Paint.Align.CENTER, 0f);
    }

    static void tickRing(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        float r = Math.min(w, h) / 2f * 0.96f, cx = w / 2f, cy = h / 2f;
        int n = 40;
        for (int i = 0; i < n; i++) {
            boolean on = i < Math.round(b[0] / 100f * n);
            float a = i * 360f / n;
            c.drawLine(Gfx.px(cx, r * 0.78f, a), Gfx.py(cy, r * 0.78f, a), Gfx.px(cx, r, a), Gfx.py(cy, r, a), Gfx.line(on ? bc(b[0], k) : track(k), Math.max(2f, r * 0.045f)));
        }
        Gfx.fit(c, String.valueOf(b[0]), "100", cx - r * 0.5f, cy - r * 0.32f, cx + r * 0.5f, cy + r * 0.32f, k.fg, k.tf, Paint.Align.CENTER, 0f);
    }

    static void outline(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        Gfx.fit(c, String.valueOf(b[0]), "100", 0, 0, w, h * 0.78f, k.fg, k.tf, Paint.Align.LEFT, Math.max(2f, k.dp(2f)));
        Gfx.fit(c, String.valueOf(b[0]), "100", 0, 0, w * b[0] / 100f > 0 ? w : w, h * 0.78f, Gfx.alpha(bc(b[0], k), 90), k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.86f, w * b[0] / 100f, h * 0.94f, Gfx.fill(bc(b[0], k)));
        c.drawRect(w * b[0] / 100f, h * 0.86f, w, h * 0.94f, Gfx.fill(track(k)));
    }

    static void dual(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        float r = Math.min(w * 0.5f, h) / 2f * 0.92f, cx = r + k.dp(2f), cy = h / 2f;
        Gfx.ring(c, cx, cy, r, Math.max(5f, r * 0.16f), b[0] / 100f, bc(b[0], k), track(k));
        Gfx.fit(c, String.valueOf(b[0]), "100", cx - r * 0.55f, cy - r * 0.3f, cx + r * 0.55f, cy + r * 0.3f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        float x = cx + r + k.dp(16f);
        float t = b[3] / 10f;
        Gfx.fit(c, String.format(java.util.Locale.US, "%.1f", t) + " C", "00.0 C", x, h * 0.1f, w, h * 0.5f, t >= 40f ? RED : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "TEMPERATURE", x, h * 0.62f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, String.format(java.util.Locale.US, "%.2f", b[4] / 1000f) + " V", x, h * 0.86f, Math.min(h * 0.16f, k.dp(14f)), k.acc, Paint.Align.LEFT, k.mono);
    }

    static void ascii(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        StringBuilder sb = new StringBuilder("[");
        int on = Math.round(b[0] / 10f);
        for (int i = 0; i < 10; i++) sb.append(i < on ? '#' : '.');
        sb.append("]");
        Gfx.fit(c, sb.toString(), "[##########]", 0, h * 0.06f, w, h * 0.5f, bc(b[0], k), k.mono, Paint.Align.LEFT, 0f);
        Gfx.fit(c, b[0] + "% " + (b[2] == 1 ? "CHARGING" : "DISCHARGING"), "100% DISCHARGING", 0, h * 0.6f, w, h * 0.9f, k.fg, k.mono, Paint.Align.LEFT, 0f);
    }

    static void pie(Canvas c, float w, float h, Cfg k, boolean ram) {
        long[] v = ram ? Dev.ram(k.ctx) : Dev.storage();
        int p = pctOf(v);
        float r = Math.min(w * 0.5f, h) / 2f * 0.94f, cx = r + k.dp(2f), cy = h / 2f;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        c.drawArc(o, -90, 360, true, Gfx.fill(track(k)));
        c.drawArc(o, -90, 360f * p / 100f, true, Gfx.fill(k.acc));
        if (ram) c.drawCircle(cx, cy, r * 0.58f, Gfx.fill(k.bg));
        float x = cx + r + k.dp(16f);
        Gfx.fit(c, p + "%", "100%", x, h * 0.04f, w, h * 0.46f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, (ram ? "RAM IN USE" : "STORAGE USED"), x, h * 0.62f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, Dev.gb(v[0]) + " / " + Dev.gb(v[1]), x, h * 0.88f, Math.min(h * 0.15f, k.dp(13f)), k.acc, Paint.Align.LEFT, k.mono);
    }

    static void blocks(Canvas c, float w, float h, Cfg k, boolean dots) {
        long[] v = dots ? Dev.ram(k.ctx) : Dev.storage();
        int p = pctOf(v);
        int cols = dots ? 10 : 20, rows = dots ? 10 : 5;
        float area = dots ? Math.min(w * 0.5f, h) : w;
        float cw = area / cols, ch = (dots ? h * 0.92f : h * 0.7f) / rows;
        float cell = Math.min(cw, ch);
        int lit = Math.round(p / 100f * cols * rows);
        for (int i = 0; i < cols * rows; i++) {
            float x = (i % cols) * cell, y = (i / cols) * cell;
            int col = i < lit ? k.acc : track(k);
            if (dots) c.drawCircle(x + cell / 2f, y + cell / 2f, cell * 0.38f, Gfx.fill(col));
            else c.drawRect(x, y, x + cell * 0.82f, y + cell * 0.82f, Gfx.fill(col));
        }
        if (dots) {
            float x = cell * cols + k.dp(16f);
            Gfx.fit(c, p + "%", "100%", x, h * 0.1f, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.txt(c, "RAM " + Dev.gb(v[0]) + " / " + Dev.gb(v[1]), x, h * 0.7f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        } else {
            Gfx.txt(c, "STORAGE " + p + "%  " + Dev.gb(v[0]) + " OF " + Dev.gb(v[1]), 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
        }
    }

    static void twin(Canvas c, float w, float h, Cfg k) {
        long[] s = Dev.storage(), r = Dev.ram(k.ctx);
        String[] nm = {"STORAGE", "RAM"};
        long[][] v = {s, r};
        for (int i = 0; i < 2; i++) {
            float t = i * h * 0.5f;
            int p = pctOf(v[i]);
            Gfx.txt(c, nm[i], 0, t + h * 0.14f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
            Gfx.txt(c, Dev.gb(v[i][0]) + " / " + Dev.gb(v[i][1]), w, t + h * 0.14f, sm(h, k), k.dim, Paint.Align.RIGHT, k.mono);
            c.drawRect(0, t + h * 0.2f, w, t + h * 0.42f, Gfx.fill(track(k)));
            c.drawRect(0, t + h * 0.2f, w * p / 100f, t + h * 0.42f, Gfx.fill(p >= 90 ? RED : k.acc));
            Gfx.txt(c, p + "%", w * Math.max(0.1f, p / 100f) - k.dp(4f), t + h * 0.385f, h * 0.17f, p > 20 ? k.onAcc : k.fg, Paint.Align.RIGHT, k.tf);
        }
    }

    static void sliders(Canvas c, float w, float h, Cfg k) {
        float[] v = Dev.volumes(k.ctx);
        String[] nm = {"MEDIA", "RING", "ALARM", "CALL"};
        float gap = w * 0.06f, bw = (w - gap * 3f) / 4f, top = 0, bot = h * 0.8f;
        for (int i = 0; i < 4; i++) {
            float x = i * (bw + gap);
            c.drawRect(x, top, x + bw, bot, Gfx.fill(track(k)));
            c.drawRect(x, bot - (bot - top) * v[i], x + bw, bot, Gfx.fill(i == 0 ? k.acc : k.fg));
            Gfx.txt(c, nm[i], x + bw / 2f, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
        }
    }

    static void dial(Canvas c, float w, float h, Cfg k) {
        float v = Dev.volumes(k.ctx)[0];
        float r = Math.min(w, h) / 2f * 0.88f, cx = w / 2f, cy = h / 2f;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        float sw = Math.max(6f, r * 0.14f);
        c.drawArc(o, 135, 270, false, Gfx.line(track(k), sw));
        c.drawArc(o, 135, 270f * v, false, Gfx.line(k.acc, sw));
        Gfx.fit(c, String.valueOf(Math.round(v * 100)), "100", cx - r * 0.5f, cy - r * 0.3f, cx + r * 0.5f, cy + r * 0.3f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, "MEDIA VOLUME", cx, cy + r * 0.85f, Math.min(r * 0.15f, k.dp(10f)), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void upRing(Canvas c, float w, float h, Cfg k) {
        long m = Dev.uptimeMs() / 60000L;
        float r = Math.min(w * 0.5f, h) / 2f * 0.92f, cx = r + k.dp(2f), cy = h / 2f;
        Gfx.ring(c, cx, cy, r, Math.max(5f, r * 0.16f), Math.min(1f, m / (7f * 1440f)), k.acc, track(k));
        Gfx.fit(c, String.valueOf(m / 1440), "00", cx - r * 0.5f, cy - r * 0.3f, cx + r * 0.5f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, "DAYS", cx, cy + r * 0.5f, r * 0.16f, k.dim, Paint.Align.CENTER, k.mono);
        float x = cx + r + k.dp(16f);
        Gfx.fit(c, ((m / 60) % 24) + "H " + Gfx.two((int) (m % 60)) + "M", "00H 00M", x, h * 0.2f, w, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "SINCE LAST REBOOT", x, h * 0.78f, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void upDots(Canvas c, float w, float h, Cfg k) {
        long m = Dev.uptimeMs() / 60000L;
        long hrs = m / 60;
        Gfx.fit(c, String.valueOf(hrs), "000", 0, 0, w * 0.55f, h * 0.62f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "HOURS UP", w, h * 0.3f, sm(h, k), k.dim, Paint.Align.RIGHT, k.mono);
        int days = (int) (m / 1440);
        float d = Math.min(h * 0.16f, (w - 13 * k.dp(3f)) / 14f);
        for (int i = 0; i < 14; i++) c.drawRect(i * (d + k.dp(3f)), h * 0.74f, i * (d + k.dp(3f)) + d, h * 0.74f + d, Gfx.fill(i < days ? k.acc : track(k)));
        Gfx.txt(c, "LAST 14 DAYS", 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void pill(Canvas c, float w, float h, Cfg k) {
        String n = Dev.net(k.ctx);
        boolean on = !n.equals("OFFLINE") && !n.equals("UNKNOWN");
        float ph = Math.min(h * 0.8f, w * 0.3f);
        float t = (h - ph) / 2f;
        Gfx.rrect(c, 0, t, w, t + ph, ph / 2f, Gfx.fill(on ? k.acc : track(k)));
        c.drawCircle(ph / 2f, t + ph / 2f, ph * 0.22f, Gfx.fill(on ? k.onAcc : k.dim));
        Gfx.fit(c, n, "ETHERNET", ph, t + ph * 0.2f, w - ph * 0.5f, t + ph * 0.8f, on ? k.onAcc : k.fg, k.tf, Paint.Align.LEFT, 0f);
    }

    static void devcard(Canvas c, float w, float h, Cfg k) {
        Gfx.txt(c, android.os.Build.MANUFACTURER.toUpperCase(java.util.Locale.US), 0, h * 0.14f, Math.min(h * 0.14f, k.dp(12f)), k.acc, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, android.os.Build.MODEL.toUpperCase(java.util.Locale.US), "GALAXY S24 ULTRA", 0, h * 0.2f, w, h * 0.64f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "ANDROID " + android.os.Build.VERSION.RELEASE + "  API " + android.os.Build.VERSION.SDK_INT, 0, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void screen(Canvas c, float w, float h, Cfg k) {
        android.util.DisplayMetrics dm = k.ctx.getResources().getDisplayMetrics();
        float aw = dm.widthPixels, ah = dm.heightPixels;
        float ar = Math.max(0.2f, aw / Math.max(1f, ah));
        float bh = h * 0.92f, bw = bh * ar;
        if (bw > w * 0.4f) { bw = w * 0.4f; bh = bw / ar; }
        Gfx.rrect(c, 0, (h - bh) / 2f, bw, (h + bh) / 2f, Math.max(4f, bw * 0.12f), Gfx.line(k.fg, Math.max(2f, k.dp(2f))));
        float x = bw + k.dp(14f);
        Gfx.fit(c, (int) aw + " x " + (int) ah, "0000 x 0000", x, h * 0.1f, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, dm.densityDpi + " DPI", x, h * 0.72f, Math.min(h * 0.16f, k.dp(13f)), k.acc, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "SCREEN", x, h, sm(h, k), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void board(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        int[] p = {b[0], pctOf(Dev.ram(k.ctx)), pctOf(Dev.storage())};
        String[] nm = {"BATT", "RAM", "DISK"};
        float r = Math.min(w / 3f, h) / 2f * 0.84f;
        for (int i = 0; i < 3; i++) {
            float cx = w * (i + 0.5f) / 3f, cy = h * 0.46f;
            Gfx.ring(c, cx, cy, r, Math.max(4f, r * 0.18f), p[i] / 100f, i == 0 ? bc(p[i], k) : k.acc, track(k));
            Gfx.fit(c, String.valueOf(p[i]), "100", cx - r * 0.55f, cy - r * 0.28f, cx + r * 0.55f, cy + r * 0.28f, k.fg, k.tf, Paint.Align.CENTER, 0f);
            Gfx.txt(c, nm[i], cx, h, sm(h, k), k.dim, Paint.Align.CENTER, k.mono);
        }
    }
}
