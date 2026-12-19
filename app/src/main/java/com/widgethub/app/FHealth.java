package com.widgethub.app;

import android.graphics.Canvas;
import android.graphics.Paint;

/** Health and focus trackers (interactive). */
final class FHealth {
    private FHealth() {}

    static boolean draw(String key, Canvas c, float w, float h, Cfg k) {
        switch (key) {
            case "h_coffee": daily(c, w, h, k, "COFFEE", "CUPS", 1, 4, 1); return true;
            case "h_steps": daily(c, w, h, k, "STEPS", "", 500, 16, 2); return true;
            case "h_cal": daily(c, w, h, k, "CALORIES", "KCAL", 100, 20, 0); return true;
            case "h_push": daily(c, w, h, k, "PUSH UPS", "REPS", 5, 10, 1); return true;
            case "h_meditate": daily(c, w, h, k, "MEDITATE", "MIN", 5, 4, 2); return true;
            case "f_focus": daily(c, w, h, k, "FOCUS TIME", "MIN", 15, 16, 0); return true;
            case "f_deep": daily(c, w, h, k, "DEEP WORK", "SESSIONS", 1, 4, 1); return true;
            case "h_sleep": sleep(c, w, h, k); return true;
            case "h_weight": weight(c, w, h, k); return true;
            case "h_stretch": toggle(c, w, h, k, "STRETCH"); return true;
            case "h_nosugar": toggle(c, w, h, k, "NO SUGAR"); return true;
            case "f_study": toggle(c, w, h, k, "STUDY"); return true;
            case "f_week": week(c, w, h, k); return true;
            case "h_fast": fast(c, w, h, k); return true;
            case "f_pomo": pomo(c, w, h, k); return true;
            case "f_stopw": stopw(c, w, h, k); return true;
            case "f_timer": timer(c, w, h, k); return true;
            case "f_break": brk(c, w, h, k); return true;
            case "f_top3": top3(c, w, h, k); return true;
            case "f_goal": goal(c, w, h, k); return true;
            default: return false;
        }
    }

    static int dv(Cfg k) { return String.valueOf(Logic.today()).equals(k.sdata) ? k.n : 0; }

    static String dur(long mins) {
        if (mins < 0) mins = 0;
        return mins >= 60 ? (mins / 60) + "H " + Gfx.two((int) (mins % 60)) + "M" : mins + " MIN";
    }

    static void hint(Canvas c, float w, float h, Cfg k, String l, String r) {
        float s = Math.min(h * 0.12f, k.dp(10f));
        Gfx.txt(c, l, 0, h, s, k.dim, Paint.Align.LEFT, k.mono);
        Gfx.txt(c, r, w, h, s, k.dim, Paint.Align.RIGHT, k.mono);
    }

    static void daily(Canvas c, float w, float h, Cfg k, String label, String unit, int mult, int goal, int style) {
        int v = dv(k);
        String val = String.valueOf(v * mult);
        boolean done = v >= goal;
        int col = done ? k.acc : k.fg;
        if (style == 2) {
            float r = Math.min(w, h * 0.86f) / 2f, cx = w / 2f, cy = r + k.dp(1f);
            Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), (float) v / goal, k.acc, Gfx.alpha(k.dim, 70));
            Gfx.fit(c, val, "00000", cx - r * 0.6f, cy - r * 0.3f, cx + r * 0.6f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f);
            Gfx.txt(c, unit.length() > 0 ? unit : "TODAY", cx, cy + r * 0.52f, r * 0.2f, k.dim, Paint.Align.CENTER, k.mono);
            Gfx.txt(c, label, cx, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
            return;
        }
        Gfx.fit(c, val, "0000", 0, 0, w * 0.7f, h * 0.55f, col, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, unit, w, h * 0.3f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
        if (style == 1) {
            float s = Math.min((w - (goal - 1) * k.dp(3f)) / goal, h * 0.2f), y = h * 0.66f;
            for (int i = 0; i < goal; i++) {
                float x = i * (s + k.dp(3f));
                c.drawRect(x, y, x + s, y + s, Gfx.fill(i < v ? k.acc : Gfx.alpha(k.dim, 70)));
            }
            if (v > goal) Gfx.txt(c, "+" + (v - goal), w, y + s, s, k.acc, Paint.Align.RIGHT, k.tf);
        } else {
            Gfx.seg(c, 0, h * 0.66f, w, h * 0.78f, 20, (float) v / goal, k.acc, Gfx.alpha(k.dim, 70), k.dp(2f));
        }
        Gfx.lab(c, k, label + (done ? "  GOAL" : ""), 0, h, Paint.Align.LEFT);
    }

