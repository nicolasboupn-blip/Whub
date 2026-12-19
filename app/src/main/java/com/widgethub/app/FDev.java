package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;

/** Device status faces: battery, storage, memory, volume, network. */
final class FDev {
    private FDev() {}

    static final int RED = 0xFFFF3B30;

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "batt_ring": battRing(c, w, h, k); return true;
            case "batt_bar": battBar(c, w, h, k); return true;
            case "batt_big": battBig(c, w, h, k); return true;
            case "batt_cells": battCells(c, w, h, k); return true;
            case "storage": storage(c, w, h, k); return true;
            case "ram": ram(c, w, h, k); return true;
            case "uptime": uptime(c, w, h, k); return true;
            case "devinfo": devinfo(c, w, h, k); return true;
            case "batt_temp": battTemp(c, w, h, k); return true;
            case "volumes": volumes(c, w, h, k); return true;
            case "net": net(c, w, h, k); return true;
            case "charge": charge(c, w, h, k); return true;
            case "screen": screen(c, w, h, k); return true;
            case "batt_gauge": battGauge(c, w, h, k); return true;
            default: return false;
        }
    }

    static int battColor(int pct, Cfg k) { return pct <= 20 ? RED : k.acc; }

    static String chargeText(int[] b) {
        if (b[2] == 0) return "ON BATTERY";
        if (b[1] == 4) return "WIRELESS";
        if (b[1] == 2) return "CHARGING USB";
        if (b[1] == 1) return "CHARGING AC";
        return "CHARGING";
    }

    static void battRing(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        float r = Math.min(w, h) / 2f * 0.9f, cx = w / 2f, cy = h / 2f;
        Gfx.ring(c, cx, cy, r, k.dp(9f), b[0] / 100f, battColor(b[0], k), Gfx.alpha(k.dim, 90));
        Gfx.fit(c, String.valueOf(b[0]), "000", cx - r * 0.62f, cy - r * 0.38f, cx + r * 0.62f, cy + r * 0.38f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        if (k.labels) Gfx.lab(c, k, b[2] == 1 ? "CHG" : "BATT", cx, cy + r * 0.62f, Paint.Align.CENTER);
    }

    static void battBar(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        Gfx.seg(c, 0, h * 0.08f, w * 0.74f, h * 0.92f, 20, b[0] / 100f, battColor(b[0], k), Gfx.alpha(k.dim, 80), k.dp(2f));
        Gfx.fit(c, b[0] + "%", "100%", w * 0.78f, 0, w, h, k.fg, k.tf, Paint.Align.RIGHT, 0f);
    }

    static void battBig(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        Gfx.fit(c, String.valueOf(b[0]), "00", 0, 0, w * 0.86f, h * 0.76f, b[0] <= 20 ? RED : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "%", w, h * 0.3f, h * 0.22f, k.dim, Paint.Align.RIGHT, k.mono);
        c.drawRect(0, h * 0.82f, w * (b[2] == 1 ? 0.6f : 0.25f), h * 0.82f + k.dp(3f), Gfx.fill(k.acc));
        Gfx.txt(c, chargeText(b), 0, h, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void battCells(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        float bw = Math.min(w * 0.5f, h * 0.55f), bh = h * 0.92f;
        float x = 0, y = h * 0.08f;
        float lw = k.dp(3f);
        Gfx.rrect(c, x + bw * 0.3f, 0, x + bw * 0.7f, y + lw, k.dp(1.5f), Gfx.fill(k.fg));
        Gfx.rrect(c, x + lw / 2f, y + lw / 2f, x + bw - lw / 2f, bh - lw / 2f, k.dp(4f), Gfx.line(k.fg, lw));
        int cells = 10, lit = Math.round(b[0] / 10f);
        float inset = lw * 1.8f;
        float ch = (bh - y - 2 * inset - (cells - 1) * k.dp(2f)) / cells;
        for (int i = 0; i < cells; i++) {
            float yy = bh - inset - (i + 1) * ch - i * k.dp(2f);
            c.drawRect(x + inset, yy, x + bw - inset, yy + ch, Gfx.fill(i < lit ? battColor(b[0], k) : Gfx.alpha(k.dim, 70)));
        }
        Gfx.fit(c, b[0] + "%", "100%", bw + k.dp(10f), h * 0.18f, w, h * 0.58f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, chargeText(b), bw + k.dp(10f), h * 0.8f, Math.min(h * 0.1f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void storage(Canvas c, float w, float h, Cfg k) {
        long[] s = Dev.storage();
        float f = s[1] > 0 ? (float) s[0] / s[1] : 0f;
        if (k.labels) Gfx.lab(c, k, "STORAGE", 0, h * 0.1f, Paint.Align.LEFT);
        Gfx.fit(c, Math.round(f * 100) + "%", "100%", 0, h * 0.16f, w * 0.5f, h * 0.66f, f > 0.9f ? RED : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, Dev.gb(s[0]) + " / " + Dev.gb(s[1]) + " GB", "000.0 / 000 GB", w * 0.42f, h * 0.3f, w, h * 0.5f, k.dim, k.mono, Paint.Align.RIGHT, 0f);
        Gfx.seg(c, 0, h * 0.74f, w, h, 40, f, f > 0.9f ? RED : k.acc, Gfx.alpha(k.dim, 80), k.dp(1.5f));
    }

    static void ram(Canvas c, float w, float h, Cfg k) {
        long[] m = Dev.ram(k.ctx);
        float f = m[1] > 0 ? (float) m[0] / m[1] : 0f;
        float r = Math.min(w, h) / 2f * 0.9f, cx = w / 2f, cy = h / 2f;
        Gfx.ring(c, cx, cy, r, k.dp(9f), f, f > 0.9f ? RED : k.acc, Gfx.alpha(k.dim, 90));
        Gfx.fit(c, Math.round(f * 100) + "%", "100%", cx - r * 0.62f, cy - r * 0.34f, cx + r * 0.62f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, Dev.gb(m[0]) + "/" + Dev.gb(m[1]) + "G", cx, cy + r * 0.52f, r * 0.2f, k.dim, Paint.Align.CENTER, k.mono);
    }

    static void uptime(Canvas c, float w, float h, Cfg k) {
        long s = Dev.uptimeMs() / 1000L;
        long d = s / 86400, hr = (s % 86400) / 3600, mi = (s % 3600) / 60;
        String t = d + "D " + Gfx.two((int) hr) + "H " + Gfx.two((int) mi) + "M";
        if (k.labels) Gfx.lab(c, k, "UPTIME", 0, h * 0.18f, Paint.Align.LEFT);
        Gfx.fit(c, t, "00D 00H 00M", 0, h * 0.26f, w, h, k.fg, k.tf, Paint.Align.LEFT, 0f);
    }

    static void row(Canvas c, Cfg k, String key, String val, float y, float rh, float w) {
        float sz = Math.min(rh * 0.7f, k.dp(13f));
        Gfx.txt(c, key, 0, y + rh * 0.78f, sz, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, val, w, y + rh * 0.78f, sz, k.fg, Paint.Align.RIGHT, k.mono);
        c.drawRect(0, y + rh - k.dp(0.5f), w, y + rh + k.dp(0.5f), Gfx.fill(Gfx.alpha(k.dim, 60)));
    }

    static void devinfo(Canvas c, float w, float h, Cfg k) {
        android.util.DisplayMetrics dm = k.ctx.getResources().getDisplayMetrics();
        String model = (Build.MANUFACTURER + " " + Build.MODEL).trim().toUpperCase();
        String[] keys = {"DEVICE", "ANDROID", "SDK", "SCREEN", "DENSITY"};
        String[] vals = {model, Build.VERSION.RELEASE, String.valueOf(Build.VERSION.SDK_INT),
            dm.widthPixels + "x" + dm.heightPixels, dm.densityDpi + " DPI"};
        float rh = h / 5f;
        for (int i = 0; i < 5; i++) row(c, k, keys[i], vals[i], i * rh, rh, w);
    }

    static void battTemp(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        float t = b[3] / 10f;
        float v = b[4] / 1000f;
        float half = h / 2f;
        Gfx.txt(c, "TEMP", 0, half * 0.5f, half * 0.34f, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, t + " C", "00.0 C", w * 0.22f, 0, w * 0.62f, half * 0.7f, t >= 40f ? RED : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, w * 0.66f, half * 0.2f, w, half * 0.6f, 10, Math.min(1f, t / 60f), t >= 40f ? RED : k.acc, Gfx.alpha(k.dim, 80), k.dp(1.5f));
        Gfx.txt(c, "VOLT", 0, half + half * 0.5f, half * 0.34f, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, v + " V", "0.00 V", w * 0.22f, half, w * 0.62f, half + half * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, w * 0.66f, half + half * 0.2f, w, half + half * 0.6f, 10, Math.max(0f, Math.min(1f, (v - 3.0f) / 1.4f)), k.acc, Gfx.alpha(k.dim, 80), k.dp(1.5f));
    }

    static void volumes(Canvas c, float w, float h, Cfg k) {
        float[] v = Dev.volumes(k.ctx);
        String[] n = {"MEDIA", "RING", "ALARM", "CALL"};
        float rh = h / 4f;
        for (int i = 0; i < 4; i++) {
            float y = i * rh;
            Gfx.txt(c, n[i], 0, y + rh * 0.7f, Math.min(rh * 0.55f, k.dp(12f)), k.dim, Paint.Align.LEFT, k.mono);
            Gfx.seg(c, w * 0.26f, y + rh * 0.2f, w * 0.86f, y + rh * 0.8f, 15, v[i], i == 0 ? k.acc : k.fg, Gfx.alpha(k.dim, 70), k.dp(1.5f));
            Gfx.txt(c, String.valueOf(Math.round(v[i] * 100)), w, y + rh * 0.7f, Math.min(rh * 0.55f, k.dp(12f)), k.fg, Paint.Align.RIGHT, k.mono);
        }
    }

    static void net(Canvas c, float w, float h, Cfg k) {
        String n = Dev.net(k.ctx);
        boolean off = n.equals("OFFLINE") || n.equals("UNKNOWN");
        if (k.labels) Gfx.lab(c, k, "NETWORK", 0, h * 0.12f, Paint.Align.LEFT);
        Gfx.fit(c, n, null, 0, h * 0.2f, w, h * 0.78f, off ? k.dim : k.fg, k.tf, Paint.Align.LEFT, 0f);
        c.drawRect(0, h * 0.86f, w * (off ? 0.12f : 0.5f), h * 0.86f + k.dp(3f), Gfx.fill(off ? RED : k.acc));
    }

    static void charge(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        Gfx.fit(c, chargeText(b), null, 0, 0, w * 0.72f, h, b[2] == 1 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, b[0] + "%", "100%", w * 0.76f, 0, w, h, k.dim, k.mono, Paint.Align.RIGHT, 0f);
    }

    static void screen(Canvas c, float w, float h, Cfg k) {
        android.util.DisplayMetrics dm = k.ctx.getResources().getDisplayMetrics();
        Gfx.fit(c, dm.widthPixels + " x " + dm.heightPixels, null, 0, 0, w * 0.7f, h, k.fg, k.mono, Paint.Align.LEFT, 0f);
        Gfx.fit(c, dm.densityDpi + " DPI", "000 DPI", w * 0.74f, h * 0.15f, w, h * 0.85f, k.acc, k.mono, Paint.Align.RIGHT, 0f);
    }

    static void battGauge(Canvas c, float w, float h, Cfg k) {
        int[] b = Dev.battery(k.ctx);
        float cx = w / 2f, cy = h * 0.92f;
        float r = Math.min(w / 2f, h * 0.86f) * 0.96f;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        c.drawArc(o, 180, 180, false, Gfx.line(Gfx.alpha(k.dim, 90), k.dp(10f)));
        c.drawArc(o, 180, 36, false, Gfx.line(RED, k.dp(10f)));
        for (int i = 0; i <= 10; i++) {
            float ang = -90 - 90 + i * 18f;
            float len = i % 5 == 0 ? 0.2f : 0.1f;
            c.drawLine(Gfx.px(cx, r * (0.82f - len), ang + 90), Gfx.py(cy, r * (0.82f - len), ang + 90),
                Gfx.px(cx, r * 0.82f, ang + 90), Gfx.py(cy, r * 0.82f, ang + 90), Gfx.line(k.fg, Math.max(1f, k.dp(1.2f))));
        }
        float needle = -90f + b[0] * 1.8f;
        Gfx.hand(c, cx, cy, needle, r * 0.78f, 0, k.dp(3f), k.acc);
        c.drawCircle(cx, cy, k.dp(6f), Gfx.fill(k.fg));
        Gfx.fit(c, b[0] + "%", "100%", cx - r * 0.45f, cy - r * 0.5f, cx + r * 0.45f, cy - r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f);
    }
}
