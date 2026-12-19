package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Launcher tiles. The taps are wired up in Zones.kt, these only draw the buttons. */
final class FQuick {
    private FQuick() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "ql_settings":
                grid(c, w, h, k, new String[] {"WIFI", "BLUETOOTH", "DISPLAY", "SOUND", "BATTERY", "STORAGE", "APPS", "SETTINGS"}, 4, 2);
                return true;
            case "ql_search": search(c, w, h, k); return true;
            case "ql_comm":
                grid(c, w, h, k, new String[] {"PHONE", "SMS", "CAMERA", "WEB"}, 4, 1);
                return true;
            case "ql_time":
                grid(c, w, h, k, new String[] {"ALARM", "TIMER", "CALENDAR", "DATE"}, 4, 1);
                return true;
            case "ql_panels":
                grid(c, w, h, k, new String[] {"INTERNET", "VOLUME", "NFC", "WIFI"}, 4, 1);
                return true;
            case "t_cam": camera(c, w, h, k); return true;
            case "t_wifi": wifi(c, w, h, k); return true;
            case "t_alarm": alarm(c, w, h, k); return true;
            case "t_dial": dial(c, w, h, k); return true;
            default: return false;
        }
    }

    static void grid(Canvas c, float w, float h, Cfg k, String[] names, int cols, int rows) {
        float gap = k.dp(5f);
        float tw = (w - (cols - 1) * gap) / cols, th = (h - (rows - 1) * gap) / rows;
        int base = Gfx.mix(k.bg, k.fg, 0.12f);
        for (int i = 0; i < names.length; i++) {
            int col = i % cols, row = i / cols;
            float l = col * (tw + gap), t = row * (th + gap);
            boolean hot = (i == 0);
            Gfx.rrect(c, l, t, l + tw, t + th, k.dp(3f), Gfx.fill(hot ? k.acc : base));
            Gfx.txt(c, String.valueOf(i + 1), l + k.dp(5f), t + k.dp(11f), k.dp(9f), hot ? k.onAcc : k.dim, Paint.Align.LEFT, k.mono);
            Gfx.fit(c, names[i], null, l + tw * 0.08f, t + th * 0.36f, l + tw * 0.92f, t + th * 0.84f,
                hot ? k.onAcc : k.fg, k.tf, Paint.Align.CENTER, 0f);
        }
    }

    static void search(Canvas c, float w, float h, Cfg k) {
        Gfx.rrect(c, k.dp(1f), k.dp(1f), w - k.dp(1f), h - k.dp(1f), k.dp(3f), Gfx.line(k.fg, k.dp(2f)));
        float r = h * 0.2f, cx = h * 0.5f, cy = h * 0.46f;
        Paint p = Gfx.line(k.acc, k.dp(2.5f));
        c.drawCircle(cx, cy, r, p);
        c.drawLine(cx + r * 0.7f, cy + r * 0.7f, cx + r * 1.7f, cy + r * 1.7f, p);
        Gfx.fit(c, "SEARCH", null, h * 1.05f, h * 0.22f, w * 0.6f, h * 0.78f, k.fg, k.tf, Paint.Align.LEFT, 0f);
    }

    static void tileBase(Canvas c, float w, float h, Cfg k) {
        float s = Math.min(w, h);
        Gfx.rrect(c, (w - s) / 2f, (h - s) / 2f, (w + s) / 2f, (h + s) / 2f, k.dp(4f), Gfx.fill(k.acc));
    }

    static void camera(Canvas c, float w, float h, Cfg k) {
        tileBase(c, w, h, k);
        float cx = w / 2f, cy = h / 2f, s = Math.min(w, h);
        Paint p = Gfx.line(k.onAcc, Math.max(1.5f, s * 0.07f));
        Gfx.rrect(c, cx - s * 0.32f, cy - s * 0.2f, cx + s * 0.32f, cy + s * 0.24f, s * 0.05f, p);
        c.drawCircle(cx, cy + s * 0.02f, s * 0.12f, p);
        c.drawRect(cx - s * 0.12f, cy - s * 0.3f, cx + s * 0.06f, cy - s * 0.2f, Gfx.fill(k.onAcc));
    }

    static void wifi(Canvas c, float w, float h, Cfg k) {
        tileBase(c, w, h, k);
        float cx = w / 2f, cy = h / 2f + Math.min(w, h) * 0.18f, s = Math.min(w, h);
        Paint p = Gfx.line(k.onAcc, Math.max(1.5f, s * 0.07f));
        for (int i = 1; i <= 3; i++) {
            float r = s * 0.13f * i;
            c.drawArc(new RectF(cx - r, cy - r, cx + r, cy + r), -135, 90, false, p);
        }
        c.drawCircle(cx, cy, s * 0.04f, Gfx.fill(k.onAcc));
    }

    static void alarm(Canvas c, float w, float h, Cfg k) {
        tileBase(c, w, h, k);
        float cx = w / 2f, cy = h / 2f + Math.min(w, h) * 0.03f, s = Math.min(w, h);
        Paint p = Gfx.line(k.onAcc, Math.max(1.5f, s * 0.07f));
        c.drawCircle(cx, cy, s * 0.24f, p);
        c.drawLine(cx, cy, cx, cy - s * 0.15f, p);
        c.drawLine(cx, cy, cx + s * 0.1f, cy + s * 0.05f, p);
        c.drawLine(cx - s * 0.3f, cy - s * 0.25f, cx - s * 0.2f, cy - s * 0.34f, p);
        c.drawLine(cx + s * 0.3f, cy - s * 0.25f, cx + s * 0.2f, cy - s * 0.34f, p);
    }

    static void dial(Canvas c, float w, float h, Cfg k) {
        tileBase(c, w, h, k);
        float cx = w / 2f, cy = h / 2f, s = Math.min(w, h);
        for (int r = 0; r < 4; r++) {
            for (int q = 0; q < 3; q++) {
                if (r == 3 && q != 1) continue;
                c.drawCircle(cx + (q - 1) * s * 0.2f, cy + (r - 1.5f) * s * 0.18f, s * 0.052f, Gfx.fill(k.onAcc));
            }
        }
    }
}
