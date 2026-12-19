package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Typeface;
import java.util.Random;

/** Your own text shown in 20 sign styles. Edit the text in the widget settings. */
final class FSign {
    private FSign() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        String t = k.text == null || k.text.trim().length() == 0 ? "HELLO" : k.text.trim();
        String one = Gfx.lines(t, 1).length > 0 ? Gfx.lines(t, 1)[0] : t;
        switch (key) {
            case "sg01": neon(c, w, h, k, one); return true;
            case "sg02": marquee(c, w, h, k, one); return true;
            case "sg03": badge(c, w, h, k, one); return true;
            case "sg04": ticket(c, w, h, k, one); return true;
            case "sg05": street(c, w, h, k, one); return true;
            case "sg06": stamp(c, w, h, k, one); return true;
            case "sg07": label(c, w, h, k, one); return true;
            case "sg08": tape(c, w, h, k, one); return true;
            case "sg09": receipt(c, w, h, k, t); return true;
            case "sg10": ribbon(c, w, h, k, one); return true;
            case "sg11": initial(c, w, h, k, t); return true;
            case "sg12": stacked(c, w, h, k, t); return true;
            case "sg13": ransom(c, w, h, k, one); return true;
            case "sg14": highlight(c, w, h, k, one); return true;
            case "sg15": quote(c, w, h, k, t); return true;
            case "sg16": postcard(c, w, h, k, t); return true;
            case "sg17": terminal(c, w, h, k, one); return true;
            case "sg18": subtitle(c, w, h, k, t); return true;
            case "sg19": boarding(c, w, h, k, t); return true;
            case "sg20": circle(c, w, h, k, one); return true;
            default: return false;
        }
    }

    static float fitSize(String s, Typeface tf, float w, float h) {
        Paint p = new Paint();
        p.setTypeface(tf);
        p.setTextSize(100f);
        Rect bd = new Rect();
        p.getTextBounds(s, 0, s.length(), bd);
        return 100f * Math.min(w / Math.max(1f, p.measureText(s)), h / Math.max(1f, bd.height()));
    }

    static float meas(String s, Typeface tf, float size) {
        Paint p = new Paint();
        p.setTypeface(tf);
        p.setTextSize(size);
        return p.measureText(s);
    }

    static void neon(Canvas c, float w, float h, Cfg k, String t) {
        String u = t.toUpperCase();
        float l = w * 0.04f, r = w * 0.96f, tp = h * 0.18f, b = h * 0.82f;
        Gfx.fit(c, u, null, l, tp, r, b, Gfx.alpha(k.acc, 40), k.tf, Paint.Align.CENTER, k.dp(12f));
        Gfx.fit(c, u, null, l, tp, r, b, Gfx.alpha(k.acc, 110), k.tf, Paint.Align.CENTER, k.dp(6f));
        Gfx.fit(c, u, null, l, tp, r, b, k.fg, k.tf, Paint.Align.CENTER, Math.max(1.5f, k.dp(2f)));
    }

    static void marquee(Canvas c, float w, float h, Cfg k, String t) {
        float rh = h / 3f;
        String unit = t.toUpperCase() + "   /   ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 12; i++) sb.append(unit);
        float size = rh * 0.74f;
        c.save();
        c.clipRect(0, 0, w, h);
        for (int i = 0; i < 3; i++) {
            float off = (i * 0.37f) * meas(unit, k.tf, size);
            Gfx.txt(c, sb.toString(), -off, i * rh + rh * 0.8f, size, i == 1 ? k.acc : (i == 0 ? k.fg : k.dim), Paint.Align.LEFT, k.tf);
        }
        c.restore();
    }

    static void badge(Canvas c, float w, float h, Cfg k, String t) {
        Gfx.rrect(c, 0, 0, w, h, k.dp(8f), Gfx.fill(k.fg));
        Gfx.rrect(c, 0, 0, w, h * 0.3f, k.dp(8f), Gfx.fill(k.acc));
        c.drawRect(0, h * 0.15f, w, h * 0.3f, Gfx.fill(k.acc));
        Gfx.fit(c, "HELLO MY NAME IS", null, w * 0.08f, h * 0.05f, w * 0.92f, h * 0.25f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
        Gfx.fit(c, t, "WWWWWWWW", w * 0.08f, h * 0.4f, w * 0.92f, h * 0.88f, k.bg, k.tf, Paint.Align.CENTER, 0f);
    }

    static void ticket(Canvas c, float w, float h, Cfg k, String t) {
        float split = w * 0.76f, n = h * 0.1f;
        Gfx.rrect(c, 0, 0, w, h, k.dp(6f), Gfx.line(k.fg, Math.max(2f, k.dp(2f))));
        c.drawCircle(split, 0, n, Gfx.fill(k.bg));
        c.drawCircle(split, h, n, Gfx.fill(k.bg));
        for (float y = n * 1.4f; y < h - n; y += n * 1.1f) c.drawRect(split - 1f, y, split + 1f, y + n * 0.6f, Gfx.fill(k.dim));
        Gfx.txt(c, "ADMIT ONE", w * 0.05f, h * 0.2f, Math.min(h * 0.14f, k.dp(11f)), k.acc, Paint.Align.LEFT, k.mono);
        Gfx.fit(c, t.toUpperCase(), "WWWWWWWW", w * 0.05f, h * 0.3f, split - w * 0.05f, h * 0.85f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, "NO", null, split + w * 0.04f, h * 0.15f, w * 0.96f, h * 0.35f, k.dim, k.mono, Paint.Align.CENTER, 0f);
        Gfx.fit(c, String.valueOf(1000 + k.now.get(java.util.Calendar.DAY_OF_YEAR)), "0000", split + w * 0.03f, h * 0.45f, w * 0.97f, h * 0.7f, k.acc, k.tf, Paint.Align.CENTER, 0f);
    }

    static void street(Canvas c, float w, float h, Cfg k, String t) {
        Gfx.rrect(c, 0, 0, w, h, k.dp(10f), Gfx.fill(k.acc));
        float m = Math.min(w, h) * 0.07f;
        Gfx.rrect(c, m, m, w - m, h - m, k.dp(6f), Gfx.line(k.onAcc, Math.max(2f, k.dp(2f))));
        Gfx.fit(c, t.toUpperCase(), null, m * 2f, m * 2f, w - m * 2f, h - m * 2f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
    }

    static void stamp(Canvas c, float w, float h, Cfg k, String t) {
        c.save();
        c.rotate(-7f, w / 2f, h / 2f);
        float m = Math.min(w, h) * 0.08f, sw = Math.max(3f, k.dp(3f));
        int col = Gfx.alpha(k.acc, 225);
        Gfx.rrect(c, m, m, w - m, h - m, k.dp(6f), Gfx.line(col, sw));
        Gfx.rrect(c, m * 1.8f, m * 1.8f, w - m * 1.8f, h - m * 1.8f, k.dp(3f), Gfx.line(col, sw * 0.5f));
        Gfx.fit(c, t.toUpperCase(), null, m * 3f, m * 3f, w - m * 3f, h - m * 3f, col, k.tf, Paint.Align.CENTER, 0f);
        c.restore();
    }

    static void label(Canvas c, float w, float h, Cfg k, String t) {
        float bh = h * 0.58f, y = (h - bh) / 2f;
        c.drawRect(0, y, w, y + bh, Gfx.fill(k.fg));
        c.drawRect(0, y, w, y + bh * 0.08f, Gfx.fill(Gfx.alpha(k.bg, 60)));
        Paint p = Gfx.fill(k.bg);
        p.setTypeface(k.mono);
        p.setLetterSpacing(0.1f);
        float size = fitSize(t.toUpperCase(), k.mono, (w - h * 0.2f) * 0.9f, bh * 0.5f);
        p.setTextSize(size);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText(t.toUpperCase(), w / 2f, y + bh / 2f + size * 0.35f, p);
    }

    static void tape(Canvas c, float w, float h, Cfg k, String t) {
        float bh = h * 0.7f, y = (h - bh) / 2f;
        c.save();
        c.clipRect(0, y, w, y + bh);
        float step = bh * 0.7f;
        for (float x = -bh; x < w + bh; x += step) {
            Path p = new Path();
            p.moveTo(x, y + bh); p.lineTo(x + step * 0.5f, y + bh); p.lineTo(x + step * 0.5f + bh, y); p.lineTo(x + bh, y); p.close();
            c.drawPath(p, Gfx.fill(k.acc));
        }
        c.restore();
        float m = w * 0.08f;
        Gfx.rrect(c, m, y + bh * 0.2f, w - m, y + bh * 0.8f, k.dp(4f), Gfx.fill(k.bg));
        Gfx.fit(c, t.toUpperCase(), null, m * 1.4f, y + bh * 0.28f, w - m * 1.4f, y + bh * 0.72f, k.fg, k.tf, Paint.Align.CENTER, 0f);
    }

    static void receipt(Canvas c, float w, float h, Cfg k, String t) {
        String[] ln = Gfx.lines(t, 5);
        Gfx.fit(c, "RECEIPT", null, 0, 0, w, h * 0.16f, k.fg, k.mono, Paint.Align.CENTER, 0f);
        float rh = h * 0.7f / Math.max(1, ln.length);
        for (int i = 0; i < ln.length; i++) {
            float y = h * 0.2f + i * rh;
            Gfx.fit(c, ln[i].toUpperCase(), "WWWWWWWWWWWWWW", 0, y, w * 0.68f, y + rh * 0.8f, k.fg, k.mono, Paint.Align.LEFT, 0f);
            int pr = Math.abs(ln[i].hashCode()) % 4000 + 100;
            Gfx.fit(c, (pr / 100) + "." + Gfx.two(pr % 100), "00.00", w * 0.72f, y, w, y + rh * 0.8f, k.acc, k.mono, Paint.Align.RIGHT, 0f);
        }
        for (float x = 0; x < w; x += k.dp(6f)) c.drawRect(x, h - k.dp(2f), x + k.dp(3f), h, Gfx.fill(k.dim));
    }

    static void ribbon(Canvas c, float w, float h, Cfg k, String t) {
        float bh = h * 0.56f, y = (h - bh) / 2f, f = w * 0.07f;
        Path l = new Path();
        l.moveTo(0, y + bh * 0.18f); l.lineTo(f * 1.4f, y + bh * 0.18f); l.lineTo(f * 1.4f, y + bh * 1.1f); l.lineTo(0, y + bh * 1.1f); l.lineTo(f * 0.5f, y + bh * 0.64f); l.close();
        c.drawPath(l, Gfx.fill(Gfx.mix(k.acc, k.bg, 0.45f)));
        Path r = new Path();
        r.moveTo(w, y + bh * 0.18f); r.lineTo(w - f * 1.4f, y + bh * 0.18f); r.lineTo(w - f * 1.4f, y + bh * 1.1f); r.lineTo(w, y + bh * 1.1f); r.lineTo(w - f * 0.5f, y + bh * 0.64f); r.close();
        c.drawPath(r, Gfx.fill(Gfx.mix(k.acc, k.bg, 0.45f)));
        c.drawRect(f * 0.9f, y, w - f * 0.9f, y + bh, Gfx.fill(k.acc));
        Gfx.fit(c, t.toUpperCase(), null, f * 2.2f, y + bh * 0.16f, w - f * 2.2f, y + bh * 0.84f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
    }

    static void initial(Canvas c, float w, float h, Cfg k, String t) {
        String f = t.substring(0, 1).toUpperCase(), rest = t.substring(1).trim();
        float s = Math.min(h * 0.9f, w * 0.26f);
        Gfx.fit(c, f, "W", 0, 0, s, h, k.acc, k.tf, Paint.Align.CENTER, 0f);
        Gfx.wrap(c, rest.length() > 0 ? rest : f, s + k.dp(2f), h * 0.04f, w, h, k.fg, k.tf, Paint.Align.LEFT, h * 0.4f);
    }

    static void stacked(Canvas c, float w, float h, Cfg k, String t) {
        String[] words = t.replace('\n', ' ').trim().split("\\s+");
        int n = Math.min(4, words.length);
        float rh = h / n;
        for (int i = 0; i < n; i++) Gfx.fit(c, words[i].toUpperCase(), null, 0, i * rh, w, (i + 1) * rh - rh * 0.06f, i % 2 == 0 ? k.fg : k.acc, k.tf, Paint.Align.LEFT, 0f);
    }

    static void ransom(Canvas c, float w, float h, Cfg k, String t) {
        String s = t.toUpperCase().replace(" ", "");
        if (s.length() > 12) s = s.substring(0, 12);
        Random r = new Random(s.hashCode());
        float cell = Math.min(w / s.length(), h * 0.8f);
        float x0 = (w - cell * s.length()) / 2f;
        for (int i = 0; i < s.length(); i++) {
            int kind = r.nextInt(4);
            float sz = cell * (0.8f + r.nextFloat() * 0.2f), x = x0 + i * cell + (cell - sz) / 2f, y = (h - sz) / 2f + (r.nextFloat() - 0.5f) * h * 0.2f;
            c.save();
            c.rotate((r.nextFloat() - 0.5f) * 14f, x + sz / 2f, y + sz / 2f);
            int bg = kind == 0 ? k.fg : (kind == 1 ? k.acc : (kind == 2 ? Gfx.alpha(k.dim, 120) : k.bg));
            int fg = kind == 0 ? k.bg : (kind == 1 ? k.onAcc : k.fg);
            Gfx.rrect(c, x, y, x + sz, y + sz, sz * 0.08f, Gfx.fill(bg));
            if (kind == 3) Gfx.rrect(c, x, y, x + sz, y + sz, sz * 0.08f, Gfx.line(k.fg, Math.max(1.5f, sz * 0.04f)));
            Gfx.fit(c, s.substring(i, i + 1), "W", x + sz * 0.12f, y + sz * 0.12f, x + sz * 0.88f, y + sz * 0.88f, fg, r.nextBoolean() ? k.tf : k.mono, Paint.Align.CENTER, 0f);
            c.restore();
        }
    }

    static void highlight(Canvas c, float w, float h, Cfg k, String t) {
        float size = fitSize(t, k.tf, w * 0.96f, h * 0.7f);
        float tw = meas(t, k.tf, size);
        float cy = h / 2f;
        c.drawRect(0, cy - size * 0.4f, tw + k.dp(8f), cy + size * 0.38f, Gfx.fill(Gfx.alpha(k.acc, 230)));
        Gfx.txt(c, t, k.dp(4f), cy + size * 0.35f, size, k.onAcc, Paint.Align.LEFT, k.tf);
    }

    static void quote(Canvas c, float w, float h, Cfg k, String t) {
        Gfx.txt(c, "\"", 0, h * 0.85f, h * 0.9f, k.acc, Paint.Align.LEFT, k.tf);
        Gfx.wrap(c, t, w * 0.2f, h * 0.12f, w, h * 0.9f, k.fg, k.tf, Paint.Align.LEFT, h * 0.4f);
    }

    static void postcard(Canvas c, float w, float h, Cfg k, String t) {
        Gfx.rrect(c, 0, 0, w, h, k.dp(4f), Gfx.line(k.dim, Math.max(1.5f, k.dp(1.5f))));
        float mid = w * 0.56f;
        c.drawRect(mid, h * 0.1f, mid + k.dp(1.5f), h * 0.9f, Gfx.fill(k.dim));
        Gfx.wrap(c, t, w * 0.04f, h * 0.08f, mid - w * 0.04f, h * 0.92f, k.fg, k.tf, Paint.Align.LEFT, h * 0.3f);
        float s = Math.min(h * 0.3f, w * 0.14f);
        Gfx.rrect(c, w - s - w * 0.04f, h * 0.08f, w - w * 0.04f, h * 0.08f + s * 1.2f, k.dp(2f), Gfx.line(k.acc, Math.max(2f, k.dp(2f))));
        for (int i = 0; i < 3; i++) c.drawRect(mid + w * 0.05f, h * (0.55f + i * 0.12f), w * 0.96f, h * (0.55f + i * 0.12f) + k.dp(1.2f), Gfx.fill(k.dim));
    }

    static void terminal(Canvas c, float w, float h, Cfg k, String t) {
        float size = fitSize("> " + t + "_", k.mono, w, h * 0.5f);
        float y = h * 0.62f;
        Gfx.txt(c, ">", 0, y, size, k.acc, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, t, size * 1.2f, y, size, k.fg, Paint.Align.LEFT, k.mono);
        float x = size * 1.2f + meas(t, k.mono, size) + size * 0.15f;
        c.drawRect(x, y - size * 0.8f, x + size * 0.55f, y + size * 0.1f, Gfx.fill(k.acc));
        Gfx.txt(c, "user@widgethub ~", 0, h * 0.14f, Math.min(h * 0.14f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void subtitle(Canvas c, float w, float h, Cfg k, String t) {
        for (int i = 0; i < 3; i++) c.drawRect(0, h * (0.08f + i * 0.14f), w * (0.9f - i * 0.2f), h * (0.08f + i * 0.14f) + k.dp(2f), Gfx.fill(Gfx.alpha(k.dim, 70)));
        float bh = h * 0.42f, y = h - bh;
        Gfx.rrect(c, w * 0.04f, y, w * 0.96f, h, k.dp(5f), Gfx.fill(Gfx.alpha(k.fg == 0xFFFFFFFF ? 0xFF000000 : k.bg, 235)));
        Gfx.wrap(c, t, w * 0.08f, y + bh * 0.1f, w * 0.92f, h - bh * 0.08f, k.fg, k.tf, Paint.Align.CENTER, bh * 0.6f);
    }

    static void boarding(Canvas c, float w, float h, Cfg k, String t) {
        String[] ln = Gfx.lines(t, 2);
        String a = ln.length > 0 ? ln[0] : "FROM", b = ln.length > 1 ? ln[1] : "TO";
        String ca = a.toUpperCase().replace(" ", ""), cb = b.toUpperCase().replace(" ", "");
        ca = ca.length() > 3 ? ca.substring(0, 3) : ca;
        cb = cb.length() > 3 ? cb.substring(0, 3) : cb;
        Gfx.fit(c, ca, "WWW", 0, h * 0.06f, w * 0.34f, h * 0.5f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, cb, "WWW", w * 0.66f, h * 0.06f, w, h * 0.5f, k.fg, k.tf, Paint.Align.RIGHT, 0f);
        float y = h * 0.28f;
        c.drawRect(w * 0.4f, y, w * 0.6f, y + k.dp(2f), Gfx.fill(k.acc));
        Path p = new Path();
        p.moveTo(w * 0.6f, y - h * 0.06f); p.lineTo(w * 0.66f - h * 0.01f, y + k.dp(1f)); p.lineTo(w * 0.6f, y + h * 0.06f); p.close();
        c.drawPath(p, Gfx.fill(k.acc));
        Gfx.txt(c, a.toUpperCase(), 0, h * 0.62f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, b.toUpperCase(), w, h * 0.62f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.RIGHT, k.mono);
        Random r = new Random(t.hashCode());
        float x = 0;
        while (x < w) {
            float bw = k.dp(1f) * (1 + r.nextInt(3));
            c.drawRect(x, h * 0.72f, x + bw, h, Gfx.fill(k.fg));
            x += bw + k.dp(1f) * (1 + r.nextInt(3));
        }
    }

    static void circle(Canvas c, float w, float h, Cfg k, String t) {
        float r = Math.min(w, h) / 2f * 0.96f, cx = w / 2f, cy = h / 2f;
        c.drawCircle(cx, cy, r, Gfx.fill(k.acc));
        c.drawCircle(cx, cy, r * 0.86f, Gfx.line(k.onAcc, Math.max(2f, r * 0.03f)));
        for (int i = 0; i < 24; i++) c.drawCircle(Gfx.px(cx, r * 0.93f, i * 15f), Gfx.py(cy, r * 0.93f, i * 15f), Math.max(1.5f, r * 0.02f), Gfx.fill(k.onAcc));
        Gfx.fit(c, t.toUpperCase(), null, cx - r * 0.62f, cy - r * 0.3f, cx + r * 0.62f, cy + r * 0.3f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
    }
}