    static void sleep(Canvas c, float w, float h, Cfg k) {
        float hrs = k.n / 2f;
        String s = (k.n % 2 == 0 ? String.valueOf(k.n / 2) : (k.n / 2) + ".5");
        Gfx.fit(c, s, "00.0", 0, 0, w * 0.62f, h * 0.55f, hrs >= 7f ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "HOURS", w, h * 0.3f, Math.min(h * 0.14f, k.dp(11f)), k.dim, Paint.Align.RIGHT, k.mono);
        float y = h * 0.68f, bh = h * 0.12f;
        c.drawRect(0, y, w, y + bh, Gfx.fill(Gfx.alpha(k.dim, 70)));
        c.drawRect(0, y, w * Math.min(1f, hrs / 12f), y + bh, Gfx.fill(k.acc));
        c.drawRect(w * 8f / 12f - k.dp(1f), y - bh * 0.4f, w * 8f / 12f + k.dp(1f), y + bh * 1.4f, Gfx.fill(k.fg));
        Gfx.lab(c, k, "SLEEP  GOAL 8H", 0, h, Paint.Align.LEFT);
        hint(c, w, h, k, "", "- / +");
    }

    static void weight(Canvas c, float w, float h, Cfg k) {
        int v = k.n == 0 ? 700 : k.n;
        Gfx.fit(c, (v / 10) + "." + (v % 10), "000.0", 0, 0, w * 0.74f, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.txt(c, "KG", w, h * 0.3f, Math.min(h * 0.16f, k.dp(12f)), k.acc, Paint.Align.RIGHT, k.mono);
        Gfx.txt(c, "-0.1", 0, h * 0.86f, Math.min(h * 0.2f, k.dp(16f)), k.dim, Paint.Align.LEFT, k.tf);
        Gfx.txt(c, "+0.1", w, h * 0.86f, Math.min(h * 0.2f, k.dp(16f)), k.dim, Paint.Align.RIGHT, k.tf);
        Gfx.lab(c, k, "WEIGHT", w / 2f, h, Paint.Align.CENTER);
    }

    static void toggle(Canvas c, float w, float h, Cfg k, String label) {
        long t = Logic.today();
        boolean done = Logic.hasDay(k.sdata, t);
        int st = Logic.streak(k.sdata, t);
        float s = Math.min(h * 0.5f, w * 0.4f);
        Gfx.rrect(c, 0, 0, s, s, s * 0.2f, Gfx.fill(done ? k.acc : Gfx.alpha(k.dim, 70)));
        if (done) {
            android.graphics.Path p = new android.graphics.Path();
            p.moveTo(s * 0.22f, s * 0.52f); p.lineTo(s * 0.43f, s * 0.72f); p.lineTo(s * 0.8f, s * 0.28f);
            c.drawPath(p, Gfx.line(k.onAcc, Math.max(3f, s * 0.1f)));
        }
        Gfx.fit(c, String.valueOf(st), "00", s + k.dp(10f), 0, w, h * 0.38f, k.fg, k.tf, Paint.Align.RIGHT, 0f);
        Gfx.txt(c, st == 1 ? "DAY STREAK" : "DAYS STREAK", w, h * 0.5f, Math.min(h * 0.12f, k.dp(9f)), k.dim, Paint.Align.RIGHT, k.mono);
        float d = Math.min(h * 0.12f, (w - 6 * k.dp(4f)) / 7f);
        for (int i = 0; i < 7; i++) {
            float x = i * (d + k.dp(4f));
            c.drawRect(x, h * 0.72f, x + d, h * 0.72f + d, Gfx.fill(Logic.hasDay(k.sdata, t - 6 + i) ? k.fg : Gfx.alpha(k.dim, 70)));
        }
        Gfx.lab(c, k, label + (done ? "  DONE" : "  TAP"), 0, h, Paint.Align.LEFT);
    }

    static void week(Canvas c, float w, float h, Cfg k) {
        long t = Logic.today();
        int dow = (int) ((t + 3) % 7); // 0 = Monday (epoch day 0 was Thursday)
        String[] dn = {"M", "T", "W", "T", "F", "S", "S"};
        float gap = k.dp(4f), cw = (w - gap * 6f) / 7f, ch = h * 0.66f;
        int cnt = 0;
        for (int i = 0; i < 7; i++) {
            long d = t - dow + i;
            boolean on = Logic.hasDay(k.sdata, d);
            if (on) cnt++;
            float x = i * (cw + gap);
            Gfx.rrect(c, x, 0, x + cw, ch, k.dp(3f), on ? Gfx.fill(k.acc) : Gfx.line(i == dow ? k.fg : Gfx.alpha(k.dim, 120), Math.max(1.5f, k.dp(1.5f))));
            Gfx.txt(c, dn[i], x + cw / 2f, ch + h * 0.22f, Math.min(h * 0.16f, k.dp(12f)), i == dow ? k.fg : k.dim, Paint.Align.CENTER, k.mono);
        }
        Gfx.lab(c, k, "THIS WEEK " + cnt + "/7", 0, h, Paint.Align.LEFT);
    }

    static void fast(Canvas c, float w, float h, Cfg k) {
        long now = k.now.getTimeInMillis();
        if (k.sdata.startsWith("R")) {
            long m = (now - LogicPlus.parse(k.sdata.substring(1))) / 60000L;
            float r = Math.min(w, h * 0.86f) / 2f, cx = w / 2f, cy = r + k.dp(1f);
            Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), m / 960f, m >= 960 ? k.acc : k.fg, Gfx.alpha(k.dim, 70));
            Gfx.fit(c, (m / 60) + ":" + Gfx.two((int) (m % 60)), "00:00", cx - r * 0.62f, cy - r * 0.28f, cx + r * 0.62f, cy + r * 0.2f, k.fg, k.tf, Paint.Align.CENTER, 0f);
            Gfx.txt(c, m >= 960 ? "GOAL 16H DONE" : "OF 16H", cx, cy + r * 0.52f, r * 0.17f, k.dim, Paint.Align.CENTER, k.mono);
            Gfx.txt(c, "FASTING", cx, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
        } else if (k.sdata.startsWith("S")) {
            Gfx.fit(c, dur(LogicPlus.parse(k.sdata.substring(1))), "00H 00M", 0, h * 0.1f, w, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.lab(c, k, "LAST FAST  TAP TO START", 0, h, Paint.Align.LEFT);
        } else {
            Gfx.fit(c, "FAST", null, 0, h * 0.1f, w, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f);
            Gfx.lab(c, k, "TAP TO START FASTING", 0, h, Paint.Align.LEFT);
        }
    }

    static void pomo(Canvas c, float w, float h, Cfg k) {
        long now = k.now.getTimeInMillis();
        float r = Math.min(w, h * 0.86f) / 2f, cx = w / 2f, cy = r + k.dp(1f);
        if (k.sdata.startsWith("R")) {
            long m = (now - LogicPlus.parse(k.sdata.substring(1))) / 60000L;
            boolean done = m >= 25;
            Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), done ? 1f : m / 25f, k.acc, Gfx.alpha(k.dim, 70));
            Gfx.fit(c, done ? "DONE" : String.valueOf(25 - m), "00", cx - r * 0.55f, cy - r * 0.3f, cx + r * 0.55f, cy + r * 0.25f, done ? k.acc : k.fg, k.tf, Paint.Align.CENTER, 0f);
            Gfx.txt(c, done ? "BREAK TIME" : "MIN LEFT", cx, cy + r * 0.55f, r * 0.17f, k.dim, Paint.Align.CENTER, k.mono);
        } else {
            Gfx.ring(c, cx, cy, r - k.dp(3f), Math.max(4f, r * 0.14f), 0f, k.acc, Gfx.alpha(k.dim, 70));
            Gfx.fit(c, "25", "00", cx - r * 0.5f, cy - r * 0.3f, cx + r * 0.5f, cy + r * 0.25f, k.fg, k.tf, Paint.Align.CENTER, 0f);
            Gfx.txt(c, "TAP START", cx, cy + r * 0.55f, r * 0.17f, k.dim, Paint.Align.CENTER, k.mono);
        }
        Gfx.txt(c, "POMODORO", cx, h, Math.min(h * 0.11f, k.dp(9f)), k.dim, Paint.Align.CENTER, k.mono);
    }

    static void stopw(Canvas c, float w, float h, Cfg k) {
        long now = k.now.getTimeInMillis();
        String big, sm;
        if (k.sdata.startsWith("R")) { big = dur((now - LogicPlus.parse(k.sdata.substring(1))) / 60000L); sm = "RUNNING  TAP TO STOP"; }
        else if (k.sdata.startsWith("S")) { big = dur(LogicPlus.parse(k.sdata.substring(1))); sm = "STOPPED  TAP TO RESET"; }
        else { big = "0 MIN"; sm = "TAP TO START"; }
        Gfx.fit(c, big, "00H 00M", 0, h * 0.08f, w, h * 0.66f, k.sdata.startsWith("R") ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.lab(c, k, "STOPWATCH  " + sm, 0, h, Paint.Align.LEFT);
    }

    static void timer(Canvas c, float w, float h, Cfg k) {
        long now = k.now.getTimeInMillis();
        long end = k.sdata.length() > 0 ? LogicPlus.parse(k.sdata) : 0L;
        long left = end > now ? (end - now + 59999L) / 60000L : 0L;
        Gfx.fit(c, left > 0 ? dur(left) : "SET", "00H 00M", w * 0.12f, h * 0.05f, w * 0.88f, h * 0.66f, left > 0 ? k.fg : k.dim, k.tf, Paint.Align.CENTER, 0f);
        Gfx.txt(c, "- 5", 0, h * 0.4f, Math.min(h * 0.22f, k.dp(18f)), k.acc, Paint.Align.LEFT, k.tf);
        Gfx.txt(c, "+ 5", w, h * 0.4f, Math.min(h * 0.22f, k.dp(18f)), k.acc, Paint.Align.RIGHT, k.tf);
        if (left > 0) Gfx.seg(c, 0, h * 0.76f, w, h * 0.84f, 20, Math.min(1f, left / 60f), k.acc, Gfx.alpha(k.dim, 70), k.dp(2f));
        Gfx.lab(c, k, left > 0 ? "TIMER  ENDS " + Gfx.two(((java.util.Calendar) endCal(end)).get(java.util.Calendar.HOUR_OF_DAY)) + ":" + Gfx.two(((java.util.Calendar) endCal(end)).get(java.util.Calendar.MINUTE)) : "TIMER  TAP RIGHT TO ADD 5 MIN", 0, h, Paint.Align.LEFT);
    }

    static java.util.Calendar endCal(long ms) {
        java.util.Calendar x = java.util.Calendar.getInstance();
        x.setTimeInMillis(ms);
        return x;
    }

    static void brk(Canvas c, float w, float h, Cfg k) {
        long now = k.now.getTimeInMillis();
        long last = LogicPlus.parse(k.sdata);
        if (last == 0L) { Gfx.fit(c, "EYE BREAK", null, 0, h * 0.1f, w, h * 0.6f, k.fg, k.tf, Paint.Align.LEFT, 0f); Gfx.lab(c, k, "TAP AFTER A BREAK", 0, h, Paint.Align.LEFT); return; }
        long m = (now - last) / 60000L;
        boolean due = m >= 20;
        Gfx.fit(c, dur(m), "00H 00M", 0, h * 0.06f, w, h * 0.58f, due ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, 0, h * 0.68f, w, h * 0.78f, 20, Math.min(1f, m / 20f), due ? k.acc : k.fg, Gfx.alpha(k.dim, 70), k.dp(2f));
        Gfx.lab(c, k, due ? "LOOK 20 FT AWAY FOR 20 SEC" : "SINCE LAST BREAK  RULE 20-20-20", 0, h, Paint.Align.LEFT);
    }

    static void top3(Canvas c, float w, float h, Cfg k) {
        String[] ln = Gfx.lines(k.text, 3);
        float rh = h / 3.4f;
        for (int i = 0; i < ln.length; i++) {
            float y = i * rh * 1.12f;
            boolean on = (k.n & (1 << i)) != 0;
            float s = rh * 0.7f;
            Gfx.rrect(c, 0, y + rh * 0.15f, s, y + rh * 0.15f + s, s * 0.2f, on ? Gfx.fill(k.acc) : Gfx.line(k.fg, Math.max(1.5f, k.dp(1.8f))));
            Gfx.fit(c, ln[i], "WWWWWWWWWWWWWWWW", s + k.dp(8f), y, w, y + rh, on ? k.dim : k.fg, k.tf, Paint.Align.LEFT, 0f);
            if (on) c.drawRect(s + k.dp(8f), y + rh / 2f, w * 0.7f, y + rh / 2f + k.dp(1.5f), Gfx.fill(k.dim));
        }
        Gfx.lab(c, k, "TOP 3", 0, h, Paint.Align.LEFT);
    }

    static void goal(Canvas c, float w, float h, Cfg k) {
        String[] ln = Gfx.lines(k.text, 2);
        String title = ln.length > 0 ? ln[0] : "GOAL";
        int target = 10;
        try { if (ln.length > 1) target = Math.max(1, Integer.parseInt(ln[1].trim())); } catch (Exception e) { target = 10; }
        Gfx.fit(c, title, "WWWWWWWWWWWW", 0, 0, w, h * 0.22f, k.dim, k.mono, Paint.Align.LEFT, 0f);
        Gfx.fit(c, k.n + " / " + target, "000 / 000", 0, h * 0.26f, w, h * 0.62f, k.n >= target ? k.acc : k.fg, k.tf, Paint.Align.LEFT, 0f);
        Gfx.seg(c, 0, h * 0.72f, w, h * 0.84f, 20, (float) k.n / target, k.acc, Gfx.alpha(k.dim, 70), k.dp(2f));
        hint(c, w, h, k, "- TAP", "TAP +");
    }
}
