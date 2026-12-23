package com.widgethub.app;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import java.util.Random;

/** MUSIC category: 40 widgets (mu01..mu40). Controls: 0 prev, 1 play/pause, 2 next, 4/5 volume. */
final class FMusic {
    private FMusic() {}

    static final int INK = 0xFF101010;
    static final int WHITE = 0xFFFFFFFF;

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "mu");
        if (i < 0 || i >= 40) return false;
        Music.Snap s = Music.snap();
        run(c, w, h, k, s, i);
        return true;
    }

    // ---- primitives -----------------------------------------------------------------------
    static void icon(Canvas c, int kind, float cx, float cy, float s, int col) {
        Paint p = Gfx.fill(col);
        Path pa = new Path();
        switch (kind) {
            case 0:
                pa.moveTo(cx + s * 0.55f, cy - s * 0.5f); pa.lineTo(cx + s * 0.55f, cy + s * 0.5f); pa.lineTo(cx - s * 0.3f, cy); pa.close();
                c.drawPath(pa, p);
                c.drawRect(cx - s * 0.62f, cy - s * 0.5f, cx - s * 0.4f, cy + s * 0.5f, p);
                break;
            case 1:
                pa.moveTo(cx - s * 0.38f, cy - s * 0.55f); pa.lineTo(cx - s * 0.38f, cy + s * 0.55f); pa.lineTo(cx + s * 0.62f, cy); pa.close();
                c.drawPath(pa, p);
                break;
            case 2:
                c.drawRect(cx - s * 0.5f, cy - s * 0.52f, cx - s * 0.14f, cy + s * 0.52f, p);
                c.drawRect(cx + s * 0.14f, cy - s * 0.52f, cx + s * 0.5f, cy + s * 0.52f, p);
                break;
            case 3:
                pa.moveTo(cx - s * 0.55f, cy - s * 0.5f); pa.lineTo(cx - s * 0.55f, cy + s * 0.5f); pa.lineTo(cx + s * 0.3f, cy); pa.close();
                c.drawPath(pa, p);
                c.drawRect(cx + s * 0.4f, cy - s * 0.5f, cx + s * 0.62f, cy + s * 0.5f, p);
                break;
            case 4:
                c.drawRect(cx - s * 0.55f, cy - s * 0.1f, cx + s * 0.55f, cy + s * 0.1f, p);
                break;
            case 5:
                c.drawRect(cx - s * 0.55f, cy - s * 0.1f, cx + s * 0.55f, cy + s * 0.1f, p);
                c.drawRect(cx - s * 0.1f, cy - s * 0.55f, cx + s * 0.1f, cy + s * 0.55f, p);
                break;
            default:
                break;
        }
    }

    static void pp(Canvas c, boolean playing, float cx, float cy, float s, int col) { icon(c, playing ? 2 : 1, cx, cy, s, col); }

    static void note(Canvas c, float cx, float cy, float s, int col) {
        Paint p = Gfx.fill(col);
        c.drawCircle(cx - s * 0.25f, cy + s * 0.35f, s * 0.22f, p);
        c.drawRect(cx - s * 0.06f, cy - s * 0.42f, cx + s * 0.08f, cy + s * 0.35f, p);
        Path f = new Path();
        f.moveTo(cx + s * 0.08f, cy - s * 0.42f); f.lineTo(cx + s * 0.42f, cy - s * 0.18f); f.lineTo(cx + s * 0.08f, cy - s * 0.02f); f.close();
        c.drawPath(f, p);
    }

    static void grad(Canvas c, float l, float t, float r, float b, float rad, float x0, float y0, float x1, float y1, int c0, int c1) {
        Paint p = Gfx.fill(WHITE);
        p.setShader(new LinearGradient(x0, y0, x1, y1, c0, c1, Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(l, t, r, b), rad, rad, p);
    }

    static void art(Canvas c, Cfg k, Music.Snap s, float x, float y, float w, float h, float rad) {
        if (w < 2f || h < 2f) return;
        Bitmap b = s.hasArt ? Music.artFit(s.art, Math.round(w), Math.round(h)) : null;
        if (b != null) {
            c.save();
            c.translate(x, y);
            Paint p = Gfx.fill(WHITE);
            p.setShader(new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            c.drawRoundRect(new RectF(0, 0, w, h), rad, rad, p);
            c.restore();
            return;
        }
        c.save();
        c.translate(x, y);
        grad(c, 0, 0, w, h, rad, 0, 0, w, h, Gfx.mix(s.tint, WHITE, 0.12f), Gfx.mix(s.tint, 0xFF000000, 0.62f));
        c.restore();
        note(c, x + w / 2f, y + h / 2f, Math.min(w, h) * 0.55f, Gfx.alpha(WHITE, 215));
    }

    static float padOf(Cfg k, float w, float h) {
        float p = k.bgStyle == 3 ? k.dp(4f) : k.dp(12f);
        if (p > 0.14f * (Math.min(w, h) + 2f * p)) p = 0.14f * Math.min(w, h) / 0.72f;
        return p;
    }

    /** Full widget rectangle, including the padding around the content box. */
    static RectF full(Cfg k, float w, float h) {
        float p = padOf(k, w, h);
        return new RectF(-p, -p, w + p, h + p);
    }

    static void bleed(Canvas c, Cfg k, float w, float h, Paint p) {
        RectF r = full(k, w, h);
        c.drawRoundRect(r, k.dp(k.radius), k.dp(k.radius), p);
    }

    static void bleedArt(Canvas c, Cfg k, Music.Snap s, float w, float h) {
        RectF r = full(k, w, h);
        float rw = r.right - r.left, rh = r.bottom - r.top, rad = k.dp(k.radius);
        Bitmap b = s.hasArt ? Music.artFit(s.art, Math.round(rw), Math.round(rh)) : null;
        c.save();
        c.translate(r.left, r.top);
        Paint p = Gfx.fill(WHITE);
        if (b != null) p.setShader(new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        else p.setShader(new LinearGradient(0, 0, rw, rh, Gfx.mix(s.tint, WHITE, 0.1f), Gfx.mix(s.tint, 0xFF000000, 0.65f), Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(0, 0, rw, rh), rad, rad, p);
        c.restore();
        if (b == null) note(c, w * 0.5f, h * 0.38f, Math.min(w, h) * 0.45f, Gfx.alpha(WHITE, 90));
    }

    static void scrim(Canvas c, Cfg k, float w, float h, int top, int bottom) {
        RectF r = full(k, w, h);
        c.save();
        Paint p = Gfx.fill(WHITE);
        p.setShader(new LinearGradient(0, r.top, 0, r.bottom, top, bottom, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, k.dp(k.radius), k.dp(k.radius), p);
        c.restore();
    }

    /** prev / play / next centred on the three tap zones (12.5%, 50%, 87.5% of the width). */
    static void ctrl(Canvas c, Cfg k, Music.Snap s, float w, float y, float r, int style, int ink, int accent, int onAccent) {
        float[] xs = {w * 0.125f, w * 0.5f, w * 0.875f};
        float ic = r * 0.5f;
        if (style == 2) {
            icon(c, 0, xs[0], y, ic, ink);
            pp(c, s.playing, xs[1], y, r * 0.62f, ink);
            icon(c, 3, xs[2], y, ic, ink);
            return;
        }
        if (style == 1) {
            for (int j = 0; j < 3; j += 2) c.drawCircle(xs[j], y, r * 0.86f, Gfx.line(Gfx.alpha(ink, 150), Math.max(1f, k.dp(1.2f))));
        }
        if (style == 3) {
            for (int j = 0; j < 3; j += 2) Gfx.rrect(c, xs[j] - r * 0.9f, y - r * 0.8f, xs[j] + r * 0.9f, y + r * 0.8f, r * 0.3f, Gfx.fill(Gfx.alpha(ink, 38)));
        }
        icon(c, 0, xs[0], y, ic, ink);
        icon(c, 3, xs[2], y, ic, ink);
        c.drawCircle(xs[1], y, r, Gfx.fill(accent));
        pp(c, s.playing, xs[1], y, r * 0.5f, onAccent);
    }

    static void eq(Canvas c, Music.Snap s, float x, float y, float w, float h, int n, int col, int hot) {
        float gap = Math.max(1f, w / n * 0.25f), bw = (w - gap * (n - 1)) / n;
        Random r = new Random(Music.hash(s.title) * 31L + (s.playing ? s.pos / 1000L : 0L));
        for (int i = 0; i < n; i++) {
            float f = s.playing ? 0.12f + 0.88f * r.nextFloat() : 0.1f;
            float bh = Math.max(bw, h * f), x0 = x + i * (bw + gap);
            Gfx.rrect(c, x0, y + h - bh, x0 + bw, y + h, bw / 2f, Gfx.fill(f > 0.72f ? hot : col));
        }
    }

    static void marquee(Canvas c, String text, float l, float t, float r, float b, float size, int col, Typeface tf, long shift) {
        Paint p = Gfx.fill(col);
        p.setTypeface(tf);
        p.setTextSize(size);
        float tw = p.measureText(text), y = (t + b) / 2f + size * 0.35f;
        c.save();
        c.clipRect(l, t, r, b);
        if (tw <= r - l) c.drawText(text, l, y, p);
        else {
            float gap = size * 2f;
            float off = shift % (long) (tw + gap);
            c.drawText(text, l - off, y, p);
            c.drawText(text, l - off + tw + gap, y, p);
        }
        c.restore();
    }

    static void texts(Canvas c, Cfg k, Music.Snap s, float l, float t, float r, float b, int tc, int sc) {
        Gfx.fit(c, s.title, null, l, t, r, t + (b - t) * 0.58f, tc, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, s.artist, null, l, t + (b - t) * 0.66f, r, b, sc, k.tf, Paint.Align.LEFT, 0f);
    }

    static void bar(Canvas c, Cfg k, Music.Snap s, float l, float t, float r, float b, int col) { FSchool.bar(c, k, l, t, r, b, s.frac, col); }

    static void times(Canvas c, Cfg k, Music.Snap s, float w, float y, float size, int col) {
        Gfx.txt(c, Music.mmss(s.pos), 0, y, size, col, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, s.dur > 0 ? Music.mmss(s.dur) : "--:--", w, y, size, col, Paint.Align.RIGHT, k.mono);
    }

    static float[] vol(Cfg k) {
        try { return Dev.volumes(k.ctx); } catch (Throwable t) { return new float[] {0.5f, 0, 0, 0}; }
    }

    // ---- the 40 faces ---------------------------------------------------------------------
    static void run(Canvas c, float w, float h, Cfg k, Music.Snap s, int i) {
        int acc = k.acc, onAcc = k.onAcc;
        float dp = k.dp(1f);
        switch (i) {
            case 0: { // 01 Transport Bar
                ctrl(c, k, s, w, h * 0.46f, h * 0.4f, 0, k.fg, acc, onAcc);
                bar(c, k, s, 0, h - 2.5f * dp, w, h, acc);
                break;
            }
            case 1: // 02 Mini Controls
                ctrl(c, k, s, w, h / 2f, h * 0.4f, 2, k.fg, acc, onAcc);
                break;
            case 2: { // 03 Play Ring
                float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) * 0.46f, sw = r * 0.14f;
                Gfx.ring(c, cx, cy, r - sw / 2f, sw, s.frac, acc, Gfx.alpha(k.dim, 70));
                pp(c, s.playing, cx, cy - r * 0.08f, r * 0.34f, k.fg);
                if (k.labels) Gfx.lab(c, k, s.playing ? "PLAYING" : "PAUSED", cx, cy + r * 0.52f, Paint.Align.CENTER);
                break;
            }
            case 3: { // 04 Play Pill
                Gfx.rrect(c, 0, 0, w, h, h / 2f, Gfx.fill(Gfx.alpha(k.dim, 60)));
                c.drawCircle(h / 2f, h / 2f, h * 0.5f, Gfx.fill(acc));
                pp(c, s.playing, h / 2f, h / 2f, h * 0.22f, onAcc);
                float tx = h * 1.15f;
                Gfx.fit(c, s.title, null, tx, h * 0.1f, w - h * 0.4f, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, tx, h * 0.6f, w - h * 0.4f, h * 0.92f, k.dim, k.tf, Paint.Align.LEFT, 0f);
                break;
            }
            case 4: case 5: { // 05 Skip Pad (2x2), 06 Triple Buttons (4x1)
                float g = k.dp(3f), rad = Math.min(h * 0.3f, k.dp(10f));
                Gfx.rrect(c, 0, 0, w * 0.25f - g, h, rad, Gfx.fill(Gfx.alpha(k.dim, 55)));
                Gfx.rrect(c, w * 0.25f, 0, w * 0.75f, h, rad, Gfx.fill(acc));
                Gfx.rrect(c, w * 0.75f + g, 0, w, h, rad, Gfx.fill(Gfx.alpha(k.dim, 55)));
                float is = Math.min(h * 0.17f, w * 0.06f) * (i == 4 ? 1.5f : 2.4f);
                icon(c, 0, w * 0.125f - g / 2f, h / 2f, is * 0.7f, k.fg);
                icon(c, 3, w * 0.875f + g / 2f, h / 2f, is * 0.7f, k.fg);
                pp(c, s.playing, w / 2f, i == 4 ? h * 0.4f : h / 2f, is, onAcc);
                if (i == 4) Gfx.fit(c, s.title, null, w * 0.3f, h * 0.66f, w * 0.7f, h * 0.84f, onAcc, k.tf, Paint.Align.CENTER, 0f);
                break;
            }
            case 6: case 7: { // 07 Next Track, 08 Previous Track (2x1)
                boolean next = i == 6;
                Gfx.rrect(c, 0, 0, w, h, h * 0.4f, Gfx.fill(Gfx.alpha(k.dim, 60)));
                float ix = next ? w * 0.78f : w * 0.22f;
                icon(c, next ? 3 : 0, ix, h / 2f, h * 0.32f, acc);
                Gfx.fit(c, next ? "NEXT" : "BACK", "NEXT", next ? w * 0.1f : w * 0.4f, h * 0.2f, next ? w * 0.6f : w * 0.9f, h * 0.8f, k.fg, k.tf, next ? Paint.Align.LEFT : Paint.Align.RIGHT, 0f);
                break;
            }
            case 8: { // 09 Volume Stepper
                float v = vol(k)[0], g = k.dp(3f), rad = h * 0.3f;
                Gfx.rrect(c, 0, 0, w * 0.2f, h, rad, Gfx.fill(Gfx.alpha(k.dim, 55)));
                Gfx.rrect(c, w * 0.8f, 0, w, h, rad, Gfx.fill(Gfx.alpha(k.dim, 55)));
                icon(c, 4, w * 0.1f, h / 2f, h * 0.3f, k.fg);
                icon(c, 5, w * 0.9f, h / 2f, h * 0.3f, k.fg);
                Gfx.seg(c, w * 0.25f, h * 0.2f, w * 0.75f, h * 0.8f, 16, v, acc, Gfx.alpha(k.dim, 70), g);
                break;
            }
            case 9: { // 10 Volume Knob
                float cx = w / 2f, cy = h * 0.46f, r = Math.min(w, h) * 0.36f, v = vol(k)[0], sw = r * 0.16f;
                RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
                Paint tr = Gfx.line(Gfx.alpha(k.dim, 80), sw);
                tr.setStrokeCap(Paint.Cap.ROUND);
                c.drawArc(o, 135f, 270f, false, tr);
                Paint va = Gfx.line(acc, sw);
                va.setStrokeCap(Paint.Cap.ROUND);
                if (v > 0.01f) c.drawArc(o, 135f, 270f * v, false, va);
                float a = 135f + 270f * v;
                c.drawCircle(cx, cy, r * 0.62f, Gfx.fill(Gfx.alpha(k.dim, 55)));
                c.drawLine(Gfx.px(cx, r * 0.18f, a + 90f), Gfx.py(cy, r * 0.18f, a + 90f), Gfx.px(cx, r * 0.55f, a + 90f), Gfx.py(cy, r * 0.55f, a + 90f), Gfx.line(k.fg, sw * 0.7f));
                icon(c, 4, w * 0.12f, h * 0.9f, h * 0.07f, k.dim);
                icon(c, 5, w * 0.88f, h * 0.9f, h * 0.07f, k.dim);
                Gfx.txt(c, Math.round(v * 100f) + "%", w / 2f, h * 0.94f, k.dp(10f), k.fg, Paint.Align.CENTER, k.mono);
                break;
            }
            default:
                run2(c, w, h, k, s, i);
        }
    }

    /** Shared bottom part of the 4x2 / 2x2 players: bar plus the three controls. */
    static void foot(Canvas c, Cfg k, Music.Snap s, float w, float h, int ink, int accent, int onAccent, boolean showBar, boolean times) {
        float dp = k.dp(1f);
        if (showBar) {
            float by = h * 0.575f;
            if (times) {
                float tw = k.dp(26f);
                Gfx.txt(c, Music.mmss(s.pos), 0, by + 3f * dp, 8f * dp, Gfx.alpha(ink, 170), Paint.Align.LEFT, k.mono);
                Gfx.txt(c, s.dur > 0 ? Music.mmss(s.dur) : "--:--", w, by + 3f * dp, 8f * dp, Gfx.alpha(ink, 170), Paint.Align.RIGHT, k.mono);
                FSchool.bar(c, k, tw, by - 1.5f * dp, w - tw, by + 1.5f * dp, s.frac, accent);
            } else {
                FSchool.bar(c, k, 0, by - 1.5f * dp, w, by + 1.5f * dp, s.frac, accent);
            }
        }
        ctrl(c, k, s, w, h * 0.82f, Math.min(h * 0.13f, 11f * dp), 0, ink, accent, onAccent);
    }

    static void run2(Canvas c, float w, float h, Cfg k, Music.Snap s, int i) {
        int acc = k.acc, onAcc = k.onAcc;
        float dp = k.dp(1f), th = h * 0.47f;
        switch (i) {
            case 10: { // 11 Now Playing classic
                art(c, k, s, 0, 0, th, th, th * 0.16f);
                texts(c, k, s, th + 8f * dp, 0, w, th, k.fg, k.dim);
                foot(c, k, s, w, h, k.fg, acc, onAcc, true, true);
                break;
            }
            case 11: { // 12 Vinyl
                float cx = th / 2f, cy = th / 2f, r = th / 2f;
                c.save();
                c.rotate((s.pos / 1000f) * 200f % 360f, cx, cy);
                c.drawCircle(cx, cy, r, Gfx.fill(0xFF0D0D0D));
                for (int g = 1; g <= 4; g++) c.drawCircle(cx, cy, r * (0.5f + g * 0.11f), Gfx.line(Gfx.alpha(WHITE, 16), Math.max(1f, dp * 0.6f)));
                art(c, k, s, cx - r * 0.5f, cy - r * 0.5f, r, r, r * 0.5f);
                c.drawCircle(cx, cy, r * 0.07f, Gfx.fill(0xFF0D0D0D));
                c.restore();
                RectF o = new RectF(cx - r * 0.82f, cy - r * 0.82f, cx + r * 0.82f, cy + r * 0.82f);
                c.drawArc(o, -60f, 40f, false, Gfx.line(Gfx.alpha(WHITE, 60), dp * 1.5f));
                c.drawArc(o, 120f, 40f, false, Gfx.line(Gfx.alpha(WHITE, 60), dp * 1.5f));
                texts(c, k, s, th + 8f * dp, 0, w, th, k.fg, k.dim);
                foot(c, k, s, w, h, k.fg, acc, onAcc, true, true);
                break;
            }
            case 12: { // 13 Glow
                scrim(c, k, w, h, Gfx.alpha(s.tint, 150), Gfx.alpha(s.tint, 18));
                for (int g = 3; g >= 1; g--) Gfx.rrect(c, -g * 2f * dp, -g * 2f * dp, th + g * 2f * dp, th + g * 2f * dp, th * 0.2f + g * 2f * dp, Gfx.fill(Gfx.alpha(s.tint, 26)));
                art(c, k, s, 0, 0, th, th, th * 0.16f);
                texts(c, k, s, th + 10f * dp, 0, w, th, WHITE, Gfx.alpha(WHITE, 180));
                foot(c, k, s, w, h, WHITE, WHITE, INK, true, false);
                break;
            }
            case 13: { // 14 Big Type
                Gfx.fit(c, s.title, null, 0, 0, w, th * 0.78f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, 0, th * 0.86f, w * 0.7f, th * 1.02f, acc, k.tf, Paint.Align.LEFT, 0f);
                foot(c, k, s, w, h, k.fg, acc, onAcc, true, false);
                break;
            }
            case 14: { // 15 Cover Fill
                bleedArt(c, k, s, w, h);
                scrim(c, k, w, h, Gfx.alpha(0xFF000000, 70), Gfx.alpha(0xFF000000, 215));
                texts(c, k, s, 0, th * 0.3f, w, th * 1.05f, WHITE, Gfx.alpha(WHITE, 190));
                foot(c, k, s, w, h, WHITE, WHITE, INK, true, false);
                break;
            }
            case 15: { // 16 Equalizer
                eq(c, s, 0, 0, th * 1.3f, th, 9, Gfx.alpha(acc, 130), acc);
                texts(c, k, s, th * 1.3f + 10f * dp, 0, w, th, k.fg, k.dim);
                foot(c, k, s, w, h, k.fg, acc, onAcc, true, true);
                break;
            }
            case 16: { // 17 Cassette
                float cw = th * 1.6f, bh = th;
                Gfx.rrect(c, 0, 0, cw, bh, 4f * dp, Gfx.fill(Gfx.mix(s.tint, 0xFF000000, 0.45f)));
                Gfx.rrect(c, cw * 0.08f, bh * 0.1f, cw * 0.92f, bh * 0.52f, 2f * dp, Gfx.fill(0xFFEFE8D8));
                Gfx.rrect(c, cw * 0.08f, bh * 0.1f, cw * 0.92f, bh * 0.2f, 2f * dp, Gfx.fill(s.tint));
                Gfx.fit(c, s.title, null, cw * 0.12f, bh * 0.26f, cw * 0.88f, bh * 0.48f, INK, k.mono, Paint.Align.LEFT, 0f);
                Gfx.rrect(c, cw * 0.22f, bh * 0.56f, cw * 0.78f, bh * 0.9f, bh * 0.17f, Gfx.fill(0xFF1A1A1A));
                float ly = bh * 0.73f, lr = bh * 0.1f + (1f - s.frac) * bh * 0.08f, rr = bh * 0.1f + s.frac * bh * 0.08f;
                c.drawCircle(cw * 0.36f, ly, lr, Gfx.fill(0xFFD8D8D8));
                c.drawCircle(cw * 0.64f, ly, rr, Gfx.fill(0xFFD8D8D8));
                c.drawCircle(cw * 0.36f, ly, bh * 0.05f, Gfx.fill(0xFF1A1A1A));
                c.drawCircle(cw * 0.64f, ly, bh * 0.05f, Gfx.fill(0xFF1A1A1A));
                texts(c, k, s, cw + 10f * dp, 0, w, th, k.fg, k.dim);
                foot(c, k, s, w, h, k.fg, acc, onAcc, true, true);
                break;
            }
            case 17: { // 18 Retro LCD
                int lcd = 0xFFB9D79B, ink = 0xFF1B2A12;
                Gfx.rrect(c, 0, 0, w, th, 4f * dp, Gfx.fill(lcd));
                Gfx.rrect(c, 0, 0, w, th, 4f * dp, Gfx.line(Gfx.alpha(INK, 90), dp));
                pp(c, s.playing, 9f * dp, th * 0.3f, 4.5f * dp, ink);
                Gfx.txt(c, Music.mmss(s.pos) + (s.dur > 0 ? " / " + Music.mmss(s.dur) : ""), 18f * dp, th * 0.3f + 3.5f * dp, 10f * dp, ink, Paint.Align.LEFT, k.mono);
                marquee(c, (s.title + " - " + s.artist).toUpperCase(), 6f * dp, th * 0.55f, w - 6f * dp, th * 0.92f, 11f * dp, ink, k.mono, s.pos / 1000L * 5L);
                foot(c, k, s, w, h, k.fg, acc, onAcc, true, false);
                break;
            }
            case 18: { // 19 Neon
                String t = s.title;
                for (int g = 3; g >= 1; g--) Gfx.fit(c, t, null, 0, 0, w, th * 0.72f, Gfx.alpha(s.tint, 40 + (4 - g) * 12), k.tf, Paint.Align.LEFT, g * 2.6f * dp);
                Gfx.fit(c, t, null, 0, 0, w, th * 0.72f, Gfx.mix(s.tint, WHITE, 0.82f), k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, 0, th * 0.82f, w * 0.7f, th * 1.02f, Gfx.alpha(s.tint, 230), k.tf, Paint.Align.LEFT, 0f);
                foot(c, k, s, w, h, k.fg, s.tint, INK, true, false);
                break;
            }
            case 19: { // 20 Art Ring
                float r = th * 0.5f, sw = 3f * dp;
                Gfx.ring(c, r, r, r - sw / 2f, sw, s.frac, acc, Gfx.alpha(k.dim, 70));
                art(c, k, s, sw + 1.5f * dp, sw + 1.5f * dp, th - 2f * (sw + 1.5f * dp), th - 2f * (sw + 1.5f * dp), th);
                texts(c, k, s, th + 9f * dp, 0, w - k.dp(40f), th, k.fg, k.dim);
                Gfx.txt(c, Music.mmss(s.pos), w, th * 0.45f, 11f * dp, k.fg, Paint.Align.RIGHT, k.mono);
                Gfx.txt(c, s.dur > 0 ? Music.mmss(s.dur) : "--:--", w, th * 0.8f, 8f * dp, k.dim, Paint.Align.RIGHT, k.mono);
                foot(c, k, s, w, h, k.fg, acc, onAcc, false, false);
                break;
            }
            case 20: { // 21 Receipt
                int paper = 0xFFF1EEE3, ink = 0xFF1A1A1A;
                Gfx.rrect(c, 0, 0, w, h, 4f * dp, Gfx.fill(paper));
                Gfx.txt(c, "* * NOW PLAYING * *", w / 2f, 8f * dp, 8f * dp, Gfx.alpha(ink, 150), Paint.Align.CENTER, k.mono);
                Gfx.fit(c, s.title, null, 6f * dp, 13f * dp, w - 6f * dp, 27f * dp, ink, k.mono, Paint.Align.CENTER, 0f);
                Gfx.fit(c, s.artist, null, w * 0.15f, 29f * dp, w * 0.85f, 38f * dp, Gfx.alpha(ink, 170), k.mono, Paint.Align.CENTER, 0f);
                for (float x = 6f * dp; x < w - 6f * dp; x += 6f * dp) c.drawRect(x, 42f * dp, x + 3f * dp, 43f * dp, Gfx.fill(Gfx.alpha(ink, 110)));
                Gfx.txt(c, Music.mmss(s.pos), 6f * dp, 52f * dp, 8f * dp, ink, Paint.Align.LEFT, k.mono);
                Gfx.txt(c, s.dur > 0 ? Music.mmss(s.dur) : "--:--", w - 6f * dp, 52f * dp, 8f * dp, ink, Paint.Align.RIGHT, k.mono);
                FSchool.bar(c, k, 34f * dp, 49f * dp, w - 34f * dp, 52f * dp, s.frac, ink);
                ctrl(c, k, s, w, h * 0.84f, Math.min(h * 0.12f, 10f * dp), 0, ink, ink, paper);
                break;
            }
            case 21: { // 22 Color Block
                Paint p = Gfx.fill(s.tint);
                bleed(c, k, w, h, p);
                texts(c, k, s, 0, 0, w, th, INK, Gfx.alpha(INK, 170));
                foot(c, k, s, w, h, INK, INK, s.tint, true, true);
                break;
            }
            case 22: { // 23 Time Big
                Gfx.fit(c, Music.mmss(s.pos), "0:00", 0, 0, w * 0.46f, th, k.fg, k.tf, Paint.Align.LEFT, 0f);
                texts(c, k, s, w * 0.5f, th * 0.05f, w, th * 1.0f, k.fg, k.dim);
                foot(c, k, s, w, h, k.fg, acc, onAcc, true, false);
                break;
            }
            case 23: { // 24 Console
                Gfx.rrect(c, 0, 0, w, th, 5f * dp, Gfx.fill(Gfx.alpha(k.dim, 50)));
                if (s.playing) c.drawCircle(8f * dp, 8f * dp, 2.2f * dp, Gfx.fill(acc));
                Gfx.fit(c, s.title, null, 15f * dp, 3f * dp, w * 0.74f, th * 0.58f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, 15f * dp, th * 0.64f, w * 0.74f, th * 0.92f, k.dim, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, Music.mmss(s.pos), w - 6f * dp, th * 0.45f, 10f * dp, k.fg, Paint.Align.RIGHT, k.mono);
                Gfx.txt(c, s.dur > 0 ? Music.mmss(s.dur) : "--:--", w - 6f * dp, th * 0.82f, 8f * dp, k.dim, Paint.Align.RIGHT, k.mono);
                float g = 3f * dp, by0 = h * 0.58f, rad = 7f * dp;
                Gfx.rrect(c, 0, by0, w * 0.25f - g, h, rad, Gfx.fill(Gfx.alpha(k.dim, 60)));
                Gfx.rrect(c, w * 0.25f, by0, w * 0.75f, h, rad, Gfx.fill(acc));
                Gfx.rrect(c, w * 0.75f + g, by0, w, h, rad, Gfx.fill(Gfx.alpha(k.dim, 60)));
                float cy = (by0 + h) / 2f;
                icon(c, 0, w * 0.125f - g / 2f, cy, 7f * dp, k.fg);
                pp(c, s.playing, w * 0.5f, cy, 8.5f * dp, onAcc);
                icon(c, 3, w * 0.875f + g / 2f, cy, 7f * dp, k.fg);
                break;
            }
            case 24: { // 25 Waveform (tap = play/pause)
                Gfx.fit(c, s.title, null, 0, 0, w * 0.68f, h * 0.3f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, 0, h * 0.34f, w * 0.5f, h * 0.46f, k.dim, k.tf, Paint.Align.LEFT, 0f);
                pp(c, s.playing, w - 8f * dp, 8f * dp, 6f * dp, acc);
                Gfx.txt(c, Music.mmss(s.pos) + " / " + (s.dur > 0 ? Music.mmss(s.dur) : "--:--"), w - 18f * dp, 10f * dp, 9f * dp, k.dim, Paint.Align.RIGHT, k.mono);
                wave(c, s, 0, h * 0.5f, w, h * 0.5f, 56, acc, Gfx.alpha(k.dim, 110));
                break;
            }
            default:
                run3(c, w, h, k, s, i);
        }
    }

    static void wave(Canvas c, Music.Snap s, float x, float y, float w, float h, int n, int on, int off) {
        Random r = new Random(Music.hash(s.title));
        float gap = Math.max(1f, w / n * 0.3f), bw = (w - gap * (n - 1)) / n, prev = 0.5f;
        for (int j = 0; j < n; j++) {
            prev = prev * 0.45f + r.nextFloat() * 0.55f;
            float f = 0.14f + 0.86f * prev;
            float bh = h * f, x0 = x + j * (bw + gap), mid = y + h / 2f;
            Gfx.rrect(c, x0, mid - bh / 2f, x0 + bw, mid + bh / 2f, bw / 2f, Gfx.fill((j + 0.5f) / n <= s.frac ? on : off));
        }
    }

    static void run3(Canvas c, float w, float h, Cfg k, Music.Snap s, int i) {
        int acc = k.acc, onAcc = k.onAcc;
        float dp = k.dp(1f);
        switch (i) {
            case 25: { // 26 Cover Tile
                bleedArt(c, k, s, w, h);
                scrim(c, k, w, h, Gfx.alpha(0xFF000000, 40), Gfx.alpha(0xFF000000, 200));
                Gfx.fit(c, s.title, null, 0, 0, w, h * 0.22f, WHITE, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, 0, h * 0.26f, w * 0.8f, h * 0.38f, Gfx.alpha(WHITE, 190), k.tf, Paint.Align.LEFT, 0f);
                ctrl(c, k, s, w, h * 0.82f, Math.min(h * 0.14f, 11f * dp), 0, WHITE, WHITE, INK);
                break;
            }
            case 26: { // 27 Round Record (tap = play/pause)
                float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) / 2f;
                c.save();
                c.rotate((s.pos / 1000f) * 200f % 360f, cx, cy);
                c.drawCircle(cx, cy, r, Gfx.fill(0xFF0D0D0D));
                for (int g = 1; g <= 6; g++) c.drawCircle(cx, cy, r * (0.5f + g * 0.075f), Gfx.line(Gfx.alpha(WHITE, 15), Math.max(1f, dp * 0.6f)));
                art(c, k, s, cx - r * 0.38f, cy - r * 0.38f, r * 0.76f, r * 0.76f, r * 0.38f);
                c.drawCircle(cx, cy, r * 0.06f, Gfx.fill(0xFF0D0D0D));
                c.restore();
                RectF o = new RectF(cx - r * 0.86f, cy - r * 0.86f, cx + r * 0.86f, cy + r * 0.86f);
                c.drawArc(o, -65f, 45f, false, Gfx.line(Gfx.alpha(WHITE, 55), dp * 2f));
                c.drawArc(o, 115f, 45f, false, Gfx.line(Gfx.alpha(WHITE, 55), dp * 2f));
                if (!s.playing) {
                    c.drawCircle(cx, cy, r * 0.22f, Gfx.fill(Gfx.alpha(0xFF000000, 150)));
                    icon(c, 1, cx, cy, r * 0.12f, WHITE);
                }
                break;
            }
            case 27: { // 28 Title Card
                Gfx.wrap(c, s.title, 0, 0, w, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, k.dp(22f));
                Gfx.fit(c, s.artist, null, 0, h * 0.51f, w * 0.85f, h * 0.62f, acc, k.tf, Paint.Align.LEFT, 0f);
                ctrl(c, k, s, w, h * 0.84f, Math.min(h * 0.13f, 10f * dp), 0, k.fg, acc, onAcc);
                break;
            }
            case 28: { // 29 Mini Player
                float a = h * 0.34f;
                art(c, k, s, 0, 0, a, a, a * 0.18f);
                Gfx.fit(c, s.title, null, a + 6f * dp, 0, w, a * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, a + 6f * dp, a * 0.62f, w, a, k.dim, k.tf, Paint.Align.LEFT, 0f);
                FSchool.bar(c, k, 0, h * 0.5f, w, h * 0.5f + 3f * dp, s.frac, acc);
                ctrl(c, k, s, w, h * 0.8f, Math.min(h * 0.13f, 10f * dp), 0, k.fg, acc, onAcc);
                break;
            }
            case 29: { // 30 Ring Time (tap = play/pause)
                float cx = w / 2f, cy = h / 2f, r = Math.min(w, h) * 0.46f, sw = r * 0.14f;
                Gfx.ring(c, cx, cy, r - sw / 2f, sw, s.frac, acc, Gfx.alpha(k.dim, 70));
                String left = s.dur > 0 ? "-" + Music.mmss(s.dur - s.pos) : Music.mmss(s.pos);
                Gfx.fit(c, left, "-0:00", cx - r * 0.62f, cy - r * 0.42f, cx + r * 0.62f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.fit(c, s.title, null, cx - r * 0.6f, cy + r * 0.3f, cx + r * 0.6f, cy + r * 0.52f, k.dim, k.tf, Paint.Align.CENTER, 0f);
                break;
            }
            case 30: { // 31 Gradient Tile
                scrim(c, k, w, h, Gfx.alpha(s.tint, 235), Gfx.mix(s.tint, 0xFF000000, 0.7f));
                Gfx.wrap(c, s.title, 0, 0, w, h * 0.46f, WHITE, k.tf, Paint.Align.LEFT, k.dp(20f));
                Gfx.fit(c, s.artist, null, 0, h * 0.48f, w * 0.85f, h * 0.6f, Gfx.alpha(WHITE, 200), k.tf, Paint.Align.LEFT, 0f);
                ctrl(c, k, s, w, h * 0.84f, Math.min(h * 0.13f, 10f * dp), 0, WHITE, WHITE, INK);
                break;
            }
            case 31: { // 32 Pixel Art (tap = play/pause)
                int n = 12;
                int[] px = Music.pixels(s, n);
                float cell = Math.min(w, h) / n, ox = (w - cell * n) / 2f, oy = (h - cell * n) / 2f, g = Math.max(0.6f, cell * 0.09f);
                for (int y = 0; y < n; y++) for (int x = 0; x < n; x++)
                    Gfx.rrect(c, ox + x * cell + g, oy + y * cell + g, ox + (x + 1) * cell - g, oy + (y + 1) * cell - g, cell * 0.18f, Gfx.fill(px[y * n + x]));
                if (!s.playing) {
                    c.drawCircle(w / 2f, h / 2f, Math.min(w, h) * 0.2f, Gfx.fill(Gfx.alpha(0xFF000000, 150)));
                    icon(c, 1, w / 2f, h / 2f, Math.min(w, h) * 0.11f, WHITE);
                }
                break;
            }
            case 32: { // 33 Spectrum Tile (tap = play/pause)
                Gfx.fit(c, s.title, null, 0, 0, w, h * 0.2f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, 0, h * 0.23f, w * 0.7f, h * 0.33f, k.dim, k.tf, Paint.Align.LEFT, 0f);
                eq(c, s, 0, h * 0.42f, w, h * 0.58f, 11, Gfx.alpha(acc, 140), acc);
                break;
            }
            case 33: { // 34 Big Initial
                String ch = s.title.length() > 0 ? s.title.substring(0, 1).toUpperCase() : "?";
                Gfx.fit(c, ch, "M", 0, 0, w, h * 0.52f, Gfx.alpha(s.tint, 235), k.tf, Paint.Align.CENTER, 0f);
                Gfx.fit(c, s.title, null, 0, h * 0.54f, w, h * 0.64f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.fit(c, s.artist, null, w * 0.1f, h * 0.65f, w * 0.9f, h * 0.72f, k.dim, k.tf, Paint.Align.CENTER, 0f);
                ctrl(c, k, s, w, h * 0.87f, Math.min(h * 0.11f, 9f * dp), 0, k.fg, acc, onAcc);
                break;
            }
            case 34: { // 35 Time Left (tap = play/pause)
                if (k.labels) Gfx.lab(c, k, s.playing ? "TIME LEFT" : "PAUSED", 0, 9f * dp, Paint.Align.LEFT);
                String left = s.dur > 0 ? "-" + Music.mmss(s.dur - s.pos) : Music.mmss(s.pos);
                Gfx.fit(c, left, "-0:00", 0, 14f * dp, w, h * 0.66f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                FSchool.bar(c, k, 0, h * 0.72f, w, h * 0.72f + 3f * dp, s.frac, acc);
                Gfx.fit(c, s.title, null, 0, h * 0.8f, w, h, k.dim, k.tf, Paint.Align.LEFT, 0f);
                break;
            }
            case 35: { // 36 Mini Bar
                icon(c, 0, w * 0.125f, h / 2f, h * 0.3f, k.fg);
                icon(c, 3, w * 0.875f, h / 2f, h * 0.3f, k.fg);
                pp(c, s.playing, w * 0.27f, h / 2f, h * 0.2f, acc);
                Gfx.fit(c, s.title, null, w * 0.33f, 0, w * 0.76f, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, w * 0.33f, h * 0.6f, w * 0.76f, h, k.dim, k.tf, Paint.Align.LEFT, 0f);
                break;
            }
            case 36: { // 37 Progress Line (tap = play/pause)
                Gfx.fit(c, s.title, null, 0, 0, w * 0.72f, h * 0.68f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, Music.mmss(s.pos) + " / " + (s.dur > 0 ? Music.mmss(s.dur) : "--:--"), w, h * 0.55f, Math.min(9f * dp, h * 0.32f), k.dim, Paint.Align.RIGHT, k.mono);
                FSchool.bar(c, k, 0, h - 4f * dp, w, h, s.frac, acc);
                break;
            }
            case 37: { // 38 Art Strip (tap = play/pause)
                art(c, k, s, 0, 0, h, h, h * 0.2f);
                Gfx.fit(c, s.title, null, h + 7f * dp, 0, w * 0.78f, h * 0.55f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.fit(c, s.artist, null, h + 7f * dp, h * 0.6f, w * 0.78f, h, k.dim, k.tf, Paint.Align.LEFT, 0f);
                pp(c, s.playing, w - 8f * dp, h / 2f, 6f * dp, acc);
                break;
            }
            case 38: { // 39 LCD Strip (tap = play/pause)
                int lcd = 0xFFB9D79B, ink = 0xFF1B2A12;
                Gfx.rrect(c, 0, 0, w, h, 4f * dp, Gfx.fill(lcd));
                pp(c, s.playing, 8f * dp, h / 2f, 4f * dp, ink);
                Gfx.txt(c, Music.mmss(s.pos), 16f * dp, h / 2f + 3.5f * dp, 10f * dp, ink, Paint.Align.LEFT, k.mono);
                marquee(c, (s.title + " - " + s.artist).toUpperCase(), 50f * dp, 0, w - 6f * dp, h, 10f * dp, ink, k.mono, s.pos / 1000L * 5L);
                break;
            }
            default: { // 40 Ticker (tap = play/pause)
                c.drawCircle(4f * dp, h / 2f, 3f * dp, Gfx.fill(s.playing ? acc : Gfx.alpha(k.dim, 120)));
                marquee(c, s.title + "  -  " + s.artist, 14f * dp, 0, w, h, h * 0.55f, k.fg, k.tf, s.pos / 1000L * 8L);
                break;
            }
        }
    }
}
