package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.Random;

/** Third batch, interactive faces: counters, habits, randoms, timers. */
final class FGenI {
    private FGenI() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        int i = GenSpec.idx(key, "k");
        if (i >= 0 && i < GenSpec.COUNTERS.length) { counter(c, w, h, k, GenSpec.COUNTERS[i]); return true; }
        i = GenSpec.idx(key, "hb");
        if (i >= 0 && i < GenSpec.HABITS.length) { habit(c, w, h, k, GenSpec.HABITS[i], i % 6); return true; }
        i = GenSpec.idx(key, "rn");
        if (i >= 0 && i < 12) { random(c, w, h, k, i); return true; }
        i = GenSpec.idx(key, "tm");
        if (i >= 0 && i < GenSpec.TIMER_MIN.length) { timer(c, w, h, k, GenSpec.TIMER_MIN[i], i % 4); return true; }
        return false;
    }

    static int off(Cfg k) { return Gfx.alpha(k.dim, 70); }

    // ---------------- counters ----------------
    static void counter(Canvas c, float w, float h, Cfg k, Object[] sp) {
        String label = (String) sp[0], unit = (String) sp[1];
        int max = (Integer) sp[2], goal = (Integer) sp[3], style = (Integer) sp[4], mult = (Integer) sp[5];
        int v = FHealth.dv(k);
        String val = String.valueOf(v * mult);
        boolean done = v >= goal;
        int col = done ? k.acc : k.fg;
        float gap = k.dp(3f);
        switch (style) {
            case 1: {
                float r = Math.min(w, h * 0.86f) / 2f, cx = w / 2f, cy = r + k.dp(1f);
                Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), Math.min(1f, (float) v / goal), k.acc, off(k));
                Gfx.fit(c, val, "00000", cx - r * 0.6f, cy - r * 0.34f, cx + r * 0.6f, cy + r * 0.18f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, unit, cx, cy + r * 0.52f, r * 0.19f, k.dim, Paint.Align.CENTER, k.mono);
                Gfx.txt(c, label, cx, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
                return;
            }
            case 2: {
                int n = goal;
                int cols = Math.min(n, 10), rows = (n + cols - 1) / cols;
                float s = Math.min((w - gap * (cols - 1)) / cols, h * 0.3f / rows), x0 = 0, y0 = h * 0.5f;
                Gfx.fit(c, val, "0000", 0, 0, w * 0.5f, h * 0.45f, col, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, unit, w, h * 0.3f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
                for (int j = 0; j < n; j++) {
                    float cx = x0 + (j % cols) * (s + gap) + s / 2f, cy = y0 + (j / cols) * (s + gap) + s / 2f;
                    c.drawCircle(cx, cy, s / 2f, Gfx.fill(j < v ? k.acc : off(k)));
                }
                if (v > goal) Gfx.txt(c, "+" + (v - goal), w, h * 0.46f, k.dp(12f), k.acc, Paint.Align.RIGHT, k.tf);
                Gfx.lab(c, k, label, 0, h, Paint.Align.LEFT);
                return;
            }
            case 3: {
                Gfx.fit(c, val, "0000", 0, 0, w * 0.62f, h * 0.5f, col, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, unit, w, h * 0.28f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
                float t = h * 0.58f, b = h * 0.8f;
                c.drawRect(0, t, w, b, Gfx.fill(off(k)));
                float fx = w * Math.min(1f, (float) v / goal);
                c.drawRect(0, t, fx, b, Gfx.fill(k.acc));
                c.drawRect(w - k.dp(2f), t - k.dp(3f), w, b + k.dp(3f), Gfx.fill(k.fg));
                Gfx.lab(c, k, label + "  GOAL " + (goal * mult), 0, h, Paint.Align.LEFT);
                return;
            }
            case 4: {
                float bw = Math.min(w * 0.36f, h * 0.5f), bx = 0, t = 0, b = h * 0.86f;
                c.drawRect(bx, t, bx + bw, b, Gfx.fill(off(k)));
                float fy = b - (b - t) * Math.min(1f, (float) v / goal);
                c.drawRect(bx, fy, bx + bw, b, Gfx.fill(k.acc));
                for (int j = 1; j < 4; j++) { float y = t + (b - t) * j / 4f; c.drawRect(bx, y, bx + bw * 0.3f, y + k.dp(1.5f), Gfx.fill(k.bg)); }
                Gfx.fit(c, val, "0000", bw + gap * 2, h * 0.1f, w, h * 0.5f, col, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, unit, bw + gap * 2, h * 0.64f, Math.min(h * 0.13f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
                Gfx.txt(c, "/" + (goal * mult), bw + gap * 2, h * 0.8f, Math.min(h * 0.13f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
                Gfx.txt(c, label, 0, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.LEFT, k.mono);
                return;
            }
            case 5: {
                int groups = Math.max(1, (v + 4) / 5);
                float gw = Math.min(w / 6f, h * 0.45f), top = h * 0.08f, bot = h * 0.52f;
                Paint p = Gfx.line(k.fg, Math.max(2f, k.dp(2.6f)));
                int shown = Math.min(v, 30);
                for (int j = 0; j < shown; j++) {
                    int g = j / 5, m = j % 5;
                    float gx = g * (gw + gap * 2);
                    if (m < 4) { float x = gx + m * gw / 4.4f + gw * 0.08f; c.drawLine(x, top, x, bot, p); }
                    else c.drawLine(gx, bot - (bot - top) * 0.15f, gx + gw, top + (bot - top) * 0.15f, Gfx.line(k.acc, Math.max(2f, k.dp(2.6f))));
                }
                Gfx.fit(c, val + " " + unit, "0000 SNACKS", 0, h * 0.6f, w * 0.7f, h * 0.84f, col, k.tf, Paint.Align.LEFT, 0f);
                Gfx.lab(c, k, label, 0, h, Paint.Align.LEFT);
                Gfx.txt(c, "GOAL " + (goal * mult), w, h, Math.min(h * 0.12f, k.dp(10f)), done ? k.acc : k.dim, Paint.Align.RIGHT, k.mono);
                return;
            }
            default: {
                Gfx.fit(c, val, "0000", 0, 0, w * 0.7f, h * 0.55f, col, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, unit, w, h * 0.3f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
                Gfx.seg(c, 0, h * 0.66f, w, h * 0.78f, 20, Math.min(1f, (float) v / goal), k.acc, off(k), k.dp(2f));
                Gfx.lab(c, k, label + (done ? "  GOAL" : ""), 0, h, Paint.Align.LEFT);
                FHealth.hint(c, w, h, k, "", "- TAP    TAP +");
            }
        }
    }

    // ---------------- habits ----------------
    static void habit(Canvas c, float w, float h, Cfg k, String label, int style) {
        long today = Logic.today();
        boolean done = Logic.hasDay(k.sdata, today);
        int st = Logic.streak(k.sdata, today);
        float gap = k.dp(4f);
        switch (style) {
            case 1: {
                Gfx.fit(c, String.valueOf(st), "000", 0, 0, w * 0.5f, h * 0.62f, done ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "DAY STREAK", w, h * 0.22f, Math.min(h * 0.13f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
                Gfx.txt(c, done ? "DONE TODAY" : "TAP WHEN DONE", w, h * 0.42f, Math.min(h * 0.13f, k.dp(11f)), done ? k.acc : k.fg, Paint.Align.RIGHT, k.mono);
                float s = Math.min(h * 0.14f, (w - gap * 6) / 7f);
                for (int j = 6; j >= 0; j--) c.drawCircle(s / 2f + (6 - j) * (s + gap), h * 0.74f, s / 2f, Gfx.fill(Logic.hasDay(k.sdata, today - j) ? k.acc : off(k)));
                Gfx.lab(c, k, label, 0, h, Paint.Align.LEFT);
                return;
            }
            case 2: {
                int cols = 14, rows = 2;
                float s = Math.min((w - gap * (cols - 1)) / cols, (h * 0.7f - gap) / rows);
                float x0 = 0, y0 = h * 0.04f;
                for (int j = 0; j < 28; j++) {
                    long d = today - 27 + j;
                    int cc = j / 14, rr = j % 14;
                    float x = x0 + rr * (s + gap), y = y0 + cc * (s + gap);
                    c.drawRect(x, y, x + s, y + s, Gfx.fill(Logic.hasDay(k.sdata, d) ? (d == today ? k.fg : k.acc) : off(k)));
                }
                Gfx.fit(c, st + " DAY STREAK", "00 DAY STREAK", 0, h * 0.66f, w * 0.7f, h * 0.88f, done ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.lab(c, k, label + (done ? "  DONE" : "  TAP TO LOG"), 0, h, Paint.Align.LEFT);
                return;
            }
            case 3: {
                int n = 12;
                float s = Math.min(h * 0.22f, (w - gap) / n * 0.6f), step = (w - s) / (n - 1), y = h * 0.34f;
                c.drawRect(s / 2f, y - k.dp(1.5f), w - s / 2f, y + k.dp(1.5f), Gfx.fill(off(k)));
                for (int j = 0; j < n; j++) {
                    boolean on = Logic.hasDay(k.sdata, today - (n - 1 - j));
                    float cx = s / 2f + j * step;
                    if (on) c.drawCircle(cx, y, s / 2f, Gfx.fill(k.acc)); else c.drawCircle(cx, y, s / 2f, Gfx.line(k.dim, k.dp(2f)));
                }
                Gfx.fit(c, label, "COLD SHOWER", 0, h * 0.58f, w * 0.65f, h * 0.88f, done ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, st + "D", w, h * 0.86f, h * 0.26f, k.fg, Paint.Align.RIGHT, k.tf);
                Gfx.lab(c, k, done ? "DONE TODAY" : "TAP WHEN DONE", 0, h, Paint.Align.LEFT);
                return;
            }
            case 4: {
                float r = Math.min(w, h * 0.86f) / 2f, cx = w / 2f, cy = r + k.dp(1f);
                Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), done ? 1f : 0f, k.acc, off(k));
                if (done) {
                    Paint p = Gfx.line(k.acc, Math.max(3f, r * 0.1f));
                    c.drawLine(cx - r * 0.3f, cy, cx - r * 0.08f, cy + r * 0.24f, p);
                    c.drawLine(cx - r * 0.08f, cy + r * 0.24f, cx + r * 0.34f, cy - r * 0.22f, p);
                } else Gfx.fit(c, "TAP", "TAP", cx - r * 0.5f, cy - r * 0.2f, cx + r * 0.5f, cy + r * 0.2f, k.dim, k.tf, Paint.Align.CENTER, 0f);
                Gfx.txt(c, st + " DAY STREAK", cx, cy + r * 0.56f, r * 0.17f, k.dim, Paint.Align.CENTER, k.mono);
                Gfx.txt(c, label, cx, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
                return;
            }
            case 5: {
                int dow = (k.now.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7;
                String[] dn = {"M", "T", "W", "T", "F", "S", "S"};
                float cw = (w - gap * 6) / 7f, ch = h * 0.5f;
                for (int j = 0; j < 7; j++) {
                    long d = today - dow + j;
                    boolean on = Logic.hasDay(k.sdata, d);
                    float x = j * (cw + gap);
                    c.drawRect(x, 0, x + cw, ch, Gfx.fill(on ? k.acc : off(k)));
                    if (j == dow) c.drawRect(x, ch + k.dp(3f), x + cw, ch + k.dp(6f), Gfx.fill(k.fg));
                    Gfx.txt(c, dn[j], x + cw / 2f, ch + h * 0.22f, Math.min(h * 0.14f, k.dp(11f)), j == dow ? k.fg : k.dim, Paint.Align.CENTER, k.mono);
                }
                Gfx.lab(c, k, label + "  " + st + " DAY STREAK", 0, h, Paint.Align.LEFT);
                return;
            }
            default: {
                float s = Math.min(h * 0.4f, w * 0.2f);
                RectF r = new RectF(0, 0, s, s);
                if (done) { c.drawRoundRect(r, s * 0.18f, s * 0.18f, Gfx.fill(k.acc)); Paint p = Gfx.line(k.onAcc, Math.max(3f, s * 0.1f));
                    c.drawLine(s * 0.22f, s * 0.52f, s * 0.43f, s * 0.74f, p); c.drawLine(s * 0.43f, s * 0.74f, s * 0.8f, s * 0.28f, p);
                } else c.drawRoundRect(r, s * 0.18f, s * 0.18f, Gfx.line(k.fg, Math.max(3f, s * 0.07f)));
                Gfx.fit(c, String.valueOf(st), "000", w * 0.6f, 0, w, h * 0.45f, k.fg, k.tf, Paint.Align.RIGHT, 0f);
                Gfx.txt(c, "DAYS STREAK", w, h * 0.56f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.RIGHT, k.mono);
                float q = Math.min(h * 0.11f, (w - gap * 6) / 7f);
                for (int j = 6; j >= 0; j--) c.drawRect((6 - j) * (q + gap), h * 0.68f, (6 - j) * (q + gap) + q, h * 0.68f + q, Gfx.fill(Logic.hasDay(k.sdata, today - j) ? k.fg : off(k)));
                Gfx.lab(c, k, label + (done ? "  DONE" : "  TAP WHEN DONE"), 0, h, Paint.Align.LEFT);
            }
        }
    }

    // ---------------- randoms ----------------
    static final String[] ANIMALS = {"FOX", "OTTER", "HERON", "LYNX", "PANDA", "KOALA", "BADGER", "MOOSE", "GECKO", "FALCON", "WALRUS", "BISON", "ORCA", "TAPIR", "IBEX", "LEMUR"};
    static final String[] NAMES = {"Mia", "Noah", "Lena", "Luca", "Nora", "Elias", "Zoe", "Finn", "Ida", "Leo", "Maya", "Jonas", "Anna", "Ben", "Lia", "Tim", "Sara", "Nico", "Eva", "Paul"};
    static final String[] TRUTH = {"What was your last lie?", "Your most useless skill?", "Last thing you googled?", "Biggest fear?", "Worst gift ever?", "A habit you hide?"};
    static final String[] DARE = {"Do 10 push ups", "Talk like a robot for 2 min", "Text a friend a haiku", "Dance with no music", "Hold a plank for 45 sec", "Speak only in questions"};
    static final String[][] WYR = {{"Fly", "Be invisible"}, {"Always hot", "Always cold"}, {"Mountains", "Beach"}, {"Read minds", "See the future"}, {"No music", "No movies"}, {"Tiny dog", "Giant cat"}, {"Never sleep", "Never eat"}, {"Pizza forever", "Sushi forever"}};

    static int hsv(float hh, float s, float v) {
        float c = v * s, x = c * (1 - Math.abs((hh / 60f) % 2 - 1)), m = v - c, r = 0, g = 0, b = 0;
        int sec = ((int) (hh / 60f)) % 6;
        switch (sec) { case 0: r = c; g = x; break; case 1: r = x; g = c; break; case 2: g = c; b = x; break;
            case 3: g = x; b = c; break; case 4: r = x; b = c; break; default: r = c; b = x; }
        return 0xFF000000 | (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255);
    }

    static String hex(int col) { return String.format("#%06X", col & 0xFFFFFF); }

    static void random(Canvas c, float w, float h, Cfg k, int i) {
        if (k.n <= 0) {
            String[] nm = {"COLOR", "LETTER", "NUMBER", "D12", "TRUTH OR DARE", "PICKER", "ANIMAL", "PASSWORD", "PALETTE", "WOULD YOU RATHER", "NAME", "DIRECTION"};
            FGame.tap(c, w, h, k, nm[i]);
            return;
        }
        Random r = new Random(k.n);
        float gap = k.dp(6f);
        switch (i) {
            case 0: {
                int col = hsv(r.nextInt(360), 0.55f + r.nextFloat() * 0.45f, 0.65f + r.nextFloat() * 0.35f);
                float s = Math.min(h * 0.86f, w * 0.45f);
                RectF q = new RectF(0, 0, s, s);
                c.drawRoundRect(q, s * 0.12f, s * 0.12f, Gfx.fill(col));
                Gfx.fit(c, hex(col), "#FFFFFF", s + gap * 2, h * 0.2f, w, h * 0.5f, k.fg, k.mono, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "RGB " + ((col >> 16) & 255) + " " + ((col >> 8) & 255) + " " + (col & 255), s + gap * 2, h * 0.68f, Math.min(h * 0.13f, k.dp(11f)), k.dim, Paint.Align.LEFT, k.mono);
                Gfx.lab(c, k, "RANDOM COLOR", 0, h, Paint.Align.LEFT);
                return;
            }
            case 1: Gfx.fit(c, String.valueOf((char) ('A' + r.nextInt(26))), "W", w * 0.2f, 0, w * 0.8f, h * 0.84f, k.acc, k.tf, Paint.Align.CENTER, 0f);
                Gfx.lab(c, k, "RANDOM LETTER", w / 2f, h, Paint.Align.CENTER); return;
            case 2: Gfx.fit(c, String.valueOf(1 + r.nextInt(100)), "100", w * 0.1f, 0, w * 0.9f, h * 0.84f, k.fg, k.tf, Paint.Align.CENTER, 0f);
                Gfx.lab(c, k, "1 TO 100", w / 2f, h, Paint.Align.CENTER); return;
            case 3: {
                float s = Math.min(w, h * 0.86f);
                RectF q = new RectF((w - s) / 2f, 0, (w + s) / 2f, s);
                c.drawRoundRect(q, s * 0.2f, s * 0.2f, Gfx.fill(k.acc));
                Gfx.fit(c, String.valueOf(1 + r.nextInt(12)), "12", w / 2f - s * 0.3f, s * 0.22f, w / 2f + s * 0.3f, s * 0.78f, k.onAcc, k.tf, Paint.Align.CENTER, 0f);
                Gfx.lab(c, k, "D12", w / 2f, h, Paint.Align.CENTER); return;
            }
            case 4: {
                boolean truth = r.nextBoolean();
                String t = truth ? TRUTH[r.nextInt(TRUTH.length)] : DARE[r.nextInt(DARE.length)];
                Gfx.fit(c, truth ? "TRUTH" : "DARE", "TRUTH", 0, 0, w * 0.55f, h * 0.45f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                Gfx.wrap(c, t, 0, h * 0.5f, w, h * 0.92f, k.fg, k.tf, Paint.Align.LEFT, h * 0.3f);
                return;
            }
            case 5: {
                String[] ls = Gfx.lines(k.text.length() == 0 ? "Pizza\nSushi\nTacos\nCurry" : k.text, 8);
                int n = Math.max(1, ls.length);
                Gfx.txt(c, "PICKED", 0, h * 0.1f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
                Gfx.fit(c, ls[r.nextInt(n)], "WWWWWWWWWW", 0, h * 0.2f, w, h * 0.78f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                Gfx.lab(c, k, "OUT OF " + n, 0, h, Paint.Align.LEFT);
                return;
            }
            case 6: Gfx.fit(c, ANIMALS[r.nextInt(ANIMALS.length)], "WALRUS", 0, 0, w, h * 0.7f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.lab(c, k, "RANDOM ANIMAL", 0, h, Paint.Align.LEFT); return;
            case 7: {
                String cs = "abcdefghijkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789!?#%";
                StringBuilder a = new StringBuilder(), b = new StringBuilder();
                for (int j = 0; j < 8; j++) { a.append(cs.charAt(r.nextInt(cs.length()))); b.append(cs.charAt(r.nextInt(cs.length()))); }
                Gfx.fit(c, a.toString(), "WWWWWWWW", 0, h * 0.02f, w, h * 0.36f, k.fg, k.mono, Paint.Align.LEFT, 0f);
                Gfx.fit(c, b.toString(), "WWWWWWWW", 0, h * 0.42f, w, h * 0.76f, k.acc, k.mono, Paint.Align.LEFT, 0f);
                Gfx.lab(c, k, "PASSWORD 16", 0, h, Paint.Align.LEFT);
                return;
            }
            case 8: {
                float s = (w - gap * 4) / 5f;
                for (int j = 0; j < 5; j++) {
                    int col = hsv(r.nextInt(360), 0.4f + r.nextFloat() * 0.6f, 0.6f + r.nextFloat() * 0.4f);
                    c.drawRoundRect(new RectF(j * (s + gap), 0, j * (s + gap) + s, h * 0.7f), k.dp(6f), k.dp(6f), Gfx.fill(col));
                    Gfx.txt(c, hex(col), j * (s + gap) + s / 2f, h * 0.88f, Math.min(s * 0.2f, k.dp(10f)), k.dim, Paint.Align.CENTER, k.mono);
                }
                return;
            }
            case 9: {
                String[] p = WYR[r.nextInt(WYR.length)];
                Gfx.txt(c, "WOULD YOU RATHER", 0, h * 0.1f, Math.min(h * 0.12f, k.dp(10f)), k.dim, Paint.Align.LEFT, k.mono);
                Gfx.fit(c, p[0], "WWWWWWWWWWW", 0, h * 0.2f, w, h * 0.48f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.txt(c, "OR", 0, h * 0.62f, h * 0.14f, k.acc, Paint.Align.LEFT, k.mono);
                Gfx.fit(c, p[1], "WWWWWWWWWWW", 0, h * 0.66f, w, h * 0.94f, k.acc, k.tf, Paint.Align.LEFT, 0f);
                return;
            }
            case 10: Gfx.fit(c, NAMES[r.nextInt(NAMES.length)], "WWWWWWW", 0, 0, w, h * 0.72f, k.fg, k.tf, Paint.Align.LEFT, 0f);
                Gfx.lab(c, k, "RANDOM NAME", 0, h, Paint.Align.LEFT); return;
            default: {
                float deg = r.nextInt(8) * 45f, rad = Math.min(w, h * 0.86f) / 2f, cx = w / 2f, cy = rad;
                c.drawCircle(cx, cy, rad - k.dp(2f), Gfx.line(off(k), k.dp(3f)));
                String[] dn = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
                Gfx.hand(c, cx, cy, deg, rad * 0.78f, 0f, Math.max(4f, rad * 0.14f), k.acc);
                Gfx.txt(c, dn[(int) (deg / 45f)], cx, cy + rad * 0.12f, rad * 0.3f, k.fg, Paint.Align.CENTER, k.tf);
                Gfx.lab(c, k, "GO THIS WAY", cx, h, Paint.Align.CENTER);
            }
        }
    }

    // ---------------- timers ----------------
    static void timer(Canvas c, float w, float h, Cfg k, int mins, int style) {
        long now = k.now.getTimeInMillis(), end = 0;
        try { end = k.sdata.length() > 0 ? Long.parseLong(k.sdata) : 0L; } catch (Exception e) { end = 0L; }
        boolean running = end > now, over = end > 0 && end <= now;
        long left = running ? (end - now + 59999L) / 60000L : 0L;
        float frac = running ? Math.min(1f, (float) (end - now) / (mins * 60000f)) : (over ? 0f : 1f);
        String big = running ? String.valueOf(left) : (over ? "DONE" : String.valueOf(mins));
        String sub = running ? "MIN LEFT" : (over ? "TAP TO RESET" : "MIN  TAP TO START");
        int col = over ? k.acc : k.fg;
        float gap = k.dp(3f);
        if (style == 1 || style == 2) {
            float r = Math.min(w, h * 0.86f) / 2f, cx = w / 2f, cy = r + k.dp(1f);
            if (style == 1) Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), frac, k.acc, off(k));
            else {
                RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
                c.drawCircle(cx, cy, r, Gfx.fill(off(k)));
                if (frac >= 0.999f) c.drawCircle(cx, cy, r, Gfx.fill(k.acc)); else c.drawArc(o, -90f, 360f * frac, true, Gfx.fill(k.acc));
            }
            Gfx.fit(c, big, "000", cx - r * 0.55f, cy - r * 0.3f, cx + r * 0.55f, cy + r * 0.2f, style == 2 ? k.bg : col, k.tf, Paint.Align.CENTER, 0f);
            Gfx.txt(c, running ? "MIN" : "TIMER", cx, cy + r * 0.5f, r * 0.17f, style == 2 ? k.bg : k.dim, Paint.Align.CENTER, k.mono);
            Gfx.txt(c, mins + " MIN", cx, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
            return;
        }
        Gfx.fit(c, big, "000 MIN", 0, 0, w * 0.75f, h * 0.55f, col, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, mins + " MIN TIMER", w, h * 0.22f, Math.min(h * 0.13f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
        if (style == 3) {
            int n = Math.min(mins, 30);
            float s = Math.min((w - gap * (n - 1)) / n, h * 0.2f);
            for (int j = 0; j < n; j++) c.drawRect(j * (s + gap), h * 0.64f, j * (s + gap) + s, h * 0.64f + s, Gfx.fill(j < Math.round(frac * n) ? k.acc : off(k)));
        } else Gfx.seg(c, 0, h * 0.66f, w, h * 0.78f, 24, frac, k.acc, off(k), k.dp(2f));
        Gfx.lab(c, k, sub, 0, h, Paint.Align.LEFT);
    }
}
