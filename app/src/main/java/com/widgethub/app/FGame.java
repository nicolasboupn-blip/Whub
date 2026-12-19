package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/** Tap games. Each tap rolls new state through LogicPlus. */
final class FGame {
    private FGame() {}

    static final String[] FORTUNES = {
        "Do the boring part first.", "Ship it, then polish it.", "Today favors the early.", "Say no to one thing.",
        "A small step still counts.", "Fix the thing you keep stepping over.", "Drink water, then decide.",
        "Someone is waiting for your reply.", "Less planning, more doing.", "Trust the second idea.",
        "Take the long way home.", "Finish what you started.", "Luck follows prepared people.",
        "Quiet work beats loud plans.", "Backup before you break it.", "Ask the obvious question.",
        "Rest is also progress.", "Start with the ugly draft.", "Call the person you thought about.",
        "Tomorrow-you says thanks."
    };

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "g_rps": rps(c, w, h, k); return true;
            case "g_slots": slots(c, w, h, k); return true;
            case "g_roulette": roulette(c, w, h, k); return true;
            case "g_card": card(c, w, h, k); return true;
            case "g_lotto": lotto(c, w, h, k); return true;
            case "g_dice2": dice2(c, w, h, k); return true;
            case "g_d20": d20(c, w, h, k); return true;
            case "g_highlow": highlow(c, w, h, k); return true;
            case "g_clicker": clicker(c, w, h, k); return true;
            case "g_bottle": bottle(c, w, h, k); return true;
            case "g_fortune": fortune(c, w, h, k); return true;
            case "g_yesno": yesno(c, w, h, k); return true;
            default: return false;
        }
    }

    // ---------- shared ----------
    static void symbol(Canvas c, float cx, float cy, float r, int idx, int col) {
        Paint f = Gfx.fill(col);
        switch (idx % 6) {
            case 0: c.drawCircle(cx, cy, r, f); break;
            case 1: c.drawRect(cx - r * 0.9f, cy - r * 0.9f, cx + r * 0.9f, cy + r * 0.9f, f); break;
            case 2: {
                Path p = new Path();
                p.moveTo(cx, cy - r); p.lineTo(cx + r, cy + r * 0.85f); p.lineTo(cx - r, cy + r * 0.85f); p.close();
                c.drawPath(p, f); break;
            }
            case 3: {
                Path p = new Path();
                p.moveTo(cx, cy - r); p.lineTo(cx + r, cy); p.lineTo(cx, cy + r); p.lineTo(cx - r, cy); p.close();
                c.drawPath(p, f); break;
            }
            case 4: {
                float t = r * 0.32f;
                c.drawRect(cx - t, cy - r, cx + t, cy + r, f);
                c.drawRect(cx - r, cy - t, cx + r, cy + t, f);
                break;
            }
            default: {
                float t = r * 0.3f;
                for (int i = -1; i <= 1; i++) c.drawRect(cx - r, cy + i * r * 0.62f - t, cx + r, cy + i * r * 0.62f + t, f);
            }
        }
    }

    static void die(Canvas c, float x, float y, float s, int v, Cfg k) {
        Gfx.rrect(c, x, y, x + s, y + s, s * 0.16f, Gfx.fill(k.fg));
        int[][] pat = {{4}, {0, 8}, {0, 4, 8}, {0, 2, 6, 8}, {0, 2, 4, 6, 8}, {0, 2, 3, 5, 6, 8}};
        if (v < 1 || v > 6) return;
        for (int idx : pat[v - 1]) {
            float px = x + s * (0.26f + (idx % 3) * 0.24f), py = y + s * (0.26f + (idx / 3) * 0.24f);
            c.drawCircle(px, py, s * 0.075f, Gfx.fill(v == 1 ? k.acc : k.bg));
        }
    }

    static void tap(Canvas c, float w, float h, Cfg k, String what) {
        Gfx.fit(c, "TAP", null, w * 0.2f, h * 0.2f, w * 0.8f, h * 0.65f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.lab(c, k, what, w / 2f, h, Paint.Align.CENTER);
    }

    // ---------- games ----------
    static void rps(Canvas c, float w, float h, Cfg k) {
        int y0 = k.n / 10, cp0 = k.n % 10;
        if (k.n < 11 || y0 < 1 || y0 > 3 || cp0 < 1 || cp0 > 3) { tap(c, w, h, k, "ROCK PAPER SCISSORS"); return; }
        int y = k.n / 10, cp = k.n % 10;
        String[] nm = {"", "ROCK", "PAPER", "SCISSORS"};
        int res = (y - cp + 3) % 3;
        int[] t = LogicPlus.tally3(k.sdata);
        float mid = w / 2f;
        Gfx.fit(c, nm[y], "SCISSORS", 0, h * 0.18f, mid - k.dp(8f), h * 0.52f, res == 1 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.fit(c, nm[cp], "SCISSORS", mid + k.dp(8f), h * 0.18f, w, h * 0.52f, res == 2 ? k.acc : k.fg, k.tf, Paint.Align.RIGHT, 0f);
        Gfx.lab(c, k, "YOU", 0, h * 0.1f, Paint.Align.LEFT);
        Gfx.lab(c, k, "CPU", w, h * 0.1f, Paint.Align.RIGHT);
        c.drawRect(mid - k.dp(1f), 0, mid + k.dp(1f), h * 0.55f, Gfx.fill(k.dim));
        String r = res == 1 ? "YOU WIN" : (res == 2 ? "YOU LOSE" : "DRAW");
        Gfx.fit(c, r, "YOU LOSE", 0, h * 0.62f, w * 0.55f, h * 0.9f, res == 1 ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "W" + t[0] + " L" + t[1] + " D" + t[2], w, h * 0.86f, Math.min(h * 0.16f, k.dp(13f)), k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void slots(Canvas c, float w, float h, Cfg k) {
        int v = Math.max(0, k.n - 1);
        int a = v / 36, b = (v / 6) % 6, d = v % 6;
        int credits = k.sdata.length() > 0 ? (int) LogicPlus.parse(k.sdata) : 100;
        float gap = k.dp(6f);
        float bw = (w - gap * 2f) / 3f, bh = h * 0.72f;
        boolean win = k.n > 0 && a == b && b == d;
        for (int i = 0; i < 3; i++) {
            float x = i * (bw + gap);
            Gfx.rrect(c, x, 0, x + bw, bh, k.dp(6f), Gfx.fill(Gfx.alpha(k.fg, 28)));
            if (k.n > 0) symbol(c, x + bw / 2f, bh / 2f, Math.min(bw, bh) * 0.28f, i == 0 ? a : (i == 1 ? b : d), win ? k.acc : k.fg);
        }
        Gfx.txt(c, k.n == 0 ? "TAP TO SPIN" : (win ? "JACKPOT +100" : ((a == b || b == d || a == d) ? "PAIR +10" : "NO LUCK")),
            0, h, Math.min(h * 0.17f, k.dp(13f)), win ? k.acc : k.fg, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, credits + " CR", w, h, Math.min(h * 0.17f, k.dp(13f)), k.dim, Paint.Align.RIGHT, k.mono);
    }

    static final int[] REDS = {1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36};

    static void roulette(Canvas c, float w, float h, Cfg k) {
        float r = Math.min(w, h) / 2f * 0.96f, cx = w / 2f, cy = h / 2f;
        int num = k.n - 1;
        if (num < 0) { tap(c, w, h, k, "ROULETTE"); return; }
        boolean red = false;
        for (int x : REDS) if (x == num) red = true;
        int col = num == 0 ? 0xFF00C853 : (red ? k.acc : k.fg);
        c.drawCircle(cx, cy, r, Gfx.fill(col));
        c.drawCircle(cx, cy, r * 0.84f, Gfx.line(k.bg, Math.max(1.5f, k.dp(2f))));
        Gfx.fit(c, String.valueOf(num), "00", cx - r * 0.5f, cy - r * 0.42f, cx + r * 0.5f, cy + r * 0.42f, k.bg, k.tf, Paint.Align.CENTER, 0f);
    }

    static void suit(Canvas c, float cx, float cy, float s, int idx, int col) {
        Paint f = Gfx.fill(col);
        switch (idx) {
            case 0: { // heart
                Path p = new Path();
                p.moveTo(cx, cy + s);
                p.quadTo(cx - s * 1.6f, cy - s * 0.1f, cx - s * 0.7f, cy - s * 0.75f);
                p.quadTo(cx - s * 0.1f, cy - s * 1.05f, cx, cy - s * 0.4f);
                p.quadTo(cx + s * 0.1f, cy - s * 1.05f, cx + s * 0.7f, cy - s * 0.75f);
                p.quadTo(cx + s * 1.6f, cy - s * 0.1f, cx, cy + s);
                p.close();
                c.drawPath(p, f); break;
            }
            case 1: symbol(c, cx, cy, s, 3, col); break;
            case 2: { // spade
                Path p = new Path();
                p.moveTo(cx, cy - s);
                p.quadTo(cx + s * 1.7f, cy + s * 0.2f, cx + s * 0.05f, cy + s * 0.55f);
                p.lineTo(cx + s * 0.4f, cy + s);
                p.lineTo(cx - s * 0.4f, cy + s);
                p.lineTo(cx - s * 0.05f, cy + s * 0.55f);
                p.quadTo(cx - s * 1.7f, cy + s * 0.2f, cx, cy - s);
                p.close();
                c.drawPath(p, f); break;
            }
            default: { // club
                c.drawCircle(cx, cy - s * 0.5f, s * 0.48f, f);
                c.drawCircle(cx - s * 0.5f, cy + s * 0.25f, s * 0.48f, f);
                c.drawCircle(cx + s * 0.5f, cy + s * 0.25f, s * 0.48f, f);
                c.drawRect(cx - s * 0.12f, cy, cx + s * 0.12f, cy + s, f);
            }
        }
    }

    static void card(Canvas c, float w, float h, Cfg k) {
        if (k.n < 1) { tap(c, w, h, k, "DRAW A CARD"); return; }
        int v = k.n - 1, rank = v % 13, su = v / 13;
        String[] rk = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        float cw = Math.min(w, h * 0.72f), ch = cw / 0.72f;
        if (ch > h) { ch = h; cw = ch * 0.72f; }
        float x = (w - cw) / 2f, y = (h - ch) / 2f;
        Gfx.rrect(c, x, y, x + cw, y + ch, cw * 0.09f, Gfx.fill(k.fg));
        int col = (su == 0 || su == 1) ? k.acc : k.bg;
        if (su <= 1 && k.fg == k.acc) col = k.bg;
        Gfx.txt(c, rk[rank], x + cw * 0.1f, y + ch * 0.22f, ch * 0.18f, col, Paint.Align.LEFT, k.tf);
        suit(c, x + cw / 2f, y + ch * 0.58f, cw * 0.26f, su, col);
    }

    static void lotto(Canvas c, float w, float h, Cfg k) {
        if (k.n < 1) { tap(c, w, h, k, "LOTTO 6 / 42"); return; }
        Random r = new Random(k.n);
        ArrayList<Integer> all = new ArrayList<Integer>();
        for (int i = 1; i <= 42; i++) all.add(i);
        Collections.shuffle(all, r);
        ArrayList<Integer> pick = new ArrayList<Integer>(all.subList(0, 6));
        Collections.sort(pick);
        int lucky = 1 + r.nextInt(6);
        float d = Math.min(w / 6.4f, h * 0.45f);
        float gap = (w - d * 6f) / 5f;
        for (int i = 0; i < 6; i++) {
            float cx = i * (d + gap) + d / 2f, cy = h * 0.34f;
            c.drawCircle(cx, cy, d / 2f, Gfx.fill(k.fg));
            Gfx.fit(c, String.valueOf(pick.get(i)), "00", cx - d * 0.3f, cy - d * 0.22f, cx + d * 0.3f, cy + d * 0.22f, k.bg, k.tf, Paint.Align.CENTER, 0f);
        }
        float cy = h * 0.8f;
        c.drawCircle(d / 2f, cy, d * 0.4f, Gfx.fill(k.acc));
        Gfx.fit(c, String.valueOf(lucky), "0", d * 0.25f, cy - d * 0.2f, d * 0.75f, cy + d * 0.2f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, "LUCKY NUMBER", d * 1.1f, cy + d * 0.12f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
    }

    static void dice2(Canvas c, float w, float h, Cfg k) {
        if (k.n < 11) { tap(c, w, h, k, "TWO DICE"); return; }
        int a = k.n / 10, b = k.n % 10;
        float s = Math.min(h * 0.9f, w * 0.3f);
        die(c, 0, (h - s) / 2f, s, a, k);
        die(c, s + k.dp(8f), (h - s) / 2f, s, b, k);
        float x0 = 2 * s + k.dp(20f);
        Gfx.fit(c, String.valueOf(a + b), "00", x0, h * 0.1f, w, h * 0.72f, (a + b == 12 || a + b == 2) ? k.acc : k.fg, k.tf, Paint.Align.RIGHT, 0f);
        Gfx.txt(c, "TOTAL", w, h * 0.95f, Math.min(h * 0.13f, k.dp(10f)), k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void d20(Canvas c, float w, float h, Cfg k) {
        if (k.n < 1) { tap(c, w, h, k, "D20"); return; }
        float r = Math.min(w, h) / 2f * 0.96f, cx = w / 2f, cy = h / 2f;
        Path p = new Path();
        for (int i = 0; i < 6; i++) {
            float a = (float) Math.toRadians(-90 + i * 60);
            float x = cx + (float) Math.cos(a) * r, y = cy + (float) Math.sin(a) * r;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.close();
        int col = k.n == 20 ? k.acc : (k.n == 1 ? k.dim : k.fg);
        c.drawPath(p, Gfx.fill(col));
        Gfx.fit(c, String.valueOf(k.n), "20", cx - r * 0.45f, cy - r * 0.32f, cx + r * 0.45f, cy + r * 0.32f, k.n == 20 ? k.onAcc : k.bg, k.tf, Paint.Align.CENTER, 0f);
        if (k.n == 20 || k.n == 1) Gfx.txt(c, k.n == 20 ? "CRIT" : "FAIL", cx, cy + r * 0.62f, r * 0.2f, k.n == 20 ? k.onAcc : k.bg, Paint.Align.CENTER, k.mono);
    }

    static String cardName(int v) {
        String[] rk = {"", "A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        return rk[Math.max(1, Math.min(13, v))];
    }

    static void highlow(Canvas c, float w, float h, Cfg k) {
        int cur = k.n < 1 ? 7 : k.n;
        int[] sb = LogicPlus.score(k.sdata);
        Gfx.fit(c, cardName(cur), "10", w * 0.3f, 0, w * 0.7f, h * 0.7f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, "HIGHER", 0, h * 0.5f, Math.min(h * 0.2f, k.dp(15f)), k.acc, Paint.Align.LEFT, k.tf);
        Gfx.txt(c, "LOWER", w, h * 0.5f, Math.min(h * 0.2f, k.dp(15f)), k.acc, Paint.Align.RIGHT, k.tf);
        Gfx.txt(c, "< TAP", 0, h * 0.68f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "TAP >", w, h * 0.68f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
        Gfx.txt(c, "STREAK " + sb[0], 0, h, Math.min(h * 0.16f, k.dp(13f)), k.fg, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, "BEST " + sb[1], w, h, Math.min(h * 0.16f, k.dp(13f)), k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void clicker(Canvas c, float w, float h, Cfg k) {
        int lvl = k.n / 25;
        Gfx.fit(c, String.valueOf(k.n), "000", 0, h * 0.08f, w, h * 0.62f, k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.seg(c, 0, h * 0.76f, w, h * 0.84f, 10, (k.n % 25) / 25f, k.acc, Gfx.alpha(k.dim, 70), k.dp(2f));
        Gfx.txt(c, "LEVEL " + lvl, w / 2f, h, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void bottle(Canvas c, float w, float h, Cfg k) {
        float r = Math.min(w, h) / 2f * 0.94f, cx = w / 2f, cy = h / 2f;
        c.drawCircle(cx, cy, r, Gfx.line(Gfx.alpha(k.fg, 70), Math.max(1.5f, k.dp(2f))));
        if (k.n < 1) { Gfx.fit(c, "SPIN", null, cx - r * 0.5f, cy - r * 0.2f, cx + r * 0.5f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f); return; }
        float deg = k.n;
        Gfx.hand(c, cx, cy, deg, r * 0.8f, r * 0.55f, Math.max(5f, r * 0.14f), k.fg);
        c.drawCircle(Gfx.px(cx, r * 0.8f, deg), Gfx.py(cy, r * 0.8f, deg), Math.max(4f, r * 0.12f), Gfx.fill(k.acc));
        c.drawCircle(cx, cy, Math.max(3f, r * 0.07f), Gfx.fill(k.bg));
    }

    static void fortune(Canvas c, float w, float h, Cfg k) {
        if (k.n < 1) { tap(c, w, h, k, "FORTUNE"); return; }
        c.drawRect(0, 0, k.dp(4f), h, Gfx.fill(k.acc));
        Gfx.wrap(c, FORTUNES[(k.n - 1) % FORTUNES.length], k.dp(14f), 0, w, h * 0.86f, k.fg, k.tf, Paint.Align.LEFT, h * 0.4f);
        Gfx.lab(c, k, "FORTUNE", k.dp(14f), h, Paint.Align.LEFT);
    }

    static void yesno(Canvas c, float w, float h, Cfg k) {
        if (k.n < 1) { tap(c, w, h, k, "YES OR NO"); return; }
        String s = k.n == 1 ? "YES" : (k.n == 2 ? "NO" : "MAYBE");
        Gfx.fit(c, s, "MAYBE", 0, h * 0.1f, w, h * 0.78f, k.n == 1 ? k.acc : k.fg, k.tf, Paint.Align.CENTER, 0f);
        Gfx.lab(c, k, "THE ORACLE SAYS", w / 2f, h, Paint.Align.CENTER);
    }
}
