package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** RADIO category: UVB-76 "The Buzzer" on 4625 kHz. ra01..ra08. Codes: 7 sound toggle, 8 power. */
final class FRadio {
    private FRadio() {}

    static final int N = 8;
    static final int DARK = 0xFF05070D;
    static final int GREEN = 0xFF3DDC84, AMBER = 0xFFFFB020;

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "ra");
        if (i < 0 || i >= N) return false;
        run(c, w, h, k, i);
        return true;
    }

    static int ramp(float v, int acc) {
        v = Math.max(0f, Math.min(1f, v));
        if (v < 0.5f) return Gfx.mix(DARK, acc, v * 2f);
        return Gfx.mix(acc, 0xFFFFFFFF, (v - 0.5f) * 2f);
    }

    static int statusCol() {
        if (Radio.demo) return GREEN;
        if (!Radio.on) return 0xFF777777;
        return "LIVE".equals(Radio.status) ? GREEN : AMBER;
    }

    static String statusText() { return Radio.demo ? "LIVE" : Radio.status; }

    /** Waterfall, newest row on top. group = how many columns are merged into one cell. */
    static void wf(Canvas c, float l, float t, float r, float b, int rowsShown, int group, int acc) {
        byte[][] rows = Radio.rows();
        int cols = Radio.COLS / group;
        float cw = (r - l) / cols, rh = (b - t) / rowsShown;
        Paint p = new Paint();
        p.setStyle(Paint.Style.FILL);
        c.drawRect(l, t, r, b, Gfx.fill(DARK));
        for (int i = 0; i < rowsShown; i++) {
            float y0 = t + i * rh, y1 = (i == rowsShown - 1) ? b : t + (i + 1) * rh + 0.6f;
            for (int j = 0; j < cols; j++) {
                int m = 0;
                for (int g = 0; g < group; g++) m = Math.max(m, rows[i][j * group + g] & 255);
                if (m < 6) continue;
                p.setColor(ramp(m / 255f, acc));
                float x0 = l + j * cw, x1 = (j == cols - 1) ? r : l + (j + 1) * cw + 0.6f;
                c.drawRect(x0, y0, x1, y1, p);
            }
        }
        if (!Radio.on && !Radio.demo) {
            c.drawRect(l, t, r, b, Gfx.fill(Gfx.alpha(DARK, 150)));
        }
    }

    static void speaker(Canvas c, float cx, float cy, float s, int col, boolean muted) {
        Paint p = Gfx.fill(col);
        c.drawRect(cx - s * 0.6f, cy - s * 0.22f, cx - s * 0.28f, cy + s * 0.22f, p);
        Path pa = new Path();
        pa.moveTo(cx - s * 0.28f, cy - s * 0.22f); pa.lineTo(cx + s * 0.1f, cy - s * 0.55f);
        pa.lineTo(cx + s * 0.1f, cy + s * 0.55f); pa.lineTo(cx - s * 0.28f, cy + s * 0.22f); pa.close();
        c.drawPath(pa, p);
        if (muted) {
            Paint l = Gfx.line(col, Math.max(1.4f, s * 0.12f));
            c.drawLine(cx + s * 0.26f, cy - s * 0.3f, cx + s * 0.72f, cy + s * 0.3f, l);
            c.drawLine(cx + s * 0.26f, cy + s * 0.3f, cx + s * 0.72f, cy - s * 0.3f, l);
        } else {
            float bw = s * 0.09f;
            c.drawRect(cx + s * 0.26f, cy - s * 0.16f, cx + s * 0.26f + bw, cy + s * 0.16f, p);
            c.drawRect(cx + s * 0.46f, cy - s * 0.3f, cx + s * 0.46f + bw, cy + s * 0.3f, p);
            c.drawRect(cx + s * 0.66f, cy - s * 0.44f, cx + s * 0.66f + bw, cy + s * 0.44f, p);
        }
    }

    static void power(Canvas c, float cx, float cy, float s, int col) {
        Paint l = Gfx.line(col, Math.max(1.4f, s * 0.16f));
        l.setStrokeCap(Paint.Cap.ROUND);
        android.graphics.RectF o = new android.graphics.RectF(cx - s * 0.5f, cy - s * 0.5f, cx + s * 0.5f, cy + s * 0.5f);
        c.drawArc(o, -60f, 300f, false, l);
        c.drawLine(cx, cy - s * 0.62f, cx, cy - s * 0.05f, l);
    }

    static void dot(Canvas c, float x, float y, float r) {
        c.drawCircle(x, y, r, Gfx.fill(statusCol()));
    }

    static void head(Canvas c, Cfg k, float w, float y, boolean freq) {
        Gfx.txt(c, "UVB-76", 0f, y, k.dp(11f), k.fg, Paint.Align.LEFT, k.tf);
        if (freq) Gfx.txt(c, "4625 kHz USB", k.dp(52f), y, k.dp(8.5f), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, statusText(), w - k.dp(10f), y, k.dp(8.5f), statusCol(), Paint.Align.RIGHT, k.mono);
        dot(c, w - k.dp(3.5f), y - k.dp(3f), k.dp(2.6f));
    }

    static void pill(Canvas c, Cfg k, float l, float t, float r, float b, boolean on, int acc, int onAcc) {
        float rad = (b - t) / 2f;
        Gfx.rrect(c, l, t, r, b, rad, Gfx.fill(on ? acc : Gfx.alpha(k.fg, 28)));
    }

    static void run(Canvas c, float w, float h, Cfg k, int i) {
        float d = k.dp(1f);
        int acc = k.acc;
        boolean muted = Radio.muted && !Radio.demo;
        switch (i) {
            case 0: { // Waterfall 4x2 with two buttons
                head(c, k, w, 11f * d, true);
                float top = 16f * d, bot = h - 24f * d;
                wf(c, 0, top, w, bot, Radio.ROWS, 1, acc);
                float y0 = h - 19f * d, y1 = h;
                float mid = w / 2f - 3f * d;
                pill(c, k, 0, y0, mid, y1, !muted && (Radio.on || Radio.demo), acc, k.onAcc);
                pill(c, k, mid + 6f * d, y0, w, y1, Radio.on || Radio.demo, Gfx.alpha(GREEN, 255), 0xFF000000);
                int ic1 = (!muted && (Radio.on || Radio.demo)) ? k.onAcc : k.fg;
                speaker(c, mid * 0.28f, (y0 + y1) / 2f, 8f * d, ic1, muted);
                Gfx.txt(c, muted ? "MUTED" : "SOUND", mid * 0.52f, (y0 + y1) / 2f + 3f * d, 9f * d, ic1, Paint.Align.LEFT, k.mono);
                int ic2 = (Radio.on || Radio.demo) ? 0xFF05200F : k.fg;
                power(c, mid + 6f * d + (w - mid - 6f * d) * 0.28f, (y0 + y1) / 2f, 7f * d, ic2);
                Gfx.txt(c, (Radio.on || Radio.demo) ? "ON AIR" : "START", mid + 6f * d + (w - mid - 6f * d) * 0.5f, (y0 + y1) / 2f + 3f * d, 9f * d, ic2, Paint.Align.LEFT, k.mono);
                break;
            }
            case 1: { // Mute button 2x1
                speaker(c, w * 0.2f, h / 2f, Math.min(h * 0.34f, 14f * d), muted ? k.dim : acc, muted);
                Gfx.txt(c, muted ? "MUTED" : "LISTEN", w * 0.38f, h / 2f - 1f * d, 11f * d, k.fg, Paint.Align.LEFT, k.tf);
                Gfx.txt(c, "4625  " + statusText(), w * 0.38f, h / 2f + 10f * d, 8f * d, statusCol(), Paint.Align.LEFT, k.mono);
                break;
            }
            case 2: { // Mini waterfall 2x2
                head(c, k, w, 11f * d, false);
                wf(c, 0, 16f * d, w, h - 14f * d, 40, 2, acc);
                speaker(c, 8f * d, h - 6f * d, 6f * d, muted ? k.dim : k.fg, muted);
                Gfx.txt(c, "4625", w, h - 2f * d, 8.5f * d, k.dim, Paint.Align.RIGHT, k.mono);
                break;
            }
            case 3: { // Strip 4x1
                float sw = w * 0.66f;
                wf(c, 0, 0, sw, h, 14, 1, acc);
                float x = sw + 8f * d;
                Gfx.txt(c, "UVB-76", x, h / 2f - 2f * d, 11f * d, k.fg, Paint.Align.LEFT, k.tf);
                Gfx.txt(c, statusText() + (muted ? " - MUTED" : ""), x, h / 2f + 9f * d, 8f * d, statusCol(), Paint.Align.LEFT, k.mono);
                break;
            }
            case 4: { // Level ring 2x2
                float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) * 0.42f;
                Gfx.ring(c, cx, cy, r, 7f * d, Radio.on || Radio.demo ? Math.max(0.04f, Radio.level) : 0f, muted ? k.dim : acc, Gfx.alpha(k.fg, 30));
                speaker(c, cx - 2f * d, cy - 3f * d, 10f * d, muted ? k.dim : k.fg, muted);
                Gfx.txt(c, "4625", cx, cy + 15f * d, 9f * d, k.dim, Paint.Align.CENTER, k.mono);
                break;
            }
            case 5: { // Power 2x1
                boolean on = Radio.on || Radio.demo;
                float r = Math.min(h * 0.42f, 17f * d);
                c.drawCircle(r + 2f * d, h / 2f, r, Gfx.fill(on ? GREEN : Gfx.alpha(k.fg, 30)));
                power(c, r + 2f * d, h / 2f, r * 0.5f, on ? 0xFF05200F : k.fg);
                Gfx.txt(c, on ? "ON AIR" : "OFF", r * 2f + 12f * d, h / 2f - 1f * d, 11f * d, k.fg, Paint.Align.LEFT, k.tf);
                Gfx.txt(c, statusText(), r * 2f + 12f * d, h / 2f + 10f * d, 8f * d, statusCol(), Paint.Align.LEFT, k.mono);
                break;
            }
            case 6: { // Spectrum bars 4x2
                head(c, k, w, 11f * d, true);
                byte[][] rows = Radio.rows();
                int n = 48;
                float top = 18f * d, bot = h - 4f * d, gap = Math.max(1f, w / n * 0.22f), bw = (w - gap * (n - 1)) / n;
                for (int j = 0; j < n; j++) {
                    int a = Math.max(rows[0][j * 2] & 255, rows[0][j * 2 + 1] & 255);
                    float f = Math.max(0.05f, a / 255f);
                    float bh = (bot - top) * f, x0 = j * (bw + gap);
                    Gfx.rrect(c, x0, bot - bh, x0 + bw, bot, bw / 2f, Gfx.fill(f > 0.7f ? k.fg : acc));
                }
                break;
            }
            default: { // Dial 4x1
                float y = h * 0.62f;
                c.drawRect(0, y, w, y + 1f * d, Gfx.fill(Gfx.alpha(k.fg, 70)));
                for (int t = 0; t <= 20; t++) {
                    float x = w * t / 20f;
                    float len = (t % 5 == 0) ? 7f * d : 3.5f * d;
                    c.drawRect(x, y - len, x + 1f * d, y, Gfx.fill(Gfx.alpha(k.fg, t % 5 == 0 ? 160 : 90)));
                }
                float nx = w * 0.5f;
                c.drawRect(nx - 1f * d, y - 13f * d, nx + 1f * d, y + 6f * d, Gfx.fill(acc));
                Gfx.txt(c, "4625.0", 0f, h * 0.3f, 14f * d, k.fg, Paint.Align.LEFT, k.mono);
                Gfx.txt(c, "kHz USB  " + statusText(), w, h * 0.3f, 8.5f * d, statusCol(), Paint.Align.RIGHT, k.mono);
                if (h > 28f * d) speaker(c, w - 6f * d, h - 5f * d, 5f * d, muted ? k.dim : k.fg, muted);
                break;
            }
        }
    }
}
